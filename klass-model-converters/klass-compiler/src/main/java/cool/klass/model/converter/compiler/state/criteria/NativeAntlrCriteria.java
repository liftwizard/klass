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

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.parameter.AntlrParameter;
import cool.klass.model.meta.domain.criteria.AbstractCriteria.AbstractCriteriaBuilder;
import cool.klass.model.meta.grammar.KlassParser.CriteriaNativeContext;
import org.eclipse.collections.api.map.OrderedMap;

/**
 * The grammar accepts native criteria, but nothing implements them.
 * This class exists so that the compiler reports them as an error instead of crashing.
 */
public class NativeAntlrCriteria
	extends AntlrCriteria
{
	public NativeAntlrCriteria(
		@Nonnull CriteriaNativeContext elementContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		@Nonnull IAntlrElement criteriaOwner
	)
	{
		super(elementContext, compilationUnit, criteriaOwner);
	}

	@Nonnull
	@Override
	public CriteriaNativeContext getElementContext()
	{
		return (CriteriaNativeContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public AbstractCriteriaBuilder<?> build()
	{
		throw new AssertionError("Native criteria are reported as a compiler error, so they are never built");
	}

	@Nonnull
	@Override
	public AbstractCriteriaBuilder<?> getElementBuilder()
	{
		throw new AssertionError("Native criteria are reported as a compiler error, so they are never built");
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		// TODO: Implement native criteria
		compilerAnnotationHolder.add("ERR_CRT_NAT", "Native criteria are not supported.", this);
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
		// A native criteria can exclude any row
		return true;
	}

	@Override
	public void visit(AntlrCriteriaVisitor visitor)
	{
		visitor.visitNative(this);
	}
}
