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

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.data.store.DataStore;
import cool.klass.deserializer.json.OperationMode;
import cool.klass.deserializer.json.RequiredPropertiesValidator;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.map.MapIterable;

public class PersistentReplacer
	extends PersistentSynchronizer
{
	public PersistentReplacer(@Nonnull MutationContext mutationContext, @Nonnull DataStore dataStore)
	{
		super(mutationContext, dataStore);
	}

	@Override
	protected boolean shouldWriteKey()
	{
		return false;
	}

	@Override
	protected boolean shouldWriteId()
	{
		return true;
	}

	@Override
	protected void synchronizeLastUpdatedByProperty(
		@Nonnull Klass klass,
		Object persistentInstance,
		boolean propertyMutationOccurred
	)
	{
		if (propertyMutationOccurred)
		{
			this.synchronizeLastUpdatedByProperty(klass, persistentInstance);
		}
	}

	@Override
	protected void insertIfNew(Object persistentInstance, @Nonnull Klass klass)
	{
		// Deliberately empty for update operation
	}

	@Override
	protected void validateSetIdDataTypeProperties(Klass klass, Object persistentInstance)
	{
		// Deliberately empty for update operation
	}

	@Override
	protected void synchronizeCreatedDataTypeProperties(Klass klass, Object persistentInstance)
	{
		// Deliberately empty for update operation
	}

	@Override
	protected boolean handleToOneOutsideProjection(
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
			if (associationEnd.isRequired())
			{
				String error = String.format(
					"Expected value for required unowned association end '%s' but value was %s. %s must run first, and its errors must stop the request.",
					associationEnd,
					incomingChildInstance.isNull() ? "null" : "missing",
					RequiredPropertiesValidator.class.getCanonicalName()
				);
				throw new AssertionError(error);
			}
			return this.dataStore.setToOne(persistentParentInstance, parentKlass, associationEnd, null);
		}

		Object childPersistentInstanceAssociated = this.dataStore.getToOne(
			persistentParentInstance,
			parentKlass,
			associationEnd
		);

		Object childPersistentInstanceWithKey = this.findExistingChildPersistentInstance(
			persistentParentInstance,
			parentKlass,
			incomingChildInstance,
			associationEnd
		);
		if (childPersistentInstanceWithKey == null)
		{
			MapIterable<DataTypeProperty, Object> keys = this.getKeysFromJsonNode(
				incomingChildInstance,
				associationEnd,
				persistentParentInstance,
				parentKlass
			);
			String error = String.format("Could not find existing %s with key %s", associationEnd.getType(), keys);
			// TODO: Error message including full path here. Error message earlier, during validation.
			// It's possible to trigger this code path by deleting reference data from tests, like one of the Tags listed in test-data/create-blueprint.txt
			throw new IllegalStateException(error);
		}

		if (childPersistentInstanceAssociated == childPersistentInstanceWithKey)
		{
			return false;
		}

		if (associationEnd.isFinal())
		{
			throw new AssertionError();
		}

		return this.dataStore.setToOne(
			persistentParentInstance,
			parentKlass,
			associationEnd,
			childPersistentInstanceWithKey
		);
	}

	@Nonnull
	@Override
	protected PersistentSynchronizer determineNextMode(OperationMode nextMode)
	{
		if (nextMode == OperationMode.CREATE)
		{
			return new PersistentCreator(this.mutationContext, this.dataStore);
		}

		if (nextMode == OperationMode.REPLACE)
		{
			return new PersistentReplacer(this.mutationContext, this.dataStore);
		}

		throw new AssertionError(nextMode);
	}
}
