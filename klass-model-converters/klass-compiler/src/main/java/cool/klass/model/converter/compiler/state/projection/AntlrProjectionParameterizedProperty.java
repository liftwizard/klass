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

package cool.klass.model.converter.compiler.state.projection;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AbstractAntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrClassifierReference;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.converter.compiler.state.value.AntlrParameterizedPropertyReference;
import cool.klass.model.meta.domain.projection.AbstractProjectionElement.ProjectionChildBuilder;
import cool.klass.model.meta.domain.projection.AbstractProjectionParent;
import cool.klass.model.meta.domain.projection.AbstractProjectionParent.AbstractProjectionParentBuilder;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionParameterizedPropertyContext;

// TODO: Support parameterized properties in projections
public class AntlrProjectionParameterizedProperty
	extends AntlrProjectionParent
	implements AntlrProjectionChild
{
	@Nonnull
	private final AntlrProjectionParent antlrProjectionParent;

	private Optional<AntlrClassifierReference> declaringClassifierReference = Optional.empty();

	private AntlrParameterizedPropertyReference parameterizedPropertyReference;

	public AntlrProjectionParameterizedProperty(
		@Nonnull ProjectionParameterizedPropertyContext elementContext,
		int ordinal,
		@Nonnull AntlrProjectionParent antlrProjectionParent
	)
	{
		super(elementContext, ordinal);
		this.antlrProjectionParent = Objects.requireNonNull(antlrProjectionParent);
	}

	@Override
	public void enterClassifierReference(@Nonnull AntlrClassifierReference classifierReference)
	{
		if (this.declaringClassifierReference.isPresent())
		{
			throw new IllegalStateException();
		}
		this.declaringClassifierReference = Optional.of(classifierReference);
	}

	public void enterParameterizedPropertyReference(
		@Nonnull AntlrParameterizedPropertyReference parameterizedPropertyReference
	)
	{
		if (this.parameterizedPropertyReference != null)
		{
			throw new IllegalStateException();
		}
		this.parameterizedPropertyReference = Objects.requireNonNull(parameterizedPropertyReference);
	}

	@Nonnull
	@Override
	public AntlrClassifier getClassifier()
	{
		return AntlrClassifier.AMBIGUOUS;
	}

	@Nonnull
	@Override
	public AntlrParameterizedPropertyReference getPropertyReference()
	{
		return this.parameterizedPropertyReference;
	}

	@Override
	public boolean isContext()
	{
		return true;
	}

	@Override
	public TokenRange getContextBefore()
	{
		return new TokenRange(
			this.getElementContext().getStart(),
			this.getElementContext().projectionBlock().getStart()
		);
	}

	@Override
	public Optional<TokenRange> getContextAfter()
	{
		return Optional.of(
			new TokenRange(
				this.getElementContext().projectionBlock().getStop(),
				this.getElementContext().PUNCTUATION_COMMA().getSymbol()
			)
		);
	}

	@Nonnull
	@Override
	public IdentifierContext getNameContext()
	{
		return this.getElementContext().parameterizedPropertyReference().identifier();
	}

	@Nonnull
	@Override
	public ProjectionParameterizedPropertyContext getElementContext()
	{
		return (ProjectionParameterizedPropertyContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public AntlrProjectionParent getParent()
	{
		return this.antlrProjectionParent;
	}

	@Nonnull
	@Override
	public Optional<AntlrClassifierReference> getDeclaringClassifierReference()
	{
		return this.declaringClassifierReference;
	}

	@Nonnull
	@Override
	public AntlrProjection getEnclosingProjection()
	{
		return this.getParent().getEnclosingProjection();
	}

	@Nonnull
	@Override
	public AbstractAntlrClassifierReference<?, ?, ?> getClassifierReference()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getClassifierReference() not implemented yet"
		);
	}

	@Nonnull
	@Override
	public ProjectionChildBuilder build()
	{
		throw new UnsupportedOperationException(this.getClass().getSimpleName() + ".build() not implemented yet");
	}

	@Override
	public void build2()
	{
		throw new UnsupportedOperationException(this.getClass().getSimpleName() + ".build2() not implemented yet");
	}

	@Nonnull
	@Override
	public AbstractProjectionParentBuilder<? extends AbstractProjectionParent> getElementBuilder()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getElementBuilder() not implemented yet"
		);
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportParameterizedProperty(compilerAnnotationHolder);
	}

	@Nonnull
	@Override
	protected Pattern getNamePattern()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getNamePattern() not implemented yet"
		);
	}
}
