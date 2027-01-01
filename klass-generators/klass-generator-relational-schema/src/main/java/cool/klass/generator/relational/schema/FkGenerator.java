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

import java.util.Optional;

import cool.klass.model.meta.domain.api.store.ForeignKey;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.list.ImmutableList;

public final class FkGenerator
{
	private FkGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static Optional<String> getFk(Table table)
	{
		return Optional.of(table.getConstrainedForeignKeys())
			.filter(ImmutableList::notEmpty)
			.map((foreignKeys) -> foreignKeys.collect(FkGenerator::getForeignKey).makeString("\n"));
	}

	private static String getForeignKey(ForeignKey foreignKey)
	{
		Join join = foreignKey.getJoin();
		String tableName = join.getSource().getName();

		// language=SQL
		var format = """
			alter table %s add constraint %s foreign key (
			    %s
			)
			references %s(
			    %s
			);
			""";

		return format.formatted(
			tableName,
			tableName + "_FK_" + foreignKey.getName(),
			DdlGenerator.getColumnNames(join.getSourceColumns()),
			join.getTarget().getName(),
			DdlGenerator.getColumnNames(join.getTargetColumns())
		);
	}
}
