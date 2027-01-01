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
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrReferenceProperty;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
import cool.klass.model.meta.domain.projection.ProjectionDataTypePropertyImpl.ProjectionDataTypePropertyBuilder;
import cool.klass.model.meta.grammar.KlassParser.ClassifierReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionPrimitiveMemberContext;
import org.eclipse.collections.api.factory.Lists;

public class AntlrProjectionDataTypeProperty
	extends AntlrIdentifierElement
	implements AntlrProjectionChild
{
	@Nonnull
	private final String headerText;

	@Nonnull
	private final AntlrProjectionParent antlrProjectionParent;

	@Nonnull
	private final AntlrClassifier classifier;

	private AntlrDataTypePropertyReference dataTypePropertyReference;

	private AntlrProjectionHeader header;

	private ProjectionDataTypePropertyBuilder projectionDataTypePropertyBuilder;

	public AntlrProjectionDataTypeProperty(
		@Nonnull ProjectionPrimitiveMemberContext elementContext,
		int ordinal,
		@Nonnull IdentifierContext nameContext,
		@Nonnull String headerText,
		@Nonnull AntlrProjectionParent antlrProjectionParent,
		@Nonnull AntlrClassifier classifier
	)
	{
		super(elementContext, ordinal, nameContext);
		this.antlrProjectionParent = Objects.requireNonNull(antlrProjectionParent);
		this.headerText = Objects.requireNonNull(headerText);
		this.classifier = Objects.requireNonNull(classifier);
	}

	public void enterDataTypePropertyReference(@Nonnull AntlrDataTypePropertyReference dataTypePropertyReference)
	{
		if (this.dataTypePropertyReference != null)
		{
			throw new IllegalStateException();
		}
		this.dataTypePropertyReference = Objects.requireNonNull(dataTypePropertyReference);
	}

	public void enterHeader(@Nonnull AntlrProjectionHeader header)
	{
		if (this.header != null)
		{
			throw new IllegalStateException();
		}
		this.header = Objects.requireNonNull(header);
	}

	@Nonnull
	@Override
	public AntlrDataTypeProperty<?> getReferencedDeclaration()
	{
		return this.dataTypePropertyReference.getReferencedDeclaration();
	}

	@Nonnull
	@Override
	public AntlrClassifier getDeclaringClassifier()
	{
		return this.classifier;
	}

	@Nonnull
	@Override
	public ProjectionDataTypePropertyBuilder build()
	{
		if (this.projectionDataTypePropertyBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.projectionDataTypePropertyBuilder = new ProjectionDataTypePropertyBuilder(
			(ProjectionPrimitiveMemberContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getNameContext(),
			this.header.getElementContext(),
			this.headerText,
			this.antlrProjectionParent.getElementBuilder(),
			this.classifier.getElementBuilder(),
			this.dataTypePropertyReference.getReferencedDeclaration().getElementBuilder()
		);
		return this.projectionDataTypePropertyBuilder;
	}

	@Override
	public void build2()
	{
		// Deliberately empty
	}

	@Override
	@Nonnull
	public ProjectionPrimitiveMemberContext getElementContext()
	{
		return (ProjectionPrimitiveMemberContext) this.elementContext;
	}

	@Nullable
	@Override
	public ClassifierReferenceContext getClassifierReferenceContext()
	{
		return this.getElementContext().classifierReference();
	}

	@Override
	@Nonnull
	public ProjectionDataTypePropertyBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.projectionDataTypePropertyBuilder);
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
	public AntlrProjectionParent getParent()
	{
		return this.antlrProjectionParent;
	}

	// <editor-fold desc="Report Compiler Errors">
	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.headerText.trim().isEmpty())
		{
			compilerAnnotationHolder.add("ERR_PRJ_HDR", "Empty header string.", this, this.header.getElementContext());
		}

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

		if (this.dataTypePropertyReference.getReferencedDeclaration().isNotFound())
		{
			if (this.isParameterizedProperty())
			{
				this.reportParameterizedProperty(compilerAnnotationHolder);
				return;
			}

			AntlrReferenceProperty<?> referenceProperty = parentClassifier.getReferencePropertyByName(this.getName());
			if (referenceProperty.isNotFound())
			{
				parentClassifier.reportMemberNotFound(
					compilerAnnotationHolder,
					"ERR_PRJ_DTP",
					this,
					this.getNameContext()
				);
			}
			else if (!referenceProperty.isAmbiguous())
			{
				String message =
					"Leaf projection nodes require a data type property, but found a reference property '%s.%s' with type '%s'".formatted(
						parentClassifier,
						referenceProperty.getName(),
						referenceProperty.getTypeName()
					);
				compilerAnnotationHolder.add(
					"ERR_PRJ_TYP",
					message,
					this,
					Lists.immutable.with(this.header, referenceProperty.getTypeReference()),
					Lists.immutable
						.<IAntlrElement>with(this)
						.newWithAll(this.getPropertyPathElements(referenceProperty)),
					AnnotationSeverity.ERROR
				);
			}
		}

		this.reportRedundantClassifierQualifier(compilerAnnotationHolder);
		this.reportPrivateProperty(compilerAnnotationHolder, this.dataTypePropertyReference.getReferencedDeclaration());
		this.reportTemporalRangeProperty(compilerAnnotationHolder);
		this.reportForwardReference(compilerAnnotationHolder);
	}

	private void reportRedundantClassifierQualifier(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrClassifier parentClassifier = this.antlrProjectionParent.getClassifier();
		AntlrDataTypeProperty<?> parentResolvedProperty = parentClassifier.getDataTypePropertyByName(this.getName());
		this.reportRedundantClassifierQualifier(
			compilerAnnotationHolder,
			this.getElementContext().classifierReference(),
			parentResolvedProperty == this.dataTypePropertyReference.getReferencedDeclaration()
		);
	}

	private void reportTemporalRangeProperty(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.dataTypePropertyReference.getReferencedDeclaration().getType() == AntlrPrimitiveType.TEMPORAL_RANGE)
		{
			String message = String.format(
				"Projection '%s' includes temporal range property '%s'.",
				this.getEnclosingProjection(),
				this.dataTypePropertyReference.getReferencedDeclaration()
			);
			compilerAnnotationHolder.add(
				"ERR_PRJ_TMP",
				message,
				Lists.immutable.<IAntlrElement>with(
					this,
					this.dataTypePropertyReference.getReferencedDeclaration().getDataTypeReference()
				),
				this.getPropertyPathElements(this.dataTypePropertyReference.getReferencedDeclaration())
			);
		}
	}

	private void reportForwardReference(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.isForwardReference(this.dataTypePropertyReference.getReferencedDeclaration()))
		{
			return;
		}

		String message = String.format(
			"Projection '%s' has a forward reference to property '%s' on line %d, which is declared later in the source file '%s' on line %d.",
			this.getEnclosingProjection(),
			this.dataTypePropertyReference.getReferencedDeclaration(),
			this.getElementContext().getStart().getLine(),
			this.getCompilationUnit().get(),
			this.dataTypePropertyReference.getReferencedDeclaration().getElementContext().getStart().getLine()
		);
		compilerAnnotationHolder.add(
			"ERR_FWD_REF",
			message,
			Lists.immutable.with(this),
			this.getPropertyPathElements(this.dataTypePropertyReference.getReferencedDeclaration())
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
