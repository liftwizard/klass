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

package cool.klass.model.converter.compiler.state.store;

import java.util.Locale;

import javax.annotation.Nonnull;

import org.atteo.evo.inflector.English;

final class AssociationEndSingularizer
{
	private static final English ANGLICIZED = new English(English.MODE.ENGLISH_ANGLICIZED);
	private static final English CLASSICAL = new English(English.MODE.ENGLISH_CLASSICAL);

	private AssociationEndSingularizer()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	static String singularize(@Nonnull String endName, @Nonnull String typeName)
	{
		int lastWordIndex = AssociationEndSingularizer.getLastWordIndex(endName);
		String lastWord = endName.substring(lastWordIndex).toLowerCase(Locale.ROOT);
		String typeWord = typeName.substring(AssociationEndSingularizer.getLastWordIndex(typeName));
		String lowerCaseTypeWord = typeWord.toLowerCase(Locale.ROOT);
		boolean isPluralOfType =
			ANGLICIZED.getPlural(lowerCaseTypeWord).equals(lastWord) ||
			CLASSICAL.getPlural(lowerCaseTypeWord).equals(lastWord);
		if (!isPluralOfType)
		{
			return endName;
		}
		return endName.substring(0, lastWordIndex) + (lastWordIndex == 0 ? lowerCaseTypeWord : typeWord);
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
}
