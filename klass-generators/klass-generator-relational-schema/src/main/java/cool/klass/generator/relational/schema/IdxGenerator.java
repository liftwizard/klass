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

import cool.klass.model.meta.domain.api.store.Table;
import cool.klass.model.meta.domain.api.store.TableIndex;

public final class IdxGenerator
{
	private IdxGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getIdx(Table table)
	{
		String primaryKeyIndex = "alter table %s add constraint %s primary key (%s);%n".formatted(
			table.getName(),
			table.getName() + "_PK",
			DdlGenerator.getColumnNames(table.getPrimaryKeyColumns())
		);
		return primaryKeyIndex + table.getIndexes().collect(IdxGenerator::getIndex).makeString("");
	}

	private static String getIndex(TableIndex index)
	{
		String tableName = index.table().getName();
		return "create index %s on %s(%s);%n".formatted(
			tableName + "_IDX_" + index.name(),
			tableName,
			DdlGenerator.getColumnNames(index.columns())
		);
	}
}
