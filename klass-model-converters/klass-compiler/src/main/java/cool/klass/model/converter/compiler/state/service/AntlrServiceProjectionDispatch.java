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
import cool.klass.model.meta.domain.service.ServiceProjectionDispatchImpl.ServiceProjectionDispatchBuilder;
import cool.klass.model.meta.grammar.KlassParser.ArgumentListContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ServiceProjectionDispatchContext;
import org.eclipse.collections.api.factory.Lists;

public class AntlrServiceProjectionDispatch
	extends AntlrElement
{
	@Nonnull
	private final AntlrService service;

	@Nonnull
	private final AntlrProjection projection;

	private AntlrProjectionReference projectionReference;

	private ServiceProjectionDispatchBuilder elementBuilder;

	public AntlrServiceProjectionDispatch(
		@Nonnull ServiceProjectionDispatchContext elementContext,
		@Nonnull AntlrService service,
		@Nonnull AntlrProjection projection
	)
	{
		super(elementContext);
		this.service = Objects.requireNonNull(service);
		this.projection = Objects.requireNonNull(projection);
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

	@Nonnull
	public AntlrProjection getProjection()
	{
		return this.projection;
	}

	public void enterProjectionReference(@Nonnull AntlrProjectionReference projectionReference)
	{
		if (this.projectionReference != null)
		{
			throw new AssertionError();
		}
		this.projectionReference = Objects.requireNonNull(projectionReference);
	}

	// <editor-fold desc="Report Compiler Errors">
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.projection.isNotFound())
		{
			ProjectionReferenceContext reference = this.getElementContext().projectionReference();

			compilerAnnotationHolder.add(
				"ERR_SER_PRJ",
				String.format("Cannot find projection '%s'", reference.getText()),
				this,
				reference
			);
		}

		AntlrClassifier projectionClassifier = this.projection.getClassifier();
		if (projectionClassifier == AntlrClass.NOT_FOUND || projectionClassifier == AntlrClass.AMBIGUOUS)
		{
			throw new AssertionError();
		}

		if (projectionClassifier.isError())
		{
			return;
		}

		AntlrClass serviceGroupKlass = this.service.getUrl().getServiceGroup().getKlass();
		if (serviceGroupKlass.isError())
		{
			return;
		}

		if (serviceGroupKlass != projectionClassifier && !serviceGroupKlass.isSubTypeOf(projectionClassifier))
		{
			String error = String.format(
				"Expected projection referencing '%s' but projection '%s' references '%s'.",
				serviceGroupKlass.getName(),
				this.projection.getName(),
				projectionClassifier.getName()
			);
			compilerAnnotationHolder.add("ERR_SRV_PRJ", error, this, this.getElementContext().projectionReference());
		}

		this.reportForwardReference(compilerAnnotationHolder);
		this.reportArguments(compilerAnnotationHolder);
	}

	private void reportForwardReference(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.isForwardReference(this.projection))
		{
			return;
		}

		AntlrServiceGroup serviceGroup = this.service.getUrl().getServiceGroup();
		String message = String.format(
			"Service group '%s' is declared on line %d and has a forward reference to projection '%s' which is declared later in the source file '%s' on line %d.",
			serviceGroup,
			serviceGroup.getElementContext().getStart().getLine(),
			this.projection.getName(),
			this.getCompilationUnit().get().getSourceName(),
			this.projection.getElementContext().getStart().getLine()
		);
		compilerAnnotationHolder.add(
			"ERR_FWD_REF",
			message,
			Lists.immutable.with(this.projectionReference),
			Lists.immutable.with(this.projection)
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
				this.projection.getName()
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
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.projection.getElementBuilder()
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
