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

package cool.klass.generator.drizzle.schema;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Enumeration;
import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.store.Column;
import org.apache.commons.text.StringEscapeUtils;

final class DrizzleColumnBuilder
{
	private DrizzleColumnBuilder()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	static String getSourceCode(@Nonnull Column column, @Nonnull String columnName)
	{
		if (column.getType() instanceof Enumeration enumeration)
		{
			String literals = enumeration
				.getEnumerationLiterals()
				.collect(EnumerationLiteral::getPrettyName)
				.collect((prettyName) -> '"' + StringEscapeUtils.escapeEcmaScript(prettyName) + '"')
				.makeString(", ");
			return DrizzleColumnBuilder.withOption("text", columnName, "enum: [" + literals + "]");
		}
		return switch ((PrimitiveType) column.getType())
		{
			case STRING, LOCAL_DATE -> DrizzleColumnBuilder.simple("text", columnName);
			case INTEGER, LONG, INSTANT, TEMPORAL_INSTANT -> DrizzleColumnBuilder.simple("integer", columnName);
			case DOUBLE, FLOAT -> DrizzleColumnBuilder.simple("real", columnName);
			case BOOLEAN -> DrizzleColumnBuilder.withOption("integer", columnName, "mode: \"boolean\"");
			case TEMPORAL_RANGE -> throw new AssertionError(column);
		};
	}

	private static String simple(String function, String columnName)
	{
		return function + "(\"" + columnName + "\")";
	}

	private static String withOption(String function, String columnName, String option)
	{
		return (
			function +
			"(\n" +
			"\t\t\t\"" +
			columnName +
			"\",\n" +
			"\t\t\t{\n" +
			"\t\t\t\t" +
			option +
			",\n" +
			"\t\t\t},\n" +
			"\t\t)"
		);
	}
}
