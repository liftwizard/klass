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
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;

/**
 * The joins that map the two ends of an association, or every reason the generator cannot map it.
 * An association between two different tables needs one join, which Legend walks in either direction.
 * A self-association needs one join per end, because {@code {target}} fixes the direction.
 */
final class LegendPureAssociationJoins
{
	@Nonnull
	private final Association association;

	@Nonnull
	private final ImmutableList<LegendPureJoin> joins;

	@Nonnull
	private final ImmutableList<String> unsupportedReasons;

	private LegendPureAssociationJoins(
		@Nonnull Association association,
		@Nonnull ImmutableList<LegendPureJoin> joins,
		@Nonnull ImmutableList<String> unsupportedReasons
	)
	{
		this.association = association;
		this.joins = joins;
		this.unsupportedReasons = unsupportedReasons;
	}

	@Nonnull
	static LegendPureAssociationJoins of(@Nonnull Association association)
	{
		// In the relationship, "this" is the class that owns the target end, and the named type is the target end's type
		Klass thisClass = association.getTargetAssociationEnd().getOwningClassifier();
		Klass typeClass = association.getTargetAssociationEnd().getType();

		MutableList<String> unsupportedReasons = Lists.mutable.empty();
		Lists.immutable
			.with(thisClass, typeClass)
			.distinct()
			.select(Klass::isTransient)
			.forEach((each) ->
				unsupportedReasons.add("the class " + each.getName() + " is transient and has no table")
			);

		String name = association.getName();
		if (thisClass != typeClass)
		{
			var visitor = LegendPureJoinConditionVisitor.visit(association.getCriteria(), null, null);
			unsupportedReasons.addAllIterable(visitor.getUnsupportedReasons());
			ImmutableList<LegendPureJoin> joins = Lists.immutable.with(
				new LegendPureJoin(name, visitor.getCondition())
			);
			return LegendPureAssociationJoins.create(association, joins, unsupportedReasons);
		}

		var sourceEndVisitor = LegendPureJoinConditionVisitor.visit(association.getCriteria(), "{target}", null);
		var targetEndVisitor = LegendPureJoinConditionVisitor.visit(association.getCriteria(), null, "{target}");
		unsupportedReasons.addAllIterable(sourceEndVisitor.getUnsupportedReasons());
		unsupportedReasons.addAllIterable(targetEndVisitor.getUnsupportedReasons());
		ImmutableList<LegendPureJoin> joins = Lists.immutable.with(
			new LegendPureJoin(
				name + '_' + association.getSourceAssociationEnd().getName(),
				sourceEndVisitor.getCondition()
			),
			new LegendPureJoin(
				name + '_' + association.getTargetAssociationEnd().getName(),
				targetEndVisitor.getCondition()
			)
		);
		return LegendPureAssociationJoins.create(association, joins, unsupportedReasons);
	}

	@Nonnull
	private static LegendPureAssociationJoins create(
		@Nonnull Association association,
		@Nonnull ImmutableList<LegendPureJoin> joins,
		@Nonnull MutableList<String> unsupportedReasons
	)
	{
		ImmutableList<String> distinctReasons = unsupportedReasons.distinct().toImmutable();
		ImmutableList<LegendPureJoin> effectiveJoins = distinctReasons.isEmpty() ? joins : Lists.immutable.empty();
		return new LegendPureAssociationJoins(association, effectiveJoins, distinctReasons);
	}

	@Nonnull
	Association getAssociation()
	{
		return this.association;
	}

	@Nonnull
	ImmutableList<LegendPureJoin> getJoins()
	{
		return this.joins;
	}

	boolean isSupported()
	{
		return this.unsupportedReasons.isEmpty();
	}

	@Nonnull
	String getUnsupportedMessage()
	{
		return "The association %s is not generated: %s.".formatted(
			this.association.getName(),
			this.unsupportedReasons.makeString("; ")
		);
	}

	@Nonnull
	String getSourceEndJoinName()
	{
		return this.joins.getFirst().name();
	}

	@Nonnull
	String getTargetEndJoinName()
	{
		return this.joins.getLast().name();
	}
}
