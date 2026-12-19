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

package cool.klass.generator.relational.mapping;

import java.util.Objects;
import java.util.function.Function;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.criteria.AllCriteria;
import cool.klass.model.meta.domain.api.criteria.AndCriteria;
import cool.klass.model.meta.domain.api.criteria.CriteriaVisitor;
import cool.klass.model.meta.domain.api.criteria.EdgePointCriteria;
import cool.klass.model.meta.domain.api.criteria.OperatorCriteria;
import cool.klass.model.meta.domain.api.criteria.OrCriteria;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.value.ExpressionValue;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import cool.klass.model.meta.domain.api.value.TypeMemberReferencePath;
import cool.klass.model.meta.domain.api.value.literal.BooleanLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.FloatingPointLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.IntegerLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.NullLiteral;
import cool.klass.model.meta.domain.api.value.literal.StringLiteralValue;

/**
 * Writes the criteria of a relationship, like {@code this.id == Vote.questionId && Vote.score > 0}, as SQL conditions between two table aliases, each starting with {@code and}.
 */
public class SqlCriteriaVisitor
	implements CriteriaVisitor
{
	private static final String PREREQUISITE =
		"The compiler should have rejected this criteria in cool.klass.model.converter.compiler.state.criteria.AntlrCriteria.canFilterAggregation()";

	@Nonnull
	private final StringBuilder stringBuilder = new StringBuilder();

	@Nonnull
	private final String thisAlias;

	@Nonnull
	private final String typeAlias;

	@Nonnull
	private final Function<DataTypeProperty, String> columnNameFunction;

	public SqlCriteriaVisitor(
		@Nonnull String thisAlias,
		@Nonnull String typeAlias,
		@Nonnull Function<DataTypeProperty, String> columnNameFunction
	)
	{
		this.thisAlias = Objects.requireNonNull(thisAlias);
		this.typeAlias = Objects.requireNonNull(typeAlias);
		this.columnNameFunction = Objects.requireNonNull(columnNameFunction);
	}

	@Nonnull
	public String getSql()
	{
		return this.stringBuilder.toString();
	}

	@Override
	public void visitAll(@Nonnull AllCriteria allCriteria)
	{
		throw new AssertionError("Error at '" + allCriteria + "'. " + PREREQUISITE);
	}

	@Override
	public void visitAnd(@Nonnull AndCriteria andCriteria)
	{
		andCriteria.getLeft().visit(this);
		andCriteria.getRight().visit(this);
	}

	@Override
	public void visitOr(@Nonnull OrCriteria orCriteria)
	{
		// SQL binds "and" tighter than "or"
		var left = new SqlCriteriaVisitor(this.thisAlias, this.typeAlias, this.columnNameFunction);
		var right = new SqlCriteriaVisitor(this.thisAlias, this.typeAlias, this.columnNameFunction);
		orCriteria.getLeft().visit(left);
		orCriteria.getRight().visit(right);
		this.stringBuilder
			.append(" and (")
			.append(left.getSql().substring(" and ".length()))
			.append(" or ")
			.append(right.getSql().substring(" and ".length()))
			.append(")");
	}

	@Override
	public void visitOperator(@Nonnull OperatorCriteria operatorCriteria)
	{
		String operatorText = operatorCriteria.getOperator().getOperatorText();
		ExpressionValue source = operatorCriteria.getSourceValue();
		ExpressionValue target = operatorCriteria.getTargetValue();
		this.stringBuilder.append(" and ");
		if (source instanceof NullLiteral || target instanceof NullLiteral)
		{
			this.stringBuilder.append(this.getValueSql(source instanceof NullLiteral ? target : source));
			this.stringBuilder.append(operatorText.equals("==") ? " is null" : " is not null");
			return;
		}

		String sqlOperator = switch (operatorText)
		{
			case "==" -> "=";
			case "!=" -> "<>";
			case "<", ">", "<=", ">=" -> operatorText;
			default -> throw new AssertionError("Error at '" + operatorText + "'. " + PREREQUISITE);
		};
		this.stringBuilder.append(this.getValueSql(source));
		this.stringBuilder.append(" ").append(sqlOperator).append(" ");
		this.stringBuilder.append(this.getValueSql(target));
	}

	@Nonnull
	private String getValueSql(@Nonnull ExpressionValue expressionValue)
	{
		if (expressionValue instanceof ThisMemberReferencePath thisMember)
		{
			return this.thisAlias + "." + this.columnNameFunction.apply(thisMember.getProperty());
		}
		if (expressionValue instanceof TypeMemberReferencePath typeMember)
		{
			return this.typeAlias + "." + this.columnNameFunction.apply(typeMember.getProperty());
		}
		if (expressionValue instanceof StringLiteralValue stringLiteral)
		{
			return "'" + stringLiteral.getValue().replace("'", "''") + "'";
		}
		if (expressionValue instanceof IntegerLiteralValue integerLiteral)
		{
			return String.valueOf(integerLiteral.getValue());
		}
		if (expressionValue instanceof FloatingPointLiteralValue floatingPointLiteral)
		{
			return String.valueOf(floatingPointLiteral.getValue());
		}
		if (expressionValue instanceof BooleanLiteralValue booleanLiteral)
		{
			return String.valueOf(booleanLiteral.getValue());
		}
		throw new AssertionError("Error at '" + expressionValue + "'. " + PREREQUISITE);
	}

	@Override
	public void visitEdgePoint(@Nonnull EdgePointCriteria edgePointCriteria)
	{
		throw new AssertionError("Error at '" + edgePointCriteria + "'. " + PREREQUISITE);
	}
}
