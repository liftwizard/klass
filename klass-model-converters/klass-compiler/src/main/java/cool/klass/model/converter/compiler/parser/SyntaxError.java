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

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.meta.grammar.KlassLexer;
import cool.klass.model.meta.grammar.KlassParser.PackageDeclarationContext;
import org.antlr.v4.runtime.BufferedTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.impl.list.mutable.ListAdapter;

public record SyntaxError(
	@Nonnull CompilationUnit compilationUnit,
	@Nonnull Token offendingToken,
	@Nonnull String message
)
{
	public SyntaxError
	{
		Objects.requireNonNull(compilationUnit);
		Objects.requireNonNull(offendingToken);
		Objects.requireNonNull(message);
	}

	@Nonnull
	public ImmutableList<TokenRange> getContextRanges()
	{
		MutableList<TokenRange> contextRanges = Lists.mutable.empty();
		this.addPackageRange(contextRanges);
		this.addDeclarationRange(contextRanges);
		this.addBlockRanges(this.compilationUnit.getParserContext(), contextRanges);
		this.addOffendingRanges(contextRanges);
		return contextRanges.toImmutable();
	}

	private void addPackageRange(@Nonnull MutableList<TokenRange> contextRanges)
	{
		PackageDeclarationContext packageContext = this.compilationUnit
			.getParserContext()
			.getRuleContext(PackageDeclarationContext.class, 0);
		if (
			packageContext != null &&
			packageContext.exception == null &&
			SyntaxError.isInSource(packageContext.getStart()) &&
			packageContext.getStart().getTokenIndex() <= packageContext.getStop().getTokenIndex() &&
			this.isAfter(packageContext.getStop())
		)
		{
			contextRanges.add(new TokenRange(packageContext.getStart(), packageContext.getStop()));
		}
	}

	private void addDeclarationRange(@Nonnull MutableList<TokenRange> contextRanges)
	{
		ListAdapter.adapt(this.compilationUnit.getParserContext().getRuleContexts(ParserRuleContext.class))
			.reject(PackageDeclarationContext.class::isInstance)
			.select((context) -> this.isAfter(context.getStart()))
			.getLastOptional()
			.filter(
				(context) ->
					context.getStop().getTokenIndex() >= this.offendingToken.getTokenIndex() ||
					SyntaxError.hasFailedRule(context)
			)
			.ifPresent((context) -> contextRanges.add(this.getRestOfLine(context.getStart())));
	}

	private static boolean hasFailedRule(@Nonnull ParserRuleContext context)
	{
		return (
			context.exception != null ||
			ListAdapter.adapt(context.getRuleContexts(ParserRuleContext.class)).anySatisfy(SyntaxError::hasFailedRule)
		);
	}

	private void addBlockRanges(@Nonnull ParserRuleContext context, @Nonnull MutableList<TokenRange> contextRanges)
	{
		Optional<Token> closingBrace = ListAdapter.adapt(context.getTokens(KlassLexer.PUNCTUATION_RBRACE))
			.collect(TerminalNode::getSymbol)
			.select(SyntaxError::isInSource)
			.getLastOptional();
		if (closingBrace.filter(this::isAfter).isEmpty())
		{
			SyntaxError.getOpeningBrace(context)
				.filter(this::isAfter)
				.ifPresent((openingBrace) ->
				{
					contextRanges.add(new TokenRange(SyntaxError.getHeaderStart(context, openingBrace), openingBrace));
					closingBrace.ifPresent((token) -> contextRanges.add(new TokenRange(token, token)));
				});
		}

		for (ParserRuleContext childContext : context.getRuleContexts(ParserRuleContext.class))
		{
			this.addBlockRanges(childContext, contextRanges);
		}
	}

	@Nonnull
	private static Optional<Token> getOpeningBrace(@Nonnull ParserRuleContext context)
	{
		return ListAdapter.adapt(context.getTokens(KlassLexer.PUNCTUATION_LBRACE))
			.reject(ErrorNode.class::isInstance)
			.collect(TerminalNode::getSymbol)
			.getFirstOptional();
	}

	@Nonnull
	private static Token getHeaderStart(@Nonnull ParserRuleContext blockContext, @Nonnull Token openingBrace)
	{
		for (ParserRuleContext context = blockContext; context.getParent() != null; context = context.getParent())
		{
			if (
				SyntaxError.getOpeningBrace(context)
					.filter((token) -> token != openingBrace)
					.isPresent()
			)
			{
				return openingBrace;
			}
			Token start = context.getStart();
			if (SyntaxError.isInSource(start) && start.getTokenIndex() < openingBrace.getTokenIndex())
			{
				return start;
			}
		}
		return openingBrace;
	}

	private void addOffendingRanges(@Nonnull MutableList<TokenRange> contextRanges)
	{
		boolean isEndOfFile = this.offendingToken.getType() == Token.EOF;
		if (!isEndOfFile)
		{
			contextRanges.add(this.getRestOfLine(this.offendingToken));
		}
		this.getPreviousTokenWithCode()
			.filter((token) -> isEndOfFile || token.getLine() < this.offendingToken.getLine())
			.ifPresent((token) -> contextRanges.add(this.getRestOfLine(token)));
	}

	@Nonnull
	private Optional<Token> getPreviousTokenWithCode()
	{
		BufferedTokenStream tokenStream = this.compilationUnit.getTokenStream();
		int tokenIndex = this.offendingToken.getTokenIndex();
		while (tokenIndex > 0 && tokenStream.get(tokenIndex - 1).getChannel() != Token.DEFAULT_CHANNEL)
		{
			tokenIndex -= 1;
		}
		return tokenIndex == 0 ? Optional.empty() : Optional.of(tokenStream.get(tokenIndex - 1));
	}

	@Nonnull
	private TokenRange getRestOfLine(@Nonnull Token token)
	{
		BufferedTokenStream tokenStream = this.compilationUnit.getTokenStream();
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

	private boolean isAfter(@Nonnull Token token)
	{
		return SyntaxError.isInSource(token) && token.getTokenIndex() < this.offendingToken.getTokenIndex();
	}

	private static boolean isInSource(@Nonnull Token token)
	{
		return token.getTokenIndex() >= 0;
	}
}
