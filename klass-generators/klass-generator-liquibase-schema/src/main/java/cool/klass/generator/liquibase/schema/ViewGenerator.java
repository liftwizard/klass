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

import cool.klass.generator.relational.mapping.SqlCriteriaVisitor;
import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.property.Aggregation;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * Generates the view that computes a class's aggregate properties, with one row per current row of the class.
 */
public final class ViewGenerator
{
	// UtcInfinityTimestamp, the 'to' value of current rows
	private static final String INFINITY = "timestamp '9999-12-01 23:59:00'";

	private ViewGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getView(@Nonnull Klass klass, int ordinal)
	{
		ImmutableList<Aggregation> aggregations = klass.getAggregations();
		if (aggregations.isEmpty())
		{
			return "";
		}

		String tableName = TableGenerator.TABLE_NAME_CONVERTER.convert(klass.getName());
		String viewName = tableName + "_AGGREGATES";

		ImmutableList<String> keyColumns = klass
			.getKeyProperties()
			.collect((keyProperty) -> "                owning." + ViewGenerator.getColumnName(keyProperty));
		ImmutableList<String> aggregateColumns = aggregations.collect(ViewGenerator::getAggregateColumn);
		String columns = keyColumns.newWithAll(aggregateColumns).makeString(",\n");

		// The changelog quotes all objects, so the query does too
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
			" owning" +
			ViewGenerator.getCurrentRowsCriteria(klass, "owning", "\n            where ") +
			"\n" +
			"        </createView>\n" +
			"    </changeSet>\n\n"
		);
	}

	private static String getAggregateColumn(@Nonnull Aggregation aggregation)
	{
		DataTypeProperty aggregateProperty = aggregation.getOwningProperty();
		Klass aggregatedClass = aggregation.getAssociationEnd().getType();

		String foreignKeyCriteria = aggregation
			.getAssociationEnd()
			.getOpposite()
			.getForeignKeys()
			.keyValuesView()
			.collect((pair) ->
				"aggregated.%s = owning.%s".formatted(
					ViewGenerator.getColumnName(pair.getOne()),
					ViewGenerator.getColumnName(pair.getTwo())
				)
			)
			.makeString(" and ");
		// The owning class is 'this' in the relationship when the aggregated end is the association's target end
		AssociationEnd associationEnd = aggregation.getAssociationEnd();
		Association association = associationEnd.getOwningAssociation();
		boolean owningClassIsThis = associationEnd.equals(association.getTargetAssociationEnd());
		var criteriaVisitor = new SqlCriteriaVisitor(
			owningClassIsThis ? "owning" : "aggregated",
			owningClassIsThis ? "aggregated" : "owning",
			ViewGenerator::getColumnName
		);
		association
			.getCriteria()
			.getFilterCriteria()
			.each((criteria) -> criteria.visit(criteriaVisitor));
		// The view is written inside an XML element, where operators like '<>' and '<=' must be escaped
		String joinCriteria = foreignKeyCriteria + criteriaVisitor.getSql().replace("&", "&amp;").replace("<", "&lt;");
		String rows = "from %s aggregated where %s%s".formatted(
			ViewGenerator.quote(TableGenerator.TABLE_NAME_CONVERTER.convert(aggregatedClass.getName())),
			joinCriteria,
			ViewGenerator.getCurrentRowsCriteria(aggregatedClass, "aggregated", " and ")
		);
		String column = aggregation
			.getAggregatedProperty()
			.map((property) -> "aggregated." + ViewGenerator.getColumnName(property))
			.orElse("");

		// Correlated subqueries need no joins or grouping
		String expression = switch (aggregation.getFunction())
		{
			case COUNT -> ViewGenerator.castToInteger(aggregateProperty, "(select count(*) %s)".formatted(rows));
			// H2 cannot parse a bare exists predicate when it inlines the view into a query
			case EXISTS -> "(select count(*) > 0 %s)".formatted(rows);
			case NOT_EXISTS -> "(select count(*) = 0 %s)".formatted(rows);
			// A sum over no rows is 0, and databases widen sums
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
