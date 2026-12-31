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

import cool.klass.model.meta.domain.api.mapping.ClassMapping;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.ForeignKey;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ImmutableMap;

final class TableImpl
	implements Table
{
	@Nonnull
	private final String name;

	@Nonnull
	private final String packageName;

	private final boolean systemTemporal;

	private final boolean external;

	private final MutableList<ForeignKey> referencingForeignKeys = Lists.mutable.empty();

	@Nonnull
	private Optional<ClassMapping> classMapping = Optional.empty();

	private ImmutableList<Column> columns;
	private ImmutableMap<String, Column> columnsByName;
	private ImmutableList<ForeignKey> foreignKeys;

	TableImpl(@Nonnull String name, @Nonnull String packageName, boolean systemTemporal, boolean external)
	{
		this.name = Objects.requireNonNull(name);
		this.packageName = Objects.requireNonNull(packageName);
		this.systemTemporal = systemTemporal;
		this.external = external;
	}

	@Nonnull
	@Override
	public String getName()
	{
		return this.name;
	}

	@Nonnull
	@Override
	public String getPackageName()
	{
		return this.packageName;
	}

	@Override
	public boolean isSystemTemporal()
	{
		return this.systemTemporal;
	}

	@Override
	public boolean isExternal()
	{
		return this.external;
	}

	void setColumns(@Nonnull ImmutableList<Column> columns)
	{
		if (this.columns != null)
		{
			throw new IllegalStateException();
		}
		this.columns = Objects.requireNonNull(columns);
		this.columnsByName = columns.groupByUniqueKey(Column::getName);
	}

	void setForeignKeys(@Nonnull ImmutableList<ForeignKey> foreignKeys)
	{
		if (this.foreignKeys != null)
		{
			throw new IllegalStateException();
		}
		this.foreignKeys = Objects.requireNonNull(foreignKeys);
	}

	void addReferencingForeignKey(@Nonnull ForeignKey foreignKey)
	{
		this.referencingForeignKeys.add(foreignKey);
	}

	void setClassMapping(@Nonnull ClassMapping classMapping)
	{
		if (this.classMapping.isPresent())
		{
			throw new IllegalStateException();
		}
		this.classMapping = Optional.of(classMapping);
	}

	@Nonnull
	@Override
	public ImmutableList<Column> getColumns()
	{
		return this.columns;
	}

	@Nonnull
	@Override
	public Optional<Column> findColumnByName(@Nonnull String name)
	{
		return Optional.ofNullable(this.columnsByName.get(name));
	}

	@Nonnull
	@Override
	public Column getColumnByName(@Nonnull String name)
	{
		return this.findColumnByName(name).orElseThrow(() ->
			new IllegalStateException("No Column named '" + name + "' on " + this.name)
		);
	}

	@Nonnull
	@Override
	public ImmutableList<Column> getKeyColumns()
	{
		return this.columns.select(Column::isKey);
	}

	@Nonnull
	@Override
	public ImmutableList<Column> getPrimaryKeyColumns()
	{
		return this.getKeyColumns().newWithAll(this.columns.select(Column::isTemporalTo));
	}

	@Nonnull
	@Override
	public ImmutableList<ForeignKey> getForeignKeys()
	{
		return this.foreignKeys;
	}

	@Nonnull
	@Override
	public ImmutableList<ForeignKey> getReferencingForeignKeys()
	{
		return this.referencingForeignKeys.toImmutable();
	}

	@Nonnull
	@Override
	public Optional<ClassMapping> getClassMapping()
	{
		return this.classMapping;
	}

	@Override
	public String toString()
	{
		return this.name;
	}
}
