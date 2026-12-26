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

package cool.klass.model.converter.compiler.state.order;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.value.AntlrAssociationEndReference;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValueOwner;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.meta.domain.order.OrderByMemberReferencePathImpl.OrderByMemberReferencePathBuilder;
import cool.klass.model.meta.domain.value.ThisMemberReferencePathImpl.ThisMemberReferencePathBuilder;
import cool.klass.model.meta.grammar.KlassParser.OrderByMemberReferencePathContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrOrderByMemberReferencePath
	extends AntlrElement
	implements AntlrExpressionValueOwner
{
	@Nonnull
	private final AntlrOrderBy orderBy;

	private final int ordinal;

	private AntlrThisMemberReferencePath thisMemberReferencePath;

	@Nullable
	private AntlrOrderByDirection orderByDirection;

	private OrderByMemberReferencePathBuilder elementBuilder;

	public AntlrOrderByMemberReferencePath(
		@Nonnull OrderByMemberReferencePathContext elementContext,
		@Nonnull AntlrOrderBy orderBy,
		int ordinal
	)
	{
		super(elementContext);
		this.orderBy = Objects.requireNonNull(orderBy);
		this.ordinal = ordinal;
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.orderBy);
	}

	public int getOrdinal()
	{
		return this.ordinal;
	}

	public void enterOrderByDirection(@Nonnull AntlrOrderByDirection orderByDirection)
	{
		this.orderByDirection = Objects.requireNonNull(orderByDirection);
	}

	@Nullable
	public AntlrOrderByDirection getOrderByDirection()
	{
		return this.orderByDirection;
	}

	@Nonnull
	public AntlrThisMemberReferencePath getThisMemberReferencePath()
	{
		return this.thisMemberReferencePath;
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

	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		// TODO: ❗️ Redo context stack for error reporting
		this.thisMemberReferencePath.reportErrors(compilerAnnotationHolder);
		this.reportToManyAssociationEnds(compilerAnnotationHolder);
	}

	private void reportToManyAssociationEnds(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<AntlrAssociationEndReference> toManyReferences = this.thisMemberReferencePath
			.getAssociationEndReferences()
			.select((each) -> each.getAssociationEnd().isToMany())
			.toImmutableList();
		if (toManyReferences.isEmpty())
		{
			return;
		}

		ImmutableList<AntlrAssociationEnd> toManyEnds = toManyReferences
			.collect(AntlrAssociationEndReference::getAssociationEnd)
			.distinct();
		ImmutableList<String> names = toManyEnds.collect((each) -> String.format("'%s'", each));
		String message =
			names.size() == 1 ?
				String.format(
					"Association end %s is to-many, but an order-by path may only go through to-one association ends.",
					names.getOnly()
				) :
				String.format(
					"Association ends %s and %s are to-many, but an order-by path may only go through to-one association ends.",
					names.take(names.size() - 1).makeString(),
					names.getLast()
				);
		compilerAnnotationHolder.add(
			"ERR_ORD_MNY",
			message,
			toManyReferences.getFirst(),
			toManyEnds.collect(AntlrAssociationEnd::getMultiplicity),
			Lists.immutable
				.<IAntlrElement>withAll(toManyReferences)
				.newWithAll(toManyEnds.flatCollect(AntlrAssociationEnd::getQualifiedNameElements)),
			AnnotationSeverity.ERROR
		);
	}

	@Nonnull
	public OrderByMemberReferencePathBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		ThisMemberReferencePathBuilder thisMemberReferencePathBuilder = this.thisMemberReferencePath.build();

		this.elementBuilder = new OrderByMemberReferencePathBuilder(
			(OrderByMemberReferencePathContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.orderBy.getElementBuilder(),
			this.ordinal,
			thisMemberReferencePathBuilder
		);

		this.elementBuilder.setOrderByDirectionBuilder(this.orderByDirection.build());
		return this.elementBuilder;
	}

	@Override
	@Nonnull
	public OrderByMemberReferencePathBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}
}
