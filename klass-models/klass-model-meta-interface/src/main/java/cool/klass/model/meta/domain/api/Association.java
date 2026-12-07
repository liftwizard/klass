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

import cool.klass.model.meta.domain.api.criteria.Criteria;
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

	/**
	 * Returns the criteria that join the two end classes, which is empty exactly for a many-to-many association.
	 */
	Optional<Criteria> getCriteria();

	/**
	 * Returns the hidden table that stores the links, which is present exactly for a many-to-many association.
	 */
	Optional<MappingTable> getMappingTable();

	ImmutableList<AssociationEnd> getAssociationEnds();

	AssociationEnd getSourceAssociationEnd();

	AssociationEnd getTargetAssociationEnd();

	/**
	 * Returns whether both ends are to-many, which makes this a many-to-many association whose links are stored in a mapping table.
	 */
	default boolean isManyToMany()
	{
		return (
			this.getSourceAssociationEnd().getMultiplicity().isToMany() &&
			this.getTargetAssociationEnd().getMultiplicity().isToMany()
		);
	}
}
