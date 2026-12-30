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

package cool.klass.generator.legend.pure;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.criteria.AllCriteria;
import cool.klass.model.meta.domain.api.criteria.AndCriteria;
import cool.klass.model.meta.domain.api.criteria.Criteria;
import cool.klass.model.meta.domain.api.criteria.CriteriaVisitor;
import cool.klass.model.meta.domain.api.criteria.EdgePointCriteria;
import cool.klass.model.meta.domain.api.criteria.OperatorCriteria;
import cool.klass.model.meta.domain.api.criteria.OrCriteria;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.value.ExpressionValue;
import cool.klass.model.meta.domain.api.value.MemberReferencePath;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import cool.klass.model.meta.domain.api.value.literal.NullLiteral;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;

final class LegendPureJoinConditionVisitor
	implements CriteriaVisitor
{
	@Nonnull
	private final String thisTable;

	@Nonnull
	private final String typeTable;

	private final MutableList<String> conditions = Lists.mutable.empty();

	private final MutableList<String> unsupportedReasons = Lists.mutable.empty();

	private LegendPureJoinConditionVisitor(@Nonnull String thisTable, @Nonnull String typeTable)
	{
		this.thisTable = Objects.requireNonNull(thisTable);
		this.typeTable = Objects.requireNonNull(typeTable);
	}

	@Nonnull
	static LegendPureJoinConditionVisitor visit(
		@Nonnull Criteria criteria,
		@Nonnull String thisTable,
		@Nonnull String typeTable
	)
	{
		var visitor = new LegendPureJoinConditionVisitor(thisTable, typeTable);
		criteria.visit(visitor);
		if (visitor.conditions.isEmpty() && visitor.unsupportedReasons.isEmpty())
		{
			visitor.unsupportedReasons.add("the relationship compares no columns");
		}
		return visitor;
	}

	@Nonnull
	String getCondition()
	{
		return this.conditions.makeString(" and ");
	}

	@Nonnull
	ImmutableList<String> getUnsupportedReasons()
	{
		return this.unsupportedReasons.distinct().toImmutable();
	}

	@Override
	public void visitAll(@Nonnull AllCriteria allCriteria)
	{
		this.unsupportedReasons.add("the relationship is 'all'");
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
		this.unsupportedReasons.add("the relationship uses 'or'");
		orCriteria.getLeft().visit(this);
		orCriteria.getRight().visit(this);
	}

	@Override
	public void visitOperator(@Nonnull OperatorCriteria operatorCriteria)
	{
		String operatorText = operatorCriteria.getOperator().getOperatorText();
		ExpressionValue sourceValue = operatorCriteria.getSourceValue();
		ExpressionValue targetValue = operatorCriteria.getTargetValue();

		if (targetValue instanceof NullLiteral)
		{
			Optional<String> nullOperator = this.getNullOperator(operatorText);
			this.getColumn(sourceValue)
				.flatMap((column) -> nullOperator.map((operator) -> column + operator))
				.ifPresent(this.conditions::add);
			return;
		}

		Optional<String> sourceColumn = this.getColumn(sourceValue);
		Optional<String> targetColumn = this.getColumn(targetValue);
		if (!"==".equals(operatorText))
		{
			this.unsupportedReasons.add("the relationship uses the operator '" + operatorText + "'");
			return;
		}

		sourceColumn
			.flatMap((source) -> targetColumn.map((target) -> source + " = " + target))
			.ifPresent(this.conditions::add);
	}

	@Nonnull
	private Optional<String> getNullOperator(@Nonnull String operatorText)
	{
		return switch (operatorText)
		{
			case "==" -> Optional.of(" is null");
			case "!=" -> Optional.of(" is not null");
			default ->
			{
				this.unsupportedReasons.add("the relationship compares null with the operator '" + operatorText + "'");
				yield Optional.empty();
			}
		};
	}

	@Override
	public void visitEdgePoint(@Nonnull EdgePointCriteria edgePointCriteria)
	{
		this.unsupportedReasons.add("the relationship uses 'equalsEdgePoint'");
	}

	@Nonnull
	private Optional<String> getColumn(@Nonnull ExpressionValue expressionValue)
	{
		if (
			!(expressionValue instanceof MemberReferencePath memberReferencePath) ||
			memberReferencePath.getAssociationEnds().notEmpty()
		)
		{
			this.unsupportedReasons.add("the relationship compares something other than properties of the two classes");
			return Optional.empty();
		}

		Klass klass = memberReferencePath.getKlass();
		DataTypeProperty property = memberReferencePath.getProperty();
		Klass columnOwner = LegendPureStoreGenerator.getColumnOwner(klass, property);
		if (columnOwner != klass)
		{
			String message = "the column of %s.%s is in the table of the superclass %s".formatted(
				klass.getName(),
				property.getName(),
				columnOwner.getName()
			);
			this.unsupportedReasons.add(message);
			return Optional.empty();
		}

		String table = memberReferencePath instanceof ThisMemberReferencePath ? this.thisTable : this.typeTable;
		return Optional.of(table + '.' + LegendPureNames.getColumnName(property));
	}
}
