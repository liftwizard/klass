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

package cool.klass.model.converter.compiler.token.categorizing.lexer;

import cool.klass.model.converter.compiler.token.categories.KlassToken;
import cool.klass.model.converter.compiler.token.categories.TokenCategory;
import cool.klass.model.meta.grammar.KlassLexer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenFactory;
import org.antlr.v4.runtime.TokenSource;
import org.antlr.v4.runtime.misc.Pair;

public final class KlassTokenFactory
	implements TokenFactory<KlassToken>
{
	private static final TokenCategory[] TOKEN_CATEGORIES_BY_TYPE = buildTokenCategoriesByType();

	@Override
	public KlassToken create(
		Pair<TokenSource, CharStream> source,
		int type,
		String text,
		int channel,
		int start,
		int stop,
		int line,
		int charPositionInLine
	)
	{
		TokenCategory tokenCategory = KlassTokenFactory.getTokenCategory(type, channel);
		var token = new KlassToken(source, type, channel, start, stop, tokenCategory);
		token.setLine(line);
		token.setCharPositionInLine(charPositionInLine);
		token.setText(text);
		return token;
	}

	@Override
	public KlassToken create(int type, String text)
	{
		return this.create(new Pair<>(null, null), type, text, Token.DEFAULT_CHANNEL, 0, 0, 0, -1);
	}

	private static TokenCategory getTokenCategory(int tokenType, int channel)
	{
		if (channel == KlassLexer.COMMENTS_CHANNEL)
		{
			return TokenCategory.BLOCK_COMMENT;
		}
		if (channel == KlassLexer.LINE_COMMENTS_CHANNEL)
		{
			return TokenCategory.LINE_COMMENT;
		}

		if (tokenType == Token.EOF)
		{
			return TokenCategory.END_OF_FILE;
		}

		return TOKEN_CATEGORIES_BY_TYPE[tokenType];
	}

	private static TokenCategory[] buildTokenCategoriesByType()
	{
		int maxTokenType = KlassLexer.VOCABULARY.getMaxTokenType();
		TokenCategory[] result = new TokenCategory[maxTokenType + 1];
		for (var tokenType = 0; tokenType <= maxTokenType; tokenType++)
		{
			String symbolicName = KlassLexer.VOCABULARY.getSymbolicName(tokenType);
			if (symbolicName != null)
			{
				result[tokenType] = KlassTokenFactory.getTokenCategoryBySymbolicName(symbolicName);
			}
		}
		return result;
	}

	private static TokenCategory getTokenCategoryBySymbolicName(String symbolicName)
	{
		return switch (symbolicName)
		{
			case "StringLiteral" -> TokenCategory.STRING_LITERAL;
			case "IntegerLiteral" -> TokenCategory.INTEGER_LITERAL;
			case "BooleanLiteral" -> TokenCategory.BOOLEAN_LITERAL;
			case "CharacterLiteral" -> TokenCategory.CHARACTER_LITERAL;
			case "FloatingPointLiteral" -> TokenCategory.FLOATING_POINT_LITERAL;
			case "PUNCTUATION_LPAREN" -> TokenCategory.PARENTHESIS_LEFT;
			case "PUNCTUATION_RPAREN" -> TokenCategory.PARENTHESIS_RIGHT;
			case "PUNCTUATION_LBRACE" -> TokenCategory.CURLY_LEFT;
			case "PUNCTUATION_RBRACE" -> TokenCategory.CURLY_RIGHT;
			case "PUNCTUATION_LBRACK" -> TokenCategory.SQUARE_BRACKET_LEFT;
			case "PUNCTUATION_RBRACK" -> TokenCategory.SQUARE_BRACKET_RIGHT;
			case "PUNCTUATION_COLON" -> TokenCategory.COLON;
			case "PUNCTUATION_SLASH" -> TokenCategory.SLASH;
			case "PUNCTUATION_QUESTION" -> TokenCategory.QUESTION;
			case "PUNCTUATION_COMMA" -> TokenCategory.COMMA;
			case "PUNCTUATION_DOTDOT" -> TokenCategory.DOTDOT;
			case "PUNCTUATION_DOT" -> TokenCategory.DOT;
			case "PUNCTUATION_SEMI" -> TokenCategory.SEMICOLON;
			case "PUNCTUATION_AMPERSAND" -> TokenCategory.AMPERSAND;
			case "PUNCTUATION_ASTERISK" -> TokenCategory.ASTERISK_LITERAL;
			case "OPERATOR_EQUALS" -> TokenCategory.OPERATOR_EQUALS;
			case "OPERATOR_NOT_EQUALS" -> TokenCategory.OPERATOR_NOT_EQUALS;
			case "OPERATOR_LESS_THAN" -> TokenCategory.OPERATOR_LESS_THAN;
			case "OPERATOR_GREATER_THAN" -> TokenCategory.OPERATOR_GREATER_THAN;
			case "OPERATOR_LESS_THAN_OR_EQUAL" -> TokenCategory.OPERATOR_LESS_THAN_OR_EQUAL;
			case "OPERATOR_GREATER_THAN_OR_EQUAL" -> TokenCategory.OPERATOR_GREATER_THAN_OR_EQUAL;
			case "OPERATOR_AND" -> TokenCategory.OPERATOR_AND;
			case "OPERATOR_OR" -> TokenCategory.OPERATOR_OR;
			case "WHITESPACE" -> TokenCategory.WHITESPACE;
			case "NEWLINE" -> TokenCategory.NEWLINE;
			// Let parser categorize UrlIdentifiers based on context
			case "UrlIdentifier" -> null;
			// Let parser categorize Identifiers based on context
			case "Identifier" -> null;
			default -> null;
		};
	}
}
