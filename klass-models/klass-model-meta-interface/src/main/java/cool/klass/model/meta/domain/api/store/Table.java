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

package cool.klass.model.meta.domain.api.store;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.mapping.ClassMapping;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public interface Table
{
	@Nonnull
	String getName();

	@Nonnull
	String getPackageName();

	boolean isSystemTemporal();

	boolean isExternal();

	@Nonnull
	ImmutableList<Column> getColumns();

	@Nonnull
	Optional<Column> findColumnByName(@Nonnull String name);

	@Nonnull
	Column getColumnByName(@Nonnull String name);

	@Nonnull
	ImmutableList<Column> getKeyColumns();

	@Nonnull
	ImmutableList<Column> getPrimaryKeyColumns();

	@Nonnull
	default Column getSystemFromColumn()
	{
		return this.getSystemColumn("systemFrom", "SYSTEM_FROM");
	}

	@Nonnull
	default Column getSystemToColumn()
	{
		return this.getSystemColumn("systemTo", "SYSTEM_TO");
	}

	private Column getSystemColumn(@Nonnull String propertyName, @Nonnull String linkColumnName)
	{
		return this.getClassMapping()
			.map((classMapping) ->
				classMapping
					.getPropertyMapping(classMapping.getKlass().getDataTypePropertyByName(propertyName))
					.getColumn()
			)
			.orElseGet(() -> this.getColumnByName(linkColumnName));
	}

	default boolean isTemporal()
	{
		return this.getColumns().anySatisfy(Column::isTemporalTo);
	}

	@Nonnull
	ImmutableList<ForeignKey> getForeignKeys();

	/**
	 * The key of a temporal table doesn't identify a row, so it can't be the target of a constraint.
	 */
	@Nonnull
	default ImmutableList<ForeignKey> getConstrainedForeignKeys()
	{
		return this.isTemporal() ?
			Lists.immutable.empty() :
			this.getForeignKeys().reject((foreignKey) -> foreignKey.getJoin().getTarget().isTemporal());
	}

	@Nonnull
	default ImmutableList<TableIndex> getIndexes()
	{
		ImmutableList<Column> temporalToColumns = this.getColumns().select(Column::isTemporalTo);
		return this.getForeignKeys()
			.distinctBy((foreignKey) -> foreignKey.getJoin().getSourceColumns())
			.collect((foreignKey) ->
				new TableIndex(
					this,
					foreignKey.getName(),
					foreignKey.getJoin().getSourceColumns().newWithAll(temporalToColumns)
				)
			)
			.reject(TableIndex::isServedByPrimaryKey);
	}

	@Nonnull
	ImmutableList<ForeignKey> getReferencingForeignKeys();

	@Nonnull
	Optional<ClassMapping> getClassMapping();
}
