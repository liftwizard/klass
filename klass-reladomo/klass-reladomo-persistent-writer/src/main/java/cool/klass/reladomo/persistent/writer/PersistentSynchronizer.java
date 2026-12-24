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

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.data.store.DataStore;
import cool.klass.deserializer.json.JsonDataTypeValueVisitor;
import cool.klass.deserializer.json.JsonKeyReader;
import cool.klass.deserializer.json.OperationMode;
import cool.klass.deserializer.json.RequiredPropertiesValidator;
import cool.klass.deserializer.json.type.IncomingTypeResolver;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.partition.list.PartitionImmutableList;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.map.mutable.MapAdapter;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.impl.utility.ListIterate;

public abstract class PersistentSynchronizer
{
	@Nonnull
	protected final MutationContext mutationContext;

	@Nonnull
	protected final DataStore dataStore;

	protected PersistentSynchronizer(@Nonnull MutationContext mutationContext, @Nonnull DataStore dataStore)
	{
		this.mutationContext = Objects.requireNonNull(mutationContext);
		this.dataStore = Objects.requireNonNull(dataStore);
	}

	protected abstract boolean shouldWriteKey();

	protected abstract boolean shouldWriteId();

	public boolean synchronize(@Nonnull Klass klass, Object persistentInstance, @Nonnull ObjectNode incomingJson)
	{
		return this.runInTransaction(() ->
			this.synchronizeInTransaction(klass, Optional.empty(), persistentInstance, incomingJson)
		);
	}

	protected <Result> Result runInTransaction(Supplier<Result> command)
	{
		return this.dataStore.runInTransaction((transaction) ->
		{
			Instant transactionTime = this.mutationContext.getTransactionTime();
			long transactionTimeMillis = transactionTime.toEpochMilli();
			transaction.setSystemTime(transactionTimeMillis);

			return command.get();
		});
	}

	/**
	 * Synchronizes one row and the rows it owns, in foreign key order.
	 * A new row is inserted by {@link #insertIfNew(Object, Klass)} once its own properties and the foreign keys it holds are written, after the rows it references and before the rows that reference it.
	 */
	protected boolean synchronizeInTransaction(
		@Nonnull Klass declaredClass,
		@Nonnull Optional<AssociationEnd> pathHere,
		Object declaredInstance,
		@Nonnull ObjectNode incomingJson
	)
	{
		Klass klass = IncomingTypeResolver.resolve(declaredClass, incomingJson);
		Object persistentInstance =
			klass == declaredClass ?
				declaredInstance :
				this.dataStore.getSubClass(declaredInstance, declaredClass, klass);
		if (persistentInstance == null)
		{
			String detailMessage = String.format(
				"Expected %s to be an instance of %s. Should have been reported by %s.",
				declaredInstance,
				klass,
				IncomingUpdateDataModelValidator.class.getCanonicalName()
			);
			throw new AssertionError(detailMessage);
		}

		var propertyMutationOccurred = false;
		if (!this.isRestrictedFromWriting(klass))
		{
			propertyMutationOccurred |= this.synchronizeDataTypeProperties(klass, persistentInstance, incomingJson);
		}

		PartitionImmutableList<AssociationEnd> associationEndsByForeignKeySide = klass
			.getAssociationEnds()
			.reject((associationEnd) -> pathHere.equals(Optional.of(associationEnd.getOpposite())))
			.reject(AssociationEnd::isVersion)
			.reject(AssociationEnd::isAudit)
			.reject((associationEnd) -> associationEnd.getUnfilteredEndWithSameForeignKey().isPresent())
			.partition(AssociationEnd::holdsForeignKey);

		boolean associatedMutationOccurred = this.synchronizeAssociationEnds(
			associationEndsByForeignKeySide.getSelected(),
			persistentInstance,
			klass,
			incomingJson
		);

		this.synchronizeLastUpdatedByProperty(klass, persistentInstance, propertyMutationOccurred);

		this.insertIfNew(persistentInstance, klass);

		associatedMutationOccurred |= this.synchronizeAssociationEnds(
			associationEndsByForeignKeySide.getRejected(),
			persistentInstance,
			klass,
			incomingJson
		);
		boolean mutationOccurred = propertyMutationOccurred || associatedMutationOccurred;

		if (mutationOccurred)
		{
			// TODO: Bump version number and version audit properties
			klass
				.getVersionProperty()
				.ifPresent((associationEnd) -> this.handleVersion(associationEnd, persistentInstance, klass));
		}

		return mutationOccurred;
	}

	protected abstract void synchronizeLastUpdatedByProperty(
		@Nonnull Klass klass,
		Object persistentInstance,
		boolean propertyMutationOccurred
	);

	protected void synchronizeLastUpdatedByProperty(Klass klass, Object persistentInstance)
	{
		Optional<PrimitiveProperty> lastUpdatedByProperty = klass.getLastUpdatedByProperty();
		lastUpdatedByProperty.ifPresent((primitiveProperty) ->
		{
			Optional<String> optionalUserId = this.mutationContext.getUserId();
			String userId = optionalUserId.orElseThrow(() -> new AssertionError(primitiveProperty));
			this.dataStore.setDataTypeProperty(persistentInstance, klass, primitiveProperty, userId);
		});
	}

	/**
	 * Inserts the row when this synchronizer creates rows, and does nothing when it updates existing rows.
	 */
	protected abstract void insertIfNew(Object persistentInstance, @Nonnull Klass klass);

	// region DataTypeProperties
	private boolean isRestrictedFromWriting(@Nonnull Klass klass)
	{
		return klass.isTransient() || klass.getVersionedProperty().isPresent();
	}

	protected boolean synchronizeDataTypeProperties(
		@Nonnull Klass klass,
		Object persistentInstance,
		@Nonnull ObjectNode incomingJson
	)
	{
		ImmutableList<DataTypeProperty> dataTypeProperties = klass.getDataTypeProperties();
		ImmutableList<DataTypeProperty> simpleDataTypeProperties = dataTypeProperties.reject(
			this::shouldSkipDataTypeProperty
		);

		this.validateSetIdDataTypeProperties(klass, persistentInstance);

		var mutationOccurred = false;
		for (DataTypeProperty dataTypeProperty : simpleDataTypeProperties)
		{
			mutationOccurred |= this.synchronizeDataTypeProperty(
				dataTypeProperty,
				persistentInstance,
				klass,
				incomingJson
			);
		}

		this.synchronizeCreatedDataTypeProperties(klass, persistentInstance);

		return mutationOccurred;
	}

	protected abstract void validateSetIdDataTypeProperties(Klass klass, Object persistentInstance);

	protected abstract void synchronizeCreatedDataTypeProperties(Klass klass, Object persistentInstance);

	protected boolean synchronizeDataTypeProperty(
		@Nonnull DataTypeProperty dataTypeProperty,
		Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull ObjectNode incomingJson
	)
	{
		Object newValue = this.mutationContext
			.getPropertyDataFromUrl()
			.getIfAbsent(dataTypeProperty, () ->
				JsonDataTypeValueVisitor.extractDataTypePropertyFromJson(
					dataTypeProperty,
					incomingJson,
					Optional.of(this.mutationContext.getTransactionTime())
				)
			);
		return this.dataStore.setDataTypeProperty(persistentInstance, klass, dataTypeProperty, newValue);
	}

	private boolean shouldSkipDataTypeProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		return (
			dataTypeProperty.isForeignKey() ||
			dataTypeProperty.isAudit() ||
			dataTypeProperty.isTemporal() ||
			dataTypeProperty.isComputed() ||
			(dataTypeProperty.isKey() && !this.shouldWriteKey()) ||
			(dataTypeProperty.isID() && !this.shouldWriteId())
		);
	}

	// endregion

	// region AssociationEnds
	private boolean synchronizeAssociationEnds(
		@Nonnull ImmutableList<AssociationEnd> associationEnds,
		Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull ObjectNode incomingObjectNode
	)
	{
		PartitionImmutableList<AssociationEnd> forwardOwnedAssociationEnds = associationEnds.partition(
			AssociationEnd::isOwned
		);

		var mutationOccurred = false;
		for (AssociationEnd associationEnd : forwardOwnedAssociationEnds.getSelected())
		{
			Multiplicity multiplicity = associationEnd.getMultiplicity();

			JsonNode jsonNode = incomingObjectNode.path(associationEnd.getName());
			if (multiplicity.isToOne())
			{
				mutationOccurred |= this.handleToOne(associationEnd, persistentInstance, klass, jsonNode);
			}
			else
			{
				mutationOccurred |= this.handleToMany(associationEnd, persistentInstance, klass, jsonNode);
			}
		}

		for (AssociationEnd associationEnd : forwardOwnedAssociationEnds.getRejected())
		{
			Multiplicity multiplicity = associationEnd.getMultiplicity();
			JsonNode jsonNode = incomingObjectNode.path(associationEnd.getName());

			if (multiplicity.isToOne())
			{
				mutationOccurred |= this.handleToOneOutsideComposite(
					associationEnd,
					persistentInstance,
					klass,
					incomingObjectNode,
					jsonNode
				);
			}
			else
			{
				mutationOccurred |= this.handleToManyOutsideComposite(
					associationEnd,
					persistentInstance,
					klass,
					incomingObjectNode,
					jsonNode
				);
			}
		}
		return mutationOccurred;
	}

	protected void handleVersion(
		@Nonnull AssociationEnd associationEnd,
		Object persistentInstance,
		@Nonnull Klass klass
	)
	{
		Object versionPersistentInstance = this.dataStore.getToOne(persistentInstance, klass, associationEnd);
		DataTypeProperty versionProperty = associationEnd
			.getType()
			.getDataTypeProperties()
			.select(DataTypeProperty::isVersion)
			.getOnly();
		Klass versionType = associationEnd.getType();
		var versionNumber = (Integer) this.dataStore.getDataTypeProperty(
			versionPersistentInstance,
			versionType,
			versionProperty
		);
		this.dataStore.setDataTypeProperty(versionPersistentInstance, versionType, versionProperty, versionNumber + 1);
	}

	private boolean handleToOne(
		@Nonnull AssociationEnd associationEnd,
		Object persistentParentInstance,
		@Nonnull Klass parentKlass,
		@Nonnull JsonNode incomingChildInstance
	)
	{
		Object persistentChildInstance = this.dataStore.getToOne(persistentParentInstance, parentKlass, associationEnd);
		boolean incomingIsAbsent = incomingChildInstance.isMissingNode() || incomingChildInstance.isNull();

		if (persistentChildInstance == null)
		{
			if (incomingIsAbsent)
			{
				return false;
			}

			MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
				incomingChildInstance,
				associationEnd,
				persistentParentInstance,
				parentKlass
			);
			this.insert(associationEnd, persistentParentInstance, incomingChildInstance, keys);
			return true;
		}

		if (incomingChildInstance.isMissingNode())
		{
			return this.handleMissingToOne(associationEnd.getType(), persistentChildInstance);
		}

		if (incomingChildInstance.isNull())
		{
			return this.handleNullToOne(associationEnd.getType(), persistentChildInstance);
		}

		PersistentSynchronizer synchronizer = this.determineNextMode(OperationMode.REPLACE);
		return synchronizer.synchronizeInTransaction(
			associationEnd.getType(),
			Optional.of(associationEnd),
			persistentChildInstance,
			(ObjectNode) incomingChildInstance
		);
	}

	protected boolean handleMissingToOne(Klass klass, Object persistentChildInstance)
	{
		this.deleteOrTerminate(klass, persistentChildInstance);
		return true;
	}

	protected boolean handleNullToOne(Klass klass, Object persistentChildInstance)
	{
		this.deleteOrTerminate(klass, persistentChildInstance);
		return true;
	}

	/**
	 * Asserts that an unowned association end whose json has no value is optional, because RequiredPropertiesValidator reports a required one before a writer runs.
	 */
	protected void assertOptional(@Nonnull AssociationEnd associationEnd, @Nonnull JsonNode incomingChildInstance)
	{
		if (!associationEnd.isRequired())
		{
			return;
		}

		String error = String.format(
			"Expected value for required unowned association end '%s' but value was %s. %s must run first, and its errors must stop the request.",
			associationEnd,
			incomingChildInstance.isNull() ? "null" : "missing",
			RequiredPropertiesValidator.class.getCanonicalName()
		);
		throw new AssertionError(error);
	}

	protected void assertNotFinal(@Nonnull AssociationEnd associationEnd)
	{
		if (!associationEnd.isFinal())
		{
			return;
		}

		String error = String.format(
			"Expected no change to final association end '%s'. %s must run first, and its errors must stop the request.",
			associationEnd,
			IncomingUpdateDataModelValidator.class.getCanonicalName()
		);
		throw new AssertionError(error);
	}

	protected abstract boolean handleToOneOutsideComposite(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentParentInstance,
		@Nonnull Klass parentKlass,
		@Nonnull ObjectNode incomingParentNode,
		@Nonnull JsonNode incomingChildInstance
	);

	protected Object findExistingChildPersistentInstance(
		@Nonnull Object persistentParentInstance,
		@Nonnull Klass parentKlass,
		@Nonnull JsonNode incomingChildInstance,
		@Nonnull AssociationEnd associationEnd
	)
	{
		MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
			incomingChildInstance,
			associationEnd,
			persistentParentInstance,
			parentKlass
		);
		return this.dataStore.findByKey(associationEnd.getType(), keys);
	}

	private void insert(
		@Nonnull AssociationEnd associationEnd,
		Object persistentParentInstance,
		JsonNode incomingChildInstance,
		MapIterable<DataTypeProperty, Object> keys
	)
	{
		Klass resultType = IncomingTypeResolver.resolve(associationEnd.getType(), incomingChildInstance);
		Object newInstance = this.dataStore.instantiate(resultType, keys);
		// Navigates from the child, whose end is always to-one, and sets the foreign key on whichever side holds it.
		this.dataStore.setToOne(newInstance, resultType, associationEnd.getOpposite(), persistentParentInstance);
		PersistentSynchronizer synchronizer = this.determineNextMode(OperationMode.CREATE);
		// TODO: Assert that a mutation occurred, using the boolean returned by synchronizeInTransaction.
		// The assertion is disabled as a workaround for a bug and should be revisited to see if it still applies in the happy path. The bug started with an association between Owner[1..1] and Details[1..1] owned. The database wound up corrupted with no row or Details. The incoming Details object is {}, because the key matches and no other properties are being patched.
		// throw new AssertionError();
		synchronizer.synchronizeInTransaction(
			resultType,
			Optional.of(associationEnd),
			newInstance,
			(ObjectNode) incomingChildInstance
		);
	}

	private void deleteOrTerminate(Klass klass, @Nonnull Object persistentInstance)
	{
		var reladomoPersistentDeleter = new PersistentDeleter(this.mutationContext, this.dataStore);
		reladomoPersistentDeleter.deleteOrTerminate(klass, persistentInstance);
	}

	protected boolean handleToMany(
		@Nonnull AssociationEnd associationEnd,
		Object persistentParentInstance,
		@Nonnull Klass parentKlass,
		@Nonnull JsonNode incomingChildInstances
	)
	{
		var mutationOccurred = false;
		// TODO: Test null where an array goes

		ImmutableList<JsonNode> incomingInstancesForUpdate = Lists.immutable
			.withAll(incomingChildInstances)
			.rejectWith(this::jsonNodeNeedsIdInferredOnInsert, associationEnd);

		MapIterable<MapIterable<DataTypeProperty, Object>, JsonNode> incomingChildInstancesByKey =
			this.indexIncomingJsonInstances(
				incomingInstancesForUpdate,
				associationEnd,
				persistentParentInstance,
				parentKlass
			);

		List<Object> persistentChildInstances = this.dataStore.getToMany(
			persistentParentInstance,
			parentKlass,
			associationEnd
		);
		for (Object persistentChildInstance : persistentChildInstances)
		{
			ImmutableMap<DataTypeProperty, Object> keys = this.getKeysFromPersistentInstance(
				persistentChildInstance,
				associationEnd.getType()
			);
			if (!incomingChildInstancesByKey.containsKey(keys))
			{
				var reladomoPersistentDeleter = new PersistentDeleter(this.mutationContext, this.dataStore);
				reladomoPersistentDeleter.deleteOrTerminate(associationEnd.getType(), persistentChildInstance);
				mutationOccurred = true;
			}
		}

		// Do a second query for the same list, but without the instances we just terminated
		List<Object> nonTerminatedPersistentChildInstances = this.dataStore.getToMany(
			persistentParentInstance,
			parentKlass,
			associationEnd
		);

		MapIterable<MapIterable<DataTypeProperty, Object>, Object> persistentChildInstancesByKey =
			this.indexPersistentInstances(nonTerminatedPersistentChildInstances, associationEnd.getType());
		this.deepFetchSubClasses(
			nonTerminatedPersistentChildInstances,
			associationEnd.getType(),
			persistentChildInstancesByKey,
			incomingChildInstancesByKey
		);

		for (JsonNode incomingChildInstance : incomingChildInstances)
		{
			Object persistentChildInstance = this.getPersistentChildInstance(
				associationEnd,
				persistentParentInstance,
				parentKlass,
				persistentChildInstancesByKey,
				incomingChildInstance
			);
			if (persistentChildInstance == null)
			{
				if (!associationEnd.isOwned())
				{
					throw new AssertionError();
				}

				MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
					incomingChildInstance,
					associationEnd,
					persistentParentInstance,
					parentKlass
				);
				this.insert(associationEnd, persistentParentInstance, incomingChildInstance, keys);
				mutationOccurred = true;
			}
			else
			{
				PersistentSynchronizer synchronizer = this.determineNextMode(OperationMode.REPLACE);
				mutationOccurred |= synchronizer.synchronizeInTransaction(
					associationEnd.getType(),
					Optional.of(associationEnd),
					persistentChildInstance,
					(ObjectNode) incomingChildInstance
				);
			}
		}

		return mutationOccurred;
	}

	private void deepFetchSubClasses(
		@Nonnull List<Object> persistentChildInstances,
		@Nonnull Klass declaredClass,
		@Nonnull MapIterable<MapIterable<DataTypeProperty, Object>, Object> persistentChildInstancesByKey,
		@Nonnull MapIterable<MapIterable<DataTypeProperty, Object>, JsonNode> incomingChildInstancesByKey
	)
	{
		MutableSet<Klass> incomingClasses = Sets.mutable.empty();
		for (MapIterable<DataTypeProperty, Object> keys : persistentChildInstancesByKey.keysView())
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

	@Nullable
	private Object getPersistentChildInstance(
		@Nonnull AssociationEnd associationEnd,
		Object persistentParentInstance,
		@Nonnull Klass parentKlass,
		@Nonnull MapIterable<MapIterable<DataTypeProperty, Object>, Object> persistentChildInstancesByKey,
		@Nonnull JsonNode incomingChildInstance
	)
	{
		if (this.jsonNodeNeedsIdInferredOnInsert(incomingChildInstance, associationEnd))
		{
			return null;
		}

		MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
			incomingChildInstance,
			associationEnd,
			persistentParentInstance,
			parentKlass
		);

		return persistentChildInstancesByKey.get(keys);
	}

	private boolean handleToManyOutsideComposite(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentParentInstance,
		@Nonnull Klass parentKlass,
		@Nonnull ObjectNode incomingParentNode,
		@Nonnull JsonNode incomingChildInstances
	)
	{
		if (incomingChildInstances.isMissingNode())
		{
			// Arguably this should only be the behavior of PATCH, but these instances aren't even owned, so it would be normal to not want to edit them.
			return false;
		}

		var mutationOccurred = false;

		// TODO: Test null where an array goes

		MapIterable<MapIterable<DataTypeProperty, Object>, JsonNode> incomingChildInstancesByKey =
			this.indexIncomingJsonInstances(
				incomingChildInstances,
				associationEnd,
				persistentParentInstance,
				parentKlass
			);

		List<Object> persistentChildInstances = this.dataStore.getToMany(
			persistentParentInstance,
			parentKlass,
			associationEnd
		);
		for (Object persistentChildInstance : persistentChildInstances)
		{
			MapIterable<DataTypeProperty, Object> keys = this.getKeysFromPersistentInstance(
				persistentChildInstance,
				associationEnd.getType()
			);
			if (!incomingChildInstancesByKey.containsKey(keys))
			{
				throw new AssertionError();
				// ReladomoPersistentDeleter reladomoPersistentDeleter = new ReladomoPersistentDeleter(this.dataStore);
				// reladomoPersistentDeleter.deleteOrTerminate(persistentChildInstance, associationEnd);
			}
		}

		MapIterable<MapIterable<DataTypeProperty, Object>, Object> persistentChildInstancesByKey =
			this.indexPersistentInstances(persistentChildInstances, associationEnd.getType());

		for (JsonNode incomingChildInstance : incomingChildInstances)
		{
			MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
				incomingChildInstance,
				associationEnd,
				persistentParentInstance,
				parentKlass
			);

			Object persistentChildInstance = persistentChildInstancesByKey.get(keys);
			if (persistentChildInstance == null)
			{
				/*
                Klass  resultType  = associationEnd.getType();
                Object newInstance = this.dataStore.instantiate(resultType, keys);
                */

				if (associationEnd.isOwned())
				{
					throw new AssertionError("TODO: handle owned");
					// this.dataStore.generateAndSetId(newInstance, resultType);
					// // TODO: This is the backwards order from how I used to do it
					// this.dataStore.setToOne(newInstance, associationEnd.getOpposite(), persistentParentInstance);
					// // TODO: Determine next mode
					// OperationMode nextMode = this.determineNextMode(mode, OperationMode.CREATE);
					// this.synchronize(newInstance, (ObjectNode) incomingChildInstance, associationEnd, nextMode);
					// this.dataStore.insert(newInstance);
				}
				else
				{
					throw new AssertionError("TODO: handle not owned");
				}
			}
			else
			{
				PersistentSynchronizer synchronizer = this.determineNextMode(OperationMode.REPLACE);
				mutationOccurred |= synchronizer.synchronizeInTransaction(
					associationEnd.getType(),
					Optional.of(associationEnd),
					persistentChildInstance,
					(ObjectNode) incomingChildInstance
				);
			}
		}

		return mutationOccurred;
	}

	@Nonnull
	private MapIterable<MapIterable<DataTypeProperty, Object>, JsonNode> indexIncomingJsonInstances(
		@Nonnull Iterable<JsonNode> incomingInstances,
		@Nonnull AssociationEnd associationEnd,
		Object persistentParentInstance,
		@Nonnull Klass parentKlass
	)
	{
		MutableOrderedMap<MapIterable<DataTypeProperty, Object>, JsonNode> result = OrderedMapAdapter.adapt(
			new LinkedHashMap<>()
		);
		for (JsonNode incomingInstance : incomingInstances)
		{
			MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
				incomingInstance,
				associationEnd,
				persistentParentInstance,
				parentKlass
			);
			result.put(keys, incomingInstance);
		}
		return result.asUnmodifiable();
	}

	protected ImmutableMap<DataTypeProperty, Object> getKeysFromPersistentInstance(
		Object persistentInstance,
		@Nonnull Klass klass
	)
	{
		return klass
			.getKeyProperties()
			.toImmutableMap(
				(keyProperty) -> keyProperty,
				(keyProperty) -> this.dataStore.getDataTypeProperty(persistentInstance, klass, keyProperty)
			);
	}

	@Nonnull
	protected abstract PersistentSynchronizer determineNextMode(OperationMode nextMode);

	// endregion

	private Object getKeyFromJsonNode(
		@Nonnull DataTypeProperty keyProperty,
		@Nonnull JsonNode jsonNode,
		@Nonnull AssociationEnd associationEnd,
		Object persistentParentInstance,
		@Nonnull Klass parentKlass
	)
	{
		OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey =
			keyProperty.getKeysMatchingThisForeignKey();

		AssociationEnd opposite = associationEnd.getOpposite();

		DataTypeProperty oppositeForeignKey = keysMatchingThisForeignKey.get(opposite);

		if (oppositeForeignKey != null)
		{
			Object result = this.mutationContext
				.getPropertyDataFromUrl()
				.getIfAbsent(oppositeForeignKey, () ->
					this.dataStore.getDataTypeProperty(persistentParentInstance, parentKlass, oppositeForeignKey)
				);

			return Objects.requireNonNull(result);
		}

		return JsonKeyReader.readKey(keyProperty, jsonNode).orElseThrow(() ->
		{
			String error = String.format(
				"Expected value for key property '%s.%s: %s%s' of association end '%s' but value was null. %s, %s and %s must run first, and their errors must stop the request.",
				keyProperty.getOwningClassifier().getName(),
				keyProperty.getName(),
				keyProperty.getType(),
				keyProperty.isOptional() ? "?" : "",
				associationEnd,
				RequiredPropertiesValidator.class.getCanonicalName(),
				IncomingCreateDataModelValidator.class.getCanonicalName(),
				IncomingUpdateDataModelValidator.class.getCanonicalName()
			);
			return new AssertionError(error);
		});
	}

	@Nonnull
	private MapIterable<MapIterable<DataTypeProperty, Object>, Object> indexPersistentInstances(
		@Nonnull List<Object> persistentInstances,
		@Nonnull Klass klass
	)
	{
		MutableOrderedMap<MapIterable<DataTypeProperty, Object>, Object> result = OrderedMapAdapter.adapt(
			new LinkedHashMap<>()
		);

		ListIterate.groupByUniqueKey(
			persistentInstances,
			(persistentInstance) -> this.getKeysFromPersistentInstance(persistentInstance, klass),
			result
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

		return JsonDataTypeValueVisitor.dataTypePropertyIsNullInJson(keyProperty, (ObjectNode) jsonNode);
	}

	protected MapIterable<DataTypeProperty, Object> getKeysFromJsonNode(
		@Nonnull JsonNode jsonNode,
		@Nonnull AssociationEnd associationEnd,
		Object persistentParentInstance,
		@Nonnull Klass parentKlass
	)
	{
		MutableMap<DataTypeProperty, Object> result = MapAdapter.adapt(new LinkedHashMap<>());

		for (DataTypeProperty keyProperty : associationEnd.getType().getKeyProperties())
		{
			if (
				!jsonNode.has(keyProperty.getName()) &&
				this.jsonNodeNeedsIdInferredOnInsert(keyProperty, jsonNode, associationEnd)
			)
			{
				continue;
			}

			Object key = this.getKeyFromJsonNode(
				keyProperty,
				jsonNode,
				associationEnd,
				persistentParentInstance,
				parentKlass
			);
			result.put(keyProperty, key);
		}

		return result.asUnmodifiable();
	}
}
