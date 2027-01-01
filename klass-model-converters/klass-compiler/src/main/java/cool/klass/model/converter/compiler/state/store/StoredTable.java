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

package cool.klass.model.converter.compiler.state.store;

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

public class StoredTable
{
	@Nonnull
	private final String name;

	@Nonnull
	private final String packageName;

	@Nonnull
	private final Optional<AntlrTable> declaration;

	private final MutableOrderedMap<String, StoredColumn> columnsByName = OrderedMapAdapter.adapt(
		new LinkedHashMap<>()
	);

	private boolean isSystemTemporal;
	private boolean isUsed;

	public StoredTable(@Nonnull String name, @Nonnull String packageName, @Nonnull Optional<AntlrTable> declaration)
	{
		this.name = Objects.requireNonNull(name);
		this.packageName = Objects.requireNonNull(packageName);
		this.declaration = Objects.requireNonNull(declaration);
		this.isSystemTemporal = declaration.map(AntlrTable::isSystemTemporal).orElse(false);
	}

	@Nonnull
	public String getName()
	{
		return this.name;
	}

	@Nonnull
	public String getPackageName()
	{
		return this.packageName;
	}

	@Nonnull
	public Optional<AntlrTable> getDeclaration()
	{
		return this.declaration;
	}

	public boolean isExternal()
	{
		return this.declaration.map(AntlrTable::isExternal).orElse(false);
	}

	public boolean isSystemTemporal()
	{
		return this.isSystemTemporal;
	}

	public void setSystemTemporal(boolean isSystemTemporal)
	{
		this.isSystemTemporal = isSystemTemporal;
	}

	public boolean isUsed()
	{
		return this.isUsed;
	}

	public void setUsed()
	{
		this.isUsed = true;
	}

	public void addColumn(@Nonnull StoredColumn column)
	{
		StoredColumn duplicate = this.columnsByName.put(column.getName(), column);
		if (duplicate != null)
		{
			throw new IllegalStateException(column.toString());
		}
	}

	@Nonnull
	public Optional<StoredColumn> findColumn(@Nonnull String columnName)
	{
		return Optional.ofNullable(this.columnsByName.get(columnName));
	}

	@Nonnull
	public ImmutableList<StoredColumn> getColumns()
	{
		return this.columnsByName.valuesView().toImmutableList();
	}

	@Nonnull
	public ImmutableList<StoredColumn> getKeyColumns()
	{
		return this.getColumns().select(StoredColumn::isKey);
	}

	public boolean hasDeclaredKey()
	{
		return this.getColumns().anySatisfy((column) -> column.isDeclared() && column.isKey());
	}

	@Override
	public String toString()
	{
		return this.name;
	}
}
