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

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Enumeration;
import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.EnumerationProperty;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * Generates the {@code ###Mapping} section: one Mapping with an enumeration mapping per enumeration that a mapped property uses, a Relational class mapping per persistent class, and an association mapping per association.
 */
final class LegendPureMappingGenerator
{
	@Nonnull
	private final DomainModel domainModel;

	@Nonnull
	private final ImmutableList<LegendPureAssociationJoins> associationJoins;

	@Nonnull
	private final String database;

	@Nonnull
	private final String mappingPath;

	LegendPureMappingGenerator(
		@Nonnull DomainModel domainModel,
		@Nonnull ImmutableList<LegendPureAssociationJoins> associationJoins,
		@Nonnull String databasePath,
		@Nonnull String mappingPath
	)
	{
		this.domainModel = domainModel;
		this.associationJoins = associationJoins;
		this.database = '[' + databasePath + ']';
		this.mappingPath = mappingPath;
	}

	@Nonnull
	String getSourceCode()
	{
		ImmutableList<Klass> classes = LegendPureTables.getPersistentClasses(this.domainModel);

		ImmutableList<ImmutableList<DataTypeProperty>> mappedProperties = classes.collect(
			LegendPureTables::getMappedProperties
		);
		ImmutableList<Enumeration> storedEnumerations = mappedProperties
			.flatCollect((each) -> each)
			.selectInstancesOf(EnumerationProperty.class)
			.collect(EnumerationProperty::getType)
			.distinct();
		ImmutableList<String> enumerationMappings = this.domainModel
			.getEnumerations()
			.select(storedEnumerations::contains)
			.collect(LegendPureMappingGenerator::getEnumerationMappingSourceCode);
		ImmutableList<String> classMappings = classes.collectWithIndex((klass, index) ->
			this.getClassMappingSourceCode(klass, mappedProperties.get(index))
		);
		ImmutableList<String> associationMappings = this.associationJoins
			.select(LegendPureAssociationJoins::isSupported)
			.collect(this::getAssociationMappingSourceCode);

		String elements = enumerationMappings
			.newWithAll(classMappings)
			.newWithAll(associationMappings)
			.makeString("\n");
		return "###Mapping%nMapping %s%n(%n%s)%n".formatted(this.mappingPath, elements);
	}

	@Nonnull
	private static String getEnumerationMappingSourceCode(@Nonnull Enumeration enumeration)
	{
		// Klass applications store the pretty name of the enumeration literal
		String literals = enumeration
			.getEnumerationLiterals()
			.collect(LegendPureMappingGenerator::getEnumerationLiteralSourceCode)
			.makeString(",\n");
		return "  %s: EnumerationMapping %s%n  {%n%s%n  }%n".formatted(
			LegendPureNames.getElementPath(enumeration),
			enumeration.getName(),
			literals
		);
	}

	@Nonnull
	private static String getEnumerationLiteralSourceCode(@Nonnull EnumerationLiteral enumerationLiteral)
	{
		String prettyName = enumerationLiteral.getPrettyName().replace("\\", "\\\\").replace("'", "\\'");
		return "    %s: ['%s']".formatted(enumerationLiteral.getName(), prettyName);
	}

	@Nonnull
	private String getClassMappingSourceCode(
		@Nonnull Klass klass,
		@Nonnull ImmutableList<DataTypeProperty> mappedProperties
	)
	{
		// A class whose properties are all private has a main table and no property mappings
		String properties = mappedProperties
			.collect((each) -> this.getPropertyMappingSourceCode(klass, each))
			.makeString("", ",\n", "\n");
		return "  %s: Relational%n  {%n    ~mainTable %s%s%n%s  }%n".formatted(
			LegendPureNames.getElementPath(klass),
			this.database,
			LegendPureNames.getTableName(klass),
			mappedProperties.isEmpty() ? "" : properties
		);
	}

	@Nonnull
	private String getPropertyMappingSourceCode(@Nonnull Klass klass, @Nonnull DataTypeProperty dataTypeProperty)
	{
		String enumerationMapping =
			dataTypeProperty instanceof EnumerationProperty enumerationProperty ?
				"EnumerationMapping " + enumerationProperty.getType().getName() + ": " :
				"";
		return "    %s: %s%s%s".formatted(
			dataTypeProperty.getName(),
			enumerationMapping,
			this.database,
			LegendPureMappingGenerator.getColumnSourceCode(klass, dataTypeProperty)
		);
	}

	/**
	 * The column in the table of the class, or the path of joins to the superclass table that holds the column.
	 */
	@Nonnull
	private static String getColumnSourceCode(@Nonnull Klass klass, @Nonnull DataTypeProperty dataTypeProperty)
	{
		Klass columnOwner = LegendPureTables.getColumnOwner(klass, dataTypeProperty);
		String column =
			LegendPureNames.getTableName(columnOwner) + '.' + LegendPureNames.getColumnName(dataTypeProperty);
		if (columnOwner == klass)
		{
			return column;
		}

		String joins = klass
			.getSuperClassChainWithThis()
			.takeWhile((each) -> each != columnOwner)
			.collect((each) -> '@' + LegendPureStoreGenerator.getSuperClassJoinName(each))
			.makeString(" > ");
		return joins + " | " + column;
	}

	@Nonnull
	private String getAssociationMappingSourceCode(@Nonnull LegendPureAssociationJoins joins)
	{
		Association association = joins.getAssociation();
		return """
			  %s: Relational
			  {
			    AssociationMapping
			    (
			      %s: %s@%s,
			      %s: %s@%s
			    )
			  }
			""".formatted(
			LegendPureNames.getElementPath(association),
			association.getSourceAssociationEnd().getName(),
			this.database,
			joins.getSourceEndJoinName(),
			association.getTargetAssociationEnd().getName(),
			this.database,
			joins.getTargetEndJoinName()
		);
	}
}
