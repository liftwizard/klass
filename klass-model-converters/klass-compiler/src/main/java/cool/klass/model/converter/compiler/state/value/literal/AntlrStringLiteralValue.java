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

package cool.klass.model.converter.compiler.state.value.literal;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.AntlrRelationship;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValueVisitor;
import cool.klass.model.meta.domain.value.literal.StringLiteralValueImpl.StringLiteralValueBuilder;
import cool.klass.model.meta.grammar.KlassParser.StringLiteralContext;
import org.apache.commons.text.StringEscapeUtils;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public final class AntlrStringLiteralValue
	extends AbstractAntlrLiteralValue
{
	private final String value;
	private StringLiteralValueBuilder elementBuilder;

	public AntlrStringLiteralValue(
		@Nonnull StringLiteralContext elementContext,
		@Nonnull String value,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, expressionValueOwner);
		this.value = Objects.requireNonNull(value);
	}

	@Nonnull
	public static String unquote(@Nonnull String quotedText)
	{
		return StringEscapeUtils.unescapeJava(quotedText.substring(1, quotedText.length() - 1));
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.value.chars().allMatch((character) -> character <= AntlrRelationship.LAST_STRING_LITERAL_CHARACTER))
		{
			return;
		}

		String problem =
			"compares with string literal %s, but a string literal in a relationship can only hold characters up to U+%04X".formatted(
				this.getElementContext().getText(),
				(int) AntlrRelationship.LAST_STRING_LITERAL_CHARACTER
			);
		this.getSurroundingElement(AntlrRelationship.class).ifPresent((relationship) ->
			relationship.reportUnsupported(compilerAnnotationHolder, "ERR_REL_STR", this, problem)
		);
	}

	@Nonnull
	@Override
	public StringLiteralValueBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.elementBuilder = new StringLiteralValueBuilder(
			(StringLiteralContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.value
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public StringLiteralValueBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}

	@Nonnull
	@Override
	public ImmutableList<AntlrType> getPossibleTypes()
	{
		return Lists.immutable.with(AntlrPrimitiveType.STRING);
	}

	@Override
	public void visit(AntlrExpressionValueVisitor visitor)
	{
		visitor.visitStringLiteral(this);
	}
}
