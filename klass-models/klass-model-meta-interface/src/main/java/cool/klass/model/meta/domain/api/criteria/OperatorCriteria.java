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

package cool.klass.model.meta.domain.api.criteria;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.operator.Operator;
import cool.klass.model.meta.domain.api.value.ExpressionValue;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import cool.klass.model.meta.domain.api.value.TypeMemberReferencePath;

public interface OperatorCriteria
	extends Criteria
{
	@Nonnull
	Operator getOperator();

	@Nonnull
	ExpressionValue getSourceValue();

	@Nonnull
	ExpressionValue getTargetValue();

	@Override
	default void visit(@Nonnull CriteriaVisitor visitor)
	{
		visitor.visitOperator(this);
	}

	@Override
	default boolean filtersRows()
	{
		boolean hasThisReference =
			this.getSourceValue() instanceof ThisMemberReferencePath ||
			this.getTargetValue() instanceof ThisMemberReferencePath;
		boolean hasTypeReference =
			this.getSourceValue() instanceof TypeMemberReferencePath ||
			this.getTargetValue() instanceof TypeMemberReferencePath;
		return !hasThisReference || !hasTypeReference;
	}

	@Override
	default boolean joinsRows()
	{
		return !this.filtersRows();
	}
}
