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

package cool.klass.model.meta.domain;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.MappingForeignKeyImpl.MappingForeignKeyBuilder;
import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.MappingForeignKey;
import cool.klass.model.meta.domain.api.MappingTable;
import org.eclipse.collections.api.list.ImmutableList;

public final class MappingTableImpl
	implements MappingTable
{
	@Nonnull
	private final Association association;

	@Nonnull
	private final ImmutableList<MappingForeignKey> foreignKeys;

	private MappingTableImpl(@Nonnull Association association, @Nonnull ImmutableList<MappingForeignKey> foreignKeys)
	{
		if (foreignKeys.size() != 2)
		{
			throw new IllegalArgumentException(String.valueOf(foreignKeys.size()));
		}
		this.association = Objects.requireNonNull(association);
		this.foreignKeys = Objects.requireNonNull(foreignKeys);
	}

	@Nonnull
	@Override
	public Association getAssociation()
	{
		return this.association;
	}

	@Nonnull
	@Override
	public ImmutableList<MappingForeignKey> getForeignKeys()
	{
		return this.foreignKeys;
	}

	@Override
	public String toString()
	{
		return this.getFullyQualifiedName() + this.foreignKeys.makeString("(", ", ", ")");
	}

	public static final class MappingTableBuilder
	{
		@Nonnull
		private final ImmutableList<MappingForeignKeyBuilder> foreignKeyBuilders;

		/**
		 * @param foreignKeyBuilders one foreign key per association end, the source end's first
		 */
		public MappingTableBuilder(@Nonnull ImmutableList<MappingForeignKeyBuilder> foreignKeyBuilders)
		{
			this.foreignKeyBuilders = Objects.requireNonNull(foreignKeyBuilders);
		}

		@Nonnull
		public MappingTableImpl build(@Nonnull Association association)
		{
			return new MappingTableImpl(
				association,
				this.foreignKeyBuilders.<MappingForeignKey>collect(MappingForeignKeyBuilder::build)
			);
		}
	}
}
