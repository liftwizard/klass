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
import javax.annotation.OverridingMethodsMustInvokeSuper;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.meta.grammar.KlassParser;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * A phase that, on leaving each association end, splices a generated modifier into the association end for each modifier implied by its modifiers but not written, such as {@code final} for {@code createdBy}.
 */
public class AssociationEndModifierInferencePhase
	extends AbstractCompilerPhase
{
	public AssociationEndModifierInferencePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Nonnull
	@Override
	public String getName()
	{
		return "Implied association end modifier";
	}

	@Override
	@OverridingMethodsMustInvokeSuper
	public void exitAssociationEnd(@Nonnull AssociationEndContext ctx)
	{
		this.runCompilerMacro();
		super.exitAssociationEnd(ctx);
	}

	private void runCompilerMacro()
	{
		AntlrAssociationEnd associationEnd = this.compilerState.getCompilerWalk().getAssociationEnd();
		if (associationEnd == null)
		{
			return;
		}

		for (AntlrModifier modifier : associationEnd.getModifiers().toImmutable())
		{
			for (String impliedKeyword : AntlrAssociationEnd.getImpliedModifierKeywords(modifier.getKeyword()))
			{
				if (associationEnd.getModifiersByName(impliedKeyword).isEmpty())
				{
					this.runCompilerMacro(associationEnd.getElementContext(), modifier, impliedKeyword);
				}
			}
		}
	}

	private void runCompilerMacro(ParserRuleContext inPlaceContext, AntlrModifier modifier, String impliedKeyword)
	{
		ParseTreeListener compilerPhase = new AssociationPhase(this.compilerState);

		this.compilerState.runInPlaceCompilerMacro(
			modifier,
			this,
			impliedKeyword,
			KlassParser::associationEndModifier,
			inPlaceContext,
			compilerPhase
		);
	}
}
