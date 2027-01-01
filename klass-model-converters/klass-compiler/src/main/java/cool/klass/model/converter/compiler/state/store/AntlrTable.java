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

import java.util.regex.Pattern;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrCompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrIdentifierElement;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.TableDeclarationContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;

public class AntlrTable
	extends AntlrStorageDeclaration
{
	// <editor-fold desc="NOT_FOUND">
	public static final AntlrTable NOT_FOUND = new AntlrTable(
		new TableDeclarationContext(NOT_FOUND_PARENT, -1),
		AntlrCompilationUnit.NOT_FOUND,
		-1,
		AntlrIdentifierElement.NOT_FOUND_IDENTIFIER_CONTEXT
	)
	{
		@Override
		public String toString()
		{
			return AntlrTable.class.getSimpleName() + ".NOT_FOUND";
		}
	};

	// </editor-fold>

	@Nonnull
	private final ImmutableList<AntlrStorageKeyword> modifiers;

	private final MutableList<AntlrColumn> columns = Lists.mutable.empty();

	public AntlrTable(
		@Nonnull TableDeclarationContext elementContext,
		@Nonnull AntlrCompilationUnit compilationUnitState,
		int ordinal,
		@Nonnull IdentifierContext nameContext
	)
	{
		super(elementContext, compilationUnitState, ordinal, nameContext);
		this.modifiers = Lists.immutable
			.withAll(elementContext.tableModifier())
			.collect((ctx) -> new AntlrStorageKeyword(ctx, this));
	}

	@Nonnull
	@Override
	public TableDeclarationContext getElementContext()
	{
		return (TableDeclarationContext) super.getElementContext();
	}

	@Nonnull
	@Override
	protected ParserRuleContext getBlockContext()
	{
		return this.getElementContext().tableBlock();
	}

	@Override
	protected Pattern getNamePattern()
	{
		return CONSTANT_NAME_PATTERN;
	}

	public void enterColumn(@Nonnull AntlrColumn column)
	{
		this.columns.add(column);
	}

	@Nonnull
	public MutableList<AntlrColumn> getColumns()
	{
		return this.columns.asUnmodifiable();
	}

	@Nonnull
	public AntlrColumn getColumnByName(@Nonnull String columnName)
	{
		return this.columns.detectIfNone((column) -> column.getName().equals(columnName), () -> AntlrColumn.NOT_FOUND);
	}

	public boolean isExternal()
	{
		return this.getModifiers("external").notEmpty();
	}

	public boolean isSystemTemporal()
	{
		return this.getModifiers("systemTemporal").notEmpty();
	}

	@Nonnull
	public ImmutableList<AntlrStorageKeyword> getModifiers(@Nonnull String keyword)
	{
		return this.modifiers.select((modifier) -> modifier.toString().equals(keyword));
	}

	public void reportModifierErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.modifiers
			.distinctBy(AntlrStorageKeyword::toString)
			.collect((modifier) -> this.getModifiers(modifier.toString()))
			.select((duplicates) -> duplicates.size() > 1)
			.each((duplicates) ->
				compilerAnnotationHolder.add(
					"ERR_DUP_MOD",
					"Duplicate modifier '%s'.".formatted(duplicates.getFirst()),
					duplicates
				)
			);
	}
}
