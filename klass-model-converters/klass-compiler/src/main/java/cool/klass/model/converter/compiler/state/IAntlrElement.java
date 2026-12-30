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

package cool.klass.model.converter.compiler.state;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;

public interface IAntlrElement
{
	@Nonnull
	ParserRuleContext getElementContext();

	@Nonnull
	Optional<AntlrElement> getMacroElement();

	@Nonnull
	Optional<IAntlrElement> getSurroundingElement();

	default <T extends IAntlrElement> Optional<T> getSurroundingElement(Class<T> elementClass)
	{
		if (elementClass.isInstance(this))
		{
			return Optional.of(elementClass.cast(this));
		}

		return this.getSurroundingElement().flatMap((surroundingElement) ->
			surroundingElement.getSurroundingElement(elementClass)
		);
	}

	/**
	 * Returns whether this element stands for a lookup that found conflicting declarations instead of one.
	 * The error that explains the conflict is reported where the declarations are, so a caller that gets an ambiguous element stays silent instead of reporting a second error.
	 */
	default boolean isAmbiguous()
	{
		return this.getElementContext().getParent() == AntlrElement.AMBIGUOUS_PARENT;
	}

	/**
	 * Returns whether this element stands for a lookup that found nothing.
	 * Nothing else reports the missing element, so a caller that gets a not-found element reports the error.
	 */
	default boolean isNotFound()
	{
		return this.getElementContext().getParent() == AntlrElement.NOT_FOUND_PARENT;
	}

	default boolean isError()
	{
		return this.isAmbiguous() || this.isNotFound();
	}

	@Nonnull
	default ImmutableList<IAntlrElement> getReferencedDeclarations()
	{
		return Lists.immutable.empty();
	}

	default boolean isReference()
	{
		return this.getReferencedDeclarations().notEmpty();
	}

	default boolean isDeclaration()
	{
		return false;
	}

	default boolean isTopLevelDeclarationOf(@Nonnull IAntlrElement element)
	{
		return false;
	}

	@Nonnull
	default ParserRuleContext getUnderlinedContext()
	{
		return this.getElementContext();
	}

	@Nonnull
	default ImmutableList<IAntlrElement> getClassReferences(
		@Nonnull ImmutableList<ParserRuleContext> underlinedContexts
	)
	{
		return Lists.immutable.empty();
	}

	@Nonnull
	default ImmutableList<IAntlrElement> getElementsShownTogether()
	{
		return Lists.immutable.empty();
	}

	@Nonnull
	default ImmutableList<IAntlrElement> getShownElements()
	{
		ImmutableList<IAntlrElement> surroundingElements = this.getSurroundingElements();
		return surroundingElements
			.newWithAll(surroundingElements.flatCollect(IAntlrElement::getElementsShownTogether))
			.distinct();
	}

	@Nonnull
	default ImmutableList<IAntlrElement> getSurroundingElements()
	{
		MutableList<IAntlrElement> result = Lists.mutable.empty();
		this.gatherSurroundingElements(result);
		return result.toImmutable();
	}

	default void gatherSurroundingElements(@Nonnull MutableList<IAntlrElement> result)
	{
		result.add(this);
		this.getSurroundingElement().ifPresent((element) -> element.gatherSurroundingElements(result));
	}

	default boolean isContext()
	{
		return false;
	}

	@Nonnull
	Optional<CompilationUnit> getCompilationUnit();

	/**
	 * {@return the distinct compilation units of the elements, in encounter order, skipping elements without one}
	 */
	@Nonnull
	static MutableList<CompilationUnit> getCompilationUnits(@Nonnull RichIterable<? extends IAntlrElement> elements)
	{
		return elements
			.asLazy()
			.collect(IAntlrElement::getCompilationUnit)
			.select(Optional::isPresent)
			.collect(Optional::get)
			.toList()
			.distinct();
	}

	/**
	 * {@return the compilation unit this element is drawn in, which for an in-place macro's element is the one it is grafted into}
	 */
	@Nonnull
	default CompilationUnit getRootCompilationUnit()
	{
		return IAntlrElement.getCompilationUnits(this.getSurroundingElements().newWith(this))
			.reject(CompilationUnit::isGrafted)
			.getOnly();
	}

	default TokenRange getContextBefore()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getContextBefore() not implemented yet"
		);
	}

	default Optional<TokenRange> getContextAfter()
	{
		// This makes the default implementation throw, but still not need overrides just to return null
		this.getContextBefore();
		return Optional.empty();
	}

	default TokenRange getEntireContext()
	{
		return new TokenRange(this.getElementContext().getStart(), this.getElementContext().getStop());
	}

	default void reportAuditErrors(
		CompilerAnnotationHolder compilerAnnotationHolder,
		ListIterable<AntlrModifier> modifiers,
		IAntlrElement element
	)
	{
		ImmutableList<AntlrModifier> offendingModifiers = modifiers
			.select((modifier) -> modifier.isAudit() || modifier.isUser())
			.toImmutable();
		if (offendingModifiers.isEmpty())
		{
			return;
		}

		String message = String.format(
			"Modifiers %s require one 'user' class in the domain model.",
			offendingModifiers.collect(AntlrModifier::getKeyword)
		);
		compilerAnnotationHolder.add(
			"ERR_ADT_MOD",
			message,
			element,
			offendingModifiers.collect(AntlrElement::getElementContext)
		);
	}
}
