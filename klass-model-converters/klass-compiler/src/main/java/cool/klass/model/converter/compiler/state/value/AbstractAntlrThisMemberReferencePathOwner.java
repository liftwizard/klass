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

package cool.klass.model.converter.compiler.state.value;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.block.procedure.Procedure;

public abstract class AbstractAntlrThisMemberReferencePathOwner
	extends AntlrElement
	implements AntlrExpressionValueOwner
{
	protected AntlrThisMemberReferencePath thisMemberReferencePath;

	protected AbstractAntlrThisMemberReferencePathOwner(@Nonnull ParserRuleContext elementContext)
	{
		super(elementContext);
	}

	@Nonnull
	public AntlrThisMemberReferencePath getThisMemberReferencePath()
	{
		return this.thisMemberReferencePath;
	}

	@Override
	public void visit(@Nonnull Procedure<? super IAntlrElement> procedure)
	{
		procedure.value(this);
		if (this.thisMemberReferencePath != null)
		{
			this.thisMemberReferencePath.visit(procedure);
		}
	}

	@Override
	public void enterExpressionValue(@Nonnull AntlrExpressionValue expressionValue)
	{
		if (this.thisMemberReferencePath != null)
		{
			throw new IllegalStateException();
		}
		this.thisMemberReferencePath = (AntlrThisMemberReferencePath) Objects.requireNonNull(expressionValue);
	}
}
