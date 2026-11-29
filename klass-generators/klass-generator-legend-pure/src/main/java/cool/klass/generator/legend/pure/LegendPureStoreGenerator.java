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

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * Generates the {@code ###Relational} section: one Database with a Table per persistent class, a Join per
 * subclass to its superclass, and the Joins of each association.
 */
final class LegendPureStoreGenerator
{
	// The infinity of Reladomo, which is what Klass applications write to the "to" columns of current rows
	private static final String INFINITY_DATE = "INFINITY_DATE = %9999-12-01T23:59:00.0000";

	private LegendPureStoreGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	static String getSourceCode(@Nonnull DomainModel domainModel, @Nonnull String databasePath)
	{
		ImmutableList<Klass> classes = LegendPureTables.getPersistentClasses(domainModel);

		String tables = classes.collect(LegendPureStoreGenerator::getTableSourceCode).makeString("\n");

		ImmutableList<LegendPureJoin> superClassJoins = classes
			.select((each) -> each.getSuperClass().isPresent())
			.collect(LegendPureStoreGenerator::getSuperClassJoin);
		ImmutableList<LegendPureJoin> associationJoins = domainModel
			.getAssociations()
			.flatCollect((each) -> LegendPureAssociationJoins.of(each).getJoins());
		ImmutableList<LegendPureJoin> joins = superClassJoins.newWithAll(associationJoins);
		String joinsSourceCode = joins.isEmpty() ?
			"" :
			"\n" + joins.collect(LegendPureJoin::getSourceCode).makeString("");

		return "###Relational\nDatabase %s\n(\n%s%s)\n".formatted(databasePath, tables, joinsSourceCode);
	}

	@Nonnull
	static String getSuperClassJoinName(@Nonnull Klass subClass)
	{
		return subClass.getName() + '_' + subClass.getSuperClass().orElseThrow().getName();
	}

	@Nonnull
	private static LegendPureJoin getSuperClassJoin(@Nonnull Klass subClass)
	{
		Klass superClass = subClass.getSuperClass().orElseThrow();
		String subTable = LegendPureNames.getTableName(subClass);
		String superTable = LegendPureNames.getTableName(superClass);
		String condition = superClass
			.getKeyProperties()
			.collect(LegendPureNames::getColumnName)
			.collect((column) -> "%s.%s = %s.%s".formatted(subTable, column, superTable, column))
			.makeString(" and ");
		return new LegendPureJoin(getSuperClassJoinName(subClass), condition);
	}

	@Nonnull
	private static String getTableSourceCode(@Nonnull Klass klass)
	{
		ImmutableList<DataTypeProperty> columnProperties = LegendPureTables.getColumnProperties(klass);
		String columns = columnProperties.collect(LegendPureStoreGenerator::getColumnSourceCode).makeString(",\n");
		return "  Table %s\n  (\n%s%s\n  )\n".formatted(
			LegendPureNames.getTableName(klass),
			getMilestoningSourceCode(klass, columnProperties),
			columns
		);
	}

	@Nonnull
	private static String getMilestoningSourceCode(
		@Nonnull Klass klass,
		@Nonnull ImmutableList<DataTypeProperty> columnProperties
	)
	{
		Optional<String> business = getMilestoningSourceCode(
			"business(BUS_FROM = %s, BUS_THRU = %s, %s)",
			klass.getValidFromProperty(),
			klass.getValidToProperty(),
			columnProperties
		);
		Optional<String> processing = getMilestoningSourceCode(
			"processing(PROCESSING_IN = %s, PROCESSING_OUT = %s, %s)",
			klass.getSystemFromProperty(),
			klass.getSystemToProperty(),
			columnProperties
		);

		if (business.isEmpty() && processing.isEmpty())
		{
			return "";
		}
		if (business.isPresent() && processing.isPresent())
		{
			return "    milestoning(%s, %s)\n".formatted(business.get(), processing.get());
		}
		return "    milestoning(%s)\n".formatted(business.or(() -> processing).get());
	}

	@Nonnull
	private static Optional<String> getMilestoningSourceCode(
		@Nonnull String format,
		@Nonnull Optional<PrimitiveProperty> fromProperty,
		@Nonnull Optional<PrimitiveProperty> toProperty,
		@Nonnull ImmutableList<DataTypeProperty> columnProperties
	)
	{
		if (
			fromProperty.isEmpty() ||
			toProperty.isEmpty() ||
			!columnProperties.contains(fromProperty.get()) ||
			!columnProperties.contains(toProperty.get())
		)
		{
			return Optional.empty();
		}

		String result = format.formatted(
			LegendPureNames.getColumnName(fromProperty.get()),
			LegendPureNames.getColumnName(toProperty.get()),
			INFINITY_DATE
		);
		return Optional.of(result);
	}

	@Nonnull
	private static String getColumnSourceCode(@Nonnull DataTypeProperty dataTypeProperty)
	{
		return "    %s %s%s".formatted(
			LegendPureNames.getColumnName(dataTypeProperty),
			LegendPureColumnTypeVisitor.getColumnType(dataTypeProperty),
			getConstraint(dataTypeProperty)
		);
	}

	@Nonnull
	private static String getConstraint(@Nonnull DataTypeProperty dataTypeProperty)
	{
		if (dataTypeProperty.isKey() || dataTypeProperty.isTo())
		{
			return " PRIMARY KEY";
		}
		return dataTypeProperty.isTemporalInstant() || dataTypeProperty.isRequired() ? " NOT NULL" : "";
	}
}
