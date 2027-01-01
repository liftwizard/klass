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

package cool.klass.model.meta.domain;

import java.util.Objects;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.meta.domain.api.Element;
import cool.klass.model.meta.domain.api.source.ElementWithSourceCode;
import cool.klass.model.meta.domain.api.source.SourceCode;
import cool.klass.model.meta.domain.api.source.SourceCode.SourceCodeBuilder;
import org.antlr.v4.runtime.ParserRuleContext;

public abstract class AbstractElement
	implements ElementWithSourceCode
{
	@Nonnull
	private final ParserRuleContext elementContext;

	/**
	 * The type of sourceCode is null only for Elements that don't appear in source code, like PrimitiveType declarations.
	 */
	@Nullable
	private final SourceCode sourceCode;

	protected AbstractElement(@Nonnull ParserRuleContext elementContext, @Nullable SourceCode sourceCode)
	{
		this.elementContext = Objects.requireNonNull(elementContext);
		this.sourceCode = sourceCode;
	}

	@Override
	public SourceCode getSourceCodeObject()
	{
		return Objects.requireNonNull(this.sourceCode);
	}

	@Override
	@Nonnull
	public ParserRuleContext getElementContext()
	{
		return this.elementContext;
	}

	public abstract static class ElementBuilder<BuiltElement extends Element>
	{
		@Nonnull
		protected final ParserRuleContext elementContext;

		@Nullable
		protected final SourceCodeBuilder sourceCode;

		protected BuiltElement element;

		protected ElementBuilder(@Nonnull ParserRuleContext elementContext, @Nullable SourceCodeBuilder sourceCode)
		{
			this.elementContext = Objects.requireNonNull(elementContext);
			this.sourceCode = sourceCode;
		}

		@Nonnull
		public final BuiltElement build()
		{
			if (this.element != null)
			{
				throw new IllegalStateException();
			}
			this.element = Objects.requireNonNull(this.buildUnsafe());
			this.buildChildren();
			return this.element;
		}

		@Nonnull
		protected abstract BuiltElement buildUnsafe();

		protected void buildChildren()
		{
		}

		@Nonnull
		public final BuiltElement getElement()
		{
			return Objects.requireNonNull(this.element);
		}
	}
}
