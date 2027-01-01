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

package cool.klass.model.converter.compiler.state.store;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.meta.grammar.KlassParser.JoinDeclarationContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrJoin
	extends AntlrElement
{
	@Nonnull
	private final AntlrStorageDeclaration owner;

	@Nonnull
	private final ImmutableList<AntlrColumnEquality> columnEqualities;

	public AntlrJoin(
		@Nonnull JoinDeclarationContext elementContext,
		@Nonnull AntlrStorageDeclaration owner,
		@Nonnull AntlrDomainModel domainModel
	)
	{
		super(elementContext);
		this.owner = Objects.requireNonNull(owner);
		this.columnEqualities = Lists.immutable
			.withAll(elementContext.columnEquality())
			.collect((ctx) ->
				new AntlrColumnEquality(
					new AntlrTableColumnReference(ctx.source, this, domainModel),
					new AntlrTableColumnReference(ctx.target, this, domainModel)
				)
			);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owner);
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
	public ImmutableList<AntlrColumnEquality> getColumnEqualities()
	{
		return this.columnEqualities;
	}
}
