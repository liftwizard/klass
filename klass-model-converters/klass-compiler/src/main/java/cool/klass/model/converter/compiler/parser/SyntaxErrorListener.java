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

package cool.klass.model.converter.compiler.parser;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.grammar.KlassLexer;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;

/**
 * Collects the syntax errors that the parser reports for one source file.
 */
public class SyntaxErrorListener
	extends BaseErrorListener
{
	private final MutableList<SyntaxError> syntaxErrors = Lists.mutable.empty();

	@Override
	public void syntaxError(
		Recognizer<?, ?> recognizer,
		Object offendingSymbol,
		int line,
		int charPositionInLine,
		String msg,
		RecognitionException e
	)
	{
		var offendingToken = (Token) offendingSymbol;
		this.syntaxErrors.add(new SyntaxError(offendingToken, SyntaxErrorListener.getMessage(offendingToken, msg)));
	}

	@Nonnull
	private static String getMessage(@Nonnull Token offendingToken, @Nonnull String parserMessage)
	{
		if (offendingToken.getType() == KlassLexer.UNRECOGNIZED)
		{
			// The parser's message lists every token it expected instead, which says nothing about a character that can never be part of one
			return "token recognition error at: '" + offendingToken.getText() + "'";
		}
		return parserMessage;
	}

	/**
	 * {@return the first syntax error, without the later ones that the parser reports while it recovers from the first}
	 */
	// TODO: Report every syntax error that does not follow from an earlier one
	@Nonnull
	public Optional<SyntaxError> getFirstSyntaxError()
	{
		return this.syntaxErrors.getFirstOptional();
	}
}
