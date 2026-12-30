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

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Enumeration;
import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.EnumerationProperty;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.tuple.Pair;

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
		this.domainModel = Objects.requireNonNull(domainModel);
		this.associationJoins = Objects.requireNonNull(associationJoins);
		this.database = '[' + Objects.requireNonNull(databasePath) + ']';
		this.mappingPath = Objects.requireNonNull(mappingPath);
	}

	@Nonnull
	String getSourceCode()
	{
		ImmutableList<Klass> classes = LegendPureStoreGenerator.getPersistentClasses(this.domainModel);
		ImmutableList<ImmutableList<DataTypeProperty>> modelProperties = classes.collect(
			LegendPureModelGenerator::getModelProperties
		);

		ImmutableList<Enumeration> mappedEnumerations = modelProperties
			.flatCollect((classProperties) -> classProperties)
			.selectInstancesOf(EnumerationProperty.class)
			.collect(EnumerationProperty::getType);
		ImmutableList<String> enumerationMappings = this.domainModel
			.getEnumerations()
			.select(mappedEnumerations::contains)
			.collect(LegendPureMappingGenerator::getEnumerationMappingSourceCode);
		ImmutableList<String> classMappings = classes.zip(modelProperties).collect(this::getClassMappingSourceCode);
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
	private String getClassMappingSourceCode(@Nonnull Pair<Klass, ImmutableList<DataTypeProperty>> classAndProperties)
	{
		Klass klass = classAndProperties.getOne();
		ImmutableList<String> propertyMappings = classAndProperties
			.getTwo()
			.collectWith(this::getPropertyMappingSourceCode, klass);
		String properties = propertyMappings.isEmpty() ? "" : propertyMappings.makeString("", ",\n", "\n");
		return "  %s: Relational%n  {%n    ~mainTable %s%s%n%s  }%n".formatted(
			LegendPureNames.getElementPath(klass),
			this.database,
			LegendPureNames.getTableName(klass),
			properties
		);
	}

	@Nonnull
	private String getPropertyMappingSourceCode(@Nonnull DataTypeProperty dataTypeProperty, @Nonnull Klass klass)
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

	@Nonnull
	private static String getColumnSourceCode(@Nonnull Klass klass, @Nonnull DataTypeProperty dataTypeProperty)
	{
		Klass columnOwner = LegendPureStoreGenerator.getColumnOwner(klass, dataTypeProperty);
		String column =
			LegendPureNames.getTableName(columnOwner) + '.' + LegendPureNames.getColumnName(dataTypeProperty);
		if (columnOwner == klass)
		{
			return column;
		}

		ImmutableList<Klass> superClassChain = klass.getSuperClassChainWithThis();
		String joins = superClassChain
			.take(superClassChain.indexOf(columnOwner))
			.zip(superClassChain.drop(1))
			.collect(
				(subClassAndSuperClass) ->
					'@' +
					LegendPureStoreGenerator.getSuperClassJoinName(
						subClassAndSuperClass.getOne(),
						subClassAndSuperClass.getTwo()
					)
			)
			.makeString(" > ");
		return joins + " | " + column;
	}

	@Nonnull
	private String getAssociationMappingSourceCode(@Nonnull LegendPureAssociationJoins joins)
	{
		Association association = joins.association();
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
			joins.sourceEndJoin().name(),
			association.getTargetAssociationEnd().getName(),
			this.database,
			joins.targetEndJoin().name()
		);
	}
}
