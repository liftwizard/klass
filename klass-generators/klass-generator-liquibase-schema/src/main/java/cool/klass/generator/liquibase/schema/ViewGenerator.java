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

package cool.klass.generator.liquibase.schema;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.property.Aggregation;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * Generates the view that computes a class's aggregate properties, like {@code numberOfVotes: Long { count(this.votes) }}.
 * The view has the key columns of the class and one column per aggregate property, and one row per current row of the class.
 */
public final class ViewGenerator
{
	// The same instant as UtcInfinityTimestamp, which Reladomo stores in the 'to' column of current rows
	private static final String INFINITY = "timestamp '9999-12-01 23:59:00'";

	private ViewGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getView(@Nonnull Klass klass, int ordinal)
	{
		ImmutableList<DataTypeProperty> aggregateProperties = klass.getAggregateProperties();
		if (aggregateProperties.isEmpty())
		{
			return "";
		}

		String tableName = TableGenerator.TABLE_NAME_CONVERTER.convert(klass.getName());
		String viewName = tableName + "_AGGREGATES";

		ImmutableList<String> keyColumns = klass
			.getKeyProperties()
			.collect((keyProperty) -> "                t." + ViewGenerator.getColumnName(keyProperty));
		ImmutableList<String> aggregateColumns = aggregateProperties.collect(ViewGenerator::getAggregateColumn);
		String columns = keyColumns.newWithAll(aggregateColumns).makeString(",\n");

		// The changelog quotes all objects, so the view's query quotes its identifiers too
		return (
			"    <changeSet author=\"Klass\" id=\"initial-view-" +
			ordinal +
			"-" +
			viewName +
			"\">\n" +
			"        <createView viewName=\"" +
			viewName +
			"\">\n" +
			"            select\n" +
			columns +
			"\n" +
			"            from " +
			ViewGenerator.quote(tableName) +
			" t" +
			ViewGenerator.getCurrentRowsCriteria(klass, "t", "\n            where ") +
			"\n" +
			"        </createView>\n" +
			"    </changeSet>\n\n"
		);
	}

	private static String getAggregateColumn(@Nonnull DataTypeProperty aggregateProperty)
	{
		Aggregation aggregation = aggregateProperty.getAggregation().orElseThrow();
		Klass aggregatedClass = aggregation.getAssociationEnd().getType();

		String joinCriteria = aggregation
			.getForeignKeys()
			.keyValuesView()
			.collect((pair) ->
				"c.%s = t.%s".formatted(
					ViewGenerator.getColumnName(pair.getOne()),
					ViewGenerator.getColumnName(pair.getTwo())
				)
			)
			.makeString(" and ");
		String rows = "from %s c where %s%s".formatted(
			ViewGenerator.quote(TableGenerator.TABLE_NAME_CONVERTER.convert(aggregatedClass.getName())),
			joinCriteria,
			ViewGenerator.getCurrentRowsCriteria(aggregatedClass, "c", " and ")
		);
		String column = aggregation
			.getAggregatedProperty()
			.map((property) -> "c." + ViewGenerator.getColumnName(property))
			.orElse("");

		// Each aggregate is a correlated subquery, so several aggregates over different association ends need no joins or grouping
		String expression = switch (aggregation.getFunction())
		{
			case COUNT -> ViewGenerator.castToInteger(aggregateProperty, "(select count(*) %s)".formatted(rows));
			// A scalar subquery rather than an exists predicate: H2 inlines the view into queries that filter by this column, and cannot parse a bare exists predicate there
			case EXISTS -> "(select count(*) > 0 %s)".formatted(rows);
			case NOT_EXISTS -> "(select count(*) = 0 %s)".formatted(rows);
			// The sum over no rows is 0, not null, like a count, and cast back to the property's type because databases widen sums
			case SUM -> "cast(coalesce((select sum(%s) %s), 0) as %s)".formatted(
				column,
				rows,
				ViewGenerator.getSqlType(aggregateProperty)
			);
			case AVERAGE -> "(select avg(cast(%s as double precision)) %s)".formatted(column, rows);
			case MIN -> "(select min(%s) %s)".formatted(column, rows);
			case MAX -> "(select max(%s) %s)".formatted(column, rows);
		};
		return "                %s as %s".formatted(expression, ViewGenerator.getColumnName(aggregateProperty));
	}

	private static String castToInteger(@Nonnull DataTypeProperty aggregateProperty, String expression)
	{
		boolean isInteger =
			aggregateProperty instanceof PrimitiveProperty primitiveProperty &&
			primitiveProperty.getType() == PrimitiveType.INTEGER;
		return isInteger ? "cast(" + expression + " as integer)" : expression;
	}

	private static String getSqlType(@Nonnull DataTypeProperty numericProperty)
	{
		PrimitiveType primitiveType = ((PrimitiveProperty) numericProperty).getType();
		return switch (primitiveType)
		{
			case INTEGER -> "integer";
			case LONG -> "bigint";
			case FLOAT -> "real";
			case DOUBLE -> "double precision";
			default -> throw new AssertionError(numericProperty);
		};
	}

	private static String getCurrentRowsCriteria(@Nonnull Klass klass, String alias, String prefix)
	{
		ImmutableList<String> criteria = klass
			.getDataTypeProperties()
			.select(DataTypeProperty::isTo)
			.collect((toProperty) -> "%s.%s = %s".formatted(alias, ViewGenerator.getColumnName(toProperty), INFINITY));
		return criteria.isEmpty() ? "" : prefix + criteria.makeString(" and ");
	}

	private static String getColumnName(@Nonnull DataTypeProperty dataTypeProperty)
	{
		return ViewGenerator.quote(TableGenerator.COLUMN_NAME_CONVERTER.convert(dataTypeProperty.getName()));
	}

	private static String quote(String identifier)
	{
		return "\"" + identifier + "\"";
	}
}
