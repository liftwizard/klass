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
import java.util.regex.Pattern;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrDataTypeReference;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrIdentifierElement;
import cool.klass.model.converter.compiler.state.AntlrNamedElement;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.meta.grammar.KlassParser.ColumnDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrColumn
	extends AntlrNamedElement
{
	// <editor-fold desc="NOT_FOUND">
	public static final AntlrColumn NOT_FOUND = new AntlrColumn(
		new ColumnDeclarationContext(NOT_FOUND_PARENT, -1),
		-1,
		AntlrIdentifierElement.NOT_FOUND_IDENTIFIER_CONTEXT,
		AntlrTable.NOT_FOUND,
		AntlrIdentifierElement.NOT_FOUND_IDENTIFIER_CONTEXT,
		AntlrEnumeration.NOT_FOUND
	)
	{
		@Override
		public String toString()
		{
			return AntlrColumn.class.getSimpleName() + ".NOT_FOUND";
		}
	};

	// </editor-fold>

	@Nonnull
	private final AntlrTable owningTable;

	@Nonnull
	private final AntlrDataTypeReference<?> dataTypeReference;

	@Nonnull
	private final Optional<AntlrStorageKeyword> optionalMarker;

	@Nonnull
	private final ImmutableList<AntlrStorageKeyword> modifiers;

	public AntlrColumn(
		@Nonnull ColumnDeclarationContext elementContext,
		int ordinal,
		@Nonnull IdentifierContext nameContext,
		@Nonnull AntlrTable owningTable,
		@Nonnull ParserRuleContext dataTypeContext,
		@Nonnull AntlrType type
	)
	{
		super(elementContext, ordinal, nameContext);
		this.owningTable = Objects.requireNonNull(owningTable);
		this.dataTypeReference = new AntlrDataTypeReference<>(dataTypeContext, this, type);
		this.optionalMarker = Optional.ofNullable(elementContext.columnOptionalMarker()).map((ctx) ->
			new AntlrStorageKeyword(ctx, this)
		);
		this.modifiers = Lists.immutable
			.withAll(elementContext.columnModifier())
			.collect((ctx) -> new AntlrStorageKeyword(ctx, this));
	}

	@Nonnull
	@Override
	public ColumnDeclarationContext getElementContext()
	{
		return (ColumnDeclarationContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningTable);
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

	@Override
	protected Pattern getNamePattern()
	{
		return CONSTANT_NAME_PATTERN;
	}

	@Nonnull
	public AntlrType getType()
	{
		return this.dataTypeReference.getReferencedDeclaration();
	}

	@Nonnull
	public AntlrDataTypeReference<?> getDataTypeReference()
	{
		return this.dataTypeReference;
	}

	@Nonnull
	public Optional<AntlrStorageKeyword> getOptionalMarker()
	{
		return this.optionalMarker;
	}

	public boolean isKey()
	{
		return this.modifiers.notEmpty();
	}

	@Nonnull
	public Optional<Integer> getMaxLength()
	{
		return Optional.ofNullable(this.getElementContext().columnMaxLength()).map((ctx) ->
			Integer.valueOf(ctx.integerValidationParameter().integerLiteral().getText())
		);
	}

	public void reportTypeNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.getType() != AntlrEnumeration.NOT_FOUND)
		{
			return;
		}
		compilerAnnotationHolder.add(
			"ERR_COL_TYP",
			"Cannot find enumeration '%s'.".formatted(this.dataTypeReference.getElementContext().getText()),
			this.dataTypeReference
		);
	}

	public void reportModifierErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.modifiers.size() > 1)
		{
			compilerAnnotationHolder.add(
				"ERR_DUP_MOD",
				"Duplicate modifier '%s'.".formatted(this.modifiers.getFirst()),
				this.modifiers
			);
		}
		this.optionalMarker
			.filter((marker) -> this.isKey())
			.ifPresent((marker) ->
				compilerAnnotationHolder.add(
					"ERR_COL_KEY",
					"Key column '%s' is optional.".formatted(this),
					Lists.immutable.with(marker, this.modifiers.getFirst()),
					Lists.immutable.with(this, this.owningTable)
				)
			);
		if (this.getType() == AntlrPrimitiveType.TEMPORAL_RANGE)
		{
			compilerAnnotationHolder.add(
				"ERR_COL_TYP",
				"Column '%s' has type '%s', which no column can store.".formatted(this, this.getType().getName()),
				Lists.immutable.with(this.dataTypeReference),
				Lists.immutable.with(this, this.owningTable)
			);
		}
	}

	@Override
	public String toString()
	{
		return this.owningTable.getName() + "." + this.getName();
	}
}
