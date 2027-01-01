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

import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrCompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrReference;
import cool.klass.model.meta.grammar.KlassParser.ClassMapDeclarationContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;

public class AntlrClassMap
	extends AntlrStorageDeclaration
	implements AntlrReference<AntlrClass>
{
	@Nonnull
	private final AntlrDomainModel domainModel;

	@Nonnull
	private final AntlrTableReference tableReference;

	private final MutableList<AntlrPropertyMap> propertyMaps = Lists.mutable.empty();

	@Nonnull
	private Optional<AntlrJoin> join = Optional.empty();

	public AntlrClassMap(
		@Nonnull ClassMapDeclarationContext elementContext,
		@Nonnull AntlrCompilationUnit compilationUnitState,
		int ordinal,
		@Nonnull AntlrDomainModel domainModel
	)
	{
		super(elementContext, compilationUnitState, ordinal, elementContext.classReference());
		this.domainModel = Objects.requireNonNull(domainModel);
		this.tableReference = new AntlrTableReference(elementContext.tableReference(), this, domainModel);
	}

	@Nonnull
	@Override
	public ClassMapDeclarationContext getElementContext()
	{
		return (ClassMapDeclarationContext) super.getElementContext();
	}

	@Nonnull
	@Override
	protected ParserRuleContext getBlockContext()
	{
		return this.getElementContext().classMapBlock();
	}

	@Nonnull
	public AntlrTableReference getTableReference()
	{
		return this.tableReference;
	}

	public void enterPropertyMap(@Nonnull AntlrPropertyMap propertyMap)
	{
		this.propertyMaps.add(propertyMap);
	}

	@Nonnull
	public MutableList<AntlrPropertyMap> getPropertyMaps()
	{
		return this.propertyMaps.asUnmodifiable();
	}

	public void enterJoin(@Nonnull AntlrJoin classJoin)
	{
		if (this.join.isPresent())
		{
			throw new AssertionError();
		}
		this.join = Optional.of(classJoin);
	}

	@Nonnull
	public Optional<AntlrJoin> getJoin()
	{
		return this.join;
	}

	@Nonnull
	@Override
	public AntlrClass getReferencedDeclaration()
	{
		return this.domainModel.getClassByName(this.getName());
	}
}
