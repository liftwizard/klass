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
import cool.klass.model.converter.compiler.parser.SyntaxError;
import cool.klass.model.converter.compiler.state.AntlrNamedElement;
import cool.klass.model.converter.compiler.state.AntlrReference;
import cool.klass.model.converter.compiler.state.AntlrRelationship;
import cool.klass.model.converter.compiler.state.AntlrTopLevelElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrProperty;
import cool.klass.model.converter.compiler.state.value.AntlrTypeMemberReferencePath;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.ImmutableSet;

public class CompilerAnnotationHolder
{
	private final MutableList<CompilerAnnotation> compilerAnnotations = Lists.mutable.empty();

	@Nonnull
	private final ListIterable<CompilationUnit> inPlaceCompilationUnits;

	/**
	 * @param inPlaceCompilationUnits a live view of the in-place macro compilation units, which grow as the compiler runs
	 */
	public CompilerAnnotationHolder(@Nonnull ListIterable<CompilationUnit> inPlaceCompilationUnits)
	{
		this.inPlaceCompilationUnits = Objects.requireNonNull(inPlaceCompilationUnits);
	}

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
		this.add(annotationCode, message, element, CompilerAnnotationHolder.getUnderlinedContext(element), severity);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement element,
		@Nonnull ParserRuleContext offendingContext
	)
	{
		this.add(annotationCode, message, element, offendingContext, AnnotationSeverity.ERROR);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement element,
		@Nonnull ParserRuleContext offendingContext,
		@Nonnull AnnotationSeverity severity
	)
	{
		this.add(annotationCode, message, element, Lists.immutable.with(offendingContext), severity);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement element,
		@Nonnull ImmutableList<ParserRuleContext> offendingContexts
	)
	{
		this.add(annotationCode, message, element, offendingContexts, AnnotationSeverity.ERROR);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement element,
		@Nonnull ImmutableList<ParserRuleContext> offendingContexts,
		@Nonnull AnnotationSeverity severity
	)
	{
		this.add(annotationCode, message, element, element.getSurroundingElements(), offendingContexts, severity);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement element,
		@Nonnull ImmutableList<IAntlrElement> surroundingElements,
		@Nonnull ImmutableList<ParserRuleContext> offendingContexts
	)
	{
		this.add(annotationCode, message, element, surroundingElements, offendingContexts, AnnotationSeverity.ERROR);
	}

	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement element,
		@Nonnull ImmutableList<IAntlrElement> surroundingElements,
		@Nonnull ImmutableList<ParserRuleContext> offendingContexts,
		@Nonnull AnnotationSeverity severity
	)
	{
		SnippetSource snippetSource = this.getDefaultSnippetSource(element, surroundingElements, offendingContexts);
		this.add(annotationCode, message, element, surroundingElements, offendingContexts, snippetSource, severity);
	}

	/**
	 * Adds an error whose snippet source the caller chose explicitly, because it knows the error spans a root compilation unit and an in-place macro.
	 */
	public void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement element,
		@Nonnull ImmutableList<IAntlrElement> surroundingElements,
		@Nonnull ImmutableList<ParserRuleContext> offendingContexts,
		@Nonnull SnippetSource snippetSource
	)
	{
		this.add(
			annotationCode,
			message,
			element,
			surroundingElements,
			offendingContexts,
			snippetSource,
			AnnotationSeverity.ERROR
		);
	}

	private void add(
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement element,
		@Nonnull ImmutableList<IAntlrElement> surroundingElements,
		@Nonnull ImmutableList<ParserRuleContext> offendingContexts,
		@Nonnull SnippetSource snippetSource,
		@Nonnull AnnotationSeverity severity
	)
	{
		if (snippetSource.annotatedCompilationUnit() != element.getCompilationUnit().get())
		{
			throw new AssertionError("Expected " + snippetSource + " to annotate the compilation unit of " + element);
		}
		Snippet snippet = CompilerAnnotationHolder.createSnippet(
			snippetSource,
			offendingContexts.getFirst(),
			offendingContexts,
			Lists.immutable.empty(),
			surroundingElements
		);
		this.compilerAnnotations.add(
			new CompilerAnnotation(annotationCode, message, severity, snippet, Lists.immutable.empty())
		);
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
		ImmutableList<IAntlrElement> givenElements = Lists.immutable
			.<IAntlrElement>withAll(offendingElements)
			.newWithAll(relatedElements);
		ImmutableList<IAntlrElement> underlinedElements = Lists.immutable
			.<IAntlrElement>withAll(relatedElements)
			.reject((element) -> element instanceof AntlrNamedElement || element instanceof AntlrReference)
			.newWithAll(CompilerAnnotationHolder.getPairedElements(locatedElement, offendingElements, givenElements))
			.distinct()
			.reject(offendingElements::contains);
		ImmutableList<CompilationUnit> rootCompilationUnits = Lists.immutable
			.with(locatedElement)
			.newWithAll(givenElements)
			.collect(IAntlrElement::getRootCompilationUnit)
			.distinct();
		MutableList<Snippet> snippets = Lists.mutable.empty();
		for (CompilationUnit rootCompilationUnit : rootCompilationUnits)
		{
			ListIterable<? extends IAntlrElement> offendingInRootCompilationUnit = offendingElements.select(
				(element) -> element.getRootCompilationUnit() == rootCompilationUnit
			);
			ImmutableList<IAntlrElement> relatedInRootCompilationUnit = underlinedElements.select(
				(element) -> element.getRootCompilationUnit() == rootCompilationUnit
			);
			ImmutableList<IAntlrElement> givenInRootCompilationUnit = givenElements.select(
				(element) -> element.getRootCompilationUnit() == rootCompilationUnit
			);
			IAntlrElement locatedInRootCompilationUnit =
				locatedElement.getRootCompilationUnit() == rootCompilationUnit ?
					locatedElement :
					givenInRootCompilationUnit.getFirst();
			var snippetSource = new SnippetSource(
				rootCompilationUnit,
				locatedInRootCompilationUnit.getCompilationUnit().orElseThrow(),
				IAntlrElement.getCompilationUnits(givenInRootCompilationUnit)
					.select(CompilationUnit::isGrafted)
					.toImmutable()
			);
			snippets.add(
				CompilerAnnotationHolder.createSnippet(
					snippetSource,
					CompilerAnnotationHolder.getUnderlinedContext(locatedInRootCompilationUnit),
					offendingInRootCompilationUnit
						.collect(CompilerAnnotationHolder::getUnderlinedContext)
						.toImmutable(),
					relatedInRootCompilationUnit.collect(CompilerAnnotationHolder::getUnderlinedContext),
					givenInRootCompilationUnit.flatCollect(IAntlrElement::getSurroundingElements).distinct()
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
		ImmutableList<IAntlrElement> shownElements = surroundingElements
			.newWithAll(snippetSource.getMacroElements().flatCollect(IAntlrElement::getSurroundingElements))
			.distinct();
		ImmutableList<AntlrRelationship> relationships = shownElements
			.selectInstancesOf(AntlrRelationship.class)
			.reject((relationship) -> relationship.getCompilationUnit().orElseThrow().isGrafted());
		return new Snippet(
			snippetSource,
			locatedContext,
			offendingContexts,
			relatedContexts,
			shownElements
				.newWithAll(
					relationships.flatCollect((relationship) -> relationship.getAssociation().getAssociationEnds())
				)
				.newWithAll(
					shownElements
						.selectInstancesOf(AntlrAssociationEnd.class)
						.flatCollect((associationEnd) -> associationEnd.getOwningAssociation().getAssociationEnds())
				)
				.distinct()
		);
	}

	@Nonnull
	private static ImmutableList<IAntlrElement> getPairedElements(
		@Nonnull IAntlrElement locatedElement,
		@Nonnull ListIterable<? extends IAntlrElement> offendingElements,
		@Nonnull ImmutableList<IAntlrElement> givenElements
	)
	{
		// TODO: Find a more object-oriented way to get references and declarations from surrounding elements
		ImmutableList<IAntlrElement> shownElements = givenElements
			.newWithAll(CompilerAnnotationHolder.getThisClassReferences(givenElements))
			.newWithAll(CompilerAnnotationHolder.getTypeClassReferences(givenElements));
		ImmutableList<AntlrReference<?>> references = shownElements
			.<AntlrReference<?>>collectIf(AntlrReference.class::isInstance, AntlrReference.class::cast)
			.distinct();
		ListIterable<IAntlrElement> offendingOwnerReferences = offendingElements
			.selectInstancesOf(AntlrProperty.class)
			.flatCollect(AntlrProperty::getOwnerReferences);
		ImmutableList<AntlrReference<?>> connectingReferences = references
			.reject(offendingElements::contains)
			.reject(offendingOwnerReferences::contains);
		ImmutableList<AntlrReference<?>> linkingReferences = connectingReferences.select(givenElements::contains);
		ImmutableSet<IAntlrElement> shownDeclarations = shownElements
			.flatCollect(IAntlrElement::getSurroundingElements)
			.select((element) -> element instanceof AntlrNamedElement && !(element instanceof AntlrReference))
			.reject(
				(element) ->
					element instanceof AntlrTopLevelElement &&
					locatedElement.getSurroundingElements().contains(element) &&
					connectingReferences.noneSatisfy((reference) -> reference.getReferencedDeclaration() == element)
			)
			.toImmutableSet();
		ImmutableList<AntlrReference<?>> pairedReferences = references.select(
			(reference) ->
				shownDeclarations.contains(reference.getReferencedDeclaration()) ||
				(linkingReferences.contains(reference) &&
					linkingReferences.count(
						(each) -> each.getReferencedDeclaration() == reference.getReferencedDeclaration()
					) > 1)
		);
		return Lists.immutable
			.<IAntlrElement>withAll(pairedReferences)
			.newWithAll(
				pairedReferences.collect(AntlrReference::getReferencedDeclaration).select(shownDeclarations::contains)
			);
	}

	@Nonnull
	private static ImmutableList<IAntlrElement> getThisClassReferences(@Nonnull ImmutableList<IAntlrElement> elements)
	{
		ImmutableList<ParserRuleContext> underlinedContexts = elements.collect(
			CompilerAnnotationHolder::getUnderlinedContext
		);
		return elements
			.flatCollect(IAntlrElement::getSurroundingElements)
			.distinct()
			.selectInstancesOf(AntlrRelationship.class)
			.reject((relationship) -> relationship.getCompilationUnit().orElseThrow().isGrafted())
			.select((relationship) -> underlinedContexts.anySatisfy(relationship::isThisReferencedIn))
			.collect((relationship) -> relationship.getAssociation().getSourceEnd().getTypeReference());
	}

	@Nonnull
	private static ImmutableList<IAntlrElement> getTypeClassReferences(@Nonnull ImmutableList<IAntlrElement> elements)
	{
		return elements
			.flatCollect(IAntlrElement::getSurroundingElements)
			.distinct()
			.selectInstancesOf(AntlrTypeMemberReferencePath.class)
			.collect(AntlrTypeMemberReferencePath::getClassReference);
	}

	@Nonnull
	private static ParserRuleContext getUnderlinedContext(@Nonnull IAntlrElement element)
	{
		return element instanceof AntlrNamedElement namedElement ?
			namedElement.getNameContext() :
			element.getElementContext();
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

	/**
	 * {@return a single-file source, unless the element was generated by an in-place macro or the error points at modifiers inferred by one}
	 * A generic error reporter cannot know statically whether it points into macro code, so this checks whether the element's compilation unit is grafted into the root compilation unit of its surrounding elements, and which compilation units the offending contexts come from.
	 */
	@Nonnull
	private SnippetSource getDefaultSnippetSource(
		@Nonnull IAntlrElement element,
		@Nonnull ImmutableList<IAntlrElement> surroundingElements,
		@Nonnull ImmutableList<ParserRuleContext> offendingContexts
	)
	{
		CompilationUnit compilationUnit = element.getCompilationUnit().get();
		if (!compilationUnit.isGrafted())
		{
			ListIterable<CompilationUnit> graftedCompilationUnits = this.inPlaceCompilationUnits.select((each) ->
				offendingContexts.anySatisfy(
					(ctx) -> ctx.getStart().getTokenSource() == each.getTokenStream().getTokenSource()
				)
			);
			return new SnippetSource(compilationUnit, compilationUnit, graftedCompilationUnits.toImmutableList());
		}

		MutableList<CompilationUnit> compilationUnits = IAntlrElement.getCompilationUnits(surroundingElements);
		MutableList<CompilationUnit> rootCompilationUnits = compilationUnits.reject(CompilationUnit::isGrafted);
		if (rootCompilationUnits.size() != 1)
		{
			throw new AssertionError(
				"Expected the surrounding elements of " +
					element +
					" to have one root compilation unit, but got " +
					rootCompilationUnits
			);
		}
		return new SnippetSource(
			rootCompilationUnits.getOnly(),
			compilationUnit,
			Lists.immutable.with(compilationUnit)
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
