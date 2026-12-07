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

package cool.klass.generator.relational.schema;

import java.text.MessageFormat;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.MappingColumn;
import cool.klass.model.meta.domain.api.MappingTable;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public final class DdlGenerator
{
	public static final Converter<String, String> TABLE_NAME_CONVERTER = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.UPPER_UNDERSCORE
	);

	public static final Converter<String, String> COLUMN_NAME_CONVERTER = CaseFormat.LOWER_CAMEL.converterTo(
		CaseFormat.LOWER_UNDERSCORE
	);

	private DdlGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getDdl(@Nonnull Klass klass)
	{
		Objects.requireNonNull(klass);

		String tableName = getTableName(klass);
		String propertiesSourceCode = getPropertiesSourceCode(klass);

		return getDdl(tableName, propertiesSourceCode);
	}

	/**
	 * Returns the table of a many-to-many mapping table, with every mapping column NOT NULL.
	 * A systemTemporal mapping table also gets the systemFrom and systemTo columns of its end types, rendered exactly as class tables render them.
	 */
	public static String getDdl(@Nonnull MappingTable mappingTable)
	{
		Objects.requireNonNull(mappingTable);

		String tableName = TABLE_NAME_CONVERTER.convert(mappingTable.getName());

		ImmutableList<String> mappingColumnSourceCodes = mappingTable
			.getColumns()
			.collect(DdlGenerator::getMappingColumnSourceCode);
		ImmutableList<String> temporalColumnSourceCodes = Lists.immutable
			.fromStream(
				Stream.of(mappingTable.getSystemFromProperty(), mappingTable.getSystemToProperty()).flatMap(
					Optional::stream
				)
			)
			.collect(DdlGenerator::getPropertySourceCode);
		String propertiesSourceCode = mappingColumnSourceCodes.newWithAll(temporalColumnSourceCodes).makeString(",\n");

		return getDdl(tableName, propertiesSourceCode);
	}

	private static String getDdl(String tableName, String propertiesSourceCode)
	{
		var format = """
			drop table if exists {0};

			create table {0}
			(
			{1}
			);
			""";
		return MessageFormat.format(format, tableName, propertiesSourceCode);
	}

	@Nonnull
	public static String getTableName(@Nonnull Klass klass)
	{
		return TABLE_NAME_CONVERTER.convert(klass.getName());
	}

	@Nonnull
	private static String getPropertiesSourceCode(@Nonnull Klass klass)
	{
		return klass
			.getDataTypeProperties()
			.reject(DataTypeProperty::isDerived)
			.reject(DataTypeProperty::isTemporalRange)
			.collect(DdlGenerator::getPropertySourceCode)
			.makeString(",\n");
	}

	private static String getPropertySourceCode(DataTypeProperty dataTypeProperty)
	{
		String name = COLUMN_NAME_CONVERTER.convert(dataTypeProperty.getName());
		String dataType = getDataType(dataTypeProperty);
		String nullability = getNullability(dataTypeProperty);
		return "    %s %s%s".formatted(name, dataType, nullability);
	}

	private static String getMappingColumnSourceCode(MappingColumn mappingColumn)
	{
		String name = COLUMN_NAME_CONVERTER.convert(mappingColumn.getName());
		String dataType = getDataType(mappingColumn.getKeyProperty());
		return "    %s %s not null".formatted(name, dataType);
	}

	private static String getDataType(DataTypeProperty dataTypeProperty)
	{
		var visitor = new RelationalSchemaGeneratorDataTypePropertyVisitor();
		dataTypeProperty.visit(visitor);
		return visitor.getDataTypeSourceCode();
	}

	private static String getNullability(DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty.isTemporalInstant() || dataTypeProperty.isRequired() ? " not null" : "";
	}
}
