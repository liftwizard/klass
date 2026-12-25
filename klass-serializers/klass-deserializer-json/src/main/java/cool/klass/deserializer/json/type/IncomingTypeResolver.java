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

import java.util.Optional;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import cool.klass.model.meta.domain.api.Klass;

public final class IncomingTypeResolver
{
	public static final String TYPE_NAME_FIELD = "__typename";

	private IncomingTypeResolver()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	public static Klass resolve(@Nonnull Klass declaredType, @Nonnull JsonNode jsonNode)
	{
		return IncomingTypeResolver.find(declaredType, jsonNode).orElseThrow(() ->
		{
			String detailMessage = String.format(
				"Expected '%s' to name %s or one of its subclasses but got %s. Should have been reported by %s.",
				TYPE_NAME_FIELD,
				declaredType,
				jsonNode.path(TYPE_NAME_FIELD),
				ObjectNodeTypeCheckingValidator.class.getCanonicalName()
			);
			return new AssertionError(detailMessage);
		});
	}

	public static boolean isTypeNameMissing(@Nonnull Klass declaredType, @Nonnull JsonNode jsonNode)
	{
		return declaredType.isAbstract() && !jsonNode.has(TYPE_NAME_FIELD);
	}

	@Nonnull
	public static Optional<Klass> find(@Nonnull Klass declaredType, @Nonnull JsonNode jsonNode)
	{
		JsonNode typeNameNode = jsonNode.path(TYPE_NAME_FIELD);
		if (typeNameNode.isMissingNode())
		{
			return Optional.of(declaredType);
		}

		if (!typeNameNode.isTextual())
		{
			return Optional.empty();
		}

		String typeName = typeNameNode.asText();
		return declaredType
			.getSubClassChainWithThis()
			.reject(Klass::isAbstract)
			.detectOptional((each) -> each.getFullyQualifiedName().equals(typeName));
	}
}
