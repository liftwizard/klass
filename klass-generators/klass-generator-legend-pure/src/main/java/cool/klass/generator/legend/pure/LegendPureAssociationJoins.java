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

import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.Klass;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * The joins that map the two ends of an association. An association between two different tables needs one join,
 * which Legend walks in either direction. A self-association needs one join per end, because {@code {target}}
 * fixes the direction.
 */
final class LegendPureAssociationJoins
{
	@Nonnull
	private final ImmutableList<LegendPureJoin> joins;

	@Nonnull
	private final Optional<String> skipReason;

	private LegendPureAssociationJoins(
		@Nonnull ImmutableList<LegendPureJoin> joins,
		@Nonnull Optional<String> skipReason
	)
	{
		this.joins = joins;
		this.skipReason = skipReason;
	}

	@Nonnull
	static LegendPureAssociationJoins of(@Nonnull Association association)
	{
		try
		{
			return new LegendPureAssociationJoins(getJoins(association), Optional.empty());
		}
		catch (UnsupportedOperationException e)
		{
			return new LegendPureAssociationJoins(Lists.immutable.empty(), Optional.of(e.getMessage()));
		}
	}

	@Nonnull
	private static ImmutableList<LegendPureJoin> getJoins(@Nonnull Association association)
	{
		// In the relationship, "this" is the class that owns the target end, and the named type is the target end's type
		Klass thisClass = association.getTargetAssociationEnd().getOwningClassifier();
		Klass typeClass = association.getTargetAssociationEnd().getType();
		if (thisClass.isTransient() || typeClass.isTransient())
		{
			throw new UnsupportedOperationException("a transient class has no table");
		}

		String name = association.getName();
		if (thisClass != typeClass)
		{
			String condition = LegendPureJoinConditionVisitor.getCondition(association.getCriteria(), null, null);
			return Lists.immutable.with(new LegendPureJoin(name, condition));
		}

		String sourceEndCondition = LegendPureJoinConditionVisitor.getCondition(
			association.getCriteria(),
			"{target}",
			null
		);
		String targetEndCondition = LegendPureJoinConditionVisitor.getCondition(
			association.getCriteria(),
			null,
			"{target}"
		);
		return Lists.immutable.with(
			new LegendPureJoin(name + '_' + association.getSourceAssociationEnd().getName(), sourceEndCondition),
			new LegendPureJoin(name + '_' + association.getTargetAssociationEnd().getName(), targetEndCondition)
		);
	}

	@Nonnull
	ImmutableList<LegendPureJoin> getJoins()
	{
		return this.joins;
	}

	@Nonnull
	Optional<String> getSkipReason()
	{
		return this.skipReason;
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
