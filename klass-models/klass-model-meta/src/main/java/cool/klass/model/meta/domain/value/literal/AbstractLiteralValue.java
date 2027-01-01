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

package cool.klass.model.meta.domain.value.literal;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.meta.domain.api.source.SourceCode;
import cool.klass.model.meta.domain.api.source.SourceCode.SourceCodeBuilder;
import cool.klass.model.meta.domain.api.value.literal.LiteralValue;
import cool.klass.model.meta.domain.value.AbstractExpressionValue;
import org.antlr.v4.runtime.ParserRuleContext;

public abstract class AbstractLiteralValue
	extends AbstractExpressionValue
	implements LiteralValue
{
	protected AbstractLiteralValue(@Nonnull ParserRuleContext elementContext, @Nullable SourceCode sourceCode)
	{
		super(elementContext, sourceCode);
	}

	public abstract static class AbstractLiteralValueBuilder<BuiltElement extends AbstractLiteralValue>
		extends AbstractExpressionValueBuilder<BuiltElement>
	{
		protected AbstractLiteralValueBuilder(
			@Nonnull ParserRuleContext elementContext,
			@Nullable SourceCodeBuilder sourceCode
		)
		{
			super(elementContext, sourceCode);
		}
	}
}
