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

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.ColumnPair;
import cool.klass.model.meta.domain.api.store.Join;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public record KeyPart(@Nonnull ImmutableList<AssociationEnd> associationEnds, @Nonnull DataTypeProperty property)
{
	public KeyPart
	{
		Objects.requireNonNull(associationEnds);
		Objects.requireNonNull(property);
	}

	@Nonnull
	public static KeyPart of(@Nonnull DataTypeProperty property)
	{
		return new KeyPart(Lists.immutable.empty(), property);
	}

	@Nonnull
	public KeyPart through(@Nonnull AssociationEnd associationEnd)
	{
		return new KeyPart(Lists.immutable.with(associationEnd).newWithAll(this.associationEnds), this.property);
	}

	@Nonnull
	public Optional<AssociationEnd> getReference()
	{
		return this.associationEnds.getFirstOptional();
	}

	@Nonnull
	public ImmutableList<AssociationEnd> getReferences()
	{
		if (this.associationEnds.notEmpty())
		{
			return this.associationEnds.take(1);
		}
		return this.property.isForeignKeyToAnotherClass() ?
			this.property.getKeysMatchingThisForeignKey().keysView().toImmutableList() :
			Lists.immutable.empty();
	}

	@Nonnull
	public KeyPart getReferencedPart()
	{
		if (this.associationEnds.isEmpty())
		{
			throw new IllegalStateException("Expected a key part held by a reference but got: " + this);
		}
		return new KeyPart(this.associationEnds.drop(1), this.property);
	}

	@Nonnull
	public Optional<KeyPart> findReferencedPart(@Nonnull AssociationEnd associationEnd)
	{
		if (!associationEnd.holdsForeignKey())
		{
			return Optional.empty();
		}

		Column column = this.getColumn(associationEnd.getOwningClassifier());
		Klass referencedClass = associationEnd.getType();
		return associationEnd
			.getMapping()
			.getJoins()
			.getOnly()
			.getColumnPairs()
			.detectOptional((columnPair) -> columnPair.source() == column)
			.flatMap((columnPair) ->
				referencedClass
					.getKey()
					.detectOptional((keyPart) -> keyPart.getColumn(referencedClass) == columnPair.target())
			);
	}

	public boolean isReference()
	{
		return this.associationEnds.notEmpty() || this.property.isForeignKey();
	}

	public boolean isID()
	{
		return this.associationEnds.isEmpty() && this.property.isID();
	}

	public boolean isCreatedBy()
	{
		return this.getReference().map(AssociationEnd::isCreatedBy).orElseGet(this.property::isCreatedBy);
	}

	public boolean isAudit()
	{
		return this.getReference().map(AssociationEnd::isAudit).orElseGet(this.property::isAudit);
	}

	@Nonnull
	public Column getColumn(@Nonnull Klass klass)
	{
		if (this.associationEnds.isEmpty())
		{
			return klass.getMapping().getPropertyMapping(this.property).getColumn();
		}

		AssociationEnd reference = this.associationEnds.getFirst();
		if (reference.getOwningClassifier() != klass)
		{
			Column superClassColumn = this.getColumn(klass.getSuperClass().orElseThrow());
			return klass
				.getMapping()
				.getSuperClassJoin()
				.map(Join::getColumnPairs)
				.orElseThrow()
				.detect((columnPair) -> columnPair.target() == superClassColumn)
				.source();
		}

		Column referencedColumn = this.getReferencedPart().getColumn(reference.getType());
		return reference
			.getMapping()
			.getJoins()
			.getOnly()
			.getColumnPairs()
			.detectOptional((columnPair) -> columnPair.target() == referencedColumn)
			.map(ColumnPair::source)
			.orElseThrow(() -> new IllegalStateException("No column of " + klass + " stores " + this));
	}

	@Nonnull
	public String getName()
	{
		if (this.associationEnds.isEmpty())
		{
			return this.property.getName();
		}

		String referencedName = this.getReferencedPart().getName();
		return (
			this.associationEnds.getFirst().getName() +
			Character.toUpperCase(referencedName.charAt(0)) +
			referencedName.substring(1)
		);
	}

	@Nonnull
	public String getPath()
	{
		return this.associationEnds.collect(NamedElement::getName).newWith(this.property.getName()).makeString(".");
	}

	@Nonnull
	@Override
	public String toString()
	{
		return this.getReference()
			.map((reference) -> reference.getOwningClassifier().getName() + "." + this.getPath())
			.orElseGet(this.property::toString);
	}
}
