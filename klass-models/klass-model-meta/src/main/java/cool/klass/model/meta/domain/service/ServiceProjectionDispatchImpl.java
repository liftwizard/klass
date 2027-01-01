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

package cool.klass.model.meta.domain.service;

import java.util.Objects;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.meta.domain.AbstractElement;
import cool.klass.model.meta.domain.api.source.SourceCode;
import cool.klass.model.meta.domain.api.source.SourceCode.SourceCodeBuilder;
import cool.klass.model.meta.domain.api.source.service.ServiceProjectionDispatchWithSourceCode;
import cool.klass.model.meta.domain.projection.ProjectionImpl;
import cool.klass.model.meta.domain.projection.ProjectionImpl.ProjectionBuilder;
import cool.klass.model.meta.grammar.KlassParser.ServiceProjectionDispatchContext;

public final class ServiceProjectionDispatchImpl
	extends AbstractElement
	implements ServiceProjectionDispatchWithSourceCode
{
	@Nonnull
	private final ProjectionImpl projection;

	private ServiceProjectionDispatchImpl(
		@Nonnull ServiceProjectionDispatchContext elementContext,
		@Nullable SourceCode sourceCode,
		@Nonnull ProjectionImpl projection
	)
	{
		super(elementContext, sourceCode);
		this.projection = Objects.requireNonNull(projection);
	}

	@Nonnull
	@Override
	public ServiceProjectionDispatchContext getElementContext()
	{
		return (ServiceProjectionDispatchContext) super.getElementContext();
	}

	@Override
	@Nonnull
	public ProjectionImpl getProjection()
	{
		return this.projection;
	}

	public static final class ServiceProjectionDispatchBuilder
		extends ElementBuilder<ServiceProjectionDispatchImpl>
	{
		@Nonnull
		private final ProjectionBuilder projectionBuilder;

		public ServiceProjectionDispatchBuilder(
			@Nonnull ServiceProjectionDispatchContext elementContext,
			@Nullable SourceCodeBuilder sourceCode,
			@Nonnull ProjectionBuilder projectionBuilder
		)
		{
			super(elementContext, sourceCode);
			this.projectionBuilder = Objects.requireNonNull(projectionBuilder);
		}

		@Override
		@Nonnull
		protected ServiceProjectionDispatchImpl buildUnsafe()
		{
			return new ServiceProjectionDispatchImpl(
				(ServiceProjectionDispatchContext) this.elementContext,
				this.sourceCode.build(),
				this.projectionBuilder.getElement()
			);
		}
	}
}
