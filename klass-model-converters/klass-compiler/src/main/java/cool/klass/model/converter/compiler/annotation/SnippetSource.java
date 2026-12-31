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

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrElement;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenSource;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.set.SetIterable;

/**
 * The compilation units an annotation renders its source snippet from: one root file, the compilation unit the annotation points into, and the in-place macro compilation units grafted into the root file.
 * Each grafted unit is inserted where it is grafted: into the line of the modifier that implies it, like the key modifier inferred from id, its tokens go right after that modifier; into any other context, like the class body that gets inferred audit properties, its lines go after the last root line at or before the context's stop.
 */
public record SnippetSource(
	@Nonnull CompilationUnit rootCompilationUnit,
	@Nonnull CompilationUnit annotatedCompilationUnit,
	@Nonnull ImmutableList<CompilationUnit> graftedCompilationUnits
)
{
	public SnippetSource
	{
		if (rootCompilationUnit.isGrafted())
		{
			throw new AssertionError(
				"Expected " + rootCompilationUnit + " not to be grafted into another compilation unit"
			);
		}
		for (CompilationUnit each : graftedCompilationUnits)
		{
			SnippetSource.getRootGraftContext(each, rootCompilationUnit);
		}
		if (
			annotatedCompilationUnit != rootCompilationUnit &&
			!graftedCompilationUnits.contains(annotatedCompilationUnit)
		)
		{
			throw new AssertionError(
				"Expected " + annotatedCompilationUnit + " to be " + rootCompilationUnit + " or grafted into it"
			);
		}
	}

	public SnippetSource(@Nonnull CompilationUnit compilationUnit)
	{
		this(compilationUnit, compilationUnit, Lists.immutable.empty());
	}

	/**
	 * {@return the context of the root compilation unit that the grafted compilation unit is under, which is the parent of its own graft context when that one belongs to another in-place macro}
	 * @throws AssertionError if the compilation unit is not grafted into the root compilation unit
	 */
	@Nonnull
	private static ParserRuleContext getRootGraftContext(
		@Nonnull CompilationUnit graftedCompilationUnit,
		@Nonnull CompilationUnit rootCompilationUnit
	)
	{
		TokenSource rootTokenSource = rootCompilationUnit.getTokenStream().getTokenSource();
		for (
			ParserRuleContext each = graftedCompilationUnit.getParserContext().getParent();
			each != null;
			each = each.getParent()
		)
		{
			if (each.getStop().getTokenSource() == rootTokenSource)
			{
				return each;
			}
		}
		throw new AssertionError("Expected " + graftedCompilationUnit + " to be grafted into " + rootCompilationUnit);
	}

	@Nonnull
	public ImmutableList<AntlrElement> getMacroElements()
	{
		return this.graftedCompilationUnits
			.flatCollect(CompilationUnit::getMacroElements)
			.select((each) -> this.getCompilationUnits().contains(each.getCompilationUnit().orElseThrow()));
	}

	@Nonnull
	private ImmutableList<CompilationUnit> getCompilationUnits()
	{
		return this.graftedCompilationUnits.newWith(this.rootCompilationUnit);
	}

	/**
	 * {@return the compilation unit whose token stream produced the token}
	 * @throws AssertionError if the token comes from none of this source's compilation units
	 */
	@Nonnull
	public CompilationUnit getCompilationUnit(@Nonnull Token token)
	{
		return this.getCompilationUnits()
			.detectOptional((each) -> each.getTokenStream().getTokenSource() == token.getTokenSource())
			.orElseThrow(() -> new AssertionError("Expected token " + token + " to come from " + this));
	}

	@Nonnull
	public CommonTokenStream getTokenStream(@Nonnull Token token)
	{
		return (CommonTokenStream) this.getCompilationUnit(token).getTokenStream();
	}

	/**
	 * {@return the rendered lines containing the context tokens, in display order}
	 */
	@Nonnull
	public ImmutableList<TokenLine> getTokenLines(@Nonnull SetIterable<Token> contextTokens)
	{
		ImmutableList<TokenLine> tokenLines = TokenLine.fromContextTokens(
			contextTokens.select((token) -> this.getCompilationUnit(token) == this.rootCompilationUnit),
			this.rootCompilationUnit,
			false
		);
		// Insert in reverse, so units inserted at the same place keep the order they were grafted in.
		for (CompilationUnit graftedCompilationUnit : this.graftedCompilationUnits.asReversed())
		{
			ParserRuleContext graftContext = SnippetSource.getRootGraftContext(
				graftedCompilationUnit,
				this.rootCompilationUnit
			);
			Token spliceStop = graftedCompilationUnit
				.getSpliceLocationElement()
				.orElseThrow()
				.getElementContext()
				.getStop();
			if (
				graftContext.getStart().getLine() == spliceStop.getLine() &&
				graftContext.getStop().getLine() == spliceStop.getLine()
			)
			{
				ParserRuleContext graftedContext = graftedCompilationUnit.getParserContext();
				ImmutableList<Token> graftedTokens = Lists.immutable.withAll(
					this.getTokenStream(graftedContext.getStart()).get(
						graftedContext.getStart().getTokenIndex(),
						graftedContext.getStop().getTokenIndex()
					)
				);
				tokenLines = tokenLines.collect((tokenLine) -> tokenLine.withSplice(spliceStop, graftedTokens));
			}
			else
			{
				ImmutableList<TokenLine> graftedTokenLines = TokenLine.fromContextTokens(
					contextTokens.select((token) -> this.getCompilationUnit(token) == graftedCompilationUnit),
					graftedCompilationUnit,
					true
				);
				int graftStopLine = graftContext.getStop().getLine();
				int insertIndex =
					tokenLines.detectLastIndex((each) -> !each.isGenerated() && each.getLine() <= graftStopLine) + 1;
				tokenLines = tokenLines
					.take(insertIndex)
					.newWithAll(graftedTokenLines)
					.newWithAll(tokenLines.drop(insertIndex));
			}
		}
		return tokenLines;
	}
}
