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

import java.util.Locale;
import java.util.Objects;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.ForeignKey;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import cool.klass.model.meta.domain.api.store.TableIndex;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.sorted.MutableSortedSet;

/**
 * Generates one Drizzle {@code sqliteTable} definition per Klass class.
 *
 * <p>Columns, primary keys, and indexes follow the Liquibase schema generator, with SQLite types. Temporal instants
 * are epoch milliseconds, the open-ended {@code to} sentinel is {@value #FAR_FUTURE_EPOCH_MILLIS}
 * (9999-12-31 23:59:59.999), and every temporal instant gets a VIRTUAL generated {@code _text} column that renders it
 * for humans. Foreign keys are emitted as comments only, never as constraints.
 */
public final class DrizzleTableGenerator
{
	public static final long FAR_FUTURE_EPOCH_MILLIS = 253_402_300_799_999L;

	private DrizzleTableGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getTable(@Nonnull Table table, @Nonnull MutableSortedSet<String> sqliteCoreImports)
	{
		Objects.requireNonNull(table);

		String columns = table
			.getColumns()
			.collect((column) -> DrizzleTableGenerator.getColumn(column, sqliteCoreImports))
			.makeString("");
		String generatedColumns = table
			.getColumns()
			.select(DrizzleTableGenerator::isEpochMillis)
			.collect((column) -> DrizzleTableGenerator.getGeneratedTextColumn(column, sqliteCoreImports))
			.makeString("");

		ImmutableList<String> constraints = DrizzleTableGenerator.getConstraints(table, sqliteCoreImports);
		String constraintsSourceCode = constraints.isEmpty() ?
			"" :
			"\t(table) => [\n" + constraints.collect((each) -> each + ",\n").makeString("") + "\t],\n";

		return (
			DrizzleTableGenerator.getRelationshipComments(table) +
			"export const " +
			DrizzleTableGenerator.getTableIdentifier(table) +
			" = sqliteTable(\n" +
			"\t\"" +
			DrizzleTableGenerator.getSqlName(table.getName()) +
			"\",\n" +
			"\t{\n" +
			columns +
			generatedColumns +
			"\t},\n" +
			constraintsSourceCode +
			");\n"
		);
	}

	private static String getSqlName(String name)
	{
		return name.toLowerCase(Locale.ROOT);
	}

	private static String getTableIdentifier(Table table)
	{
		return table
			.getClassMapping()
			.map((classMapping) -> CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_CAMEL, classMapping.getKlass().getName()))
			.orElseGet(() -> CaseFormat.UPPER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, table.getName()));
	}

	private static String getColumn(Column column, MutableSortedSet<String> sqliteCoreImports)
	{
		String columnBuilder = DrizzleColumnBuilder.getSourceCode(
			column,
			DrizzleTableGenerator.getSqlName(column.getName())
		);
		sqliteCoreImports.add(columnBuilder.substring(0, columnBuilder.indexOf('(')));

		String nullability = column.isOptional() ? "" : ".notNull()";
		String defaultValue = column.isTemporalTo() ? ".default(" + FAR_FUTURE_EPOCH_MILLIS + ")" : "";

		return "\t\t" + column.getAttributeName() + ": " + columnBuilder + nullability + defaultValue + ",\n";
	}

	/**
	 * Instants and temporal instants are stored as epoch milliseconds, and each gets a human-readable text column.
	 */
	private static boolean isEpochMillis(Column column)
	{
		return column.getType() == PrimitiveType.INSTANT || column.getType() == PrimitiveType.TEMPORAL_INSTANT;
	}

	private static String getGeneratedTextColumn(Column column, MutableSortedSet<String> sqliteCoreImports)
	{
		sqliteCoreImports.add("text");
		String sourceColumnName = DrizzleTableGenerator.getSqlName(column.getName());
		return (
			"\t\t" +
			column.getAttributeName() +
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

	private static ImmutableList<String> getConstraints(Table table, MutableSortedSet<String> sqliteCoreImports)
	{
		MutableList<String> result = Lists.mutable.empty();

		ImmutableList<Column> primaryKeyColumns = table.getPrimaryKeyColumns();
		if (primaryKeyColumns.notEmpty())
		{
			sqliteCoreImports.add("primaryKey");
			result.add(
				"\t\tprimaryKey(\n" +
					"\t\t\t{\n" +
					"\t\t\t\tcolumns: [" +
					DrizzleTableGenerator.getColumnReferences(primaryKeyColumns) +
					"],\n" +
					"\t\t\t},\n" +
					"\t\t)"
			);
		}

		ImmutableList<Column> fromColumns = table
			.getColumns()
			.select((column) -> column.getType() == PrimitiveType.TEMPORAL_INSTANT && !column.isTemporalTo());
		if (fromColumns.notEmpty())
		{
			sqliteCoreImports.add("uniqueIndex");
			String fromColumnNames = fromColumns
				.collect(Column::getName)
				.collect(DrizzleTableGenerator::getSqlName)
				.makeString("_");
			String indexName = DrizzleTableGenerator.getSqlName(table.getName()) + "_" + fromColumnNames + "_idx";
			ImmutableList<Column> uniqueColumns = table.getKeyColumns().newWithAll(fromColumns);
			result.add(
				"\t\tuniqueIndex(\"" +
					indexName +
					"\").on(" +
					DrizzleTableGenerator.getColumnReferences(uniqueColumns) +
					")"
			);
		}

		ImmutableList<String> indexes = DrizzleTableGenerator.getIndexes(table);
		if (indexes.notEmpty())
		{
			sqliteCoreImports.add("index");
		}
		result.addAllIterable(indexes);

		return result.toImmutable();
	}

	/**
	 * One index per foreign key, plus a recency index on system-temporal tables.
	 * Redundant indexes are dropped because every index costs rows written on each insert.
	 */
	private static ImmutableList<String> getIndexes(Table table)
	{
		return table
			.getIndexes()
			.newWithAll(DrizzleTableGenerator.getRecencyIndex(table))
			.reject(TableIndex::isServedByPrimaryKey)
			.distinctBy(TableIndex::columns)
			.collect(
				(index) ->
					"\t\tindex(\"" +
					DrizzleTableGenerator.getSqlName(table.getName()) +
					"_idx_" +
					DrizzleTableGenerator.getSqlName(index.name()) +
					"\").on(" +
					DrizzleTableGenerator.getColumnReferences(index.columns()) +
					")"
			);
	}

	/**
	 * An index on (system_to, system_from) serves "current rows ordered by recency" and the global watermark query
	 * {@code WHERE system_to = sentinel AND system_from > ?} without scanning and sorting the whole table.
	 */
	private static ImmutableList<TableIndex> getRecencyIndex(Table table)
	{
		return table.isSystemTemporal() ?
			Lists.immutable.with(
				new TableIndex(
					table,
					"SYSTEM_TO_FROM",
					Lists.immutable.with(table.getSystemToColumn(), table.getSystemFromColumn())
				)
			) :
			Lists.immutable.empty();
	}

	private static String getColumnReferences(ImmutableList<Column> columns)
	{
		return columns.collect((column) -> "table." + column.getAttributeName()).makeString(", ");
	}

	private static String getColumnNames(ImmutableList<Column> columns)
	{
		return columns.collect(Column::getName).collect(DrizzleTableGenerator::getSqlName).makeString(", ");
	}

	private static String getRelationshipComments(Table table)
	{
		return table.getForeignKeys().flatCollect(DrizzleTableGenerator::getRelationshipComments).makeString("");
	}

	private static ImmutableList<String> getRelationshipComments(ForeignKey foreignKey)
	{
		ImmutableList<String> names = foreignKey.getAssociationEnds().isEmpty() ?
			Lists.immutable.with(CaseFormat.UPPER_UNDERSCORE.to(CaseFormat.LOWER_CAMEL, foreignKey.getName())) :
			foreignKey.getAssociationEnds().collect(NamedElement::getName);
		return names.collect((name) -> DrizzleTableGenerator.getRelationshipComment(name, foreignKey.getJoin()));
	}

	private static String getRelationshipComment(String name, Join join)
	{
		return "// Relationship %s: %s (%s) -> %s (%s)%n".formatted(
			name,
			DrizzleTableGenerator.getSqlName(join.getSource().getName()),
			DrizzleTableGenerator.getColumnNames(join.getSourceColumns()),
			DrizzleTableGenerator.getSqlName(join.getTarget().getName()),
			DrizzleTableGenerator.getColumnNames(join.getTargetColumns())
		);
	}
}
