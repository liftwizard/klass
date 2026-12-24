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

package cool.klass.xample.coverage.dropwizard.test;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gs.fw.common.mithra.MithraList;
import com.gs.fw.common.mithra.MithraManagerProvider;
import com.gs.fw.common.mithra.attribute.AsOfAttribute;
import com.gs.fw.common.mithra.attribute.Attribute;
import com.gs.fw.common.mithra.finder.Operation;
import com.gs.fw.common.mithra.finder.RelatedFinder;
import com.gs.fw.common.mithra.finder.orderby.OrderBy;
import com.gs.fw.common.mithra.util.MithraRuntimeCacheController;
import com.gs.reladomo.metadata.ReladomoClassMetaData;
import cool.klass.reladomo.test.extension.ReladomoDatabaseCountExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
import io.liftwizard.reladomo.test.resource.writer.ReladomoTestResourceGrid;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.impl.list.fixed.ArrayAdapter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoverageExampleApplicationTest
	extends AbstractCoverageTest
{
	private static final String EVERY_TYPE_KEY_PROPERTY_URL =
		"http://localhost:{port}/api/everyTypeKeyProperty/EveryTypeKeyProperty keyString 1 ☝/1/1/1.0123456789/1.0123457/true/1999-12-31T23:59:00Z/1999-12-31";

	private static final String VERSIONED_OWNED_SOURCE_URL =
		"http://localhost:{port}/api/versionedOwnedSource/VersionedOwnedSource key 1 ☝";

	private static final String UNOWNED_NATURAL_OPTIONAL_MANY_TO_ONE_SOURCE_URL =
		"http://localhost:{port}/api/unownedNaturalOptionalManyToOneSource/UnownedNaturalOptionalManyToOneSource key 1 ☝";

	private static final String INHERITED_PROPERTIES_FIRST_SUBCLASS_URL =
		"http://localhost:{port}/api/inheritedPropertiesFirstSubclass/AbstractInheritedProperties key 1 ☝";

	private static final String SUPERCLASS_ASSOCIATION_SOURCE_URL =
		"http://localhost:{port}/api/superclassAssociationSource/AbstractSuperclassAssociationSource key 1 ☝";

	private static final String SAMPLE_DATA_PACKAGE = "cool.klass.xample.coverage.";

	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void readsThenWrites()
		throws Exception
	{
		this.sampleDataIsRecorded();
		this.swaggerSpecIsServed();
		this.sourceCodeSmokeTest();

		this.assertMetaUrlReturns("metaModel.getPackageableElementByName", "packageableElement/User");
		this.assertMetaUrlReturns("metaModel.getClassByName", "class/User");
		this.assertMetaUrlReturns("metaModel.getEnumerationByName", "enumeration/Multiplicity");
		this.assertMetaUrlReturns(
			"metaModel.getAssociationByName",
			"association/EveryTypeKeyPropertyHasEveryTypeForeignKeyProperty"
		);
		this.assertMetaUrlReturns("metaModel.getClassifierByName", "classifier/User");
		this.assertMetaUrlReturns("metaModel.getInterfaceByName", "interface/NamedElement");
		this.assertMetaUrlReturns("metaModel.getProjectionByName", "projection/UserProjection");
		this.assertMetaUrlReturns("metaModel.getServiceGroupByName", "serviceGroup/UserResource");
		this.metaModelShapesByName();

		this.assertUrlReturns("propertiesOptional.getFirst", "propertiesOptional/1", 3);
		this.assertUrlReturns("propertiesOptional.getSecond", "propertiesOptional/2", 3);
		this.assertUrlReturns("propertiesRequired.getFirst", "propertiesRequired/1", 3);
		this.assertUrlReturns("propertiesRequired.getSecond", "propertiesRequired/2", 3);
		this.assertUrlReturns("everyTypeKeyProperty.get", "everyTypeKeyProperty", 3);
		this.assertUrlReturns("inheritedPropertiesFirstSubclass.get", "inheritedPropertiesFirstSubclass", 2);
		this.assertUrlReturns("abstractInheritedProperties.get", "abstractInheritedProperties", 9);
		this.assertUrlReturns("superclassAssociationSource.get", "superclassAssociationSource", 3);
		this.assertUrlReturns("polymorphicOwner.get", "polymorphicOwner", 4);

		this.propertiesOptionalPutFirst();
		this.propertiesRequiredPutFirst();
		this.everyTypeKeyPropertyPut();
		this.everyTypeKeyPropertyPostWithProjection("postSingleWithProjection", "singleWithProjection", 3);
		this.everyTypeKeyPropertyPostWithoutBody("postMultiple", "multiple", 2);
		this.everyTypeKeyPropertyPostWithProjection("postMultipleWithProjection", "multipleWithProjection", 6);
		this.everyTypeKeyPropertyPostWithoutBody("postSingle", "single", 1);
		this.versionedOwnedSourcePutNullGrandchild();
		this.unownedNaturalOptionalManyToOnePutWithoutTarget();
		ReladomoDatabaseCountExtension.assertDatabaseCount(4, () -> this.compositeKeyReferenceSourcePost());
		this.ownedPost("ownedNaturalOneToManySource", "ownedNaturalOneToManySource/source key 1", 2, 2);
		this.ownedPost("ownedSyntheticOneToOneSource", "ownedSyntheticOneToOneSource/3", 2, 2);
		this.assertUrlReturns(
			"ownedSyntheticOneToOneSource.getLiteralList",
			"ownedSyntheticOneToOneSource/literalList",
			2
		);
		this.assertUrlReturns("propertiesOptional.getLiterals", "propertiesOptional/literals", 3);
		this.assertUrlReturns("filteredSource.get", "filteredSource", 4);
		this.assertUrlReturns(
			"ownedSyntheticOneToOneSource.searchByTargetValue",
			"ownedSyntheticOneToOneSource/search-by-target-value?targetValue=target%20value%201",
			2
		);
		this.assertMetaUrlReturns(
			"metaModel.serviceGroupByName.OwnedSyntheticOneToOneSourceResource",
			"serviceGroup/OwnedSyntheticOneToOneSourceResource"
		);
		this.assertUrlReturns(
			"unownedNaturalSelfOneToManyNode.searchBySourceSourceValue",
			"unownedNaturalSelfOneToManyNode/search-by-source-source-value?sourceSourceValue=source%20source%20value",
			1
		);
		this.assertMetaUrlReturns(
			"metaModel.serviceGroupByName.UnownedNaturalSelfOneToManyNodeResource",
			"serviceGroup/UnownedNaturalSelfOneToManyNodeResource"
		);
		this.assertUrlReturns("sharedKeySource.get", "sharedKeySource", 3);
		this.assertUrlReturns(
			"sharedNaturalForeignKeySameClassSource.get",
			"sharedNaturalForeignKeySameClassSource",
			2
		);
		this.assertUrlReturns("sharedNaturalForeignKeyTwoSelf.get", "sharedNaturalForeignKeyTwoSelf", 1);
		this.assertUrlReturns("ownedNaturalOneToOneSource.get", "ownedNaturalOneToOneSource", 2);
		this.assertUrlReturns("ownedNaturalSelfOneToManyNode.get", "ownedNaturalSelfOneToManyNode", 1);
		this.assertUrlReturns("ownedSyntheticOneToManySource.get", "ownedSyntheticOneToManySource", 2);
		this.assertUrlReturns("ownedSyntheticSelfOneToManyNode.get", "ownedSyntheticSelfOneToManyNode", 1);
		this.assertUrlReturns("unownedNaturalManyToOneSource.get", "unownedNaturalManyToOneSource", 2);
		this.assertUrlReturns("unownedNaturalOneToManySource.get", "unownedNaturalOneToManySource", 2);
		this.assertUrlReturns("unownedNaturalOneToOneSource.get", "unownedNaturalOneToOneSource", 2);
		this.assertUrlReturns("unownedNaturalSelfOneToManyNode.get", "unownedNaturalSelfOneToManyNode", 1);
		this.assertUrlReturns("unownedSyntheticOneToManySource.get", "unownedSyntheticOneToManySource", 2);
		this.assertUrlReturns("unownedSyntheticOneToOneSource.get", "unownedSyntheticOneToOneSource", 2);
		this.assertUrlReturns(
			"unownedSyntheticOptionalOneToOneSource.get",
			"unownedSyntheticOptionalOneToOneSource",
			2
		);
		this.assertUrlReturns("unownedSyntheticSelfOneToManyNode.get", "unownedSyntheticSelfOneToManyNode", 1);
		this.assertUrlReturns("ownedNaturalSelfOneToOneNode.get", "ownedNaturalSelfOneToOneNode", 1);
		this.assertUrlReturns("ownedSyntheticSelfOneToOneNode.get", "ownedSyntheticSelfOneToOneNode", 1);
		this.assertUrlReturns(
			"temporalOwnedSyntheticSelfOneToManyNode.get",
			"temporalOwnedSyntheticSelfOneToManyNode",
			1
		);
		this.assertUrlReturns(
			"temporalUnownedNaturalSelfOneToManyNode.get",
			"temporalUnownedNaturalSelfOneToManyNode",
			1
		);
		this.assertUrlReturns("temporalOwnedNaturalSelfOneToOneNode.get", "temporalOwnedNaturalSelfOneToOneNode", 1);
		this.assertUrlReturns(
			"temporalUnownedSyntheticSelfOneToManyNode.get",
			"temporalUnownedSyntheticSelfOneToManyNode",
			1
		);
		this.assertUrlReturns("temporalUnownedNaturalManyToOneSource.get", "temporalUnownedNaturalManyToOneSource", 2);
		this.assertUrlReturns(
			"temporalUnownedNaturalOptionalManyToOneSource.get",
			"temporalUnownedNaturalOptionalManyToOneSource",
			2
		);
		this.assertUrlReturns(
			"temporalSourceUnownedNaturalManyToOneSource.get",
			"temporalSourceUnownedNaturalManyToOneSource",
			2
		);
		this.assertUrlReturns(
			"temporalTargetUnownedNaturalManyToOneSource.get",
			"temporalTargetUnownedNaturalManyToOneSource",
			2
		);
		this.inheritedPropertiesFirstSubclassWrites();
		this.superclassAssociationSourceWrites();
		this.polymorphicOwnerWrites();
		this.patch("propertiesOptional.patchFirstTwoProperties", "propertiesOptional/1", 4, 3);
		this.patch("propertiesOptional.patchFirstOneProperty", "propertiesOptional/1", 4, 3);
		this.patchWithProjection("propertiesRequired.patchFirst", "propertiesRequired/1", 5, 3);
		ReladomoDatabaseCountExtension.assertDatabaseCount(6, () -> this.propertiesRequiredDeleteFirst());
		this.assertUrlReturns("propertiesOptional.getLiteralLists", "propertiesOptional/literalLists", 3);
		this.ownedPost("orderByPathSource", "orderByPathSource/source key 1", 6, 3);
		this.assertUrlReturns("orderByPathTarget.get", "orderByPathTarget", 2);
		this.propertiesOptionalPutNowAndInfinity();
	}

	/**
	 * Records every row the sample data generator inserted at startup, before any request changes them.
	 * Rows are ordered by primary key, then by system-from time, so the recorded file is stable.
	 */
	private void sampleDataIsRecorded()
	{
		String sampleData = Lists.immutable
			.withAll(MithraManagerProvider.getMithraManager().getRuntimeCacheControllerSet())
			.collect(MithraRuntimeCacheController::getMetaData)
			.select((metaData) -> metaData.getBusinessOrInterfaceClassName().startsWith(SAMPLE_DATA_PACKAGE))
			.toSortedListBy(ReladomoClassMetaData::getBusinessOrInterfaceClassName)
			.collect(CoverageExampleApplicationTest::getOrderedGrid)
			.reject(ReladomoTestResourceGrid::isEmpty)
			.tap(ReladomoTestResourceGrid::freeze)
			.collect(ReladomoTestResourceGrid::toString)
			.makeString("\n");

		String resourceClassPathLocation = this.getClass().getSimpleName() + ".sampleData.txt";
		this.fileMatchExtension.assertFileContents(resourceClassPathLocation, sampleData);
	}

	private static ReladomoTestResourceGrid getOrderedGrid(ReladomoClassMetaData metaData)
	{
		RelatedFinder<?> finder = metaData.getFinderInstance();
		ImmutableList<AsOfAttribute> asOfAttributes =
			metaData.getAsOfAttributes() == null ?
				Lists.immutable.empty() :
				Lists.immutable.with(metaData.getAsOfAttributes());

		Operation operation = asOfAttributes
			.collect(AsOfAttribute::equalsEdgePoint)
			.injectInto(finder.all(), Operation::and);

		OrderBy orderBy = ArrayAdapter.adapt(metaData.getPrimaryKeyAttributes())
			.collect(Attribute::ascendingOrderBy)
			.withAll(asOfAttributes.collect((asOfAttribute) -> asOfAttribute.getFromAttribute().ascendingOrderBy()))
			.reduce((left, right) -> left.and(right))
			.orElseThrow();

		MithraList<?> mithraList = finder.findMany(operation);
		mithraList.setOrderBy(orderBy);
		return new ReladomoTestResourceGrid(metaData, mithraList);
	}

	private void swaggerSpecIsServed()
		throws Exception
	{
		Client client = this.getClient("readOnlySmoke.swagger_spec_is_served");

		Response response = client
			.target("http://localhost:{port}/api/swagger.json")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request(MediaType.APPLICATION_JSON_TYPE)
			.header("Authorization", "Impersonation User ID")
			.get();

		this.assertResponseStatus(response, Status.OK);

		String responseJson = response.readEntity(String.class);
		assertNotNull(responseJson, "Swagger spec should not be null");
		assertTrue(responseJson.length() > 100, "Swagger spec should have meaningful content");

		// Parse and validate it's valid JSON with expected Swagger structure
		var objectMapper = new ObjectMapper();
		JsonNode swaggerSpec = objectMapper.readTree(responseJson);

		assertNotNull(swaggerSpec.get("swagger"), "Should have swagger version");
		assertNotNull(swaggerSpec.get("info"), "Should have info section");
		assertNotNull(swaggerSpec.get("paths"), "Should have paths section");

		// Verify it's Swagger 2.0 format
		assertEquals("2.0", swaggerSpec.get("swagger").asText(), "Should be Swagger 2.0");
	}

	private void sourceCodeSmokeTest()
	{
		Client client = this.getClient("readOnlySmoke.smoke_test");

		Response response = client
			.target("http://localhost:{port}/api/meta/code/element/{topLevelElementName}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("topLevelElementName", "UserVersion")
			.request(MediaType.TEXT_HTML_TYPE)
			.header("Authorization", "Impersonation User ID")
			.get();

		this.assertResponseStatus(response, Status.OK);
		String responseHtml = response.readEntity(String.class);

		String expectedStringClasspathLocation = this.getClass().getCanonicalName() + "#readOnlySmoke.smoke_test.html";
		this.fileMatchExtension.assertFileContents(expectedStringClasspathLocation, responseHtml);
	}

	private void metaModelShapesByName()
	{
		this.assertMetaUrlReturns("metaModel.classByName.PropertiesOptional", "class/PropertiesOptional");
		this.assertMetaUrlReturns("metaModel.classByName.ClassWithDerivedProperty", "class/ClassWithDerivedProperty");
		this.assertMetaUrlReturns("metaModel.classByName.UserVersion", "class/UserVersion");
		this.assertMetaUrlReturns(
			"metaModel.associationByName.ClassHasClassesWithDerivedProperty",
			"association/ClassHasClassesWithDerivedProperty"
		);
		this.assertMetaUrlReturns(
			"metaModel.associationByName.OwnedNaturalSelfOneToMany",
			"association/OwnedNaturalSelfOneToMany"
		);
		this.assertMetaUrlReturns(
			"metaModel.associationByName.CompositeKeyReference",
			"association/CompositeKeyReference"
		);
		this.assertMetaUrlReturns(
			"metaModel.associationByName.FilteredSourceHasOrFilteredTargets",
			"association/FilteredSourceHasOrFilteredTargets"
		);
		this.assertMetaUrlReturns(
			"metaModel.associationByName.FilteredSourceHasEdgePointFilteredTargets",
			"association/FilteredSourceHasEdgePointFilteredTargets"
		);
		this.assertMetaUrlReturns(
			"metaModel.associationByName.FilteredSourceHasInFilteredTargets",
			"association/FilteredSourceHasInFilteredTargets"
		);
		this.assertMetaUrlReturns(
			"metaModel.associationByName.PropertiesRequiredHasCreatedBy",
			"association/PropertiesRequiredHasCreatedBy"
		);
		this.assertMetaUrlReturns(
			"metaModel.associationByName.PropertiesRequiredHasLastUpdatedBy",
			"association/PropertiesRequiredHasLastUpdatedBy"
		);
		this.assertMetaUrlReturns("metaModel.associationByName.UserHasVersion", "association/UserHasVersion");
		this.assertMetaUrlReturns(
			"metaModel.projectionByName.VersionedOwnedSourceProjection",
			"projection/VersionedOwnedSourceProjection"
		);
		this.assertMetaUrlReturns(
			"metaModel.serviceGroupByName.PropertiesOptionalResource",
			"serviceGroup/PropertiesOptionalResource"
		);
		this.assertMetaUrlReturns(
			"metaModel.serviceGroupByName.PropertiesRequiredResource",
			"serviceGroup/PropertiesRequiredResource"
		);
		this.assertMetaUrlReturns(
			"metaModel.serviceGroupByName.EveryTypeKeyPropertyResource",
			"serviceGroup/EveryTypeKeyPropertyResource"
		);
	}

	private void assertMetaUrlReturns(String testName, String path)
	{
		Client client = this.getClient(testName);

		Response response = client
			.target("http://localhost:{port}/api/meta/" + path)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request(MediaType.APPLICATION_JSON_TYPE)
			.get();

		this.assertResponse(testName, Status.OK, response);
	}

	private void propertiesOptionalPutFirst()
	{
		Client client = this.getClient("propertiesOptional.putFirst");

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response putResponse = this.putPropertiesById(
				client,
				"propertiesOptional",
				this.slurp("propertiesOptional.putFirst.json5")
			);
			this.assertEmptyResponse(Status.NO_CONTENT, putResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response getResponse = this.getPropertiesById(client, "propertiesOptional");
			this.assertResponse("propertiesOptional.putFirst2", Status.OK, getResponse);
		});

		// Now PUT with all optional primitives set to null
		ReladomoDatabaseCountExtension.assertDatabaseCount(4, () ->
		{
			Response putNullResponse = this.putPropertiesById(
				client,
				"propertiesOptional",
				this.slurp("propertiesOptional.putFirstNull.json5")
			);
			this.assertEmptyResponse(Status.NO_CONTENT, putNullResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response getNullResponse = this.getPropertiesById(client, "propertiesOptional");
			this.assertResponse("propertiesOptional.putFirstNull2", Status.OK, getNullResponse);
		});
	}

	private void propertiesOptionalPutNowAndInfinity()
	{
		var testName = "propertiesOptional.putNowAndInfinity";
		Client client = this.getClient(testName);
		ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
		{
			Response response = this.putPropertiesById(client, "propertiesOptional", this.slurp(testName + ".json5"));
			this.assertResponse(testName, Status.BAD_REQUEST, response);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(4, () ->
		{
			Response putNowResponse = this.putPropertiesById(
				client,
				"propertiesOptional",
				this.slurp("propertiesOptional.putNow.json5")
			);
			this.assertEmptyResponse(Status.NO_CONTENT, putNowResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response getNowResponse = this.getPropertiesById(client, "propertiesOptional");
			this.assertResponse("propertiesOptional.putNow2", Status.OK, getNowResponse);
		});
	}

	private void propertiesRequiredPutFirst()
	{
		Client client = this.getClient("propertiesRequired.putFirst");

		ReladomoDatabaseCountExtension.assertDatabaseCount(4, () ->
		{
			Response putResponse = this.putPropertiesById(
				client,
				"propertiesRequired",
				this.slurp("propertiesRequired.putFirst.json5")
			);
			this.assertResponse("propertiesRequired.putFirst", Status.OK, putResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response getResponse = this.getPropertiesById(client, "propertiesRequired");
			this.assertResponse("propertiesRequired.putFirst2", Status.OK, getResponse);
		});
	}

	/**
	 * Deletes a systemTemporal row, which responds with the phased-out row in the projection, whose systemTo is the time of the delete.
	 */
	private void propertiesRequiredDeleteFirst()
	{
		Client client = this.getClient("propertiesRequired.deleteFirst");

		Response deleteResponse = client
			.target("http://localhost:{port}/api/propertiesRequired/1")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation User userId 1")
			.delete();
		this.assertResponse("propertiesRequired.deleteFirst", Status.OK, deleteResponse);
	}

	private void unownedNaturalOptionalManyToOnePutWithoutTarget()
	{
		Client client = this.getClient("unownedNaturalOptionalManyToOne.putWithoutTarget");

		ReladomoDatabaseCountExtension.assertDatabaseCount(2, () ->
		{
			Response getBeforeResponse = this.getUnownedNaturalOptionalManyToOneSource(client);
			this.assertResponse("unownedNaturalOptionalManyToOne.putWithoutTarget1", Status.OK, getBeforeResponse);
		});

		// Omitting the optional unowned target clears the source's foreign key
		ReladomoDatabaseCountExtension.assertDatabaseCount(2, () ->
		{
			Response putResponse = client
				.target(UNOWNED_NATURAL_OPTIONAL_MANY_TO_ONE_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.put(Entity.json(this.slurp("unownedNaturalOptionalManyToOne.putWithoutTarget.json5")));
			this.assertEmptyResponse(Status.NO_CONTENT, putResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(1, () ->
		{
			Response getAfterResponse = this.getUnownedNaturalOptionalManyToOneSource(client);
			this.assertResponse("unownedNaturalOptionalManyToOne.putWithoutTarget2", Status.OK, getAfterResponse);
		});
	}

	private Response getUnownedNaturalOptionalManyToOneSource(Client client)
	{
		return client
			.target(UNOWNED_NATURAL_OPTIONAL_MANY_TO_ONE_SOURCE_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.get();
	}

	private Response putPropertiesById(Client client, String resource, String json)
	{
		return client
			.target("http://localhost:{port}/api/" + resource + "/{id}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("id", 1)
			.request()
			.header("Authorization", "Impersonation User userId 1")
			.put(Entity.json(json));
	}

	private Response getPropertiesById(Client client, String resource)
	{
		return client
			.target("http://localhost:{port}/api/" + resource + "/{id}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("id", 1)
			.request()
			.get();
	}

	private void everyTypeKeyPropertyPut()
	{
		Client client = this.getClient("everyTypeKeyProperty.put");

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response getBeforeResponse = client
				.target(EVERY_TYPE_KEY_PROPERTY_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get();
			this.assertResponse("everyTypeKeyProperty.put1", Status.OK, getBeforeResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(6, () ->
		{
			Response putResponse = client
				.target(EVERY_TYPE_KEY_PROPERTY_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.put(Entity.json(this.slurp("everyTypeKeyProperty.put.json5")));
			this.assertEmptyResponse(Status.NO_CONTENT, putResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response getAfterResponse = client
				.target(EVERY_TYPE_KEY_PROPERTY_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get();
			this.assertResponse("everyTypeKeyProperty.put3", Status.OK, getAfterResponse);
		});
	}

	private void versionedOwnedSourcePutNullGrandchild()
	{
		Client client = this.getClient("versionedOwnedSource.putNullGrandchild");

		ReladomoDatabaseCountExtension.assertDatabaseCount(5, () ->
		{
			Response getBeforeResponse = client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get();
			this.assertResponse("versionedOwnedSource.putNullGrandchild1", Status.OK, getBeforeResponse);
		});

		// The stored item has a grandchild, so an explicit null grandchild deletes it and increments the version
		ReladomoDatabaseCountExtension.assertDatabaseCount(14, () ->
		{
			Response putResponse = client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.put(Entity.json(this.slurp("versionedOwnedSource.putNullGrandchild.json5")));
			this.assertResponse("versionedOwnedSource.putNullGrandchild2", Status.OK, putResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(5, () ->
		{
			Response getAfterResponse = client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get();
			this.assertResponse("versionedOwnedSource.putNullGrandchild3", Status.OK, getAfterResponse);
		});

		// The stored item now has no grandchild, so an explicit null grandchild changes nothing and leaves the version alone
		ReladomoDatabaseCountExtension.assertDatabaseCount(11, () ->
		{
			Response putAgainResponse = client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.put(Entity.json(this.slurp("versionedOwnedSource.putNullGrandchildAgain.json5")));
			this.assertResponse("versionedOwnedSource.putNullGrandchild4", Status.OK, putAgainResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(5, () ->
		{
			Response getAfterAgainResponse = client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get();
			this.assertResponse("versionedOwnedSource.putNullGrandchild5", Status.OK, getAfterAgainResponse);
		});
	}

	private void everyTypeKeyPropertyPostWithProjection(String name, String path, int expectedDatabaseCount)
	{
		String testName = "everyTypeKeyProperty." + name;
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
			this.assertResponse(testName, Status.CREATED, this.everyTypeKeyPropertyPost(testName, path))
		);
	}

	private void everyTypeKeyPropertyPostWithoutBody(String name, String path, int expectedDatabaseCount)
	{
		String testName = "everyTypeKeyProperty." + name;
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
			this.assertEmptyResponse(Status.NO_CONTENT, this.everyTypeKeyPropertyPost(testName, path))
		);
	}

	private Response everyTypeKeyPropertyPost(String testName, String path)
	{
		return this.getClient(testName)
			.target("http://localhost:{port}/api/everyTypeKeyProperty/" + path)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test-user")
			.post(Entity.json(this.slurp(testName + ".json5")));
	}

	private void compositeKeyReferenceSourcePost()
	{
		var testName = "compositeKeyReferenceSource.postExistingTarget";
		Response response = this.getClient(testName)
			.target("http://localhost:{port}/api/compositeKeyReferenceSource")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test-user")
			.post(Entity.json(this.slurp(testName + ".json5")));
		this.assertResponse(testName, Status.CREATED, response);
	}

	private void ownedPost(String path, String createdPath, int expectedPostDatabaseCount, int expectedGetDatabaseCount)
	{
		String testName = path + ".post";
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedPostDatabaseCount, () ->
		{
			Response response = this.getClient(testName)
				.target("http://localhost:{port}/api/" + path)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(testName + ".json5")));
			this.assertResponse(testName, Status.CREATED, response);
		});

		this.assertUrlReturns(path + ".getAfterPost", createdPath, expectedGetDatabaseCount);
	}

	private void inheritedPropertiesFirstSubclassWrites()
	{
		var postTestName = "inheritedPropertiesFirstSubclass.post";
		Client client = this.getClient(postTestName);
		ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
		{
			Response postResponse = client
				.target("http://localhost:{port}/api/inheritedPropertiesFirstSubclass")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")));
			this.assertResponse(postTestName, Status.CREATED, postResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response putResponse = client
				.target(INHERITED_PROPERTIES_FIRST_SUBCLASS_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("inheritedPropertiesFirstSubclass.put.json5")));
			this.assertEmptyResponse(Status.NO_CONTENT, putResponse);
		});
		this.assertUrlReturns("inheritedPropertiesFirstSubclass.getAfterPut", "inheritedPropertiesFirstSubclass", 2);

		ReladomoDatabaseCountExtension.assertDatabaseCount(5, () ->
		{
			Response deleteResponse = client
				.target(INHERITED_PROPERTIES_FIRST_SUBCLASS_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.delete();
			this.assertResponse("inheritedPropertiesFirstSubclass.delete", Status.OK, deleteResponse);
		});
		this.assertUrlReturns("inheritedPropertiesFirstSubclass.getAfterDelete", "inheritedPropertiesFirstSubclass", 2);
		this.assertUrlReturns("abstractInheritedProperties.getAfterDelete", "abstractInheritedProperties", 9);
	}

	private void superclassAssociationSourceWrites()
	{
		var postTestName = "superclassAssociationSource.post";
		Client client = this.getClient(postTestName);
		ReladomoDatabaseCountExtension.assertDatabaseCount(2, () ->
		{
			Response postResponse = client
				.target("http://localhost:{port}/api/superclassAssociationSource")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")));
			this.assertResponse(postTestName, Status.CREATED, postResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(6, () ->
		{
			Response putResponse = client
				.target(SUPERCLASS_ASSOCIATION_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("superclassAssociationSource.put.json5")));
			this.assertEmptyResponse(Status.NO_CONTENT, putResponse);
		});
		this.assertUrlReturns("superclassAssociationSource.getAfterPut", "superclassAssociationSource", 3);
	}

	private void polymorphicOwnerWrites()
	{
		var postTestName = "polymorphicOwner.post";
		Client client = this.getClient(postTestName);
		ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
		{
			Response postResponse = client
				.target("http://localhost:{port}/api/polymorphicOwner")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")));
			// TODO: A child of an abstract type cannot name its subclass, so the type and the subclass's properties are reported as unknown.
			this.assertResponse(postTestName, Status.BAD_REQUEST, postResponse);
		});

		var putTestName = "polymorphicOwner.put";
		ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
		{
			Response putResponse = client
				.target("http://localhost:{port}/api/polymorphicOwner/PolymorphicOwner key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp(putTestName + ".json5")));
			// TODO: Replacing fails the same way.
			this.assertResponse(putTestName, Status.BAD_REQUEST, putResponse);
		});

		ReladomoDatabaseCountExtension.assertDatabaseCount(6, () ->
		{
			Response deleteResponse = client
				.target("http://localhost:{port}/api/polymorphicOwner/PolymorphicOwner key 2 ✌")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.delete();
			this.assertEmptyResponse(Status.NO_CONTENT, deleteResponse);
		});
		this.assertUrlReturns("polymorphicOwner.getAfterDelete", "polymorphicOwner", 4);
		this.assertUrlReturns("abstractPolymorphicChild.getAfterDelete", "abstractPolymorphicChild", 3);
	}

	private void patch(String testName, String path, int expectedPatchDatabaseCount, int expectedGetDatabaseCount)
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedPatchDatabaseCount, () ->
			this.assertEmptyResponse(Status.NO_CONTENT, this.getPatchResponse(testName, path))
		);

		this.assertUrlReturns(testName + "2", path, expectedGetDatabaseCount);
	}

	private void patchWithProjection(
		String testName,
		String path,
		int expectedPatchDatabaseCount,
		int expectedGetDatabaseCount
	)
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedPatchDatabaseCount, () ->
			this.assertResponse(testName, Status.OK, this.getPatchResponse(testName, path))
		);

		this.assertUrlReturns(testName + "2", path, expectedGetDatabaseCount);
	}

	private Response getPatchResponse(String testName, String path)
	{
		return this.getClient(testName)
			.target("http://localhost:{port}/api/" + path)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation User userId 1")
			.method("PATCH", Entity.json(this.slurp(testName + ".json5")));
	}

	private String slurp(String suffix)
	{
		return FileSlurper.slurp(this.getClass().getSimpleName() + '.' + suffix, this.getClass());
	}
}
