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

package cool.klass.deserializer.json;

import java.util.Optional;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;

/**
 * Reads the key that tells a child of a to-many association end apart from its siblings, using only the json and the model.
 * It runs alongside the json type checking, so it treats a value of the wrong type as unreadable instead of relying on the types.
 */
final class SiblingKeyReader
{
	private SiblingKeyReader()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	/**
	 * Returns the parts of the child's key that differ between siblings.
	 * Returns empty when the json has no such key, because a part is missing or has the wrong type.
	 */
	@Nonnull
	static Optional<ImmutableList<Object>> readSiblingKey(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode
	)
	{
		// The foreign key back to the parent is the same for every child
		ImmutableList<DataTypeProperty> siblingKeyProperties = associationEnd
			.getType()
			.getKeyProperties()
			.rejectWith(DataTypeProperty::isForeignKeyThrough, associationEnd.getOpposite());

		MutableList<Object> keyValues = Lists.mutable.empty();
		for (DataTypeProperty keyProperty : siblingKeyProperties)
		{
			JsonKeyReader.readTypeCheckedKey(keyProperty, childJsonNode).ifPresent(keyValues::add);
		}

		// A key with an unreadable part does not identify the child
		return Optional.of(keyValues.toImmutable()).filter(
			(readKeyValues) -> readKeyValues.size() == siblingKeyProperties.size()
		);
	}
}
