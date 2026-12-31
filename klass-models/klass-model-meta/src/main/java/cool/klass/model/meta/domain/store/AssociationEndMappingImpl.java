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

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.mapping.AssociationEndMapping;
import cool.klass.model.meta.domain.api.mapping.AssociationMapping;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.store.Join;
import org.eclipse.collections.api.list.ImmutableList;

final class AssociationEndMappingImpl
	implements AssociationEndMapping
{
	@Nonnull
	private final AssociationMapping associationMapping;

	@Nonnull
	private final AssociationEnd associationEnd;

	@Nonnull
	private final ImmutableList<Join> joins;

	AssociationEndMappingImpl(
		@Nonnull AssociationMapping associationMapping,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ImmutableList<Join> joins
	)
	{
		this.associationMapping = Objects.requireNonNull(associationMapping);
		this.associationEnd = Objects.requireNonNull(associationEnd);
		this.joins = Objects.requireNonNull(joins);
	}

	@Nonnull
	@Override
	public AssociationMapping getAssociationMapping()
	{
		return this.associationMapping;
	}

	@Nonnull
	@Override
	public AssociationEnd getAssociationEnd()
	{
		return this.associationEnd;
	}

	@Nonnull
	@Override
	public ImmutableList<Join> getJoins()
	{
		return this.joins;
	}

	@Override
	public boolean isReferenceHeldByOwner()
	{
		return this.joins.size() == 1 && this.joins.getOnly().isReferenceHeldBySource();
	}
}
