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

package cool.klass.deserializer.json.type;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import cool.klass.model.meta.domain.api.Klass;

/**
 * Resolves the class of an incoming json object, which may name a subclass of its declared type in its {@code __typename} field.
 */
public final class IncomingTypeResolver
{
	public static final String TYPE_NAME_FIELD = "__typename";

	private IncomingTypeResolver()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	/**
	 * Returns the class that the json object names, or the declared type when it names none.
	 * Also returns the declared type when the name is not a subclass of it, which {@link ObjectNodeTypeCheckingValidator} reports as an error.
	 */
	@Nonnull
	public static Klass resolve(@Nonnull Klass declaredType, @Nonnull JsonNode jsonNode)
	{
		JsonNode typeNameNode = jsonNode.path(TYPE_NAME_FIELD);
		if (!typeNameNode.isTextual())
		{
			return declaredType;
		}

		String typeName = typeNameNode.asText();
		return declaredType
			.getSubClassChainWithThis()
			.detectOptional((each) -> each.getFullyQualifiedName().equals(typeName))
			.orElse(declaredType);
	}
}
