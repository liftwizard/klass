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

package cool.klass.model.converter.compiler.phase;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrCompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.store.AntlrAssociationMap;
import cool.klass.model.converter.compiler.state.store.AntlrClassMap;
import cool.klass.model.converter.compiler.state.store.AntlrColumn;
import cool.klass.model.converter.compiler.state.store.AntlrJoin;
import cool.klass.model.converter.compiler.state.store.AntlrPropertyMap;
import cool.klass.model.converter.compiler.state.store.AntlrTable;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.grammar.KlassParser.AssociationMapDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ClassMapDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ColumnDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.JoinDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.PropertyMapContext;
import cool.klass.model.meta.grammar.KlassParser.TableDeclarationContext;

public class StoragePhase
	extends AbstractCompilerPhase
{
	private AntlrTable table;
	private AntlrClassMap classMap;
	private AntlrAssociationMap associationMap;

	public StoragePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterTableDeclaration(@Nonnull TableDeclarationContext ctx)
	{
		super.enterTableDeclaration(ctx);
		AntlrDomainModel domainModel = this.compilerState.getDomainModel();
		this.table = new AntlrTable(
			ctx,
			this.getCompilationUnit(),
			domainModel.getTables().size() + 1,
			ctx.identifier()
		);
		domainModel.enterTable(this.table);
	}

	@Override
	public void exitTableDeclaration(@Nonnull TableDeclarationContext ctx)
	{
		this.table = null;
		super.exitTableDeclaration(ctx);
	}

	@Override
	public void enterColumnDeclaration(@Nonnull ColumnDeclarationContext ctx)
	{
		super.enterColumnDeclaration(ctx);
		boolean isPrimitive = ctx.primitiveType() != null;
		this.table.enterColumn(
			new AntlrColumn(
				ctx,
				this.table.getColumns().size() + 1,
				ctx.identifier(),
				this.table,
				isPrimitive ? ctx.primitiveType() : ctx.enumerationReference(),
				isPrimitive ?
					AntlrPrimitiveType.valueOf(PrimitiveType.byPrettyName(ctx.primitiveType().getText())) :
					this.compilerState.getDomainModel().getEnumerationByName(ctx.enumerationReference().getText())
			)
		);
	}

	@Override
	public void enterClassMapDeclaration(@Nonnull ClassMapDeclarationContext ctx)
	{
		super.enterClassMapDeclaration(ctx);
		AntlrDomainModel domainModel = this.compilerState.getDomainModel();
		this.classMap = new AntlrClassMap(
			ctx,
			this.getCompilationUnit(),
			domainModel.getClassMaps().size() + 1,
			domainModel
		);
		domainModel.enterClassMap(this.classMap);
	}

	@Override
	public void exitClassMapDeclaration(@Nonnull ClassMapDeclarationContext ctx)
	{
		this.classMap = null;
		super.exitClassMapDeclaration(ctx);
	}

	@Override
	public void enterPropertyMap(@Nonnull PropertyMapContext ctx)
	{
		super.enterPropertyMap(ctx);
		this.classMap.enterPropertyMap(
			new AntlrPropertyMap(ctx, this.classMap.getPropertyMaps().size() + 1, this.classMap)
		);
	}

	@Override
	public void enterAssociationMapDeclaration(@Nonnull AssociationMapDeclarationContext ctx)
	{
		super.enterAssociationMapDeclaration(ctx);
		AntlrDomainModel domainModel = this.compilerState.getDomainModel();
		this.associationMap = new AntlrAssociationMap(
			ctx,
			this.getCompilationUnit(),
			domainModel.getAssociationMaps().size() + 1,
			domainModel
		);
		domainModel.enterAssociationMap(this.associationMap);
	}

	@Override
	public void exitAssociationMapDeclaration(@Nonnull AssociationMapDeclarationContext ctx)
	{
		this.associationMap = null;
		super.exitAssociationMapDeclaration(ctx);
	}

	@Override
	public void enterJoinDeclaration(@Nonnull JoinDeclarationContext ctx)
	{
		super.enterJoinDeclaration(ctx);
		AntlrDomainModel domainModel = this.compilerState.getDomainModel();
		if (this.classMap == null)
		{
			this.associationMap.enterJoin(new AntlrJoin(ctx, this.associationMap, domainModel));
		}
		else
		{
			this.classMap.enterJoin(new AntlrJoin(ctx, this.classMap, domainModel));
		}
	}

	@Nonnull
	private AntlrCompilationUnit getCompilationUnit()
	{
		return this.compilerState.getCompilerWalk().getCompilationUnit();
	}
}
