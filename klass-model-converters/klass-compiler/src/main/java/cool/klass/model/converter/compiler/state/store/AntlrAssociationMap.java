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

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrCompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrReference;
import cool.klass.model.meta.grammar.KlassParser.AssociationMapDeclarationContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;

public class AntlrAssociationMap
	extends AntlrStorageDeclaration
	implements AntlrReference<AntlrAssociation>
{
	@Nonnull
	private final AntlrDomainModel domainModel;

	private final MutableList<AntlrJoin> joins = Lists.mutable.empty();

	public AntlrAssociationMap(
		@Nonnull AssociationMapDeclarationContext elementContext,
		@Nonnull AntlrCompilationUnit compilationUnitState,
		int ordinal,
		@Nonnull AntlrDomainModel domainModel
	)
	{
		super(elementContext, compilationUnitState, ordinal, elementContext.associationReference());
		this.domainModel = Objects.requireNonNull(domainModel);
	}

	@Nonnull
	@Override
	public AssociationMapDeclarationContext getElementContext()
	{
		return (AssociationMapDeclarationContext) super.getElementContext();
	}

	@Nonnull
	@Override
	protected ParserRuleContext getBlockContext()
	{
		return this.getElementContext().associationMapBlock();
	}

	public void enterJoin(@Nonnull AntlrJoin join)
	{
		this.joins.add(join);
	}

	@Nonnull
	public MutableList<AntlrJoin> getJoins()
	{
		return this.joins.asUnmodifiable();
	}

	@Nonnull
	@Override
	public AntlrAssociation getReferencedDeclaration()
	{
		return this.domainModel.getAssociationByName(this.getName());
	}
}
