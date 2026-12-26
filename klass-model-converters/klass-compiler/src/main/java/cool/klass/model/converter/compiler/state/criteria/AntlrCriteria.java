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
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrRelationship;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.parameter.AntlrParameter;
import cool.klass.model.meta.domain.criteria.AbstractCriteria.AbstractCriteriaBuilder;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.OrderedMap;

public abstract class AntlrCriteria
	extends AntlrElement
{
	@Nonnull
	private final IAntlrElement criteriaOwner;

	protected AntlrCriteria(@Nonnull ParserRuleContext elementContext, @Nonnull IAntlrElement criteriaOwner)
	{
		super(elementContext);
		this.criteriaOwner = Objects.requireNonNull(criteriaOwner);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.criteriaOwner);
	}

	@Nonnull
	public abstract AbstractCriteriaBuilder<?> build();

	@Nonnull
	@Override
	public abstract AbstractCriteriaBuilder<?> getElementBuilder();

	public abstract void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder);

	protected final void reportRelationshipProblem(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.getRelationshipProblem().ifPresent((problem) ->
			this.reportRelationshipProblem(compilerAnnotationHolder, problem)
		);
	}

	protected final void reportRelationshipProblem(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String problem
	)
	{
		this.getSurroundingElement(AntlrRelationship.class).ifPresent((relationship) ->
			relationship.reportUnsupported(compilerAnnotationHolder, "ERR_REL_CRT", this, problem)
		);
	}

	@Nonnull
	protected Optional<String> getRelationshipProblem()
	{
		return Optional.empty();
	}

	protected final boolean isInsideOr()
	{
		return this.criteriaOwner.getSurroundingElement(AntlrOrCriteria.class).isPresent();
	}

	@Nonnull
	public ImmutableList<OperatorAntlrCriteria> getMemberFilters()
	{
		return Lists.immutable.empty();
	}

	public abstract void resolveServiceVariables(@Nonnull OrderedMap<String, AntlrParameter> formalParametersByName);

	public abstract void resolveTypes();

	public boolean isMissingJoin()
	{
		return false;
	}

	public boolean allowsForeignKeys()
	{
		return false;
	}

	public void addForeignKeys()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".addForeignKeys() not implemented yet"
		);
	}

	/**
	 * Returns whether this criteria has a part that only filters rows, such as a comparison with a literal, instead of joining the two types.
	 * A relationship that filters rows can match no row even when its foreign key has a value.
	 */
	public abstract boolean filtersRows();

	/**
	 * {@return the parts of this criteria that filter rows and do not join the two types}
	 */
	@Nonnull
	public ImmutableList<AntlrCriteria> getFilterCriteria()
	{
		return this.filtersRows() ? Lists.immutable.with(this) : Lists.immutable.empty();
	}

	// TODO: Support 'in' and the string operators in the relationships that aggregations read
	public boolean canFilterAggregation()
	{
		return false;
	}

	public abstract void visit(AntlrCriteriaVisitor visitor);
}
