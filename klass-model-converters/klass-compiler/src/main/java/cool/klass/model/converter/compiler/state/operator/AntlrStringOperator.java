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
import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.meta.domain.operator.StringOperatorImpl.StringOperatorBuilder;
import cool.klass.model.meta.grammar.KlassParser.StringOperatorContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;

public class AntlrStringOperator
	extends AntlrOperator
{
	private StringOperatorBuilder elementBuilder;

	public AntlrStringOperator(
		@Nonnull StringOperatorContext elementContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		@Nonnull String operatorText
	)
	{
		super(elementContext, compilationUnit, operatorText);
	}

	@Nonnull
	@Override
	public StringOperatorBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.elementBuilder = new StringOperatorBuilder(
			(StringOperatorContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.operatorText
		);

		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public StringOperatorBuilder getElementBuilder()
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
		if (
			sourceTypes.isEmpty() ||
			targetTypes.isEmpty() ||
			(sourceTypes.contains(AntlrPrimitiveType.STRING) && targetTypes.contains(AntlrPrimitiveType.STRING))
		)
		{
			return;
		}

		ImmutableList<AntlrExpressionValue> operands = Lists.immutable
			.with(this.owningOperatorAntlrCriteria.getSourceValue(), this.owningOperatorAntlrCriteria.getTargetValue())
			.reject((operand) -> operand.getPossibleTypes().contains(AntlrPrimitiveType.STRING));
		String message = String.format(
			"Operator '%s' compares strings, but %s.",
			this.operatorText,
			operands
				.collect((operand) -> operand.getDescription() + " has type " + operand.getPossibleTypes().getFirst())
				.makeString(" and ")
		);
		compilerAnnotationHolder.add(
			"ERR_OPR_STR",
			message,
			operands.flatCollect(AntlrExpressionValue::getOffendingTypes),
			AnnotationSeverity.ERROR
		);
	}
}
