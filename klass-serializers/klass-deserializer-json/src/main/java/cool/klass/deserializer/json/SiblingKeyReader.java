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
import org.eclipse.collections.api.map.OrderedMap;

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
	 * Returns empty when the json has no such key, because a part is missing, has the wrong type, or is an id that is generated on insert.
	 */
	@Nonnull
	static Optional<ImmutableList<Object>> readSiblingKey(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childJsonNode,
		boolean idsAreGenerated
	)
	{
		MutableList<Object> result = Lists.mutable.empty();
		for (DataTypeProperty keyProperty : associationEnd.getType().getKeyProperties())
		{
			OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey =
				keyProperty.getKeysMatchingThisForeignKey();
			if (keysMatchingThisForeignKey.containsKey(associationEnd.getOpposite()))
			{
				// The foreign key back to the parent is the same for every child
				continue;
			}

			if (keyProperty.isID() && idsAreGenerated)
			{
				return Optional.empty();
			}

			Optional<Object> keyValue = JsonKeyReader.readTypeCheckedKey(keyProperty, childJsonNode);
			if (keyValue.isEmpty())
			{
				return Optional.empty();
			}

			result.add(keyValue.get());
		}
		return Optional.of(result.toImmutable());
	}
}
