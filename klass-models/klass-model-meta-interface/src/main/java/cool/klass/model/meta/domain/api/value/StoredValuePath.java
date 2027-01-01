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

package cool.klass.model.meta.domain.api.value;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.mapping.AssociationEndMapping;
import cool.klass.model.meta.domain.api.mapping.PropertyMapping;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.ColumnPair;
import cool.klass.model.meta.domain.api.store.Join;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public record StoredValuePath(
	@Nonnull ImmutableList<AssociationEnd> associationEnds,
	@Nonnull String attributeName,
	@Nonnull Optional<Column> copy
)
{
	public StoredValuePath
	{
		Objects.requireNonNull(associationEnds);
		Objects.requireNonNull(attributeName);
		Objects.requireNonNull(copy);
	}

	@Nonnull
	static StoredValuePath of(
		@Nonnull Klass klass,
		@Nonnull ImmutableList<AssociationEnd> associationEnds,
		@Nonnull DataTypeProperty property
	)
	{
		if (associationEnds.isEmpty())
		{
			return new StoredValuePath(associationEnds, property.getName(), Optional.empty());
		}

		AssociationEnd associationEnd = associationEnds.getFirst();
		Klass type = associationEnd.getType();
		StoredValuePath rest = StoredValuePath.of(type, associationEnds.drop(1), property);
		if (rest.associationEnds.isEmpty())
		{
			Optional<Column> copy = rest.copy
				.or(() -> type.getMapping().findPropertyMapping(property).map(PropertyMapping::getColumn))
				.flatMap((column) -> StoredValuePath.findCopy(klass, associationEnd, column));
			return copy
				.map((column) -> new StoredValuePath(Lists.immutable.empty(), column.getAttributeName(), copy))
				.orElseGet(() -> rest.through(associationEnd));
		}
		return rest.through(associationEnd);
	}

	private StoredValuePath through(AssociationEnd associationEnd)
	{
		return new StoredValuePath(
			Lists.immutable.with(associationEnd).newWithAll(this.associationEnds),
			this.attributeName,
			this.copy
		);
	}

	// A filter can hide the object that a reference leads to, so a filtered reference is always followed
	private static Optional<Column> findCopy(Klass klass, AssociationEnd associationEnd, Column column)
	{
		AssociationEndMapping mapping = associationEnd.getMapping();
		if (associationEnd.getOwningAssociation().filtersRows() || mapping.getJoins().size() != 1)
		{
			return Optional.empty();
		}
		Join join = mapping.getJoins().getOnly();
		if (!join.isReferenceHeldBySource() || join.getSource() != klass.getMapping().getTable())
		{
			return Optional.empty();
		}
		return join
			.getColumnPairs()
			.detectOptional((pair) -> pair.target() == column)
			.map(ColumnPair::source);
	}
}
