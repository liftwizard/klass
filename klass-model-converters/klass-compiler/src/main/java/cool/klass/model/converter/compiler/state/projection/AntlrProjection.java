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
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrClassifierReferenceOwner;
import cool.klass.model.converter.compiler.state.AntlrCompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrTopLevelElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.meta.domain.projection.AbstractProjectionElement.ProjectionChildBuilder;
import cool.klass.model.meta.domain.projection.ProjectionImpl.ProjectionBuilder;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionDeclarationContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrProjection
	extends AntlrProjectionParent
	implements AntlrTopLevelElement, AntlrClassifierReferenceOwner
{
	// <editor-fold desc="AMBIGUOUS">
	public static final AntlrProjection AMBIGUOUS = new AntlrProjection(
		new ProjectionDeclarationContext(AMBIGUOUS_PARENT, -1),
		-1,
		AntlrCompilationUnit.AMBIGUOUS,
		"ambiguous"
	)
	{
		@Nonnull
		@Override
		public IdentifierContext getNameContext()
		{
			return AMBIGUOUS_IDENTIFIER_CONTEXT;
		}

		@Override
		public String toString()
		{
			return AntlrProjection.class + ".AMBIGUOUS";
		}

		@Nonnull
		@Override
		public AntlrClassifier getClassifier()
		{
			return AntlrClassifier.AMBIGUOUS;
		}
	};
	// </editor-fold>

	// <editor-fold desc="NOT_FOUND">
	public static final AntlrProjection NOT_FOUND = new AntlrProjection(
		new ProjectionDeclarationContext(NOT_FOUND_PARENT, -1),
		-1,
		AntlrCompilationUnit.NOT_FOUND,
		"not found"
	)
	{
		@Nonnull
		@Override
		public IdentifierContext getNameContext()
		{
			return NOT_FOUND_IDENTIFIER_CONTEXT;
		}

		@Override
		public String toString()
		{
			return AntlrProjection.class + ".NOT_FOUND";
		}

		@Nonnull
		@Override
		public AntlrClassifier getClassifier()
		{
			return AntlrClassifier.NOT_FOUND;
		}
	};

	// </editor-fold>

	@Nonnull
	private final AntlrCompilationUnit compilationUnitState;

	private final String packageName;

	private AntlrClassifierReference classifierReference;

	@Nonnull
	private Optional<AntlrParameterDeclarationList> parameterDeclarationList = Optional.empty();

	private ProjectionBuilder projectionBuilder;

	public AntlrProjection(
		@Nonnull ProjectionDeclarationContext elementContext,
		int ordinal,
		@Nonnull AntlrCompilationUnit compilationUnitState,
		String packageName
	)
	{
		super(elementContext, ordinal);
		this.compilationUnitState = Objects.requireNonNull(compilationUnitState);
		this.packageName = Objects.requireNonNull(packageName);
	}

	@Override
	public void enterClassifierReference(@Nonnull AntlrClassifierReference classifierReference)
	{
		if (this.classifierReference != null)
		{
			throw new IllegalStateException();
		}
		this.classifierReference = Objects.requireNonNull(classifierReference);
	}

	public void enterParameterDeclarationList(@Nonnull AntlrParameterDeclarationList parameterDeclarationList)
	{
		this.parameterDeclarationList = Optional.of(parameterDeclarationList);
	}

	@Nonnull
	@Override
	public AntlrClassifier getClassifier()
	{
		return this.classifierReference.getReferencedDeclaration();
	}

	@Nonnull
	@Override
	public AntlrProjection getEnclosingProjection()
	{
		return this;
	}

	@Nonnull
	@Override
	public AntlrClassifierReference getClassifierReference()
	{
		return Objects.requireNonNull(this.classifierReference);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.compilationUnitState);
	}

	@Override
	public TokenRange getContextBefore()
	{
		return new TokenRange(
			this.getElementContext().getStart(),
			this.getElementContext().projectionBlock().getStart()
		);
	}

	@Nonnull
	@Override
	public IdentifierContext getNameContext()
	{
		return this.getElementContext().identifier();
	}

	@Nonnull
	@Override
	public ProjectionDeclarationContext getElementContext()
	{
		return (ProjectionDeclarationContext) super.getElementContext();
	}

	@Override
	protected Pattern getNamePattern()
	{
		return TYPE_NAME_PATTERN;
	}

	public ProjectionBuilder build()
	{
		if (this.projectionBuilder != null)
		{
			throw new IllegalStateException();
		}

		this.projectionBuilder = new ProjectionBuilder(
			(ProjectionDeclarationContext) this.elementContext,
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getNameContext(),
			this.packageName,
			this.getClassifier().getElementBuilder()
		);

		ImmutableList<ProjectionChildBuilder> children = this.children
			.collect(AntlrProjectionChild::build)
			.toImmutable();

		this.projectionBuilder.setChildBuilders(children);
		return this.projectionBuilder;
	}

	public void build2()
	{
		this.children.each(AntlrProjectionElement::build2);
	}

	@Nonnull
	@Override
	public ProjectionBuilder getElementBuilder()
	{
		return this.projectionBuilder;
	}

	// <editor-fold desc="Report Compiler Errors">
	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		super.reportErrors(compilerAnnotationHolder);

		// TODO: Move not-found and ambiguous error checking from compiler phase here for consistency
		if (this.getClassifier().isNotFound())
		{
			String message = "Projection type not found " + this.classifierReference;
			compilerAnnotationHolder.add("ERR_PRJ_NFD", message, this.classifierReference);
			return;
		}

		if (this.getClassifier().isAmbiguous())
		{
			return;
		}

		this.reportForwardReference(compilerAnnotationHolder);
		this.reportParameters(compilerAnnotationHolder);

		for (AntlrProjectionChild child : this.children)
		{
			child.reportErrors(compilerAnnotationHolder);
		}
	}

	protected void reportForwardReference(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.classifierReference.isForwardReference())
		{
			String message = String.format(
				"Projection '%s' has a forward reference to classifier '%s' on line %d, which is declared later in the source file '%s' on line %d.",
				this,
				this.getClassifier(),
				this.classifierReference.getElementContext().getStart().getLine(),
				this.getCompilationUnit().get(),
				this.getClassifier().getElementContext().getStart().getLine()
			);
			compilerAnnotationHolder.add(
				"ERR_FWD_REF",
				message,
				Lists.immutable.with(this.classifierReference),
				Lists.immutable.with(this.getClassifier())
			);
		}
	}

	// TODO: Support projections with parameters
	private void reportParameters(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.parameterDeclarationList.ifPresent((parameterDeclarationList) ->
		{
			String message = String.format(
				"Projection '%s' has parameters. Projections with parameters are not supported yet.",
				this
			);
			compilerAnnotationHolder.add("ERR_PRJ_PAR", message, parameterDeclarationList);
		});
	}
	// </editor-fold>
}
