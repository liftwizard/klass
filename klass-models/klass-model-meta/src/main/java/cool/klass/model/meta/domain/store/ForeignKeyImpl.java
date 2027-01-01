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

package cool.klass.model.meta.domain.store;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.store.ColumnPair;
import cool.klass.model.meta.domain.api.store.ForeignKey;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;

final class ForeignKeyImpl
	implements ForeignKey
{
	private final MutableList<AssociationEnd> associationEnds = Lists.mutable.empty();

	@Nonnull
	private final AssociationEnd firstAssociationEnd;

	@Nonnull
	private final Join join;

	ForeignKeyImpl(
		@Nonnull Table source,
		@Nonnull Table target,
		@Nonnull ImmutableList<ColumnPair> columnPairs,
		@Nonnull AssociationEnd firstAssociationEnd
	)
	{
		this.firstAssociationEnd = Objects.requireNonNull(firstAssociationEnd);
		this.join = new JoinImpl(source, target, columnPairs, true, Optional.of(this));
	}

	void addAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		this.associationEnds.add(associationEnd);
	}

	@Nonnull
	@Override
	public Join getJoin()
	{
		return this.join;
	}

	@Nonnull
	@Override
	public ImmutableList<AssociationEnd> getAssociationEnds()
	{
		return this.associationEnds.toImmutable();
	}

	@Nonnull
	@Override
	public String getName()
	{
		AssociationEnd associationEnd = this.associationEnds.detectIfNone(
			(end) -> !end.getOwningAssociation().filtersRows(),
			() -> this.firstAssociationEnd
		);
		return CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_UNDERSCORE, associationEnd.getName());
	}

	@Override
	public String toString()
	{
		return this.join.toString();
	}
}
