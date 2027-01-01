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

package cool.klass.reladomo.persistent.writer;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.data.store.DataStore;
import cool.klass.deserializer.json.AssertValuesMatchPropertyVisitor;
import cool.klass.deserializer.json.context.ContextNode;
import cool.klass.deserializer.json.context.ContextStack;
import cool.klass.deserializer.json.type.IncomingTypeResolver;
import cool.klass.deserializer.json.type.ObjectNodeTypeCheckingValidator;
import cool.klass.model.meta.domain.api.KeyPart;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PropertyVisitor;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MapIterable;

/**
 * The walk over the json of an incoming instance that validation of a create and of an update share.
 * A subclass handles each property and association end, where the answer depends on whether the instance exists in the data store.
 */
public abstract class AbstractIncomingDataModelValidator
{
	@Nonnull
	protected final DataStore dataStore;

	@Nonnull
	protected final Optional<Klass> userKlass;

	@Nonnull
	protected final Klass klass;

	@Nonnull
	protected final MutationContext mutationContext;

	@Nonnull
	protected final ObjectNode objectNode;

	@Nonnull
	protected final MutableList<String> errors;

	@Nonnull
	protected final MutableList<String> warnings;

	@Nonnull
	protected final ContextStack contextStack;

	@Nonnull
	protected final Optional<AssociationEnd> pathHere;

	protected final boolean isRoot;

	protected AbstractIncomingDataModelValidator(
		@Nonnull DataStore dataStore,
		@Nonnull Optional<Klass> userKlass,
		@Nonnull Klass klass,
		@Nonnull MutationContext mutationContext,
		@Nonnull ObjectNode objectNode,
		@Nonnull MutableList<String> errors,
		@Nonnull MutableList<String> warnings,
		@Nonnull ContextStack contextStack,
		@Nonnull Optional<AssociationEnd> pathHere,
		boolean isRoot
	)
	{
		this.dataStore = Objects.requireNonNull(dataStore);
		this.userKlass = Objects.requireNonNull(userKlass);
		this.klass = IncomingTypeResolver.resolve(klass, objectNode);
		this.mutationContext = Objects.requireNonNull(mutationContext);
		this.objectNode = Objects.requireNonNull(objectNode);
		this.errors = Objects.requireNonNull(errors);
		this.warnings = Objects.requireNonNull(warnings);
		this.contextStack = Objects.requireNonNull(contextStack);
		this.pathHere = Objects.requireNonNull(pathHere);
		this.isRoot = isRoot;
	}

	public void validate()
	{
		if (this.isRoot)
		{
			this.contextStack.push(new ContextNode(this.klass));
		}
		try
		{
			this.handleDataTypePropertiesInsideProjection();
			this.handleAssociationEnds();
		}
		finally
		{
			if (this.isRoot)
			{
				this.contextStack.pop();
			}
		}
	}

	private void handleDataTypePropertiesInsideProjection()
	{
		ImmutableList<DataTypeProperty> dataTypeProperties = this.klass.getDataTypeProperties();
		for (DataTypeProperty dataTypeProperty : dataTypeProperties)
		{
			this.handleDataTypePropertyInsideProjection(dataTypeProperty);
		}
	}

	protected void handleKeyProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		this.contextStack.push(new ContextNode(dataTypeProperty));

		try
		{
			JsonNode jsonDataTypeValue = this.objectNode.path(dataTypeProperty.getName());
			if (jsonDataTypeValue.isMissingNode())
			{
				return;
			}

			ImmutableMap<DataTypeProperty, Object> propertyDataFromUrl = this.mutationContext.getPropertyDataFromUrl();
			if (!propertyDataFromUrl.containsKey(dataTypeProperty))
			{
				return;
			}

			Object propertyData = propertyDataFromUrl.get(dataTypeProperty);

			PropertyVisitor visitor = new AssertValuesMatchPropertyVisitor(
				jsonDataTypeValue,
				propertyData,
				"url parameter key",
				this.contextStack,
				"Error",
				this.errors
			);
			dataTypeProperty.visit(visitor);
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	public String getContextString()
	{
		return this.contextStack.toString();
	}

	private void handleAssociationEnds()
	{
		for (AssociationEnd associationEnd : this.klass.getAssociationEnds())
		{
			this.handleAssociationEnd(associationEnd);
		}
	}

	private void handleAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		if (this.isBackward(associationEnd))
		{
			return;
		}

		if (associationEnd.isManyToMany())
		{
			if (associationEnd.ownsLinks())
			{
				this.handleLinks(associationEnd);
			}
			return;
		}

		if (associationEnd.isVersion())
		{
			this.handleVersionAssociationEnd(associationEnd);
			return;
		}
		if (associationEnd.isCreatedBy() || associationEnd.isLastUpdatedBy())
		{
			this.handleAuditByAssociationEnd(associationEnd);
			return;
		}

		if (associationEnd.isOwned())
		{
			this.handleOwnedAssociationEnd(associationEnd);
		}
		else
		{
			this.handleOutsideCompositeReferenceProperty(associationEnd);
		}
	}

	private void handleAuditByAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());
		if (jsonNode.isMissingNode() || jsonNode.isNull())
		{
			return;
		}

		this.userKlass.ifPresent((userClass) ->
			this.mutationContext
				.getUserId()
				.ifPresent((userId) -> this.handleAuditByAssociationEnd(associationEnd, jsonNode, userClass, userId))
		);
	}

	private void handleAuditByAssociationEnd(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode jsonNode,
		@Nonnull Klass userClass,
		@Nonnull String userId
	)
	{
		this.contextStack.push(new ContextNode(associationEnd));

		try
		{
			KeyPart userIdProperty = userClass.getKey().getOnly();
			ImmutableMap<KeyPart, Object> userKeys = Maps.immutable.with(userIdProperty, userId);
			Object userPersistentInstance = this.dataStore.findByKey(userClass, userKeys);

			if (userPersistentInstance == null)
			{
				String error = String.format(
					"Error at %s. Couldn't find user with key %s.",
					this.getContextString(),
					userKeys
				);
				this.errors.add(error);
				return;
			}

			if (!(jsonNode instanceof ObjectNode userObjectNode))
			{
				throw new AssertionError(this.getJsonTypeError("object", jsonNode));
			}

			// TODO: Support a IncomingLastUpdatedByDataModelValidator which allows the current user to be substituted in for lastUpdatedBy.
			var validator = new IncomingCreateDataModelValidator(
				this.dataStore,
				this.userKlass,
				associationEnd.getType(),
				this.mutationContext,
				userObjectNode,
				this.errors,
				this.warnings,
				this.contextStack,
				Optional.of(associationEnd),
				false
			);
			validator.validate();
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	private void handleLinks(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode incomingLinks = this.objectNode.path(associationEnd.getName());
		for (var index = 0; index < incomingLinks.size(); index++)
		{
			this.contextStack.push(new ContextNode(associationEnd, index));
			try
			{
				this.handleLink(associationEnd, incomingLinks.path(index));
			}
			finally
			{
				this.contextStack.pop();
			}
		}
	}

	private void handleLink(@Nonnull AssociationEnd associationEnd, @Nonnull JsonNode incomingLink)
	{
		if (!(incomingLink instanceof ObjectNode linkObjectNode))
		{
			throw new AssertionError(this.getJsonTypeError("object", incomingLink));
		}

		MapIterable<KeyPart, Object> keys = LinkKeyReader.readKeys(associationEnd, incomingLink);
		if (this.dataStore.findByKey(associationEnd.getType(), keys) == null)
		{
			String error = String.format(
				"Error at %s. Could not find existing persistent instance for association end '%s' with key %s.",
				this.getContextString(),
				associationEnd,
				keys.toList()
			);
			this.errors.add(error);
			return;
		}

		var validator = new IncomingCreateDataModelValidator(
			this.dataStore,
			this.userKlass,
			associationEnd.getType(),
			this.mutationContext,
			linkObjectNode,
			this.errors,
			this.warnings,
			this.contextStack,
			Optional.of(associationEnd),
			false
		);
		validator.validate();
	}

	private void handleOwnedAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		Multiplicity multiplicity = associationEnd.getMultiplicity();

		if (multiplicity.isToOne())
		{
			this.handleOwnedToOne(associationEnd);
		}
		else
		{
			this.handleOwnedToMany(associationEnd);
		}
	}

	private boolean isBackward(@Nonnull AssociationEnd associationEnd)
	{
		return this.pathHere.equals(Optional.of(associationEnd.getOpposite()));
	}

	protected String getJsonTypeError(@Nonnull String expectedType, @Nonnull JsonNode jsonNode)
	{
		return "Error at %s. Expected json %s but value was %s. %s must run first, and its errors must stop the request.".formatted(
			this.getContextString(),
			expectedType,
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT),
			ObjectNodeTypeCheckingValidator.class.getCanonicalName()
		);
	}

	protected abstract void handleDataTypePropertyInsideProjection(@Nonnull DataTypeProperty dataTypeProperty);

	protected abstract void handleOutsideCompositeReferenceProperty(@Nonnull AssociationEnd associationEnd);

	protected abstract void handleOwnedToMany(@Nonnull AssociationEnd associationEnd);

	protected abstract void handleOwnedToOne(@Nonnull AssociationEnd associationEnd);

	protected abstract void handleVersionAssociationEnd(AssociationEnd associationEnd);
}
