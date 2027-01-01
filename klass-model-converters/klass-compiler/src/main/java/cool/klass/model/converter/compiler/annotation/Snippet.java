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
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * The source an annotation points at: the contexts to underline, the surrounding elements to show, and the compilation units they come from.
 * A snippet in macro-generated code derives its cause, the snippet of the macro element that generated it, from its compilation unit.
 */
record Snippet(
	@Nonnull SnippetSource snippetSource,
	@Nonnull ParserRuleContext locatedContext,
	@Nonnull ImmutableList<ParserRuleContext> offendingContexts,
	@Nonnull ImmutableList<ParserRuleContext> relatedContexts,
	@Nonnull ImmutableList<IAntlrElement> sourceContexts
)
{
	Snippet
	{
		Objects.requireNonNull(snippetSource);
		Objects.requireNonNull(locatedContext);
		Objects.requireNonNull(offendingContexts);
		Objects.requireNonNull(relatedContexts);
		sourceContexts = Objects.requireNonNull(sourceContexts).select(IAntlrElement::isContext);

		ImmutableList<ParserRuleContext> underlinedContexts = offendingContexts.newWithAll(relatedContexts);
		if (underlinedContexts.isEmpty())
		{
			throw new AssertionError();
		}
		if (underlinedContexts.anySatisfy((underlinedContext) -> underlinedContext.getStart() == null))
		{
			throw new AssertionError();
		}
	}

	/**
	 * {@return the snippets that point at the macro elements which together generated this snippet's compilation unit, one for each compilation unit that holds some of them}
	 */
	@Nonnull
	ImmutableList<Snippet> getMacroCauses()
	{
		ImmutableList<AntlrElement> macroElements = this.getCompilationUnit().getMacroElements().distinct();
		return IAntlrElement.getCompilationUnits(macroElements)
			.collectWith(Snippet::getMacroCause, macroElements)
			.toImmutable();
	}

	@Nonnull
	private static Snippet getMacroCause(
		@Nonnull CompilationUnit compilationUnit,
		@Nonnull ImmutableList<AntlrElement> macroElements
	)
	{
		ImmutableList<AntlrElement> underlinedElements = macroElements.selectWith(
			(macroElement, underlinedCompilationUnit) ->
				macroElement.getCompilationUnit().orElseThrow() == underlinedCompilationUnit,
			compilationUnit
		);
		ImmutableList<ParserRuleContext> underlinedContexts = underlinedElements.collect(
			AntlrElement::getElementContext
		);
		return new Snippet(
			new SnippetSource(compilationUnit),
			underlinedContexts.getFirst(),
			underlinedContexts,
			Lists.immutable.empty(),
			underlinedElements.flatCollect(IAntlrElement::getSurroundingElements)
		);
	}

	@Nonnull
	CompilationUnit getCompilationUnit()
	{
		return this.snippetSource.annotatedCompilationUnit();
	}

	int getLine()
	{
		return this.locatedContext.getStart().getLine();
	}

	int getCharPositionInLine()
	{
		return this.locatedContext.getStart().getCharPositionInLine();
	}

	/**
	 * {@return this snippet's line followed by the lines of all its macro causes, innermost first}
	 */
	@Nonnull
	ImmutableList<Integer> getLines()
	{
		return Lists.immutable.with(this.getLine()).newWithAll(this.getMacroCauses().flatCollect(Snippet::getLines));
	}
}
