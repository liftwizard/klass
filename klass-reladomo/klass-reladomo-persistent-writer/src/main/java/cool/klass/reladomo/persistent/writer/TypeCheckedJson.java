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

package cool.klass.reladomo.persistent.writer;

import java.util.Locale;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.deserializer.json.type.ObjectNodeTypeCheckingValidator;

/**
 * Narrows incoming json whose types the json validation has already checked.
 * {@link ObjectNodeTypeCheckingValidator} runs before the validators and writers in this package, and the resources reject the request when it reports errors.
 * A node of the wrong type here means that validation was skipped, which is a bug in the caller and not bad input.
 */
final class TypeCheckedJson
{
	private TypeCheckedJson()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	static ObjectNode objectNode(@Nonnull JsonNode jsonNode)
	{
		if (jsonNode instanceof ObjectNode objectNode)
		{
			return objectNode;
		}
		throw new AssertionError(TypeCheckedJson.getMessage("object", jsonNode));
	}

	@Nonnull
	static ArrayNode arrayNode(@Nonnull JsonNode jsonNode)
	{
		if (jsonNode instanceof ArrayNode arrayNode)
		{
			return arrayNode;
		}
		throw new AssertionError(TypeCheckedJson.getMessage("array", jsonNode));
	}

	private static String getMessage(String expectedType, JsonNode jsonNode)
	{
		return "Expected json %s but got %s. %s must run first, and its errors must stop the request.".formatted(
			expectedType,
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT),
			ObjectNodeTypeCheckingValidator.class.getCanonicalName()
		);
	}
}
