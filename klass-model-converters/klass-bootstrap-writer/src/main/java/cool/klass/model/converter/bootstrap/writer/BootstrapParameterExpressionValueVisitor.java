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

package cool.klass.model.converter.bootstrap.writer;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.parameter.Parameter;
import cool.klass.model.meta.domain.api.value.ExpressionValue;
import cool.klass.model.meta.domain.api.value.ExpressionValueVisitor;
import cool.klass.model.meta.domain.api.value.ParameterReference;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import cool.klass.model.meta.domain.api.value.TypeMemberReferencePath;
import cool.klass.model.meta.domain.api.value.literal.BooleanLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.EnumerationLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.FloatingPointLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.IntegerLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.LiteralListValue;
import cool.klass.model.meta.domain.api.value.literal.NullLiteral;
import cool.klass.model.meta.domain.api.value.literal.StringLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.UserLiteral;
import org.eclipse.collections.api.map.ImmutableMap;

public class BootstrapParameterExpressionValueVisitor
	implements ExpressionValueVisitor
{
	private final ImmutableMap<
		ExpressionValue,
		klass.model.meta.domain.ExpressionValue
	> expressionValuesByExpressionValue;
	private final ImmutableMap<Parameter, klass.model.meta.domain.Parameter> bootstrappedParametersByParameter;

	public BootstrapParameterExpressionValueVisitor(
		ImmutableMap<ExpressionValue, klass.model.meta.domain.ExpressionValue> expressionValuesByExpressionValue,
		ImmutableMap<Parameter, klass.model.meta.domain.Parameter> bootstrappedParametersByParameter
	)
	{
		this.expressionValuesByExpressionValue = Objects.requireNonNull(expressionValuesByExpressionValue);
		this.bootstrappedParametersByParameter = bootstrappedParametersByParameter;
	}

	@Override
	public void visitTypeMember(@Nonnull TypeMemberReferencePath typeMemberExpressionValue)
	{
	}

	@Override
	public void visitThisMember(@Nonnull ThisMemberReferencePath thisMemberExpressionValue)
	{
	}

	@Override
	public void visitParameterReference(@Nonnull ParameterReference parameterReference)
	{
		var bootstrappedExpressionValue = this.expressionValuesByExpressionValue.get(parameterReference);

		var bootstrappedParameterReference = new klass.model.meta.domain.ParameterReference();
		bootstrappedParameterReference.setId(bootstrappedExpressionValue.getId());
		bootstrappedParameterReference.insert();

		klass.model.meta.domain.Parameter parameter = this.bootstrappedParametersByParameter.get(
			parameterReference.getParameter()
		);
		bootstrappedParameterReference.setParameterId(parameter.getId());
	}

	@Override
	public void visitBooleanLiteral(@Nonnull BooleanLiteralValue booleanLiteralValue)
	{
		// Inserted by BootstrapExpressionValueVisitor, because a literal does not refer to a parameter
	}

	@Override
	public void visitIntegerLiteral(@Nonnull IntegerLiteralValue integerLiteralValue)
	{
		// Inserted by BootstrapExpressionValueVisitor, because a literal does not refer to a parameter
	}

	@Override
	public void visitFloatingPointLiteral(@Nonnull FloatingPointLiteralValue floatingPointLiteralValue)
	{
		// Inserted by BootstrapExpressionValueVisitor, because a literal does not refer to a parameter
	}

	@Override
	public void visitStringLiteral(@Nonnull StringLiteralValue stringLiteralValue)
	{
		// Inserted by BootstrapExpressionValueVisitor, because a literal does not refer to a parameter
	}

	// TODO: Support enumeration literals
	@Override
	public void visitEnumerationLiteral(@Nonnull EnumerationLiteralValue enumerationLiteralValue)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ": enumeration literals are not supported yet"
		);
	}

	@Override
	public void visitLiteralList(@Nonnull LiteralListValue literalListValue)
	{
		literalListValue.getLiteralValues().each((literalValue) -> literalValue.visit(this));
	}

	@Override
	public void visitUserLiteral(@Nonnull UserLiteral userLiteral)
	{
		var bootstrappedExpressionValue = this.expressionValuesByExpressionValue.get(userLiteral);

		var bootstrappedUserLiteral = new klass.model.meta.domain.UserLiteral();
		bootstrappedUserLiteral.setId(bootstrappedExpressionValue.getId());
		bootstrappedUserLiteral.insert();
	}

	@Override
	public void visitNullLiteral(@Nonnull NullLiteral nullLiteral)
	{
		// Inserted by BootstrapExpressionValueVisitor, because a literal does not refer to a parameter
	}
}
