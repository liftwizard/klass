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

import java.util.LinkedHashMap;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.Klass;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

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
		return !this.getType().getKeyProperties().allSatisfy(this::hasForeignKey);
	}

	/**
	 * Returns whether the given property of this end's type is a foreign key back to the class that owns this end.
	 */
	default boolean hasForeignKey(@Nonnull DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty.getKeysMatchingThisForeignKey().containsKey(this.getOpposite());
	}

	default boolean isVersioned()
	{
		return this.getOpposite().isVersion();
	}

	/**
	 * Returns whether the class that owns this end holds the foreign key for the association.
	 */
	boolean holdsForeignKey();

	/**
	 * {@return the foreign keys that the class owning this end holds for the association, mapped to the keys of this end's type}
	 */
	@Nonnull
	default OrderedMap<DataTypeProperty, DataTypeProperty> getForeignKeys()
	{
		return this.getOwningClassifier()
			.getForeignKeys()
			.getIfAbsent(this, () -> OrderedMapAdapter.adapt(new LinkedHashMap<>()));
	}
}
