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
import cool.klass.model.meta.grammar.KlassParser.TableColumnReferenceContext;

public class AntlrTableColumnReference
	extends AntlrElement
{
	@Nonnull
	private final AntlrJoin owningJoin;

	@Nonnull
	private final AntlrTableReference tableReference;

	@Nonnull
	private final AntlrColumnReference columnReference;

	public AntlrTableColumnReference(
		@Nonnull TableColumnReferenceContext elementContext,
		@Nonnull AntlrJoin owningJoin,
		@Nonnull AntlrDomainModel domainModel
	)
	{
		super(elementContext);
		this.owningJoin = Objects.requireNonNull(owningJoin);
		this.tableReference = new AntlrTableReference(elementContext.tableReference(), this, domainModel);
		this.columnReference = new AntlrColumnReference(elementContext.columnReference(), this, this.tableReference);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningJoin);
	}

	@Nonnull
	public AntlrTableReference getTableReference()
	{
		return this.tableReference;
	}

	@Nonnull
	public AntlrColumnReference getColumnReference()
	{
		return this.columnReference;
	}
}
