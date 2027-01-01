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

import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.ForeignKey;
import cool.klass.model.meta.domain.api.store.Table;

public final class ForeignKeyGenerator
{
	private ForeignKeyGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getForeignKeys(Table table, int ordinal)
	{
		return table
			.getConstrainedForeignKeys()
			.reject(ForeignKeyGenerator::isSelfToOneOptional)
			.collectWith(ForeignKeyGenerator::getForeignKey, ordinal)
			.makeString("");
	}

	private static boolean isSelfToOneOptional(ForeignKey foreignKey)
	{
		return (
			foreignKey.getAssociationEnds().notEmpty() &&
			foreignKey.getAssociationEnds().allSatisfy(ForeignKeyGenerator::isSelfToOneOptional)
		);
	}

	private static boolean isSelfToOneOptional(AssociationEnd associationEnd)
	{
		return associationEnd.isToSelf() && !associationEnd.getMultiplicity().isRequired();
	}

	private static String getForeignKey(ForeignKey foreignKey, int ordinal)
	{
		String tableName = foreignKey.getJoin().getSource().getName();
		String constraintName = tableName + "_FK_" + foreignKey.getName();

		// language=XML
		var format = """
			    <changeSet author="Klass" id="initial-foreign-key-%d-%s">
			        <addForeignKeyConstraint
			                constraintName="%s"
			                baseTableName="%s"
			                baseColumnNames="%s"
			                referencedTableName="%s"
			                referencedColumnNames="%s"
			        />
			    </changeSet>

			""";

		return format.formatted(
			ordinal,
			constraintName,
			constraintName,
			tableName,
			foreignKey.getJoin().getSourceColumns().collect(Column::getName).makeString(", "),
			foreignKey.getJoin().getTarget().getName(),
			foreignKey.getJoin().getTargetColumns().collect(Column::getName).makeString(", ")
		);
	}
}
