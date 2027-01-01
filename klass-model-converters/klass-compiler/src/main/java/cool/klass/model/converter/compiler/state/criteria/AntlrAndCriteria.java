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
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.meta.domain.criteria.AndCriteriaImpl.AndCriteriaBuilder;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionAndContext;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.tuple.Pair;

public class AntlrAndCriteria
	extends AntlrBinaryCriteria
{
	private AndCriteriaBuilder elementBuilder;

	public AntlrAndCriteria(@Nonnull CriteriaExpressionAndContext elementContext, @Nonnull IAntlrElement criteriaOwner)
	{
		super(elementContext, criteriaOwner);
	}

	@Nonnull
	@Override
	public CriteriaExpressionAndContext getElementContext()
	{
		return (CriteriaExpressionAndContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public AndCriteriaBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.elementBuilder = new AndCriteriaBuilder(
			(CriteriaExpressionAndContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.left.build(),
			this.right.build()
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public AndCriteriaBuilder getElementBuilder()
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

	@Override
	public void addForeignKeys()
	{
		this.left.addForeignKeys();
		this.right.addForeignKeys();
	}

	@Nonnull
	@Override
	public ImmutableList<Pair<AntlrDataTypeProperty<?>, AntlrDataTypeProperty<?>>> getJoinedProperties()
	{
		return this.left.getJoinedProperties().newWithAll(this.right.getJoinedProperties());
	}

	@Nonnull
	@Override
	public ImmutableList<AntlrCriteria> getJoinCriteria()
	{
		return this.left.getJoinCriteria().newWithAll(this.right.getJoinCriteria());
	}

	@Override
	public boolean filtersRows()
	{
		return this.left.filtersRows() || this.right.filtersRows();
	}

	@Nonnull
	@Override
	public ImmutableList<AntlrCriteria> getFilterCriteria()
	{
		return this.left.getFilterCriteria().newWithAll(this.right.getFilterCriteria());
	}

	@Override
	public void visit(AntlrCriteriaVisitor visitor)
	{
		visitor.visitAnd(this);
	}
}
