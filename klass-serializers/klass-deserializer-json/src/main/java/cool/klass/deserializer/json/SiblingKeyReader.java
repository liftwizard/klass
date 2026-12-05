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
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.deserializer.json.context.ContextStack;
import cool.klass.deserializer.json.type.JsonTypeCheckingPropertyVisitor;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.tuple.Pair;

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

			Optional<Object> keyValue = SiblingKeyReader.readKeyValue(
				keyProperty,
				keysMatchingThisForeignKey,
				childJsonNode
			);
			if (keyValue.isEmpty())
			{
				return Optional.empty();
			}

			result.add(keyValue.get());
		}
		return Optional.of(result.toImmutable());
	}

	/**
	 * Returns the value of a key property, or empty when the json has none.
	 * The value of a foreign key is the matching key inside the nested reference, so the reference's other properties are not part of the key.
	 * That key can itself be a foreign key, so the lookup follows nested references to any depth.
	 */
	@Nonnull
	private static Optional<Object> readKeyValue(
		@Nonnull DataTypeProperty keyProperty,
		@Nonnull OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey,
		@Nonnull JsonNode jsonNode
	)
	{
		if (!(jsonNode instanceof ObjectNode objectNode))
		{
			return Optional.empty();
		}

		if (keysMatchingThisForeignKey.size() != 1)
		{
			return SiblingKeyReader.readTypedValue(keyProperty, objectNode);
		}

		Pair<AssociationEnd, DataTypeProperty> pair = keysMatchingThisForeignKey.keyValuesView().getOnly();
		DataTypeProperty referencedKey = pair.getTwo();
		JsonNode reference = objectNode.path(pair.getOne().getName());

		if (referencedKey == keyProperty)
		{
			// A foreign key to its own class
			return reference instanceof ObjectNode referenceObjectNode ?
				SiblingKeyReader.readTypedValue(referencedKey, referenceObjectNode) :
				Optional.empty();
		}

		// The referenced key can itself be a foreign key, so recurse into the nested reference
		return SiblingKeyReader.readKeyValue(referencedKey, referencedKey.getKeysMatchingThisForeignKey(), reference);
	}

	@Nonnull
	private static Optional<Object> readTypedValue(
		@Nonnull DataTypeProperty keyProperty,
		@Nonnull ObjectNode objectNode
	)
	{
		JsonNode jsonValue = objectNode.path(keyProperty.getName());
		if (jsonValue.isMissingNode() || jsonValue.isNull())
		{
			return Optional.empty();
		}

		MutableList<String> typeErrors = Lists.mutable.empty();
		var typeCheckingVisitor = new JsonTypeCheckingPropertyVisitor(
			new ContextStack(typeErrors, Lists.mutable.empty()),
			keyProperty,
			jsonValue
		);
		keyProperty.visit(typeCheckingVisitor);
		if (typeErrors.notEmpty())
		{
			// Reported by the json type checking
			return Optional.empty();
		}

		return Optional.ofNullable(JsonDataTypeValueVisitor.extractDataTypePropertyFromJson(keyProperty, objectNode));
	}
}
