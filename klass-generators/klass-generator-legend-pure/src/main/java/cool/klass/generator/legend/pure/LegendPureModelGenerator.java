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
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.DataType;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Enumeration;
import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

final class LegendPureModelGenerator
{
	private LegendPureModelGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	static String getSourceCode(
		@Nonnull DomainModel domainModel,
		@Nonnull ImmutableList<LegendPureAssociationJoins> associationJoins
	)
	{
		ImmutableList<String> enumerations = domainModel
			.getEnumerations()
			.collect(LegendPureModelGenerator::getEnumerationSourceCode);
		ImmutableList<String> classifiers = domainModel
			.getClassifiers()
			.collect(LegendPureModelGenerator::getClassifierSourceCode);
		ImmutableList<String> associations = associationJoins.collect(
			LegendPureModelGenerator::getAssociationSourceCode
		);

		return "###Pure\n" + enumerations.newWithAll(classifiers).newWithAll(associations).makeString("\n");
	}

	@Nonnull
	private static String getEnumerationSourceCode(@Nonnull Enumeration enumeration)
	{
		String literals = enumeration
			.getEnumerationLiterals()
			.collect(LegendPureModelGenerator::getEnumerationLiteralSourceCode)
			.makeString(",\n");
		return "Enum %s%n{%n%s%n}%n".formatted(LegendPureNames.getElementPath(enumeration), literals);
	}

	@Nonnull
	private static String getEnumerationLiteralSourceCode(@Nonnull EnumerationLiteral enumerationLiteral)
	{
		return "  " + enumerationLiteral.getName();
	}

	@Nonnull
	private static String getClassifierSourceCode(@Nonnull Classifier classifier)
	{
		ImmutableList<Classifier> superTypes = LegendPureModelGenerator.getSuperTypes(classifier);
		String extendsClause = superTypes.isEmpty() ?
			"" :
			" extends " + superTypes.collect(LegendPureNames::getElementPath).makeString(", ");

		ImmutableList<String> inheritedPropertyNames = superTypes
			.flatCollect(LegendPureModelGenerator::getModelProperties)
			.collect(NamedElement::getName);
		String properties = LegendPureModelGenerator.getModelProperties(classifier)
			.rejectWith(LegendPureModelGenerator::isNamedOneOf, inheritedPropertyNames)
			.collect(LegendPureModelGenerator::getPropertySourceCode)
			.makeString("");

		return "Class %s%s%s%n{%n%s}%n".formatted(
			LegendPureModelGenerator.getTemporalStereotype(classifier),
			LegendPureNames.getElementPath(classifier),
			extendsClause,
			properties
		);
	}

	@Nonnull
	private static ImmutableList<Classifier> getSuperTypes(@Nonnull Classifier classifier)
	{
		ImmutableList<Classifier> superClasses =
			classifier instanceof Klass klass ?
				Lists.immutable.fromStream(klass.getSuperClass().stream()) :
				Lists.immutable.empty();
		return superClasses.newWithAll(classifier.getInterfaces());
	}

	@Nonnull
	private static ImmutableList<DataTypeProperty> getModelProperties(@Nonnull Classifier classifier)
	{
		return classifier
			.getDataTypeProperties()
			.reject(DataTypeProperty::isComputed)
			.reject(DataTypeProperty::isTemporal)
			.reject(DataTypeProperty::isPrivate);
	}

	private static boolean isNamedOneOf(
		@Nonnull DataTypeProperty dataTypeProperty,
		@Nonnull ImmutableList<String> names
	)
	{
		return names.contains(dataTypeProperty.getName());
	}

	@Nonnull
	private static String getTemporalStereotype(@Nonnull Classifier classifier)
	{
		if (classifier.isBitemporal())
		{
			return "<<temporal.bitemporal>> ";
		}
		if (classifier.isSystemTemporal())
		{
			return "<<temporal.processingtemporal>> ";
		}
		if (classifier.isValidTemporal())
		{
			return "<<temporal.businesstemporal>> ";
		}
		return "";
	}

	@Nonnull
	private static String getPropertySourceCode(@Nonnull DataTypeProperty dataTypeProperty)
	{
		String multiplicity = dataTypeProperty.isRequired() ? "1" : "0..1";
		return "  %s: %s[%s];%n".formatted(
			dataTypeProperty.getName(),
			LegendPureModelGenerator.getTypeSourceCode(dataTypeProperty.getType()),
			multiplicity
		);
	}

	@Nonnull
	private static String getTypeSourceCode(@Nonnull DataType dataType)
	{
		if (dataType instanceof Enumeration enumeration)
		{
			return LegendPureNames.getElementPath(enumeration);
		}

		return switch ((PrimitiveType) dataType)
		{
			case STRING -> "String";
			case INTEGER, LONG -> "Integer";
			case DOUBLE, FLOAT -> "Float";
			case BOOLEAN -> "Boolean";
			case INSTANT, TEMPORAL_INSTANT -> "DateTime";
			case LOCAL_DATE -> "StrictDate";
			case TEMPORAL_RANGE -> throw new AssertionError(dataType);
		};
	}

	@Nonnull
	private static String getAssociationSourceCode(@Nonnull LegendPureAssociationJoins associationJoins)
	{
		if (!associationJoins.isSupported())
		{
			return "// %s%n".formatted(associationJoins.getUnsupportedMessage());
		}

		Association association = associationJoins.association();
		return "Association %s%n{%n%s%s}%n".formatted(
			LegendPureNames.getElementPath(association),
			LegendPureModelGenerator.getAssociationEndSourceCode(association.getSourceAssociationEnd()),
			LegendPureModelGenerator.getAssociationEndSourceCode(association.getTargetAssociationEnd())
		);
	}

	@Nonnull
	private static String getAssociationEndSourceCode(@Nonnull AssociationEnd associationEnd)
	{
		return "  %s: %s[%s];%n".formatted(
			associationEnd.getName(),
			LegendPureNames.getElementPath(associationEnd.getType()),
			LegendPureModelGenerator.getMultiplicitySourceCode(associationEnd.getMultiplicity())
		);
	}

	@Nonnull
	private static String getMultiplicitySourceCode(@Nonnull Multiplicity multiplicity)
	{
		return switch (multiplicity)
		{
			case ZERO_TO_ONE -> "0..1";
			case ONE_TO_ONE -> "1";
			case ZERO_TO_MANY -> "*";
			case ONE_TO_MANY -> "1..*";
		};
	}
}
