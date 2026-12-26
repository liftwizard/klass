/*
 * Copyright 2026 Craig Motlin
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cool.klass.deserializer.json.type;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.deserializer.json.context.ContextNode;
import cool.klass.deserializer.json.context.ContextStack;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.Property;
import cool.klass.model.meta.domain.api.property.PropertyVisitor;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;

/**
 * Validates that every field in the json of an incoming instance is a property of its class, with a value of the property's type.
 * It reads only the json and the domain model, never the data store.
 * It recurses through the json: for each field that is present it looks up the property, and it follows every nested object and array.
 * It does not report values that are missing, which {@link cool.klass.deserializer.json.RequiredPropertiesValidator} reports by recursing through the domain model.
 * Neither validator needs the other to run first.
 * A caller runs both into the same list of errors, so that one response has the complete list.
 */
public final class ObjectNodeTypeCheckingValidator
{
	@Nonnull
	private final ContextStack contextStack;

	@Nonnull
	private final Klass klass;

	@Nonnull
	private final JsonNode jsonNode;

	private final boolean isInComposite;

	public ObjectNodeTypeCheckingValidator(
		@Nonnull ContextStack contextStack,
		@Nonnull Klass klass,
		@Nonnull JsonNode jsonNode,
		boolean isInComposite
	)
	{
		this.contextStack = Objects.requireNonNull(contextStack);
		this.klass = Objects.requireNonNull(klass);
		this.jsonNode = Objects.requireNonNull(jsonNode);
		this.isInComposite = isInComposite;
	}

	public static void validate(@Nonnull MutableList<String> errors, @Nonnull JsonNode jsonNode, @Nonnull Klass klass)
	{
		var contextStack = new ContextStack(errors, null);
		var contextNode = new ContextNode(klass);
		contextStack.runWithContext(contextNode, () ->
		{
			var validator = new ObjectNodeTypeCheckingValidator(contextStack, klass, jsonNode, true);
			validator.validateIncomingData();
		});
	}

	public void validateIncomingData()
	{
		if (this.jsonNode instanceof ObjectNode objectNode)
		{
			this.validateObjectNode(objectNode);
		}
		else
		{
			String error = String.format(
				"Expected json object but value was %s: %s.",
				this.jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT),
				this.jsonNode
			);
			this.contextStack.addError(error);
		}
	}

	private void validateObjectNode(@Nonnull ObjectNode objectNode)
	{
		if (this.isInComposite && IncomingTypeResolver.isTypeNameMissing(this.klass, objectNode))
		{
			return;
		}

		IncomingTypeResolver.find(this.klass, objectNode).ifPresentOrElse(
			(concreteClass) -> this.validateProperties(objectNode, concreteClass),
			() -> this.addTypeNameError(objectNode)
		);
	}

	private void validateProperties(@Nonnull ObjectNode objectNode, @Nonnull Klass concreteClass)
	{
		objectNode.fields().forEachRemaining((entry) ->
		{
			String childFieldName = entry.getKey();
			JsonNode childJsonNode = entry.getValue();
			if (childFieldName.equals(IncomingTypeResolver.TYPE_NAME_FIELD))
			{
				return;
			}

			Optional<Property> optionalProperty = concreteClass.findPropertyByName(childFieldName);

			if (optionalProperty.isEmpty())
			{
				this.handleMissingProperty(concreteClass, childFieldName, childJsonNode);
				return;
			}

			if (childJsonNode.isNull())
			{
				return;
			}

			Property property = optionalProperty.get();
			PropertyVisitor visitor = new JsonTypeCheckingPropertyVisitor(
				this.contextStack,
				property,
				childJsonNode,
				this.isInComposite
			);
			property.visit(visitor);
		});
	}

	private void addTypeNameError(@Nonnull ObjectNode objectNode)
	{
		ImmutableList<String> concreteClassNames = this.klass
			.getSubClassChainWithThis()
			.reject(Klass::isAbstract)
			.collect(Klass::getFullyQualifiedName);

		String error = String.format(
			"Expected '%s' to name %s but got %s. Expected one of: %s.",
			IncomingTypeResolver.TYPE_NAME_FIELD,
			this.klass.isAbstract() ? "a subclass of " + this.klass : this.klass + " or one of its subclasses",
			objectNode.get(IncomingTypeResolver.TYPE_NAME_FIELD),
			concreteClassNames.makeString()
		);
		this.contextStack.addError(error);
	}

	private void handleMissingProperty(@Nonnull Klass concreteClass, String childFieldName, JsonNode childJsonNode)
	{
		String error = String.format(
			"No such property '%s.%s' but got %s. Expected properties: %s.",
			concreteClass,
			childFieldName,
			childJsonNode,
			concreteClass
				.getProperties()
				.reject(ObjectNodeTypeCheckingValidator::isPrivateAndNeverSent)
				.reject(Property::isTemporalRange)
				.collect(NamedElement::getName)
				.makeString()
		);
		this.contextStack.addError(error);
	}

	private static boolean isPrivateAndNeverSent(Property property)
	{
		return (
			property instanceof DataTypeProperty dataTypeProperty &&
			dataTypeProperty.isPrivate() &&
			(dataTypeProperty.isForeignKey() || dataTypeProperty.isAudit() || dataTypeProperty.isTemporal())
		);
	}
}
