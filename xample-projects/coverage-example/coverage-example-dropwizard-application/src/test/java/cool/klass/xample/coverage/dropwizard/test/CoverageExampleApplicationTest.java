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

import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.liftwizard.junit.extension.match.FileSlurper;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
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

	private static final String NATURAL_MANY_TO_MANY_SOURCE_PATH = "naturalManyToManySource/source key 3";

	private static final String SYNTHETIC_MANY_TO_MANY_SOURCE_PATH = "syntheticManyToManySource/1";

	private static final String MANY_TO_MANY_SELF_PATH = "manyToManySelf/ManyToManySelf key 1 ☝";

	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void readsThenWrites()
		throws Exception
	{
		this.swaggerSpecIsServed();
		this.sourceCodeSmokeTest();

		this.assertMetaUrlReturns("metaModel.getPackageableElementByName", "packageableElement/User");
		this.assertMetaUrlReturns("metaModel.getClasses", "class");
		this.assertMetaUrlReturns("metaModel.getClassByName", "class/User");
		this.assertMetaUrlReturns("metaModel.getEnumerations", "enumeration");
		this.assertMetaUrlReturns("metaModel.getEnumerationByName", "enumeration/Multiplicity");
		this.assertMetaUrlReturns("metaModel.getAssociations", "association");
		this.assertMetaUrlReturns(
			"metaModel.getAssociationByName",
			"association/EveryTypeKeyPropertyHasEveryTypeForeignKeyProperty"
		);
		this.assertMetaUrlReturns("metaModel.getClassifierByName", "classifier/User");
		this.assertMetaUrlReturns("metaModel.getInterfaces", "interface");
		this.assertMetaUrlReturns("metaModel.getInterfaceByName", "interface/NamedElement");
		this.assertMetaUrlReturns("metaModel.getProjections", "projection");
		this.assertMetaUrlReturns("metaModel.getProjectionByName", "projection/UserProjection");
		this.assertMetaUrlReturns("metaModel.getServiceGroups", "serviceGroup");
		this.assertMetaUrlReturns("metaModel.getServiceGroupByName", "serviceGroup/UserResource");
		this.metaModelShapesByName();

		this.assertUrlReturns("propertiesOptional.getFirst", "propertiesOptional/1");
		this.assertUrlReturns("propertiesOptional.getSecond", "propertiesOptional/2");
		this.assertUrlReturns("propertiesRequired.getFirst", "propertiesRequired/1");
		this.assertUrlReturns("propertiesRequired.getSecond", "propertiesRequired/2");
		this.assertUrlReturns("everyTypeKeyProperty.get", "everyTypeKeyProperty");
		this.assertUrlReturns("naturalManyToManySource.get", "naturalManyToManySource");
		this.assertUrlReturns("naturalManyToManyTarget.get", "naturalManyToManyTarget");
		this.assertUrlReturns("syntheticManyToManySource.get", "syntheticManyToManySource");
		this.assertUrlReturns("syntheticManyToManyTarget.get", "syntheticManyToManyTarget");
		this.assertUrlReturns("manyToManySelf.get", "manyToManySelf");

		this.propertiesOptionalPutFirst();
		this.propertiesRequiredPutFirst();
		this.everyTypeKeyPropertyPut();
		this.everyTypeKeyPropertyPostWithProjection("postSingleWithProjection", "singleWithProjection");
		this.everyTypeKeyPropertyPostWithoutBody("postMultiple", "multiple");
		this.everyTypeKeyPropertyPostWithProjection("postMultipleWithProjection", "multipleWithProjection");
		this.everyTypeKeyPropertyPostWithoutBody("postSingle", "single");
		this.versionedOwnedSourcePutNullGrandchild();
		this.unownedNaturalOptionalManyToOnePutWithoutTarget();
		this.compositeKeyReferenceSourcePost();
		this.ownedPost("ownedNaturalOneToManySource", "ownedNaturalOneToManySource/source key 1");
		this.ownedPost("ownedSyntheticOneToOneSource", "ownedSyntheticOneToOneSource/3");
		this.assertUrlReturns("propertiesOptional.getLiterals", "propertiesOptional/literals");
		this.assertUrlReturns("filteredSource.get", "filteredSource");
		this.assertUrlReturns(
			"ownedSyntheticOneToOneSource.searchByTargetValue",
			"ownedSyntheticOneToOneSource/search-by-target-value?targetValue=target%20value%201"
		);
		this.assertMetaUrlReturns(
			"metaModel.serviceGroupByName.OwnedSyntheticOneToOneSourceResource",
			"serviceGroup/OwnedSyntheticOneToOneSourceResource"
		);

		this.naturalManyToManySourcePost();
		this.naturalManyToManySourcePut();
		this.naturalManyToManySourcePutWithoutTargets();
		this.naturalManyToManySourcePutNoTargets();
		this.manyToManySelfPutWithManagers();
		this.syntheticManyToManySourcePut();
		this.syntheticManyToManySourcePostNoTargets();
		this.syntheticManyToManySourcePutNoTargets();
		this.syntheticManyToManySourcePatchNoTargets();
		this.syntheticManyToManySourcePatch();
		this.manyToManySelfPut();
		this.manyToManyDelete();
	}

	private void manyToManyDelete()
	{
		// Deleting a non-temporal object that still has links fails on the mapping table's foreign key
		Response naturalResponse = this.delete(
			"naturalManyToManySource.delete",
			"naturalManyToManySource/NaturalManyToManySource key 1 ☝"
		);
		this.assertResponseStatus(naturalResponse, Status.INTERNAL_SERVER_ERROR);
		this.assertUrlReturns("naturalManyToManyTarget.getAfterDelete", "naturalManyToManyTarget");

		Response selfResponse = this.delete("manyToManySelf.delete", "manyToManySelf/ManyToManySelf key 2 ✌");
		this.assertResponseStatus(selfResponse, Status.INTERNAL_SERVER_ERROR);
		this.assertUrlReturns("manyToManySelf.getAfterDelete", "manyToManySelf");

		// Terminating a systemTemporal object succeeds, but its links stay current
		Response syntheticResponse = this.delete("syntheticManyToManySource.delete", "syntheticManyToManySource/2");
		this.assertEmptyResponse(Status.NO_CONTENT, syntheticResponse);
		this.assertUrlReturns("syntheticManyToManyTarget.getAfterDelete", "syntheticManyToManyTarget");
	}

	private Response delete(String testName, String path)
	{
		return this.getClient(testName)
			.target("http://localhost:{port}/api/" + path)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation User userId 1")
			.delete();
	}

	private void naturalManyToManySourcePost()
	{
		var testName = "naturalManyToManySource.post";
		Response response = this.write(testName, "naturalManyToManySource", HttpMethod.POST);
		this.assertResponse(testName, Status.CREATED, response);

		this.assertUrlReturns("naturalManyToManySource.getAfterPost", NATURAL_MANY_TO_MANY_SOURCE_PATH);
	}

	private void naturalManyToManySourcePut()
	{
		// Replaces the link to target 1 with a link to target 2
		Response response = this.write("naturalManyToManySource.put", NATURAL_MANY_TO_MANY_SOURCE_PATH, HttpMethod.PUT);
		this.assertEmptyResponse(Status.NO_CONTENT, response);

		this.assertUrlReturns("naturalManyToManySource.getAfterPut", NATURAL_MANY_TO_MANY_SOURCE_PATH);
		this.assertUrlReturns("naturalManyToManyTarget.getAfterPut", "naturalManyToManyTarget");
	}

	private void naturalManyToManySourcePutWithoutTargets()
	{
		// A replace must say what the links are, so a missing owned array is rejected
		var testName = "naturalManyToManySource.putWithoutTargets";
		Response response = this.write(testName, NATURAL_MANY_TO_MANY_SOURCE_PATH, HttpMethod.PUT);
		this.assertResponse(testName, Status.BAD_REQUEST, response);

		this.assertUrlReturns("naturalManyToManySource.getAfterPutWithoutTargets", NATURAL_MANY_TO_MANY_SOURCE_PATH);
	}

	private void naturalManyToManySourcePutNoTargets()
	{
		// An empty owned array removes every link
		Response response = this.write(
			"naturalManyToManySource.putNoTargets",
			NATURAL_MANY_TO_MANY_SOURCE_PATH,
			HttpMethod.PUT
		);
		this.assertEmptyResponse(Status.NO_CONTENT, response);

		this.assertUrlReturns("naturalManyToManySource.getAfterPutNoTargets", NATURAL_MANY_TO_MANY_SOURCE_PATH);
		this.assertUrlReturns("naturalManyToManyTarget.getAfterPutNoTargets", "naturalManyToManyTarget");
	}

	private void manyToManySelfPutWithManagers()
	{
		// Links are written only through the owned end, so the unowned end is rejected and nothing changes
		var testName = "manyToManySelf.putWithManagers";
		Response response = this.write(testName, MANY_TO_MANY_SELF_PATH, HttpMethod.PUT);
		this.assertResponse(testName, Status.BAD_REQUEST, response);

		this.assertUrlReturns("manyToManySelf.getAfterPutWithManagers", "manyToManySelf");
	}

	private void syntheticManyToManySourcePut()
	{
		// Removes the link to target 1, which bumps the version; the terminated link is hidden from target 1
		Response response = this.write(
			"syntheticManyToManySource.put",
			SYNTHETIC_MANY_TO_MANY_SOURCE_PATH,
			HttpMethod.PUT
		);
		this.assertEmptyResponse(Status.NO_CONTENT, response);

		this.assertUrlReturns("syntheticManyToManySource.getAfterPut", SYNTHETIC_MANY_TO_MANY_SOURCE_PATH);
		this.assertUrlReturns("syntheticManyToManyTarget.getAfterPut", "syntheticManyToManyTarget");
	}

	private void syntheticManyToManySourcePostNoTargets()
	{
		// The owned end is [1..*], so an empty array is rejected
		var testName = "syntheticManyToManySource.postNoTargets";
		Response response = this.write(testName, "syntheticManyToManySource", HttpMethod.POST);
		this.assertResponse(testName, Status.BAD_REQUEST, response);
	}

	private void syntheticManyToManySourcePutNoTargets()
	{
		var testName = "syntheticManyToManySource.putNoTargets";
		Response response = this.write(testName, SYNTHETIC_MANY_TO_MANY_SOURCE_PATH, HttpMethod.PUT);
		this.assertResponse(testName, Status.BAD_REQUEST, response);

		this.assertUrlReturns("syntheticManyToManySource.getAfterPutNoTargets", SYNTHETIC_MANY_TO_MANY_SOURCE_PATH);
	}

	private void syntheticManyToManySourcePatchNoTargets()
	{
		var testName = "syntheticManyToManySource.patchNoTargets";
		Response response = this.write(testName, SYNTHETIC_MANY_TO_MANY_SOURCE_PATH, HttpMethod.PATCH);
		this.assertResponse(testName, Status.BAD_REQUEST, response);

		this.assertUrlReturns("syntheticManyToManySource.getAfterPatchNoTargets", SYNTHETIC_MANY_TO_MANY_SOURCE_PATH);
	}

	private void syntheticManyToManySourcePatch()
	{
		// A patch without the owned array leaves the links unchanged, even though the end is [1..*]
		Response response = this.write(
			"syntheticManyToManySource.patch",
			SYNTHETIC_MANY_TO_MANY_SOURCE_PATH,
			HttpMethod.PATCH
		);
		this.assertEmptyResponse(Status.NO_CONTENT, response);

		this.assertUrlReturns("syntheticManyToManySource.getAfterPatch", SYNTHETIC_MANY_TO_MANY_SOURCE_PATH);
	}

	private void manyToManySelfPut()
	{
		// Removes the link from row 1 to row 2, so row 2 no longer lists row 1 as a manager
		Response response = this.write("manyToManySelf.put", MANY_TO_MANY_SELF_PATH, HttpMethod.PUT);
		this.assertEmptyResponse(Status.NO_CONTENT, response);

		this.assertUrlReturns("manyToManySelf.getAfterPut", "manyToManySelf");
	}

	private Response write(String testName, String path, String method)
	{
		return this.getClient(testName)
			.target("http://localhost:{port}/api/" + path)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation User userId 1")
			.method(method, Entity.json(this.slurp(testName + ".json5")));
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
			.resolveTemplate("topLevelElementName", "User")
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
			"metaModel.projectionByName.VersionedOwnedSourceProjection",
			"projection/VersionedOwnedSourceProjection"
		);
		this.assertMetaUrlReturns(
			"metaModel.serviceGroupByName.PropertiesOptionalResource",
			"serviceGroup/PropertiesOptionalResource"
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

		Response putResponse = this.putPropertiesById(
			client,
			"propertiesOptional",
			this.slurp("propertiesOptional.putFirst.json5")
		);
		this.assertEmptyResponse(Status.NO_CONTENT, putResponse);

		Response getResponse = this.getPropertiesById(client, "propertiesOptional");
		this.assertResponse("propertiesOptional.putFirst2", Status.OK, getResponse);

		// Now PUT with all optional primitives set to null
		Response putNullResponse = this.putPropertiesById(
			client,
			"propertiesOptional",
			this.slurp("propertiesOptional.putFirstNull.json5")
		);
		this.assertEmptyResponse(Status.NO_CONTENT, putNullResponse);

		Response getNullResponse = this.getPropertiesById(client, "propertiesOptional");
		this.assertResponse("propertiesOptional.putFirstNull2", Status.OK, getNullResponse);
	}

	private void propertiesRequiredPutFirst()
	{
		Client client = this.getClient("propertiesRequired.putFirst");

		Response putResponse = this.putPropertiesById(
			client,
			"propertiesRequired",
			this.slurp("propertiesRequired.putFirst.json5")
		);
		this.assertEmptyResponse(Status.NO_CONTENT, putResponse);

		Response getResponse = this.getPropertiesById(client, "propertiesRequired");
		this.assertResponse("propertiesRequired.putFirst2", Status.OK, getResponse);
	}

	private void unownedNaturalOptionalManyToOnePutWithoutTarget()
	{
		Client client = this.getClient("unownedNaturalOptionalManyToOne.putWithoutTarget");

		Response getBeforeResponse = this.getUnownedNaturalOptionalManyToOneSource(client);
		this.assertResponse("unownedNaturalOptionalManyToOne.putWithoutTarget1", Status.OK, getBeforeResponse);

		// Omitting the optional unowned target clears the source's foreign key
		Response putResponse = client
			.target(UNOWNED_NATURAL_OPTIONAL_MANY_TO_ONE_SOURCE_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation User userId 1")
			.put(Entity.json(this.slurp("unownedNaturalOptionalManyToOne.putWithoutTarget.json5")));
		this.assertEmptyResponse(Status.NO_CONTENT, putResponse);

		Response getAfterResponse = this.getUnownedNaturalOptionalManyToOneSource(client);
		this.assertResponse("unownedNaturalOptionalManyToOne.putWithoutTarget2", Status.OK, getAfterResponse);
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

		Response getBeforeResponse = client
			.target(EVERY_TYPE_KEY_PROPERTY_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.get();
		this.assertResponse("everyTypeKeyProperty.put1", Status.OK, getBeforeResponse);

		Response putResponse = client
			.target(EVERY_TYPE_KEY_PROPERTY_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation User userId 1")
			.put(Entity.json(this.slurp("everyTypeKeyProperty.put.json5")));
		this.assertEmptyResponse(Status.NO_CONTENT, putResponse);

		Response getAfterResponse = client
			.target(EVERY_TYPE_KEY_PROPERTY_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.get();
		this.assertResponse("everyTypeKeyProperty.put3", Status.OK, getAfterResponse);
	}

	private void versionedOwnedSourcePutNullGrandchild()
	{
		Client client = this.getClient("versionedOwnedSource.putNullGrandchild");

		Response getBeforeResponse = client
			.target(VERSIONED_OWNED_SOURCE_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.get();
		this.assertResponse("versionedOwnedSource.putNullGrandchild1", Status.OK, getBeforeResponse);

		// The stored item has a grandchild, so an explicit null grandchild deletes it and increments the version
		Response putResponse = client
			.target(VERSIONED_OWNED_SOURCE_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation User userId 1")
			.put(Entity.json(this.slurp("versionedOwnedSource.putNullGrandchild.json5")));
		this.assertEmptyResponse(Status.NO_CONTENT, putResponse);

		Response getAfterResponse = client
			.target(VERSIONED_OWNED_SOURCE_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.get();
		this.assertResponse("versionedOwnedSource.putNullGrandchild3", Status.OK, getAfterResponse);

		// The stored item now has no grandchild, so an explicit null grandchild changes nothing and leaves the version alone
		Response putAgainResponse = client
			.target(VERSIONED_OWNED_SOURCE_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation User userId 1")
			.put(Entity.json(this.slurp("versionedOwnedSource.putNullGrandchildAgain.json5")));
		this.assertEmptyResponse(Status.NO_CONTENT, putAgainResponse);

		Response getAfterAgainResponse = client
			.target(VERSIONED_OWNED_SOURCE_URL)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.get();
		this.assertResponse("versionedOwnedSource.putNullGrandchild5", Status.OK, getAfterAgainResponse);
	}

	private void everyTypeKeyPropertyPostWithProjection(String name, String path)
	{
		String testName = "everyTypeKeyProperty." + name;
		Response response = this.everyTypeKeyPropertyPost(testName, path);
		this.assertResponse(testName, Status.CREATED, response);
	}

	private void everyTypeKeyPropertyPostWithoutBody(String name, String path)
	{
		String testName = "everyTypeKeyProperty." + name;
		Response response = this.everyTypeKeyPropertyPost(testName, path);
		this.assertEmptyResponse(Status.NO_CONTENT, response);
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

	private void ownedPost(String path, String createdPath)
	{
		String testName = path + ".post";
		Response response = this.getClient(testName)
			.target("http://localhost:{port}/api/" + path)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test-user")
			.post(Entity.json(this.slurp(testName + ".json5")));
		this.assertResponse(testName, Status.CREATED, response);

		this.assertUrlReturns(path + ".getAfterPost", createdPath);
	}

	private String slurp(String suffix)
	{
		return FileSlurper.slurp(this.getClass().getSimpleName() + '.' + suffix, this.getClass());
	}
}
