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
import cool.klass.model.converter.compiler.state.parameter.AntlrParameter;
import cool.klass.model.converter.compiler.state.value.AntlrMemberReferencePath;
import cool.klass.model.meta.domain.criteria.AbstractBinaryCriteria.AbstractBinaryCriteriaBuilder;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.OrderedMap;

public abstract class AntlrBinaryCriteria
	extends AntlrCriteria
{
	protected AntlrCriteria left;
	protected AntlrCriteria right;

	protected AntlrBinaryCriteria(@Nonnull ParserRuleContext elementContext, @Nonnull IAntlrElement criteriaOwner)
	{
		super(elementContext, criteriaOwner);
	}

	@Nonnull
	@Override
	public abstract AbstractBinaryCriteriaBuilder<?> build();

	@Nonnull
	@Override
	public abstract AbstractBinaryCriteriaBuilder<?> getElementBuilder();

	public AntlrCriteria getLeft()
	{
		return this.left;
	}

	public AntlrCriteria getRight()
	{
		return this.right;
	}

	public void setLeft(@Nonnull AntlrCriteria left)
	{
		if (this.left != null)
		{
			throw new IllegalStateException();
		}
		this.left = Objects.requireNonNull(left);
	}

	public void setRight(@Nonnull AntlrCriteria right)
	{
		if (this.right != null)
		{
			throw new IllegalStateException();
		}
		this.right = Objects.requireNonNull(right);
	}

	@Nonnull
	@Override
	public ImmutableList<AntlrMemberReferencePath> getMemberReferencePaths()
	{
		return this.left.getMemberReferencePaths().newWithAll(this.right.getMemberReferencePaths());
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		// TODO: Error if both clauses are identical, or if any left true subclause is a subclause of the right
		// Java | Probable bugs | Constant conditions & exceptions

		this.left.reportErrors(compilerAnnotationHolder);
		this.right.reportErrors(compilerAnnotationHolder);
	}

	@Nonnull
	@Override
	public final ImmutableList<OperatorAntlrCriteria> getMemberFilters()
	{
		return this.left.getMemberFilters().newWithAll(this.right.getMemberFilters());
	}

	@Nonnull
	@Override
	public final ImmutableList<OperatorAntlrCriteria> getJoins()
	{
		return this.left.getJoins().newWithAll(this.right.getJoins());
	}

	@Override
	public final boolean isMissingJoin()
	{
		return this.left.isMissingJoin() && this.right.isMissingJoin();
	}

	@Nonnull
	@Override
	public ImmutableList<RelationshipProblem> getRelationshipProblems()
	{
		return this.left.getRelationshipProblems().newWithAll(this.right.getRelationshipProblems());
	}

	@Override
	public final boolean allowsForeignKeys()
	{
		return this.left.allowsForeignKeys() && this.right.allowsForeignKeys();
	}

	@Override
	public final void resolveServiceVariables(@Nonnull OrderedMap<String, AntlrParameter> formalParametersByName)
	{
		this.left.resolveServiceVariables(formalParametersByName);
		this.right.resolveServiceVariables(formalParametersByName);
	}

	@Override
	public final void resolveTypes()
	{
		this.left.resolveTypes();
		this.right.resolveTypes();
	}
}
