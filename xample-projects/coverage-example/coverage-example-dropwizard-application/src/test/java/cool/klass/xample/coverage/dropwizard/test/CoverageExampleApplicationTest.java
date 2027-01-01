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

import java.util.function.Supplier;

import javax.ws.rs.HttpMethod;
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

	private static final String INHERITED_TEMPORAL_SUBCLASS_URL =
		"http://localhost:{port}/api/inheritedTemporalSubclass/AbstractInheritedTemporal key 1 ☝";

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
		this.assertMetaUrlReturns("metaModel.interfaceByName.InterfaceEndInterface", "interface/InterfaceEndInterface");
		this.assertMetaUrlReturns(
			"metaModel.projectionByName.InterfaceEndInterfaceProjection",
			"projection/InterfaceEndInterfaceProjection"
		);
		this.assertMetaUrlReturns("metaModel.getProjectionByName", "projection/UserProjection");
		this.assertMetaUrlReturns("metaModel.getServiceGroupByName", "serviceGroup/UserResource");
		this.metaModelShapesByName();

		this.assertUrlReturns("propertiesOptional.getFirst", "propertiesOptional/1", 3);
		this.assertUrlReturns("propertiesOptional.getSecond", "propertiesOptional/2", 3);
		this.assertUrlReturns("propertiesRequired.getFirst", "propertiesRequired/1", 3);
		this.assertUrlReturns("propertiesRequired.getSecond", "propertiesRequired/2", 3);
		this.assertUrlReturns("everyTypeKeyProperty.get", "everyTypeKeyProperty", 3);
		this.assertUrlReturns("inheritedPropertiesFirstSubclass.get", "inheritedPropertiesFirstSubclass", 2);
		this.assertUrlReturns("abstractInheritedProperties.get", "abstractInheritedProperties", 3);
		this.assertUrlReturns("inheritedTemporalSubclass.get", "inheritedTemporalSubclass");
		this.assertUrlReturns("superclassAssociationSource.get", "superclassAssociationSource", 3);
		this.assertUrlReturns("polymorphicOwner.get", "polymorphicOwner", 4);
		this.assertUrlReturns("subclassChildGrandOwner.get", "subclassChildGrandOwner", 7);
		this.assertUrlReturns("subclassChildOwner.get", "subclassChildOwner", 6);
		this.assertUrlReturns("abstractSubclassChild.get", "abstractSubclassChild", 4);
		this.assertUrlReturns("abstractInterfaceMember.get", "abstractInterfaceMember", 3);
		this.assertUrlReturns("abstractTypeNameOnly.get", "abstractTypeNameOnly", 3);
		this.assertUrlReturns("superclassProjectionBottom.get", "superclassProjectionBottom", 3);
		this.assertUrlReturns(
			"temporalSuperclassProjectionSecondSubclass.get",
			"temporalSuperclassProjectionSecondSubclass",
			2
		);
		this.assertUrlReturns("abstractMultiLevelSuperclass.get", "abstractMultiLevelSuperclass", 3);

		this.propertiesOptionalPutFirst();
		this.propertiesRequiredPutFirst();
		this.everyTypeKeyPropertyPut();
		this.everyTypeKeyPropertyPostWithProjection("postSingleWithProjection", "singleWithProjection", 2);
		this.everyTypeKeyPropertyPostWithoutBody("postMultiple", "multiple", 2);
		this.everyTypeKeyPropertyPostWithProjection("postMultipleWithProjection", "multipleWithProjection", 4);
		this.everyTypeKeyPropertyPostWithoutBody("postSingle", "single", 1);
		this.versionedOwnedSourcePutNullGrandchild();
		this.unownedNaturalOptionalManyToOnePutWithoutTarget();
		this.compositeKeyReferenceSourcePost();
		this.ownedPost("ownedNaturalOneToManySource", "ownedNaturalOneToManySource/source key 1", 2, 2);
		this.ownedPost("ownedSyntheticOneToOneSource", "ownedSyntheticOneToOneSource/3", 2, 2);
		this.assertUrlReturns(
			"ownedSyntheticOneToOneSource.getLiteralList",
			"ownedSyntheticOneToOneSource/literalList",
			2
		);
		this.assertUrlReturns("propertiesOptional.getLiterals", "propertiesOptional/literals", 3);
		this.assertUrlReturns("filteredSource.get", "filteredSource", 4);
		this.assertUrlReturns("escapedPrettyNameSource.get", "escapedPrettyNameSource", 2);
		this.assertUrlReturns("escapedPrettyNameTarget.getUnicodeEscape", "escapedPrettyNameTarget/unicodeEscape", 1);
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
		this.assertMetaUrlReturns("metaModel.enumerationByName.EscapedPrettyName", "enumeration/EscapedPrettyName");
		this.assertUrlReturns("operatorFilteredSource.get", "operatorFilteredSource");
		this.inheritedPropertiesFirstSubclassWrites();
		this.inheritedPropertiesSecondSubclassSuperclassProjection();
		this.inheritedTemporalSubclassWrites();
		this.temporalSuperclassProjectionWrites();
		this.superclassAssociationSourceWrites();
		this.polymorphicOwnerWrites();
		this.subclassChildOwnerWrites();
		this.selfOwningSubclassNodeWrites();
		this.abstractInterfaceMemberWrites();
		this.abstractTypeNameOnlyPost("abstractTypeNameOnly.postFirst");
		this.abstractTypeNameOnlyPost("abstractTypeNameOnly.postSecond");
		this.assertUrlReturns("abstractTypeNameOnly.getAfterPosts", "abstractTypeNameOnly", 3);
		this.abstractInterfaceMemberPatch();
		this.polymorphicOwnerPutsMatchedChildren();
		this.abstractMultiLevelSuperclassWrites();
		this.patch("propertiesOptional.patchFirstTwoProperties", "propertiesOptional/1", 2, 3);
		this.patch("propertiesOptional.patchFirstOneProperty", "propertiesOptional/1", 2, 3);
		this.patchWithProjection("propertiesRequired.patchFirst", "propertiesRequired/1", 3, 3);
		this.propertiesRequiredDeleteFirst();
		this.assertUrlReturns("propertiesOptional.getLiteralLists", "propertiesOptional/literalLists", 3);
		this.ownedPost("orderByPathSource", "orderByPathSource/source key 1", 6, 3);
		this.assertUrlReturns("orderByPathTarget.get", "orderByPathTarget", 2);
		this.propertiesOptionalPutNowAndInfinity();
		this.versionedOwnedSourcePutNewItem();
		this.inheritedPropertiesFirstSubclassPostMultipleWithProjection();
		this.aggregatePropertiesSourceWritesThenReads();
		this.assertUrlReturns(
			"inheritedPropertiesSecondSubclass.getSubclassProperties",
			"inheritedPropertiesSecondSubclass/subclassProperties",
			1
		);
		this.polymorphicOwnerPutMissingTypeInvalidValue();
		this.naturalManyToManyWrites();
		this.syntheticManyToManyWrites();
		this.manyToManySelfWrites();
		this.manyToManyDeletes();
		this.storeOnlyReferenceWrites();
	}

	private void naturalManyToManyWrites()
	{
		var path = "naturalManyToManySource/source key 3";

		this.assertUrlReturns("naturalManyToManySource.get", "naturalManyToManySource", 4);
		this.assertUrlReturns("naturalManyToManyTarget.get", "naturalManyToManyTarget", 4);

		this.write("naturalManyToManySource.post", "naturalManyToManySource", HttpMethod.POST, Status.CREATED, 6);
		this.assertUrlReturns("naturalManyToManySource.getAfterPost", path, 4);

		this.write("naturalManyToManySource.put", path, HttpMethod.PUT, Status.NO_CONTENT, 5);
		this.assertUrlReturns("naturalManyToManySource.getAfterPut", path, 4);
		this.assertUrlReturns("naturalManyToManyTarget.getAfterPut", "naturalManyToManyTarget", 4);

		this.write("naturalManyToManySource.putWithoutTargets", path, HttpMethod.PUT, Status.BAD_REQUEST, 0);
		this.assertUrlReturns("naturalManyToManySource.getAfterPutWithoutTargets", path, 4);

		this.write("naturalManyToManySource.putNoTargets", path, HttpMethod.PUT, Status.NO_CONTENT, 3);
		this.assertUrlReturns("naturalManyToManySource.getAfterPutNoTargets", path, 2);

		this.write("naturalManyToManySource.putMissingTarget", path, HttpMethod.PUT, Status.BAD_REQUEST, 2);
		this.assertUrlReturns("naturalManyToManySource.getAfterPutMissingTarget", path, 2);

		this.write("naturalManyToManySource.putTargetsAgain", path, HttpMethod.PUT, Status.NO_CONTENT, 4);
		this.assertUrlReturns("naturalManyToManySource.getAfterPutTargetsAgain", path, 4);
	}

	private void syntheticManyToManyWrites()
	{
		var path = "syntheticManyToManySource/1";

		this.assertUrlReturns("syntheticManyToManySource.get", "syntheticManyToManySource", 4);
		this.assertUrlReturns("syntheticManyToManyTarget.get", "syntheticManyToManyTarget", 3);

		this.write("syntheticManyToManySource.put", path, HttpMethod.PUT, Status.NO_CONTENT, 5);
		this.assertUrlReturns("syntheticManyToManySource.getAfterPut", path, 4);
		this.assertUrlReturns("syntheticManyToManyTarget.getAfterPut", "syntheticManyToManyTarget", 3);

		this.write(
			"syntheticManyToManySource.postNoTargets",
			"syntheticManyToManySource",
			HttpMethod.POST,
			Status.BAD_REQUEST,
			0
		);
		this.write("syntheticManyToManySource.putNoTargets", path, HttpMethod.PUT, Status.BAD_REQUEST, 0);
		this.write("syntheticManyToManySource.patchNoTargets", path, HttpMethod.PATCH, Status.BAD_REQUEST, 0);
		this.assertUrlReturns("syntheticManyToManySource.getAfterRejectedWrites", path, 4);

		this.write("syntheticManyToManySource.patch", path, HttpMethod.PATCH, Status.NO_CONTENT, 2);
		this.assertUrlReturns("syntheticManyToManySource.getAfterPatch", path, 4);
	}

	private void manyToManySelfWrites()
	{
		var path = "manyToManySelf/ManyToManySelf key 1 ☝";

		this.assertUrlReturns("manyToManySelf.get", "manyToManySelf", 3);

		this.write("manyToManySelf.putWithManagers", path, HttpMethod.PUT, Status.BAD_REQUEST, 0);
		this.assertUrlReturns("manyToManySelf.getAfterPutWithManagers", "manyToManySelf", 3);

		this.write("manyToManySelf.put", path, HttpMethod.PUT, Status.NO_CONTENT, 3);
		this.assertUrlReturns("manyToManySelf.getAfterPut", "manyToManySelf", 3);
	}

	private void manyToManyDeletes()
	{
		this.delete(
			"naturalManyToManyTargetParent.delete",
			"naturalManyToManyTargetParent/NaturalManyToManyTargetParent key 1 ☝",
			3
		);
		this.assertUrlReturns("naturalManyToManySource.getAfterParentDelete", "naturalManyToManySource", 4);

		this.delete("naturalManyToManySource.delete", "naturalManyToManySource/NaturalManyToManySource key 1 ☝", 2);
		this.assertUrlReturns("naturalManyToManyTarget.getAfterDelete", "naturalManyToManyTarget", 4);

		this.delete("manyToManySelf.delete", "manyToManySelf/ManyToManySelf key 2 ✌", 3);
		this.assertUrlReturns("manyToManySelf.getAfterDelete", "manyToManySelf", 3);

		this.delete("syntheticManyToManySource.delete", "syntheticManyToManySource/2", 3);
		this.assertUrlReturns("syntheticManyToManyTarget.getAfterDelete", "syntheticManyToManyTarget", 3);
	}

	private void storeOnlyReferenceWrites()
	{
		var path = "storeOnlyReferenceParent/parent key 3";

		this.assertUrlReturns("storeOnlyReferenceParent.get", "storeOnlyReferenceParent", 7);

		this.assertUrlReturns(
			"storeOnlyReferenceChild.getByParent",
			"storeOnlyReferenceChild/parent/StoreOnlyReferenceParent key 1 ☝",
			3
		);
		this.assertUrlReturns(
			"storeOnlyReferenceChild.getWithoutOptional",
			"storeOnlyReferenceChild/withoutOptional",
			3
		);
		this.assertUrlReturns("storeOnlyReferenceChild.getWithOptional", "storeOnlyReferenceChild/withOptional", 3);

		this.write("storeOnlyReferenceParent.post", "storeOnlyReferenceParent", HttpMethod.POST, Status.CREATED, 11);
		this.assertUrlReturns("storeOnlyReferenceParent.getAfterPost", path, 7);

		this.write("storeOnlyReferenceParent.put", path, HttpMethod.PUT, Status.NO_CONTENT, 6);
		this.assertUrlReturns("storeOnlyReferenceParent.getAfterPut", path, 7);

		this.write("storeOnlyReferenceParent.putNewChild", path, HttpMethod.PUT, Status.NO_CONTENT, 7);
		this.assertUrlReturns("storeOnlyReferenceParent.getAfterPutNewChild", path, 7);

		this.write("storeOnlyReferenceParent.putWithoutTarget", path, HttpMethod.PUT, Status.BAD_REQUEST, 4);

		this.write("storeOnlyReferenceParent.patch", path, HttpMethod.PATCH, Status.NO_CONTENT, 4);
		this.assertUrlReturns("storeOnlyReferenceParent.getAfterPatch", path, 7);

		this.delete("storeOnlyReferenceParent.delete", path, 4);
		this.assertUrlReturns("storeOnlyReferenceParent.getAfterDelete", "storeOnlyReferenceParent", 7);
	}

	private void write(String testName, String path, String method, Status expectedStatus, int expectedDatabaseCount)
	{
		Supplier<Response> request = () ->
			this.getClient(testName)
				.target("http://localhost:{port}/api/" + path)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.method(method, Entity.json(this.slurp(testName + ".json5")));

		if (expectedStatus == Status.NO_CONTENT)
		{
			this.assertEmptyResponse(expectedStatus, expectedDatabaseCount, request);
		}
		else
		{
			this.assertResponse(testName, expectedStatus, expectedDatabaseCount, request);
		}
	}

	private void delete(String testName, String path, int expectedDatabaseCount)
	{
		this.assertEmptyResponse(Status.NO_CONTENT, expectedDatabaseCount, () ->
			this.getClient(testName)
				.target("http://localhost:{port}/api/" + path)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.delete()
		);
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
			"metaModel.associationByName.OperatorFilteredSourceHasNotEqualFilteredTargets",
			"association/OperatorFilteredSourceHasNotEqualFilteredTargets"
		);
		this.assertMetaUrlReturns(
			"metaModel.associationByName.OperatorFilteredSourceHasRangeFilteredTargets",
			"association/OperatorFilteredSourceHasRangeFilteredTargets"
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
			"metaModel.associationByName.DisplaySourceHasTarget",
			"association/DisplaySourceHasTarget"
		);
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

		this.assertEmptyResponse(Status.NO_CONTENT, 2, () ->
			this.putPropertiesById(client, "propertiesOptional", this.slurp("propertiesOptional.putFirst.json5"))
		);

		this.assertResponse("propertiesOptional.putFirst2", Status.OK, 3, () ->
			this.getPropertiesById(client, "propertiesOptional")
		);
		this.assertUrlReturns("propertiesOptional.getEscapedLiterals", "propertiesOptional/escapedLiterals");

		// Now PUT with all optional primitives set to null
		this.assertEmptyResponse(Status.NO_CONTENT, 2, () ->
			this.putPropertiesById(client, "propertiesOptional", this.slurp("propertiesOptional.putFirstNull.json5"))
		);

		this.assertResponse("propertiesOptional.putFirstNull2", Status.OK, 3, () ->
			this.getPropertiesById(client, "propertiesOptional")
		);
	}

	private void propertiesOptionalPutNowAndInfinity()
	{
		var testName = "propertiesOptional.putNowAndInfinity";
		Client client = this.getClient(testName);
		this.assertResponse(testName, Status.BAD_REQUEST, 0, () ->
			this.putPropertiesById(client, "propertiesOptional", this.slurp(testName + ".json5"))
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 2, () ->
			this.putPropertiesById(client, "propertiesOptional", this.slurp("propertiesOptional.putNow.json5"))
		);

		this.assertResponse("propertiesOptional.putNow2", Status.OK, 3, () ->
			this.getPropertiesById(client, "propertiesOptional")
		);
	}

	private void propertiesRequiredPutFirst()
	{
		Client client = this.getClient("propertiesRequired.putFirst");

		this.assertResponse("propertiesRequired.putFirst", Status.OK, 3, () ->
			this.putPropertiesById(client, "propertiesRequired", this.slurp("propertiesRequired.putFirst.json5"))
		);

		this.assertResponse("propertiesRequired.putFirst2", Status.OK, 3, () ->
			this.getPropertiesById(client, "propertiesRequired")
		);
	}

	/**
	 * Deletes a systemTemporal row, which responds with the phased-out row in the projection, whose systemTo is the time of the delete.
	 */
	private void propertiesRequiredDeleteFirst()
	{
		Client client = this.getClient("propertiesRequired.deleteFirst");

		this.assertResponse("propertiesRequired.deleteFirst", Status.OK, 5, () ->
			client
				.target("http://localhost:{port}/api/propertiesRequired/1")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.delete()
		);
	}

	private void unownedNaturalOptionalManyToOnePutWithoutTarget()
	{
		Client client = this.getClient("unownedNaturalOptionalManyToOne.putWithoutTarget");

		this.assertResponse("unownedNaturalOptionalManyToOne.putWithoutTarget1", Status.OK, 2, () ->
			this.getUnownedNaturalOptionalManyToOneSource(client)
		);

		// Omitting the optional unowned target clears the source's foreign key
		this.assertEmptyResponse(Status.NO_CONTENT, 1, () ->
			client
				.target(UNOWNED_NATURAL_OPTIONAL_MANY_TO_ONE_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.put(Entity.json(this.slurp("unownedNaturalOptionalManyToOne.putWithoutTarget.json5")))
		);

		this.assertResponse("unownedNaturalOptionalManyToOne.putWithoutTarget2", Status.OK, 1, () ->
			this.getUnownedNaturalOptionalManyToOneSource(client)
		);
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

		this.assertResponse("everyTypeKeyProperty.put1", Status.OK, 3, () ->
			client
				.target(EVERY_TYPE_KEY_PROPERTY_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get()
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 3, () ->
			client
				.target(EVERY_TYPE_KEY_PROPERTY_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.put(Entity.json(this.slurp("everyTypeKeyProperty.put.json5")))
		);

		this.assertResponse("everyTypeKeyProperty.put3", Status.OK, 3, () ->
			client
				.target(EVERY_TYPE_KEY_PROPERTY_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get()
		);
	}

	private void versionedOwnedSourcePutNullGrandchild()
	{
		Client client = this.getClient("versionedOwnedSource.putNullGrandchild");

		this.assertResponse("versionedOwnedSource.putNullGrandchild1", Status.OK, 5, () ->
			client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get()
		);

		// The stored item has a grandchild, so an explicit null grandchild deletes it and increments the version
		this.assertResponse("versionedOwnedSource.putNullGrandchild2", Status.OK, 8, () ->
			client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.put(Entity.json(this.slurp("versionedOwnedSource.putNullGrandchild.json5")))
		);

		this.assertResponse("versionedOwnedSource.putNullGrandchild3", Status.OK, 5, () ->
			client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get()
		);

		// The stored item now has no grandchild, so an explicit null grandchild changes nothing and leaves the version alone
		this.assertResponse("versionedOwnedSource.putNullGrandchild4", Status.OK, 6, () ->
			client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.put(Entity.json(this.slurp("versionedOwnedSource.putNullGrandchildAgain.json5")))
		);

		this.assertResponse("versionedOwnedSource.putNullGrandchild5", Status.OK, 5, () ->
			client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get()
		);
	}

	private void versionedOwnedSourcePutNewItem()
	{
		Client client = this.getClient("versionedOwnedSource.putNewItem");

		this.assertResponse("versionedOwnedSource.putNewItem", Status.OK, 10, () ->
			client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation User userId 1")
				.put(Entity.json(this.slurp("versionedOwnedSource.putNewItem.json5")))
		);

		this.assertResponse("versionedOwnedSource.putNewItem2", Status.OK, 6, () ->
			client
				.target(VERSIONED_OWNED_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get()
		);
	}

	private void everyTypeKeyPropertyPostWithProjection(String name, String path, int expectedDatabaseCount)
	{
		String testName = "everyTypeKeyProperty." + name;
		this.assertResponse(testName, Status.CREATED, expectedDatabaseCount, () ->
			this.everyTypeKeyPropertyPost(testName, path)
		);
	}

	private void everyTypeKeyPropertyPostWithoutBody(String name, String path, int expectedDatabaseCount)
	{
		String testName = "everyTypeKeyProperty." + name;
		this.assertEmptyResponse(Status.NO_CONTENT, expectedDatabaseCount, () ->
			this.everyTypeKeyPropertyPost(testName, path)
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
		this.assertResponse(testName, Status.CREATED, 4, () ->
			this.getClient(testName)
				.target("http://localhost:{port}/api/compositeKeyReferenceSource")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(testName + ".json5")))
		);
	}

	private void ownedPost(String path, String createdPath, int expectedPostDatabaseCount, int expectedGetDatabaseCount)
	{
		String testName = path + ".post";
		this.assertResponse(testName, Status.CREATED, expectedPostDatabaseCount, () ->
			this.getClient(testName)
				.target("http://localhost:{port}/api/" + path)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(testName + ".json5")))
		);

		this.assertUrlReturns(path + ".getAfterPost", createdPath, expectedGetDatabaseCount);
	}

	private void inheritedPropertiesSecondSubclassSuperclassProjection()
	{
		this.assertUrlReturns(
			"inheritedPropertiesSecondSubclass.getBeforePost",
			"inheritedPropertiesSecondSubclass",
			2
		);

		var postTestName = "inheritedPropertiesSecondSubclass.post";
		Client client = this.getClient(postTestName);
		this.assertResponse(postTestName, Status.CREATED, 0, () ->
			client
				.target("http://localhost:{port}/api/inheritedPropertiesSecondSubclass")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);

		this.assertResponse("inheritedPropertiesSecondSubclass.get", Status.OK, 2, () ->
			client
				.target("http://localhost:{port}/api/inheritedPropertiesSecondSubclass")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get()
		);
	}

	private void inheritedPropertiesFirstSubclassWrites()
	{
		var postTestName = "inheritedPropertiesFirstSubclass.post";
		Client client = this.getClient(postTestName);
		this.assertResponse(postTestName, Status.CREATED, 0, () ->
			client
				.target("http://localhost:{port}/api/inheritedPropertiesFirstSubclass")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 3, () ->
			client
				.target(INHERITED_PROPERTIES_FIRST_SUBCLASS_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("inheritedPropertiesFirstSubclass.put.json5")))
		);
		this.assertUrlReturns("inheritedPropertiesFirstSubclass.getAfterPut", "inheritedPropertiesFirstSubclass", 2);

		this.assertResponse("inheritedPropertiesFirstSubclass.delete", Status.OK, 3, () ->
			client
				.target(INHERITED_PROPERTIES_FIRST_SUBCLASS_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.delete()
		);
		this.assertUrlReturns("inheritedPropertiesFirstSubclass.getAfterDelete", "inheritedPropertiesFirstSubclass", 2);
		this.assertUrlReturns("abstractInheritedProperties.getAfterDelete", "abstractInheritedProperties", 3);
	}

	private void inheritedPropertiesFirstSubclassPostMultipleWithProjection()
	{
		var testName = "inheritedPropertiesFirstSubclass.postMultipleWithProjection";
		this.assertResponse(testName, Status.CREATED, 0, () ->
			this.getClient(testName)
				.target("http://localhost:{port}/api/inheritedPropertiesFirstSubclass/multipleWithProjection")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(testName + ".json5")))
		);
	}

	private void aggregatePropertiesSourceWritesThenReads()
	{
		var postTestName = "aggregatePropertiesSource.post";
		Client client = this.getClient(postTestName);
		this.assertResponse(postTestName, Status.CREATED, 1, () ->
			client
				.target("http://localhost:{port}/api/aggregatePropertiesSource")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 2, () ->
			client
				.target("http://localhost:{port}/api/aggregatePropertiesSource/AggregatePropertiesSource key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("aggregatePropertiesSource.put.json5")))
		);

		this.assertUrlReturns("aggregatePropertiesSource.get", "aggregatePropertiesSource", 2);
		this.assertUrlReturns("aggregatePropertiesSource.getWithTargets", "aggregatePropertiesSource/withTargets", 2);
		this.assertUrlReturns(
			"aggregatePropertiesSource.getWithoutTargets",
			"aggregatePropertiesSource/withoutTargets",
			2
		);
		this.assertUrlReturns(
			"aggregatePropertiesSource.getVersions",
			"aggregatePropertiesSource/AggregatePropertiesSource key 1 ☝/versions",
			2
		);
	}

	private void inheritedTemporalSubclassWrites()
	{
		var postTestName = "inheritedTemporalSubclass.post";
		Client client = this.getClient(postTestName);
		Response postResponse = client
			.target("http://localhost:{port}/api/inheritedTemporalSubclass")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test-user")
			.post(Entity.json(this.slurp(postTestName + ".json5")));
		this.assertResponse(postTestName, Status.CREATED, postResponse);

		Response putResponse = client
			.target(INHERITED_TEMPORAL_SUBCLASS_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test-user")
			.put(Entity.json(this.slurp("inheritedTemporalSubclass.put.json5")));
		this.assertEmptyResponse(Status.NO_CONTENT, putResponse);
		this.assertUrlReturns("inheritedTemporalSubclass.getAfterPut", "inheritedTemporalSubclass");

		Response deleteResponse = client
			.target(INHERITED_TEMPORAL_SUBCLASS_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test-user")
			.delete();
		this.assertEmptyResponse(Status.NO_CONTENT, deleteResponse);
		this.assertUrlReturns("inheritedTemporalSubclass.getAfterDelete", "inheritedTemporalSubclass");
	}

	private void temporalSuperclassProjectionWrites()
	{
		var secondSubclassUrl =
			"http://localhost:{port}/api/temporalSuperclassProjectionSecondSubclass/AbstractTemporalSuperclassProjection key 3 ☝";
		Client client = this.getClient("temporalSuperclassProjectionSecondSubclass.put");
		this.assertEmptyResponse(Status.NO_CONTENT, 3, () ->
			client
				.target(secondSubclassUrl)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("temporalSuperclassProjectionSecondSubclass.put.json5")))
		);
		this.assertUrlReturns(
			"temporalSuperclassProjectionSecondSubclass.getAfterPut",
			"temporalSuperclassProjectionSecondSubclass",
			2
		);
		this.assertUrlReturns(
			"abstractTemporalSuperclassProjection.getVersionsAfterPut",
			"abstractTemporalSuperclassProjection/AbstractTemporalSuperclassProjection key 3 ☝/versions",
			3
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 3, () ->
			client
				.target(
					"http://localhost:{port}/api/temporalSuperclassProjectionFirstSubclass/AbstractTemporalSuperclassProjection key 1 ☝"
				)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.delete()
		);
		var postTestName = "temporalSuperclassProjectionSecondSubclass.post";
		this.assertResponse(postTestName, Status.CREATED, 0, () ->
			client
				.target("http://localhost:{port}/api/temporalSuperclassProjectionSecondSubclass")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);
		this.assertUrlReturns(
			"abstractTemporalSuperclassProjection.getVersionsAfterPost",
			"abstractTemporalSuperclassProjection/AbstractTemporalSuperclassProjection key 1 ☝/versions",
			3
		);
		this.assertUrlReturns(
			"temporalSuperclassProjectionSecondSubclass.getAfterPost",
			"temporalSuperclassProjectionSecondSubclass",
			2
		);
	}

	private void superclassAssociationSourceWrites()
	{
		var postTestName = "superclassAssociationSource.post";
		Client client = this.getClient(postTestName);
		this.assertResponse(postTestName, Status.CREATED, 2, () ->
			client
				.target("http://localhost:{port}/api/superclassAssociationSource")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 4, () ->
			client
				.target(SUPERCLASS_ASSOCIATION_SOURCE_URL)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("superclassAssociationSource.put.json5")))
		);
		this.assertUrlReturns("superclassAssociationSource.getAfterPut", "superclassAssociationSource", 3);
	}

	private void polymorphicOwnerWrites()
	{
		var postTestName = "polymorphicOwner.post";
		Client client = this.getClient(postTestName);
		this.assertResponse(postTestName, Status.CREATED, 4, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);
		this.assertUrlReturns("abstractPolymorphicChild.getAfterPost", "abstractPolymorphicChild", 3);

		var putTestName = "polymorphicOwner.put";
		this.assertEmptyResponse(Status.NO_CONTENT, 5, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner/PolymorphicOwner key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp(putTestName + ".json5")))
		);
		this.assertUrlReturns("abstractPolymorphicChild.getAfterPut", "abstractPolymorphicChild", 3);

		var postInvalidTypesTestName = "polymorphicOwner.postInvalidTypes";
		this.assertResponse(postInvalidTypesTestName, Status.BAD_REQUEST, 0, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postInvalidTypesTestName + ".json5")))
		);

		var putChangedTypeTestName = "polymorphicOwner.putChangedType";
		this.assertResponse(putChangedTypeTestName, Status.BAD_REQUEST, 4, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner/PolymorphicOwner key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp(putChangedTypeTestName + ".json5")))
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 4, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner/PolymorphicOwner key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("polymorphicOwner.putMissingType.json5")))
		);

		var putNewChildMissingTypeTestName = "polymorphicOwner.putNewChildMissingType";
		this.assertResponse(putNewChildMissingTypeTestName, Status.BAD_REQUEST, 4, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner/PolymorphicOwner key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp(putNewChildMissingTypeTestName + ".json5")))
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 4, () ->
			client
				.target("http://localhost:{port}/api/abstractPolymorphicChild/AbstractPolymorphicChild key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("abstractPolymorphicChild.putMissingType.json5")))
		);

		var patchMissingTypeTestName = "abstractPolymorphicChild.patchMissingType";
		this.assertResponse(patchMissingTypeTestName, Status.OK, 3, () ->
			this.getPatchResponse(
				patchMissingTypeTestName,
				"abstractPolymorphicChild/AbstractPolymorphicChild key 1 ☝"
			)
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 4, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner/PolymorphicOwner key 2 ✌")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.delete()
		);
		this.assertUrlReturns("polymorphicOwner.getAfterDelete", "polymorphicOwner", 4);
		this.assertUrlReturns("abstractPolymorphicChild.getAfterDelete", "abstractPolymorphicChild", 3);
	}

	private void selfOwningSubclassNodeWrites()
	{
		var postTestName = "selfOwningSubclassNode.post";
		Client client = this.getClient(postTestName);
		this.assertResponse(postTestName, Status.CREATED, 17, () ->
			client
				.target("http://localhost:{port}/api/selfOwningSubclassNode")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);
		this.assertUrlReturns("abstractSelfOwningNode.getAfterPost", "abstractSelfOwningNode", 2);

		this.assertEmptyResponse(Status.NO_CONTENT, 15, () ->
			client
				.target("http://localhost:{port}/api/selfOwningSubclassNode/posted top key")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.delete()
		);
		this.assertUrlReturns("abstractSelfOwningNode.getAfterDelete", "abstractSelfOwningNode", 2);
		this.assertUrlReturns("selfOwningSubclassNode.getAfterDelete", "selfOwningSubclassNode", 2);
	}

	private void subclassChildOwnerWrites()
	{
		Client client = this.getClient("subclassChildOwner.put");
		this.assertEmptyResponse(Status.NO_CONTENT, 9, () ->
			client
				.target("http://localhost:{port}/api/subclassChildOwner/SubclassChildOwner key 2 ✌")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("subclassChildOwner.put.json5")))
		);
		this.assertUrlReturns("subclassChildOwner.getAfterPut", "subclassChildOwner", 6);
		this.assertUrlReturns("abstractSubclassChild.getAfterPut", "abstractSubclassChild", 4);

		this.assertEmptyResponse(Status.NO_CONTENT, 6, () ->
			client
				.target("http://localhost:{port}/api/subclassChildGrandOwner/SubclassChildGrandOwner key 2 ✌")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("subclassChildGrandOwner.putOwner.json5")))
		);
		this.assertUrlReturns("subclassChildGrandOwner.getAfterPutOwner", "subclassChildGrandOwner", 25);
		this.assertUrlReturns("abstractSubclassChild.getAfterGrandOwnerPutOwner", "abstractSubclassChild", 4);

		this.assertEmptyResponse(Status.NO_CONTENT, 22, () ->
			client
				.target("http://localhost:{port}/api/subclassChildGrandOwner/SubclassChildGrandOwner key 2 ✌")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("subclassChildGrandOwner.putNoOwners.json5")))
		);
		this.assertUrlReturns("subclassChildGrandOwner.getAfterPutNoOwners", "subclassChildGrandOwner", 7);
		this.assertUrlReturns("abstractSubclassChild.getAfterGrandOwnerPutNoOwners", "abstractSubclassChild", 4);

		this.assertEmptyResponse(Status.NO_CONTENT, 6, () ->
			client
				.target("http://localhost:{port}/api/subclassChildOwner/SubclassChildOwner key 2 ✌")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.delete()
		);
		this.assertUrlReturns("subclassChildOwner.getAfterDelete", "subclassChildOwner", 6);
		this.assertUrlReturns("abstractSubclassChild.getAfterDelete", "abstractSubclassChild", 4);

		this.assertEmptyResponse(Status.NO_CONTENT, 12, () ->
			client
				.target("http://localhost:{port}/api/subclassChildGrandOwner/SubclassChildGrandOwner key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.delete()
		);
		this.assertUrlReturns("subclassChildGrandOwner.getAfterDelete", "subclassChildGrandOwner", 2);
		this.assertUrlReturns("abstractSubclassChild.getAfterGrandOwnerDelete", "abstractSubclassChild", 1);

		this.assertEmptyResponse(Status.NO_CONTENT, 6, () ->
			client
				.target("http://localhost:{port}/api/subclassChildGrandOwner/SubclassChildGrandOwner key 2 ✌")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("subclassChildGrandOwner.putOwner.json5")))
		);
		this.assertEmptyResponse(Status.NO_CONTENT, 16, () ->
			client
				.target("http://localhost:{port}/api/subclassChildGrandOwner/SubclassChildGrandOwner key 2 ✌")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.delete()
		);
		this.assertUrlReturns("subclassChildGrandOwner.getAfterDeleteOwners", "subclassChildGrandOwner", 1);
		this.assertUrlReturns("abstractSubclassChild.getAfterGrandOwnerDeleteOwners", "abstractSubclassChild", 1);
	}

	private void abstractInterfaceMemberWrites()
	{
		var postTestName = "abstractInterfaceMember.post";
		Client client = this.getClient(postTestName);
		this.assertResponse(postTestName, Status.CREATED, 0, () ->
			client
				.target("http://localhost:{port}/api/abstractInterfaceMember")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 3, () ->
			client
				.target("http://localhost:{port}/api/abstractInterfaceMember/AbstractInterfaceMember key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("abstractInterfaceMember.put.json5")))
		);
		this.assertUrlReturns("abstractInterfaceMember.getAfterPut", "abstractInterfaceMember", 3);
	}

	private void abstractTypeNameOnlyPost(String testName)
	{
		Client client = this.getClient(testName);
		this.assertResponse(testName, Status.CREATED, 0, () ->
			client
				.target("http://localhost:{port}/api/abstractTypeNameOnly")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(testName + ".json5")))
		);
	}

	private void abstractInterfaceMemberPatch()
	{
		var testName = "abstractInterfaceMember.patch";
		this.assertResponse(testName, Status.OK, 3, () ->
			this.getPatchResponse(testName, "abstractInterfaceMember/AbstractInterfaceMember key 2 ✌")
		);
		this.assertUrlReturns("abstractInterfaceMember.getAfterPatch", "abstractInterfaceMember", 3);
	}

	private void polymorphicOwnerPutsMatchedChildren()
	{
		var postTestName = "polymorphicOwner.postFourChildren";
		Client client = this.getClient(postTestName);
		this.assertResponse(postTestName, Status.CREATED, 4, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);

		this.polymorphicOwnerPut("polymorphicOwner.putTwoChildren", "posted key", 4);
		this.polymorphicOwnerPut("polymorphicOwner.putFourChildren", "four children key", 4);
		this.assertUrlReturns("polymorphicOwner.getAfterPutChildren", "polymorphicOwner", 4);
	}

	private void polymorphicOwnerPut(String testName, String key, int expectedDatabaseCount)
	{
		Client client = this.getClient(testName);
		this.assertEmptyResponse(Status.NO_CONTENT, expectedDatabaseCount, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner/" + key)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp(testName + ".json5")))
		);
	}

	private void polymorphicOwnerPutMissingTypeInvalidValue()
	{
		var testName = "polymorphicOwner.putMissingTypeInvalidValue";
		Client client = this.getClient(testName);
		this.assertResponse(testName, Status.BAD_REQUEST, 4, () ->
			client
				.target("http://localhost:{port}/api/polymorphicOwner/PolymorphicOwner key 1 ☝")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp(testName + ".json5")))
		);
	}

	private void abstractMultiLevelSuperclassWrites()
	{
		var postTestName = "abstractMultiLevelSuperclass.post";
		Client client = this.getClient(postTestName);
		this.assertResponse(postTestName, Status.CREATED, 0, () ->
			client
				.target("http://localhost:{port}/api/abstractMultiLevelSuperclass")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.post(Entity.json(this.slurp(postTestName + ".json5")))
		);

		this.assertEmptyResponse(Status.NO_CONTENT, 3, () ->
			client
				.target(
					"http://localhost:{port}/api/abstractMultiLevelSuperclass/AbstractMultiLevelSuperclass key 1 ☝"
				)
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test-user")
				.put(Entity.json(this.slurp("abstractMultiLevelSuperclass.put.json5")))
		);
		this.assertUrlReturns("abstractMultiLevelSuperclass.getAfterPut", "abstractMultiLevelSuperclass", 3);
	}

	private void patch(String testName, String path, int expectedPatchDatabaseCount, int expectedGetDatabaseCount)
	{
		this.assertEmptyResponse(Status.NO_CONTENT, expectedPatchDatabaseCount, () ->
			this.getPatchResponse(testName, path)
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
		this.assertResponse(testName, Status.OK, expectedPatchDatabaseCount, () ->
			this.getPatchResponse(testName, path)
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
