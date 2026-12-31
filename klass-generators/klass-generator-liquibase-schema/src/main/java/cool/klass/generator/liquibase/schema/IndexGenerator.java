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

import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.Table;
import cool.klass.model.meta.domain.api.store.TableIndex;

public final class IndexGenerator
{
	private IndexGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getIndex(Table table, int ordinal)
	{
		return table.getIndexes().collectWith(IndexGenerator::getIndex, ordinal).makeString("");
	}

	private static String getIndex(TableIndex index, int ordinal)
	{
		String indexName = index.table().getName() + "_IDX_" + index.name();

		// language=XML
		return (
			"    <changeSet author=\"Klass\" id=\"initial-indices-" +
			ordinal +
			"-" +
			indexName +
			"\">\n" +
			"        <createIndex\n" +
			"                indexName=\"" +
			indexName +
			"\"\n" +
			"                tableName=\"" +
			index.table().getName() +
			"\">\n" +
			index
				.columns()
				.collect(Column::getName)
				.collect((columnName) -> "            <column name=\"" + columnName + "\" />\n")
				.makeString("") +
			"        </createIndex>\n" +
			"    </changeSet>\n\n"
		);
	}
}
