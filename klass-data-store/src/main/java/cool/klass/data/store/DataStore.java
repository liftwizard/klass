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

package cool.klass.data.store;

import java.util.LinkedHashMap;
import java.util.List;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.meta.domain.api.KeyPart;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.ReferenceProperty;
import cool.klass.model.meta.domain.api.store.Column;
import org.eclipse.collections.api.map.ImmutableOrderedMap;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

public interface DataStore
{
	<Result> Result runInTransaction(TransactionalCommand<Result> transactionalCommand);

	void runInTransaction(Runnable runnable);

	List<Object> findAll(Klass klass);

	Object findByKey(Klass klass, MapIterable<KeyPart, Object> keys);

	List<Object> findByKeyReturningList(Klass klass, MapIterable<KeyPart, Object> keys);

	default Object getReferenceProperty(Object persistentInstance, Klass klass, ReferenceProperty referenceProperty)
	{
		if (referenceProperty.getMultiplicity().isToOne())
		{
			return this.getToOne(persistentInstance, klass, referenceProperty);
		}
		if (referenceProperty.getMultiplicity().isToMany())
		{
			return this.getToMany(persistentInstance, klass, referenceProperty);
		}
		throw new IllegalStateException("Unknown multiplicity: " + referenceProperty.getMultiplicity());
	}

	Object getToOne(Object persistentSourceInstance, Klass klass, @Nonnull ReferenceProperty referenceProperty);

	@Nonnull
	List<Object> getToMany(Object persistentSourceInstance, Klass klass, ReferenceProperty referenceProperty);

	@Nullable
	Object getDataTypeProperty(Object persistentInstance, Klass klass, DataTypeProperty dataTypeProperty);

	default boolean isToOnePopulated(Object persistentInstance, Klass klass, @Nonnull AssociationEnd associationEnd)
	{
		return (
			!associationEnd.holdsForeignKey() ||
			associationEnd
				.getMapping()
				.getJoins()
				.getOnly()
				.getSourceColumns()
				.noneSatisfy((column) -> this.getColumn(persistentInstance, klass, column) == null)
		);
	}

	@Nullable
	Object getColumn(Object persistentInstance, Klass klass, Column column);

	boolean setColumn(Object persistentInstance, Klass klass, Column column, @Nullable Object newValue);

	@Nonnull
	default ImmutableOrderedMap<KeyPart, Object> getKey(Object persistentInstance, @Nonnull Klass klass)
	{
		MutableOrderedMap<KeyPart, Object> result = OrderedMapAdapter.adapt(new LinkedHashMap<>());
		klass
			.getKey()
			.each((keyPart) ->
				result.put(keyPart, this.getColumn(persistentInstance, klass, keyPart.getColumn(klass)))
			);
		return result.toImmutable();
	}

	boolean setDataTypeProperty(
		Object persistentInstance,
		Klass klass,
		DataTypeProperty dataTypeProperty,
		Object newValue
	);

	@Nonnull
	Object instantiate(Klass klass, MapIterable<KeyPart, Object> keys);

	void insert(Object persistentInstance, Klass klass);

	boolean setToOne(
		Object persistentSourceInstance,
		Klass klass,
		AssociationEnd associationEnd,
		Object persistentTargetInstance
	);

	void link(
		@Nonnull Object persistentSourceInstance,
		@Nonnull Klass klass,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentTargetInstance
	);

	void unlink(
		@Nonnull Object persistentSourceInstance,
		@Nonnull Klass klass,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentTargetInstance
	);

	void deleteOrTerminate(@Nonnull Object persistentInstance, @Nonnull Klass klass);

	void purgeAll(@Nonnull Klass klass);

	Klass getMostSpecificSubclass(Object persistentInstance, Klass klass);

	Object getSuperClass(Object persistentInstance, Klass klass);

	Object getSubClass(Object persistentInstance, Klass superClass, Klass subClass);

	void deepFetchSubClass(List<Object> persistentInstances, Klass superClass, Klass subClass);
}
