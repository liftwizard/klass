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

import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.OverridingMethodsMustInvokeSuper;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyModifierContext;

/**
 * A phase that adds a modifier to a data type property that an earlier phase already declared.
 * {@link PropertyPhase} adds the modifiers written in a property's own declaration.
 */
public class DataTypePropertyModifierPhase
	extends AbstractCompilerPhase
{
	public DataTypePropertyModifierPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	@OverridingMethodsMustInvokeSuper
	public void enterDataTypePropertyModifier(@Nonnull DataTypePropertyModifierContext ctx)
	{
		super.enterDataTypePropertyModifier(ctx);

		AntlrDataTypeProperty<?> dataTypeProperty = this.compilerState.getCompilerWalk().getDataTypeProperty();
		var modifier = new AntlrModifier(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			dataTypeProperty.getNumModifiers() + 1,
			dataTypeProperty
		);
		dataTypeProperty.enterModifier(modifier);
	}
}
