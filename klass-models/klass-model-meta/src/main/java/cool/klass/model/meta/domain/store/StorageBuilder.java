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

import cool.klass.model.meta.domain.AssociationImpl.AssociationBuilder;
import cool.klass.model.meta.domain.KlassImpl.KlassBuilder;
import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.DataType;
import cool.klass.model.meta.domain.api.DataType.DataTypeGetter;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.mapping.PropertyMapping;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.store.ColumnPair;
import cool.klass.model.meta.domain.api.store.ForeignKey;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import cool.klass.model.meta.domain.property.AbstractDataTypeProperty.DataTypePropertyBuilder;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.tuple.Pair;

public final class StorageBuilder
{
	@Nonnull
	private final ImmutableList<TableDefinition> tableDefinitions;

	@Nonnull
	private final ImmutableList<ClassMappingDefinition> classMappingDefinitions;

	@Nonnull
	private final ImmutableList<AssociationMappingDefinition> associationMappingDefinitions;

	private final MutableMap<String, TableImpl> tablesByName = Maps.mutable.empty();
	private final MutableMap<Table, MutableList<ForeignKeyImpl>> foreignKeysByTable = Maps.mutable.empty();

	public StorageBuilder(
		@Nonnull ImmutableList<TableDefinition> tableDefinitions,
		@Nonnull ImmutableList<ClassMappingDefinition> classMappingDefinitions,
		@Nonnull ImmutableList<AssociationMappingDefinition> associationMappingDefinitions
	)
	{
		this.tableDefinitions = Objects.requireNonNull(tableDefinitions);
		this.classMappingDefinitions = Objects.requireNonNull(classMappingDefinitions);
		this.associationMappingDefinitions = Objects.requireNonNull(associationMappingDefinitions);
	}

	@Nonnull
	public ImmutableList<Table> build()
	{
		ImmutableList<Table> tables = this.tableDefinitions.collect(this::buildTable);
		this.classMappingDefinitions.each(this::buildClassMapping);
		this.associationMappingDefinitions.each(this::buildAssociationMapping);
		this.tablesByName.each((table) ->
		{
			ImmutableList<ForeignKey> foreignKeys = this.foreignKeysByTable
				.getIfAbsentValue(table, Lists.mutable.empty())
				.toSortedListBy((foreignKey) ->
					table.getColumns().indexOf(foreignKey.getJoin().getSourceColumns().getFirst())
				)
				.<ForeignKey>collect((foreignKey) -> foreignKey)
				.toImmutable();
			table.setForeignKeys(foreignKeys);
		});
		tables
			.flatCollect(Table::getForeignKeys)
			.each((foreignKey) -> ((TableImpl) foreignKey.getJoin().getTarget()).addReferencingForeignKey(foreignKey));
		return tables;
	}

	private Table buildTable(TableDefinition definition)
	{
		var table = new TableImpl(
			definition.name(),
			definition.packageName(),
			definition.systemTemporal(),
			definition.external()
		);
		table.setColumns(
			definition
				.columns()
				.collect((column) ->
					new ColumnImpl(
						table,
						column.name(),
						(DataType) column.type().getType(),
						column.optional(),
						column.key(),
						column.temporalTo(),
						column.maxLength()
					)
				)
		);
		this.tablesByName.put(table.getName(), table);
		return table;
	}

	private void buildClassMapping(ClassMappingDefinition definition)
	{
		TableImpl table = this.tablesByName.get(definition.table());
		Klass klass = definition.klass().getElement();
		Optional<Join> superClassJoin = definition
			.superClassJoin()
			.map((join) ->
				new JoinImpl(
					table,
					this.tablesByName.get(join.target()),
					this.getColumnPairs(join),
					true,
					Optional.empty()
				)
			);
		var classMapping = new ClassMappingImpl(klass, table, superClassJoin);
		classMapping.setPropertyMappings(
			definition.properties().collect((property) ->
			{
				var column = (ColumnImpl) table.getColumnByName(property.column());
				PropertyMapping propertyMapping = new PropertyMappingImpl(
					classMapping,
					property.property().getElement(),
					column
				);
				column.setPropertyMapping(propertyMapping);
				return propertyMapping;
			})
		);
		table.setClassMapping(classMapping);
		definition.klass().getElement().setMapping(classMapping);
	}

	private void buildAssociationMapping(AssociationMappingDefinition definition)
	{
		Association association = definition.association().getElement();
		boolean isDirect = definition.joins().size() == 1;
		ImmutableList<Join> joins = definition.joins().collect((join) ->
		{
			boolean leadsToTarget = isDirect ? join.referenceHeldBySource() : join != definition.joins().getFirst();
			AssociationEnd associationEnd = leadsToTarget ?
				association.getTargetAssociationEnd() :
				association.getSourceAssociationEnd();
			return this.buildJoin(join, associationEnd, isDirect);
		});
		definition.association().getElement().setMapping(new AssociationMappingImpl(association, joins));
	}

	private Join buildJoin(JoinDefinition definition, AssociationEnd associationEnd, boolean isDirect)
	{
		Table source = this.tablesByName.get(definition.source());
		Table target = this.tablesByName.get(definition.target());
		ImmutableList<ColumnPair> columnPairs = this.getColumnPairs(definition);
		if (definition.referenceHeldBySource())
		{
			return this.getForeignKey(source, target, columnPairs, associationEnd, isDirect).getJoin();
		}
		return this.getForeignKey(target, source, columnPairs.collect(ColumnPair::reverse), associationEnd, isDirect)
			.getJoin()
			.reverse();
	}

	private ForeignKeyImpl getForeignKey(
		Table source,
		Table target,
		ImmutableList<ColumnPair> unsortedColumnPairs,
		AssociationEnd associationEnd,
		boolean isDirect
	)
	{
		ImmutableList<ColumnPair> columnPairs = unsortedColumnPairs
			.toSortedListBy((pair) -> source.getColumns().indexOf(pair.source()))
			.toImmutable();
		MutableList<ForeignKeyImpl> foreignKeys = this.foreignKeysByTable.getIfAbsentPut(source, Lists.mutable::empty);
		ForeignKeyImpl foreignKey = foreignKeys
			.detectOptional((existing) -> existing.getJoin().getColumnPairs().equals(columnPairs))
			.orElseGet(() ->
			{
				var created = new ForeignKeyImpl(source, target, columnPairs, associationEnd);
				foreignKeys.add(created);
				return created;
			});
		if (isDirect)
		{
			foreignKey.addAssociationEnd(associationEnd);
		}
		return foreignKey;
	}

	private ImmutableList<ColumnPair> getColumnPairs(JoinDefinition definition)
	{
		Table source = this.tablesByName.get(definition.source());
		Table target = this.tablesByName.get(definition.target());
		return definition
			.columns()
			.collect((pair) ->
				new ColumnPair(source.getColumnByName(pair.getOne()), target.getColumnByName(pair.getTwo()))
			);
	}

	public record TableDefinition(
		@Nonnull String name,
		@Nonnull String packageName,
		boolean systemTemporal,
		boolean external,
		@Nonnull ImmutableList<ColumnDefinition> columns
	)
	{
	}

	public record ColumnDefinition(
		@Nonnull String name,
		@Nonnull DataTypeGetter type,
		boolean optional,
		boolean key,
		boolean temporalTo,
		@Nonnull Optional<Integer> maxLength
	)
	{
	}

	public record PropertyMappingDefinition(@Nonnull DataTypePropertyBuilder<?, ?, ?> property, @Nonnull String column)
	{
	}

	public record ClassMappingDefinition(
		@Nonnull KlassBuilder klass,
		@Nonnull String table,
		@Nonnull ImmutableList<PropertyMappingDefinition> properties,
		@Nonnull Optional<JoinDefinition> superClassJoin
	)
	{
	}

	public record JoinDefinition(
		@Nonnull String source,
		@Nonnull String target,
		@Nonnull ImmutableList<Pair<String, String>> columns,
		boolean referenceHeldBySource
	)
	{
	}

	public record AssociationMappingDefinition(
		@Nonnull AssociationBuilder association,
		@Nonnull ImmutableList<JoinDefinition> joins
	)
	{
	}
}
