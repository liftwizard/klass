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
import cool.klass.model.converter.compiler.state.AntlrReference;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.meta.grammar.KlassParser.TableReferenceContext;

public class AntlrTableReference
	extends AntlrElement
	implements AntlrReference<AntlrTable>
{
	@Nonnull
	private final IAntlrElement owner;

	@Nonnull
	private final AntlrDomainModel domainModel;

	public AntlrTableReference(
		@Nonnull TableReferenceContext elementContext,
		@Nonnull IAntlrElement owner,
		@Nonnull AntlrDomainModel domainModel
	)
	{
		super(elementContext);
		this.owner = Objects.requireNonNull(owner);
		this.domainModel = Objects.requireNonNull(domainModel);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owner);
	}

	@Nonnull
	public String getName()
	{
		return this.getElementContext().getText();
	}

	@Nonnull
	@Override
	public AntlrTable getReferencedDeclaration()
	{
		return this.domainModel.getTableByName(this.getName());
	}
}
