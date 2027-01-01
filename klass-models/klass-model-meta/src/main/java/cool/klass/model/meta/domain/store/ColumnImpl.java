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

package cool.klass.model.meta.domain.store;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import cool.klass.model.meta.domain.api.DataType;
import cool.klass.model.meta.domain.api.mapping.ClassMapping;
import cool.klass.model.meta.domain.api.mapping.PropertyMapping;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.ForeignKey;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.list.ImmutableList;

final class ColumnImpl
	implements Column
{
	@Nonnull
	private final Table table;

	@Nonnull
	private final String name;

	@Nonnull
	private final DataType type;

	private final boolean optional;

	private final boolean key;

	private final boolean temporalTo;

	@Nonnull
	private final Optional<Integer> maxLength;

	@Nonnull
	private Optional<PropertyMapping> propertyMapping = Optional.empty();

	ColumnImpl(
		@Nonnull Table table,
		@Nonnull String name,
		@Nonnull DataType type,
		boolean optional,
		boolean key,
		boolean temporalTo,
		@Nonnull Optional<Integer> maxLength
	)
	{
		this.table = Objects.requireNonNull(table);
		this.name = Objects.requireNonNull(name);
		this.type = Objects.requireNonNull(type);
		this.optional = optional;
		this.key = key;
		this.temporalTo = temporalTo;
		this.maxLength = Objects.requireNonNull(maxLength);
	}

	@Nonnull
	@Override
	public Table getTable()
	{
		return this.table;
	}

	@Nonnull
	@Override
	public String getName()
	{
		return this.name;
	}

	@Nonnull
	@Override
	public DataType getType()
	{
		return this.type;
	}

	@Override
	public boolean isOptional()
	{
		return this.optional;
	}

	@Override
	public boolean isKey()
	{
		return this.key;
	}

	@Override
	public boolean isTemporalTo()
	{
		return this.temporalTo;
	}

	@Nonnull
	@Override
	public Optional<Integer> getMaxLength()
	{
		return this.maxLength;
	}

	void setPropertyMapping(@Nonnull PropertyMapping propertyMapping)
	{
		if (this.propertyMapping.isPresent())
		{
			throw new IllegalStateException();
		}
		this.propertyMapping = Optional.of(propertyMapping);
	}

	@Nonnull
	@Override
	public String getAttributeName()
	{
		return this.propertyMapping
			.map((mapping) -> mapping.getProperty().getName())
			.orElseGet(this::getStoreOnlyAttributeName);
	}

	private String getStoreOnlyAttributeName()
	{
		String attributeName = CaseFormat.UPPER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, this.name);
		boolean isTaken = this.table
			.getClassMapping()
			.map(ClassMapping::getKlass)
			.flatMap((klass) -> klass.findPropertyByName(attributeName))
			.isPresent();
		return isTaken ? attributeName + "Column" : attributeName;
	}

	@Nonnull
	@Override
	public ImmutableList<ForeignKey> getForeignKeys()
	{
		return this.table
			.getForeignKeys()
			.select((foreignKey) -> foreignKey.getJoin().getSourceColumns().contains(this));
	}

	@Nonnull
	@Override
	public Optional<PropertyMapping> getPropertyMapping()
	{
		return this.propertyMapping;
	}

	@Override
	public String toString()
	{
		return this.table.getName() + "." + this.name;
	}
}
