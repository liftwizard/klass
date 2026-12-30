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

import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.meta.grammar.KlassParser.ProjectionReferenceContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrProjectionReference
	extends AntlrElement
{
	@Nonnull
	private final AntlrProjectionProjectionReference owner;

	@Nonnull
	private final AntlrProjection projection;

	public AntlrProjectionReference(
		@Nonnull ProjectionReferenceContext elementContext,
		@Nonnull AntlrProjectionProjectionReference owner,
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
	public ImmutableList<IAntlrElement> getReferencedDeclarations()
	{
		return Lists.immutable.with(this.projection);
	}
}
