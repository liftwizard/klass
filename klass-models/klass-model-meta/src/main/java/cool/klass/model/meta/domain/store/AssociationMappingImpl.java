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

import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.mapping.AssociationEndMapping;
import cool.klass.model.meta.domain.api.mapping.AssociationMapping;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.list.ImmutableList;

final class AssociationMappingImpl
	implements AssociationMapping
{
	@Nonnull
	private final Association association;

	@Nonnull
	private final ImmutableList<Join> joins;

	AssociationMappingImpl(@Nonnull Association association, @Nonnull ImmutableList<Join> joins)
	{
		this.association = Objects.requireNonNull(association);
		this.joins = Objects.requireNonNull(joins);
	}

	@Nonnull
	@Override
	public Association getAssociation()
	{
		return this.association;
	}

	@Nonnull
	@Override
	public ImmutableList<Join> getJoins()
	{
		return this.joins;
	}

	@Nonnull
	@Override
	public Optional<Table> getLinkTable()
	{
		return this.association.isManyToMany() ? Optional.of(this.joins.getFirst().getTarget()) : Optional.empty();
	}

	@Nonnull
	@Override
	public AssociationEndMapping getTargetEndMapping()
	{
		return new AssociationEndMappingImpl(this, this.association.getTargetAssociationEnd(), this.joins);
	}

	@Nonnull
	@Override
	public AssociationEndMapping getSourceEndMapping()
	{
		return new AssociationEndMappingImpl(
			this,
			this.association.getSourceAssociationEnd(),
			this.joins.collect(Join::reverse).toReversed()
		);
	}
}
