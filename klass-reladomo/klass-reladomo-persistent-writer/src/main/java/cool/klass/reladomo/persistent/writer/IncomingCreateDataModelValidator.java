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

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.data.store.DataStore;
import cool.klass.deserializer.json.AssertValuesMatchPropertyVisitor;
import cool.klass.deserializer.json.JsonDataTypeValueVisitor;
import cool.klass.deserializer.json.RequiredPropertiesValidator;
import cool.klass.deserializer.json.context.ContextNode;
import cool.klass.deserializer.json.context.ContextStack;
import cool.klass.deserializer.json.type.ObjectNodeTypeCheckingValidator;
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
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.impl.map.mutable.MapAdapter;

public class IncomingCreateDataModelValidator
{
	@Nonnull
	protected final DataStore dataStore;

	// Null for domain models that don't define a User class (e.g. the bootstrapped meta model).
	// When null, user-related authorization validation is skipped.
	@Nullable
	protected final Klass userKlass;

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

	public IncomingCreateDataModelValidator(
		@Nonnull DataStore dataStore,
		@Nullable Klass userKlass,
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
		this.userKlass = userKlass;
		this.klass = Objects.requireNonNull(klass);
		this.mutationContext = Objects.requireNonNull(mutationContext);
		this.objectNode = Objects.requireNonNull(objectNode);
		this.errors = Objects.requireNonNull(errors);
		this.warnings = Objects.requireNonNull(warnings);
		this.contextStack = Objects.requireNonNull(contextStack);
		this.pathHere = Objects.requireNonNull(pathHere);
		this.isRoot = isRoot;
	}

	public static void validate(
		@Nonnull DataStore dataStore,
		@Nullable Klass userKlass,
		@Nonnull Klass klass,
		@Nonnull MutationContext mutationContext,
		@Nonnull ObjectNode objectNode,
		@Nonnull MutableList<String> errors,
		@Nonnull MutableList<String> warnings
	)
	{
		var validator = new IncomingCreateDataModelValidator(
			dataStore,
			userKlass,
			klass,
			mutationContext,
			objectNode,
			errors,
			warnings,
			new ContextStack(errors, warnings),
			Optional.empty(),
			true
		);
		validator.validate();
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

	// region DataTypeProperties
	private void handleDataTypePropertiesInsideProjection()
	{
		ImmutableList<DataTypeProperty> dataTypeProperties = this.klass.getDataTypeProperties();
		for (DataTypeProperty dataTypeProperty : dataTypeProperties)
		{
			this.handleDataTypePropertyInsideProjection(dataTypeProperty);
		}
	}

	private void handleDataTypePropertyInsideProjection(@Nonnull DataTypeProperty dataTypeProperty)
	{
		if (dataTypeProperty.isID())
		{
			// TODO: inside the projection, only check for matching, and only in update mode
			// this.handleIdProperty(dataTypeProperty);
			this.handleKeyProperty(dataTypeProperty);
		}
		else if (dataTypeProperty.isKey())
		{
			if (this.klass == this.userKlass)
			{
				this.handleAuditProperty(dataTypeProperty);
			}
			else
			{
				this.handleKeyProperty(dataTypeProperty);
			}
		}
		else if (dataTypeProperty.isTemporal())
		{
			return;
		}

		if (dataTypeProperty.isCreatedBy() || dataTypeProperty.isLastUpdatedBy())
		{
			if (dataTypeProperty.isForeignKey())
			{
				return;
			}
			this.handleAuditProperty(dataTypeProperty);
		}
		else if (dataTypeProperty.isCreatedOn())
		{
			// Ignored
		}
		else if (dataTypeProperty.isVersion())
		{
			this.handleVersionProperty(dataTypeProperty);
		}
	}

	private void handleKeyProperty(@Nonnull DataTypeProperty dataTypeProperty)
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

	private void handleAuditProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		this.contextStack.push(new ContextNode(dataTypeProperty));

		try
		{
			JsonNode jsonDataTypeValue = this.objectNode.path(dataTypeProperty.getName());
			if (jsonDataTypeValue.isMissingNode() || !jsonDataTypeValue.isTextual())
			{
				return;
			}

			this.mutationContext
				.getUserId()
				.filter((userId) -> !userId.equals(jsonDataTypeValue.asText()))
				.ifPresent((userId) ->
				{
					String warning =
						"Warning at %s. Expected audit property '%s' to match current user '%s' but got '%s'.".formatted(
							this.getContextString(),
							dataTypeProperty.getName(),
							userId,
							jsonDataTypeValue.asText()
						);
					this.warnings.add(warning);
				});
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	private void handleVersionProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		this.contextStack.push(new ContextNode(dataTypeProperty));

		try
		{
			JsonNode jsonDataTypeValue = this.objectNode.path(dataTypeProperty.getName());
			if (jsonDataTypeValue.isMissingNode())
			{
				return;
			}

			if (!jsonDataTypeValue.isIntegralNumber())
			{
				return;
			}

			if (jsonDataTypeValue.asInt() == 1)
			{
				return;
			}

			String error = "Error at %s. Expected version property '%s' to be 1 but got %s.".formatted(
				this.getContextString(),
				dataTypeProperty.getName(),
				jsonDataTypeValue.asText()
			);
			this.errors.add(error);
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

	// endregion

	// region AssociationEnds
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

	private void handleVersionAssociationEnd(AssociationEnd associationEnd)
	{
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		if (childJsonNode.isMissingNode() || childJsonNode.isNull() || !childJsonNode.isObject())
		{
			return;
		}

		this.contextStack.push(new ContextNode(associationEnd));

		/*
        MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
                childJsonNode,
                associationEnd,
                this.objectNode);
        */

		try
		{
			if (!(childJsonNode instanceof ObjectNode childObjectNode))
			{
				throw new AssertionError(this.getJsonTypeError("object", childJsonNode));
			}
			var validator = new IncomingCreateDataModelValidator(
				this.dataStore,
				this.userKlass,
				associationEnd.getType(),
				this.mutationContext,
				childObjectNode,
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

	private void handleAuditByAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());
		if (jsonNode.isMissingNode() || jsonNode.isNull())
		{
			return;
		}

		if (this.userKlass == null)
		{
			return;
		}

		this.mutationContext
			.getUserId()
			.ifPresent((userId) -> this.handleAuditByAssociationEnd(associationEnd, jsonNode, userId));
	}

	private void handleAuditByAssociationEnd(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode jsonNode,
		@Nonnull String userId
	)
	{
		this.contextStack.push(new ContextNode(associationEnd));

		try
		{
			DataTypeProperty userIdProperty = this.userKlass.getKeyProperties().getOnly();
			ImmutableMap<DataTypeProperty, Object> userKeys = Maps.immutable.with(userIdProperty, userId);
			Object userPersistentInstance = this.dataStore.findByKey(this.userKlass, userKeys);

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

	private void handleOutsideCompositeReferenceProperty(@Nonnull AssociationEnd associationEnd)
	{
		Multiplicity multiplicity = associationEnd.getMultiplicity();
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		if (multiplicity.isToOne())
		{
			this.handleToOneOutsideComposite(associationEnd, childJsonNode, this.objectNode);
		}
		else
		{
			this.handleToManyOutsideComposite(associationEnd, childJsonNode, this.objectNode);
		}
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

	protected void handleToOneOutsideComposite(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode,
		@Nonnull ObjectNode parentJsonNode
	)
	{
		if (childJsonNode.isMissingNode() || childJsonNode.isNull())
		{
			if (associationEnd.isRequired())
			{
				throw this.getMissingAssociationEndAssertion(associationEnd, childJsonNode);
			}
			return;
		}

		this.handleReferenceOutsideComposite(associationEnd, childJsonNode, parentJsonNode, Optional.empty());
	}

	private void handleReferenceOutsideComposite(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode,
		@Nonnull ObjectNode parentJsonNode,
		@Nonnull Optional<Integer> index
	)
	{
		if (associationEnd.isOwned())
		{
			throw new AssertionError(
				"Assumption is that all owned association ends are inside projection, all unowned are outside projection"
			);
		}

		if (childJsonNode.isMissingNode() || childJsonNode.isNull())
		{
			return;
		}

		if (!associationEnd.hasRealKeys())
		{
			return;
		}

		this.contextStack.push(new ContextNode(associationEnd, index));

		try
		{
			MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
				childJsonNode,
				associationEnd,
				parentJsonNode
			);
			if (keys.contains(null))
			{
				return;
			}

			Object childPersistentInstanceWithKey = this.findExistingChildPersistentInstance(associationEnd, keys);
			if (childPersistentInstanceWithKey == null)
			{
				String keysString = keys
					.keyValuesView()
					.collect((keyValue) -> keyValue.getOne().getName() + ": " + keyValue.getTwo())
					.makeString("{", ", ", "}");

				String error = String.format(
					"Error at '%s'. Could not find existing persistent instance for association end '%s' with key %s.",
					this.getContextString(),
					associationEnd,
					keysString
				);

				this.errors.add(error);
			}
			else
			{
				// validate that present properties match, if they are temporal, version, created on, created by
				if (!(childJsonNode instanceof ObjectNode childObjectNode))
				{
					throw new AssertionError(this.getJsonTypeError("object", childJsonNode));
				}
				// TODO: Add isInProject == false
				var validator = new IncomingCreateDataModelValidator(
					this.dataStore,
					this.userKlass,
					associationEnd.getType(),
					this.mutationContext,
					childObjectNode,
					this.errors,
					this.warnings,
					this.contextStack,
					Optional.of(associationEnd),
					false
				);
				validator.validate();
			}
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	protected Object findExistingChildPersistentInstance(
		@Nonnull AssociationEnd associationEnd,
		MapIterable<DataTypeProperty, Object> keys
	)
	{
		/*
        if (!(this instanceof PersistentCreator) && !(this instanceof PersistentReplacer))
        {
            throw new AssertionError();
        }
        */

		return this.dataStore.findByKey(associationEnd.getType(), keys);
	}

	private void handleToManyOutsideComposite(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childrenJsonNodes,
		@Nonnull ObjectNode parentJsonNode
	)
	{
		if (childrenJsonNodes.isMissingNode() || childrenJsonNodes.isNull())
		{
			return;
		}

		if (!(childrenJsonNodes instanceof ArrayNode childrenArrayNode))
		{
			this.contextStack.push(new ContextNode(associationEnd));
			throw new AssertionError(this.getJsonTypeError("array", childrenJsonNodes));
		}

		for (var index = 0; index < childrenArrayNode.size(); index++)
		{
			this.handleReferenceOutsideComposite(
				associationEnd,
				childrenArrayNode.path(index),
				parentJsonNode,
				Optional.of(index)
			);
		}
	}

	public void handleOwnedToOne(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		if (childJsonNode.isMissingNode() || childJsonNode.isNull())
		{
			if (associationEnd.isRequired())
			{
				throw this.getMissingAssociationEndAssertion(associationEnd, childJsonNode);
			}
			return;
		}

		this.contextStack.push(new ContextNode(associationEnd));

		try
		{
			if (!(childJsonNode instanceof ObjectNode childObjectNode))
			{
				String error = String.format(
					"Error at '%s'. Expected JSON object for owned association end '%s' but got %s. %s must run first, and its errors must stop the request.",
					this.getContextString(),
					associationEnd,
					childJsonNode.getNodeType().toString().toLowerCase(Locale.ROOT),
					ObjectNodeTypeCheckingValidator.class.getCanonicalName()
				);
				throw new AssertionError(error);
			}
			var validator = new IncomingCreateDataModelValidator(
				this.dataStore,
				this.userKlass,
				associationEnd.getType(),
				this.mutationContext,
				childObjectNode,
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

	public void handleOwnedToMany(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode incomingChildInstances = this.objectNode.path(associationEnd.getName());

		for (var index = 0; index < incomingChildInstances.size(); index++)
		{
			this.contextStack.push(new ContextNode(associationEnd, index));

			try
			{
				JsonNode childJsonNode = incomingChildInstances.path(index);

				if (!(childJsonNode instanceof ObjectNode childObjectNode))
				{
					throw new AssertionError(this.getJsonTypeError("object", childJsonNode));
				}
				var validator = new IncomingCreateDataModelValidator(
					this.dataStore,
					this.userKlass,
					associationEnd.getType(),
					this.mutationContext,
					childObjectNode,
					this.errors,
					this.warnings,
					this.contextStack,
					Optional.of(associationEnd),
					false
				);
				validator.validate();
				/*
                if (childPersistentInstance == null)
                {
                    // TODO: Implement CreateUpdateDataModelValidator and recurse in create mode
                    return;
                }
                if (childPersistentInstance != null && childJsonNode instanceof ObjectNode)
                {
                    this.synchronizeAssociationEnd(
                            associationEnd,
                            (ObjectNode) childJsonNode,
                            (ObjectNode) childPersistentInstance);
                }
                */
			}
			finally
			{
				this.contextStack.pop();
			}
		}
	}

	// endregion

	private MapIterable<DataTypeProperty, Object> getKeysFromJsonNode(
		@Nonnull JsonNode jsonNode,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ObjectNode parentJsonNode
	)
	{
		MutableMap<DataTypeProperty, Object> result = MapAdapter.adapt(new LinkedHashMap<>());

		Klass type = associationEnd.getType();
		for (DataTypeProperty keyProperty : type.getKeyProperties())
		{
			result.put(keyProperty, this.getKeyFromJsonNode(keyProperty, jsonNode, associationEnd, parentJsonNode));
		}
		return result.toImmutable();
	}

	private Object getKeyFromJsonNode(
		@Nonnull DataTypeProperty keyProperty,
		@Nonnull JsonNode jsonNode,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ObjectNode parentJsonNode
	)
	{
		OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey =
			keyProperty.getKeysMatchingThisForeignKey();

		AssociationEnd opposite = associationEnd.getOpposite();

		DataTypeProperty oppositeForeignKey = keysMatchingThisForeignKey.get(opposite);

		if (oppositeForeignKey != null)
		{
			// The key is a foreign key back to the instance being validated, so its value comes from the url or the parent json
			return this.mutationContext
				.getPropertyDataFromUrl()
				.getIfAbsent(oppositeForeignKey, () -> this.getKeyValue(oppositeForeignKey, parentJsonNode));
		}

		if (keysMatchingThisForeignKey.notEmpty())
		{
			if (keysMatchingThisForeignKey.size() != 1)
			{
				throw new AssertionError();
			}

			Pair<AssociationEnd, DataTypeProperty> pair = keysMatchingThisForeignKey.keyValuesView().getOnly();

			JsonNode childNode = jsonNode.path(pair.getOne().getName());
			if (childNode instanceof ObjectNode childObjectNode)
			{
				Object result = PersistentSynchronizer.extractKeyFromJson(pair.getTwo(), childObjectNode);
				if (result == null)
				{
					throw this.getMissingKeyAssertion(pair.getTwo());
				}
				return result;
			}

			throw this.getMissingKeyAssertion(keyProperty);
		}

		if (jsonNode instanceof ObjectNode objectNode)
		{
			Object result = JsonDataTypeValueVisitor.extractDataTypePropertyFromJson(keyProperty, objectNode);
			if (result == null)
			{
				throw this.getMissingKeyAssertion(keyProperty);
			}
			return result;
		}

		throw new AssertionError(jsonNode);
	}

	@Nullable
	private Object getKeyValue(@Nonnull DataTypeProperty keyProperty, @Nonnull ObjectNode objectNode)
	{
		Object result = JsonDataTypeValueVisitor.extractDataTypePropertyFromJson(keyProperty, objectNode);
		if (result == null)
		{
			this.reportMissingKey(keyProperty, result);
		}
		return result;
	}

	private void reportMissingKey(@Nonnull DataTypeProperty keyProperty, @Nullable Object result)
	{
		String error = String.format(
			"Error at %s. Expected value for key property '%s.%s: %s%s' but value was %s.",
			this.getContextString(),
			keyProperty.getOwningClassifier().getName(),
			keyProperty.getName(),
			keyProperty.getType(),
			keyProperty.isOptional() ? "?" : "",
			result
		);
		this.errors.add(error);
	}

	private AssertionError getMissingKeyAssertion(@Nonnull DataTypeProperty keyProperty)
	{
		String error = String.format(
			"Error at %s. Expected value for key property '%s.%s: %s%s' but value was null. %s must run first, and its errors must stop the request.",
			this.getContextString(),
			keyProperty.getOwningClassifier().getName(),
			keyProperty.getName(),
			keyProperty.getType(),
			keyProperty.isOptional() ? "?" : "",
			RequiredPropertiesValidator.class.getCanonicalName()
		);
		return new AssertionError(error);
	}

	private String getJsonTypeError(@Nonnull String expectedType, @Nonnull JsonNode jsonNode)
	{
		return "Error at %s. Expected json %s but value was %s. %s must run first, and its errors must stop the request.".formatted(
			this.getContextString(),
			expectedType,
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT),
			ObjectNodeTypeCheckingValidator.class.getCanonicalName()
		);
	}

	private AssertionError getMissingAssociationEndAssertion(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode
	)
	{
		String error = String.format(
			"Error at %s. Expected value for required %s association end '%s' but value was %s. %s must run first, and its errors must stop the request.",
			this.getContextString(),
			associationEnd.isOwned() ? "owned" : "unowned",
			associationEnd,
			childJsonNode.isNull() ? "null" : "missing",
			RequiredPropertiesValidator.class.getCanonicalName()
		);
		return new AssertionError(error);
	}
}
