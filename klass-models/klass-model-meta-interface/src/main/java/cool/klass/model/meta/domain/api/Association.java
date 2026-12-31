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

package cool.klass.model.meta.domain.api;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.criteria.Criteria;
import cool.klass.model.meta.domain.api.mapping.AssociationMapping;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import org.eclipse.collections.api.list.ImmutableList;

public interface Association
	extends TopLevelElement
{
	@Override
	default void visit(TopLevelElementVisitor visitor)
	{
		visitor.visitAssociation(this);
	}

	Optional<Criteria> getCriteria();

	ImmutableList<AssociationEnd> getAssociationEnds();

	AssociationEnd getSourceAssociationEnd();

	AssociationEnd getTargetAssociationEnd();

	@Nonnull
	AssociationMapping getMapping();

	default boolean isManyToMany()
	{
		return this.getAssociationEnds().allSatisfy((associationEnd) -> associationEnd.getMultiplicity().isToMany());
	}

	default boolean filtersRows()
	{
		return this.getCriteria().filter(Criteria::filtersRows).isPresent();
	}
}
