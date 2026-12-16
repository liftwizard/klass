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

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.set.SetIterable;

/**
 * A snippet from one file, with zero or more modifiers inferred by in-place macros, like the key modifier inferred from id, spliced into its lines.
 * Each spliced modifier appears right after the modifier that implies it.
 */
public record SingleFileSource(
	@Nonnull CompilationUnit compilationUnit,
	@Nonnull ImmutableList<CompilationUnit> splicedCompilationUnits
)
	implements SnippetSource
{
	public SingleFileSource
	{
		Objects.requireNonNull(compilationUnit);
		if (compilationUnit.isGrafted())
		{
			throw new AssertionError(
				"Expected " + compilationUnit + " not to be grafted into another compilation unit"
			);
		}
		splicedCompilationUnits.each((each) -> GraftedSnippetSource.validate(compilationUnit, each));
	}

	public SingleFileSource(@Nonnull CompilationUnit compilationUnit)
	{
		this(compilationUnit, Lists.immutable.empty());
	}

	@Nonnull
	@Override
	public CompilationUnit annotatedCompilationUnit()
	{
		return this.compilationUnit;
	}

	@Nonnull
	@Override
	public CompilationUnit getCompilationUnit(@Nonnull Token token)
	{
		return Lists.immutable
			.with(this.compilationUnit)
			.newWithAll(this.splicedCompilationUnits)
			.detectOptional((each) -> each.getTokenStream().getTokenSource() == token.getTokenSource())
			.orElseThrow(() -> new AssertionError("Expected token " + token + " to come from " + this));
	}

	@Nonnull
	@Override
	public ImmutableList<TokenLine> getTokenLines(@Nonnull SetIterable<Token> contextTokens)
	{
		ImmutableList<TokenLine> tokenLines = TokenLine.fromContextTokens(contextTokens, this.compilationUnit, false);
		// Splice in reverse, so modifiers spliced after the same token keep the order they were inferred in.
		for (CompilationUnit splicedCompilationUnit : this.splicedCompilationUnits.asReversed())
		{
			Token macroStop = splicedCompilationUnit.getMacroElement().orElseThrow().getElementContext().getStop();
			ParserRuleContext splicedContext = splicedCompilationUnit.getParserContext();
			ImmutableList<Token> splicedTokens = Lists.immutable.withAll(
				this.getTokenStream(splicedContext.getStart()).get(
					splicedContext.getStart().getTokenIndex(),
					splicedContext.getStop().getTokenIndex()
				)
			);
			tokenLines = tokenLines.collect((tokenLine) -> tokenLine.withSplice(macroStop, splicedTokens));
		}
		return tokenLines;
	}
}
