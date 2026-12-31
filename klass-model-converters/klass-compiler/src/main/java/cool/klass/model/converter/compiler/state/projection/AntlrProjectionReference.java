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

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrReference;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.meta.grammar.KlassParser.ProjectionReferenceContext;

public class AntlrProjectionReference
	extends AntlrElement
	implements AntlrReference<AntlrProjection>
{
	@Nonnull
	private final AntlrProjectionReferenceOwner owner;

	@Nonnull
	private final AntlrProjection projection;

	public AntlrProjectionReference(
		@Nonnull ProjectionReferenceContext elementContext,
		@Nonnull AntlrProjectionReferenceOwner owner,
		@Nonnull AntlrProjection projection
	)
	{
		super(elementContext);
		this.owner = Objects.requireNonNull(owner);
		this.projection = Objects.requireNonNull(projection);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owner);
	}

	@Nonnull
	@Override
	public AntlrProjection getReferencedDeclaration()
	{
		return this.projection;
	}

	@Override
	public void reportForwardReference(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.owner.reportForwardReference(compilerAnnotationHolder, this);
	}
}
