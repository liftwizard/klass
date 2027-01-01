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

import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.ColumnPair;
import cool.klass.model.meta.domain.api.store.ForeignKey;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.list.ImmutableList;

final class JoinImpl
	implements Join
{
	@Nonnull
	private final Table source;

	@Nonnull
	private final Table target;

	@Nonnull
	private final ImmutableList<ColumnPair> columnPairs;

	private final boolean referenceHeldBySource;

	@Nonnull
	private final Optional<ForeignKey> foreignKey;

	JoinImpl(
		@Nonnull Table source,
		@Nonnull Table target,
		@Nonnull ImmutableList<ColumnPair> columnPairs,
		boolean referenceHeldBySource,
		@Nonnull Optional<ForeignKey> foreignKey
	)
	{
		this.source = Objects.requireNonNull(source);
		this.target = Objects.requireNonNull(target);
		this.columnPairs = Objects.requireNonNull(columnPairs);
		this.referenceHeldBySource = referenceHeldBySource;
		this.foreignKey = Objects.requireNonNull(foreignKey);
	}

	@Nonnull
	@Override
	public Table getSource()
	{
		return this.source;
	}

	@Nonnull
	@Override
	public Table getTarget()
	{
		return this.target;
	}

	@Nonnull
	@Override
	public ImmutableList<ColumnPair> getColumnPairs()
	{
		return this.columnPairs;
	}

	@Override
	public boolean isReferenceHeldBySource()
	{
		return this.referenceHeldBySource;
	}

	@Nonnull
	@Override
	public Optional<ForeignKey> getForeignKey()
	{
		return this.foreignKey;
	}

	@Nonnull
	@Override
	public ImmutableList<Column> getSourceColumns()
	{
		return this.columnPairs.collect(ColumnPair::source);
	}

	@Nonnull
	@Override
	public ImmutableList<Column> getTargetColumns()
	{
		return this.columnPairs.collect(ColumnPair::target);
	}

	@Nonnull
	@Override
	public Join reverse()
	{
		return new JoinImpl(
			this.target,
			this.source,
			this.columnPairs.collect(ColumnPair::reverse),
			!this.referenceHeldBySource,
			this.foreignKey
		);
	}

	@Override
	public String toString()
	{
		return this.columnPairs.collect((pair) -> pair.source() + " == " + pair.target()).makeString(" && ");
	}
}
