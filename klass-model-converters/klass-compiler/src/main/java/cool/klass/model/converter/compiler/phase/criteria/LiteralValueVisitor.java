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

package cool.klass.model.converter.compiler.phase.criteria;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.value.literal.AbstractAntlrLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrBooleanLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrFloatingPointLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrIntegerLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrNullLiteral;
import cool.klass.model.converter.compiler.state.value.literal.AntlrStringLiteralValue;
import cool.klass.model.meta.grammar.KlassBaseVisitor;
import cool.klass.model.meta.grammar.KlassParser.BooleanLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.CharacterLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.FloatingPointLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.IntegerLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.NullLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.StringLiteralContext;

public class LiteralValueVisitor
	extends KlassBaseVisitor<AbstractAntlrLiteralValue>
{
	@Nonnull
	private final CompilerState compilerState;

	@Nonnull
	private final IAntlrElement expressionValueOwner;

	public LiteralValueVisitor(@Nonnull CompilerState compilerState, @Nonnull IAntlrElement expressionValueOwner)
	{
		this.compilerState = Objects.requireNonNull(compilerState);
		this.expressionValueOwner = Objects.requireNonNull(expressionValueOwner);
	}

	@Nonnull
	@Override
	public AntlrIntegerLiteralValue visitIntegerLiteral(@Nonnull IntegerLiteralContext ctx)
	{
		long value = Long.parseLong(ctx.getText());
		return new AntlrIntegerLiteralValue(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			value,
			this.expressionValueOwner
		);
	}

	@Nonnull
	@Override
	public AntlrFloatingPointLiteralValue visitFloatingPointLiteral(FloatingPointLiteralContext ctx)
	{
		double value = Double.parseDouble(ctx.getText());
		return new AntlrFloatingPointLiteralValue(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			value,
			this.expressionValueOwner
		);
	}

	@Nonnull
	@Override
	public AntlrBooleanLiteralValue visitBooleanLiteral(BooleanLiteralContext ctx)
	{
		boolean value = Boolean.parseBoolean(ctx.getText());
		return new AntlrBooleanLiteralValue(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			value,
			this.expressionValueOwner
		);
	}

	@Nonnull
	@Override
	public AbstractAntlrLiteralValue visitCharacterLiteral(CharacterLiteralContext ctx)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".visitCharacterLiteral() not implemented yet"
		);
	}

	@Nonnull
	@Override
	public AntlrStringLiteralValue visitStringLiteral(@Nonnull StringLiteralContext ctx)
	{
		String quotedText = ctx.getText();
		String text = quotedText.substring(1, quotedText.length() - 1);
		return new AntlrStringLiteralValue(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			LiteralValueVisitor.replaceEscapeSequences(text),
			this.expressionValueOwner
		);
	}

	@Nonnull
	@Override
	public AntlrNullLiteral visitNullLiteral(@Nonnull NullLiteralContext ctx)
	{
		return new AntlrNullLiteral(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			this.expressionValueOwner
		);
	}

	/**
	 * Returns the string that the text between the quotes of a string literal stands for.
	 * The lexer only accepts Java's escape sequences and unicode escapes, so every backslash here starts one of them.
	 */
	@Nonnull
	private static String replaceEscapeSequences(@Nonnull String text)
	{
		var result = new StringBuilder(text.length());
		var index = 0;
		while (index < text.length())
		{
			char character = text.charAt(index);
			if (character != '\\')
			{
				result.append(character);
				index++;
			}
			else if (text.charAt(index + 1) == 'u')
			{
				int hexStart = index + 1;
				while (text.charAt(hexStart) == 'u')
				{
					hexStart++;
				}
				result.append((char) Integer.parseInt(text, hexStart, hexStart + 4, 16));
				index = hexStart + 4;
			}
			else
			{
				int end = LiteralValueVisitor.getEscapeSequenceEnd(text, index);
				result.append(text.substring(index, end).translateEscapes());
				index = end;
			}
		}
		return result.toString();
	}

	/**
	 * Returns the index after the escape sequence that starts with the backslash at the given index.
	 * An octal escape has up to three digits, and only two when the first digit is above 3.
	 */
	private static int getEscapeSequenceEnd(@Nonnull String text, int backslashIndex)
	{
		int firstIndex = backslashIndex + 1;
		char first = text.charAt(firstIndex);
		if (first < '0' || first > '7')
		{
			return firstIndex + 1;
		}

		int maxEnd = Math.min(text.length(), firstIndex + (first <= '3' ? 3 : 2));
		int end = firstIndex + 1;
		while (end < maxEnd && text.charAt(end) >= '0' && text.charAt(end) <= '7')
		{
			end++;
		}
		return end;
	}
}
