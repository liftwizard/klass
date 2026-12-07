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

package cool.klass.generator.liquibase.schema;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.MappingColumn;
import cool.klass.model.meta.domain.api.MappingTable;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public final class TableGenerator
{
	public static final Converter<String, String> TABLE_NAME_CONVERTER = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.UPPER_UNDERSCORE
	);

	public static final Converter<String, String> COLUMN_NAME_CONVERTER = CaseFormat.LOWER_CAMEL.converterTo(
		CaseFormat.UPPER_UNDERSCORE
	);

	private TableGenerator()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static String getTable(@Nonnull Klass klass, int ordinal)
	{
		Objects.requireNonNull(klass);

		String tableName = TABLE_NAME_CONVERTER.convert(klass.getName());
		String propertiesSourceCode = getPropertiesSourceCode(klass, tableName);

		return getTable(tableName, propertiesSourceCode, ordinal);
	}

	/**
	 * Returns the table of a many-to-many mapping table, with every mapping column NOT NULL and in the primary key.
	 * A systemTemporal mapping table also gets the systemFrom and systemTo columns of its end types, rendered exactly as class tables render them.
	 */
	public static String getTable(@Nonnull MappingTable mappingTable, int ordinal)
	{
		Objects.requireNonNull(mappingTable);

		String tableName = TABLE_NAME_CONVERTER.convert(mappingTable.getName());

		ImmutableList<String> mappingColumnSourceCodes = mappingTable
			.getColumns()
			.collect((mappingColumn) -> getMappingColumnSourceCode(mappingColumn, tableName));
		ImmutableList<String> temporalColumnSourceCodes = Lists.immutable
			.fromStream(
				Stream.of(mappingTable.getSystemFromProperty(), mappingTable.getSystemToProperty()).flatMap(
					Optional::stream
				)
			)
			.collect((property) -> getPropertySourceCode(property, tableName));
		String propertiesSourceCode = mappingColumnSourceCodes.newWithAll(temporalColumnSourceCodes).makeString("\n");

		return getTable(tableName, propertiesSourceCode, ordinal);
	}

	private static String getTable(String tableName, String propertiesSourceCode, int ordinal)
	{
		return (
			"    <changeSet author=\"Klass\" id=\"initial-table-" +
			ordinal +
			"-" +
			tableName +
			"\">\n" +
			"        <createTable tableName=\"" +
			tableName +
			"\">\n" +
			propertiesSourceCode +
			"        </createTable>\n" +
			"    </changeSet>\n\n"
		);
	}

	@Nonnull
	private static String getPropertiesSourceCode(@Nonnull Klass klass, String tableName)
	{
		return getDataTypeProperties(klass)
			.reject(DataTypeProperty::isDerived)
			.reject(DataTypeProperty::isTemporalRange)
			.collect((dataTypeProperty) -> getPropertySourceCode(dataTypeProperty, tableName))
			.makeString("\n");
	}

	private static ImmutableList<DataTypeProperty> getDataTypeProperties(@Nonnull Klass klass)
	{
		ImmutableList<String> superClassPropertyNames = klass
			.getSuperClass()
			.map(Classifier::getDataTypeProperties)
			.orElseGet(Lists.immutable::empty)
			.collect(NamedElement::getName);

		return klass
			.getDataTypeProperties()
			.select((each) -> each.isKey() || !superClassPropertyNames.contains(each.getName()));
	}

	private static String getPropertySourceCode(DataTypeProperty dataTypeProperty, String tableName)
	{
		String name = COLUMN_NAME_CONVERTER.convert(dataTypeProperty.getName());
		String dataType = getDataType(dataTypeProperty);
		String nullability = getNullability(dataTypeProperty);
		String primaryKey = getPrimaryKey(dataTypeProperty, tableName);

		if (nullability.isEmpty() && primaryKey.isEmpty())
		{
			return "            <column name=\"" + name + "\" type=\"" + dataType + "\" />\n";
		}

		return (
			"            <column name=\"" +
			name +
			"\" type=\"" +
			dataType +
			"\">\n" +
			"                <constraints" +
			nullability +
			primaryKey +
			" />\n" +
			"            </column>\n"
		);
	}

	private static String getMappingColumnSourceCode(MappingColumn mappingColumn, String tableName)
	{
		String name = COLUMN_NAME_CONVERTER.convert(mappingColumn.getName());
		String dataType = getDataType(mappingColumn.getKeyProperty());

		return (
			"            <column name=\"" +
			name +
			"\" type=\"" +
			dataType +
			"\">\n" +
			"                <constraints nullable=\"false\" primaryKey=\"true\" primaryKeyName=\"" +
			tableName +
			"_PK\" />\n" +
			"            </column>\n"
		);
	}

	private static String getDataType(DataTypeProperty dataTypeProperty)
	{
		var visitor = new LiquibaseSchemaGeneratorDataTypePropertyVisitor();
		dataTypeProperty.visit(visitor);
		return visitor.getDataTypeSourceCode();
	}

	private static String getNullability(DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty.isTemporalInstant() || dataTypeProperty.isRequired() ? " nullable=\"false\"" : "";
	}

	private static String getPrimaryKey(DataTypeProperty dataTypeProperty, String tableName)
	{
		if (!dataTypeProperty.isKey() && !dataTypeProperty.isTo())
		{
			return "";
		}
		return " primaryKey=\"true\" primaryKeyName=\"" + tableName + "_PK\"";
	}
}
