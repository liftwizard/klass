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

package cool.klass.generator.reladomo;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.value.ExpressionValueVisitor;
import cool.klass.model.meta.domain.api.value.MemberReferencePath;
import cool.klass.model.meta.domain.api.value.ParameterReference;
import cool.klass.model.meta.domain.api.value.StoredValuePath;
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

class ExpressionValueToRelationshipVisitor
	implements ExpressionValueVisitor
{
	@Nonnull
	private final StringBuilder stringBuilder;

	private final boolean reverse;

	ExpressionValueToRelationshipVisitor(@Nonnull StringBuilder stringBuilder, boolean reverse)
	{
		this.stringBuilder = Objects.requireNonNull(stringBuilder);
		this.reverse = reverse;
	}

	@Override
	public void visitTypeMember(@Nonnull TypeMemberReferencePath typeMemberExpressionValue)
	{
		if (this.reverse)
		{
			this.stringBuilder.append("this.");
			this.stringBuilder.append(ExpressionValueToRelationshipVisitor.getAttributeName(typeMemberExpressionValue));
		}
		else
		{
			this.stringBuilder.append(typeMemberExpressionValue.getKlass().getName());
			this.stringBuilder.append('.');
			this.stringBuilder.append(ExpressionValueToRelationshipVisitor.getAttributeName(typeMemberExpressionValue));
		}
	}

	@Override
	public void visitThisMember(@Nonnull ThisMemberReferencePath thisMemberExpressionValue)
	{
		if (this.reverse)
		{
			this.stringBuilder.append(thisMemberExpressionValue.getKlass().getName());
			this.stringBuilder.append('.');
			this.stringBuilder.append(ExpressionValueToRelationshipVisitor.getAttributeName(thisMemberExpressionValue));
		}
		else
		{
			this.stringBuilder.append("this.");
			this.stringBuilder.append(ExpressionValueToRelationshipVisitor.getAttributeName(thisMemberExpressionValue));
		}
	}

	private static String getAttributeName(@Nonnull MemberReferencePath memberReferencePath)
	{
		StoredValuePath storedValuePath = memberReferencePath.getStoredValuePath();
		if (storedValuePath.associationEnds().notEmpty())
		{
			throw new UnsupportedOperationException(
				"Expected a value stored by '%s' but got: %s".formatted(
					memberReferencePath.getKlass().getName(),
					memberReferencePath
				)
			);
		}
		return storedValuePath.attributeName();
	}

	@Override
	public void visitParameterReference(@Nonnull ParameterReference parameterReference)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".visitParameterReference() not implemented yet"
		);
	}

	@Override
	public void visitBooleanLiteral(@Nonnull BooleanLiteralValue booleanLiteralValue)
	{
		this.stringBuilder.append(booleanLiteralValue.getValue());
	}

	@Override
	public void visitIntegerLiteral(@Nonnull IntegerLiteralValue integerLiteralValue)
	{
		this.stringBuilder.append(integerLiteralValue.getValue());
	}

	@Override
	public void visitFloatingPointLiteral(@Nonnull FloatingPointLiteralValue floatingPointLiteralValue)
	{
		this.stringBuilder.append(floatingPointLiteralValue.getValue());
	}

	@Override
	public void visitStringLiteral(@Nonnull StringLiteralValue stringLiteralValue)
	{
		this.stringBuilder.append(stringLiteralValue.getQuotedValue());
	}

	@Override
	public void visitEnumerationLiteral(@Nonnull EnumerationLiteralValue enumerationLiteralValue)
	{
		String prettyName = enumerationLiteralValue.getEnumerationLiteral().getPrettyName();
		this.stringBuilder.append(StringLiteralValue.quote(prettyName));
	}

	@Override
	public void visitLiteralList(@Nonnull LiteralListValue literalListValue)
	{
		this.stringBuilder.append('(');
		literalListValue.getLiteralValues().forEachWithIndex((literalValue, index) ->
		{
			this.stringBuilder.append(index == 0 ? "" : ", ");
			literalValue.visit(this);
		});
		this.stringBuilder.append(')');
	}

	@Override
	public void visitUserLiteral(@Nonnull UserLiteral userLiteral)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".visitUserLiteral() not implemented yet"
		);
	}

	@Override
	public void visitNullLiteral(@Nonnull NullLiteral nullLiteral)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".visitNullLiteral() not implemented yet"
		);
	}
}
