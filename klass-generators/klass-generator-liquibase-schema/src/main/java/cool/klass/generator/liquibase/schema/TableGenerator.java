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

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.generator.relational.mapping.RelationalDataType;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.Table;

public final class TableGenerator
{
	private TableGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getTable(@Nonnull Table table, int ordinal)
	{
		Objects.requireNonNull(table);

		String columnsSourceCode = table.getColumns().collect(TableGenerator::getColumnSourceCode).makeString("\n");

		return (
			"    <changeSet author=\"Klass\" id=\"initial-table-" +
			ordinal +
			"-" +
			table.getName() +
			"\">\n" +
			"        <createTable tableName=\"" +
			table.getName() +
			"\">\n" +
			columnsSourceCode +
			"        </createTable>\n" +
			"    </changeSet>\n\n"
		);
	}

	private static String getColumnSourceCode(Column column)
	{
		String dataType = RelationalDataType.getSourceCode(column);
		String nullability = column.isOptional() ? "" : " nullable=\"false\"";
		String primaryKey = TableGenerator.getPrimaryKey(column);

		if (nullability.isEmpty() && primaryKey.isEmpty())
		{
			return "            <column name=\"" + column.getName() + "\" type=\"" + dataType + "\" />\n";
		}

		return (
			"            <column name=\"" +
			column.getName() +
			"\" type=\"" +
			dataType +
			"\">\n" +
			"                <constraints" +
			nullability +
			primaryKey +
			" />\n" +
			"            </column>\n"
		);
	}

	private static String getPrimaryKey(Column column)
	{
		return column.getTable().getPrimaryKeyColumns().contains(column) ?
			" primaryKey=\"true\" primaryKeyName=\"" + column.getTable().getName() + "_PK\"" :
			"";
	}
}
