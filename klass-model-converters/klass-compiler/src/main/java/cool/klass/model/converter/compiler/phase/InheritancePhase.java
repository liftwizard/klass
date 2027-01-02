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

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrInterface;
import cool.klass.model.converter.compiler.state.AntlrInterfaceReference;
import cool.klass.model.meta.grammar.KlassParser.InterfaceReferenceContext;

public class InheritancePhase
	extends AbstractCompilerPhase
{
	public InheritancePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterInterfaceReference(@Nonnull InterfaceReferenceContext ctx)
	{
		super.enterInterfaceReference(ctx);

		AntlrClassifier classifier = this.compilerState.getCompilerWalk().getClassifier();
		AntlrInterface iface = this.compilerState.getDomainModel().getInterfaceByName(ctx.identifier().getText());
		classifier.enterInterfaceReference(new AntlrInterfaceReference(ctx, classifier, iface));
	}
}
