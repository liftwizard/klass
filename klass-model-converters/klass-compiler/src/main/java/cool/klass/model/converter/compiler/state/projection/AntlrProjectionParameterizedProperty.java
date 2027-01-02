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
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AbstractAntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrClassifierReference;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.converter.compiler.state.property.AntlrParameterizedProperty;
import cool.klass.model.meta.domain.projection.AbstractProjectionElement.ProjectionChildBuilder;
import cool.klass.model.meta.domain.projection.AbstractProjectionParent;
import cool.klass.model.meta.domain.projection.AbstractProjectionParent.AbstractProjectionParentBuilder;
import cool.klass.model.meta.grammar.KlassParser.ClassifierReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionParameterizedPropertyContext;

// TODO: Support parameterized properties in projections
public class AntlrProjectionParameterizedProperty
	extends AntlrProjectionParent
	implements AntlrProjectionChild
{
	@Nonnull
	private final AntlrProjectionParent antlrProjectionParent;

	@Nonnull
	private final AntlrClassifier classifierState;

	@Nonnull
	private final AntlrParameterizedProperty parameterizedProperty;

	@Nonnull
	private Optional<AntlrClassifierReference> classifierQualifier = Optional.empty();

	public AntlrProjectionParameterizedProperty(
		@Nonnull ProjectionParameterizedPropertyContext elementContext,
		int ordinal,
		@Nonnull AntlrProjectionParent antlrProjectionParent,
		@Nonnull AntlrClassifier classifierState,
		@Nonnull AntlrParameterizedProperty parameterizedProperty
	)
	{
		super(elementContext, ordinal, AntlrClassifier.AMBIGUOUS);
		this.antlrProjectionParent = Objects.requireNonNull(antlrProjectionParent);
		this.classifierState = Objects.requireNonNull(classifierState);
		this.parameterizedProperty = Objects.requireNonNull(parameterizedProperty);
	}

	@Nonnull
	@Override
	public AntlrParameterizedProperty getReferencedDeclaration()
	{
		return this.parameterizedProperty;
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
	public AntlrClassifier getDeclaringClassifier()
	{
		return this.classifierState;
	}

	@Nullable
	@Override
	public ClassifierReferenceContext getClassifierReferenceContext()
	{
		return this.getElementContext().classifierReference();
	}

	@Override
	public void enterClassifierReference(@Nonnull AntlrClassifierReference classifierReference)
	{
		this.classifierQualifier = Optional.of(classifierReference);
	}

	@Nonnull
	@Override
	public Optional<AntlrClassifierReference> getClassifierQualifier()
	{
		return this.classifierQualifier;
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
