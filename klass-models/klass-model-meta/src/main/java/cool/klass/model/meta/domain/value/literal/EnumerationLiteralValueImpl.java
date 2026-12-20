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

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.meta.domain.EnumerationLiteralImpl.EnumerationLiteralBuilder;
import cool.klass.model.meta.domain.api.Element;
import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.source.SourceCode;
import cool.klass.model.meta.domain.api.source.SourceCode.SourceCodeBuilder;
import cool.klass.model.meta.domain.api.value.literal.EnumerationLiteralValue;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;

public final class EnumerationLiteralValueImpl
	extends AbstractLiteralValue
	implements EnumerationLiteralValue
{
	@Nonnull
	private final EnumerationLiteral enumerationLiteral;

	private EnumerationLiteralValueImpl(
		@Nonnull TypeMemberReferencePathContext elementContext,
		@Nonnull Optional<Element> macroElement,
		@Nullable SourceCode sourceCode,
		@Nonnull EnumerationLiteral enumerationLiteral
	)
	{
		super(elementContext, macroElement, sourceCode);
		this.enumerationLiteral = Objects.requireNonNull(enumerationLiteral);
	}

	@Nonnull
	@Override
	public TypeMemberReferencePathContext getElementContext()
	{
		return (TypeMemberReferencePathContext) super.getElementContext();
	}

	@Override
	@Nonnull
	public EnumerationLiteral getEnumerationLiteral()
	{
		return this.enumerationLiteral;
	}

	public static final class EnumerationLiteralValueBuilder
		extends AbstractLiteralValueBuilder<EnumerationLiteralValueImpl>
	{
		@Nonnull
		private final EnumerationLiteralBuilder enumerationLiteralBuilder;

		public EnumerationLiteralValueBuilder(
			@Nonnull TypeMemberReferencePathContext elementContext,
			@Nonnull Optional<ElementBuilder<?>> macroElement,
			@Nullable SourceCodeBuilder sourceCode,
			@Nonnull EnumerationLiteralBuilder enumerationLiteralBuilder
		)
		{
			super(elementContext, macroElement, sourceCode);
			this.enumerationLiteralBuilder = Objects.requireNonNull(enumerationLiteralBuilder);
		}

		@Override
		@Nonnull
		protected EnumerationLiteralValueImpl buildUnsafe()
		{
			return new EnumerationLiteralValueImpl(
				(TypeMemberReferencePathContext) this.elementContext,
				this.macroElement.map(ElementBuilder::getElement),
				this.sourceCode.build(),
				this.enumerationLiteralBuilder.getElement()
			);
		}
	}
}
