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

package cool.klass.model.converter.compiler;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AssociationEndSingularizerTest
{
	@Test
	void singularize()
	{
		Map<String, Optional<String>> expected = new LinkedHashMap<>();
		expected.put("questions/Question", Optional.of("question"));
		expected.put("tags/Tag", Optional.of("tag"));
		expected.put("answerVotes/AnswerVote", Optional.of("answerVote"));
		expected.put("labeledQuestions/Question", Optional.of("labeledQuestion"));
		expected.put("persons/Person", Optional.of("person"));
		expected.put("people/Person", Optional.of("person"));
		expected.put("people/Club", Optional.of("person"));
		expected.put("children/Child", Optional.of("child"));
		expected.put("indices/Index", Optional.of("index"));
		expected.put("indexes/Index", Optional.of("index"));
		expected.put("criteria/Criterion", Optional.of("criterion"));
		expected.put("data/Datum", Optional.of("datum"));
		expected.put("categories/Category", Optional.of("category"));
		expected.put("statuses/Status", Optional.of("status"));
		expected.put("analyses/Analysis", Optional.of("analysis"));
		expected.put("series/Series", Optional.of("series"));
		expected.put("managers/Employee", Optional.of("manager"));
		expected.put("reports/Employee", Optional.of("report"));
		expected.put("systems/Gauge", Optional.of("system"));
		expected.put("stories/Article", Optional.of("story"));
		expected.put("movies/Film", Optional.of("movie"));
		expected.put("boxes/Container", Optional.of("box"));
		expected.put("matches/Game", Optional.of("match"));
		expected.put("wishes/Item", Optional.of("wish"));
		expected.put("addresses/Place", Optional.of("address"));
		expected.put("ingredientCollection/Ingredient", Optional.empty());
		expected.put("focus/Topic", Optional.empty());
		expected.put("analysis/Topic", Optional.empty());
		expected.put("class/Topic", Optional.empty());
		expected.put("itemS/Topic", Optional.empty());

		Map<String, Optional<String>> actual = new LinkedHashMap<>();
		for (String key : expected.keySet())
		{
			List<String> names = List.of(key.split("/"));
			actual.put(key, AssociationEndSingularizer.singularize(names.getFirst(), names.get(1)));
		}

		assertThat(actual).isEqualTo(expected);
	}
}
