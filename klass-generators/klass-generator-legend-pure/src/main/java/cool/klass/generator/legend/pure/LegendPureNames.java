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

package cool.klass.generator.legend.pure;

import java.util.Locale;
import java.util.Set;

import javax.annotation.Nonnull;

import cool.klass.generator.liquibase.schema.TableGenerator;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.PackageableElement;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;

/**
 * Names of Pure elements, tables, and columns.
 * Table and column names come from the Liquibase schema generator, so they match the tables that Klass applications create.
 */
final class LegendPureNames
{
	// The keywords of H2 and PostgreSQL that cannot be used as unquoted identifiers.
	private static final Set<String> RESERVED_WORDS = Set.of(
		"ALL",
		"ANALYSE",
		"ANALYZE",
		"AND",
		"ANY",
		"ARRAY",
		"AS",
		"ASC",
		"ASYMMETRIC",
		"AUTHORIZATION",
		"BETWEEN",
		"BINARY",
		"BOTH",
		"CASE",
		"CAST",
		"CHECK",
		"COLLATE",
		"COLUMN",
		"CONSTRAINT",
		"CREATE",
		"CROSS",
		"CURRENT_CATALOG",
		"CURRENT_DATE",
		"CURRENT_PATH",
		"CURRENT_ROLE",
		"CURRENT_SCHEMA",
		"CURRENT_TIME",
		"CURRENT_TIMESTAMP",
		"CURRENT_USER",
		"DAY",
		"DEFAULT",
		"DEFERRABLE",
		"DESC",
		"DISTINCT",
		"DO",
		"ELSE",
		"END",
		"EXCEPT",
		"EXISTS",
		"FALSE",
		"FETCH",
		"FOR",
		"FOREIGN",
		"FROM",
		"FULL",
		"GRANT",
		"GROUP",
		"GROUPS",
		"HAVING",
		"HOUR",
		"IF",
		"ILIKE",
		"IN",
		"INITIALLY",
		"INNER",
		"INTERSECT",
		"INTERVAL",
		"INTO",
		"IS",
		"JOIN",
		"KEY",
		"LATERAL",
		"LEADING",
		"LEFT",
		"LIKE",
		"LIMIT",
		"LOCALTIME",
		"LOCALTIMESTAMP",
		"MINUS",
		"MINUTE",
		"MONTH",
		"NATURAL",
		"NOT",
		"NULL",
		"OFFSET",
		"ON",
		"ONLY",
		"OR",
		"ORDER",
		"OUTER",
		"OVER",
		"PARTITION",
		"PLACING",
		"PRIMARY",
		"QUALIFY",
		"RANGE",
		"REFERENCES",
		"REGEXP",
		"RETURNING",
		"RIGHT",
		"ROW",
		"ROWNUM",
		"ROWS",
		"SECOND",
		"SELECT",
		"SESSION_USER",
		"SET",
		"SOME",
		"SYMMETRIC",
		"SYSTEM_USER",
		"TABLE",
		"THEN",
		"TO",
		"TOP",
		"TRAILING",
		"TRUE",
		"UESCAPE",
		"UNION",
		"UNIQUE",
		"UNKNOWN",
		"USER",
		"USING",
		"VALUE",
		"VALUES",
		"VARIADIC",
		"WHEN",
		"WHERE",
		"WINDOW",
		"WITH",
		"YEAR",
		"_ROWID_"
	);

	private LegendPureNames()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	static String getPackagePath(@Nonnull String packageName)
	{
		return packageName.replace(".", "::");
	}

	@Nonnull
	static String getElementPath(@Nonnull PackageableElement element)
	{
		return LegendPureNames.getPackagePath(element.getPackageName()) + "::model::" + element.getName();
	}

	@Nonnull
	static String getTableName(@Nonnull Klass klass)
	{
		return LegendPureNames.quoteIfReserved(TableGenerator.TABLE_NAME_CONVERTER.convert(klass.getName()));
	}

	@Nonnull
	static String getColumnName(@Nonnull DataTypeProperty dataTypeProperty)
	{
		return LegendPureNames.quoteIfReserved(
			TableGenerator.COLUMN_NAME_CONVERTER.convert(dataTypeProperty.getName())
		);
	}

	@Nonnull
	private static String quoteIfReserved(@Nonnull String identifier)
	{
		return RESERVED_WORDS.contains(identifier.toUpperCase(Locale.ROOT)) ? '"' + identifier + '"' : identifier;
	}
}
