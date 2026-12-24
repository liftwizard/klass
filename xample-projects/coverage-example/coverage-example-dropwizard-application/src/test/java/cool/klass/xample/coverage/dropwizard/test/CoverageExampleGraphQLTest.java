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
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import cool.klass.reladomo.test.extension.ReladomoDatabaseCountExtension;
import io.dropwizard.testing.ConfigOverride;
import io.liftwizard.junit.extension.match.FileSlurper;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.list.MutableList;
import org.junit.jupiter.api.Test;

class CoverageExampleGraphQLTest
	extends AbstractCoverageTest
{
	@Override
	protected MutableList<ConfigOverride> getConfigOverrides()
	{
		return super.getConfigOverrides().with(ConfigOverride.config("clock.incrementAmount", "1 millisecond"));
	}

	@Test
	void graphqlSmokeTest()
	{
		this.assertGraphQL("graphqlSmokeTest", 10);

		this.assertGraphQL("unownedNaturalOneToManySourcesDescending", 1);
		this.assertUrlReturns(
			"unownedNaturalOneToManySource.getAfterDescendingRead",
			"unownedNaturalOneToManySource",
			2
		);

		this.assertGraphQL("privateMembersSelected", 0);
		this.assertGraphQL("privateMembersInType", 0);
		this.assertGraphQL("privateMembersInFinderInput", 0);
		this.assertGraphQL("privateMembersInCriteria", 0);
		// TODO: Reject an operation string that names a private member; a query can find a private value by filtering on it
		this.assertGraphQL("privatePropertyInOperation", 1);
		this.assertGraphQL("privateEndInOperation", 1);

		this.assertGraphQL("interfaceMemberOnSubclass", 3);
		this.assertGraphQL("interfaceMemberFinder", 2);

		this.assertGraphQL("typeNameOnlyTwoRows", 3);
		this.assertGraphQL("typeNameOnlyFourRows", 3);
	}

	private void assertGraphQL(String testName, int expectedDatabaseCount)
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () -> this.assertGraphQL(testName));
	}

	private void assertGraphQL(String testName)
	{
		Client client = this.getClient(testName);
		String graphqlQuery = FileSlurper.slurp(
			this.getClass().getSimpleName() + "." + testName + ".graphql",
			this.getClass()
		);

		Response response = client
			.target("http://localhost:{port}/graphql")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.post(Entity.json(Maps.mutable.with("query", graphqlQuery)));

		this.assertResponse(testName, Status.OK, response);
	}
}
