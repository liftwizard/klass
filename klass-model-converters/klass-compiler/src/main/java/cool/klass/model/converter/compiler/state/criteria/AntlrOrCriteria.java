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
import cool.klass.model.converter.compiler.state.AntlrRelationship.RelationshipProblem;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.meta.domain.criteria.OrCriteriaImpl.OrCriteriaBuilder;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionOrContext;
import org.eclipse.collections.api.factory.Lists;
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

		super.reportErrors(compilerAnnotationHolder);
	}

	@Nonnull
	@Override
	public ImmutableList<RelationshipProblem> getRelationshipProblems()
	{
		return super
			.getRelationshipProblems()
			.newWithAll(this.getFiltersOnBothSides())
			.newWithAll(this.getJoinsInsideOr());
	}

	private ImmutableList<RelationshipProblem> getFiltersOnBothSides()
	{
		ImmutableList<OperatorAntlrCriteria> filters = this.getMemberFilters();
		boolean filtersThis = filters.anySatisfy((filter) -> filter.getFilteredMember().isThisMember());
		boolean filtersType = filters.anySatisfy((filter) -> !filter.getFilteredMember().isThisMember());
		if (!filtersThis || !filtersType || this.isInsideOr())
		{
			return Lists.immutable.empty();
		}

		var description =
			"filters both classes inside one '||', and every filter inside one '||' has to be on the same class";
		return Lists.immutable.with(new RelationshipProblem(filters, Lists.immutable.empty(), description));
	}

	private ImmutableList<RelationshipProblem> getJoinsInsideOr()
	{
		ImmutableList<OperatorAntlrCriteria> joins = this.getJoins();
		if (joins.isEmpty() || this.isInsideOr())
		{
			return Lists.immutable.empty();
		}

		var description =
			"joins inside '||', which can only combine filters that compare a property with a literal or null";
		return Lists.immutable.with(new RelationshipProblem(joins, Lists.immutable.empty(), description));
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
	public void visit(AntlrCriteriaVisitor visitor)
	{
		visitor.visitOr(this);
	}
}
