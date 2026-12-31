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

import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.AssociationSide;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.MemberOperand;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.Operand;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.TextOperand;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValueVisitor;
import cool.klass.model.converter.compiler.state.value.AntlrMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrParameterReference;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrTypeMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.literal.AntlrBooleanLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrEnumerationLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrFloatingPointLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrIntegerLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrLiteralListValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrNullLiteral;
import cool.klass.model.converter.compiler.state.value.literal.AntlrStringLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrUserLiteral;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * Builds the {@link Operand} of the one expression value it visits, for a {@link CriteriaEquivalenceKey}.
 */
final class EquivalenceKeyExpressionValueVisitor
	implements AntlrExpressionValueVisitor
{
	@Nonnull
	private final AntlrClass sourceType;

	@Nonnull
	private final AntlrClass targetType;

	private Optional<Operand> operand;

	EquivalenceKeyExpressionValueVisitor(@Nonnull AntlrClass sourceType, @Nonnull AntlrClass targetType)
	{
		this.sourceType = sourceType;
		this.targetType = targetType;
	}

	/**
	 * Empty when the member did not resolve, which is already reported as its own error.
	 */
	Optional<Operand> getOperand()
	{
		return Objects.requireNonNull(this.operand);
	}

	/**
	 * {@code this} is the source end.
	 */
	@Override
	public void visitThisMember(@Nonnull AntlrThisMemberReferencePath thisMemberExpressionValue)
	{
		this.operand = EquivalenceKeyExpressionValueVisitor.getMemberOperand(
			thisMemberExpressionValue,
			AssociationSide.SOURCE
		);
	}

	/**
	 * A class name is the target end when it names the target class, which also covers a self-association, and the source end when it names only the source class.
	 */
	@Override
	public void visitTypeMember(@Nonnull AntlrTypeMemberReferencePath typeMemberExpressionValue)
	{
		AntlrClass klass = typeMemberExpressionValue.getKlass();
		if (klass == this.targetType)
		{
			this.operand = EquivalenceKeyExpressionValueVisitor.getMemberOperand(
				typeMemberExpressionValue,
				AssociationSide.TARGET
			);
		}
		else if (klass == this.sourceType)
		{
			this.operand = EquivalenceKeyExpressionValueVisitor.getMemberOperand(
				typeMemberExpressionValue,
				AssociationSide.SOURCE
			);
		}
		else
		{
			this.operand = Optional.empty();
		}
	}

	@Override
	public void visitParameterReference(@Nonnull AntlrParameterReference parameterReference)
	{
		this.setTextOperand(parameterReference);
	}

	@Override
	public void visitBooleanLiteral(@Nonnull AntlrBooleanLiteralValue booleanLiteralValue)
	{
		this.setTextOperand(booleanLiteralValue);
	}

	@Override
	public void visitIntegerLiteral(@Nonnull AntlrIntegerLiteralValue integerLiteralValue)
	{
		this.setTextOperand(integerLiteralValue);
	}

	@Override
	public void visitFloatingPointLiteral(@Nonnull AntlrFloatingPointLiteralValue floatingPointLiteral)
	{
		this.setTextOperand(floatingPointLiteral);
	}

	@Override
	public void visitStringLiteral(@Nonnull AntlrStringLiteralValue stringLiteralValue)
	{
		this.setTextOperand(stringLiteralValue);
	}

	@Override
	public void visitEnumerationLiteral(@Nonnull AntlrEnumerationLiteralValue enumerationLiteralValue)
	{
		this.setTextOperand(enumerationLiteralValue);
	}

	@Override
	public void visitLiteralList(@Nonnull AntlrLiteralListValue literalListValue)
	{
		this.setTextOperand(literalListValue);
	}

	@Override
	public void visitUserLiteral(@Nonnull AntlrUserLiteral userLiteral)
	{
		this.setTextOperand(userLiteral);
	}

	@Override
	public void visitNullLiteral(@Nonnull AntlrNullLiteral nullLiteral)
	{
		this.setTextOperand(nullLiteral);
	}

	private void setTextOperand(AntlrExpressionValue expressionValue)
	{
		this.operand = Optional.of(new TextOperand(expressionValue.getElementContext().getText()));
	}

	private static Optional<Operand> getMemberOperand(
		AntlrMemberReferencePath memberReferencePath,
		AssociationSide side
	)
	{
		AntlrDataTypeProperty<?> property = memberReferencePath
			.getDataTypePropertyReference()
			.getReferencedDeclaration();
		ImmutableList<AntlrAssociationEnd> associationEnds = memberReferencePath.getAssociationEnds();
		boolean isUnresolved = property.isError() || associationEnds.anySatisfy(AntlrAssociationEnd::isError);
		if (isUnresolved)
		{
			return Optional.empty();
		}

		return Optional.of(new MemberOperand(side, associationEnds, property));
	}
}
