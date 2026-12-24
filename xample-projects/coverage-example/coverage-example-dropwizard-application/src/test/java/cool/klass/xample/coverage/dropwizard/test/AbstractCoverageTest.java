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

import javax.annotation.Nonnull;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import cool.klass.reladomo.test.extension.ReladomoDatabaseCountExtension;
import cool.klass.xample.coverage.dropwizard.application.CoverageExampleApplication;
import io.dropwizard.testing.ConfigOverride;
import io.dropwizard.testing.ResourceHelpers;
import io.liftwizard.dropwizard.testing.junit.AbstractDropwizardAppTest;
import io.liftwizard.junit.extension.app.LiftwizardAppExtension;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;

public abstract class AbstractCoverageTest
	extends AbstractDropwizardAppTest
{
	@Nonnull
	@Override
	protected LiftwizardAppExtension<?> getDropwizardAppExtension()
	{
		return new LiftwizardAppExtension<>(
			CoverageExampleApplication.class,
			ResourceHelpers.resourceFilePath("config-test.json5"),
			this.getConfigOverrides().toArray(new ConfigOverride[0])
		);
	}

	protected MutableList<ConfigOverride> getConfigOverrides()
	{
		return Lists.mutable.empty();
	}

	protected void assertUrlReturns(@Nonnull String testName, @Nonnull String url, int expectedDatabaseCount)
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
			this.assertUrlReturns(testName, url)
		);
	}

	protected void assertUrlReturns(@Nonnull String testName, @Nonnull String url)
	{
		Client client = this.getClient(testName);
		Response response = client
			.target("http://localhost:{port}/api/" + url)
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.get();
		this.assertResponse(testName, Status.OK, response);
	}

	protected void assertResponse(
		@Nonnull String testName,
		@Nonnull Status expectedStatus,
		int expectedDatabaseCount,
		@Nonnull Supplier<Response> request
	)
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
			this.assertResponse(testName, expectedStatus, request.get())
		);
	}

	protected void assertEmptyResponse(
		@Nonnull Status expectedStatus,
		int expectedDatabaseCount,
		@Nonnull Supplier<Response> request
	)
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
			this.assertEmptyResponse(expectedStatus, request.get())
		);
	}
}
