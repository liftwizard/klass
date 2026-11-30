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

import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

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

/**
 * Converts the relationship of an association into the condition of a Legend join.
 * Supports equalities between a column of each class and comparisons of a column to null, joined with "and".
 * Collects a reason for every other part of the relationship, so a caller can report all of them at once.
 */
final class LegendPureJoinConditionVisitor
	implements CriteriaVisitor
{
	@Nullable
	private final String thisAlias;

	@Nullable
	private final String typeAlias;

	private final MutableList<String> conditions = Lists.mutable.empty();

	private final MutableList<String> unsupportedReasons = Lists.mutable.empty();

	private LegendPureJoinConditionVisitor(@Nullable String thisAlias, @Nullable String typeAlias)
	{
		this.thisAlias = thisAlias;
		this.typeAlias = typeAlias;
	}

	/**
	 * @param thisAlias what to call the table of "this" in the condition, or null for the table's own name
	 * @param typeAlias what to call the table of the named type in the condition, or null for the table's own name
	 */
	@Nonnull
	static LegendPureJoinConditionVisitor visit(
		@Nonnull Criteria criteria,
		@Nullable String thisAlias,
		@Nullable String typeAlias
	)
	{
		var visitor = new LegendPureJoinConditionVisitor(thisAlias, typeAlias);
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
		return String.join(" and ", this.conditions);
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
			Optional<String> sourceColumn = this.getColumn(sourceValue);
			if (nullOperator.isPresent() && sourceColumn.isPresent())
			{
				this.conditions.add(sourceColumn.get() + nullOperator.get());
			}
			return;
		}

		boolean isEquality = "==".equals(operatorText);
		if (!isEquality)
		{
			this.unsupportedReasons.add("the relationship uses the operator '" + operatorText + "'");
		}

		if (
			isEquality &&
			LegendPureJoinConditionVisitor.isTemporalRange(sourceValue) &&
			LegendPureJoinConditionVisitor.isTemporalRange(targetValue)
		)
		{
			// Legend applies the milestoning dates of both tables itself
			return;
		}

		Optional<String> sourceColumn = this.getColumn(sourceValue);
		Optional<String> targetColumn = this.getColumn(targetValue);
		if (isEquality && sourceColumn.isPresent() && targetColumn.isPresent())
		{
			this.conditions.add(sourceColumn.get() + " = " + targetColumn.get());
		}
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

	private static boolean isTemporalRange(@Nonnull ExpressionValue expressionValue)
	{
		return (
			expressionValue instanceof MemberReferencePath memberReferencePath &&
			memberReferencePath.getProperty().isTemporalRange()
		);
	}

	@Override
	public void visitEdgePoint(@Nonnull EdgePointCriteria edgePointCriteria)
	{
		// Legend applies the milestoning dates of both tables, so it cannot join to every version of a row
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
		if (property.isTemporalRange())
		{
			String message =
				"the relationship compares the temporal range %s.%s with something other than a temporal range".formatted(
					klass.getName(),
					property.getName()
				);
			this.unsupportedReasons.add(message);
			return Optional.empty();
		}

		Klass columnOwner = LegendPureTables.getColumnOwner(klass, property);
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

		String alias = memberReferencePath instanceof ThisMemberReferencePath ? this.thisAlias : this.typeAlias;
		String table = alias == null ? LegendPureNames.getTableName(klass) : alias;
		return Optional.of(table + '.' + LegendPureNames.getColumnName(property));
	}
}
