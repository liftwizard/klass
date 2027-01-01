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

package cool.klass.generator.relational.mapping;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.store.Column;

public final class RelationalDataType
{
	private static final int DEFAULT_MAX_LENGTH = 255;

	private RelationalDataType()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	public static String getSourceCode(@Nonnull Column column)
	{
		if (!(column.getType() instanceof PrimitiveType primitiveType))
		{
			return RelationalDataType.getCharacterType(column);
		}
		return switch (primitiveType)
		{
			case STRING -> RelationalDataType.getCharacterType(column);
			case INTEGER -> "int";
			case LONG -> "bigint";
			case DOUBLE -> "float8";
			case FLOAT -> "float4";
			case BOOLEAN -> "boolean";
			case INSTANT, TEMPORAL_INSTANT -> "timestamp";
			case LOCAL_DATE -> "date";
			case TEMPORAL_RANGE -> throw new AssertionError(column);
		};
	}

	private static String getCharacterType(Column column)
	{
		return "varchar(" + column.getMaxLength().orElse(DEFAULT_MAX_LENGTH) + ")";
	}
}
