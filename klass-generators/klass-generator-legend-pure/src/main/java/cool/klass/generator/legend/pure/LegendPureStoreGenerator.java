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

import java.util.Optional;
import java.util.stream.Stream;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

final class LegendPureStoreGenerator
{
	private static final String RELADOMO_INFINITY_DATE = "INFINITY_DATE = %9999-12-01T23:59:00.0000";

	private LegendPureStoreGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	static String getSourceCode(
		@Nonnull DomainModel domainModel,
		@Nonnull ImmutableList<LegendPureAssociationJoins> associationJoins,
		@Nonnull String databasePath
	)
	{
		ImmutableList<Klass> classes = LegendPureStoreGenerator.getPersistentClasses(domainModel);

		String tables = classes.collect(LegendPureStoreGenerator::getTableSourceCode).makeString("\n");

		ImmutableList<LegendPureJoin> joins = classes
			.flatCollect(LegendPureStoreGenerator::getSubClassJoins)
			.newWithAll(associationJoins.flatCollect(LegendPureAssociationJoins::getJoins));
		String joinsSourceCode = joins.isEmpty() ?
			"" :
			"\n" + joins.collect(LegendPureJoin::getSourceCode).makeString("");

		return "###Relational%nDatabase %s%n(%n%s%s)%n".formatted(databasePath, tables, joinsSourceCode);
	}

	@Nonnull
	static ImmutableList<Klass> getPersistentClasses(@Nonnull DomainModel domainModel)
	{
		return domainModel.getClasses().reject(Klass::isTransient);
	}

	@Nonnull
	static Klass getColumnOwner(@Nonnull Klass klass, @Nonnull DataTypeProperty dataTypeProperty)
	{
		return klass
			.getSuperClassChainWithThis()
			.detectWith(LegendPureStoreGenerator::hasColumn, dataTypeProperty.getName());
	}

	private static boolean hasColumn(@Nonnull Klass klass, @Nonnull String propertyName)
	{
		return klass.getStoredDataTypeProperties().collect(NamedElement::getName).contains(propertyName);
	}

	@Nonnull
	private static ImmutableList<LegendPureJoin> getSubClassJoins(@Nonnull Klass superClass)
	{
		return superClass
			.getSubClasses()
			.reject(Klass::isTransient)
			.collectWith(LegendPureStoreGenerator::getSuperClassJoin, superClass);
	}

	@Nonnull
	private static LegendPureJoin getSuperClassJoin(@Nonnull Klass subClass, @Nonnull Klass superClass)
	{
		String subTable = LegendPureNames.getTableName(subClass);
		String superTable = LegendPureNames.getTableName(superClass);
		String condition = superClass
			.getKeyProperties()
			.collect(LegendPureNames::getColumnName)
			.collect((column) -> "%s.%s = %s.%s".formatted(subTable, column, superTable, column))
			.makeString(" and ");
		return new LegendPureJoin(LegendPureStoreGenerator.getSuperClassJoinName(subClass, superClass), condition);
	}

	@Nonnull
	static String getSuperClassJoinName(@Nonnull Klass subClass, @Nonnull Klass superClass)
	{
		return subClass.getName() + '_' + superClass.getName();
	}

	@Nonnull
	private static String getTableSourceCode(@Nonnull Klass klass)
	{
		String columns = klass
			.getStoredDataTypeProperties()
			.collect(LegendPureStoreGenerator::getColumnSourceCode)
			.makeString(",\n");
		return "  Table %s%n  (%n%s%s%n  )%n".formatted(
			LegendPureNames.getTableName(klass),
			LegendPureStoreGenerator.getMilestoningSourceCode(klass),
			columns
		);
	}

	@Nonnull
	private static String getMilestoningSourceCode(@Nonnull Klass klass)
	{
		Optional<String> business = LegendPureStoreGenerator.getMilestoningClause(
			"business(BUS_FROM = %s, BUS_THRU = %s, %s)",
			klass.getValidFromProperty(),
			klass.getValidToProperty()
		);
		Optional<String> processing = LegendPureStoreGenerator.getMilestoningClause(
			"processing(PROCESSING_IN = %s, PROCESSING_OUT = %s, %s)",
			klass.getSystemFromProperty(),
			klass.getSystemToProperty()
		);
		ImmutableList<String> clauses = Lists.immutable.fromStream(
			Stream.concat(business.stream(), processing.stream())
		);

		return clauses.isEmpty() ? "" : "    milestoning(%s)%n".formatted(clauses.makeString(", "));
	}

	@Nonnull
	private static Optional<String> getMilestoningClause(
		@Nonnull String format,
		@Nonnull Optional<PrimitiveProperty> fromProperty,
		@Nonnull Optional<PrimitiveProperty> toProperty
	)
	{
		return fromProperty
			.map(LegendPureNames::getColumnName)
			.flatMap((fromColumn) ->
				toProperty
					.map(LegendPureNames::getColumnName)
					.map((toColumn) -> format.formatted(fromColumn, toColumn, RELADOMO_INFINITY_DATE))
			);
	}

	@Nonnull
	private static String getColumnSourceCode(@Nonnull DataTypeProperty dataTypeProperty)
	{
		String constraint = dataTypeProperty.isKey() || dataTypeProperty.isTo() ? " PRIMARY KEY" : "";
		return "    %s %s%s".formatted(
			LegendPureNames.getColumnName(dataTypeProperty),
			LegendPureColumnTypeVisitor.getColumnType(dataTypeProperty),
			constraint
		);
	}
}
