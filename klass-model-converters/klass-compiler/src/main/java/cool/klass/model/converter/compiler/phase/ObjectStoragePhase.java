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
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrDigestAlgorithm;
import cool.klass.model.converter.compiler.state.property.AntlrModifierKeyword;
import cool.klass.model.converter.compiler.state.property.AntlrObjectStorage;
import cool.klass.model.meta.grammar.KlassParser.ObjectStorageModifierContext;

public class ObjectStoragePhase
	extends AbstractCompilerPhase
{
	public ObjectStoragePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	@OverridingMethodsMustInvokeSuper
	public void enterObjectStorageModifier(@Nonnull ObjectStorageModifierContext ctx)
	{
		super.enterObjectStorageModifier(ctx);

		AntlrDataTypeProperty<?> property = this.compilerState.getCompilerWalk().getDataTypeProperty();
		if (!(property.getOwningClassifier() instanceof AntlrClass))
		{
			return;
		}

		var keyword = new AntlrModifierKeyword(ctx.objectStorageKeyword(), property);
		var algorithm = new AntlrDigestAlgorithm(ctx.digestAlgorithm(), property);
		property.addObjectStorage(new AntlrObjectStorage(ctx, property, keyword, algorithm));
	}
}
