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
import cool.klass.model.meta.grammar.KlassParser.PackageDeclarationContext;
import org.antlr.v4.runtime.BufferedTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.impl.list.mutable.ListAdapter;

/**
 * Stands in for an element that a syntax error is in, because a source file with a syntax error has no elements.
 * Each one contributes one range of tokens to the context of the error, read from the parse tree that the parser recovered.
 */
final class SyntaxErrorElement
	implements IAntlrElement
{
	@Nonnull
	private final CompilationUnit compilationUnit;

	@Nonnull
	private final ParserRuleContext offendingContext;

	@Nonnull
	private final TokenRange contextRange;

	private SyntaxErrorElement(
		@Nonnull CompilationUnit compilationUnit,
		@Nonnull ParserRuleContext offendingContext,
		@Nonnull TokenRange contextRange
	)
	{
		this.compilationUnit = Objects.requireNonNull(compilationUnit);
		this.offendingContext = Objects.requireNonNull(offendingContext);
		this.contextRange = Objects.requireNonNull(contextRange);
	}

	/**
	 * {@return the context of a syntax error: the package declaration, the first line of the top-level declaration and the header and closing brace of each block that the offending token is in, and the line of the offending token}
	 * Only what the parser matched before it reached the offending token is trusted, so a package declaration or a header that the error is in is left out.
	 */
	@Nonnull
	static ImmutableList<IAntlrElement> getContextElements(
		@Nonnull CompilationUnit compilationUnit,
		@Nonnull ParserRuleContext offendingContext
	)
	{
		Token offendingToken = offendingContext.getStart();
		MutableList<TokenRange> contextRanges = Lists.mutable.empty();
		SyntaxErrorElement.addPackageRange(compilationUnit.getParserContext(), offendingToken, contextRanges);
		SyntaxErrorElement.addDeclarationRange(compilationUnit, offendingToken, contextRanges);
		SyntaxErrorElement.addBlockRanges(compilationUnit.getParserContext(), offendingToken, contextRanges);
		SyntaxErrorElement.addOffendingRanges(compilationUnit.getTokenStream(), offendingToken, contextRanges);

		MutableList<IAntlrElement> result = Lists.mutable.empty();
		for (TokenRange contextRange : contextRanges)
		{
			result.add(new SyntaxErrorElement(compilationUnit, offendingContext, contextRange));
		}
		return result.toImmutable();
	}

	private static void addPackageRange(
		@Nonnull ParserRuleContext rootContext,
		@Nonnull Token offendingToken,
		@Nonnull MutableList<TokenRange> contextRanges
	)
	{
		PackageDeclarationContext packageContext = rootContext.getRuleContext(PackageDeclarationContext.class, 0);
		if (
			packageContext != null &&
			packageContext.exception == null &&
			SyntaxErrorElement.isInSource(packageContext.getStart()) &&
			packageContext.getStart().getTokenIndex() <= packageContext.getStop().getTokenIndex() &&
			packageContext.getStop().getTokenIndex() < offendingToken.getTokenIndex()
		)
		{
			contextRanges.add(new TokenRange(packageContext.getStart(), packageContext.getStop()));
		}
	}

	/**
	 * Adds the first line of the top-level declaration that the offending token is in, which is the last one that starts before it, unless the parser matched all of it before it reached the offending token.
	 */
	private static void addDeclarationRange(
		@Nonnull CompilationUnit compilationUnit,
		@Nonnull Token offendingToken,
		@Nonnull MutableList<TokenRange> contextRanges
	)
	{
		ListIterable<ParserRuleContext> declarationContexts = ListAdapter.adapt(
			compilationUnit.getParserContext().getRuleContexts(ParserRuleContext.class)
		)
			.reject(PackageDeclarationContext.class::isInstance)
			.select(
				(context) ->
					SyntaxErrorElement.isInSource(context.getStart()) &&
					context.getStart().getTokenIndex() < offendingToken.getTokenIndex()
			);
		declarationContexts
			.getLastOptional()
			.filter(
				(context) ->
					context.getStop().getTokenIndex() >= offendingToken.getTokenIndex() ||
					SyntaxErrorElement.hasFailedRule(context)
			)
			.ifPresent((context) ->
				contextRanges.add(
					SyntaxErrorElement.getRestOfLine(compilationUnit.getTokenStream(), context.getStart())
				)
			);
	}

	private static boolean hasFailedRule(@Nonnull ParserRuleContext context)
	{
		return (
			context.exception != null ||
			ListAdapter.adapt(context.getRuleContexts(ParserRuleContext.class)).anySatisfy(
				SyntaxErrorElement::hasFailedRule
			)
		);
	}

	/**
	 * Adds the header and the closing brace of each block that the offending token is in.
	 * A block whose closing brace comes before the offending token is closed, and a block with no closing brace has only its header.
	 */
	private static void addBlockRanges(
		@Nonnull ParserRuleContext context,
		@Nonnull Token offendingToken,
		@Nonnull MutableList<TokenRange> contextRanges
	)
	{
		Optional<Token> closingBrace = SyntaxErrorElement.getBrace(context, KlassLexer.PUNCTUATION_RBRACE);
		boolean isClosed = closingBrace
			.filter((token) -> token.getTokenIndex() < offendingToken.getTokenIndex())
			.isPresent();
		SyntaxErrorElement.getBrace(context, KlassLexer.PUNCTUATION_LBRACE)
			.filter((token) -> token.getTokenIndex() < offendingToken.getTokenIndex() && !isClosed)
			.ifPresent((openingBrace) ->
			{
				contextRanges.add(
					new TokenRange(SyntaxErrorElement.getHeaderStart(context, openingBrace), openingBrace)
				);
				closingBrace.ifPresent((token) -> contextRanges.add(new TokenRange(token, token)));
			});

		if (context.children == null)
		{
			return;
		}
		for (ParseTree child : context.children)
		{
			if (child instanceof ParserRuleContext childContext)
			{
				SyntaxErrorElement.addBlockRanges(childContext, offendingToken, contextRanges);
			}
		}
	}

	/**
	 * {@return the brace that the rule matched, and not one that the parser skipped or assumed while it recovered}
	 */
	@Nonnull
	private static Optional<Token> getBrace(@Nonnull ParserRuleContext context, int tokenType)
	{
		if (context.children == null)
		{
			return Optional.empty();
		}
		for (ParseTree child : context.children)
		{
			if (
				child instanceof TerminalNode terminalNode &&
				!(child instanceof ErrorNode) &&
				terminalNode.getSymbol().getType() == tokenType &&
				SyntaxErrorElement.isInSource(terminalNode.getSymbol())
			)
			{
				return Optional.of(terminalNode.getSymbol());
			}
		}
		return Optional.empty();
	}

	/**
	 * {@return the first token of the declaration that the block belongs to, or the opening brace when no enclosing rule starts a header of its own}
	 */
	@Nonnull
	private static Token getHeaderStart(@Nonnull ParserRuleContext blockContext, @Nonnull Token openingBrace)
	{
		for (ParserRuleContext context = blockContext; context.getParent() != null; context = context.getParent())
		{
			boolean isOtherBlock = SyntaxErrorElement.getBrace(context, KlassLexer.PUNCTUATION_LBRACE)
				.filter((token) -> token != openingBrace)
				.isPresent();
			if (isOtherBlock)
			{
				return openingBrace;
			}
			Token start = context.getStart();
			if (SyntaxErrorElement.isInSource(start) && start.getTokenIndex() < openingBrace.getTokenIndex())
			{
				return start;
			}
		}
		return openingBrace;
	}

	/**
	 * Adds the line of the offending token, and the last line with code before it when the offending token is the first code on its line or the end of the file, because the mistake is then usually at the end of that earlier line.
	 */
	private static void addOffendingRanges(
		@Nonnull BufferedTokenStream tokenStream,
		@Nonnull Token offendingToken,
		@Nonnull MutableList<TokenRange> contextRanges
	)
	{
		boolean isEndOfFile = offendingToken.getType() == Token.EOF;
		if (!isEndOfFile)
		{
			contextRanges.add(SyntaxErrorElement.getRestOfLine(tokenStream, offendingToken));
		}
		SyntaxErrorElement.getPreviousTokenWithCode(tokenStream, offendingToken)
			.filter((token) -> isEndOfFile || token.getLine() < offendingToken.getLine())
			.ifPresent((token) -> contextRanges.add(SyntaxErrorElement.getRestOfLine(tokenStream, token)));
	}

	@Nonnull
	private static Optional<Token> getPreviousTokenWithCode(
		@Nonnull BufferedTokenStream tokenStream,
		@Nonnull Token token
	)
	{
		int tokenIndex = token.getTokenIndex();
		while (tokenIndex > 0 && tokenStream.get(tokenIndex - 1).getChannel() != Token.DEFAULT_CHANNEL)
		{
			tokenIndex -= 1;
		}
		return tokenIndex == 0 ? Optional.empty() : Optional.of(tokenStream.get(tokenIndex - 1));
	}

	/**
	 * {@return the range from the token to the end of its line; the renderer shows a line from its start}
	 */
	@Nonnull
	private static TokenRange getRestOfLine(@Nonnull BufferedTokenStream tokenStream, @Nonnull Token token)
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
		return new TokenRange(token, tokenStream.get(tokenIndex));
	}

	/**
	 * {@return whether the token is in the source, and not one that the parser assumed where a token was missing}
	 */
	private static boolean isInSource(@Nonnull Token token)
	{
		return token.getTokenIndex() >= 0;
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
		return this.contextRange;
	}

	@Override
	public Optional<TokenRange> getContextAfter()
	{
		return Optional.empty();
	}
}
