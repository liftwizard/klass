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

package cool.klass.model.meta.domain.api;

import java.util.Optional;

import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * The hidden table that stores the links of a many-to-many association.
 * It is not a class in the Klass model; only persistence code reads it.
 */
public interface MappingTable
{
	Association getAssociation();

	default String getName()
	{
		return this.getAssociation().getName();
	}

	default String getPackageName()
	{
		return this.getAssociation().getPackageName();
	}

	default String getFullyQualifiedName()
	{
		return this.getAssociation().getFullyQualifiedName();
	}

	/**
	 * Returns one foreign key per association end, the source end's first.
	 */
	ImmutableList<MappingForeignKey> getForeignKeys();

	/**
	 * Returns the foreign key whose columns reference the type of the given association end.
	 * It is keyed by end rather than by type, so a self association has two distinct foreign keys.
	 */
	default MappingForeignKey getForeignKey(AssociationEnd associationEnd)
	{
		return this.getForeignKeys()
			.detectOptional((foreignKey) -> foreignKey.getAssociationEnd() == associationEnd)
			.orElseThrow(() ->
				new IllegalArgumentException(
					"Mapping table " + this.getName() + " has no foreign key for association end " + associationEnd
				)
			);
	}

	default ImmutableList<MappingColumn> getColumns()
	{
		return this.getForeignKeys().flatCollect(MappingForeignKey::getColumns);
	}

	/**
	 * Both end types have the same temporality, so the first foreign key's end type decides the mapping table's temporality.
	 */
	default boolean isSystemTemporal()
	{
		return this.getTemporalType().isSystemTemporal();
	}

	default Optional<PrimitiveProperty> getSystemProperty()
	{
		return this.getTemporalType().getSystemProperty();
	}

	default Optional<PrimitiveProperty> getSystemFromProperty()
	{
		return this.getTemporalType().getSystemFromProperty();
	}

	default Optional<PrimitiveProperty> getSystemToProperty()
	{
		return this.getTemporalType().getSystemToProperty();
	}

	private Klass getTemporalType()
	{
		return this.getForeignKeys().getFirst().getAssociationEnd().getType();
	}
}
