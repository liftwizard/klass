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

package cool.klass.model.meta.domain.api.value.literal;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.value.ExpressionValueVisitor;

public interface StringLiteralValue
	extends LiteralValue
{
	/**
	 * Returns the string that the literal stands for, with its escape sequences already replaced.
	 */
	@Nonnull
	String getValue();

	/**
	 * Returns the value as a string literal between double quotes.
	 * It uses only the escape sequences that both Java and Reladomo's relationship grammar accept, so it never writes a unicode escape.
	 */
	@Nonnull
	default String getQuotedValue()
	{
		String value = this.getValue();
		var result = new StringBuilder(value.length() + 2);
		result.append('"');
		for (var i = 0; i < value.length(); i++)
		{
			char character = value.charAt(i);
			switch (character)
			{
				case '"' -> result.append("\\\"");
				case '\\' -> result.append("\\\\");
				case '\n' -> result.append("\\n");
				case '\r' -> result.append("\\r");
				case '\t' -> result.append("\\t");
				case '\b' -> result.append("\\b");
				case '\f' -> result.append("\\f");
				default ->
				{
					if (Character.isISOControl(character) && character <= 0xFF)
					{
						result.append("\\%03o".formatted((int) character));
					}
					else
					{
						result.append(character);
					}
				}
			}
		}
		result.append('"');
		return result.toString();
	}

	@Override
	default void visit(@Nonnull ExpressionValueVisitor visitor)
	{
		visitor.visitStringLiteral(this);
	}
}
