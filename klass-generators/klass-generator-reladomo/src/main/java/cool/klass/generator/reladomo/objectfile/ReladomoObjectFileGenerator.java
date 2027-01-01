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

package cool.klass.generator.reladomo.objectfile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import com.gs.fw.common.mithra.generator.metamodel.AsOfAttributePureType;
import com.gs.fw.common.mithra.generator.metamodel.AsOfAttributeType;
import com.gs.fw.common.mithra.generator.metamodel.AttributePureType;
import com.gs.fw.common.mithra.generator.metamodel.AttributeType;
import com.gs.fw.common.mithra.generator.metamodel.MithraCommonObjectType;
import com.gs.fw.common.mithra.generator.metamodel.MithraGeneratorMarshaller;
import com.gs.fw.common.mithra.generator.metamodel.MithraObject;
import com.gs.fw.common.mithra.generator.metamodel.MithraPureObject;
import com.gs.fw.common.mithra.generator.metamodel.ObjectType;
import com.gs.fw.common.mithra.generator.metamodel.RelationshipType;
import com.gs.fw.common.mithra.generator.metamodel.TimezoneConversionType;
import cool.klass.generator.reladomo.AbstractReladomoGenerator;
import cool.klass.generator.reladomo.CriteriaToRelationshipVisitor;
import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.PackageableElement;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.criteria.AndCriteria;
import cool.klass.model.meta.domain.api.criteria.Criteria;
import cool.klass.model.meta.domain.api.criteria.CriteriaVisitor;
import cool.klass.model.meta.domain.api.criteria.OperatorCriteria;
import cool.klass.model.meta.domain.api.mapping.PropertyMapping;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

// TODO: ⬆ Generate default order-bys (or infer default order-bys) and generate order-bys on association ends.

public class ReladomoObjectFileGenerator
	extends AbstractReladomoGenerator
{
	public static final Converter<String, String> TO_LOWER = CaseFormat.UPPER_CAMEL.converterTo(CaseFormat.LOWER_CAMEL);

	public ReladomoObjectFileGenerator(@Nonnull DomainModel domainModel)
	{
		super(domainModel);
	}

	public void writeObjectFiles(@Nonnull Path outputPath)
		throws IOException
	{
		for (Klass klass : this.domainModel.getClasses())
		{
			this.writeObjectFile(outputPath, klass);
		}
		for (Association association : this.domainModel.getAssociations().select(Association::isManyToMany))
		{
			this.writeLinkObjectFile(outputPath, association);
		}
	}

	private void writeLinkObjectFile(@Nonnull Path outputPath, @Nonnull Association association)
		throws IOException
	{
		var mithraGeneratorMarshaller = new MithraGeneratorMarshaller();
		mithraGeneratorMarshaller.setIndent(true);
		var stringBuilder = new StringBuilder();

		mithraGeneratorMarshaller.marshall(stringBuilder, this.convertToLinkObject(association));

		Path fullPath = outputPath.resolve(association.getName() + ".xml");
		this.writeFile(fullPath, this.sanitizeXmlString(stringBuilder));
	}

	private void writeObjectFile(@Nonnull Path outputPath, @Nonnull Klass klass)
		throws IOException
	{
		var mithraGeneratorMarshaller = new MithraGeneratorMarshaller();
		mithraGeneratorMarshaller.setIndent(true);
		var stringBuilder = new StringBuilder();

		this.convertAndMarshall(klass, mithraGeneratorMarshaller, stringBuilder);

		String xmlString = this.sanitizeXmlString(stringBuilder);

		// TODO: Arrange Reladomo xmls in relative paths
		Path fullPath = outputPath.resolve(klass.getName() + ".xml");
		this.writeFile(fullPath, xmlString);
	}

	private void convertAndMarshall(
		@Nonnull Klass klass,
		@Nonnull MithraGeneratorMarshaller mithraGeneratorMarshaller,
		StringBuilder stringBuilder
	)
		throws IOException
	{
		if (klass.isTransient())
		{
			MithraPureObject mithraPureObject = this.convertToMithraPureObject(klass);
			mithraGeneratorMarshaller.marshall(stringBuilder, mithraPureObject);
		}
		else
		{
			MithraObject mithraObject = this.convertToMithraObject(klass);
			mithraGeneratorMarshaller.marshall(stringBuilder, mithraObject);
		}
	}

	@Nonnull
	private MithraPureObject convertToMithraPureObject(@Nonnull Klass klass)
	{
		var mithraPureObject = new MithraPureObject();

		this.convertCommonObject(klass, mithraPureObject);

		ImmutableList<AsOfAttributePureType> asOfAttributeTypes = klass
			.getDataTypeProperties()
			.select(DataTypeProperty::isTemporalRange)
			.collect((dataTypeProperty) -> this.convertToAsOfAttributePureType(klass, dataTypeProperty));

		ImmutableList<AttributePureType> attributeTypes = klass
			.getMapping()
			.getTable()
			.getColumns()
			.collect(this::convertToAttributePureType);

		// TODO: Test that private properties are not included in Projections
		// TODO: Add foreign keys

		mithraPureObject.setAsOfAttributes(asOfAttributeTypes.castToList());
		mithraPureObject.setAttributes(attributeTypes.castToList());

		mithraPureObject.setRelationships(this.convertRelationships(klass));

		return mithraPureObject;
	}

	@Nonnull
	private MithraObject convertToMithraObject(@Nonnull Klass klass)
	{
		var mithraObject = new MithraObject();
		this.convertCommonObject(klass, mithraObject);

		Table table = klass.getMapping().getTable();
		mithraObject.setDefaultTable(ReladomoObjectFileGenerator.quote(table.getName()));

		ImmutableList<String> superInterfaceNames = klass.getInterfaces().collect(NamedElement::getName);
		mithraObject.setMithraInterfaces(superInterfaceNames.castToList());

		ImmutableList<AsOfAttributeType> asOfAttributeTypes = klass
			.getDataTypeProperties()
			.select(DataTypeProperty::isTemporalRange)
			.collect((dataTypeProperty) -> this.convertToAsOfAttributeType(klass, dataTypeProperty));

		mithraObject.setAsOfAttributes(asOfAttributeTypes.castToList());
		mithraObject.setAttributes(this.convertAttributes(table));

		mithraObject.setRelationships(this.convertRelationships(klass));

		return mithraObject;
	}

	@Nonnull
	private MithraObject convertToLinkObject(@Nonnull Association association)
	{
		Table linkTable = association.getMapping().getLinkTable().orElseThrow();
		var mithraObject = new MithraObject();
		this.convertCommonObject(association, mithraObject);
		mithraObject.setDefaultTable(ReladomoObjectFileGenerator.quote(linkTable.getName()));

		if (linkTable.isSystemTemporal())
		{
			var asOfAttributeType = new AsOfAttributeType();
			this.convertToAsOfAttributeType(
				"system",
				linkTable.getSystemFromColumn(),
				linkTable.getSystemToColumn(),
				asOfAttributeType
			);
			mithraObject.setAsOfAttributes(List.of(asOfAttributeType));
		}
		mithraObject.setAttributes(this.convertAttributes(linkTable));
		return mithraObject;
	}

	private List<AttributeType> convertAttributes(@Nonnull Table table)
	{
		return table
			.getColumns()
			.reject((column) -> column.getType() == PrimitiveType.TEMPORAL_INSTANT)
			.collect(this::convertToAttributeType)
			.castToList();
	}

	private void convertCommonObject(
		@Nonnull PackageableElement packageableElement,
		@Nonnull MithraCommonObjectType mithraCommonObject
	)
	{
		var objectType = new ObjectType();
		objectType.with("transactional", mithraCommonObject);
		mithraCommonObject.setObjectType(objectType);

		mithraCommonObject.setPackageName(packageableElement.getPackageName());
		mithraCommonObject.setClassName(packageableElement.getName());
		mithraCommonObject.setInitializePrimitivesToNull(true);
	}

	private List<RelationshipType> convertRelationships(@Nonnull Klass klass)
	{
		ImmutableList<AssociationEnd> associationEnds = klass
			.getDeclaredAssociationEnds()
			.reject(AssociationEnd::isManyToMany);

		for (AssociationEnd associationEnd : associationEnds)
		{
			var count = 0;
			if (this.isForwardRelationship(associationEnd))
			{
				count++;
			}
			if (this.isReverseRelationship(associationEnd))
			{
				count++;
			}
			if (this.isForwardRelationship(associationEnd.getOpposite()))
			{
				count++;
			}
			if (this.isReverseRelationship(associationEnd.getOpposite()))
			{
				count++;
			}
			if (count != 1)
			{
				throw new AssertionError("Count: " + count + " " + associationEnd);
			}
		}

		ImmutableList<AssociationEnd> forward = associationEnds.select(this::isForwardRelationship);
		ImmutableList<AssociationEnd> reverse = associationEnds.select(this::isReverseRelationship);

		ImmutableList<RelationshipType> relationshipTypes = forward.collectWith(this::convertRelationship, false);
		ImmutableList<RelationshipType> reverseAbstractRelationshipTypes = reverse.collectWith(
			this::convertRelationship,
			true
		);
		ImmutableList<RelationshipType> subClassRelationships = klass
			.getSubClasses()
			.collect(this::convertSubClassRelationship);

		ImmutableList<RelationshipType> manyToManyRelationships = klass
			.getDeclaredAssociationEnds()
			.select(AssociationEnd::isManyToMany)
			.collect(this::convertManyToManyRelationship);

		return relationshipTypes
			.newWithAll(reverseAbstractRelationshipTypes)
			.newWithAll(manyToManyRelationships)
			.newWithAll(subClassRelationships)
			.castToList();
	}

	private boolean isForwardRelationship(AssociationEnd associationEnd)
	{
		return this.isForwardDeclared(associationEnd) && !this.mustBeOnResultType(associationEnd.getOpposite());
	}

	private boolean isReverseRelationship(AssociationEnd associationEnd)
	{
		return this.isReverseDeclared(associationEnd) && this.mustBeOnResultType(associationEnd);
	}

	private boolean isForwardDeclared(AssociationEnd associationEnd)
	{
		return associationEnd == associationEnd.getOwningAssociation().getTargetAssociationEnd();
	}

	private boolean isReverseDeclared(AssociationEnd associationEnd)
	{
		return associationEnd == associationEnd.getOwningAssociation().getSourceAssociationEnd();
	}

	private boolean mustBeOnResultType(AssociationEnd associationEnd)
	{
		return associationEnd.isOwned();
	}

	@Nonnull
	private RelationshipType convertRelationship(@Nonnull AssociationEnd associationEnd, boolean reverse)
	{
		if (this.isForwardRelationship(associationEnd) && this.isReverseRelationship(associationEnd))
		{
			throw new AssertionError(associationEnd);
		}

		AssociationEnd opposite = associationEnd.getOpposite();
		var relationshipType = new RelationshipType();
		relationshipType.setName(associationEnd.getName());
		relationshipType.setReverseRelationshipName(opposite.getName());
		relationshipType.setCardinality(this.getCardinality(associationEnd, opposite));
		relationshipType.setRelatedIsDependent(associationEnd.isOwned());
		relationshipType.setRelatedObject(associationEnd.getType().getName());
		relationshipType._setValue(this.getRelationshipString(associationEnd, reverse));
		return relationshipType;
	}

	@Nonnull
	private RelationshipType convertManyToManyRelationship(@Nonnull AssociationEnd associationEnd)
	{
		String linkName = associationEnd.getOwningAssociation().getName();
		String relatedName = associationEnd.getType().getName();
		ImmutableList<Join> joins = associationEnd.getMapping().getJoins();

		var relationshipType = new RelationshipType();
		relationshipType.setName(associationEnd.getName());
		relationshipType.setCardinality(this.getCardinality(associationEnd, associationEnd.getOpposite()));
		relationshipType.setRelatedIsDependent(false);
		relationshipType.setRelatedObject(relatedName);
		relationshipType._setValue(
			ReladomoObjectFileGenerator.getJoinClauses("this", joins.getFirst(), linkName)
				.newWithAll(ReladomoObjectFileGenerator.getJoinClauses(linkName, joins.getLast(), relatedName))
				.makeString(" and ")
		);
		return relationshipType;
	}

	private static ImmutableList<String> getJoinClauses(String sourceName, Join join, String targetName)
	{
		return join
			.getColumnPairs()
			.collect((pair) ->
				"%s.%s = %s.%s".formatted(
					sourceName,
					pair.source().getAttributeName(),
					targetName,
					pair.target().getAttributeName()
				)
			);
	}

	private RelationshipType convertSubClassRelationship(Klass subClass)
	{
		Klass superClass = subClass.getSuperClass().get();

		var relationshipType = new RelationshipType();
		relationshipType.setName(TO_LOWER.convert(subClass.getName()) + "SubClass");
		relationshipType.setReverseRelationshipName(TO_LOWER.convert(superClass.getName()) + "SuperClass");
		relationshipType.setCardinality(this.getCardinalityType("one-to-one"));
		relationshipType.setRelatedIsDependent(true);
		relationshipType.setRelatedObject(subClass.getName());

		Join join = subClass.getMapping().getSuperClassJoin().orElseThrow().reverse();
		ImmutableList<String> joinClauses = ReladomoObjectFileGenerator.getJoinClauses(
			"this",
			join,
			subClass.getName()
		);
		String relationshipString = joinClauses.makeString(" and ");

		relationshipType._setValue(relationshipString);
		return relationshipType;
	}

	private String getRelationshipString(@Nonnull AssociationEnd associationEnd, boolean reverse)
	{
		ImmutableList<String> joinClauses = associationEnd
			.getMapping()
			.getJoins()
			.flatCollect((join) ->
				ReladomoObjectFileGenerator.getJoinClauses("this", join, associationEnd.getType().getName())
			);
		ImmutableList<String> criteriaClauses = associationEnd
			.getOwningAssociation()
			.getCriteria()
			.map(ReladomoObjectFileGenerator::getConjuncts)
			.orElseGet(Lists.immutable::empty)
			.reject((criteria) -> joinClauses.notEmpty() && ReladomoObjectFileGenerator.isJoinEquality(criteria))
			.collect((criteria) -> ReladomoObjectFileGenerator.getCriteriaString(criteria, reverse));
		return joinClauses.newWithAll(criteriaClauses).makeString(" and ");
	}

	private static ImmutableList<Criteria> getConjuncts(@Nonnull Criteria criteria)
	{
		return criteria instanceof AndCriteria andCriteria ?
			ReladomoObjectFileGenerator.getConjuncts(andCriteria.getLeft()).newWithAll(
				ReladomoObjectFileGenerator.getConjuncts(andCriteria.getRight())
			) :
			Lists.immutable.with(criteria);
	}

	private static boolean isJoinEquality(@Nonnull Criteria criteria)
	{
		return (
			criteria instanceof OperatorCriteria operatorCriteria &&
			operatorCriteria.joinsRows() &&
			"==".equals(operatorCriteria.getOperator().getOperatorText())
		);
	}

	@Nonnull
	private static String getCriteriaString(@Nonnull Criteria criteria, boolean reverse)
	{
		var stringBuilder = new StringBuilder();
		CriteriaVisitor visitor = new CriteriaToRelationshipVisitor(stringBuilder, reverse);
		criteria.visit(visitor);
		return stringBuilder.toString();
	}

	@Nonnull
	private AsOfAttributeType convertToAsOfAttributeType(
		@Nonnull Klass klass,
		@Nonnull DataTypeProperty dataTypeProperty
	)
	{
		var asOfAttributeType = new AsOfAttributeType();
		this.convertToAsOfAttributeType(klass, dataTypeProperty, asOfAttributeType);
		return asOfAttributeType;
	}

	private void convertToAsOfAttributeType(
		@Nonnull Klass klass,
		@Nonnull DataTypeProperty dataTypeProperty,
		@Nonnull AsOfAttributePureType asOfAttributeType
	)
	{
		String propertyName = dataTypeProperty.getName();
		// TODO: Use actual temporal properties
		this.convertToAsOfAttributeType(
			propertyName,
			ReladomoObjectFileGenerator.getColumn(klass, propertyName + "From"),
			ReladomoObjectFileGenerator.getColumn(klass, propertyName + "To"),
			asOfAttributeType
		);
	}

	private void convertToAsOfAttributeType(
		@Nonnull String propertyName,
		@Nonnull Column fromColumn,
		@Nonnull Column toColumn,
		@Nonnull AsOfAttributePureType asOfAttributeType
	)
	{
		asOfAttributeType.setName(propertyName);
		asOfAttributeType.setFromColumnName(ReladomoObjectFileGenerator.quote(fromColumn.getName()));
		asOfAttributeType.setToColumnName(ReladomoObjectFileGenerator.quote(toColumn.getName()));
		asOfAttributeType.setToIsInclusive(false);
		asOfAttributeType.setInfinityDate(
			"[cool.klass.reladomo.utc.infinity.timestamp.UtcInfinityTimestamp.getDefaultInfinity()]"
		);
		asOfAttributeType.setInfinityIsNull(false);
		// TODO: futureExpiringRowsExist is a de-optimization that allows for future times, and also makes the end dates more understandable. Add a better explanation and allow this to be customizable.
		asOfAttributeType.setFutureExpiringRowsExist(true);
		asOfAttributeType.setFinalGetter(true);

		var timezoneConversion = new TimezoneConversionType();
		timezoneConversion.with("convert-to-utc", asOfAttributeType);
		asOfAttributeType.setTimezoneConversion(timezoneConversion);

		if (propertyName.equals("valid"))
		{
			asOfAttributeType.setIsProcessingDate(false);
		}
		else if (propertyName.equals("system"))
		{
			asOfAttributeType.setDefaultIfNotSpecified(
				"[cool.klass.reladomo.utc.infinity.timestamp.UtcInfinityTimestamp.getDefaultInfinity()]"
			);
			asOfAttributeType.setIsProcessingDate(true);
		}
		else
		{
			throw new AssertionError(propertyName);
		}
	}

	private static Column getColumn(@Nonnull Klass klass, @Nonnull String propertyName)
	{
		return klass.getMapping().getPropertyMapping(klass.getDataTypePropertyByName(propertyName)).getColumn();
	}

	@Nonnull
	private AsOfAttributePureType convertToAsOfAttributePureType(
		@Nonnull Klass klass,
		@Nonnull DataTypeProperty dataTypeProperty
	)
	{
		var asOfAttributeType = new AsOfAttributePureType();
		this.convertToAsOfAttributeType(klass, dataTypeProperty, asOfAttributeType);
		return asOfAttributeType;
	}

	@Nonnull
	private AttributeType convertToAttributeType(@Nonnull Column column)
	{
		var attributeType = new AttributeType();
		this.convertToAttributeType(column, attributeType);
		return attributeType;
	}

	private void convertToAttributeType(@Nonnull Column column, @Nonnull AttributePureType attributeType)
	{
		attributeType.setName(column.getAttributeName());
		attributeType.setColumnName(ReladomoObjectFileGenerator.quote(column.getName()));
		attributeType.setPrimaryKey(column.isKey());
		attributeType.setNullable(column.isOptional());
		boolean isFinal = column
			.getPropertyMapping()
			.map(PropertyMapping::getProperty)
			.filter(DataTypeProperty::isFinal)
			.isPresent();
		if (column.isKey() || isFinal)
		{
			attributeType.setFinalGetter(true);
		}

		if (column.getType() instanceof PrimitiveType primitiveType)
		{
			primitiveType.visit(new AttributeTypeVisitor(column, attributeType));
		}
		else
		{
			attributeType.setJavaType("String");
			attributeType.setTrim(false);
			column.getMaxLength().ifPresent(attributeType::setMaxLength);
		}
	}

	@Nonnull
	private AttributePureType convertToAttributePureType(@Nonnull Column column)
	{
		var attributeType = new AttributePureType();
		this.convertToAttributeType(column, attributeType);
		return attributeType;
	}

	private static String quote(String string)
	{
		return "\\\"" + string + "\\\"";
	}
}
