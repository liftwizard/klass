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
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.OrderedMap;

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
	 * It relies on the json validation having run, and having stopped a request with errors.
	 */
	@Nonnull
	public static Optional<Object> readKey(@Nonnull DataTypeProperty keyProperty, @Nonnull JsonNode jsonNode)
	{
		ImmutableList<Object> keys = JsonKeyReader.readKeys(keyProperty, jsonNode, JsonKeyReader::readValue);
		if (keys.size() > 1)
		{
			String message = String.format(
				"Error at %s. The references that share this foreign key gave the values %s. %s should have rejected them.",
				keyProperty,
				keys,
				RequiredPropertiesValidator.class.getCanonicalName()
			);
			throw new AssertionError(message);
		}
		return keys.getFirstOptional();
	}

	/**
	 * Returns the distinct values of a key property that the json gives.
	 * A key that is the foreign key of several association ends has one value for each reference that is present, and they ought to be the same.
	 */
	@Nonnull
	private static ImmutableList<Object> readKeys(
		@Nonnull DataTypeProperty keyProperty,
		@Nonnull JsonNode jsonNode,
		@Nonnull BiFunction<DataTypeProperty, ObjectNode, Optional<Object>> valueReader
	)
	{
		if (!(jsonNode instanceof ObjectNode objectNode))
		{
			return Lists.immutable.empty();
		}

		OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey =
			keyProperty.getKeysMatchingThisForeignKey();
		if (keysMatchingThisForeignKey.isEmpty())
		{
			return JsonKeyReader.toList(valueReader.apply(keyProperty, objectNode));
		}

		return keysMatchingThisForeignKey
			.keyValuesView()
			.flatCollect((pair) ->
				JsonKeyReader.readKeysOfReference(
					keyProperty,
					pair.getTwo(),
					objectNode.path(pair.getOne().getName()),
					valueReader
				)
			)
			.toList()
			.distinct()
			.toImmutable();
	}

	@Nonnull
	private static ImmutableList<Object> readKeysOfReference(
		@Nonnull DataTypeProperty keyProperty,
		@Nonnull DataTypeProperty referencedKey,
		@Nonnull JsonNode reference,
		@Nonnull BiFunction<DataTypeProperty, ObjectNode, Optional<Object>> valueReader
	)
	{
		if (referencedKey != keyProperty)
		{
			// The referenced key can itself be a foreign key, so recurse into the nested reference
			return JsonKeyReader.readKeys(referencedKey, reference, valueReader);
		}

		// A foreign key to its own class
		return reference instanceof ObjectNode referenceObjectNode ?
			JsonKeyReader.toList(valueReader.apply(referencedKey, referenceObjectNode)) :
			Lists.immutable.empty();
	}

	@Nonnull
	private static ImmutableList<Object> toList(@Nonnull Optional<Object> key)
	{
		return key.map(Lists.immutable::with).orElseGet(Lists.immutable::empty);
	}

	/**
	 * Returns the value of a key property, or empty when the json has none or has a value of the wrong type.
	 * It is for validation that runs alongside the json type checking, which reports the wrong type.
	 */
	@Nonnull
	static Optional<Object> readTypeCheckedKey(@Nonnull DataTypeProperty keyProperty, @Nonnull JsonNode jsonNode)
	{
		// Keys that disagree do not identify the object, and RequiredPropertiesValidator reports them
		ImmutableList<Object> keys = JsonKeyReader.readTypeCheckedKeys(keyProperty, jsonNode);
		return keys.size() == 1 ? keys.getFirstOptional() : Optional.empty();
	}

	/**
	 * Returns the distinct values of a key property that the json gives, without the values of the wrong type.
	 */
	@Nonnull
	static ImmutableList<Object> readTypeCheckedKeys(@Nonnull DataTypeProperty keyProperty, @Nonnull JsonNode jsonNode)
	{
		return JsonKeyReader.readKeys(keyProperty, jsonNode, JsonKeyReader::readTypeCheckedValue);
	}

	@Nonnull
	private static Optional<Object> readValue(@Nonnull DataTypeProperty keyProperty, @Nonnull ObjectNode objectNode)
	{
		return Optional.ofNullable(JsonDataTypeValueVisitor.extractDataTypePropertyFromJson(keyProperty, objectNode));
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
			jsonValue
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
