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

package cool.klass.model.converter.compiler.state.criteria;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.value.AntlrMemberReferencePath;
import cool.klass.model.meta.domain.criteria.OrCriteriaImpl.OrCriteriaBuilder;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionOrContext;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrOrCriteria
	extends AntlrBinaryCriteria
{
	private OrCriteriaBuilder elementBuilder;

	public AntlrOrCriteria(@Nonnull CriteriaExpressionOrContext elementContext, @Nonnull IAntlrElement criteriaOwner)
	{
		super(elementContext, criteriaOwner);
	}

	@Nonnull
	@Override
	public CriteriaExpressionOrContext getElementContext()
	{
		return (CriteriaExpressionOrContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public OrCriteriaBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.elementBuilder = new OrCriteriaBuilder(
			(CriteriaExpressionOrContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.left.build(),
			this.right.build()
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public OrCriteriaBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		// TODO: Error if both clauses are identical, or if any left true subclause is a subclause of the right
		// Java | Probable bugs | Constant conditions & exceptions

		this.reportFiltersOnBothSides(compilerAnnotationHolder);
		super.reportErrors(compilerAnnotationHolder);
	}

	private void reportFiltersOnBothSides(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<OperatorAntlrCriteria> filters = this.getMemberFilters();
		if (filters.isEmpty() || this.isInsideOr())
		{
			return;
		}

		AntlrMemberReferencePath firstMember = filters.getFirst().getFilteredMember();
		filters
			.reject((filter) -> filter.getFilteredMember().isThisMember() == firstMember.isThisMember())
			.forEach((filter) ->
				filter.reportRelationshipProblem(
					compilerAnnotationHolder,
					"filters '%s' inside the same '||' as '%s', and every filter inside one '||' has to be on the same class".formatted(
						filter.getFilteredMember().getElementContext().getText(),
						firstMember.getElementContext().getText()
					)
				)
			);
	}

	@Override
	public void addForeignKeys()
	{
		// Both sides of an || only filter rows, because a join inside || is a compiler error, so there are no foreign keys to add
	}

	@Override
	public boolean filtersRows()
	{
		// Both sides of an || only filter rows, because a join inside || is a compiler error
		return true;
	}

	@Override
	public boolean canFilterAggregation()
	{
		return this.left.canFilterAggregation() && this.right.canFilterAggregation();
	}

	@Override
	public void visit(AntlrCriteriaVisitor visitor)
	{
		visitor.visitOr(this);
	}
}
