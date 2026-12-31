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

import java.util.Objects;

import javax.annotation.Nonnull;
import javax.annotation.OverridingMethodsMustInvokeSuper;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.meta.grammar.KlassParser;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndContext;

public class KeyAssociationEndModifierInferencePhase
	extends AbstractCompilerPhase
{
	public KeyAssociationEndModifierInferencePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Nonnull
	@Override
	public String getName()
	{
		return "Key association end modifier";
	}

	@Override
	@OverridingMethodsMustInvokeSuper
	public void exitAssociationEnd(@Nonnull AssociationEndContext ctx)
	{
		this.runCompilerMacro(ctx);
		super.exitAssociationEnd(ctx);
	}

	private void runCompilerMacro(@Nonnull AssociationEndContext inPlaceContext)
	{
		AntlrAssociationEnd associationEnd = Objects.requireNonNull(
			this.compilerState.getCompilerWalk().getAssociationEnd()
		);
		if (associationEnd.isFinal() || !associationEnd.isFinalImpliedByForeignKeys())
		{
			return;
		}

		this.compilerState.runInPlaceCompilerMacro(
			associationEnd.getForeignKeyModifiers(),
			associationEnd.getMultiplicity(),
			this,
			"final",
			KlassParser::associationEndModifier,
			inPlaceContext,
			new AssociationPhase(this.compilerState)
		);
	}
}
