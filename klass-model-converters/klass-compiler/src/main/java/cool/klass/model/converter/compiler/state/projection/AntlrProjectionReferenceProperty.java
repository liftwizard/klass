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

import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AbstractAntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrClassifierReference;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrReferenceProperty;
import cool.klass.model.meta.domain.projection.AbstractProjectionElement.ProjectionChildBuilder;
import cool.klass.model.meta.domain.projection.AbstractProjectionParent;
import cool.klass.model.meta.domain.projection.AbstractProjectionParent.AbstractProjectionParentBuilder;
import cool.klass.model.meta.domain.projection.ProjectionReferencePropertyImpl.ProjectionReferencePropertyBuilder;
import cool.klass.model.meta.grammar.KlassParser.ClassifierReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionReferencePropertyContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrProjectionReferenceProperty
	extends AntlrProjectionParent
	implements AntlrProjectionChild
{
	@Nonnull
	private final AntlrProjectionParent antlrProjectionParent;

	@Nonnull
	private final AntlrClassifier classifierState;

	@Nonnull
	private final AntlrReferenceProperty<?> referenceProperty;

	@Nonnull
	private Optional<AntlrClassifierReference> classifierQualifier = Optional.empty();

	private AntlrProjectionBlock block;

	private ProjectionReferencePropertyBuilder projectionReferencePropertyBuilder;

	public AntlrProjectionReferenceProperty(
		@Nonnull ProjectionReferencePropertyContext elementContext,
		int ordinal,
		@Nonnull AntlrClassifier classifier,
		@Nonnull AntlrProjectionParent antlrProjectionParent,
		@Nonnull AntlrClassifier classifierState,
		@Nonnull AntlrReferenceProperty<?> referenceProperty
	)
	{
		super(elementContext, ordinal, classifier);
		this.antlrProjectionParent = Objects.requireNonNull(antlrProjectionParent);
		this.classifierState = Objects.requireNonNull(classifierState);
		this.referenceProperty = Objects.requireNonNull(referenceProperty);
	}

	public void enterBlock(@Nonnull AntlrProjectionBlock block)
	{
		if (this.block != null)
		{
			throw new IllegalStateException();
		}
		this.block = Objects.requireNonNull(block);
	}

	@Nonnull
	@Override
	public AntlrReferenceProperty<?> getReferencedDeclaration()
	{
		return this.referenceProperty;
	}

	@Nonnull
	@Override
	public AntlrClassifier getDeclaringClassifier()
	{
		return this.classifierState;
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
		return this.getElementContext().referencePropertyReference().identifier();
	}

	@Nonnull
	@Override
	public ProjectionReferencePropertyContext getElementContext()
	{
		return (ProjectionReferencePropertyContext) super.getElementContext();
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
		return this.referenceProperty.getTypeReference();
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getClassifierPathElements()
	{
		return this.getPropertyPathElements(this.referenceProperty)
			.newWith(this)
			.newWith(this.getClassifierReference());
	}

	@Nonnull
	@Override
	public ProjectionReferencePropertyBuilder build()
	{
		if (this.projectionReferencePropertyBuilder != null)
		{
			throw new IllegalStateException();
		}

		this.projectionReferencePropertyBuilder = new ProjectionReferencePropertyBuilder(
			(ProjectionReferencePropertyContext) this.elementContext,
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getNameContext(),
			this.antlrProjectionParent.getElementBuilder(),
			this.classifierState.getElementBuilder(),
			this.referenceProperty.getElementBuilder()
		);

		ImmutableList<ProjectionChildBuilder> projectionMemberBuilders = this.children
			.collect(AntlrProjectionChild::build)
			.toImmutable();

		this.projectionReferencePropertyBuilder.setChildBuilders(projectionMemberBuilders);
		return this.projectionReferencePropertyBuilder;
	}

	@Override
	public void build2()
	{
		this.children.forEach(AntlrProjectionElement::build2);
	}

	@Nonnull
	@Override
	public AbstractProjectionParentBuilder<? extends AbstractProjectionParent> getElementBuilder()
	{
		return Objects.requireNonNull(this.projectionReferencePropertyBuilder);
	}

	@Nonnull
	@Override
	public AntlrProjectionParent getParent()
	{
		return this.antlrProjectionParent;
	}

	// <editor-fold desc="Report Compiler Errors">
	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		super.reportErrors(compilerAnnotationHolder);

		AntlrClassifier parentClassifier = this.antlrProjectionParent.getClassifier();
		if (parentClassifier.isError())
		{
			return;
		}

		if (this.isClassifierQualifierNotFound())
		{
			this.reportClassifierQualifierNotFound(compilerAnnotationHolder);
			return;
		}

		if (this.referenceProperty.isNotFound())
		{
			if (this.isParameterizedProperty())
			{
				this.reportParameterizedProperty(compilerAnnotationHolder);
				return;
			}

			AntlrDataTypeProperty<?> dataTypeProperty = parentClassifier.getDataTypePropertyByName(this.getName());

			if (dataTypeProperty.isNotFound())
			{
				parentClassifier.reportMemberNotFound(compilerAnnotationHolder, "ERR_PRP_NFD", this);
			}
			else if (!dataTypeProperty.isAmbiguous())
			{
				String message =
					"Nested projection nodes require a reference property, but found a data type property '%s.%s' with type '%s'.".formatted(
						parentClassifier,
						this,
						dataTypeProperty.getTypeName()
					);
				compilerAnnotationHolder.add(
					"ERR_PRP_TYP",
					message,
					this,
					Lists.immutable.with(this.block, dataTypeProperty.getDataTypeReference()),
					Lists.immutable
						.<IAntlrElement>with(this)
						.newWithAll(this.getPropertyPathElements(dataTypeProperty)),
					AnnotationSeverity.ERROR
				);
			}

			return;
		}

		if (this.referenceProperty.isAmbiguous())
		{
			return;
		}

		this.reportRedundantClassifierQualifier(compilerAnnotationHolder);
		this.reportPrivateProperty(compilerAnnotationHolder, this.referenceProperty);
		this.reportForwardReference(compilerAnnotationHolder);

		for (AntlrProjectionChild child : this.children)
		{
			child.reportErrors(compilerAnnotationHolder);
		}
	}

	private void reportRedundantClassifierQualifier(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrClassifier parentClassifier = this.antlrProjectionParent.getClassifier();
		AntlrReferenceProperty<?> parentResolvedProperty = parentClassifier.getReferencePropertyByName(this.getName());
		this.reportRedundantClassifierQualifier(
			compilerAnnotationHolder,
			this.getElementContext().classifierReference(),
			parentResolvedProperty == this.referenceProperty
		);
	}

	private void reportForwardReference(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.isForwardReference())
		{
			return;
		}

		String message = String.format(
			"Projection '%s' has a forward reference to property '%s' on line %d, which is declared later in the source file '%s' on line %d.",
			this.getEnclosingProjection(),
			this.referenceProperty,
			this.getElementContext().getStart().getLine(),
			this.getCompilationUnit().get(),
			this.referenceProperty.getElementContext().getStart().getLine()
		);
		compilerAnnotationHolder.add(
			"ERR_FWD_REF",
			message,
			Lists.immutable.with(this),
			this.getPropertyPathElements(this.referenceProperty)
		);
	}

	@Override
	public void reportNameErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		// Intentionally blank. Reference to a named element that gets its name checked.
	}

	// </editor-fold>

	@Nonnull
	@Override
	protected Pattern getNamePattern()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getNamePattern() not implemented yet"
		);
	}
}
