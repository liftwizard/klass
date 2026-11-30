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

package cool.klass.generator.legend.pure;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * Which classes have tables, and which table holds each property.
 * Follows the Liquibase schema generator: every non-transient class has a table, and a subclass table holds the keys plus the properties its superclass lacks.
 */
final class LegendPureTables
{
	private LegendPureTables()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	static ImmutableList<Klass> getPersistentClasses(@Nonnull DomainModel domainModel)
	{
		return domainModel.getClasses().reject(Klass::isTransient);
	}

	@Nonnull
	static ImmutableList<DataTypeProperty> getColumnProperties(@Nonnull Klass klass)
	{
		return klass
			.getDataTypeProperties()
			.select((each) -> LegendPureTables.getColumnOwner(klass, each) == klass)
			.reject(DataTypeProperty::isDerived)
			.reject(DataTypeProperty::isTemporalRange);
	}

	/**
	 * The properties of a Pure class, each of which the mapping reads from a column.
	 * Pure supplies the milestoning dates itself.
	 * A private property, typically a foreign key, belongs to the store and not to the model, so it has a column but no Pure property and no property mapping.
	 */
	@Nonnull
	static ImmutableList<DataTypeProperty> getMappedProperties(@Nonnull Classifier classifier)
	{
		return classifier
			.getDataTypeProperties()
			.reject(DataTypeProperty::isDerived)
			.reject(DataTypeProperty::isTemporal)
			.reject(DataTypeProperty::isPrivate);
	}

	static boolean hasMappedProperty(@Nonnull Classifier classifier, @Nonnull String propertyName)
	{
		return LegendPureTables.getMappedProperties(classifier).anySatisfy((each) ->
			each.getName().equals(propertyName)
		);
	}

	@Nonnull
	static Klass getColumnOwner(@Nonnull Klass klass, @Nonnull DataTypeProperty dataTypeProperty)
	{
		if (dataTypeProperty.isKey())
		{
			return klass;
		}

		Klass owner = klass;
		while (
			owner.getSuperClass().isPresent() &&
			LegendPureTables.hasProperty(owner.getSuperClass().get(), dataTypeProperty.getName())
		)
		{
			owner = owner.getSuperClass().get();
		}
		return owner;
	}

	static boolean hasProperty(@Nonnull Classifier classifier, @Nonnull String propertyName)
	{
		return classifier.findDataTypePropertyByName(propertyName).isPresent();
	}
}
