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

package cool.klass.generator.drizzle.schema;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.MappingColumn;
import cool.klass.model.meta.domain.api.MappingForeignKey;
import cool.klass.model.meta.domain.api.MappingTable;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.set.sorted.MutableSortedSet;

/**
 * Generates one Drizzle {@code sqliteTable} definition per Klass class and per many-to-many mapping table.
 *
 * <p>Columns, primary keys, and indexes follow the Liquibase schema generator, with SQLite types. Temporal instants
 * are epoch milliseconds, the open-ended {@code to} sentinel is {@value #FAR_FUTURE_EPOCH_MILLIS}
 * (9999-12-31 23:59:59.999), and every temporal instant gets a VIRTUAL generated {@code _text} column that renders it
 * for humans. Foreign keys are emitted as comments only, never as constraints.
 */
public final class DrizzleTableGenerator
{
	public static final long FAR_FUTURE_EPOCH_MILLIS = 253_402_300_799_999L;

	public static final Converter<String, String> TABLE_NAME_CONVERTER = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.LOWER_UNDERSCORE
	);

	public static final Converter<String, String> TABLE_IDENTIFIER_CONVERTER = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.LOWER_CAMEL
	);

	public static final Converter<String, String> COLUMN_NAME_CONVERTER = CaseFormat.LOWER_CAMEL.converterTo(
		CaseFormat.LOWER_UNDERSCORE
	);

	private DrizzleTableGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getTable(@Nonnull Klass klass, @Nonnull MutableSortedSet<String> sqliteCoreImports)
	{
		Objects.requireNonNull(klass);

		String tableName = TABLE_NAME_CONVERTER.convert(klass.getName());
		String tableIdentifier = TABLE_IDENTIFIER_CONVERTER.convert(klass.getName());

		ImmutableList<DataTypeProperty> properties = getColumnProperties(klass);

		String columns = properties.collect((property) -> getColumn(property, sqliteCoreImports)).makeString("");
		String generatedColumns = getGeneratedTextColumns(properties, sqliteCoreImports);

		ImmutableList<String> keyColumns = klass.getKeyProperties().collect(NamedElement::getName);
		ImmutableList<String> fromColumns = klass
			.getDataTypeProperties()
			.select(DataTypeProperty::isFrom)
			.collect(NamedElement::getName);
		ImmutableList<String> toColumns = klass
			.getDataTypeProperties()
			.select(DataTypeProperty::isTo)
			.collect(NamedElement::getName);

		MutableList<IndexDefinition> indexCandidates = klass
			.getForeignKeys()
			.keyValuesView()
			.collect((pair) ->
				new IndexDefinition(
					tableName + "_idx_" + COLUMN_NAME_CONVERTER.convert(pair.getOne().getName()),
					pair.getTwo().keysView().collect(NamedElement::getName).toList().toImmutable().newWithAll(toColumns)
				)
			)
			.toList();
		getRecencyIndex(
			klass.isSystemTemporal(),
			klass.getSystemToProperty(),
			klass.getSystemFromProperty(),
			tableName
		).ifPresent(indexCandidates::add);

		ImmutableList<String> constraints = getConstraints(
			tableName,
			keyColumns,
			fromColumns,
			toColumns,
			indexCandidates,
			sqliteCoreImports
		);

		return getTable(
			getRelationshipComments(klass, tableName),
			tableIdentifier,
			tableName,
			columns + generatedColumns,
			constraints
		);
	}

	/**
	 * Returns the table of a many-to-many mapping table, with every mapping column not null.
	 * A systemTemporal mapping table also gets the systemFrom and systemTo columns of its end types, rendered exactly as class tables render them.
	 * The primary key, unique, foreign key and recency indexes follow the class table rules, with the mapping columns as the key.
	 */
	public static String getTable(
		@Nonnull MappingTable mappingTable,
		@Nonnull MutableSortedSet<String> sqliteCoreImports
	)
	{
		Objects.requireNonNull(mappingTable);

		String tableName = TABLE_NAME_CONVERTER.convert(mappingTable.getName());
		String tableIdentifier = TABLE_IDENTIFIER_CONVERTER.convert(mappingTable.getName());

		Optional<PrimitiveProperty> systemFrom = mappingTable.getSystemFromProperty();
		Optional<PrimitiveProperty> systemTo = mappingTable.getSystemToProperty();
		ImmutableList<DataTypeProperty> temporalProperties = Lists.immutable.fromStream(
			Stream.of(systemFrom, systemTo).flatMap(Optional::stream)
		);

		String mappingColumns = mappingTable
			.getColumns()
			.collect((mappingColumn) -> getMappingColumn(mappingColumn, sqliteCoreImports))
			.makeString("");
		String temporalColumns = temporalProperties
			.collect((property) -> getColumn(property, sqliteCoreImports))
			.makeString("");
		String generatedColumns = getGeneratedTextColumns(temporalProperties, sqliteCoreImports);

		ImmutableList<String> keyColumns = mappingTable.getColumns().collect(MappingColumn::getName);
		ImmutableList<String> fromColumns = Lists.immutable
			.fromStream(systemFrom.stream())
			.collect(NamedElement::getName);
		ImmutableList<String> toColumns = Lists.immutable.fromStream(systemTo.stream()).collect(NamedElement::getName);

		MutableList<IndexDefinition> indexCandidates = mappingTable
			.getForeignKeys()
			.collect((foreignKey) ->
				new IndexDefinition(
					tableName + "_idx_" + COLUMN_NAME_CONVERTER.convert(foreignKey.getName()),
					foreignKey.getColumns().collect(MappingColumn::getName).newWithAll(toColumns)
				)
			)
			.toList();
		getRecencyIndex(mappingTable.isSystemTemporal(), systemTo, systemFrom, tableName).ifPresent(
			indexCandidates::add
		);

		ImmutableList<String> constraints = getConstraints(
			tableName,
			keyColumns,
			fromColumns,
			toColumns,
			indexCandidates,
			sqliteCoreImports
		);

		String relationshipComments = mappingTable
			.getForeignKeys()
			.collect((foreignKey) -> getRelationshipComment(foreignKey, tableName))
			.makeString("");

		return getTable(
			relationshipComments,
			tableIdentifier,
			tableName,
			mappingColumns + temporalColumns + generatedColumns,
			constraints
		);
	}

	private static String getTable(
		String relationshipComments,
		String tableIdentifier,
		String tableName,
		String columns,
		ImmutableList<String> constraints
	)
	{
		String constraintsSourceCode = constraints.isEmpty() ?
			"" :
			"\t(table) => [\n" + constraints.collect((each) -> each + ",\n").makeString("") + "\t],\n";

		return (
			relationshipComments +
			"export const " +
			tableIdentifier +
			" = sqliteTable(\n" +
			"\t\"" +
			tableName +
			"\",\n" +
			"\t{\n" +
			columns +
			"\t},\n" +
			constraintsSourceCode +
			");\n"
		);
	}

	private static ImmutableList<DataTypeProperty> getColumnProperties(@Nonnull Klass klass)
	{
		ImmutableList<String> superClassPropertyNames = klass
			.getSuperClass()
			.map(Classifier::getDataTypeProperties)
			.orElseGet(Lists.immutable::empty)
			.collect(NamedElement::getName);

		return klass
			.getDataTypeProperties()
			.select((each) -> each.isKey() || !superClassPropertyNames.contains(each.getName()))
			.reject(DataTypeProperty::isDerived)
			.reject(DataTypeProperty::isTemporalRange);
	}

	private static String getColumn(DataTypeProperty property, MutableSortedSet<String> sqliteCoreImports)
	{
		String columnBuilder = getColumnBuilder(property, property.getName(), sqliteCoreImports);

		boolean notNull = property.isTemporalInstant() || property.isRequired();
		String nullability = notNull ? ".notNull()" : "";
		String defaultValue = property.isTo() ? ".default(" + FAR_FUTURE_EPOCH_MILLIS + ")" : "";

		return "\t\t" + property.getName() + ": " + columnBuilder + nullability + defaultValue + ",\n";
	}

	private static String getMappingColumn(MappingColumn mappingColumn, MutableSortedSet<String> sqliteCoreImports)
	{
		String columnBuilder = getColumnBuilder(
			mappingColumn.getKeyProperty(),
			mappingColumn.getName(),
			sqliteCoreImports
		);
		return "\t\t" + mappingColumn.getName() + ": " + columnBuilder + ".notNull(),\n";
	}

	private static String getColumnBuilder(
		DataTypeProperty property,
		String name,
		MutableSortedSet<String> sqliteCoreImports
	)
	{
		var visitor = new DrizzleSchemaGeneratorDataTypePropertyVisitor(COLUMN_NAME_CONVERTER.convert(name));
		property.visit(visitor);
		String columnBuilder = visitor.getColumnBuilder();
		sqliteCoreImports.add(columnBuilder.substring(0, columnBuilder.indexOf('(')));
		return columnBuilder;
	}

	/**
	 * Instants and temporal instants are stored as epoch milliseconds, and each gets a human-readable text column.
	 */
	private static boolean isEpochMillis(DataTypeProperty property)
	{
		return property.getType() == PrimitiveType.INSTANT || property.getType() == PrimitiveType.TEMPORAL_INSTANT;
	}

	private static String getGeneratedTextColumns(
		ImmutableList<DataTypeProperty> properties,
		MutableSortedSet<String> sqliteCoreImports
	)
	{
		return properties
			.select(DrizzleTableGenerator::isEpochMillis)
			.collect((property) -> getGeneratedTextColumn(property, sqliteCoreImports))
			.makeString("");
	}

	private static String getGeneratedTextColumn(DataTypeProperty property, MutableSortedSet<String> sqliteCoreImports)
	{
		sqliteCoreImports.add("text");
		String sourceColumnName = COLUMN_NAME_CONVERTER.convert(property.getName());
		return (
			"\t\t" +
			property.getName() +
			"Text: text(\"" +
			sourceColumnName +
			"_text\").generatedAlwaysAs(\n" +
			"\t\t\tsql`strftime('%Y-%m-%d %H:%M:%f', " +
			sourceColumnName +
			" / 1000.0, 'unixepoch')`,\n" +
			"\t\t\t{\n" +
			"\t\t\t\tmode: \"virtual\",\n" +
			"\t\t\t},\n" +
			"\t\t),\n"
		);
	}

	/**
	 * Columns are named by their TypeScript property names, like {@code questionId}.
	 */
	private static ImmutableList<String> getConstraints(
		String tableName,
		ImmutableList<String> keyColumns,
		ImmutableList<String> fromColumns,
		ImmutableList<String> toColumns,
		MutableList<IndexDefinition> indexCandidates,
		MutableSortedSet<String> sqliteCoreImports
	)
	{
		MutableList<String> result = Lists.mutable.empty();

		ImmutableList<String> primaryKeyColumns = keyColumns.newWithAll(toColumns);
		if (primaryKeyColumns.notEmpty())
		{
			sqliteCoreImports.add("primaryKey");
			result.add(
				"\t\tprimaryKey(\n" +
					"\t\t\t{\n" +
					"\t\t\t\tcolumns: [" +
					getColumnReferences(primaryKeyColumns) +
					"],\n" +
					"\t\t\t},\n" +
					"\t\t)"
			);
		}

		if (fromColumns.notEmpty())
		{
			sqliteCoreImports.add("uniqueIndex");
			String fromColumnNames = fromColumns.collect(COLUMN_NAME_CONVERTER::convert).makeString("_");
			String indexName = tableName + "_" + fromColumnNames + "_idx";
			ImmutableList<String> uniqueColumns = keyColumns.newWithAll(fromColumns);
			result.add("\t\tuniqueIndex(\"" + indexName + "\").on(" + getColumnReferences(uniqueColumns) + ")");
		}

		ImmutableList<String> indexes = getIndexes(indexCandidates, primaryKeyColumns);
		if (indexes.notEmpty())
		{
			sqliteCoreImports.add("index");
		}
		result.addAllIterable(indexes);

		return result.toImmutable();
	}

	/**
	 * Mirrors the Liquibase IndexGenerator: one index per foreign key, on the foreign key columns followed by the
	 * {@code to} columns, plus a recency index on system-temporal tables. Redundant indexes are dropped because every index costs rows written on each insert:
	 * an index whose columns are a prefix of the primary key is already served by the primary key index, and when
	 * several indexes have identical columns only the first by name is kept.
	 */
	private static ImmutableList<String> getIndexes(
		MutableList<IndexDefinition> candidates,
		ImmutableList<String> primaryKeyColumns
	)
	{
		MutableList<IndexDefinition> indexes = candidates.reject((each) ->
			isPrefixList(each.columns(), primaryKeyColumns)
		);

		MutableSet<String> keptIndexNames = indexes
			.groupBy(IndexDefinition::columns)
			.keyMultiValuePairsView()
			.collect((each) -> each.getTwo().collect(IndexDefinition::name).min())
			.toSet();

		return indexes
			.select((each) -> keptIndexNames.contains(each.name()))
			.collect((each) -> "\t\tindex(\"" + each.name() + "\").on(" + getColumnReferences(each.columns()) + ")")
			.toImmutable();
	}

	/**
	 * An index on (system_to, system_from) serves "current rows ordered by recency" and the global watermark query
	 * {@code WHERE system_to = sentinel AND system_from > ?} without scanning and sorting the whole table.
	 */
	private static Optional<IndexDefinition> getRecencyIndex(
		boolean systemTemporal,
		Optional<PrimitiveProperty> systemTo,
		Optional<PrimitiveProperty> systemFrom,
		String tableName
	)
	{
		if (!systemTemporal)
		{
			return Optional.empty();
		}
		return systemTo.flatMap((to) ->
			systemFrom.map((from) ->
				new IndexDefinition(
					tableName + "_idx_system_to_from",
					Lists.immutable.with(to.getName(), from.getName())
				)
			)
		);
	}

	private static boolean isPrefixList(ImmutableList<String> list1, ImmutableList<String> list2)
	{
		if (list1.size() > list2.size())
		{
			return false;
		}

		return list1.equals(list2.subList(0, list1.size()));
	}

	private static String getColumnReferences(ImmutableList<String> columns)
	{
		return columns.collect((column) -> "table." + column).makeString(", ");
	}

	private static String getRelationshipComments(Klass klass, String tableName)
	{
		return klass
			.getForeignKeys()
			.keyValuesView()
			.collect((pair) ->
				getRelationshipComment(
					pair.getOne().getName(),
					tableName,
					pair.getTwo().keysView().collect(NamedElement::getName).toList().toImmutable(),
					pair.getOne().getType(),
					pair.getTwo().valuesView().collect(NamedElement::getName).toList().toImmutable()
				)
			)
			.makeString("");
	}

	private static String getRelationshipComment(MappingForeignKey foreignKey, String tableName)
	{
		return getRelationshipComment(
			foreignKey.getName(),
			tableName,
			foreignKey.getColumns().collect(MappingColumn::getName),
			foreignKey.getAssociationEnd().getType(),
			foreignKey.getColumns().collect(MappingColumn::getKeyProperty).collect(NamedElement::getName)
		);
	}

	private static String getRelationshipComment(
		String relationshipName,
		String tableName,
		ImmutableList<String> columns,
		Klass referencedType,
		ImmutableList<String> referencedColumns
	)
	{
		String referencedTableName = TABLE_NAME_CONVERTER.convert(referencedType.getName());
		return (
			"// Relationship " +
			relationshipName +
			": " +
			tableName +
			" (" +
			columns.collect(COLUMN_NAME_CONVERTER::convert).makeString(", ") +
			") -> " +
			referencedTableName +
			" (" +
			referencedColumns.collect(COLUMN_NAME_CONVERTER::convert).makeString(", ") +
			")\n"
		);
	}

	private record IndexDefinition(String name, ImmutableList<String> columns)
	{
	}
}
