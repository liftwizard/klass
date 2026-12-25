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
import java.util.function.BiFunction;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.deserializer.json.context.ContextStack;
import cool.klass.deserializer.json.type.JsonTypeCheckingPropertyVisitor;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.tuple.Pair;

/**
 * Reads the value of a key property from the json of the object it identifies.
 * The value of a foreign key is the matching key inside the nested reference, so the reference's other properties are not part of the key.
 * That key can itself be a foreign key, so the lookup follows nested references to any depth.
 */
public final class JsonKeyReader
{
	private JsonKeyReader()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	/**
	 * Returns the value of a key property, or empty when the json has none.
	 * It relies on the json type checking having run, and having stopped a request with errors.
	 */
	@Nonnull
	public static Optional<Object> readKey(@Nonnull DataTypeProperty keyProperty, @Nonnull JsonNode jsonNode)
	{
		return JsonKeyReader.readKey(keyProperty, jsonNode, JsonKeyReader::readValue);
	}

	@Nonnull
	private static Optional<Object> readKey(
		@Nonnull DataTypeProperty keyProperty,
		@Nonnull JsonNode jsonNode,
		@Nonnull BiFunction<DataTypeProperty, ObjectNode, Optional<Object>> valueReader
	)
	{
		if (!(jsonNode instanceof ObjectNode objectNode))
		{
			return Optional.empty();
		}

		OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey =
			keyProperty.getKeysMatchingThisForeignKey();
		if (keysMatchingThisForeignKey.size() != 1)
		{
			return valueReader.apply(keyProperty, objectNode);
		}

		Pair<AssociationEnd, DataTypeProperty> pair = keysMatchingThisForeignKey.keyValuesView().getOnly();
		DataTypeProperty referencedKey = pair.getTwo();
		JsonNode reference = objectNode.path(pair.getOne().getName());

		if (referencedKey == keyProperty)
		{
			// A foreign key to its own class
			return reference instanceof ObjectNode referenceObjectNode ?
				valueReader.apply(referencedKey, referenceObjectNode) :
				Optional.empty();
		}

		// The referenced key can itself be a foreign key, so recurse into the nested reference
		return JsonKeyReader.readKey(referencedKey, reference, valueReader);
	}

	/**
	 * Returns the value of a key property, or empty when the json has none or has a value of the wrong type.
	 * It is for validation that runs alongside the json type checking, which reports the wrong type.
	 */
	@Nonnull
	static Optional<Object> readTypeCheckedKey(@Nonnull DataTypeProperty keyProperty, @Nonnull JsonNode jsonNode)
	{
		return JsonKeyReader.readKey(keyProperty, jsonNode, JsonKeyReader::readTypeCheckedValue);
	}

	@Nonnull
	private static Optional<Object> readValue(@Nonnull DataTypeProperty keyProperty, @Nonnull ObjectNode objectNode)
	{
		return Optional.ofNullable(JsonDataTypeValueVisitor.extractKeyPropertyFromJson(keyProperty, objectNode));
	}

	@Nonnull
	private static Optional<Object> readTypeCheckedValue(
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
			jsonValue,
			false
		);
		keyProperty.visit(typeCheckingVisitor);
		if (typeErrors.notEmpty())
		{
			// Reported by the json type checking
			return Optional.empty();
		}

		return JsonKeyReader.readValue(keyProperty, objectNode);
	}
}
