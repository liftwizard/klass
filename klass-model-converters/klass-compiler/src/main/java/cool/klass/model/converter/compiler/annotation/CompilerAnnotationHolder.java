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
import cool.klass.model.converter.compiler.parser.SyntaxError;
import cool.klass.model.converter.compiler.state.AntlrRelationship;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;

public class CompilerAnnotationHolder
{
	private final MutableList<CompilerAnnotation> compilerAnnotations = Lists.mutable.empty();

	public void add(@Nonnull String annotationCode, @Nonnull String message, @Nonnull IAntlrElement element)
	{
		this.add(annotationCode, message, element, AnnotationSeverity.ERROR);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement element,
		@Nonnull AnnotationSeverity severity
	)
	{
		this.add(annotationCode, message, Lists.immutable.with(element), severity);
	}

	/**
	 * Adds one annotation located at the first element, which draws the elements in other sources, such as a root macro's, after its own.
	 */
	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull ListIterable<? extends IAntlrElement> offendingElements,
		@Nonnull ListIterable<? extends IAntlrElement> relatedElements,
		@Nonnull AnnotationSeverity severity
	)
	{
		this.add(annotationCode, message, offendingElements.getFirst(), offendingElements, relatedElements, severity);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement locatedElement,
		@Nonnull ListIterable<? extends IAntlrElement> offendingElements,
		@Nonnull ListIterable<? extends IAntlrElement> relatedElements,
		@Nonnull AnnotationSeverity severity
	)
	{
		ImmutableList<CompilationUnit> rootCompilationUnits = Lists.immutable
			.with(locatedElement)
			.newWithAll(offendingElements)
			.newWithAll(relatedElements)
			.collect(IAntlrElement::getRootCompilationUnit)
			.distinct();
		MutableList<Snippet> snippets = Lists.mutable.empty();
		for (CompilationUnit rootCompilationUnit : rootCompilationUnits)
		{
			ListIterable<? extends IAntlrElement> offending = offendingElements.select(
				(element) -> element.getRootCompilationUnit() == rootCompilationUnit
			);
			ListIterable<? extends IAntlrElement> related = relatedElements.select(
				(element) -> element.getRootCompilationUnit() == rootCompilationUnit
			);
			ImmutableList<IAntlrElement> elements = Lists.immutable
				.<IAntlrElement>withAll(offending)
				.newWithAll(related);
			IAntlrElement located =
				locatedElement.getRootCompilationUnit() == rootCompilationUnit ? locatedElement : elements.getFirst();
			var snippetSource = new SnippetSource(
				rootCompilationUnit,
				located.getCompilationUnit().orElseThrow(),
				IAntlrElement.getCompilationUnits(elements).select(CompilationUnit::isGrafted).toImmutable()
			);
			snippets.add(
				CompilerAnnotationHolder.createSnippet(
					snippetSource,
					located.getUnderlinedContext(),
					offending.collect(IAntlrElement::getUnderlinedContext).toImmutable(),
					related.collect(IAntlrElement::getUnderlinedContext).toImmutable(),
					elements.flatCollect(IAntlrElement::getSurroundingElements).distinct()
				)
			);
		}
		this.compilerAnnotations.add(
			new CompilerAnnotation(
				annotationCode,
				message,
				severity,
				snippets.getFirst(),
				snippets.drop(1).toImmutable()
			)
		);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull ListIterable<? extends IAntlrElement> offendingElements,
		@Nonnull AnnotationSeverity severity
	)
	{
		this.add(annotationCode, message, offendingElements, Lists.immutable.empty(), severity);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull ListIterable<? extends IAntlrElement> offendingElements,
		@Nonnull ListIterable<? extends IAntlrElement> relatedElements
	)
	{
		this.add(annotationCode, message, offendingElements, relatedElements, AnnotationSeverity.ERROR);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull ListIterable<? extends IAntlrElement> offendingElements
	)
	{
		this.add(annotationCode, message, offendingElements, AnnotationSeverity.ERROR);
	}

	@Nonnull
	private static Snippet createSnippet(
		@Nonnull SnippetSource snippetSource,
		@Nonnull ParserRuleContext locatedContext,
		@Nonnull ImmutableList<ParserRuleContext> offendingContexts,
		@Nonnull ImmutableList<ParserRuleContext> relatedContexts,
		@Nonnull ImmutableList<IAntlrElement> surroundingElements
	)
	{
		ImmutableList<AntlrRelationship> relationships = surroundingElements
			.selectInstancesOf(AntlrRelationship.class)
			.reject((relationship) -> relationship.getCompilationUnit().orElseThrow().isGrafted());
		ImmutableList<ParserRuleContext> underlinedContexts = offendingContexts.newWithAll(relatedContexts);
		return new Snippet(
			snippetSource,
			locatedContext,
			offendingContexts,
			relatedContexts.newWithAll(
				relationships
					.select((relationship) -> underlinedContexts.anySatisfy(relationship::isThisReferencedIn))
					.collect((relationship) ->
						relationship.getAssociation().getSourceEnd().getElementContext().classReference()
					)
			),
			surroundingElements
				.newWithAll(
					relationships.flatCollect((relationship) -> relationship.getAssociation().getAssociationEnds())
				)
				.distinct()
		);
	}

	public void addSyntaxError(@Nonnull SyntaxError syntaxError)
	{
		var offendingContext = new ParserRuleContext();
		offendingContext.start = syntaxError.offendingToken();
		offendingContext.stop = syntaxError.offendingToken();
		var snippet = new Snippet(
			new SnippetSource(syntaxError.compilationUnit()),
			offendingContext,
			Lists.immutable.with(offendingContext),
			Lists.immutable.empty(),
			syntaxError
				.getContextRanges()
				.collect((contextRange) ->
					new SyntaxErrorElement(syntaxError.compilationUnit(), offendingContext, contextRange)
				)
		);
		this.compilerAnnotations.add(
			new CompilerAnnotation(
				"ERR_SYNTAX",
				syntaxError.message(),
				AnnotationSeverity.ERROR,
				snippet,
				Lists.immutable.empty()
			)
		);
	}

	public ImmutableList<CompilerAnnotation> getCompilerAnnotations()
	{
		return this.compilerAnnotations.toSortedList().toImmutable();
	}

	public boolean hasCompilerAnnotations()
	{
		return this.compilerAnnotations.notEmpty();
	}
}
