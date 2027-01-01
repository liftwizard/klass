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

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.KeyPart;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.mapping.AssociationEndMapping;
import cool.klass.model.meta.domain.api.mapping.AssociationMapping;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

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

	@Nonnull
	Optional<ThisMemberReferencePath> getDisplay();

	default boolean hasRealKeys()
	{
		return !this.getType().getKey().allSatisfy(this::holdsParentKey);
	}

	/**
	 * Returns whether the given property of this end's type is a foreign key back to the class that owns this end.
	 */
	default boolean hasForeignKey(@Nonnull DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty.isForeignKeyOf(this.getOpposite());
	}

	default boolean holdsParentKey(@Nonnull KeyPart keyPart)
	{
		return keyPart.findReferencedPart(this.getOpposite()).isPresent();
	}

	@Override
	default ImmutableList<AssociationEnd> getKeyReferencesOfType()
	{
		ImmutableList<DataTypeProperty> realKeys = this.getType().getKeyProperties().reject(this::hasForeignKey);
		if (realKeys.isEmpty())
		{
			return Lists.immutable.with(this.getOpposite());
		}
		return ReferenceProperty.super.getKeyReferencesOfType().selectWith(
			(keyReference, keys) -> keys.anySatisfyWith(DataTypeProperty::isForeignKeyOf, keyReference),
			realKeys
		);
	}

	@Override
	default boolean isOwned()
	{
		return !this.isManyToMany() && ReferenceProperty.super.isOwned();
	}

	default boolean ownsLinks()
	{
		return this.isManyToMany() && ReferenceProperty.super.isOwned();
	}

	default boolean isVersioned()
	{
		return this.getOpposite().isVersion();
	}

	@Override
	default boolean isIncludedInDefaultProjection()
	{
		return (
			ReferenceProperty.super.isIncludedInDefaultProjection() &&
			(this.getOwningAssociation().getTargetAssociationEnd() == this ||
				this.getOwningClassifier().getKeyReferences().contains(this))
		);
	}

	@Override
	default boolean isWritable()
	{
		return (
			ReferenceProperty.super.isWritable() &&
			this.getUnfilteredEndWithSameForeignKey().isEmpty() &&
			(this.holdsForeignKey() || this.isOwned() || !this.getOwningAssociation().filtersRows())
		);
	}

	/**
	 * Returns whether the class that owns this end holds the foreign key for the association.
	 */
	default boolean holdsForeignKey()
	{
		return this.getMapping().isReferenceHeldByOwner();
	}

	@Nonnull
	default AssociationEndMapping getMapping()
	{
		AssociationMapping associationMapping = this.getOwningAssociation().getMapping();
		return this == this.getOwningAssociation().getSourceAssociationEnd() ?
			associationMapping.getSourceEndMapping() :
			associationMapping.getTargetEndMapping();
	}

	@Nonnull
	default Optional<AssociationEnd> getUnfilteredEndWithSameForeignKey()
	{
		if (!this.holdsForeignKey() || !this.getOwningAssociation().filtersRows())
		{
			return Optional.empty();
		}

		ImmutableList<Column> foreignKeyColumns = this.getMapping().getJoins().getOnly().getSourceColumns();
		return this.getOwningClassifier()
			.getAssociationEnds()
			.detectOptional(
				(associationEnd) ->
					associationEnd.holdsForeignKey() &&
					!associationEnd.getOwningAssociation().filtersRows() &&
					associationEnd
						.getMapping()
						.getJoins()
						.getOnly()
						.getSourceColumns()
						.containsAllIterable(foreignKeyColumns)
			);
	}

	default boolean isManyToMany()
	{
		return this.getOwningAssociation().isManyToMany();
	}
}
