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

import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.criteria.OperatorAntlrCriteria;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.meta.domain.operator.AbstractOperator.AbstractOperatorBuilder;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;

public abstract class AntlrOperator
	extends AntlrElement
{
	protected final String operatorText;
	protected final OperatorAntlrCriteria owningOperatorAntlrCriteria;

	protected AntlrOperator(
		@Nonnull ParserRuleContext elementContext,
		@Nonnull String operatorText,
		@Nonnull OperatorAntlrCriteria owningOperatorAntlrCriteria
	)
	{
		super(elementContext);
		this.operatorText = Objects.requireNonNull(operatorText);
		this.owningOperatorAntlrCriteria = Objects.requireNonNull(owningOperatorAntlrCriteria);
	}

	@Nonnull
	public String getOperatorText()
	{
		return this.operatorText;
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningOperatorAntlrCriteria);
	}

	@Nonnull
	public abstract AbstractOperatorBuilder<?> build();

	@Override
	@Nonnull
	public abstract AbstractOperatorBuilder<?> getElementBuilder();

	public static boolean areCompatible(
		@Nonnull ListIterable<AntlrType> sourceTypes,
		@Nonnull ListIterable<AntlrType> targetTypes
	)
	{
		return (
			sourceTypes.isEmpty() ||
			targetTypes.isEmpty() ||
			sourceTypes.equals(targetTypes) ||
			(sourceTypes.size() == 1 && targetTypes.contains(sourceTypes.getOnly())) ||
			(targetTypes.size() == 1 && sourceTypes.contains(targetTypes.getOnly()))
		);
	}

	protected void reportOperandsOfDifferentTypes(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull ListIterable<AntlrType> sourceTypes,
		@Nonnull ListIterable<AntlrType> targetTypes
	)
	{
		if (AntlrOperator.areCompatible(sourceTypes, targetTypes))
		{
			return;
		}

		AntlrExpressionValue sourceValue = this.owningOperatorAntlrCriteria.getSourceValue();
		AntlrExpressionValue targetValue = this.owningOperatorAntlrCriteria.getTargetValue();
		this.reportIncomparableOperands(
			compilerAnnotationHolder,
			annotationCode,
			"values of the same type",
			Lists.immutable.with(sourceValue, targetValue),
			sourceValue
				.getMismatchedTypeElements(targetTypes)
				.newWithAll(targetValue.getMismatchedTypeElements(sourceTypes))
		);
	}

	/**
	 * Reports the declared types and literals that don't match, located at the first operand in the criteria rather than at its declared type.
	 */
	protected void reportIncomparableOperands(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull String comparedValues,
		@Nonnull ImmutableList<AntlrExpressionValue> operands,
		@Nonnull ImmutableList<IAntlrElement> mismatchedTypeElements
	)
	{
		String message = String.format(
			"Operator '%s' compares %s, but %s.",
			this.operatorText,
			comparedValues,
			operands
				.collect(
					(operand) ->
						operand.getKindAndName() + " has type " + operand.getPossibleTypes().getFirst().getName()
				)
				.makeString(" and ")
		);
		ImmutableList<IAntlrElement> references = operands.flatCollect(AntlrExpressionValue::getReferences);
		compilerAnnotationHolder.add(
			annotationCode,
			message,
			references.getFirstOptional().orElse(operands.getFirst()),
			mismatchedTypeElements,
			references.newWithAll(operands.flatCollect(AntlrExpressionValue::getReferencedDeclarations)),
			AnnotationSeverity.ERROR
		);
	}

	public abstract void checkTypes(
		CompilerAnnotationHolder compilerAnnotationHolder,
		ListIterable<AntlrType> sourceTypes,
		ListIterable<AntlrType> targetTypes
	);
}
