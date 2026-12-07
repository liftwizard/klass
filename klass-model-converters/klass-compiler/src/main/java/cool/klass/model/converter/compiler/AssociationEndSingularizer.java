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

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import javax.annotation.Nonnull;

import org.atteo.evo.inflector.English;

/**
 * Infers the singular of a to-many association end name, like {@code question} for {@code questions}.
 * The singular only names the foreign key columns of a many-to-many mapping table, which appear in the database schema and never in the REST API, so a heuristic is enough.
 * {@link English#setMode} must never be called, because it changes the static instance that the GraphQL generators share, so this class uses its own instances.
 */
public final class AssociationEndSingularizer
{
	private static final English ANGLICIZED = new English(English.MODE.ENGLISH_ANGLICIZED);
	private static final English CLASSICAL = new English(English.MODE.ENGLISH_CLASSICAL);

	/**
	 * Plurals that the suffix rules get wrong.
	 * Evo-inflector pluralizes 'person' as 'persons', and the '-ies' rule would turn 'movies' into 'movy'.
	 */
	private static final Map<String, String> IRREGULAR_SINGULARS = Map.ofEntries(
		Map.entry("people", "person"),
		Map.entry("children", "child"),
		Map.entry("men", "man"),
		Map.entry("women", "woman"),
		Map.entry("movies", "movie"),
		Map.entry("cookies", "cookie"),
		Map.entry("pies", "pie"),
		Map.entry("ties", "tie"),
		Map.entry("zombies", "zombie"),
		Map.entry("selfies", "selfie"),
		Map.entry("rookies", "rookie")
	);

	private AssociationEndSingularizer()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	/**
	 * Returns the singular of the end name, or empty when the end name does not look like a plural.
	 * Only the last camelCase word is singularized, so {@code answerVotes} becomes {@code answerVote}.
	 */
	@Nonnull
	public static Optional<String> singularize(@Nonnull String endName, @Nonnull String typeName)
	{
		int lastWordIndex = AssociationEndSingularizer.getLastWordIndex(endName);
		String prefix = endName.substring(0, lastWordIndex);
		String lastWord = endName.substring(lastWordIndex).toLowerCase(Locale.ROOT);
		String typeWord = typeName
			.substring(AssociationEndSingularizer.getLastWordIndex(typeName))
			.toLowerCase(Locale.ROOT);

		return AssociationEndSingularizer.singularizeWord(lastWord, typeWord).map((singular) ->
			prefix.isEmpty() ? singular : prefix + Character.toUpperCase(singular.charAt(0)) + singular.substring(1)
		);
	}

	private static int getLastWordIndex(@Nonnull String name)
	{
		for (int index = name.length() - 1; index > 0; index--)
		{
			if (Character.isUpperCase(name.charAt(index)))
			{
				return index;
			}
		}
		return 0;
	}

	@Nonnull
	private static Optional<String> singularizeWord(@Nonnull String word, @Nonnull String typeWord)
	{
		if (ANGLICIZED.getPlural(typeWord).equals(word) || CLASSICAL.getPlural(typeWord).equals(word))
		{
			return Optional.of(typeWord);
		}

		String irregularSingular = IRREGULAR_SINGULARS.get(word);
		if (irregularSingular != null)
		{
			return Optional.of(irregularSingular);
		}

		if (word.endsWith("ies"))
		{
			return Optional.of(word.substring(0, word.length() - "ies".length()) + "y");
		}
		if (word.endsWith("sses"))
		{
			return Optional.of(word.substring(0, word.length() - "es".length()));
		}
		if (word.endsWith("xes") || word.endsWith("ches") || word.endsWith("shes"))
		{
			return Optional.of(word.substring(0, word.length() - "es".length()));
		}
		if (word.endsWith("ss") || word.endsWith("us") || word.endsWith("is"))
		{
			return Optional.empty();
		}
		if (word.endsWith("s") && word.length() > "s".length())
		{
			return Optional.of(word.substring(0, word.length() - "s".length()));
		}
		return Optional.empty();
	}
}
