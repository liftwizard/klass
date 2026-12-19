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

package cool.klass.model.converter.compiler.annotation;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.meta.grammar.KlassLexer;
import org.antlr.v4.runtime.BufferedTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

/**
 * Stands in for the element that a syntax error is in, because a source file with a syntax error has no elements.
 * Its context is the line of the offending token and the line before it, or only the last line with code when the source ends too early.
 * The context runs to the end of its last line, because nothing after the offending token belongs to a context of its own.
 */
final class SyntaxErrorElement
	implements IAntlrElement
{
	@Nonnull
	private final CompilationUnit compilationUnit;

	@Nonnull
	private final ParserRuleContext offendingContext;

	SyntaxErrorElement(@Nonnull CompilationUnit compilationUnit, @Nonnull ParserRuleContext offendingContext)
	{
		this.compilationUnit = Objects.requireNonNull(compilationUnit);
		this.offendingContext = Objects.requireNonNull(offendingContext);
	}

	@Nonnull
	@Override
	public ParserRuleContext getElementContext()
	{
		return this.offendingContext;
	}

	@Nonnull
	@Override
	public Optional<AntlrElement> getMacroElement()
	{
		return Optional.empty();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.empty();
	}

	@Nonnull
	@Override
	public Optional<CompilationUnit> getCompilationUnit()
	{
		return Optional.of(this.compilationUnit);
	}

	@Override
	public boolean isContext()
	{
		return true;
	}

	@Override
	public TokenRange getContextBefore()
	{
		BufferedTokenStream tokenStream = this.compilationUnit.getTokenStream();
		Token offendingToken = this.offendingContext.getStart();
		Token lastTokenWithCode = SyntaxErrorElement.getLastTokenWithCode(tokenStream, offendingToken);
		Token stopToken = SyntaxErrorElement.getLastTokenOnLine(tokenStream, lastTokenWithCode);
		if (lastTokenWithCode.getLine() != offendingToken.getLine())
		{
			return new TokenRange(lastTokenWithCode, stopToken);
		}

		int previousLine = offendingToken.getLine() - 1;
		int startTokenIndex = lastTokenWithCode.getTokenIndex();
		while (startTokenIndex > 0 && tokenStream.get(startTokenIndex - 1).getLine() >= previousLine)
		{
			startTokenIndex -= 1;
		}
		return new TokenRange(tokenStream.get(startTokenIndex), stopToken);
	}

	/**
	 * {@return the offending token, or the last token before it that is not whitespace when the offending token is the end of the file}
	 */
	@Nonnull
	private static Token getLastTokenWithCode(@Nonnull BufferedTokenStream tokenStream, @Nonnull Token offendingToken)
	{
		if (offendingToken.getType() != Token.EOF)
		{
			return offendingToken;
		}

		int tokenIndex = offendingToken.getTokenIndex();
		while (tokenIndex > 0 && tokenStream.get(tokenIndex - 1).getChannel() == KlassLexer.WHITESPACE_CHANNEL)
		{
			tokenIndex -= 1;
		}
		return tokenIndex == 0 ? offendingToken : tokenStream.get(tokenIndex - 1);
	}

	@Nonnull
	private static Token getLastTokenOnLine(@Nonnull BufferedTokenStream tokenStream, @Nonnull Token token)
	{
		int tokenIndex = token.getTokenIndex();
		while (
			tokenIndex + 1 < tokenStream.size() &&
			tokenStream.get(tokenIndex + 1).getLine() == token.getLine() &&
			tokenStream.get(tokenIndex + 1).getType() != Token.EOF
		)
		{
			tokenIndex += 1;
		}
		return tokenStream.get(tokenIndex);
	}

	@Override
	public Optional<TokenRange> getContextAfter()
	{
		return Optional.empty();
	}
}
