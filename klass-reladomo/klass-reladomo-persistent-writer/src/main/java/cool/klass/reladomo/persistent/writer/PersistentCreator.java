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
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.data.store.DataStore;
import cool.klass.deserializer.json.JsonKeyReader;
import cool.klass.deserializer.json.OperationMode;
import cool.klass.deserializer.json.type.IncomingTypeResolver;
import cool.klass.model.meta.domain.api.KeyPart;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.impl.map.mutable.MapAdapter;

public class PersistentCreator
	extends PersistentSynchronizer
{
	public PersistentCreator(@Nonnull MutationContext mutationContext, @Nonnull DataStore dataStore)
	{
		super(mutationContext, dataStore);
	}

	/**
	 * Instantiates, synchronizes, and inserts a new top-level row.
	 * The row is inserted before the rows it owns, so that their foreign keys reference an existing row.
	 */
	public Object create(
		@Nonnull Klass klass,
		@Nonnull MapIterable<KeyPart, Object> keys,
		@Nonnull ObjectNode incomingJson
	)
	{
		return this.runInTransaction(() ->
		{
			Klass concreteClass = IncomingTypeResolver.resolve(klass, incomingJson);
			Object persistentInstance = this.dataStore.instantiate(concreteClass, keys);
			this.synchronizeInTransaction(concreteClass, Optional.empty(), persistentInstance, incomingJson);
			return persistentInstance;
		});
	}

	public MapIterable<KeyPart, Object> resolveKeysForCreate(@Nonnull Klass klass, @Nonnull ObjectNode jsonNode)
	{
		MutableMap<KeyPart, Object> keys = MapAdapter.adapt(new LinkedHashMap<>());

		for (KeyPart keyPart : klass.getKey())
		{
			if (keyPart.isID() || keyPart.isAudit())
			{
				continue;
			}

			Object keyValue = JsonKeyReader.readKey(keyPart, jsonNode).orElseThrow(() ->
				new NullPointerException("Expected non-null key for property: " + keyPart)
			);
			keys.put(keyPart, keyValue);
		}

		return keys.asUnmodifiable();
	}

	public MapIterable<KeyPart, Object> resolveAllKeysAfterCreate(
		@Nonnull Klass klass,
		@Nonnull MapIterable<KeyPart, Object> resolvedKeys,
		@Nonnull Object persistentInstance
	)
	{
		MutableMap<KeyPart, Object> allKeys = MapAdapter.adapt(new LinkedHashMap<>());

		for (KeyPart keyPart : klass.getKey())
		{
			Object keyValue = this.resolveKeyValue(keyPart, resolvedKeys, persistentInstance, klass);
			Objects.requireNonNull(keyValue, () -> "Expected non-null key for property: " + keyPart);
			allKeys.put(keyPart, keyValue);
		}

		return allKeys.asUnmodifiable();
	}

	private Object resolveKeyValue(
		@Nonnull KeyPart keyPart,
		@Nonnull MapIterable<KeyPart, Object> resolvedKeys,
		@Nonnull Object persistentInstance,
		@Nonnull Klass klass
	)
	{
		if (resolvedKeys.containsKey(keyPart))
		{
			return resolvedKeys.get(keyPart);
		}
		if (keyPart.isCreatedBy())
		{
			return this.mutationContext.getUserId().orElseThrow(() -> this.expectAuditProperty(keyPart.property()));
		}
		if (keyPart.isID())
		{
			return this.dataStore.getDataTypeProperty(persistentInstance, klass, keyPart.property());
		}
		throw new AssertionError("Unhandled key property: " + keyPart);
	}

	@Override
	protected boolean shouldWriteKey()
	{
		return true;
	}

	@Override
	protected boolean shouldWriteId()
	{
		return false;
	}

	@Override
	protected void synchronizeLastUpdatedByProperty(
		@Nonnull Klass klass,
		Object persistentInstance,
		boolean propertyMutationOccurred
	)
	{
		this.synchronizeLastUpdatedByProperty(klass, persistentInstance);
	}

	@Override
	protected void insertIfNew(Object persistentInstance, @Nonnull Klass klass)
	{
		this.dataStore.insert(persistentInstance, klass);
	}

	@Override
	protected void validateSetIdDataTypeProperties(Klass klass, Object persistentInstance)
	{
		ImmutableList<DataTypeProperty> idProperties = klass.getDataTypeProperties().select(DataTypeProperty::isID);
		for (DataTypeProperty idProperty : idProperties)
		{
			Object id = this.dataStore.getDataTypeProperty(persistentInstance, klass, idProperty);
			if (id.equals(0L) || id.equals(0))
			{
				throw new IllegalStateException();
			}
		}
	}

	@Override
	protected void synchronizeCreatedDataTypeProperties(@Nonnull Klass klass, Object persistentInstance)
	{
		Optional<PrimitiveProperty> createdByProperty = klass.getCreatedByProperty();
		Optional<PrimitiveProperty> createdOnProperty = klass.getCreatedOnProperty();

		createdByProperty.ifPresent((primitiveProperty) ->
		{
			Optional<String> optionalUserId = this.mutationContext.getUserId();
			String userId = optionalUserId.orElseThrow(() -> this.expectAuditProperty(primitiveProperty));
			if (!this.dataStore.setDataTypeProperty(persistentInstance, klass, primitiveProperty, userId))
			{
				String detailMessage = "Expected to set createdBy property: %s on %s to %s".formatted(
					primitiveProperty,
					persistentInstance,
					userId
				);
				throw new AssertionError(detailMessage);
			}
		});

		klass
			.getAssociationEnds()
			.select(AssociationEnd::isCreatedBy)
			.each((associationEnd) -> this.setAuditReference(persistentInstance, klass, associationEnd));

		createdOnProperty.ifPresent((primitiveProperty) ->
		{
			Instant transactionTime = this.mutationContext.getTransactionTime();
			if (!this.dataStore.setDataTypeProperty(persistentInstance, klass, primitiveProperty, transactionTime))
			{
				String detailMessage = "Expected to set createdOn property: %s on %s to %s".formatted(
					primitiveProperty,
					persistentInstance,
					transactionTime
				);
				throw new AssertionError(detailMessage);
			}
		});
	}

	private AssertionError expectAuditProperty(DataTypeProperty property)
	{
		String message = String.format("Mutation context has no userId, but found an audit property: '%s'", property);
		return new AssertionError(message);
	}

	@Override
	protected void handleVersion(
		@Nonnull AssociationEnd associationEnd,
		Object persistentInstance,
		@Nonnull Klass klass
	)
	{
		Object persistentChildInstance = this.dataStore.getToOne(persistentInstance, klass, associationEnd);
		if (persistentChildInstance != null)
		{
			throw new AssertionError();
		}

		MapIterable<KeyPart, Object> keys = this.dataStore.getKey(persistentInstance, klass);

		MapIterable<KeyPart, Object> versionKeys = PersistentCreator.getVersionKeys(associationEnd, keys);

		this.insertVersion(persistentInstance, klass, associationEnd, versionKeys);
	}

	@Nonnull
	private static MapIterable<KeyPart, Object> getVersionKeys(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull MapIterable<KeyPart, Object> keys
	)
	{
		MutableMap<KeyPart, Object> versionKeys = MapAdapter.adapt(new LinkedHashMap<>());
		for (KeyPart versionKeyPart : associationEnd.getType().getKey())
		{
			KeyPart keyPart = versionKeyPart
				.findReferencedPart(associationEnd.getOpposite())
				.orElseThrow(() ->
					new AssertionError(
						"Expected version key '%s' to be copied from the versioned object.".formatted(versionKeyPart)
					)
				);
			versionKeys.put(versionKeyPart, keys.get(keyPart));
		}
		return versionKeys;
	}

	@Override
	protected boolean handleToOneOutsideComposite(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentParentInstance,
		@Nonnull Klass parentKlass,
		@Nonnull ObjectNode incomingParentNode,
		@Nonnull JsonNode incomingChildInstance
	)
	{
		if (associationEnd.isOwned())
		{
			throw new AssertionError(
				"Assumption is that all owned association ends are inside projection, all unowned are outside projection"
			);
		}

		if (incomingChildInstance.isMissingNode() || incomingChildInstance.isNull())
		{
			this.assertOptional(associationEnd, incomingChildInstance);
			return false;
		}

		Object childPersistentInstanceWithKey = this.findExistingChildPersistentInstance(
			persistentParentInstance,
			parentKlass,
			incomingChildInstance,
			associationEnd
		);
		if (childPersistentInstanceWithKey == null)
		{
			// It's possible to trigger this code path when there is an id pointing at missing reference data.
			// We also hit this path when including an embedded to-one object that's outside the projection, during creation.
			return false;
		}

		this.dataStore.setToOne(persistentParentInstance, parentKlass, associationEnd, childPersistentInstanceWithKey);
		// TODO: Return a flag indicating a mutation happened
		return true;
	}

	private void insertVersion(
		Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull MapIterable<KeyPart, Object> keys
	)
	{
		Klass versionType = associationEnd.getType();
		Object versionInstance = this.dataStore.instantiate(versionType, keys);

		// TODO: Test where version association end and version property are not named "version"

		// Set version: 1
		DataTypeProperty versionProperty = versionType.getVersionNumberProperty().get();
		this.dataStore.setDataTypeProperty(versionInstance, versionType, versionProperty, 1);

		this.synchronizeCreatedDataTypeProperties(versionType, versionInstance);
		this.synchronizeLastUpdatedByProperty(versionType, versionInstance);

		// TODO: This is the backwards order from how I used to do it
		this.dataStore.setToOne(persistentInstance, klass, associationEnd, versionInstance);
		this.dataStore.insert(versionInstance, versionType);
	}

	@Nonnull
	@Override
	protected PersistentSynchronizer determineNextMode(OperationMode nextMode)
	{
		if (nextMode == OperationMode.CREATE)
		{
			return new PersistentCreator(this.mutationContext, this.dataStore);
		}

		throw new AssertionError(nextMode);
	}
}
