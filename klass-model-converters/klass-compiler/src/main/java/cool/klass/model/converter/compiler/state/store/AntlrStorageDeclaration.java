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

import cool.klass.model.converter.compiler.state.AntlrCompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrNamedElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public abstract class AntlrStorageDeclaration
	extends AntlrNamedElement
{
	@Nonnull
	private final AntlrCompilationUnit compilationUnitState;

	protected AntlrStorageDeclaration(
		@Nonnull ParserRuleContext elementContext,
		@Nonnull AntlrCompilationUnit compilationUnitState,
		int ordinal,
		@Nonnull ParserRuleContext nameContext
	)
	{
		super(elementContext, ordinal, nameContext);
		this.compilationUnitState = Objects.requireNonNull(compilationUnitState);
	}

	@Nonnull
	protected abstract ParserRuleContext getBlockContext();

	@Nonnull
	public String getPackageName()
	{
		return this.compilationUnitState.getPackage().getName();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.compilationUnitState);
	}

	@Override
	public boolean isContext()
	{
		return true;
	}

	@Override
	public TokenRange getContextBefore()
	{
		return new TokenRange(this.getElementContext().getStart(), this.getBlockContext().getStart());
	}

	@Override
	public Optional<TokenRange> getContextAfter()
	{
		Token token = this.getElementContext().getStop();
		return Optional.of(new TokenRange(token, token));
	}

	@Override
	protected Pattern getNamePattern()
	{
		return TYPE_NAME_PATTERN;
	}
}
