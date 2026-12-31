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

package cool.klass.generator.relational.schema;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.generator.relational.mapping.RelationalDataType;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.list.ImmutableList;

public final class DdlGenerator
{
	private DdlGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getDdl(@Nonnull Table table)
	{
		Objects.requireNonNull(table);

		var format = """
			drop table if exists {0};

			create table {0}
			(
			{1}
			);
			""";
		return MessageFormat.format(
			format,
			table.getName(),
			table.getColumns().collect(DdlGenerator::getColumnSourceCode).makeString(",\n")
		);
	}

	@Nonnull
	static String getColumnNames(@Nonnull ImmutableList<Column> columns)
	{
		return columns.collect(DdlGenerator::getColumnName).makeString(", ");
	}

	private static String getColumnName(Column column)
	{
		return column.getName().toLowerCase(Locale.ROOT);
	}

	private static String getColumnSourceCode(Column column)
	{
		return "    %s %s%s".formatted(
			DdlGenerator.getColumnName(column),
			RelationalDataType.getSourceCode(column),
			column.isOptional() ? "" : " not null"
		);
	}
}
