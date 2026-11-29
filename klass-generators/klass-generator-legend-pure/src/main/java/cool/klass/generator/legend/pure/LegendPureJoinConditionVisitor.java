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

import java.util.ArrayList;
import java.util.List;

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

/**
 * Converts the relationship of an association into the condition of a Legend join. Supports equalities between a
 * column of each class and comparisons of a column to null, joined with "and". Throws {@link UnsupportedOperationException} for anything else.
 */
final class LegendPureJoinConditionVisitor
	implements CriteriaVisitor
{
	@Nullable
	private final String thisAlias;

	@Nullable
	private final String typeAlias;

	private final List<String> conditions = new ArrayList<>();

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
	static String getCondition(@Nonnull Criteria criteria, @Nullable String thisAlias, @Nullable String typeAlias)
	{
		var visitor = new LegendPureJoinConditionVisitor(thisAlias, typeAlias);
		criteria.visit(visitor);
		if (visitor.conditions.isEmpty())
		{
			throw new UnsupportedOperationException("the relationship compares no columns");
		}
		return String.join(" and ", visitor.conditions);
	}

	@Override
	public void visitAll(@Nonnull AllCriteria allCriteria)
	{
		throw new UnsupportedOperationException("the relationship is 'all'");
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
		throw new UnsupportedOperationException("the relationship uses 'or'");
	}

	@Override
	public void visitOperator(@Nonnull OperatorCriteria operatorCriteria)
	{
		String operatorText = operatorCriteria.getOperator().getOperatorText();
		if (operatorCriteria.getTargetValue() instanceof NullLiteral)
		{
			String nullOperator = switch (operatorText)
			{
				case "==" -> " is null";
				case "!=" -> " is not null";
				default -> throw getUnsupportedOperator(operatorText);
			};
			this.conditions.add(
				this.getColumn(getMemberReferencePath(operatorCriteria.getSourceValue())) + nullOperator
			);
			return;
		}

		if (!"==".equals(operatorText))
		{
			throw getUnsupportedOperator(operatorText);
		}

		MemberReferencePath source = getMemberReferencePath(operatorCriteria.getSourceValue());
		MemberReferencePath target = getMemberReferencePath(operatorCriteria.getTargetValue());
		if (source.getProperty().isTemporal() || target.getProperty().isTemporal())
		{
			// Legend applies the milestoning dates of both tables itself
			return;
		}

		this.conditions.add(this.getColumn(source) + " = " + this.getColumn(target));
	}

	@Nonnull
	private static UnsupportedOperationException getUnsupportedOperator(@Nonnull String operatorText)
	{
		return new UnsupportedOperationException("the relationship uses the operator '" + operatorText + "'");
	}

	@Override
	public void visitEdgePoint(@Nonnull EdgePointCriteria edgePointCriteria)
	{
		// Legend applies the milestoning dates of both tables itself
	}

	@Nonnull
	private static MemberReferencePath getMemberReferencePath(@Nonnull ExpressionValue expressionValue)
	{
		if (
			expressionValue instanceof MemberReferencePath memberReferencePath &&
			memberReferencePath.getAssociationEnds().isEmpty()
		)
		{
			return memberReferencePath;
		}
		throw new UnsupportedOperationException(
			"the relationship compares something other than properties of the two classes"
		);
	}

	@Nonnull
	private String getColumn(@Nonnull MemberReferencePath memberReferencePath)
	{
		Klass klass = memberReferencePath.getKlass();
		DataTypeProperty property = memberReferencePath.getProperty();
		Klass columnOwner = LegendPureTables.getColumnOwner(klass, property);
		if (columnOwner != klass)
		{
			String message = "the column of %s.%s is in the table of the superclass %s".formatted(
				klass.getName(),
				property.getName(),
				columnOwner.getName()
			);
			throw new UnsupportedOperationException(message);
		}

		String alias = memberReferencePath instanceof ThisMemberReferencePath ? this.thisAlias : this.typeAlias;
		String table = alias == null ? LegendPureNames.getTableName(klass) : alias;
		return table + '.' + LegendPureNames.getColumnName(property);
	}
}
