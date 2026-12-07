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
import java.util.List;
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
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.stack.MutableStack;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.impl.list.mutable.ListAdapter;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.impl.utility.ListIterate;

public class IncomingUpdateDataModelValidator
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
	protected final Object persistentInstance;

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
	protected final boolean isInProjection;

	public IncomingUpdateDataModelValidator(
		@Nonnull DataStore dataStore,
		@Nullable Klass userKlass,
		@Nonnull Klass klass,
		@Nonnull MutationContext mutationContext,
		@Nonnull Object persistentInstance,
		@Nonnull ObjectNode objectNode,
		@Nonnull MutableList<String> errors,
		@Nonnull MutableList<String> warnings,
		@Nonnull MutableStack<String> contextStack,
		@Nonnull Optional<AssociationEnd> pathHere,
		boolean isRoot,
		boolean isInProjection
	)
	{
		this.dataStore = Objects.requireNonNull(dataStore);
		this.userKlass = userKlass;
		this.klass = Objects.requireNonNull(klass);
		this.mutationContext = Objects.requireNonNull(mutationContext);
		this.persistentInstance = Objects.requireNonNull(persistentInstance);
		this.objectNode = Objects.requireNonNull(objectNode);
		this.errors = Objects.requireNonNull(errors);
		this.warnings = Objects.requireNonNull(warnings);
		this.contextStack = Objects.requireNonNull(contextStack);
		this.pathHere = Objects.requireNonNull(pathHere);
		this.isRoot = isRoot;
		this.isInProjection = isInProjection;
	}

	public static void validate(
		@Nonnull DataStore dataStore,
		@Nullable Klass userKlass,
		@Nonnull Klass klass,
		@Nonnull MutationContext mutationContext,
		@Nonnull Object persistentInstance,
		@Nonnull ObjectNode objectNode,
		@Nonnull MutableList<String> errors,
		@Nonnull MutableList<String> warnings
	)
	{
		var validator = new IncomingUpdateDataModelValidator(
			dataStore,
			userKlass,
			klass,
			mutationContext,
			persistentInstance,
			objectNode,
			errors,
			warnings,
			Stacks.mutable.empty(),
			Optional.empty(),
			true,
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
		if (dataTypeProperty.isKey())
		{
			this.handleKeyProperty(dataTypeProperty);
		}
		else if (dataTypeProperty.isTemporalInstant())
		{
			this.checkPropertyMatchesIfPresent(dataTypeProperty, "temporal");
		}
		else if (dataTypeProperty.isCreatedBy() || dataTypeProperty.isLastUpdatedBy())
		{
			if (dataTypeProperty.isForeignKey())
			{
				return;
			}
			this.handleAuditProperty(dataTypeProperty);
		}
		else if (dataTypeProperty.isCreatedOn())
		{
			this.checkPropertyMatchesIfPresent(dataTypeProperty, "created on");
		}
		else if (dataTypeProperty.isVersion())
		{
			this.checkPropertyMatchesIfPresent(dataTypeProperty, "version");
		}
		else if (dataTypeProperty.isFinal())
		{
			this.checkPropertyMatchesIfPresent(dataTypeProperty, "final");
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
		this.checkPropertyMatchesIfPresent(dataTypeProperty, "user id");
	}

	private void checkPropertyMatchesIfPresent(@Nonnull DataTypeProperty dataTypeProperty, @Nonnull String propertyKind)
	{
		this.contextStack.push(dataTypeProperty.getName());

		try
		{
			this.checkPropertyMatches(dataTypeProperty, propertyKind);
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	private void checkPropertyMatches(@Nonnull DataTypeProperty property, @Nonnull String propertyKind)
	{
		JsonNode jsonDataTypeValue = this.objectNode.path(property.getName());
		if (jsonDataTypeValue.isMissingNode())
		{
			return;
		}

		Object persistentValue = this.dataStore.getDataTypeProperty(this.persistentInstance, property);
		PropertyVisitor visitor = new AssertValuesMatchPropertyVisitor(
			jsonDataTypeValue,
			persistentValue,
			propertyKind,
			this.contextStack,
			"Error",
			this.errors
		);
		property.visit(visitor);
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
			this.handleLinks(associationEnd);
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

	private void handleAssociationEnd(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ObjectNode objectNode,
		@Nonnull Object persistentInstance
	)
	{
		var validator = new IncomingUpdateDataModelValidator(
			this.dataStore,
			this.userKlass,
			associationEnd.getType(),
			this.mutationContext,
			persistentInstance,
			objectNode,
			this.errors,
			this.warnings,
			// Yeah?
			this.contextStack,
			Optional.of(associationEnd),
			false,
			this.isInProjection && associationEnd.isOwned()
		);
		validator.validate();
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

	private void handleOutsideProjectionReferenceProperty(@Nonnull AssociationEnd associationEnd)
	{
		Multiplicity multiplicity = associationEnd.getMultiplicity();
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		if (childJsonNode.isMissingNode() || childJsonNode.isNull())
		{
			return;
		}

		if (multiplicity.isToOne())
		{
			this.handleToOneOutsideProjection(associationEnd, childJsonNode);
		}
		else
		{
			this.handleToManyOutsideProjection(associationEnd, childJsonNode);
		}
	}

	private void handleVersionAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		this.contextStack.push(associationEnd.getName());
		try
		{
			JsonNode jsonNode = this.objectNode.path(associationEnd.getName());

			if (this.persistentInstance == null)
			{
				this.handleWarnIfPresent(associationEnd, "version");
				return;
			}

			if (jsonNode.isMissingNode() || jsonNode.isNull())
			{
				if (this.isInProjection && this.klass.getKeyProperties().noneSatisfy(DataTypeProperty::isID))
				{
					this.handleErrorIfAbsent(associationEnd, "version");
				}
				return;
			}

			Object childPersistentInstance = this.dataStore.getToOne(this.persistentInstance, associationEnd);
			if (!(jsonNode instanceof ObjectNode objectNode))
			{
				return;
			}

			this.handleAssociationEnd(associationEnd, objectNode, childPersistentInstance);
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	private void handleErrorIfAbsent(@Nonnull AssociationEnd associationEnd, String propertyKind)
	{
		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());
		if (!jsonNode.isMissingNode() && !jsonNode.isNull())
		{
			return;
		}

		String error = String.format(
			"Error at %s. Expected value for %s property '%s.%s: %s[%s]' but value was %s.",
			this.getContextString(),
			propertyKind,
			associationEnd.getOwningClassifier().getName(),
			associationEnd.getName(),
			associationEnd.getType(),
			associationEnd.getMultiplicity().getPrettyName(),
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT)
		);
		this.errors.add(error);
	}

	private void handleWarnIfPresent(@Nonnull AssociationEnd property, String propertyKind)
	{
		JsonNode jsonNode = this.objectNode.path(property.getName());
		if (jsonNode.isMissingNode())
		{
			return;
		}

		String jsonNodeString = jsonNode.isNull() ? "" : ": " + jsonNode;
		String warning = String.format(
			"Warning at %s. Didn't expect to receive value for %s association end '%s.%s: %s[%s]' but value was %s%s.",
			this.getContextString(),
			propertyKind,
			property.getOwningClassifier().getName(),
			property.getName(),
			property.getType(),
			property.getMultiplicity().getPrettyName(),
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT),
			jsonNodeString
		);
		this.warnings.add(warning);
	}

	private boolean isBackward(@Nonnull AssociationEnd associationEnd)
	{
		return this.pathHere.equals(Optional.of(associationEnd.getOpposite()));
	}

	public void handleOwnedToOne(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		String associationEndName = associationEnd.getName();
		this.contextStack.push(associationEndName);

		try
		{
			if (childJsonNode instanceof ObjectNode childObjectNode)
			{
				Object childPersistentInstance = this.dataStore.getToOne(this.persistentInstance, associationEnd);
				if (childPersistentInstance == null)
				{
					// TODO: This is a workaround for a bug and should be revisited to see if it still applies in the happy path. The bug started with an association between Owner[1..1] and Details[1..1] owned. The database wound up corrupted with no row or Details. Here we're trying to validate the incoming Details json against the childPersistentInstance which is null. It's possible that this situation comes up with a nullable Details object as well.
					return;
				}
				this.handleAssociationEnd(associationEnd, childObjectNode, childPersistentInstance);
			}
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	public void handleOwnedToMany(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode incomingChildInstances = this.objectNode.path(associationEnd.getName());

		// TODO: Figure out how to recurse without checking key
		/*
        ImmutableList<JsonNode> incomingInstancesForInsert = this.filterIncomingInstancesForInsert(
                incomingChildInstances,
                associationEnd);
        */

		ImmutableList<Optional<ImmutableList<Object>>> incomingKeys = this.getIncomingKeys(
			incomingChildInstances,
			associationEnd
		);

		MapIterable<ImmutableList<Object>, JsonNode> incomingChildInstancesByKey = this.indexIncomingJsonInstances(
			incomingChildInstances,
			incomingKeys
		);

		MapIterable<ImmutableList<Object>, Object> persistentChildInstancesByKey =
			this.getPersistentChildInstancesByKey(incomingChildInstancesByKey, associationEnd);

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
				Optional<ImmutableList<Object>> optionalKeysFromJsonNode = incomingKeys.get(index);
				if (optionalKeysFromJsonNode.isEmpty())
				{
					// The child's id is inferred on insert
					continue;
				}

				ImmutableList<Object> keysFromJsonNode = optionalKeysFromJsonNode.get();
				if (keysFromJsonNode.contains(null))
				{
					this.reportMissingKeys(associationEnd, keysFromJsonNode);
					continue;
				}

				if (incomingKeyCounts.occurrencesOf(keysFromJsonNode) > 1)
				{
					this.reportDuplicateKeys(associationEnd, keysFromJsonNode);
					continue;
				}

				if (!(childJsonNode instanceof ObjectNode childObjectNode))
				{
					throw new AssertionError(this.getJsonTypeError("object", childJsonNode));
				}

				Object childPersistentInstance = persistentChildInstancesByKey.get(keysFromJsonNode);
				if (childPersistentInstance == null)
				{
					// recurse in create mode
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
				else
				{
					this.handleAssociationEnd(associationEnd, childObjectNode, childPersistentInstance);
				}
			}
			finally
			{
				this.contextStack.pop();
			}
		}
	}

	public void handleToOneOutsideProjection(@Nonnull AssociationEnd associationEnd, JsonNode jsonNode)
	{
		this.contextStack.push(associationEnd.getName());
		try
		{
			if (jsonNode instanceof ObjectNode objectNode && associationEnd.hasRealKeys())
			{
				ImmutableList<Object> keys = this.getKeysFromJsonNode(objectNode, associationEnd, this.objectNode);
				if (keys.contains(null))
				{
					this.reportMissingKeys(associationEnd, keys);
					return;
				}

				// PersistentSynchronizer points the reference at the instance with the incoming key
				MutableOrderedMap<DataTypeProperty, Object> keysByProperty = OrderedMapAdapter.adapt(
					new LinkedHashMap<>()
				);
				associationEnd
					.getType()
					.getKeyProperties()
					.forEachWithIndex((keyProperty, index) -> keysByProperty.put(keyProperty, keys.get(index)));

				Object childPersistentInstance = this.dataStore.findByKey(associationEnd.getType(), keysByProperty);
				if (childPersistentInstance == null)
				{
					String error = String.format(
						"Error at %s. Could not find existing persistent instance for association end '%s' with key %s.",
						this.getContextString(),
						associationEnd,
						keys
					);
					this.errors.add(error);
					return;
				}
				this.handleAssociationEnd(associationEnd, objectNode, childPersistentInstance);
			}
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	public void handleToManyOutsideProjection(@Nonnull AssociationEnd associationEnd, JsonNode incomingChildInstances)
	{
		if (!(incomingChildInstances instanceof ArrayNode))
		{
			this.contextStack.push(associationEnd.getName());
			throw new AssertionError(this.getJsonTypeError("array", incomingChildInstances));
		}

		ImmutableList<Optional<ImmutableList<Object>>> incomingKeys = this.getIncomingKeys(
			incomingChildInstances,
			associationEnd
		);

		MapIterable<ImmutableList<Object>, JsonNode> incomingChildInstancesByKey = this.indexIncomingJsonInstances(
			incomingChildInstances,
			incomingKeys
		);

		MapIterable<ImmutableList<Object>, Object> persistentChildInstancesByKey =
			this.getPersistentChildInstancesByKey(incomingChildInstancesByKey, associationEnd);

		this.reportOmittedChildren(associationEnd, incomingChildInstancesByKey);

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
				Optional<ImmutableList<Object>> optionalKeysFromJsonNode = incomingKeys.get(index);
				if (optionalKeysFromJsonNode.isEmpty())
				{
					// PersistentSynchronizer only updates the existing children of an unowned association end
					String error = String.format(
						"Error at %s. Expected an existing child for unowned association end '%s' but got one without a key.",
						this.getContextString(),
						associationEnd
					);
					this.errors.add(error);
					continue;
				}

				ImmutableList<Object> keysFromJsonNode = optionalKeysFromJsonNode.get();
				if (keysFromJsonNode.contains(null))
				{
					this.reportMissingKeys(associationEnd, keysFromJsonNode);
					continue;
				}

				if (incomingKeyCounts.occurrencesOf(keysFromJsonNode) > 1)
				{
					this.reportDuplicateKeys(associationEnd, keysFromJsonNode);
					continue;
				}

				if (!(childJsonNode instanceof ObjectNode childObjectNode))
				{
					throw new AssertionError(this.getJsonTypeError("object", childJsonNode));
				}

				Object childPersistentInstance = persistentChildInstancesByKey.get(keysFromJsonNode);
				if (childPersistentInstance == null)
				{
					// PersistentSynchronizer only updates the existing children of an unowned association end
					String error = String.format(
						"Error at %s. Expected an existing child for unowned association end '%s' with key %s.",
						this.getContextString(),
						associationEnd,
						keysFromJsonNode
					);
					this.errors.add(error);
				}
				else
				{
					this.handleAssociationEnd(associationEnd, childObjectNode, childPersistentInstance);
				}
			}
			finally
			{
				this.contextStack.pop();
			}
		}
	}

	/**
	 * Validates the array of references on the end of a many-to-many association that owns the links.
	 * The array decides which links exist, so a reference may name any existing instance, linked or not.
	 */
	private void handleLinks(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode incomingLinks = this.objectNode.path(associationEnd.getName());

		// RequiredPropertiesValidator reports a missing array on replace, and on patch it leaves the links unchanged
		if (incomingLinks.isMissingNode() || incomingLinks.isNull())
		{
			return;
		}

		if (!(incomingLinks instanceof ArrayNode))
		{
			this.contextStack.push(associationEnd.getName());
			throw new AssertionError(this.getJsonTypeError("array", incomingLinks));
		}

		Bag<ImmutableList<Object>> incomingKeyCounts = Lists.immutable
			.withAll(incomingLinks)
			.collect((incomingLink) -> this.getKeysFromJsonNode(incomingLink, associationEnd, this.objectNode))
			.toBag();

		for (var index = 0; index < incomingLinks.size(); index++)
		{
			String contextString = String.format("%s[%d]", associationEnd.getName(), index);
			this.contextStack.push(contextString);

			try
			{
				this.handleLink(associationEnd, incomingLinks.path(index), incomingKeyCounts);
			}
			finally
			{
				this.contextStack.pop();
			}
		}
	}

	private void handleLink(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode incomingLink,
		@Nonnull Bag<ImmutableList<Object>> incomingKeyCounts
	)
	{
		if (!(incomingLink instanceof ObjectNode incomingLinkObjectNode))
		{
			throw new AssertionError(this.getJsonTypeError("object", incomingLink));
		}

		ImmutableList<Object> keys = this.getKeysFromJsonNode(incomingLink, associationEnd, this.objectNode);
		if (keys.contains(null))
		{
			this.reportMissingKeys(associationEnd, keys);
			return;
		}

		if (incomingKeyCounts.occurrencesOf(keys) > 1)
		{
			this.reportDuplicateKeys(associationEnd, keys);
			return;
		}

		MutableOrderedMap<DataTypeProperty, Object> keysByProperty = OrderedMapAdapter.adapt(new LinkedHashMap<>());
		associationEnd
			.getType()
			.getKeyProperties()
			.forEachWithIndex((keyProperty, index) -> keysByProperty.put(keyProperty, keys.get(index)));

		Object targetPersistentInstance = this.dataStore.findByKey(associationEnd.getType(), keysByProperty);
		if (targetPersistentInstance == null)
		{
			String keysString = keysByProperty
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

		this.handleAssociationEnd(associationEnd, incomingLinkObjectNode, targetPersistentInstance);
	}

	@Nonnull
	private MapIterable<ImmutableList<Object>, Object> getPersistentChildInstancesByKey(
		@Nonnull MapIterable<ImmutableList<Object>, JsonNode> incomingChildInstancesByKey,
		@Nonnull AssociationEnd associationEnd
	)
	{
		List<Object> persistentChildInstances = this.dataStore.getToMany(this.persistentInstance, associationEnd);
		MutableList<Object> nonTerminatedPersistentChildInstances = ListAdapter.adapt(persistentChildInstances).reject(
			(persistentChildInstance) ->
				this.needsTermination(persistentChildInstance, associationEnd.getType(), incomingChildInstancesByKey)
		);
		return this.indexPersistentInstances(nonTerminatedPersistentChildInstances, associationEnd.getType());
	}

	/**
	 * Returns the key of each incoming child, by index.
	 * A child whose id is inferred on insert has no key, so its entry is empty.
	 */
	private ImmutableList<Optional<ImmutableList<Object>>> getIncomingKeys(
		JsonNode incomingChildInstances,
		AssociationEnd associationEnd
	)
	{
		return Lists.immutable
			.withAll(incomingChildInstances)
			.collect((incomingInstance) ->
				this.jsonNodeNeedsIdInferredOnInsert(incomingInstance, associationEnd) ?
					Optional.<ImmutableList<Object>>empty() :
					Optional.of(this.getKeysFromJsonNode(incomingInstance, associationEnd, this.objectNode))
			);
	}

	private boolean needsTermination(
		Object persistentChildInstance,
		@Nonnull Klass klass,
		@Nonnull MapIterable<ImmutableList<Object>, JsonNode> incomingChildInstancesByKey
	)
	{
		ImmutableList<Object> keys = this.getKeysFromPersistentInstance(persistentChildInstance, klass);
		return !incomingChildInstancesByKey.containsKey(keys);
	}

	protected ImmutableList<Object> getKeysFromPersistentInstance(Object persistentInstance, @Nonnull Klass klass)
	{
		return klass
			.getKeyProperties()
			.collect((keyProperty) -> this.dataStore.getDataTypeProperty(persistentInstance, keyProperty));
	}

	@Nonnull
	private MapIterable<ImmutableList<Object>, Object> indexPersistentInstances(
		@Nonnull List<Object> persistentInstances,
		@Nonnull Klass klass
	)
	{
		MutableOrderedMap<ImmutableList<Object>, Object> result = ListIterate.groupByUniqueKey(
			persistentInstances,
			(persistentInstance) -> this.getKeysFromPersistentInstance(persistentInstance, klass),
			OrderedMapAdapter.adapt(new LinkedHashMap<>())
		);
		return result.asUnmodifiable();
	}

	@Nonnull
	private MapIterable<ImmutableList<Object>, JsonNode> indexIncomingJsonInstances(
		@Nonnull JsonNode incomingInstances,
		@Nonnull ImmutableList<Optional<ImmutableList<Object>>> incomingKeys
	)
	{
		MutableOrderedMap<ImmutableList<Object>, JsonNode> result = OrderedMapAdapter.adapt(new LinkedHashMap<>());
		incomingKeys.forEachWithIndex((optionalKeys, index) ->
		{
			if (optionalKeys.isEmpty() || optionalKeys.get().contains(null))
			{
				// Reported with its context by the caller's loop over the incoming children
				return;
			}

			// A duplicate key is reported with its context by the caller's loop over the incoming children
			result.getIfAbsentPut(optionalKeys.get(), incomingInstances.path(index));
		});
		return result.asUnmodifiable();
	}

	private boolean jsonNodeNeedsIdInferredOnInsert(JsonNode jsonNode, @Nonnull AssociationEnd associationEnd)
	{
		return associationEnd
			.getType()
			.getKeyProperties()
			.allSatisfy((keyProperty) -> this.jsonNodeNeedsIdInferredOnInsert(keyProperty, jsonNode, associationEnd));
	}

	private boolean jsonNodeNeedsIdInferredOnInsert(
		@Nonnull DataTypeProperty keyProperty,
		JsonNode jsonNode,
		@Nonnull AssociationEnd associationEnd
	)
	{
		OrderedMap<AssociationEnd, DataTypeProperty> keyMatchingThisForeignKey =
			keyProperty.getKeysMatchingThisForeignKey();

		AssociationEnd opposite = associationEnd.getOpposite();

		if (keyMatchingThisForeignKey.containsKey(opposite))
		{
			return false;
		}

		if (keyMatchingThisForeignKey.notEmpty())
		{
			if (keyMatchingThisForeignKey.size() != 1)
			{
				throw new AssertionError();
			}

			return false;
		}

		if (!(jsonNode instanceof ObjectNode jsonObjectNode))
		{
			throw new AssertionError(this.getJsonTypeError("object", jsonNode));
		}

		return JsonDataTypeValueVisitor.dataTypePropertyIsNullInJson(keyProperty, jsonObjectNode);
	}

	private void reportMissingKeys(@Nonnull AssociationEnd associationEnd, @Nonnull ImmutableList<Object> keys)
	{
		associationEnd
			.getType()
			.getKeyProperties()
			.forEachWithIndex((keyProperty, index) ->
			{
				if (keys.get(index) != null)
				{
					return;
				}

				String error = String.format(
					"Error at %s. Expected value for key property '%s.%s: %s%s' but value was %s.",
					this.getContextString(),
					keyProperty.getOwningClassifier().getName(),
					keyProperty.getName(),
					keyProperty.getType(),
					keyProperty.isOptional() ? "?" : "",
					null
				);
				this.errors.add(error);
			});
	}

	private void reportOmittedChildren(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull MapIterable<ImmutableList<Object>, JsonNode> incomingChildInstancesByKey
	)
	{
		// PersistentSynchronizer only updates the existing children of an unowned association end
		List<Object> persistentChildInstances = this.dataStore.getToMany(this.persistentInstance, associationEnd);
		for (Object persistentChildInstance : persistentChildInstances)
		{
			ImmutableList<Object> keys = this.getKeysFromPersistentInstance(
				persistentChildInstance,
				associationEnd.getType()
			);
			if (incomingChildInstancesByKey.containsKey(keys))
			{
				continue;
			}

			String error = String.format(
				"Error at %s.%s. Expected every existing child of unowned association end '%s' but the child with key %s was missing.",
				this.getContextString(),
				associationEnd.getName(),
				associationEnd,
				keys
			);
			this.errors.add(error);
		}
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

	private ImmutableList<Object> getKeysFromJsonNode(
		@Nonnull JsonNode jsonNode,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode parentJsonNode
	)
	{
		Klass type = associationEnd.getType();
		ImmutableList<DataTypeProperty> keyProperties = type.getKeyProperties();
		return keyProperties.collect((keyProperty) ->
			this.getKeyFromJsonNode(keyProperty, jsonNode, associationEnd, parentJsonNode)
		);
	}

	@Nullable
	private Object getKeyFromJsonNode(
		@Nonnull DataTypeProperty keyProperty,
		@Nonnull JsonNode jsonNode,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode parentJsonNode
	)
	{
		OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey =
			keyProperty.getKeysMatchingThisForeignKey();

		AssociationEnd opposite = associationEnd.getOpposite();

		DataTypeProperty oppositeForeignKeys = keysMatchingThisForeignKey.get(opposite);

		if (oppositeForeignKeys != null)
		{
			Object result = this.dataStore.getDataTypeProperty(this.persistentInstance, oppositeForeignKeys);
			return Objects.requireNonNull(result);
		}

		if (keysMatchingThisForeignKey.notEmpty())
		{
			if (keysMatchingThisForeignKey.size() != 1)
			{
				throw new AssertionError();
			}

			Pair<AssociationEnd, DataTypeProperty> pair = keysMatchingThisForeignKey.keyValuesView().getOnly();

			AssociationEnd foreignKeyAssociation = pair.getOne();
			String foreignKeyAssociationName = foreignKeyAssociation.getName();
			JsonNode childNode = jsonNode.path(foreignKeyAssociationName);
			if (childNode instanceof ObjectNode objectNode)
			{
				Object result = PersistentSynchronizer.extractKeyFromJson(pair.getTwo(), objectNode);
				return Objects.requireNonNull(result);
			}
			if (childNode.isMissingNode() || childNode.isNull())
			{
				// The key is a foreign key, so its value has to come from the nested reference
				return null;
			}
			throw new AssertionError(childNode.getClass().getCanonicalName());
		}

		if (jsonNode instanceof ObjectNode objectNode)
		{
			// The json validation does not require a generated id on every reference, so the caller reports a missing key
			return JsonDataTypeValueVisitor.extractDataTypePropertyFromJson(keyProperty, objectNode);
		}

		throw new AssertionError();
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
