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

package com.stackoverflow.dropwizard.test;

import javax.annotation.Nonnull;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import cool.klass.reladomo.test.extension.ReladomoDatabaseCountExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import io.liftwizard.reladomo.test.extension.ReladomoTestFile;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StackOverflowApplicationTest
	extends AbstractStackOverflowApplicationTest
{
	@Test
	@ReladomoTestFile("test-data/existing-question.txt")
	void readsThenWrites()
	{
		this.get_smoke_test();
		this.restSet();
		this.post_invalid_data();
		this.put_invalid_id();
		this.put_conflict();
		this.put_unchanged();
		this.post_valid_data();
		this.put();
		this.post_vote();
		this.post_answer();
		this.put_answers_outside_projection();
		this.put_new_answer_outside_projection();
		this.post_duplicate_tags();
		this.post_generated_duplicate_tags();
		this.get_votes_by_direction();
	}

	private void post_vote()
	{
		Client client = this.getClient("post_vote");

		String json = FileSlurper.slurp(this.getClass().getSimpleName() + ".post_vote.json5", this.getClass());

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response response = client
				.target("http://localhost:{port}/api/vote")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test user 1")
				.post(Entity.json(json));

			this.assertResponse("post_vote", Status.CREATED, response);
		});
	}

	private void post_answer()
	{
		Client client = this.getClient("post_answer");

		String json = FileSlurper.slurp(this.getClass().getSimpleName() + ".post_answer.json5", this.getClass());

		ReladomoDatabaseCountExtension.assertDatabaseCount(4, () ->
		{
			Response postResponse = client
				.target("http://localhost:{port}/api/answer")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test user 1")
				.post(Entity.json(json));

			this.assertEmptyResponse(Status.NO_CONTENT, postResponse);
		});

		// Verify the answer was created by fetching answers for question 1
		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response getResponse = client
				.target("http://localhost:{port}/api/question/{questionId}/answers")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("questionId", 1)
				.request()
				.get();

			this.assertResponse("post_answer_get", Status.OK, getResponse);
		});
	}

	// The unowned answers array lists a changed answer before an unchanged one; the question's version must still bump
	private void put_answers_outside_projection()
	{
		Client client = this.getClient("put_answers_outside_projection");

		String answerJson = FileSlurper.slurp(this.getClass().getSimpleName() + ".post_answer.json5", this.getClass());

		ReladomoDatabaseCountExtension.assertDatabaseCount(3, () ->
		{
			Response postResponse = client
				.target("http://localhost:{port}/api/answer")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test user 1")
				.post(Entity.json(answerJson));

			this.assertEmptyResponse(Status.NO_CONTENT, postResponse);
		});

		String putJson = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".put_answers_outside_projection.json5",
			this.getClass()
		);

		ReladomoDatabaseCountExtension.assertDatabaseCount(15, () ->
		{
			Response putResponse = client
				.target("http://localhost:{port}/api/manual/question/{id}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 1)
				.queryParam("version", "3")
				.request()
				.header("Authorization", "Impersonation test user 1")
				.put(Entity.json(putJson));

			this.assertResponse("put_answers_outside_projection", Status.OK, putResponse);
		});
	}

	private void put_new_answer_outside_projection()
	{
		Client client = this.getClient("put_new_answer_outside_projection");

		String putJson = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".put_new_answer_outside_projection.json5",
			this.getClass()
		);

		ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
		{
			Response putResponse = client
				.target("http://localhost:{port}/api/manual/question/{id}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 1)
				.queryParam("version", "4")
				.request()
				.header("Authorization", "Impersonation test user 1")
				.put(Entity.json(putJson));

			this.assertResponse("put_new_answer_outside_projection", Status.BAD_REQUEST, putResponse);
		});
	}

	private void get_smoke_test()
	{
		Client client = this.getClient("get_smoke_test");

		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_get_smoke_test", 6);
	}

	protected void assertQuestion1Unchanged(@Nonnull Client client, String testName, int expectedDatabaseCount)
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
		{
			Response response = client
				.target("http://localhost:{port}/api/manual/question/{id}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 1)
				.request()
				.get();

			this.assertResponse(testName, Status.OK, response);
		});
	}

	private void post_invalid_data()
	{
		Client client = this.getClient("post_invalid_data");

		String invalidJson = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".invalid_data.json5",
			this.getClass()
		);

		ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
		{
			Response response = client
				.target("http://localhost:{port}/api/manual/question/")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test user 1")
				.post(Entity.json(invalidJson));

			this.assertResponse("post_invalid_data", Status.BAD_REQUEST, response);
		});
	}

	private void post_valid_data()
	{
		Client client = this.getClient("post_valid_data");

		// <editor-fold desc="POST valid json, status: CREATED">
		{
			String validJson = FileSlurper.slurp(
				this.getClass().getSimpleName() + ".create_data.json5",
				this.getClass()
			);

			ReladomoDatabaseCountExtension.assertDatabaseCount(11, () ->
			{
				Response postResponse = client
					.target("http://localhost:{port}/api/manual/question/")
					.resolveTemplate("port", this.appExtension.getLocalPort())
					.request()
					.header("Authorization", "Impersonation test user 1")
					.post(Entity.json(validJson));

				this.assertResponse("post_valid_data", Status.CREATED, postResponse);
				assertThat(postResponse.getLocation().getPath()).isEqualTo("/api/manual/question/2");
			});
		}
		// </editor-fold>

		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_post_valid_data", 6);

		// <editor-fold desc="GET id: 2, status: ok">
		{
			ReladomoDatabaseCountExtension.assertDatabaseCount(6, () ->
			{
				Response getResponse = client
					.target("http://localhost:{port}/api/manual/question/{id}")
					.resolveTemplate("port", this.appExtension.getLocalPort())
					.resolveTemplate("id", 2)
					.request()
					.get();

				this.assertResponse("post_valid_data_get", Status.OK, getResponse);
			});
		}
		// </editor-fold>
	}

	private void put_invalid_id()
	{
		Client client = this.getClient("put_invalid_id");

		String json = FileSlurper.slurp(this.getClass().getSimpleName() + ".invalid_id_data.json5", this.getClass());

		ReladomoDatabaseCountExtension.assertDatabaseCount(6, () ->
		{
			Response response = client
				.target("http://localhost:{port}/api/manual/question/{id}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 1)
				.queryParam("version", "2")
				.request()
				.header("Authorization", "Impersonation test user 1")
				.put(Entity.json(json));

			this.assertResponse("put_invalid_id", Status.BAD_REQUEST, response);
		});
		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_put_invalid_id", 6);
	}

	private void put_conflict()
	{
		Client client = this.getClient("put_conflict");

		String validJson = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".valid_versioned_put_data.json5",
			this.getClass()
		);

		ReladomoDatabaseCountExtension.assertDatabaseCount(4, () ->
		{
			Response response = client
				.target("http://localhost:{port}/api/manual/question/{id}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 1)
				.queryParam("version", "1")
				.request()
				.header("Authorization", "Impersonation test user 1")
				.put(Entity.json(validJson));

			this.assertResponse("put_conflict", Status.CONFLICT, response);
		});

		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_put_conflict", 6);
	}

	private void put()
	{
		Client client = this.getClient("put");

		// <editor-fold desc="PUT id: 1, version: 2, status: OK">
		{
			String validJson = FileSlurper.slurp(
				this.getClass().getSimpleName() + ".valid_versioned_put_data.json5",
				this.getClass()
			);

			ReladomoDatabaseCountExtension.assertDatabaseCount(15, () ->
			{
				Response putResponse = client
					.target("http://localhost:{port}/api/manual/question/{id}")
					.resolveTemplate("port", this.appExtension.getLocalPort())
					.resolveTemplate("id", 1)
					.queryParam("version", "2")
					.request()
					.header("Authorization", "Impersonation test user 1")
					.put(Entity.json(validJson));

				this.assertResponse("put", Status.OK, putResponse);
			});
		}
		// </editor-fold>

		ReladomoDatabaseCountExtension.assertDatabaseCount(6, () ->
		{
			Response getResponse = client
				.target("http://localhost:{port}/api/manual/question/{id}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 1)
				.request()
				.get();

			this.assertResponse("put2", Status.OK, getResponse);
		});
		// TODO: PUT with owned children, with all four cases of unchanged, created, updated, deleted
	}

	private void put_unchanged()
	{
		Client client = this.getClient("put_unchanged");

		String jsonName = this.getClass().getSimpleName() + ".put_unchanged.json5";
		String json = FileSlurper.slurp(jsonName, this.getClass());

		ReladomoDatabaseCountExtension.assertDatabaseCount(11, () ->
		{
			Response response = client
				.target("http://localhost:{port}/api/manual/question/{id}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 1)
				.queryParam("version", "2")
				.request()
				.header("Authorization", "Impersonation test user 1")
				.put(Entity.json(json));

			this.assertResponse("put_unchanged", Status.OK, response);
		});

		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_put_unchanged", 6);
	}

	private void restSet()
	{
		Client client = this.getClient("restSet");

		{
			ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
			{
				Response setResponse = client
					.target("http://localhost:{port}/api/manual/set")
					.resolveTemplate("port", this.appExtension.getLocalPort())
					.request()
					.get();

				this.assertResponse("restSet", Status.OK, setResponse);
			});
		}

		{
			ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
			{
				Response mapResponse = client
					.target("http://localhost:{port}/api/manual/map")
					.resolveTemplate("port", this.appExtension.getLocalPort())
					.request()
					.get();

				this.assertResponse("restMap", Status.OK, mapResponse);
			});
		}
	}

	// TODO: Should PUT return the version number as an indicator that something changed? Or some other HTTP code?

	// Each tag mapping's key is the name inside its nested tag, so the second mapping is a duplicate even though its tag also carries a description
	private void post_duplicate_tags()
	{
		Client client = this.getClient("post_duplicate_tags");

		String json = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".post_duplicate_tags.json5",
			this.getClass()
		);

		ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
		{
			Response response = client
				.target("http://localhost:{port}/api/manual/question/")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test user 1")
				.post(Entity.json(json));

			this.assertResponse("post_duplicate_tags", Status.BAD_REQUEST, response);
		});
	}

	private void post_generated_duplicate_tags()
	{
		Client client = this.getClient("post_generated_duplicate_tags");

		String json = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".post_duplicate_tags.json5",
			this.getClass()
		);

		ReladomoDatabaseCountExtension.assertDatabaseCount(0, () ->
		{
			Response response = client
				.target("http://localhost:{port}/api/question")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test user 1")
				.post(Entity.json(json));

			this.assertResponse("post_generated_duplicate_tags", Status.BAD_REQUEST, response);
		});
	}

	// Runs last so that the earlier responses keep their timestamps
	private void get_votes_by_direction()
	{
		Client client = this.getClient("get_votes_by_direction");

		this.assertVotes(client, "upVotes", "get_up_votes", 2);
		this.assertVotes(client, "downVotes", "get_down_votes", 1);
		this.assertVotes(client, "upOrDownVotes", "get_up_or_down_votes", 2);
	}

	private void assertVotes(@Nonnull Client client, String direction, String testName, int expectedDatabaseCount)
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
		{
			Response response = client
				.target("http://localhost:{port}/api/question/{id}/{direction}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 1)
				.resolveTemplate("direction", direction)
				.request()
				.get();

			this.assertResponse(testName, Status.OK, response);
		});
	}
}
