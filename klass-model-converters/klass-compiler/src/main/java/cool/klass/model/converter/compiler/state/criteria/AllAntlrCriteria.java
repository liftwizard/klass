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
import cool.klass.model.converter.compiler.state.AntlrRelationship;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.parameter.AntlrParameter;
import cool.klass.model.meta.domain.criteria.AllCriteriaImpl.AllCriteriaBuilder;
import cool.klass.model.meta.grammar.KlassParser.CriteriaAllContext;
import org.eclipse.collections.api.map.OrderedMap;

public class AllAntlrCriteria
	extends AntlrCriteria
{
	private AllCriteriaBuilder elementBuilder;

	public AllAntlrCriteria(@Nonnull CriteriaAllContext elementContext, @Nonnull IAntlrElement criteriaOwner)
	{
		super(elementContext, criteriaOwner);
	}

	@Nonnull
	@Override
	public CriteriaAllContext getElementContext()
	{
		return (CriteriaAllContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public AllCriteriaBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.elementBuilder = new AllCriteriaBuilder(
			(CriteriaAllContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder()
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public AllCriteriaBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.getSurroundingElement(AntlrRelationship.class).ifPresent((relationship) ->
			relationship.reportUnsupported(compilerAnnotationHolder, "ERR_REL_CRT", this, "cannot use 'all'")
		);
	}

	@Override
	public void resolveServiceVariables(@Nonnull OrderedMap<String, AntlrParameter> formalParametersByName)
	{
		// Intentionally blank
	}

	@Override
	public void resolveTypes()
	{
		// Intentionally blank
	}

	@Override
	public boolean filtersRows()
	{
		// The all criteria matches every row
		return false;
	}

	@Override
	public void visit(AntlrCriteriaVisitor visitor)
	{
		visitor.visitAll(this);
	}
}
