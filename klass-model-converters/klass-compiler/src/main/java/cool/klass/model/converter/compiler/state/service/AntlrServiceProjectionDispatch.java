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

package cool.klass.model.converter.compiler.state.service;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.converter.compiler.state.projection.AntlrProjection;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionReference;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionReferenceOwner;
import cool.klass.model.meta.domain.service.ServiceProjectionDispatchImpl.ServiceProjectionDispatchBuilder;
import cool.klass.model.meta.grammar.KlassParser.ArgumentListContext;
import cool.klass.model.meta.grammar.KlassParser.ServiceProjectionDispatchContext;
import org.eclipse.collections.api.factory.Lists;

public class AntlrServiceProjectionDispatch
	extends AntlrElement
	implements AntlrProjectionReferenceOwner
{
	@Nonnull
	private final AntlrService service;

	private AntlrProjectionReference projectionReference;

	@Nonnull
	private Optional<AntlrArgumentList> argumentList = Optional.empty();

	private ServiceProjectionDispatchBuilder elementBuilder;

	public AntlrServiceProjectionDispatch(
		@Nonnull ServiceProjectionDispatchContext elementContext,
		@Nonnull AntlrService service
	)
	{
		super(elementContext);
		this.service = Objects.requireNonNull(service);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.service);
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

	@Override
	public void enterProjectionReference(@Nonnull AntlrProjectionReference projectionReference)
	{
		if (this.projectionReference != null)
		{
			throw new AssertionError();
		}
		this.projectionReference = Objects.requireNonNull(projectionReference);
	}

	public void enterArgumentList(@Nonnull AntlrArgumentList argumentList)
	{
		this.argumentList = Optional.of(argumentList);
	}

	// <editor-fold desc="Report Compiler Errors">
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrProjection projection = this.projectionReference.getReferencedDeclaration();
		if (projection.isNotFound())
		{
			String message = String.format("Cannot find projection '%s'", this.projectionReference);
			compilerAnnotationHolder.add("ERR_SER_PRJ", message, this.projectionReference);
		}

		AntlrClassifier projectionClassifier = projection.getClassifier();
		if (projectionClassifier == AntlrClass.NOT_FOUND || projectionClassifier == AntlrClass.AMBIGUOUS)
		{
			throw new AssertionError();
		}

		if (projectionClassifier.isError())
		{
			return;
		}

		AntlrClass serviceGroupKlass = this.service
			.getUrl()
			.getServiceGroup()
			.getClassReference()
			.getReferencedDeclaration();
		if (serviceGroupKlass.isError())
		{
			return;
		}

		if (serviceGroupKlass != projectionClassifier && !serviceGroupKlass.isSubTypeOf(projectionClassifier))
		{
			String error = String.format(
				"Expected projection referencing '%s' but projection '%s' references '%s'.",
				serviceGroupKlass,
				projection,
				projectionClassifier
			);
			compilerAnnotationHolder.add("ERR_SRV_PRJ", error, this.projectionReference);
		}

		this.reportForwardReference(compilerAnnotationHolder);
		this.reportArguments(compilerAnnotationHolder);
	}

	private void reportForwardReference(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.projectionReference.isForwardReference())
		{
			return;
		}

		AntlrProjection projection = this.projectionReference.getReferencedDeclaration();

		String message = String.format(
			"Service group '%s' has a forward reference to projection '%s' on line %d, which is declared later in the source file '%s' on line %d.",
			this.service.getUrl().getServiceGroup(),
			projection,
			this.projectionReference.getElementContext().getStart().getLine(),
			this.getCompilationUnit().get(),
			projection.getElementContext().getStart().getLine()
		);
		compilerAnnotationHolder.add(
			"ERR_FWD_REF",
			message,
			Lists.immutable.with(this.projectionReference),
			Lists.immutable.with(projection)
		);
	}

	public boolean hasArguments()
	{
		ArgumentListContext argumentList = this.getElementContext().argumentList();
		return argumentList != null && !argumentList.argument().isEmpty();
	}

	// TODO: Support projections with parameters
	private void reportArguments(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.hasArguments())
		{
			String message = String.format(
				"Service passes arguments to projection '%s'. Projections with parameters are not supported yet.",
				this.projectionReference.getReferencedDeclaration()
			);
			compilerAnnotationHolder.add("ERR_SRV_ARG", message, this, this.getElementContext().argumentList());
		}
	}

	// </editor-fold>

	@Nonnull
	@Override
	public ServiceProjectionDispatchContext getElementContext()
	{
		return (ServiceProjectionDispatchContext) super.getElementContext();
	}

	@Nonnull
	public ServiceProjectionDispatchBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.elementBuilder = new ServiceProjectionDispatchBuilder(
			(ServiceProjectionDispatchContext) this.elementContext,
			this.getSourceCodeBuilder(),
			this.projectionReference.getReferencedDeclaration().getElementBuilder()
		);
		return this.elementBuilder;
	}

	@Override
	@Nonnull
	public ServiceProjectionDispatchBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}
}
