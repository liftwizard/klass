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

package cool.klass.model.converter.compiler.state.store;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.tuple.Pair;

public record StoredJoin(
	@Nonnull StoredTable source,
	@Nonnull StoredTable target,
	@Nonnull ImmutableList<Pair<StoredColumn, StoredColumn>> columnPairs,
	boolean isReferenceHeldBySource
)
{
	public StoredJoin
	{
		Objects.requireNonNull(source);
		Objects.requireNonNull(target);
		Objects.requireNonNull(columnPairs);
	}

	@Nonnull
	public ImmutableList<StoredColumn> getReferenceColumns()
	{
		return this.isReferenceHeldBySource ?
			this.columnPairs.collect(Pair::getOne) :
			this.columnPairs.collect(Pair::getTwo);
	}

	@Nonnull
	public Optional<StoredColumn> findReferencedColumn(@Nonnull StoredColumn referenceColumn)
	{
		return this.columnPairs
			.collect((pair) -> this.isReferenceHeldBySource ? pair : pair.swap())
			.detectOptional((pair) -> pair.getOne() == referenceColumn)
			.map(Pair::getTwo);
	}
}
