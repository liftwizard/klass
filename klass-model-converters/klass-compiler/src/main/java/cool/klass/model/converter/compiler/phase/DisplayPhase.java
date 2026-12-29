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
import cool.klass.model.converter.compiler.state.property.AntlrDisplay;
import cool.klass.model.converter.compiler.state.property.AntlrModifierKeyword;
import cool.klass.model.meta.grammar.KlassParser.DisplayModifierContext;

public class DisplayPhase
	extends AbstractCompilerPhase
{
	public DisplayPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	@OverridingMethodsMustInvokeSuper
	public void enterDisplayModifier(@Nonnull DisplayModifierContext ctx)
	{
		super.enterDisplayModifier(ctx);

		AntlrAssociationEnd associationEnd = this.compilerState.getCompilerWalk().getAssociationEnd();
		if (associationEnd == null)
		{
			return;
		}

		var keyword = new AntlrModifierKeyword(ctx.displayKeyword(), associationEnd);
		associationEnd.addDisplay(new AntlrDisplay(ctx, associationEnd, keyword));
	}
}
