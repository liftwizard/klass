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
import java.util.regex.Pattern;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrIdentifierElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrReferenceProperty;
import cool.klass.model.converter.compiler.state.value.AntlrReferencePropertyReference;
import cool.klass.model.meta.domain.projection.ProjectionImpl.ProjectionBuilder;
import cool.klass.model.meta.domain.projection.ProjectionProjectionReferenceImpl.ProjectionProjectionReferenceBuilder;
import cool.klass.model.meta.grammar.KlassParser.ClassifierReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionProjectionReferenceContext;
import org.eclipse.collections.api.factory.Lists;

public class AntlrProjectionProjectionReference
	extends AntlrIdentifierElement
	implements AntlrReferencePropertyReferenceOwner
{
	@Nonnull
	private final AntlrProjectionParent antlrProjectionParent;

	@Nonnull
	private final AntlrClassifier classifierState;

	private AntlrReferencePropertyReference referencePropertyReference;

	private AntlrProjectionReference projectionReference;

	private ProjectionProjectionReferenceBuilder projectionProjectionReferenceBuilder;

	public AntlrProjectionProjectionReference(
		@Nonnull ProjectionProjectionReferenceContext elementContext,
		int ordinal,
		@Nonnull IdentifierContext nameContext,
		@Nonnull AntlrProjectionParent antlrProjectionParent,
		@Nonnull AntlrClassifier classifierState
	)
	{
		super(elementContext, ordinal, nameContext);
		this.antlrProjectionParent = Objects.requireNonNull(antlrProjectionParent);
		this.classifierState = Objects.requireNonNull(classifierState);
	}

	@Override
	public void enterReferencePropertyReference(@Nonnull AntlrReferencePropertyReference referencePropertyReference)
	{
		if (this.referencePropertyReference != null)
		{
			throw new IllegalStateException();
		}
		this.referencePropertyReference = Objects.requireNonNull(referencePropertyReference);
	}

	public void enterProjectionReference(@Nonnull AntlrProjectionReference projectionReference)
	{
		if (this.projectionReference != null)
		{
			throw new IllegalStateException();
		}
		this.projectionReference = Objects.requireNonNull(projectionReference);
	}

	@Nonnull
	@Override
	public AntlrClassifier getDeclaringClassifier()
	{
		return this.classifierState;
	}

	@Nonnull
	@Override
	public AntlrReferenceProperty<?> getReferencedDeclaration()
	{
		return this.referencePropertyReference.getReferencedDeclaration();
	}

	@Nonnull
	@Override
	public ProjectionProjectionReferenceContext getElementContext()
	{
		return (ProjectionProjectionReferenceContext) super.getElementContext();
	}

	@Nullable
	@Override
	public ClassifierReferenceContext getClassifierReferenceContext()
	{
		return this.getElementContext().classifierReference();
	}

	@Override
	public boolean isContext()
	{
		return true;
	}

	@Override
	public TokenRange getContextBefore()
	{
		return this.getEntireContext();
	}

	@Nonnull
	@Override
	public ProjectionProjectionReferenceBuilder build()
	{
		if (this.projectionProjectionReferenceBuilder != null)
		{
			throw new IllegalStateException();
		}

		this.projectionProjectionReferenceBuilder = new ProjectionProjectionReferenceBuilder(
			(ProjectionProjectionReferenceContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getNameContext(),
			this.antlrProjectionParent.getElementBuilder(),
			this.classifierState.getElementBuilder(),
			this.referencePropertyReference.getReferencedDeclaration().getElementBuilder()
		);

		return this.projectionProjectionReferenceBuilder;
	}

	@Override
	public void build2()
	{
		ProjectionBuilder referencedProjectionBuilder = this.projectionReference
			.getReferencedDeclaration()
			.getElementBuilder();
		this.projectionProjectionReferenceBuilder.setReferencedProjectionBuilder(referencedProjectionBuilder);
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

		if (
			this.projectionReference.getReferencedDeclaration().isAmbiguous() ||
			this.referencePropertyReference.getReferencedDeclaration().isAmbiguous()
		)
		{
			return;
		}

		if (this.referencePropertyReference.getReferencedDeclaration().isNotFound())
		{
			if (this.isParameterizedProperty())
			{
				this.reportParameterizedProperty(compilerAnnotationHolder);
				return;
			}

			AntlrDataTypeProperty<?> dataTypeProperty = parentClassifier.getDataTypePropertyByName(this.getName());
			if (dataTypeProperty.isNotFound())
			{
				parentClassifier.reportMemberNotFound(
					compilerAnnotationHolder,
					"ERR_PPR_NFD",
					this,
					this.getNameContext()
				);
			}
			else if (this.projectionReference.getReferencedDeclaration().isNotFound())
			{
				this.reportProjectionNotFound(compilerAnnotationHolder);
			}
			else if (!dataTypeProperty.isAmbiguous())
			{
				String message =
					"Projection reference '%s' requires a reference property, but found a data type property '%s.%s' with type '%s'.".formatted(
						this.projectionReference.getReferencedDeclaration(),
						parentClassifier,
						this,
						dataTypeProperty.getTypeName()
					);

				compilerAnnotationHolder.add(
					"ERR_PPR_TYP",
					message,
					this,
					Lists.immutable.with(this.projectionReference, dataTypeProperty.getDataTypeReference()),
					Lists.immutable
						.<IAntlrElement>with(this)
						.newWithAll(this.getPropertyPathElements(dataTypeProperty)),
					AnnotationSeverity.ERROR
				);
			}
		}
		else if (this.projectionReference.getReferencedDeclaration().isNotFound())
		{
			this.reportProjectionNotFound(compilerAnnotationHolder);
		}
		else
		{
			this.reportRedundantClassifierQualifier(compilerAnnotationHolder);
			this.reportPrivateProperty(
				compilerAnnotationHolder,
				this.referencePropertyReference.getReferencedDeclaration()
			);
			this.reportTypeMismatch(compilerAnnotationHolder);
			this.reportForwardReference(compilerAnnotationHolder);
		}
	}

	private void reportProjectionNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format("Not found: '%s'.", this.getElementContext().projectionReference().getText());
		compilerAnnotationHolder.add("ERR_PPR_NFD", message, this, this.getElementContext().projectionReference());
	}

	private void reportRedundantClassifierQualifier(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrClassifier parentClassifier = this.antlrProjectionParent.getClassifier();
		AntlrReferenceProperty<?> parentResolvedProperty = parentClassifier.getReferencePropertyByName(this.getName());
		this.reportRedundantClassifierQualifier(
			compilerAnnotationHolder,
			this.getElementContext().classifierReference(),
			parentResolvedProperty == this.referencePropertyReference.getReferencedDeclaration()
		);
	}

	private void reportTypeMismatch(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (
			this.referencePropertyReference.getReferencedDeclaration().getType() ==
				this.projectionReference.getReferencedDeclaration().getClassifier() ||
			this.referencePropertyReference
				.getReferencedDeclaration()
				.getType()
				.isSubTypeOf(this.projectionReference.getReferencedDeclaration().getClassifier())
		)
		{
			return;
		}

		String message = String.format(
			"Type mismatch: '%s' has type '%s' but '%s' has type '%s'.",
			this.referencePropertyReference.getReferencedDeclaration(),
			this.referencePropertyReference.getReferencedDeclaration().getType(),
			this.projectionReference.getReferencedDeclaration(),
			this.projectionReference.getReferencedDeclaration().getClassifier()
		);
		compilerAnnotationHolder.add(
			"ERR_PRR_KLS",
			message,
			this,
			Lists.immutable.with(
				this.referencePropertyReference.getReferencedDeclaration().getTypeReference(),
				this.projectionReference.getReferencedDeclaration().getClassifierReference()
			),
			this.getPropertyPathElements(this.referencePropertyReference.getReferencedDeclaration()).newWithAll(
				Lists.immutable.with(
					this,
					this.projectionReference,
					this.projectionReference.getReferencedDeclaration()
				)
			),
			AnnotationSeverity.ERROR
		);
	}

	private void reportForwardReference(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (
			!this.referencePropertyReference.getReferencedDeclaration().isToOneRequired() ||
			!this.isForwardReference(this.projectionReference.getReferencedDeclaration())
		)
		{
			return;
		}

		if (
			this.referencePropertyReference.getReferencedDeclaration() instanceof AntlrAssociationEnd associationEnd &&
			associationEnd.isOwned()
		)
		{
			return;
		}

		String message = String.format(
			"Projection '%s' has a forward reference to projection '%s' on line %d, which is declared later in the source file '%s' on line %d.",
			this.getEnclosingProjection(),
			this.projectionReference.getReferencedDeclaration(),
			this.projectionReference.getElementContext().getStart().getLine(),
			this.getCompilationUnit().get(),
			this.projectionReference.getReferencedDeclaration().getElementContext().getStart().getLine()
		);
		compilerAnnotationHolder.add(
			"ERR_FWD_REF",
			message,
			Lists.immutable.with(this.projectionReference),
			Lists.immutable.with(this, this.projectionReference.getReferencedDeclaration())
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
