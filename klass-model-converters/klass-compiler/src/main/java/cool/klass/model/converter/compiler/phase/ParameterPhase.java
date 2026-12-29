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
import cool.klass.model.converter.compiler.state.AntlrDataTypeReference;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrMultiplicity;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.parameter.AntlrParameter;
import cool.klass.model.converter.compiler.state.parameter.AntlrParameterOwner;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.AntlrModifierKeyword;
import cool.klass.model.converter.compiler.state.service.url.AntlrUrl;
import cool.klass.model.converter.compiler.state.service.url.AntlrUrlConstant;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.grammar.KlassParser.EnumerationParameterDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.MultiplicityContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterModifierContext;
import cool.klass.model.meta.grammar.KlassParser.PrimitiveParameterDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.QueryParameterListContext;
import cool.klass.model.meta.grammar.KlassParser.UrlConstantContext;
import org.antlr.v4.runtime.ParserRuleContext;

public class ParameterPhase
	extends AbstractCompilerPhase
{
	@Nullable
	private AntlrParameter parameter;

	public ParameterPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterUrlConstant(@Nonnull UrlConstantContext ctx)
	{
		super.enterUrlConstant(ctx);

		AntlrUrl url = this.compilerState.getCompilerWalk().getUrl();
		var antlrUrlConstant = new AntlrUrlConstant(ctx, url.getNumPathSegments() + 1);
		url.enterUrlConstant(antlrUrlConstant);
	}

	@Override
	public void enterQueryParameterList(@Nonnull QueryParameterListContext ctx)
	{
		super.enterQueryParameterList(ctx);
		this.compilerState.getCompilerWalk().getUrl().enterQueryParameterList();
	}

	@Override
	public void enterPrimitiveParameterDeclaration(@Nonnull PrimitiveParameterDeclarationContext ctx)
	{
		super.enterPrimitiveParameterDeclaration(ctx);

		String primitiveTypeName = ctx.primitiveType().getText();
		PrimitiveType primitiveType = PrimitiveType.byPrettyName(primitiveTypeName);
		AntlrPrimitiveType primitiveTypeState = AntlrPrimitiveType.valueOf(primitiveType);

		this.enterParameterDeclaration(ctx, primitiveTypeState, ctx.primitiveType(), ctx.identifier());
	}

	@Override
	public void enterEnumerationParameterDeclaration(@Nonnull EnumerationParameterDeclarationContext ctx)
	{
		super.enterEnumerationParameterDeclaration(ctx);

		String enumerationName = ctx.enumerationReference().getText();
		AntlrEnumeration enumeration = this.compilerState.getDomainModel().getEnumerationByName(enumerationName);

		this.enterParameterDeclaration(ctx, enumeration, ctx.enumerationReference(), ctx.identifier());
	}

	@Override
	public void exitParameterDeclaration(@Nonnull ParameterDeclarationContext ctx)
	{
		this.parameter = null;
		super.exitParameterDeclaration(ctx);
	}

	@Override
	public void enterParameterModifier(@Nonnull ParameterModifierContext ctx)
	{
		super.enterParameterModifier(ctx);

		if (this.parameter != null)
		{
			var keyword = new AntlrModifierKeyword(ctx, this.parameter);
			this.parameter.enterModifier(
				new AntlrModifier(ctx, this.parameter.getNumModifiers(), this.parameter, keyword)
			);
		}
	}

	private void enterParameterDeclaration(
		@Nonnull ParserRuleContext ctx,
		@Nonnull AntlrType type,
		@Nonnull ParserRuleContext typeContext,
		@Nonnull IdentifierContext identifierContext
	)
	{
		AntlrParameterOwner parameterOwner = this.compilerState.getCompilerWalk().getParameterOwner();
		if (parameterOwner == null)
		{
			return;
		}

		this.parameter = new AntlrParameter(
			ctx,
			parameterOwner.getNextParameterOrdinal(),
			identifierContext,
			type,
			parameterOwner
		);
		this.parameter.enterDataTypeReference(new AntlrDataTypeReference(typeContext, this.parameter));
		parameterOwner.enterParameterDeclaration(this.parameter);
	}

	@Override
	public void enterMultiplicity(@Nonnull MultiplicityContext ctx)
	{
		super.enterMultiplicity(ctx);

		if (this.parameter != null)
		{
			this.parameter.enterMultiplicity(new AntlrMultiplicity(ctx, this.parameter));
		}
	}
}
