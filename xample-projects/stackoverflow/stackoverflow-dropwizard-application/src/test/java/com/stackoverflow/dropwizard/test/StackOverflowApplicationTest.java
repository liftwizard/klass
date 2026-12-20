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
		this.get_aggregates();
	}

	private void get_aggregates()
	{
		Client client = this.getClient("get_aggregates");

		// Question 2 gets the most votes and the highest scores, and question 3 gets none, so no aggregate order is an id order
		this.postAggregateData(client, "manual/question/", "create_data", "test user 1", "get_aggregates_question");
		this.postAggregateData(client, "vote", "get_aggregates_vote", "test user 1", "get_aggregates_vote_1");
		this.postAggregateData(client, "vote", "get_aggregates_vote", "test user 2", "get_aggregates_vote_2");
		this.postAggregateAnswer(client, "get_aggregates_answer_1");
		this.postAggregateAnswer(client, "get_aggregates_answer_2");
		this.postAggregateAnswer(client, "get_aggregates_answer_3");

		this.assertAggregates(client, "questionsByVotes?minimumVotes=1", "get_aggregates_by_votes");
		this.assertAggregates(client, "questionsByLastVote", "get_aggregates_by_last_vote");
		this.assertAggregates(
			client,
			"questionsByTotalAnswerScore?minimumTotalAnswerScore=0",
			"get_aggregates_by_total_answer_score"
		);
		this.assertAggregates(
			client,
			"questionsByAverageAnswerScore?minimumAverageAnswerScore=1.0",
			"get_aggregates_by_average_answer_score"
		);
		this.assertAggregates(client, "questionsWithoutAnswers", "get_aggregates_without_answers");
		// Question 1 was edited before it got its vote and its answers, so its first version had none
		this.assertAggregates(client, "questionVersionsWithVotes/1", "get_aggregates_of_versions");
	}

	private void postAggregateData(Client client, String path, String inputName, String user, String testName)
	{
		Response response = this.postAs(client, path, inputName, user);

		this.assertResponse(testName, Status.CREATED, response);
	}

	private void postAggregateAnswer(Client client, String inputName)
	{
		Response response = this.postAs(client, "answer", inputName, "test user 1");

		this.assertEmptyResponse(Status.NO_CONTENT, response);
	}

	private Response postAs(Client client, String path, String inputName, String user)
	{
		String json = FileSlurper.slurp(this.getClass().getSimpleName() + "." + inputName + ".json5", this.getClass());

		return client
			.target("http://localhost:" + this.appExtension.getLocalPort() + "/api/" + path)
			.request()
			.header("Authorization", "Impersonation " + user)
			.post(Entity.json(json));
	}

	private void assertAggregates(Client client, String pathAndQuery, String testName)
	{
		Response response = client
			.target("http://localhost:" + this.appExtension.getLocalPort() + "/api/" + pathAndQuery)
			.request()
			.get();

		this.assertResponse(testName, Status.OK, response);
	}

	private void post_vote()
	{
		Client client = this.getClient("post_vote");

		String json = FileSlurper.slurp(this.getClass().getSimpleName() + ".post_vote.json5", this.getClass());

		Response response = client
			.target("http://localhost:{port}/api/vote")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test user 1")
			.post(Entity.json(json));

		this.assertResponse("post_vote", Status.CREATED, response);
	}

	private void post_answer()
	{
		Client client = this.getClient("post_answer");

		String json = FileSlurper.slurp(this.getClass().getSimpleName() + ".post_answer.json5", this.getClass());

		Response postResponse = client
			.target("http://localhost:{port}/api/answer")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test user 1")
			.post(Entity.json(json));

		this.assertEmptyResponse(Status.NO_CONTENT, postResponse);

		// Verify the answer was created by fetching answers for question 1
		Response getResponse = client
			.target("http://localhost:{port}/api/question/{questionId}/answers")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("questionId", 1)
			.request()
			.get();

		this.assertResponse("post_answer_get", Status.OK, getResponse);
	}

	// The unowned answers array lists a changed answer before an unchanged one; the question's version must still bump
	private void put_answers_outside_projection()
	{
		Client client = this.getClient("put_answers_outside_projection");

		String answerJson = FileSlurper.slurp(this.getClass().getSimpleName() + ".post_answer.json5", this.getClass());

		Response postResponse = client
			.target("http://localhost:{port}/api/answer")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test user 1")
			.post(Entity.json(answerJson));

		this.assertEmptyResponse(Status.NO_CONTENT, postResponse);

		String putJson = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".put_answers_outside_projection.json5",
			this.getClass()
		);

		Response putResponse = client
			.target("http://localhost:{port}/api/manual/question/{id}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("id", 1)
			.queryParam("version", "3")
			.request()
			.header("Authorization", "Impersonation test user 1")
			.put(Entity.json(putJson));

		this.assertResponse("put_answers_outside_projection", Status.OK, putResponse);
	}

	private void put_new_answer_outside_projection()
	{
		Client client = this.getClient("put_new_answer_outside_projection");

		String putJson = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".put_new_answer_outside_projection.json5",
			this.getClass()
		);

		Response putResponse = client
			.target("http://localhost:{port}/api/manual/question/{id}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("id", 1)
			.queryParam("version", "4")
			.request()
			.header("Authorization", "Impersonation test user 1")
			.put(Entity.json(putJson));

		this.assertResponse("put_new_answer_outside_projection", Status.BAD_REQUEST, putResponse);
	}

	private void get_smoke_test()
	{
		Client client = this.getClient("get_smoke_test");

		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_get_smoke_test");
	}

	protected void assertQuestion1Unchanged(@Nonnull Client client, String testName)
	{
		Response response = client
			.target("http://localhost:{port}/api/manual/question/{id}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("id", 1)
			.request()
			.get();

		this.assertResponse(testName, Status.OK, response);
	}

	private void post_invalid_data()
	{
		Client client = this.getClient("post_invalid_data");

		String invalidJson = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".invalid_data.json5",
			this.getClass()
		);

		Response response = client
			.target("http://localhost:{port}/api/manual/question/")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test user 1")
			.post(Entity.json(invalidJson));

		this.assertResponse("post_invalid_data", Status.BAD_REQUEST, response);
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

			Response postResponse = client
				.target("http://localhost:{port}/api/manual/question/")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.header("Authorization", "Impersonation test user 1")
				.post(Entity.json(validJson));

			this.assertResponse("post_valid_data", Status.CREATED, postResponse);
			assertThat(postResponse.getLocation().getPath()).isEqualTo("/api/manual/question/2");
		}
		// </editor-fold>

		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_post_valid_data");

		// <editor-fold desc="GET id: 2, status: ok">
		{
			Response getResponse = client
				.target("http://localhost:{port}/api/manual/question/{id}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 2)
				.request()
				.get();

			this.assertResponse("post_valid_data_get", Status.OK, getResponse);
		}
		// </editor-fold>
	}

	private void put_invalid_id()
	{
		Client client = this.getClient("put_invalid_id");

		String json = FileSlurper.slurp(this.getClass().getSimpleName() + ".invalid_id_data.json5", this.getClass());

		Response response = client
			.target("http://localhost:{port}/api/manual/question/{id}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("id", 1)
			.queryParam("version", "2")
			.request()
			.header("Authorization", "Impersonation test user 1")
			.put(Entity.json(json));

		this.assertResponse("put_invalid_id", Status.BAD_REQUEST, response);
		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_put_invalid_id");
	}

	private void put_conflict()
	{
		Client client = this.getClient("put_conflict");

		String validJson = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".valid_versioned_put_data.json5",
			this.getClass()
		);

		Response response = client
			.target("http://localhost:{port}/api/manual/question/{id}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("id", 1)
			.queryParam("version", "1")
			.request()
			.header("Authorization", "Impersonation test user 1")
			.put(Entity.json(validJson));

		this.assertResponse("put_conflict", Status.CONFLICT, response);

		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_put_conflict");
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

			Response putResponse = client
				.target("http://localhost:{port}/api/manual/question/{id}")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.resolveTemplate("id", 1)
				.queryParam("version", "2")
				.request()
				.header("Authorization", "Impersonation test user 1")
				.put(Entity.json(validJson));

			this.assertResponse("put", Status.OK, putResponse);
		}
		// </editor-fold>

		Response getResponse = client
			.target("http://localhost:{port}/api/manual/question/{id}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("id", 1)
			.request()
			.get();

		this.assertResponse("put2", Status.OK, getResponse);
		// TODO: PUT with owned children, with all four cases of unchanged, created, updated, deleted
	}

	private void put_unchanged()
	{
		Client client = this.getClient("put_unchanged");

		String jsonName = this.getClass().getSimpleName() + ".put_unchanged.json5";
		String json = FileSlurper.slurp(jsonName, this.getClass());

		Response response = client
			.target("http://localhost:{port}/api/manual/question/{id}")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.resolveTemplate("id", 1)
			.queryParam("version", "2")
			.request()
			.header("Authorization", "Impersonation test user 1")
			.put(Entity.json(json));

		this.assertResponse("put_unchanged", Status.OK, response);

		this.assertQuestion1Unchanged(client, "assertQuestion1Unchanged_put_unchanged");
	}

	private void restSet()
	{
		Client client = this.getClient("restSet");

		{
			Response setResponse = client
				.target("http://localhost:{port}/api/manual/set")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get();

			this.assertResponse("restSet", Status.OK, setResponse);
		}

		{
			Response mapResponse = client
				.target("http://localhost:{port}/api/manual/map")
				.resolveTemplate("port", this.appExtension.getLocalPort())
				.request()
				.get();

			this.assertResponse("restMap", Status.OK, mapResponse);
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

		Response response = client
			.target("http://localhost:{port}/api/manual/question/")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test user 1")
			.post(Entity.json(json));

		this.assertResponse("post_duplicate_tags", Status.BAD_REQUEST, response);
	}

	private void post_generated_duplicate_tags()
	{
		Client client = this.getClient("post_generated_duplicate_tags");

		String json = FileSlurper.slurp(
			this.getClass().getSimpleName() + ".post_duplicate_tags.json5",
			this.getClass()
		);

		Response response = client
			.target("http://localhost:{port}/api/question")
			.resolveTemplate("port", this.appExtension.getLocalPort())
			.request()
			.header("Authorization", "Impersonation test user 1")
			.post(Entity.json(json));

		this.assertResponse("post_generated_duplicate_tags", Status.BAD_REQUEST, response);
	}
}
