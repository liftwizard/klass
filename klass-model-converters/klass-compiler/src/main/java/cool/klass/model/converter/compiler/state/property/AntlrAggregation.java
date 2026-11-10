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

package cool.klass.model.converter.compiler.state.property;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.meta.domain.api.property.AggregateFunction;
import cool.klass.model.meta.domain.property.AbstractDataTypeProperty.DataTypePropertyBuilder.AggregationBuilder;
import cool.klass.model.meta.grammar.KlassParser.AggregationContext;
import cool.klass.model.meta.grammar.KlassParser.MemberReferenceContext;

public class AntlrAggregation
	extends AntlrElement
{
	@Nonnull
	private final AntlrDataTypeProperty<?> owningProperty;

	@Nonnull
	private final AggregateFunction function;

	@Nonnull
	private final AntlrAssociationEnd associationEnd;

	public AntlrAggregation(
		@Nonnull AggregationContext elementContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		@Nonnull AntlrDataTypeProperty<?> owningProperty,
		@Nonnull AggregateFunction function,
		@Nonnull AntlrAssociationEnd associationEnd
	)
	{
		super(elementContext, compilationUnit);
		this.owningProperty = Objects.requireNonNull(owningProperty);
		this.function = Objects.requireNonNull(function);
		this.associationEnd = Objects.requireNonNull(associationEnd);
	}

	@Nonnull
	@Override
	public AggregationContext getElementContext()
	{
		return (AggregationContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningProperty);
	}

	@Nonnull
	public AggregateFunction getFunction()
	{
		return this.function;
	}

	@Nonnull
	public AntlrAssociationEnd getAssociationEnd()
	{
		return this.associationEnd;
	}

	@Nonnull
	public AggregationBuilder build()
	{
		Optional<MemberReferenceContext> memberReference = Optional.ofNullable(
			this.getElementContext().memberReference()
		);
		return new AggregationBuilder(
			this.function,
			this.associationEnd.getElementBuilder(),
			memberReference.map((context) ->
				this.associationEnd.getType().getDataTypePropertyByName(context.getText()).getElementBuilder()
			)
		);
	}
}
