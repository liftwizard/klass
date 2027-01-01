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

package cool.klass.reladomo.sample.data;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.data.store.DataStore;
import cool.klass.model.meta.domain.api.KeyPart;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.map.ImmutableMap;

public abstract class AbstractKlassDataGenerator
{
	@Nonnull
	protected final DataStore dataStore;

	protected AbstractKlassDataGenerator(@Nonnull DataStore dataStore)
	{
		this.dataStore = Objects.requireNonNull(dataStore);
	}

	protected abstract Object getNonNullValue(@Nonnull DataTypeProperty dataTypeProperty);

	protected abstract void generateIfRequired(
		Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull DataTypeProperty dataTypeProperty
	);

	public void generateIfRequired(@Nonnull Klass klass)
	{
		Object persistentInstance = this.instantiate(klass);

		klass
			.getDataTypeProperties()
			.reject(DataTypeProperty::isKey)
			.reject(DataTypeProperty::isSystem)
			.reject(DataTypeProperty::isComputed)
			.each((dataTypeProperty) -> this.generateIfRequired(persistentInstance, klass, dataTypeProperty));

		klass
			.getAssociationEnds()
			.select(AbstractKlassDataGenerator::isStoredWithoutProperties)
			.reject((associationEnd) ->
				klass.getKey().anySatisfy((keyPart) -> keyPart.getReference().equals(Optional.of(associationEnd)))
			)
			.each((associationEnd) -> this.generateReference(persistentInstance, klass, associationEnd));

		this.dataStore.insert(persistentInstance, klass);
	}

	private static boolean isStoredWithoutProperties(@Nonnull AssociationEnd associationEnd)
	{
		return (
			associationEnd.holdsForeignKey() &&
			!associationEnd.getOwningAssociation().filtersRows() &&
			associationEnd
				.getMapping()
				.getJoins()
				.getOnly()
				.getSourceColumns()
				.anySatisfy((column) -> column.getPropertyMapping().isEmpty())
		);
	}

	private void generateReference(
		Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull AssociationEnd associationEnd
	)
	{
		if (!associationEnd.isRequired() && !associationEnd.isToSelf() && !this.generatesOptional())
		{
			return;
		}

		this.findReferencedInstance(associationEnd).ifPresent((referencedInstance) ->
			this.dataStore.setToOne(persistentInstance, klass, associationEnd, referencedInstance)
		);
	}

	protected abstract boolean generatesOptional();

	@Nonnull
	protected abstract Optional<Object> findReferencedInstance(@Nonnull AssociationEnd associationEnd);

	@Nonnull
	private Object getKeyValue(@Nonnull KeyPart keyPart)
	{
		if (keyPart.getReference().isEmpty())
		{
			return this.getNonNullValue(keyPart.property());
		}

		AssociationEnd associationEnd = keyPart.getReference().orElseThrow();
		Object referencedInstance = this.findReferencedInstance(associationEnd).orElseThrow(() ->
			new IllegalStateException("Expected sample data for " + associationEnd.getType())
		);
		return this.dataStore.getKey(referencedInstance, associationEnd.getType()).get(keyPart.getReferencedPart());
	}

	@Nonnull
	private Object instantiate(@Nonnull Klass klass)
	{
		ImmutableMap<KeyPart, Object> keyValues = klass
			.getKey()
			.reject(KeyPart::isID)
			.toImmutableMap((keyPart) -> keyPart, this::getKeyValue);

		if (klass.isValidTemporal())
		{
			throw new AssertionError();
		}
		return this.dataStore.instantiate(klass, keyValues);
	}

	protected final void generate(
		Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull DataTypeProperty dataTypeProperty
	)
	{
		if (dataTypeProperty.isVersion())
		{
			this.dataStore.setDataTypeProperty(persistentInstance, klass, dataTypeProperty, 1);
			return;
		}

		Object value = this.getNonNullValue(dataTypeProperty);
		// Skip setting null values (e.g., for self-referential FKs to avoid self-loops)
		if (value == null)
		{
			return;
		}
		this.dataStore.setDataTypeProperty(persistentInstance, klass, dataTypeProperty, value);
	}
}
