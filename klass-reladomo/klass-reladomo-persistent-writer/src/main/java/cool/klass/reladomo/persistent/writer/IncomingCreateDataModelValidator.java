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
import cool.klass.deserializer.json.type.ObjectNodeTypeCheckingValidator;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PropertyVisitor;
import org.eclipse.collections.api.bag.Bag;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.factory.Stacks;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.stack.MutableStack;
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
	protected final MutableStack<String> contextStack;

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
		@Nonnull MutableStack<String> contextStack,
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
			Stacks.mutable.empty(),
			Optional.empty(),
			true
		);
		validator.validate();
	}

	public void validate()
	{
		if (this.isRoot)
		{
			this.contextStack.push(this.klass.getName());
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
		this.contextStack.push(dataTypeProperty.getName());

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
		this.contextStack.push(dataTypeProperty.getName());

		try
		{
			JsonNode jsonDataTypeValue = this.objectNode.path(dataTypeProperty.getName());
			if (jsonDataTypeValue.isMissingNode() || !jsonDataTypeValue.isTextual())
			{
				return;
			}

			Optional<String> maybeUserId = this.mutationContext.getUserId();
			if (maybeUserId.isEmpty())
			{
				return;
			}

			if (maybeUserId.get().equals(jsonDataTypeValue.asText()))
			{
				return;
			}

			String warning =
				"Warning at %s. Expected audit property '%s' to match current user '%s' but got '%s'.".formatted(
					this.getContextString(),
					dataTypeProperty.getName(),
					maybeUserId.get(),
					jsonDataTypeValue.asText()
				);
			this.warnings.add(warning);
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	private void handleVersionProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		this.contextStack.push(dataTypeProperty.getName());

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
		return this.contextStack.toList().asReversed().makeString(".");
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

		if (associationEnd.isManyToMany() && !associationEnd.ownsLinks())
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

		if (associationEnd.ownsLinks())
		{
			this.handleLinks(associationEnd, this.objectNode.path(associationEnd.getName()), this.objectNode);
			return;
		}

		if (associationEnd.isOwned())
		{
			this.handleOwnedAssociationEnd(associationEnd);
		}
		else
		{
			this.handleOutsideProjectionReferenceProperty(associationEnd);
		}
	}

	private void handleVersionAssociationEnd(AssociationEnd associationEnd)
	{
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		if (childJsonNode.isMissingNode() || childJsonNode.isNull() || !childJsonNode.isObject())
		{
			return;
		}

		String associationEndName = associationEnd.getName();
		this.contextStack.push(associationEndName);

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

		Optional<String> userId = this.mutationContext.getUserId();
		if (userId.isEmpty() || this.userKlass == null)
		{
			return;
		}

		String associationEndName = associationEnd.getName();
		this.contextStack.push(associationEndName);

		try
		{
			DataTypeProperty userIdProperty = this.userKlass.getKeyProperties().getOnly();
			ImmutableMap<DataTypeProperty, Object> userKeys = Maps.immutable.with(userIdProperty, userId.get());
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

	private void handleOutsideProjectionReferenceProperty(@Nonnull AssociationEnd associationEnd)
	{
		Multiplicity multiplicity = associationEnd.getMultiplicity();
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		if (multiplicity.isToOne())
		{
			this.handleToOneOutsideProjection(associationEnd, childJsonNode, this.objectNode);
		}
		else
		{
			this.handleToManyOutsideProjection(associationEnd, childJsonNode, this.objectNode);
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

	protected void handleToOneOutsideProjection(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode,
		@Nonnull ObjectNode parentJsonNode
	)
	{
		this.handleReferenceOutsideProjection(associationEnd, childJsonNode, parentJsonNode, associationEnd.getName());
	}

	private void handleReferenceOutsideProjection(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode,
		@Nonnull ObjectNode parentJsonNode,
		@Nonnull String contextString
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

		this.contextStack.push(contextString);

		try
		{
			MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
				childJsonNode,
				associationEnd,
				parentJsonNode
			);
			this.handleReferenceWithKeys(associationEnd, childJsonNode, keys);
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	private void handleReferenceWithKeys(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode,
		@Nonnull MapIterable<DataTypeProperty, Object> keys
	)
	{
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
			return;
		}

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

	private void handleToManyOutsideProjection(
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
			this.contextStack.push(associationEnd.getName());
			throw new AssertionError(this.getJsonTypeError("array", childrenJsonNodes));
		}

		for (var index = 0; index < childrenArrayNode.size(); index++)
		{
			this.handleReferenceOutsideProjection(
				associationEnd,
				childrenArrayNode.path(index),
				parentJsonNode,
				String.format("%s[%d]", associationEnd.getName(), index)
			);
		}
	}

	/**
	 * Validates the array of references on the end of a many-to-many association that owns the links.
	 * Each reference must name an existing instance, and no instance may be named twice.
	 */
	private void handleLinks(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode incomingLinks,
		@Nonnull ObjectNode parentJsonNode
	)
	{
		// RequiredPropertiesValidator reports a missing array
		if (incomingLinks.isMissingNode() || incomingLinks.isNull())
		{
			return;
		}

		if (!(incomingLinks instanceof ArrayNode))
		{
			this.contextStack.push(associationEnd.getName());
			throw new AssertionError(this.getJsonTypeError("array", incomingLinks));
		}

		MutableList<MapIterable<DataTypeProperty, Object>> incomingKeys = Lists.mutable.empty();
		for (var index = 0; index < incomingLinks.size(); index++)
		{
			this.contextStack.push(String.format("%s[%d]", associationEnd.getName(), index));

			try
			{
				incomingKeys.add(this.getKeysFromJsonNode(incomingLinks.path(index), associationEnd, parentJsonNode));
			}
			finally
			{
				this.contextStack.pop();
			}
		}

		Bag<ImmutableList<Object>> incomingKeyCounts = incomingKeys
			.collect((keys) -> keys.valuesView().toList().toImmutable())
			.toBag();

		for (var index = 0; index < incomingLinks.size(); index++)
		{
			this.contextStack.push(String.format("%s[%d]", associationEnd.getName(), index));

			try
			{
				MapIterable<DataTypeProperty, Object> keys = incomingKeys.get(index);
				ImmutableList<Object> keyValues = keys.valuesView().toList().toImmutable();
				if (!keyValues.contains(null) && incomingKeyCounts.occurrencesOf(keyValues) > 1)
				{
					this.reportDuplicateKeys(associationEnd, keyValues);
					continue;
				}

				this.handleReferenceWithKeys(associationEnd, incomingLinks.path(index), keys);
			}
			finally
			{
				this.contextStack.pop();
			}
		}
	}

	public void handleOwnedToOne(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		// RequiredPropertiesValidator reports a missing or null required association end.
		if (childJsonNode.isMissingNode() || childJsonNode.isNull())
		{
			return;
		}

		String associationEndName = associationEnd.getName();
		this.contextStack.push(associationEndName);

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

		ImmutableList<Optional<ImmutableList<Object>>> incomingKeys = Lists.immutable
			.withAll(incomingChildInstances)
			.collect((incomingInstance) -> this.getIncomingKeys(incomingInstance, associationEnd));
		Bag<ImmutableList<Object>> incomingKeyCounts = incomingKeys
			.select(Optional::isPresent)
			.collect(Optional::get)
			.toBag();

		for (var index = 0; index < incomingChildInstances.size(); index++)
		{
			String contextString = String.format("%s[%d]", associationEnd.getName(), index);

			this.contextStack.push(contextString);

			try
			{
				JsonNode childJsonNode = incomingChildInstances.path(index);

				Optional<ImmutableList<Object>> keys = incomingKeys.get(index);
				if (keys.isPresent() && incomingKeyCounts.occurrencesOf(keys.get()) > 1)
				{
					this.reportDuplicateKeys(associationEnd, keys.get());
					continue;
				}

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

	/**
	 * Returns the parts of an incoming child's key that tell it apart from its siblings.
	 * Returns empty when the child has no such key in the json, because its id is generated on insert or a key is missing.
	 */
	@Nonnull
	private Optional<ImmutableList<Object>> getIncomingKeys(
		@Nonnull JsonNode incomingInstance,
		@Nonnull AssociationEnd associationEnd
	)
	{
		MutableList<Object> result = Lists.mutable.empty();
		for (DataTypeProperty keyProperty : associationEnd.getType().getKeyProperties())
		{
			OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey =
				keyProperty.getKeysMatchingThisForeignKey();
			if (keysMatchingThisForeignKey.containsKey(associationEnd.getOpposite()))
			{
				// The foreign key back to the parent is the same for every child
				continue;
			}

			if (keyProperty.isID())
			{
				return Optional.empty();
			}

			Object keyValue = this.getIncomingKeyValue(keyProperty, keysMatchingThisForeignKey, incomingInstance);
			if (keyValue == null)
			{
				// Reported as a missing key when the child is validated
				return Optional.empty();
			}

			result.add(keyValue);
		}
		return Optional.of(result.toImmutable());
	}

	/**
	 * Returns the value of a key property, or null when the json has none.
	 * The value of a foreign key is the matching key inside the nested reference, so the reference's other properties are not part of the key.
	 * That key can itself be a foreign key, so the lookup follows nested references to any depth.
	 * The casts and the typed read rely on the json type checking that runs before this validator.
	 */
	@Nullable
	private Object getIncomingKeyValue(
		@Nonnull DataTypeProperty keyProperty,
		@Nonnull OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey,
		@Nonnull JsonNode incomingInstance
	)
	{
		if (keysMatchingThisForeignKey.size() != 1)
		{
			if (!(incomingInstance instanceof ObjectNode incomingObjectNode))
			{
				throw new AssertionError(this.getJsonTypeError("object", incomingInstance));
			}

			return JsonDataTypeValueVisitor.extractDataTypePropertyFromJson(keyProperty, incomingObjectNode);
		}

		Pair<AssociationEnd, DataTypeProperty> pair = keysMatchingThisForeignKey.keyValuesView().getOnly();
		DataTypeProperty referencedKey = pair.getTwo();
		JsonNode reference = incomingInstance.path(pair.getOne().getName());
		if (reference.isMissingNode() || reference.isNull())
		{
			return null;
		}

		if (referencedKey == keyProperty)
		{
			// A foreign key to its own class
			if (!(reference instanceof ObjectNode referenceObjectNode))
			{
				throw new AssertionError(this.getJsonTypeError("object", reference));
			}

			return JsonDataTypeValueVisitor.extractDataTypePropertyFromJson(referencedKey, referenceObjectNode);
		}

		// The referenced key can itself be a foreign key, so recurse into the nested reference
		return this.getIncomingKeyValue(referencedKey, referencedKey.getKeysMatchingThisForeignKey(), reference);
	}

	private void reportDuplicateKeys(@Nonnull AssociationEnd associationEnd, @Nonnull ImmutableList<Object> keys)
	{
		String error = String.format(
			"Error at %s. Expected unique keys for the children of association end '%s' but got duplicate key %s.",
			this.getContextString(),
			associationEnd,
			keys
		);
		this.errors.add(error);
	}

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
					this.reportMissingKey(pair.getTwo(), null);
				}
				return result;
			}

			this.reportMissingKey(keyProperty, null);
			return null;
		}

		if (jsonNode instanceof ObjectNode objectNode)
		{
			return this.getKeyValue(keyProperty, objectNode);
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

	private String getJsonTypeError(@Nonnull String expectedType, @Nonnull JsonNode jsonNode)
	{
		return "Error at %s. Expected json %s but value was %s. %s must run first, and its errors must stop the request.".formatted(
			this.getContextString(),
			expectedType,
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT),
			ObjectNodeTypeCheckingValidator.class.getCanonicalName()
		);
	}
}
