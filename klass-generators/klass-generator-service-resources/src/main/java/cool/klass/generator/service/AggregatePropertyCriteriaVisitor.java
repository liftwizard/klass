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

package cool.klass.generator.service;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.criteria.AllCriteria;
import cool.klass.model.meta.domain.api.criteria.AndCriteria;
import cool.klass.model.meta.domain.api.criteria.CriteriaVisitor;
import cool.klass.model.meta.domain.api.criteria.EdgePointCriteria;
import cool.klass.model.meta.domain.api.criteria.OperatorCriteria;
import cool.klass.model.meta.domain.api.criteria.OrCriteria;
import cool.klass.model.meta.domain.api.value.ExpressionValue;
import cool.klass.model.meta.domain.api.value.MemberReferencePath;

/**
 * Finds out whether a criteria reads an aggregate property, like {@code this.numberOfVotes >= minimumVotes}.
 */
public class AggregatePropertyCriteriaVisitor
	implements CriteriaVisitor
{
	private boolean readsAggregateProperty;

	public boolean readsAggregateProperty()
	{
		return this.readsAggregateProperty;
	}

	@Override
	public void visitAll(@Nonnull AllCriteria allCriteria)
	{
		// The all criteria reads no property
	}

	@Override
	public void visitAnd(@Nonnull AndCriteria andCriteria)
	{
		andCriteria.getLeft().visit(this);
		andCriteria.getRight().visit(this);
	}

	@Override
	public void visitOr(@Nonnull OrCriteria orCriteria)
	{
		orCriteria.getLeft().visit(this);
		orCriteria.getRight().visit(this);
	}

	@Override
	public void visitOperator(@Nonnull OperatorCriteria operatorCriteria)
	{
		this.visitExpressionValue(operatorCriteria.getSourceValue());
		this.visitExpressionValue(operatorCriteria.getTargetValue());
	}

	@Override
	public void visitEdgePoint(@Nonnull EdgePointCriteria edgePointCriteria)
	{
		this.visitExpressionValue(edgePointCriteria.getMemberExpressionValue());
	}

	private void visitExpressionValue(@Nonnull ExpressionValue expressionValue)
	{
		this.readsAggregateProperty |=
			expressionValue instanceof MemberReferencePath memberReferencePath &&
			memberReferencePath.getProperty().isAggregate();
	}
}
