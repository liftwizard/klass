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

package cool.klass.model.meta.domain.api.property;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.Klass;

public interface AssociationEnd
	extends ReferenceProperty
{
	@Nonnull
	@Override
	Klass getType();

	@Nonnull
	@Override
	Klass getOwningClassifier();

	@Override
	default void visit(@Nonnull PropertyVisitor visitor)
	{
		visitor.visitAssociationEnd(this);
	}

	@Nonnull
	default AssociationEnd getOpposite()
	{
		Association association = this.getOwningAssociation();

		if (this == association.getSourceAssociationEnd())
		{
			return association.getTargetAssociationEnd();
		}

		if (this == association.getTargetAssociationEnd())
		{
			return association.getSourceAssociationEnd();
		}

		throw new AssertionError();
	}

	@Nonnull
	Association getOwningAssociation();

	default boolean hasRealKeys()
	{
		return this.getType()
			.getKeyProperties()
			.anySatisfy(
				(keyProperty) ->
					!keyProperty.isForeignKeyWithOpposite() && !keyProperty.isForeignKeyMatchingKeyOnPath(this)
			);
	}

	default boolean isManyToMany()
	{
		return this.getOwningAssociation().isManyToMany();
	}

	/**
	 * Returns whether this end owns the referenced objects.
	 * Projections nest owned objects, writes create and delete them, and persistence makes them dependent.
	 * The end of a many-to-many association that is marked owned does not own the referenced objects, only the links, so this returns false for it; see {@link #ownsLinks()}.
	 * {@link #getModifiers()} still contains the owned modifier.
	 */
	@Override
	default boolean isOwned()
	{
		return !this.isManyToMany() && ReferenceProperty.super.isOwned();
	}

	/**
	 * Returns whether this end writes the links of a many-to-many association, which is true for the end marked owned.
	 */
	default boolean ownsLinks()
	{
		return this.isManyToMany() && ReferenceProperty.super.isOwned();
	}

	default boolean isVersioned()
	{
		return this.getOpposite().isVersion();
	}

	/**
	 * Returns whether the class that owns this end holds the foreign key for the association.
	 */
	boolean holdsForeignKey();
}
