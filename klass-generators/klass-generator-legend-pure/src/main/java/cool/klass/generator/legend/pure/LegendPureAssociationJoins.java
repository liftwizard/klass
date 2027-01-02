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

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.criteria.Criteria;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

record LegendPureAssociationJoins(
	@Nonnull Association association,
	@Nonnull LegendPureJoin sourceEndJoin,
	@Nonnull LegendPureJoin targetEndJoin,
	@Nonnull ImmutableList<String> unsupportedReasons
)
{
	private static final String JOIN_TARGET = "{target}";

	@Nonnull
	static LegendPureAssociationJoins of(@Nonnull Association association)
	{
		AssociationEnd sourceEnd = association.getSourceAssociationEnd();
		AssociationEnd targetEnd = association.getTargetAssociationEnd();
		Klass thisClass = sourceEnd.getType();
		Klass typeClass = targetEnd.getType();
		String thisTable = LegendPureNames.getTableName(thisClass);
		String typeTable = LegendPureNames.getTableName(typeClass);
		Criteria criteria = association.getCriteria();
		String name = association.getName();

		ImmutableList<String> transientReasons = Lists.immutable
			.with(thisClass, typeClass)
			.distinct()
			.select(Klass::isTransient)
			.collect(LegendPureAssociationJoins::getTransientReason);

		if (thisClass != typeClass)
		{
			var visitor = LegendPureJoinConditionVisitor.visit(criteria, thisTable, typeTable);
			var join = new LegendPureJoin(name, visitor.getCondition());
			return new LegendPureAssociationJoins(
				association,
				join,
				join,
				transientReasons.newWithAll(visitor.getUnsupportedReasons())
			);
		}

		var sourceEndVisitor = LegendPureJoinConditionVisitor.visit(criteria, JOIN_TARGET, typeTable);
		var targetEndVisitor = LegendPureJoinConditionVisitor.visit(criteria, thisTable, JOIN_TARGET);
		return new LegendPureAssociationJoins(
			association,
			new LegendPureJoin(name + '_' + sourceEnd.getName(), sourceEndVisitor.getCondition()),
			new LegendPureJoin(name + '_' + targetEnd.getName(), targetEndVisitor.getCondition()),
			transientReasons.newWithAll(sourceEndVisitor.getUnsupportedReasons())
		);
	}

	@Nonnull
	private static String getTransientReason(@Nonnull Klass transientClass)
	{
		return "the class " + transientClass.getName() + " is transient and has no table";
	}

	boolean isSupported()
	{
		return this.unsupportedReasons.isEmpty();
	}

	@Nonnull
	ImmutableList<LegendPureJoin> getJoins()
	{
		return this.isSupported() ?
			Lists.immutable.with(this.sourceEndJoin, this.targetEndJoin).distinct() :
			Lists.immutable.empty();
	}

	@Nonnull
	String getUnsupportedMessage()
	{
		return "The association %s is not generated: %s.".formatted(
			this.association.getName(),
			this.unsupportedReasons.makeString("; ")
		);
	}
}
