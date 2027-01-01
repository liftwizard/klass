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

package cool.klass.model.converter.bootstrap.writer;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.data.store.DataStore;
import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Enumeration;
import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.Interface;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.PackageableElement;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.criteria.Criteria;
import cool.klass.model.meta.domain.api.modifier.Modifier;
import cool.klass.model.meta.domain.api.order.OrderBy;
import cool.klass.model.meta.domain.api.order.OrderByMemberReferencePath;
import cool.klass.model.meta.domain.api.parameter.Parameter;
import cool.klass.model.meta.domain.api.projection.Projection;
import cool.klass.model.meta.domain.api.projection.ProjectionChild;
import cool.klass.model.meta.domain.api.projection.ProjectionDataTypeProperty;
import cool.klass.model.meta.domain.api.projection.ProjectionElement;
import cool.klass.model.meta.domain.api.projection.ProjectionProjectionReference;
import cool.klass.model.meta.domain.api.projection.ProjectionReferenceProperty;
import cool.klass.model.meta.domain.api.projection.ProjectionVisitor;
import cool.klass.model.meta.domain.api.projection.ProjectionWithReferenceProperty;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.AssociationEndSignature;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.EnumerationProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import cool.klass.model.meta.domain.api.property.ReferenceProperty;
import cool.klass.model.meta.domain.api.service.Service;
import cool.klass.model.meta.domain.api.service.ServiceGroup;
import cool.klass.model.meta.domain.api.service.ServiceProjectionDispatch;
import cool.klass.model.meta.domain.api.service.url.Url;
import cool.klass.model.meta.domain.api.value.ExpressionValue;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import klass.model.meta.domain.AssociationEndDisplay;
import klass.model.meta.domain.AssociationEndDisplayList;
import klass.model.meta.domain.AssociationEndList;
import klass.model.meta.domain.AssociationEndModifier;
import klass.model.meta.domain.AssociationEndModifierList;
import klass.model.meta.domain.AssociationEndOrderBy;
import klass.model.meta.domain.AssociationEndOrderByList;
import klass.model.meta.domain.AssociationEndSignatureList;
import klass.model.meta.domain.AssociationList;
import klass.model.meta.domain.BooleanLiteralList;
import klass.model.meta.domain.ClassifierInterfaceMapping;
import klass.model.meta.domain.ClassifierInterfaceMappingList;
import klass.model.meta.domain.ClassifierList;
import klass.model.meta.domain.ClassifierModifier;
import klass.model.meta.domain.ClassifierModifierList;
import klass.model.meta.domain.DataTypePropertyList;
import klass.model.meta.domain.EnumerationList;
import klass.model.meta.domain.EnumerationLiteralList;
import klass.model.meta.domain.EnumerationLiteralValueList;
import klass.model.meta.domain.EnumerationParameter;
import klass.model.meta.domain.EnumerationParameterList;
import klass.model.meta.domain.EnumerationPropertyList;
import klass.model.meta.domain.FloatingPointLiteralList;
import klass.model.meta.domain.IntegerLiteralList;
import klass.model.meta.domain.InterfaceList;
import klass.model.meta.domain.KlassList;
import klass.model.meta.domain.LiteralListElementList;
import klass.model.meta.domain.LiteralListList;
import klass.model.meta.domain.LiteralValueList;
import klass.model.meta.domain.MaxLengthPropertyValidation;
import klass.model.meta.domain.MaxLengthPropertyValidationList;
import klass.model.meta.domain.MaxPropertyValidation;
import klass.model.meta.domain.MaxPropertyValidationList;
import klass.model.meta.domain.MemberReferencePathAssociationEndMappingList;
import klass.model.meta.domain.MemberReferencePathList;
import klass.model.meta.domain.MinLengthPropertyValidation;
import klass.model.meta.domain.MinLengthPropertyValidationList;
import klass.model.meta.domain.MinPropertyValidation;
import klass.model.meta.domain.MinPropertyValidationList;
import klass.model.meta.domain.NamedElementAbstract;
import klass.model.meta.domain.NamedProjection;
import klass.model.meta.domain.NamedProjectionList;
import klass.model.meta.domain.NullLiteralList;
import klass.model.meta.domain.PackageableElementList;
import klass.model.meta.domain.ParameterList;
import klass.model.meta.domain.PrimitiveParameter;
import klass.model.meta.domain.PrimitiveParameterList;
import klass.model.meta.domain.PrimitivePropertyList;
import klass.model.meta.domain.ProjectionElementList;
import klass.model.meta.domain.PropertyModifier;
import klass.model.meta.domain.PropertyModifierList;
import klass.model.meta.domain.ReferencePropertyList;
import klass.model.meta.domain.RootProjection;
import klass.model.meta.domain.RootProjectionList;
import klass.model.meta.domain.ServiceGroupList;
import klass.model.meta.domain.ServiceList;
import klass.model.meta.domain.ServiceOrderBy;
import klass.model.meta.domain.ServiceOrderByList;
import klass.model.meta.domain.StringLiteralList;
import klass.model.meta.domain.ThisMemberReferencePathList;
import klass.model.meta.domain.TypeMemberReferencePathList;
import klass.model.meta.domain.UrlList;
import klass.model.meta.domain.UrlParameter;
import klass.model.meta.domain.UrlParameterList;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MutableMap;

public class KlassBootstrapWriter
{
	// TODO: Implement Purge on DataStore and break the dependency on Reladomo

	private final DomainModel domainModel;
	private final DataStore dataStore;

	public KlassBootstrapWriter(DomainModel domainModel, DataStore dataStore)
	{
		this.domainModel = Objects.requireNonNull(domainModel);
		this.dataStore = Objects.requireNonNull(dataStore);
	}

	public void bootstrapMetaModel()
	{
		this.dataStore.runInTransaction(this::bootstrapMetaModelInTransaction);
	}

	private void bootstrapMetaModelInTransaction()
	{
		this.domainModel
			.getTopLevelElements()
			.collect(this::handlePackageableElement, new PackageableElementList())
			.insertAll();

		this.domainModel.getEnumerations().collect(this::handleEnumeration, new EnumerationList()).insertAll();
		this.domainModel
			.getEnumerations()
			.flatCollect(Enumeration::getEnumerationLiterals)
			.collect(this::handleEnumerationLiteral, new EnumerationLiteralList())
			.insertAll();
		this.domainModel.getClassifiers().collect(this::handleClassifier, new ClassifierList()).insertAll();
		this.domainModel.getInterfaces().collect(this::handleInterface, new InterfaceList()).insertAll();
		this.domainModel.getClasses().collect(this::handleClass, new KlassList()).insertAll();
		this.domainModel
			.getClassifiers()
			.flatCollect(this::handleSuperInterface, new ClassifierInterfaceMappingList())
			.insertAll();
		this.domainModel
			.getClassifiers()
			.flatCollect(this::handleClassifierModifier, new ClassifierModifierList())
			.insertAll();
		this.domainModel
			.getClassifiers()
			.flatCollect(this::handleDataTypeProperty, new DataTypePropertyList())
			.insertAll();

		ImmutableList<DataTypeProperty> allDataTypeProperties = this.domainModel
			.getClassifiers()
			.flatCollect(Classifier::getDeclaredDataTypeProperties);
		allDataTypeProperties.flatCollect(this::handlePropertyModifier, new PropertyModifierList()).insertAll();
		allDataTypeProperties
			.collect(this::handleMinLengthPropertyValidation)
			.reject(Optional::isEmpty)
			.collect(Optional::get, new MinLengthPropertyValidationList())
			.insertAll();
		allDataTypeProperties
			.collect(this::handleMaxLengthPropertyValidation)
			.reject(Optional::isEmpty)
			.collect(Optional::get, new MaxLengthPropertyValidationList())
			.insertAll();
		allDataTypeProperties
			.collect(this::handleMinPropertyValidation)
			.reject(Optional::isEmpty)
			.collect(Optional::get, new MinPropertyValidationList())
			.insertAll();
		allDataTypeProperties
			.collect(this::handleMaxPropertyValidation)
			.reject(Optional::isEmpty)
			.collect(Optional::get, new MaxPropertyValidationList())
			.insertAll();
		allDataTypeProperties
			.select(PrimitiveProperty.class::isInstance)
			.collect(PrimitiveProperty.class::cast)
			.collect(this::handlePrimitiveProperty, new PrimitivePropertyList())
			.insertAll();
		allDataTypeProperties
			.select(EnumerationProperty.class::isInstance)
			.collect(EnumerationProperty.class::cast)
			.collect(this::handleEnumerationProperty, new EnumerationPropertyList())
			.insertAll();

		ImmutableList<Url> urls = this.domainModel.getServiceGroups().flatCollect(ServiceGroup::getUrls);
		ImmutableList<Service> services = urls.flatCollect(Url::getServices);
		ImmutableList<Criteria> serviceCriteria = services
			.flatCollect((each) ->
				Lists.immutable.with(
					each.getQueryCriteria(),
					each.getAuthorizeCriteria(),
					each.getValidateCriteria(),
					each.getConflictCriteria()
				)
			)
			.reject(Optional::isEmpty)
			.collect(Optional::get);

		ImmutableList<Criteria> associationCriteria = this.domainModel
			.getAssociations()
			.collect(Association::getCriteria)
			.reject(Optional::isEmpty)
			.collect(Optional::get);
		ImmutableList<Criteria> allCriteria = associationCriteria.newWithAll(serviceCriteria);

		ImmutableList<AssociationEnd> associationEnds = this.domainModel
			.getAssociations()
			.flatCollect(Association::getAssociationEnds);
		ImmutableList<ThisMemberReferencePath> displayReferencePaths = associationEnds
			.collect(AssociationEnd::getDisplay)
			.reject(Optional::isEmpty)
			.collect(Optional::get);
		ImmutableList<ThisMemberReferencePath> orderByReferencePaths = associationEnds
			.collect(AssociationEnd::getOrderBy)
			.newWithAll(services.collect(Service::getOrderBy))
			.reject(Optional::isEmpty)
			.collect(Optional::get)
			.flatCollect(OrderBy::getOrderByMemberReferencePaths)
			.collect(OrderByMemberReferencePath::getThisMemberReferencePath);

		var expressionValueVisitor1 = new BootstrapIdExpressionValueVisitor();
		var criteriaVisitor1 = new BootstrapExpressionValueCriteriaVisitor(expressionValueVisitor1);

		allCriteria.each((criteria) -> criteria.visit(criteriaVisitor1));
		orderByReferencePaths.each(expressionValueVisitor1::visitThisMember);
		displayReferencePaths.each(expressionValueVisitor1::visitThisMember);

		expressionValueVisitor1.getBootstrappedExpressionValues().insertAll();

		var expressionValuesByExpressionValue = expressionValueVisitor1
			.getExpressionValuesByExpressionValue()
			.toImmutable();
		var expressionValueVisitor2 = new BootstrapExpressionValueVisitor(expressionValuesByExpressionValue);
		var criteriaVisitor2 = new BootstrapExpressionValueCriteriaVisitor(expressionValueVisitor2);

		allCriteria.each((criteria) -> criteria.visit(criteriaVisitor2));
		orderByReferencePaths.each(expressionValueVisitor2::visitThisMember);
		displayReferencePaths.each(expressionValueVisitor2::visitThisMember);

		new MemberReferencePathList(expressionValueVisitor2.getBootstrappedMemberReferencePaths()).insertAll();
		new ThisMemberReferencePathList(expressionValueVisitor2.getBootstrappedThisMemberReferencePaths()).insertAll();
		new TypeMemberReferencePathList(expressionValueVisitor2.getBootstrappedTypeMemberReferencePaths()).insertAll();
		new LiteralValueList(expressionValueVisitor2.getBootstrappedLiteralValues()).insertAll();
		new NullLiteralList(expressionValueVisitor2.getBootstrappedNullLiterals()).insertAll();
		new BooleanLiteralList(expressionValueVisitor2.getBootstrappedBooleanLiterals()).insertAll();
		new IntegerLiteralList(expressionValueVisitor2.getBootstrappedIntegerLiterals()).insertAll();
		new FloatingPointLiteralList(expressionValueVisitor2.getBootstrappedFloatingPointLiterals()).insertAll();
		new StringLiteralList(expressionValueVisitor2.getBootstrappedStringLiterals()).insertAll();
		new EnumerationLiteralValueList(expressionValueVisitor2.getBootstrappedEnumerationLiteralValues()).insertAll();
		new LiteralListList(expressionValueVisitor2.getBootstrappedLiteralLists()).insertAll();
		new LiteralListElementList(expressionValueVisitor2.getBootstrappedLiteralListElements()).insertAll();

		var criteriaVisitor3 = new BootstrapIdCriteriaVisitor();
		allCriteria.each((criteria) -> criteria.visit(criteriaVisitor3));
		criteriaVisitor3.getBootstrappedCriteria().insertAll();

		ImmutableMap<Criteria, klass.model.meta.domain.Criteria> criteriaByCriteria =
			criteriaVisitor3.getCriteriaByCriteria();
		var criteriaVisitor4 = new BootstrapCriteriaVisitor(criteriaByCriteria, expressionValuesByExpressionValue);
		allCriteria.each((criteria) -> criteria.visit(criteriaVisitor4));
		criteriaVisitor4.getAllCriteria().insertAll();
		criteriaVisitor4.getEdgePointCriteria().insertAll();
		criteriaVisitor4.getOperatorCriteria().insertAll();
		criteriaVisitor4.getBinaryCriteria().insertAll();
		criteriaVisitor4.getAndCriteria().insertAll();
		criteriaVisitor4.getOrCriteria().insertAll();

		this.domainModel
			.getAssociations()
			.collectWith(this::handleAssociation, criteriaByCriteria, new AssociationList())
			.insertAll();
		associationEnds.collect(this::handleReferenceProperty, new ReferencePropertyList()).insertAll();
		associationEnds.collect(this::handleAssociationEnd, new AssociationEndList()).insertAll();
		ImmutableList<AssociationEndSignature> associationEndSignatures = this.domainModel
			.getClassifiers()
			.flatCollect(Classifier::getDeclaredAssociationEndSignatures);
		associationEndSignatures.collect(this::handleReferenceProperty, new ReferencePropertyList()).insertAll();
		associationEndSignatures
			.collect(this::handleAssociationEndSignature, new AssociationEndSignatureList())
			.insertAll();
		var memberReferencePathAssociationEndMappings = new MemberReferencePathAssociationEndMappingList(
			expressionValueVisitor2.getBootstrappedMemberReferencePathAssociationEndMappings()
		);
		memberReferencePathAssociationEndMappings.insertAll();
		associationEnds
			.flatCollect(
				(associationEnd) ->
					associationEnd.getModifiers().collectWith(this::handleAssociationEndModifier, associationEnd),
				new AssociationEndModifierList()
			)
			.insertAll();

		associationEnds
			.flatCollect(
				(associationEnd) ->
					associationEnd
						.getOrderBy()
						.map(OrderBy::getOrderByMemberReferencePaths)
						.orElseGet(Lists.immutable::empty)
						.collectWithIndex((memberReferencePath, ordinal) ->
							this.handleOrderByMemberReferencePath(
								memberReferencePath,
								ordinal,
								associationEnd,
								expressionValuesByExpressionValue
							)
						),
				new AssociationEndOrderByList()
			)
			.insertAll();

		associationEnds
			.select((associationEnd) -> associationEnd.getDisplay().isPresent())
			.collectWith(this::handleDisplay, expressionValuesByExpressionValue, new AssociationEndDisplayList())
			.insertAll();

		MutableMap<Projection, klass.model.meta.domain.ProjectionElement> rootProjectionByProjection =
			Maps.mutable.empty();

		var projectionElementList = new ProjectionElementList();
		for (Projection projection : this.domainModel.getProjections())
		{
			klass.model.meta.domain.ProjectionElement projectionElement = this.handleRootProjectionElement(projection);
			rootProjectionByProjection.put(projection, projectionElement);
			projectionElementList.add(projectionElement);
		}
		projectionElementList.insertAll();

		this.domainModel
			.getProjections()
			.collect(
				(each) -> this.handleRootProjection(each, rootProjectionByProjection.get(each)),
				new RootProjectionList()
			)
			.insertAll();

		this.domainModel
			.getProjections()
			.collect(
				(projection) -> this.handleNamedProjection(projection, rootProjectionByProjection.get(projection)),
				new NamedProjectionList()
			)
			.insertAll();

		this.domainModel
			.getProjections()
			.each((projection) ->
				this.handleProjectionChildren(projection, rootProjectionByProjection.get(projection))
			);

		this.domainModel.getServiceGroups().collect(this::handleServiceGroup, new ServiceGroupList()).insertAll();

		urls.collect(this::handleUrl, new UrlList()).insertAll();

		MutableMap<Parameter, klass.model.meta.domain.Parameter> bootstrappedParametersByParameter =
			Maps.mutable.empty();

		ImmutableList<Parameter> allPathParameters = urls.flatCollect(Url::getPathParameters);
		ImmutableList<Parameter> allQueryParameters = urls.flatCollect(Url::getQueryParameters);

		allPathParameters
			.collect(
				(parameter) -> this.handleParameter(parameter, bootstrappedParametersByParameter),
				new ParameterList()
			)
			.insertAll();

		allQueryParameters
			.collect(
				(parameter) -> this.handleParameter(parameter, bootstrappedParametersByParameter),
				new ParameterList()
			)
			.insertAll();

		UrlParameterList pathUrlParameters = urls.flatCollect(
			(url) ->
				url
					.getPathParameters()
					.collect((eachPathParameter) ->
						this.handleUrlParameter(url, eachPathParameter, "path", bootstrappedParametersByParameter)
					),
			new UrlParameterList()
		);
		pathUrlParameters.insertAll();

		UrlParameterList queryUrlParameters = urls.flatCollect(
			(url) ->
				url
					.getQueryParameters()
					.collect((eachQueryParameter) ->
						this.handleUrlParameter(url, eachQueryParameter, "query", bootstrappedParametersByParameter)
					),
			new UrlParameterList()
		);
		queryUrlParameters.insertAll();

		ImmutableList<Parameter> parameters = urls.flatCollect(Url::getParameters);

		parameters
			.select((each) -> each.getType() instanceof PrimitiveType)
			.collect(
				(each) -> this.handleUrlPrimitiveParameter(each, bootstrappedParametersByParameter),
				new PrimitiveParameterList()
			)
			.insertAll();

		parameters
			.select((each) -> each.getType() instanceof Enumeration)
			.collect(
				(each) -> this.handleUrlEnumerationParameter(each, bootstrappedParametersByParameter),
				new EnumerationParameterList()
			)
			.insertAll();

		var expressionValueVisitor3 = new BootstrapParameterExpressionValueVisitor(
			expressionValuesByExpressionValue,
			bootstrappedParametersByParameter.toImmutable()
		);
		var criteriaVisitor5 = new BootstrapExpressionValueCriteriaVisitor(expressionValueVisitor3);

		serviceCriteria.each((criteria) -> criteria.visit(criteriaVisitor5));

		services.collectWith(this::handleService, criteriaByCriteria, new ServiceList()).insertAll();
		services
			.flatCollect(
				(service) ->
					service
						.getOrderBy()
						.map(OrderBy::getOrderByMemberReferencePaths)
						.orElseGet(Lists.immutable::empty)
						.collectWithIndex((memberReferencePath, ordinal) ->
							this.handleServiceOrderBy(
								memberReferencePath,
								ordinal,
								service,
								expressionValuesByExpressionValue
							)
						),
				new ServiceOrderByList()
			)
			.insertAll();
	}

	private klass.model.meta.domain.PackageableElement handlePackageableElement(
		@Nonnull PackageableElement packageableElement
	)
	{
		var bootstrappedPackageableElement = new klass.model.meta.domain.PackageableElement();
		KlassBootstrapWriter.handleNamedElement(bootstrappedPackageableElement, packageableElement);
		bootstrappedPackageableElement.setPackageName(packageableElement.getPackageName());
		return bootstrappedPackageableElement;
	}

	private klass.model.meta.domain.Enumeration handleEnumeration(@Nonnull Enumeration enumeration)
	{
		var bootstrappedEnumeration = new klass.model.meta.domain.Enumeration();
		bootstrappedEnumeration.setName(enumeration.getName());
		return bootstrappedEnumeration;
	}

	private klass.model.meta.domain.EnumerationLiteral handleEnumerationLiteral(
		@Nonnull EnumerationLiteral enumerationLiteral
	)
	{
		var bootstrappedEnumerationLiteral = new klass.model.meta.domain.EnumerationLiteral();
		KlassBootstrapWriter.handleNamedElement(bootstrappedEnumerationLiteral, enumerationLiteral);
		enumerationLiteral.getDeclaredPrettyName().ifPresent(bootstrappedEnumerationLiteral::setPrettyName);
		bootstrappedEnumerationLiteral.setEnumerationName(enumerationLiteral.getType().getName());
		return bootstrappedEnumerationLiteral;
	}

	private klass.model.meta.domain.Classifier handleClassifier(@Nonnull Classifier classifier)
	{
		var bootstrappedClassifier = new klass.model.meta.domain.Classifier();
		bootstrappedClassifier.setName(classifier.getName());
		return bootstrappedClassifier;
	}

	private ImmutableList<ClassifierInterfaceMapping> handleSuperInterface(@Nonnull Classifier classifier)
	{
		return classifier
			.getInterfaces()
			.collectWithIndex((superInterface, ordinal) ->
				getClassifierInterfaceMapping(classifier, superInterface, ordinal)
			);
	}

	@Nonnull
	private static ClassifierInterfaceMapping getClassifierInterfaceMapping(
		@Nonnull Classifier classifier,
		Interface superInterface,
		int ordinal
	)
	{
		var classifierInterfaceMapping = new ClassifierInterfaceMapping();
		classifierInterfaceMapping.setSubClassifierName(classifier.getName());
		classifierInterfaceMapping.setSuperInterfaceName(superInterface.getName());
		classifierInterfaceMapping.setOrdinal(ordinal);
		return classifierInterfaceMapping;
	}

	private ImmutableList<ClassifierModifier> handleClassifierModifier(@Nonnull Classifier classifier)
	{
		return classifier
			.getDeclaredModifiers()
			.collect((modifier) -> this.getClassifierModifier(classifier, modifier));
	}

	private ClassifierModifier getClassifierModifier(Classifier classifier, Modifier modifier)
	{
		var bootstrappedClassifierModifier = new ClassifierModifier();
		bootstrappedClassifierModifier.setKeyword(modifier.getKeyword());
		bootstrappedClassifierModifier.setOrdinal(modifier.getOrdinal());
		bootstrappedClassifierModifier.setOwningClassifierName(classifier.getName());
		return bootstrappedClassifierModifier;
	}

	private ImmutableList<klass.model.meta.domain.DataTypeProperty> handleDataTypeProperty(
		@Nonnull Classifier classifier
	)
	{
		return classifier.getDeclaredDataTypeProperties().collect(this::getDataTypeProperty);
	}

	private klass.model.meta.domain.DataTypeProperty getDataTypeProperty(DataTypeProperty dataTypeProperty)
	{
		Classifier classifier = dataTypeProperty.getOwningClassifier();

		var bootstrappedDataTypeProperty = new klass.model.meta.domain.DataTypeProperty();
		bootstrappedDataTypeProperty.setName(dataTypeProperty.getName());
		bootstrappedDataTypeProperty.setOrdinal(dataTypeProperty.getOrdinal());
		bootstrappedDataTypeProperty.setOwningClassifierName(classifier.getName());
		bootstrappedDataTypeProperty.setOptional(dataTypeProperty.isOptional());
		return bootstrappedDataTypeProperty;
	}

	private ImmutableList<PropertyModifier> handlePropertyModifier(@Nonnull DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty
			.getModifiers()
			.collect((modifier) -> this.getPropertyModifier(dataTypeProperty, modifier));
	}

	private PropertyModifier getPropertyModifier(DataTypeProperty dataTypeProperty, Modifier modifier)
	{
		var bootstrappedPropertyModifier = new PropertyModifier();
		bootstrappedPropertyModifier.setKeyword(modifier.getKeyword());
		bootstrappedPropertyModifier.setOrdinal(modifier.getOrdinal());
		bootstrappedPropertyModifier.setDataTypePropertyOwningClassifierName(
			dataTypeProperty.getOwningClassifier().getName()
		);
		bootstrappedPropertyModifier.setDataTypePropertyName(dataTypeProperty.getName());
		return bootstrappedPropertyModifier;
	}

	private Optional<MinLengthPropertyValidation> handleMinLengthPropertyValidation(DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty.getMinLengthPropertyValidation().map((validation) ->
		{
			Classifier classifier = dataTypeProperty.getOwningClassifier();

			var bootstrappedMinLengthPropertyValidation = new MinLengthPropertyValidation();
			bootstrappedMinLengthPropertyValidation.setDataTypePropertyOwningClassifierName(classifier.getName());
			bootstrappedMinLengthPropertyValidation.setDataTypePropertyName(dataTypeProperty.getName());
			bootstrappedMinLengthPropertyValidation.setNumber(validation.getNumber());

			return bootstrappedMinLengthPropertyValidation;
		});
	}

	private Optional<MaxLengthPropertyValidation> handleMaxLengthPropertyValidation(DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty.getMaxLengthPropertyValidation().map((validation) ->
		{
			Classifier classifier = dataTypeProperty.getOwningClassifier();

			var bootstrappedMaxLengthPropertyValidation = new MaxLengthPropertyValidation();
			bootstrappedMaxLengthPropertyValidation.setDataTypePropertyOwningClassifierName(classifier.getName());
			bootstrappedMaxLengthPropertyValidation.setDataTypePropertyName(dataTypeProperty.getName());
			bootstrappedMaxLengthPropertyValidation.setNumber(validation.getNumber());

			return bootstrappedMaxLengthPropertyValidation;
		});
	}

	private Optional<MinPropertyValidation> handleMinPropertyValidation(DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty.getMinPropertyValidation().map((validation) ->
		{
			Classifier classifier = dataTypeProperty.getOwningClassifier();

			var bootstrappedMinPropertyValidation = new MinPropertyValidation();
			bootstrappedMinPropertyValidation.setPrimitivePropertyOwningClassifierName(classifier.getName());
			bootstrappedMinPropertyValidation.setPrimitivePropertyName(dataTypeProperty.getName());
			bootstrappedMinPropertyValidation.setNumber(validation.getNumber());

			return bootstrappedMinPropertyValidation;
		});
	}

	private Optional<MaxPropertyValidation> handleMaxPropertyValidation(DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty.getMaxPropertyValidation().map((validation) ->
		{
			Classifier classifier = dataTypeProperty.getOwningClassifier();

			var bootstrappedMaxPropertyValidation = new MaxPropertyValidation();
			bootstrappedMaxPropertyValidation.setPrimitivePropertyOwningClassifierName(classifier.getName());
			bootstrappedMaxPropertyValidation.setPrimitivePropertyName(dataTypeProperty.getName());
			bootstrappedMaxPropertyValidation.setNumber(validation.getNumber());

			return bootstrappedMaxPropertyValidation;
		});
	}

	private klass.model.meta.domain.PrimitiveProperty handlePrimitiveProperty(PrimitiveProperty primitiveProperty)
	{
		Classifier classifier = primitiveProperty.getOwningClassifier();

		var bootstrappedPrimitiveProperty = new klass.model.meta.domain.PrimitiveProperty();
		bootstrappedPrimitiveProperty.setOwningClassifierName(classifier.getName());
		bootstrappedPrimitiveProperty.setName(primitiveProperty.getName());
		bootstrappedPrimitiveProperty.setPrimitiveType(primitiveProperty.getType().getPrettyName());

		return bootstrappedPrimitiveProperty;
	}

	private klass.model.meta.domain.EnumerationProperty handleEnumerationProperty(
		EnumerationProperty enumerationProperty
	)
	{
		Classifier classifier = enumerationProperty.getOwningClassifier();

		var bootstrappedEnumerationProperty = new klass.model.meta.domain.EnumerationProperty();
		bootstrappedEnumerationProperty.setOwningClassifierName(classifier.getName());
		bootstrappedEnumerationProperty.setName(enumerationProperty.getName());
		bootstrappedEnumerationProperty.setEnumerationName(enumerationProperty.getType().getName());

		return bootstrappedEnumerationProperty;
	}

	private klass.model.meta.domain.Interface handleInterface(@Nonnull Interface anInterface)
	{
		var bootstrappedInterface = new klass.model.meta.domain.Interface();
		bootstrappedInterface.setName(anInterface.getName());
		return bootstrappedInterface;
	}

	private klass.model.meta.domain.Klass handleClass(@Nonnull Klass klass)
	{
		var bootstrappedClass = new klass.model.meta.domain.Klass();
		bootstrappedClass.setName(klass.getName());
		// TODO: Report Reladomo bug. If any non-nullable properties are not set on a transient object, insert() ought to throw but doesn't
		bootstrappedClass.setAbstractClass(klass.isAbstract());

		klass.getSuperClass().map(NamedElement::getName).ifPresent(bootstrappedClass::setSuperClassName);
		return bootstrappedClass;
	}

	private klass.model.meta.domain.Association handleAssociation(
		@Nonnull Association association,
		@Nonnull ImmutableMap<Criteria, klass.model.meta.domain.Criteria> criteriaByCriteria
	)
	{
		var bootstrappedAssociation = new klass.model.meta.domain.Association();
		bootstrappedAssociation.setName(association.getName());
		association.getCriteria().map(criteriaByCriteria::get).ifPresent(bootstrappedAssociation::setCriteria);
		return bootstrappedAssociation;
	}

	private klass.model.meta.domain.ReferenceProperty handleReferenceProperty(
		@Nonnull ReferenceProperty referenceProperty
	)
	{
		var bootstrappedReferenceProperty = new klass.model.meta.domain.ReferenceProperty();
		KlassBootstrapWriter.handleNamedElement(bootstrappedReferenceProperty, referenceProperty);
		bootstrappedReferenceProperty.setOwningClassifierName(referenceProperty.getOwningClassifier().getName());
		bootstrappedReferenceProperty.setMultiplicity(referenceProperty.getMultiplicity().getPrettyName());
		bootstrappedReferenceProperty.setResultTypeName(referenceProperty.getType().getName());
		return bootstrappedReferenceProperty;
	}

	private klass.model.meta.domain.AssociationEndSignature handleAssociationEndSignature(
		@Nonnull AssociationEndSignature associationEndSignature
	)
	{
		var bootstrappedAssociationEndSignature = new klass.model.meta.domain.AssociationEndSignature();
		bootstrappedAssociationEndSignature.setOwningClassifierName(
			associationEndSignature.getOwningClassifier().getName()
		);
		bootstrappedAssociationEndSignature.setName(associationEndSignature.getName());
		return bootstrappedAssociationEndSignature;
	}

	private klass.model.meta.domain.AssociationEnd handleAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		String direction = getDirection(associationEnd);
		var bootstrappedAssociationEnd = new klass.model.meta.domain.AssociationEnd();
		bootstrappedAssociationEnd.setName(associationEnd.getName());
		bootstrappedAssociationEnd.setOwningClassifierName(associationEnd.getOwningClassifier().getName());
		bootstrappedAssociationEnd.setOwningAssociationName(associationEnd.getOwningAssociation().getName());
		bootstrappedAssociationEnd.setDirection(direction);
		return bootstrappedAssociationEnd;
	}

	private AssociationEndModifier handleAssociationEndModifier(
		@Nonnull Modifier modifier,
		@Nonnull AssociationEnd associationEnd
	)
	{
		var bootstrappedAssociationEndModifier = new AssociationEndModifier();
		bootstrappedAssociationEndModifier.setAssociationEndOwningClassifierName(
			associationEnd.getOwningClassifier().getName()
		);
		bootstrappedAssociationEndModifier.setAssociationEndName(associationEnd.getName());
		bootstrappedAssociationEndModifier.setKeyword(modifier.getKeyword());
		bootstrappedAssociationEndModifier.setOrdinal(modifier.getOrdinal());
		return bootstrappedAssociationEndModifier;
	}

	@Nonnull
	private AssociationEndOrderBy handleOrderByMemberReferencePath(
		@Nonnull OrderByMemberReferencePath orderByMemberReferencePath,
		int ordinal,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ImmutableMap<
			ExpressionValue,
			klass.model.meta.domain.ExpressionValue
		> expressionValuesByExpressionValue
	)
	{
		ThisMemberReferencePath thisMemberReferencePath = orderByMemberReferencePath.getThisMemberReferencePath();

		var expressionValue = expressionValuesByExpressionValue.get(thisMemberReferencePath);

		var associationEndOrderBy = new AssociationEndOrderBy();
		associationEndOrderBy.setAssociationEndOwningClassifierName(associationEnd.getOwningClassifier().getName());
		associationEndOrderBy.setAssociationEndName(associationEnd.getName());
		associationEndOrderBy.setThisMemberReferencePathId(expressionValue.getId());
		associationEndOrderBy.setOrdinal(ordinal);
		associationEndOrderBy.setOrderByDirection(
			orderByMemberReferencePath.getOrderByDirectionDeclaration().getOrderByDirection().getPrettyName()
		);
		return associationEndOrderBy;
	}

	@Nonnull
	private AssociationEndDisplay handleDisplay(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ImmutableMap<
			ExpressionValue,
			klass.model.meta.domain.ExpressionValue
		> expressionValuesByExpressionValue
	)
	{
		ThisMemberReferencePath thisMemberReferencePath = associationEnd.getDisplay().get();

		var associationEndDisplay = new AssociationEndDisplay();
		associationEndDisplay.setAssociationEndOwningClassifierName(associationEnd.getOwningClassifier().getName());
		associationEndDisplay.setAssociationEndName(associationEnd.getName());
		associationEndDisplay.setThisMemberReferencePathId(
			expressionValuesByExpressionValue.get(thisMemberReferencePath).getId()
		);
		return associationEndDisplay;
	}

	@Nonnull
	private static String getDirection(@Nonnull AssociationEnd associationEnd)
	{
		if (associationEnd == associationEnd.getOwningAssociation().getSourceAssociationEnd())
		{
			return "source";
		}
		if (associationEnd == associationEnd.getOwningAssociation().getTargetAssociationEnd())
		{
			return "target";
		}
		throw new AssertionError();
	}

	private klass.model.meta.domain.ProjectionElement handleRootProjectionElement(@Nonnull Projection projection)
	{
		var bootstrappedProjectionElement = new klass.model.meta.domain.ProjectionElement();
		bootstrappedProjectionElement.setName(projection.getName());
		bootstrappedProjectionElement.setOrdinal(projection.getOrdinal());
		return bootstrappedProjectionElement;
	}

	private RootProjection handleRootProjection(
		@Nonnull Projection projection,
		@Nonnull klass.model.meta.domain.ProjectionElement projectionElement
	)
	{
		var bootstrappedRootProjection = new RootProjection();
		bootstrappedRootProjection.setId(projectionElement.getId());
		bootstrappedRootProjection.setClassifierName(projection.getClassifier().getName());
		return bootstrappedRootProjection;
	}

	private void handleProjectionChildren(
		@Nonnull Projection projection,
		@Nonnull klass.model.meta.domain.ProjectionElement bootstrappedProjectionElement
	)
	{
		for (ProjectionChild projectionChild : projection.getChildren())
		{
			this.handleElementProjection(projectionChild, bootstrappedProjectionElement);
		}
	}

	private void handleElementProjection(
		@Nonnull ProjectionElement projectionElement,
		@Nonnull klass.model.meta.domain.ProjectionElement bootstrappedProjectionParent
	)
	{
		projectionElement.visit(
			new ProjectionVisitor()
			{
				@Override
				public void visitProjection(@Nonnull Projection projection)
				{
					throw new AssertionError();
				}

				@Override
				public void visitProjectionReferenceProperty(
					@Nonnull ProjectionReferenceProperty projectionReferenceProperty
				)
				{
					var bootstrappedProjectionElement = insertProjectionChildElement(
						projectionReferenceProperty,
						bootstrappedProjectionParent
					);
					insertProjectionWithReferenceProperty(projectionReferenceProperty, bootstrappedProjectionElement);

					var bootstrappedProjectionReferenceProperty =
						new klass.model.meta.domain.ProjectionReferenceProperty();
					bootstrappedProjectionReferenceProperty.setId(bootstrappedProjectionElement.getId());
					bootstrappedProjectionReferenceProperty.insert();

					for (ProjectionChild projectionChild : projectionReferenceProperty.getChildren())
					{
						KlassBootstrapWriter.this.handleElementProjection(
							projectionChild,
							bootstrappedProjectionElement
						);
					}
				}

				@Override
				public void visitProjectionProjectionReference(
					@Nonnull ProjectionProjectionReference projectionProjectionReference
				)
				{
					var bootstrappedProjectionElement = insertProjectionChildElement(
						projectionProjectionReference,
						bootstrappedProjectionParent
					);
					insertProjectionWithReferenceProperty(projectionProjectionReference, bootstrappedProjectionElement);

					var bootstrappedProjectionProjectionReference =
						new klass.model.meta.domain.ProjectionProjectionReference();
					bootstrappedProjectionProjectionReference.setId(bootstrappedProjectionElement.getId());
					bootstrappedProjectionProjectionReference.setProjectionName(
						projectionProjectionReference.getProjection().getName()
					);
					bootstrappedProjectionProjectionReference.insert();
				}

				@Override
				public void visitProjectionDataTypeProperty(
					@Nonnull ProjectionDataTypeProperty projectionDataTypeProperty
				)
				{
					var bootstrappedProjectionElement = insertProjectionChildElement(
						projectionDataTypeProperty,
						bootstrappedProjectionParent
					);

					var bootstrappedProjectionDataTypeProperty =
						new klass.model.meta.domain.ProjectionDataTypeProperty();
					bootstrappedProjectionDataTypeProperty.setId(bootstrappedProjectionElement.getId());
					bootstrappedProjectionDataTypeProperty.setDataTypePropertyOwningClassifierName(
						projectionDataTypeProperty.getProperty().getOwningClassifier().getName()
					);
					bootstrappedProjectionDataTypeProperty.setDataTypePropertyName(
						projectionDataTypeProperty.getProperty().getName()
					);
					bootstrappedProjectionDataTypeProperty.setHeaderText(projectionDataTypeProperty.getHeaderText());
					bootstrappedProjectionDataTypeProperty.insert();
				}
			}
		);
	}

	@Nonnull
	private static klass.model.meta.domain.ProjectionElement insertProjectionChildElement(
		@Nonnull ProjectionChild projectionChild,
		@Nonnull klass.model.meta.domain.ProjectionElement bootstrappedProjectionParent
	)
	{
		var bootstrappedProjectionElement = new klass.model.meta.domain.ProjectionElement();
		bootstrappedProjectionElement.setName(projectionChild.getName());
		bootstrappedProjectionElement.setOrdinal(projectionChild.getOrdinal());
		bootstrappedProjectionElement.setParentId(bootstrappedProjectionParent.getId());
		bootstrappedProjectionElement.insert();

		var bootstrappedProjectionChild = new klass.model.meta.domain.ProjectionChild();
		bootstrappedProjectionChild.setId(bootstrappedProjectionElement.getId());
		Classifier declaredClassifier = projectionChild.getDeclaredClassifier();
		if (declaredClassifier != projectionChild.getParent().orElseThrow().getClassifier())
		{
			bootstrappedProjectionChild.setQualifyingClassifierName(declaredClassifier.getName());
		}
		bootstrappedProjectionChild.insert();
		return bootstrappedProjectionElement;
	}

	private static void insertProjectionWithReferenceProperty(
		@Nonnull ProjectionWithReferenceProperty projectionWithReferenceProperty,
		@Nonnull klass.model.meta.domain.ProjectionElement bootstrappedProjectionElement
	)
	{
		var bootstrappedProjectionWithReferenceProperty = new klass.model.meta.domain.ProjectionWithReferenceProperty();
		bootstrappedProjectionWithReferenceProperty.setId(bootstrappedProjectionElement.getId());
		bootstrappedProjectionWithReferenceProperty.setReferencePropertyOwningClassifierName(
			projectionWithReferenceProperty.getProperty().getOwningClassifier().getName()
		);
		bootstrappedProjectionWithReferenceProperty.setReferencePropertyName(
			projectionWithReferenceProperty.getProperty().getName()
		);
		bootstrappedProjectionWithReferenceProperty.insert();
	}

	private NamedProjection handleNamedProjection(
		@Nonnull Projection projection,
		@Nonnull klass.model.meta.domain.ProjectionElement projectionElement
	)
	{
		var bootstrappedProjection = new NamedProjection();
		bootstrappedProjection.setName(projection.getName());
		bootstrappedProjection.setRootProjectionId(projectionElement.getId());
		return bootstrappedProjection;
	}

	private klass.model.meta.domain.ServiceGroup handleServiceGroup(@Nonnull ServiceGroup serviceGroup)
	{
		var bootstrappedServiceGroup = new klass.model.meta.domain.ServiceGroup();
		bootstrappedServiceGroup.setName(serviceGroup.getName());
		bootstrappedServiceGroup.setOwningClassName(serviceGroup.getKlass().getName());
		return bootstrappedServiceGroup;
	}

	private klass.model.meta.domain.Url handleUrl(@Nonnull Url url)
	{
		ServiceGroup serviceGroup = url.getServiceGroup();

		var bootstrappedUrl = new klass.model.meta.domain.Url();
		bootstrappedUrl.setServiceGroupName(serviceGroup.getName());
		bootstrappedUrl.setUrl(url.getUrlString());
		bootstrappedUrl.setOrdinal(serviceGroup.getUrls().indexOf(url));
		return bootstrappedUrl;
	}

	private klass.model.meta.domain.Parameter handleParameter(
		@Nonnull Parameter parameter,
		@Nonnull MutableMap<Parameter, klass.model.meta.domain.Parameter> bootstrappedParametersByParameter
	)
	{
		var bootstrappedParameter = new klass.model.meta.domain.Parameter();
		handleNamedElement(bootstrappedParameter, parameter);
		bootstrappedParameter.setMultiplicity(parameter.getMultiplicity().getPrettyName());
		bootstrappedParametersByParameter.put(parameter, bootstrappedParameter);
		return bootstrappedParameter;
	}

	private UrlParameter handleUrlParameter(
		Url url,
		@Nonnull Parameter parameter,
		String urlParameterType,
		@Nonnull MutableMap<Parameter, klass.model.meta.domain.Parameter> bootstrappedParametersByParameter
	)
	{
		var bootstrappedParameter = bootstrappedParametersByParameter.get(parameter);

		var bootstrappedUrlParameter = new UrlParameter();
		bootstrappedUrlParameter.setParameter(bootstrappedParameter);
		bootstrappedUrlParameter.setUrlServiceGroupName(url.getServiceGroup().getName());
		bootstrappedUrlParameter.setUrlUrl(url.getUrlString());
		bootstrappedUrlParameter.setType(urlParameterType);
		bootstrappedUrlParameter.setOrdinal(url.getParameters().indexOf(parameter));

		return bootstrappedUrlParameter;
	}

	private PrimitiveParameter handleUrlPrimitiveParameter(
		@Nonnull Parameter parameter,
		@Nonnull MutableMap<Parameter, klass.model.meta.domain.Parameter> bootstrappedParametersByParameter
	)
	{
		var bootstrappedParameter = bootstrappedParametersByParameter.get(parameter);

		var primitiveType = (PrimitiveType) parameter.getType();
		var bootstrappedPrimitiveParameter = new PrimitiveParameter();
		bootstrappedPrimitiveParameter.setPrimitiveType(primitiveType.getPrettyName());
		bootstrappedPrimitiveParameter.setId(bootstrappedParameter.getId());

		return bootstrappedPrimitiveParameter;
	}

	private EnumerationParameter handleUrlEnumerationParameter(
		@Nonnull Parameter parameter,
		@Nonnull MutableMap<Parameter, klass.model.meta.domain.Parameter> bootstrappedParametersByParameter
	)
	{
		var bootstrappedParameter = bootstrappedParametersByParameter.get(parameter);

		var enumeration = (Enumeration) parameter.getType();
		var bootstrappedEnumerationParameter = new EnumerationParameter();
		bootstrappedEnumerationParameter.setEnumerationName(enumeration.getName());
		bootstrappedEnumerationParameter.setId(bootstrappedParameter.getId());

		return bootstrappedEnumerationParameter;
	}

	private klass.model.meta.domain.Service handleService(
		@Nonnull Service service,
		@Nonnull ImmutableMap<Criteria, klass.model.meta.domain.Criteria> criteriaByCriteria
	)
	{
		Url url = service.getUrl();
		ServiceGroup serviceGroup = url.getServiceGroup();

		var bootstrappedService = new klass.model.meta.domain.Service();
		bootstrappedService.setUrlServiceGroupName(serviceGroup.getName());
		bootstrappedService.setUrlUrl(url.getUrlString());
		bootstrappedService.setVerb(service.getVerb().name());
		bootstrappedService.setOrdinal(url.getServices().indexOf(service));
		bootstrappedService.setServiceMultiplicity(service.getServiceMultiplicity().getPrettyName());
		service
			.getProjectionDispatch()
			.map(ServiceProjectionDispatch::getProjection)
			.map(NamedElement::getName)
			.ifPresent(bootstrappedService::setProjectionName);

		service
			.getQueryCriteria()
			.map((criteria) -> getBootstrappedCriteriaId(criteria, criteriaByCriteria))
			.ifPresent(bootstrappedService::setQueryCriteriaId);
		service
			.getAuthorizeCriteria()
			.map((criteria) -> getBootstrappedCriteriaId(criteria, criteriaByCriteria))
			.ifPresent(bootstrappedService::setAuthorizeCriteriaId);
		service
			.getValidateCriteria()
			.map((criteria) -> getBootstrappedCriteriaId(criteria, criteriaByCriteria))
			.ifPresent(bootstrappedService::setValidateCriteriaId);
		service
			.getConflictCriteria()
			.map((criteria) -> getBootstrappedCriteriaId(criteria, criteriaByCriteria))
			.ifPresent(bootstrappedService::setConflictCriteriaId);

		return bootstrappedService;
	}

	@Nonnull
	private ServiceOrderBy handleServiceOrderBy(
		@Nonnull OrderByMemberReferencePath orderByMemberReferencePath,
		int ordinal,
		@Nonnull Service service,
		@Nonnull ImmutableMap<
			ExpressionValue,
			klass.model.meta.domain.ExpressionValue
		> expressionValuesByExpressionValue
	)
	{
		ThisMemberReferencePath thisMemberReferencePath = orderByMemberReferencePath.getThisMemberReferencePath();
		var expressionValue = expressionValuesByExpressionValue.get(thisMemberReferencePath);
		Url url = service.getUrl();

		var serviceOrderBy = new ServiceOrderBy();
		serviceOrderBy.setServiceUrlServiceGroupName(url.getServiceGroup().getName());
		serviceOrderBy.setServiceUrlUrl(url.getUrlString());
		serviceOrderBy.setServiceVerb(service.getVerb().name());
		serviceOrderBy.setThisMemberReferencePathId(expressionValue.getId());
		serviceOrderBy.setOrderByDirection(
			orderByMemberReferencePath.getOrderByDirectionDeclaration().getOrderByDirection().getPrettyName()
		);
		serviceOrderBy.setOrdinal(ordinal);
		return serviceOrderBy;
	}

	private static long getBootstrappedCriteriaId(
		@Nonnull Criteria criteria,
		@Nonnull ImmutableMap<Criteria, klass.model.meta.domain.Criteria> criteriaByCriteria
	)
	{
		klass.model.meta.domain.Criteria bootstrappedCriteria = criteriaByCriteria.get(criteria);
		Objects.requireNonNull(bootstrappedCriteria, criteria::toString);
		return bootstrappedCriteria.getId();
	}

	public static void handleNamedElement(
		@Nonnull NamedElementAbstract bootstrappedNamedElement,
		@Nonnull NamedElement namedElement
	)
	{
		bootstrappedNamedElement.setName(namedElement.getName());
		bootstrappedNamedElement.setOrdinal(namedElement.getOrdinal());
	}
}
