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

package klass.model.meta.domain.dropwizard.test;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import io.liftwizard.junit.extension.match.FileSlurper;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.map.MutableMap;
import org.junit.jupiter.api.Test;

class KlassBootstrappedMetaModelManualTest
	extends AbstractResourceTestCase
{
	@Test
	void readsThenDelete()
	{
		this.assertGraphQLByName("graphql.packageableElement.getByName", "packageableElementByName", "Association");
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameEnumeration",
			"packageableElementByName",
			"Enumeration"
		);
		this.assertGraphQLByName("graphql.packageableElement.getByNameKlass", "packageableElementByName", "Klass");
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameParameter",
			"packageableElementByName",
			"Parameter"
		);
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameServiceOrderBy",
			"packageableElementByName",
			"ServiceOrderBy"
		);
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameEnumerationLiteral",
			"packageableElementByName",
			"EnumerationLiteral"
		);
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameFloatingPointLiteral",
			"packageableElementByName",
			"FloatingPointLiteral"
		);
		this.assertGraphQLByName("graphql.packageableElement.getByNameElement", "packageableElementByName", "Element");
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameNumericPropertyValidation",
			"packageableElementByName",
			"NumericPropertyValidation"
		);
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameAssociationEndDirection",
			"packageableElementByName",
			"AssociationEndDirection"
		);
		this.assertGraphQLByName("graphql.packageableElement.getByNameVerb", "packageableElementByName", "Verb");
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameEnumerationHasLiterals",
			"packageableElementByName",
			"EnumerationHasLiterals"
		);
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameServiceHasOrderBy",
			"packageableElementByName",
			"ServiceHasOrderBy"
		);
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNameEnumerationLiteralProjection",
			"packageableElementByName",
			"EnumerationLiteralProjection"
		);
		this.assertGraphQLByName(
			"graphql.packageableElement.getByNamePackageableElementResource",
			"packageableElementByName",
			"PackageableElementResource"
		);
		this.assertGraphQL("graphql.enumerationsByOperationOrderedByName");
		this.assertGraphQL("graphql.enumerationsOrderedByOrdinal");
		this.assertGraphQL("graphql.enumerationsFilteredByPackageName");
		this.assertGraphQL("graphql.classesFilteredByDataTypePropertyName");
		this.assertGraphQL("graphql.enumerationsByOperationOrderedByOrdinal");
		// TODO: Filter by an inherited property in an operation string, and return no error
		this.assertGraphQL("graphql.enumerationsByOperationOnPackageName");
		this.assertGraphQLByName("graphql.enumeration.getByName", "enumerationByName", "PrimitiveType");
		this.assertGraphQLByName("graphql.enumeration.getByNameVerb", "enumerationByName", "Verb");
		this.assertGraphQLByName("graphql.enumeration.getByNameMultiplicity", "enumerationByName", "Multiplicity");
		this.assertGraphQLByName("graphql.interface.getByName", "interfaceByName", "NamedElement");
		this.assertGraphQLByName("graphql.interface.getByNameElement", "interfaceByName", "Element");
		this.assertGraphQLByName(
			"graphql.interface.getByNameNumericPropertyValidation",
			"interfaceByName",
			"NumericPropertyValidation"
		);
		this.assertGraphQLByName("graphql.class.getByName", "classByName", "Klass");
		this.assertGraphQLByName("graphql.class.metaClass", "classByName", "Classifier");
		this.assertGraphQLByName("graphql.class.getByNameParameter", "classByName", "Parameter");
		this.assertGraphQLByName("graphql.class.getByNameServiceOrderBy", "classByName", "ServiceOrderBy");
		this.assertGraphQLByName("graphql.class.getByNameUserLiteral", "classByName", "UserLiteral");
		this.assertGraphQLByName("graphql.class.getByNameCriteria", "classByName", "Criteria");
		this.assertGraphQLByName("graphql.association.getByName", "associationByName", "ClassHasSuperClass");
		this.assertGraphQLByName(
			"graphql.association.getByNameEnumerationHasLiterals",
			"associationByName",
			"EnumerationHasLiterals"
		);
		this.assertGraphQLByName(
			"graphql.association.getByNameDataTypePropertyHasModifiers",
			"associationByName",
			"DataTypePropertyHasModifiers"
		);
		this.assertGraphQLByName("graphql.projection.getByName", "namedProjectionByName", "KlassProjection");
		this.assertGraphQLByName(
			"graphql.projection.getByNameAssociationProjection",
			"namedProjectionByName",
			"AssociationProjection"
		);
		this.assertGraphQLByName(
			"graphql.projection.getByNameCriteriaProjection",
			"namedProjectionByName",
			"CriteriaProjection"
		);
		this.assertGraphQLByName(
			"graphql.projection.metaProjection",
			"namedProjectionByName",
			"ProjectionElementProjection"
		);
		this.assertGraphQLByName("graphql.serviceGroup.getByName", "serviceGroupByName", "ServiceGroupResource");
		this.assertGraphQLByName("graphql.serviceGroup.getByNameKlassResource", "serviceGroupByName", "KlassResource");

		this.assertUrlReturns("packageableElement.getByName", "/meta/packageableElement/Association");
		this.assertUrlReturns("packageableElement.getByNameEnumeration", "/meta/packageableElement/Enumeration");
		this.assertUrlReturns("packageableElement.getByNameKlass", "/meta/packageableElement/Klass");
		this.assertUrlReturns("packageableElement.getByNameParameter", "/meta/packageableElement/Parameter");
		this.assertUrlReturns("packageableElement.getByNameServiceOrderBy", "/meta/packageableElement/ServiceOrderBy");
		this.assertUrlReturns(
			"packageableElement.getByNameEnumerationLiteral",
			"/meta/packageableElement/EnumerationLiteral"
		);
		this.assertUrlReturns(
			"packageableElement.getByNameFloatingPointLiteral",
			"/meta/packageableElement/FloatingPointLiteral"
		);
		this.assertUrlReturns("packageableElement.getByNameElement", "/meta/packageableElement/Element");
		this.assertUrlReturns(
			"packageableElement.getByNameNumericPropertyValidation",
			"/meta/packageableElement/NumericPropertyValidation"
		);
		this.assertUrlReturns(
			"packageableElement.getByNameAssociationEndDirection",
			"/meta/packageableElement/AssociationEndDirection"
		);
		this.assertUrlReturns("packageableElement.getByNameVerb", "/meta/packageableElement/Verb");
		this.assertUrlReturns(
			"packageableElement.getByNameEnumerationHasLiterals",
			"/meta/packageableElement/EnumerationHasLiterals"
		);
		this.assertUrlReturns(
			"packageableElement.getByNameServiceHasOrderBy",
			"/meta/packageableElement/ServiceHasOrderBy"
		);
		this.assertUrlReturns(
			"packageableElement.getByNameEnumerationLiteralProjection",
			"/meta/packageableElement/EnumerationLiteralProjection"
		);
		this.assertUrlReturns(
			"packageableElement.getByNamePackageableElementResource",
			"/meta/packageableElement/PackageableElementResource"
		);

		this.assertUrlReturns("enumeration.getAllMeta", "/meta/enumeration");
		this.assertUrlReturns("enumeration.getByName", "/meta/enumeration/PrimitiveType");
		this.assertUrlReturns("enumeration.getByNameVerb", "/meta/enumeration/Verb");
		this.assertUrlReturns("enumeration.getByNameMultiplicity", "/meta/enumeration/Multiplicity");

		this.assertUrlReturns("classifier.getByName", "/meta/classifier/Klass");
		this.assertUrlReturns("classifier.getByNameInterface", "/meta/classifier/NamedElement");
		this.assertUrlReturns("classifier.getByNameParameter", "/meta/classifier/Parameter");
		this.assertUrlReturns("classifier.getByNameServiceOrderBy", "/meta/classifier/ServiceOrderBy");
		this.assertUrlReturns("classifier.getByNameUserLiteral", "/meta/classifier/UserLiteral");
		this.assertUrlReturns("classifier.getByNameFloatingPointLiteral", "/meta/classifier/FloatingPointLiteral");
		this.assertUrlReturns("classifier.getByNameElement", "/meta/classifier/Element");
		this.assertUrlReturns(
			"classifier.getByNameNumericPropertyValidation",
			"/meta/classifier/NumericPropertyValidation"
		);

		this.assertUrlReturns("interface.getAllMeta", "/meta/interface");
		this.assertUrlReturns("interface.getByName", "/meta/interface/NamedElement");
		this.assertUrlReturns("interface.getByNameElement", "/meta/interface/Element");
		this.assertUrlReturns(
			"interface.getByNameNumericPropertyValidation",
			"/meta/interface/NumericPropertyValidation"
		);

		this.assertUrlReturns("class.getByName", "/meta/class/Klass");
		this.assertUrlReturns("class.metaClass", "/meta/class/Classifier");
		this.assertUrlReturns("class.getByNameParameter", "/meta/class/Parameter");
		this.assertUrlReturns("class.getByNameServiceOrderBy", "/meta/class/ServiceOrderBy");
		this.assertUrlReturns("class.getByNameUserLiteral", "/meta/class/UserLiteral");

		this.assertUrlReturns("association.getByName", "/meta/association/ClassHasSuperClass");
		this.assertUrlReturns(
			"association.getByNameEnumerationHasLiterals",
			"/meta/association/EnumerationHasLiterals"
		);
		this.assertUrlReturns(
			"association.getByNameDataTypePropertyHasModifiers",
			"/meta/association/DataTypePropertyHasModifiers"
		);

		this.assertUrlReturns("projection.getByName", "/meta/projection/KlassProjection");
		this.assertUrlReturns("projection.getByNameAssociationProjection", "/meta/projection/AssociationProjection");
		this.assertUrlReturns("projection.getByNameCriteriaProjection", "/meta/projection/CriteriaProjection");
		this.assertUrlReturns("projection.metaProjection", "/meta/projection/ProjectionElementProjection");

		this.assertUrlReturns("serviceGroup.getByName", "/meta/serviceGroup/ServiceGroupResource");
		this.assertUrlReturns("serviceGroup.getByNameKlassResource", "/meta/serviceGroup/KlassResource");

		this.assertGraphQL("graphql.enumerationsByFinderAndOperation");
		this.assertGraphQL("graphql.enumerationsWithNoOrderBy");

		// TODO: Order a to-many association end by key when it declares no orderBy; its order now depends on the reads that ran earlier
		this.assertGraphQL("graphql.servicesOfProjectionDescending");
		this.assertGraphQL("graphql.projectionServices");

		this.assertUrlDeletes("serviceGroup.deleteByName", "/meta/serviceGroup/KlassResource");
		this.assertUrlReturnsGone("serviceGroup.getByNameAfterDelete", "/meta/serviceGroup/KlassResource");
	}

	private void assertGraphQL(String testName)
	{
		this.assertGraphQL(testName, testName, Maps.mutable.empty());
	}

	private void assertGraphQL(String testName, String queryName, MutableMap<String, Object> request)
	{
		Client client = this.getClient(testName);

		Class<?> callingClass = this.getClass();
		String sourceName = callingClass.getSimpleName() + "." + queryName + ".graphql";
		String query = FileSlurper.slurp(sourceName, callingClass);

		Response response = client
			.target("http://localhost:{port}/graphql")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.post(Entity.json(request.withKeyValue("query", query)));

		this.assertResponse(testName, Status.OK, response);
	}

	private void assertGraphQLByName(String testName, String operationName, String name)
	{
		MutableMap<String, String> variables = Maps.mutable.with("name", name);
		this.assertGraphQL(
			testName,
			"graphql.byName",
			Maps.mutable.with("operationName", operationName, "variables", variables)
		);
	}
}
