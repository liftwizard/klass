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

package cool.klass.model.converter.compiler.annotation;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import org.antlr.v4.runtime.ParserRuleContext;

final class SyntaxErrorElement
	implements IAntlrElement
{
	@Nonnull
	private final CompilationUnit compilationUnit;

	@Nonnull
	private final ParserRuleContext offendingContext;

	@Nonnull
	private final TokenRange contextRange;

	SyntaxErrorElement(
		@Nonnull CompilationUnit compilationUnit,
		@Nonnull ParserRuleContext offendingContext,
		@Nonnull TokenRange contextRange
	)
	{
		this.compilationUnit = Objects.requireNonNull(compilationUnit);
		this.offendingContext = Objects.requireNonNull(offendingContext);
		this.contextRange = Objects.requireNonNull(contextRange);
	}

	@Nonnull
	@Override
	public ParserRuleContext getElementContext()
	{
		return this.offendingContext;
	}

	@Nonnull
	@Override
	public Optional<AntlrElement> getMacroElement()
	{
		return Optional.empty();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.empty();
	}

	@Nonnull
	@Override
	public Optional<CompilationUnit> getCompilationUnit()
	{
		return Optional.of(this.compilationUnit);
	}

	@Override
	public boolean isContext()
	{
		return true;
	}

	@Override
	public TokenRange getContextBefore()
	{
		return this.contextRange;
	}

	@Override
	public Optional<TokenRange> getContextAfter()
	{
		return Optional.empty();
	}
}
