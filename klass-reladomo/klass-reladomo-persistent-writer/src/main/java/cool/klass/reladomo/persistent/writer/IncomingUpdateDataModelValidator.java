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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.data.store.DataStore;
import cool.klass.deserializer.json.AssertValuesMatchPropertyVisitor;
import cool.klass.deserializer.json.JsonDataTypeValueVisitor;
import cool.klass.deserializer.json.JsonKeyReader;
import cool.klass.deserializer.json.OperationMode;
import cool.klass.deserializer.json.RequiredPropertiesValidator;
import cool.klass.deserializer.json.context.ContextNode;
import cool.klass.deserializer.json.context.ContextStack;
import cool.klass.deserializer.json.type.IncomingTypeResolver;
import cool.klass.deserializer.json.type.ObjectNodeTypeCheckingValidator;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PropertyVisitor;
import org.eclipse.collections.api.bag.Bag;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.list.mutable.ListAdapter;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.impl.utility.ListIterate;

public class IncomingUpdateDataModelValidator
	extends AbstractIncomingDataModelValidator
{
	@Nonnull
	protected final OperationMode operationMode;

	@Nonnull
	protected final Object persistentInstance;

	protected final boolean isInComposite;

	@Nonnull
	private final Klass declaredClass;

	private final boolean isTypeChanged;

	public IncomingUpdateDataModelValidator(
		@Nonnull DataStore dataStore,
		@Nonnull Optional<Klass> userKlass,
		@Nonnull Klass klass,
		@Nonnull OperationMode operationMode,
		@Nonnull MutationContext mutationContext,
		@Nonnull Object persistentInstance,
		@Nonnull ObjectNode objectNode,
		@Nonnull MutableList<String> errors,
		@Nonnull MutableList<String> warnings,
		@Nonnull ContextStack contextStack,
		@Nonnull Optional<AssociationEnd> pathHere,
		boolean isRoot,
		boolean isInComposite
	)
	{
		super(
			dataStore,
			userKlass,
			klass,
			mutationContext,
			objectNode,
			errors,
			warnings,
			contextStack,
			pathHere,
			isRoot
		);
		this.declaredClass = Objects.requireNonNull(klass);
		this.operationMode = Objects.requireNonNull(operationMode);
		Optional<Object> concreteInstance =
			klass == this.klass ?
				Optional.of(persistentInstance) :
				Optional.ofNullable(dataStore.getSubClass(persistentInstance, klass, this.klass));
		this.isTypeChanged = concreteInstance.isEmpty();
		this.persistentInstance = concreteInstance.orElse(persistentInstance);
		this.isInComposite = isInComposite;
	}

	public static void validate(
		@Nonnull DataStore dataStore,
		@Nonnull Optional<Klass> userKlass,
		@Nonnull Klass klass,
		@Nonnull OperationMode operationMode,
		@Nonnull MutationContext mutationContext,
		@Nonnull Object persistentInstance,
		@Nonnull ObjectNode objectNode,
		@Nonnull MutableList<String> errors,
		@Nonnull MutableList<String> warnings
	)
	{
		if (IncomingTypeResolver.isTypeNameMissing(klass, objectNode))
		{
			IncomingUpdateDataModelValidator.setExistingTypeName(dataStore, klass, persistentInstance, objectNode);
			ObjectNodeTypeCheckingValidator.validate(errors, objectNode, klass);
			RequiredPropertiesValidator.validate(errors, warnings, klass, objectNode, operationMode);
			if (errors.notEmpty() || warnings.notEmpty())
			{
				return;
			}
		}

		var validator = new IncomingUpdateDataModelValidator(
			dataStore,
			userKlass,
			klass,
			operationMode,
			mutationContext,
			persistentInstance,
			objectNode,
			errors,
			warnings,
			new ContextStack(errors, warnings),
			Optional.empty(),
			true,
			true
		);
		validator.validate();
	}

	@Override
	public void validate()
	{
		if (!this.isTypeChanged)
		{
			super.validate();
			return;
		}

		if (this.isRoot)
		{
			this.contextStack.runWithContext(new ContextNode(this.declaredClass), this::handleTypeChanged);
		}
		else
		{
			this.handleTypeChanged();
		}
	}

	private static void setExistingTypeName(
		@Nonnull DataStore dataStore,
		@Nonnull Klass declaredClass,
		@Nonnull Object persistentInstance,
		@Nonnull ObjectNode objectNode
	)
	{
		Klass existingClass = dataStore.getMostSpecificSubclass(persistentInstance, declaredClass);
		objectNode.put(IncomingTypeResolver.TYPE_NAME_FIELD, existingClass.getFullyQualifiedName());
	}

	private void handleTypeChanged()
	{
		String error = String.format(
			"Error at %s. Expected '%s' to be %s, the type of the existing object, but got %s. An object cannot change its type.",
			this.getContextString(),
			IncomingTypeResolver.TYPE_NAME_FIELD,
			this.dataStore.getMostSpecificSubclass(this.persistentInstance, this.declaredClass).getFullyQualifiedName(),
			this.objectNode.path(IncomingTypeResolver.TYPE_NAME_FIELD)
		);
		this.errors.add(error);
	}

	// region DataTypeProperties
	@Override
	protected void handleDataTypePropertyInsideProjection(@Nonnull DataTypeProperty dataTypeProperty)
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

	private void handleAuditProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		this.checkPropertyMatchesIfPresent(dataTypeProperty, "user id");
	}

	private void checkPropertyMatchesIfPresent(@Nonnull DataTypeProperty dataTypeProperty, @Nonnull String propertyKind)
	{
		this.contextStack.push(new ContextNode(dataTypeProperty));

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

		Object persistentValue = this.dataStore.getDataTypeProperty(this.persistentInstance, this.klass, property);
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

	// endregion

	// region AssociationEnds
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
			this.operationMode,
			this.mutationContext,
			persistentInstance,
			objectNode,
			this.errors,
			this.warnings,
			// Yeah?
			this.contextStack,
			Optional.of(associationEnd),
			false,
			this.isInComposite && associationEnd.isOwned()
		);
		validator.validate();
	}

	@Override
	protected void handleOutsideCompositeReferenceProperty(@Nonnull AssociationEnd associationEnd)
	{
		Multiplicity multiplicity = associationEnd.getMultiplicity();
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		if (childJsonNode.isMissingNode() || childJsonNode.isNull())
		{
			this.handleNullOutsideComposite(associationEnd, childJsonNode);
			return;
		}

		if (multiplicity.isToOne())
		{
			this.handleToOneOutsideComposite(associationEnd, childJsonNode);
		}
		else
		{
			this.handleToManyOutsideComposite(associationEnd, childJsonNode);
		}
	}

	@Override
	protected void handleVersionAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		this.contextStack.push(new ContextNode(associationEnd));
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
				if (this.isInComposite && this.klass.getKeyProperties().noneSatisfy(DataTypeProperty::isID))
				{
					this.handleErrorIfAbsent(associationEnd, "version");
				}
				return;
			}

			Object childPersistentInstance = this.dataStore.getToOne(
				this.persistentInstance,
				this.klass,
				associationEnd
			);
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

	@Override
	protected void handleOwnedToOne(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode childJsonNode = this.objectNode.path(associationEnd.getName());

		this.contextStack.push(new ContextNode(associationEnd));

		try
		{
			if (childJsonNode instanceof ObjectNode childObjectNode)
			{
				Object childPersistentInstance = this.dataStore.getToOne(
					this.persistentInstance,
					this.klass,
					associationEnd
				);
				if (childPersistentInstance == null)
				{
					// The child does not exist yet, so the update creates it
					this.hasRequiredProperties(associationEnd, childObjectNode, OperationMode.CREATE);
					return;
				}

				if (
					this.setExistingTypeNameAndTypeCheck(associationEnd, childObjectNode, childPersistentInstance) &&
					this.hasRequiredProperties(associationEnd, childObjectNode, this.operationMode)
				)
				{
					this.handleAssociationEnd(associationEnd, childObjectNode, childPersistentInstance);
				}
			}
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	private boolean setExistingTypeNameAndTypeCheck(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ObjectNode childObjectNode,
		@Nonnull Object childPersistentInstance
	)
	{
		Klass declaredClass = associationEnd.getType();
		if (!this.isInComposite || !IncomingTypeResolver.isTypeNameMissing(declaredClass, childObjectNode))
		{
			return true;
		}

		IncomingUpdateDataModelValidator.setExistingTypeName(
			this.dataStore,
			declaredClass,
			childPersistentInstance,
			childObjectNode
		);
		var validator = new ObjectNodeTypeCheckingValidator(this.contextStack, declaredClass, childObjectNode, true);
		return this.contextStack.runsWithoutError(validator::validateIncomingData);
	}

	@Override
	protected void handleOwnedToMany(@Nonnull AssociationEnd associationEnd)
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
			.flatCollect((optionalKeys) -> optionalKeys.stream().toList())
			.toBag();

		for (var index = 0; index < incomingChildInstances.size(); index++)
		{
			this.contextStack.push(new ContextNode(associationEnd, index));

			try
			{
				JsonNode childJsonNode = incomingChildInstances.path(index);
				incomingKeys
					.get(index)
					.ifPresentOrElse(
						(keysFromJsonNode) ->
							this.handleOwnedChild(
								associationEnd,
								childJsonNode,
								keysFromJsonNode,
								incomingKeyCounts,
								persistentChildInstancesByKey
							),
						() -> this.handleOwnedChildWithoutKey(associationEnd, childJsonNode)
					);
			}
			finally
			{
				this.contextStack.pop();
			}
		}
	}

	/**
	 * Reports what the json of an owned child lacks or should not have in the given mode, and returns whether it reported no error.
	 * RequiredPropertiesValidator leaves such a child of a replace or a patch to this validator, because only the data store shows whether the child exists and so whether it is created or updated.
	 * The validators that query the data store only see a child that has no error here.
	 */
	private boolean hasRequiredProperties(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ObjectNode childObjectNode,
		@Nonnull OperationMode childOperationMode
	)
	{
		if (!this.isInComposite)
		{
			// RequiredPropertiesValidator already validated everything inside a reference to an object outside the composite
			return true;
		}

		var validator = new RequiredPropertiesValidator(
			this.contextStack,
			associationEnd.getType(),
			childObjectNode,
			childOperationMode,
			Optional.of(associationEnd),
			false,
			true
		);
		return validator.validate();
	}

	private void handleOwnedChildWithoutKey(@Nonnull AssociationEnd associationEnd, @Nonnull JsonNode childJsonNode)
	{
		if (this.jsonNodeNeedsIdInferredOnInsert(childJsonNode, associationEnd))
		{
			// The id is inferred on insert, and RequiredPropertiesValidator already validated the child as a creation
			return;
		}

		// A child without all of its keys cannot be looked up, so it is validated in the mode of its parent, which reports the missing key
		if (this.hasRequiredProperties(associationEnd, (ObjectNode) childJsonNode, this.operationMode))
		{
			throw this.getMissingKeyAssertion(associationEnd, childJsonNode);
		}
	}

	private void handleOwnedChild(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode,
		@Nonnull ImmutableList<Object> keysFromJsonNode,
		@Nonnull Bag<ImmutableList<Object>> incomingKeyCounts,
		@Nonnull MapIterable<ImmutableList<Object>, Object> persistentChildInstancesByKey
	)
	{
		if (!(childJsonNode instanceof ObjectNode childObjectNode))
		{
			throw new AssertionError(this.getJsonTypeError("object", childJsonNode));
		}

		if (incomingKeyCounts.occurrencesOf(keysFromJsonNode) > 1)
		{
			throw this.getDuplicateKeysAssertion(associationEnd, keysFromJsonNode);
		}

		Object childPersistentInstance = persistentChildInstancesByKey.get(keysFromJsonNode);
		if (childPersistentInstance == null)
		{
			if (!this.hasRequiredProperties(associationEnd, childObjectNode, OperationMode.CREATE))
			{
				return;
			}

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
		else if (
			this.setExistingTypeNameAndTypeCheck(associationEnd, childObjectNode, childPersistentInstance) &&
			this.hasRequiredProperties(associationEnd, childObjectNode, this.operationMode)
		)
		{
			this.handleAssociationEnd(associationEnd, childObjectNode, childPersistentInstance);
		}
	}

	private void handleNullOutsideComposite(@Nonnull AssociationEnd associationEnd, @Nonnull JsonNode jsonNode)
	{
		if (
			!jsonNode.isNull() ||
			this.operationMode != OperationMode.REPLACE ||
			!this.isInComposite ||
			!associationEnd.isFinal() ||
			associationEnd.isRequired() ||
			!this.dataStore.isToOnePopulated(this.persistentInstance, this.klass, associationEnd)
		)
		{
			return;
		}

		this.contextStack.push(new ContextNode(associationEnd));
		try
		{
			String error = String.format(
				"Error at %s. Expected no change to final association end '%s' but value was null.",
				this.getContextString(),
				associationEnd
			);
			this.errors.add(error);
		}
		finally
		{
			this.contextStack.pop();
		}
	}

	public void handleToOneOutsideComposite(@Nonnull AssociationEnd associationEnd, JsonNode jsonNode)
	{
		this.contextStack.push(new ContextNode(associationEnd));
		try
		{
			if (jsonNode instanceof ObjectNode objectNode && associationEnd.hasRealKeys())
			{
				Optional<ImmutableList<Object>> optionalKeys = this.getKeysFromJsonNode(
					objectNode,
					associationEnd,
					this.objectNode
				);
				ImmutableList<Object> keys = optionalKeys.orElseThrow(() ->
					this.getMissingKeyAssertion(associationEnd, objectNode)
				);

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
				if (this.changesFinalReference(associationEnd, childPersistentInstance))
				{
					String error = String.format(
						"Error at %s. Expected no change to the final foreign keys of association end '%s' but got key %s.",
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

	private boolean changesFinalReference(@Nonnull AssociationEnd associationEnd, @Nonnull Object incomingInstance)
	{
		return this.klass
			.getDataTypeProperties()
			.select(DataTypeProperty::isFinal)
			.selectWith(DataTypeProperty::isForeignKeyOf, associationEnd)
			.anySatisfy((foreignKey) -> this.changesForeignKey(associationEnd, foreignKey, incomingInstance));
	}

	private boolean changesForeignKey(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull DataTypeProperty foreignKey,
		@Nonnull Object incomingInstance
	)
	{
		DataTypeProperty key = foreignKey.getKeysMatchingThisForeignKey().get(associationEnd);
		Object incomingValue = this.dataStore.getDataTypeProperty(incomingInstance, associationEnd.getType(), key);
		Object persistentValue = this.dataStore.getDataTypeProperty(this.persistentInstance, this.klass, foreignKey);
		return !incomingValue.equals(persistentValue);
	}

	public void handleToManyOutsideComposite(@Nonnull AssociationEnd associationEnd, JsonNode incomingChildInstances)
	{
		if (!(incomingChildInstances instanceof ArrayNode))
		{
			this.contextStack.push(new ContextNode(associationEnd));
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
			.flatCollect((optionalKeys) -> optionalKeys.stream().toList())
			.toBag();

		for (var index = 0; index < incomingChildInstances.size(); index++)
		{
			this.contextStack.push(new ContextNode(associationEnd, index));

			try
			{
				JsonNode childJsonNode = incomingChildInstances.path(index);
				ImmutableList<Object> keysFromJsonNode = incomingKeys
					.get(index)
					.orElseThrow(() -> this.getUnownedChildWithoutKeyAssertion(associationEnd, childJsonNode));

				if (incomingKeyCounts.occurrencesOf(keysFromJsonNode) > 1)
				{
					throw this.getDuplicateKeysAssertion(associationEnd, keysFromJsonNode);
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

	@Nonnull
	private MapIterable<ImmutableList<Object>, Object> getPersistentChildInstancesByKey(
		@Nonnull MapIterable<ImmutableList<Object>, JsonNode> incomingChildInstancesByKey,
		@Nonnull AssociationEnd associationEnd
	)
	{
		List<Object> persistentChildInstances = this.dataStore.getToMany(
			this.persistentInstance,
			this.klass,
			associationEnd
		);
		MutableList<Object> nonTerminatedPersistentChildInstances = ListAdapter.adapt(persistentChildInstances).reject(
			(persistentChildInstance) ->
				this.needsTermination(persistentChildInstance, associationEnd.getType(), incomingChildInstancesByKey)
		);
		MapIterable<ImmutableList<Object>, Object> result = this.indexPersistentInstances(
			nonTerminatedPersistentChildInstances,
			associationEnd.getType()
		);
		this.deepFetchSubClasses(
			persistentChildInstances,
			associationEnd.getType(),
			result,
			incomingChildInstancesByKey
		);
		return result;
	}

	private void deepFetchSubClasses(
		@Nonnull List<Object> persistentChildInstances,
		@Nonnull Klass declaredClass,
		@Nonnull MapIterable<ImmutableList<Object>, Object> persistentChildInstancesByKey,
		@Nonnull MapIterable<ImmutableList<Object>, JsonNode> incomingChildInstancesByKey
	)
	{
		MutableSet<Klass> incomingClasses = Sets.mutable.empty();
		for (ImmutableList<Object> keys : persistentChildInstancesByKey.keysView())
		{
			JsonNode incomingChildInstance = incomingChildInstancesByKey.get(keys);
			if (incomingChildInstance != null)
			{
				incomingClasses.add(IncomingTypeResolver.resolve(declaredClass, incomingChildInstance));
			}
		}
		incomingClasses.remove(declaredClass);
		for (Klass incomingClass : incomingClasses)
		{
			this.dataStore.deepFetchSubClass(persistentChildInstances, declaredClass, incomingClass);
		}
	}

	/**
	 * Returns the key of each incoming child, by index.
	 * A child whose id is inferred on insert, or that lacks a key, has an empty entry.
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
					this.getKeysFromJsonNode(incomingInstance, associationEnd, this.objectNode)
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
			.collect((keyProperty) -> this.dataStore.getDataTypeProperty(persistentInstance, klass, keyProperty));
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
		// A missing key is handled, and a duplicate key is asserted on, with its context by the caller's loop over the incoming children
		incomingKeys.forEachWithIndex((optionalKeys, index) ->
			optionalKeys.ifPresent((keys) -> result.getIfAbsentPut(keys, incomingInstances.path(index)))
		);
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

		if (associationEnd.hasForeignKey(keyProperty))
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

	private AssertionError getMissingKeyAssertion(@Nonnull AssociationEnd associationEnd, @Nonnull JsonNode jsonNode)
	{
		DataTypeProperty keyProperty = associationEnd
			.getType()
			.getKeyProperties()
			.detect((each) -> this.getKeyFromJsonNode(each, jsonNode, associationEnd, this.objectNode).isEmpty());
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

	private void reportOmittedChildren(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull MapIterable<ImmutableList<Object>, JsonNode> incomingChildInstancesByKey
	)
	{
		// PersistentSynchronizer only updates the existing children of an unowned association end
		List<Object> persistentChildInstances = this.dataStore.getToMany(
			this.persistentInstance,
			this.klass,
			associationEnd
		);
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

	private AssertionError getUnownedChildWithoutKeyAssertion(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode
	)
	{
		if (!this.jsonNodeNeedsIdInferredOnInsert(childJsonNode, associationEnd))
		{
			return this.getMissingKeyAssertion(associationEnd, childJsonNode);
		}

		// PersistentSynchronizer only updates the existing children of an unowned association end
		String error = String.format(
			"Error at %s. Expected an existing child for unowned association end '%s' but got one without a key. %s must run first, and its errors must stop the request.",
			this.getContextString(),
			associationEnd,
			RequiredPropertiesValidator.class.getCanonicalName()
		);
		return new AssertionError(error);
	}

	private AssertionError getDuplicateKeysAssertion(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ImmutableList<Object> keys
	)
	{
		String error = String.format(
			"Error at %s. Expected unique keys for the children of association end '%s' but got duplicate key %s. %s must run first, and its errors must stop the request.",
			this.getContextString(),
			associationEnd,
			keys,
			RequiredPropertiesValidator.class.getCanonicalName()
		);
		return new AssertionError(error);
	}

	private Optional<ImmutableList<Object>> getKeysFromJsonNode(
		@Nonnull JsonNode jsonNode,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode parentJsonNode
	)
	{
		Klass type = associationEnd.getType();
		ImmutableList<DataTypeProperty> keyProperties = type.getKeyProperties();
		ImmutableList<Object> keys = keyProperties.flatCollect((keyProperty) ->
			this.getKeyFromJsonNode(keyProperty, jsonNode, associationEnd, parentJsonNode).stream().toList()
		);
		return Optional.of(keys).filter((each) -> each.size() == keyProperties.size());
	}

	private Optional<Object> getKeyFromJsonNode(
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
			Object result = this.dataStore.getDataTypeProperty(
				this.persistentInstance,
				this.klass,
				oppositeForeignKeys
			);
			return Optional.of(result);
		}

		// The caller asserts that the json validation rejected a missing key
		return JsonKeyReader.readKey(keyProperty, jsonNode);
	}
}
