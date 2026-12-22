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

package cool.klass.model.converter.compiler.state.operator;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.criteria.OperatorAntlrCriteria;
import cool.klass.model.meta.domain.operator.EqualityOperatorImpl.EqualityOperatorBuilder;
import cool.klass.model.meta.grammar.KlassParser.EqualityOperatorContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ListIterable;

public class AntlrEqualityOperator
	extends AntlrOperator
{
	private EqualityOperatorBuilder elementBuilder;

	public AntlrEqualityOperator(
		@Nonnull EqualityOperatorContext elementContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		@Nonnull String operatorText,
		@Nonnull OperatorAntlrCriteria owningOperatorAntlrCriteria
	)
	{
		super(elementContext, compilationUnit, operatorText, owningOperatorAntlrCriteria);
	}

	@Nonnull
	@Override
	public EqualityOperatorBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.elementBuilder = new EqualityOperatorBuilder(
			(EqualityOperatorContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.operatorText
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public EqualityOperatorBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}

	@Override
	public void checkTypes(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ListIterable<AntlrType> sourceTypes,
		@Nonnull ListIterable<AntlrType> targetTypes
	)
	{
		// TODO: If two string types have different maxLengths, warn or error
		if (AntlrOperator.areCompatible(sourceTypes, targetTypes))
		{
			return;
		}

		this.reportIncomparableOperands(
			compilerAnnotationHolder,
			"ERR_OPR_EQL",
			"values of the same type",
			Lists.immutable.with(
				this.owningOperatorAntlrCriteria.getSourceValue(),
				this.owningOperatorAntlrCriteria.getTargetValue()
			)
		);
	}
}
