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

package cool.klass.serialization.jackson.response;

import java.lang.reflect.Proxy;
import java.sql.Timestamp;
import java.time.Instant;

import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.projection.Projection;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The surefire configuration runs this test in Asia/Kolkata, so a timestamp printed in the default zone differs from UTC.
 */
class KlassResponseBuilderTest
{
	private static final Class<?>[] PROJECTION_INTERFACES =
	{
		Projection.class,
	};

	private static final Projection PROJECTION = (Projection) Proxy.newProxyInstance(
		Projection.class.getClassLoader(),
		PROJECTION_INTERFACES,
		(proxy, method, args) -> "QuestionReadProjection"
	);

	private static final Class<?>[] KLASS_INTERFACES =
	{
		Klass.class,
	};

	private static final Klass KLASS = (Klass) Proxy.newProxyInstance(
		Klass.class.getClassLoader(),
		KLASS_INTERFACES,
		(proxy, method, args) -> "Question"
	);

	@Test
	void criteriaTimestampsAreUtc()
	{
		Instant transactionTimestamp = Instant.parse("9999-12-01T23:59:00Z");
		Instant createdOn = Instant.parse("2000-01-01T00:00:00.120Z");

		// Reladomo's Operation.toString() prints a timestamp parameter as java.sql.Timestamp.toString() in double quotes, which uses the JVM's default time zone.
		String criteria =
			"Question.system = \"" +
			Timestamp.from(transactionTimestamp) +
			"\" & Question.createdOn >= \"" +
			Timestamp.from(createdOn) +
			"\" & Question.id = 1";

		KlassResponse response = new KlassResponseBuilder(
			null,
			KLASS,
			PROJECTION,
			Multiplicity.ONE_TO_ONE,
			transactionTimestamp
		)
			.setCriteria(criteria)
			.build();

		assertThat(response).hasToString(
			"{\"_metadata\":{" +
				"\"criteria\":Question.system = \"9999-12-01 23:59:00.0\" & Question.createdOn >= \"2000-01-01 00:00:00.12\" & Question.id = 1," +
				"\"orderBy\":null,\"multiplicity\":1..1,\"projection\":QuestionReadProjection," +
				"\"transactionTimestamp\":9999-12-01T23:59:00Z,\"pagination\":null,\"principal\":null}," +
				"\"_data\":null}"
		);
	}
}
