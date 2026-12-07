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

import cool.klass.model.meta.domain.MappingColumnImpl.MappingColumnBuilder;
import cool.klass.model.meta.domain.api.MappingColumn;
import cool.klass.model.meta.domain.api.MappingForeignKey;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import org.eclipse.collections.api.list.ImmutableList;

public final class MappingForeignKeyImpl
	implements MappingForeignKey
{
	@Nonnull
	private final AssociationEnd associationEnd;

	@Nonnull
	private final String name;

	@Nonnull
	private final ImmutableList<MappingColumn> columns;

	private MappingForeignKeyImpl(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull String name,
		@Nonnull ImmutableList<MappingColumn> columns
	)
	{
		this.associationEnd = Objects.requireNonNull(associationEnd);
		this.name = Objects.requireNonNull(name);
		this.columns = Objects.requireNonNull(columns);
	}

	@Nonnull
	@Override
	public AssociationEnd getAssociationEnd()
	{
		return this.associationEnd;
	}

	@Nonnull
	@Override
	public String getName()
	{
		return this.name;
	}

	@Nonnull
	@Override
	public ImmutableList<MappingColumn> getColumns()
	{
		return this.columns;
	}

	@Override
	public String toString()
	{
		return this.name + this.columns.makeString("(", ", ", ")");
	}

	public static final class MappingForeignKeyBuilder
	{
		@Nonnull
		private final AssociationEndBuilder associationEndBuilder;

		@Nonnull
		private final String name;

		@Nonnull
		private final ImmutableList<MappingColumnBuilder> columnBuilders;

		public MappingForeignKeyBuilder(
			@Nonnull AssociationEndBuilder associationEndBuilder,
			@Nonnull String name,
			@Nonnull ImmutableList<MappingColumnBuilder> columnBuilders
		)
		{
			this.associationEndBuilder = Objects.requireNonNull(associationEndBuilder);
			this.name = Objects.requireNonNull(name);
			this.columnBuilders = Objects.requireNonNull(columnBuilders);
		}

		/**
		 * Builds the foreign key after the association ends, so the end's element already exists.
		 */
		@Nonnull
		public MappingForeignKeyImpl build()
		{
			return new MappingForeignKeyImpl(
				this.associationEndBuilder.getElement(),
				this.name,
				this.columnBuilders.<MappingColumn>collect(MappingColumnBuilder::build)
			);
		}
	}
}
