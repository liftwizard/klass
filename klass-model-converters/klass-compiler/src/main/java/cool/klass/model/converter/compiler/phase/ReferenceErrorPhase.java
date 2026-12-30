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
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.InterfaceReferenceContext;
import org.antlr.v4.runtime.ParserRuleContext;

public class ReferenceErrorPhase
	extends AbstractCompilerPhase
{
	public ReferenceErrorPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterClassReference(@Nonnull ClassReferenceContext ctx)
	{
		super.enterClassReference(ctx);
		this.reportNotFound(ctx);
	}

	@Override
	public void enterEnumerationReference(@Nonnull EnumerationReferenceContext ctx)
	{
		super.enterEnumerationReference(ctx);
		this.reportNotFound(ctx);
	}

	@Override
	public void enterInterfaceReference(@Nonnull InterfaceReferenceContext ctx)
	{
		super.enterInterfaceReference(ctx);
		this.reportNotFound(ctx);
	}

	private void reportNotFound(@Nonnull ParserRuleContext ctx)
	{
		this.compilerState
			.getDomainModel()
			.getReferenceByContext(ctx)
			.filter((reference) -> reference.getReferencedDeclaration().isNotFound())
			.ifPresent((reference) -> reference.reportNotFound(this.compilerState.getCompilerAnnotationHolder()));
	}
}
