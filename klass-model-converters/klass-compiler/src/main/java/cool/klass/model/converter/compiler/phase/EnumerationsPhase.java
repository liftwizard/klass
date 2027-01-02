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
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrEnumerationLiteral;
import cool.klass.model.converter.compiler.state.AntlrEnumerationPrettyName;
import cool.klass.model.meta.grammar.KlassParser.EnumerationDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationPrettyNameContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;

public class EnumerationsPhase
	extends AbstractCompilerPhase
{
	@Nullable
	private AntlrEnumeration enumeration;

	@Nullable
	private AntlrEnumerationLiteral enumerationLiteral;

	public EnumerationsPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterEnumerationDeclaration(@Nonnull EnumerationDeclarationContext ctx)
	{
		super.enterEnumerationDeclaration(ctx);

		IdentifierContext identifier = ctx.identifier();
		this.enumeration = new AntlrEnumeration(
			ctx,
			this.compilerState.getCompilerWalk().getCompilationUnit(),
			this.compilerState.getOrdinal(ctx),
			identifier
		);
	}

	@Override
	public void exitEnumerationDeclaration(@Nonnull EnumerationDeclarationContext ctx)
	{
		this.compilerState.getDomainModel().exitEnumerationDeclaration(this.enumeration);
		this.enumeration = null;
		super.exitEnumerationDeclaration(ctx);
	}

	@Override
	public void enterEnumerationLiteral(@Nonnull EnumerationLiteralContext ctx)
	{
		super.enterEnumerationLiteral(ctx);

		this.enumerationLiteral = new AntlrEnumerationLiteral(
			ctx,
			this.enumeration.getNumLiterals() + 1,
			ctx.identifier(),
			this.enumeration
		);
		this.enumeration.enterEnumerationLiteral(this.enumerationLiteral);
	}

	@Override
	public void exitEnumerationLiteral(@Nonnull EnumerationLiteralContext ctx)
	{
		this.enumerationLiteral = null;
		super.exitEnumerationLiteral(ctx);
	}

	@Override
	public void enterEnumerationPrettyName(@Nonnull EnumerationPrettyNameContext ctx)
	{
		super.enterEnumerationPrettyName(ctx);
		this.enumerationLiteral.enterEnumerationPrettyName(
			new AntlrEnumerationPrettyName(ctx, this.enumerationLiteral)
		);
	}
}
