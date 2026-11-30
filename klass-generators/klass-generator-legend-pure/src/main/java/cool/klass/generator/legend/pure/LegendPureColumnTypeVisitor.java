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

package cool.klass.generator.legend.pure;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.EnumerationProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import cool.klass.model.meta.domain.api.property.validation.NumericPropertyValidation;
import cool.klass.model.meta.domain.api.visitor.DataTypePropertyVisitor;

/**
 * The Legend column type for each property, matching the column types of the Liquibase schema generator.
 */
final class LegendPureColumnTypeVisitor
	implements DataTypePropertyVisitor
{
	private String columnType;

	@Nonnull
	static String getColumnType(@Nonnull DataTypeProperty dataTypeProperty)
	{
		var visitor = new LegendPureColumnTypeVisitor();
		dataTypeProperty.visit(visitor);
		return Objects.requireNonNull(visitor.columnType);
	}

	@Override
	public void visitEnumerationProperty(@Nonnull EnumerationProperty enumerationProperty)
	{
		this.handleVarchar(enumerationProperty);
	}

	private void handleVarchar(@Nonnull DataTypeProperty dataTypeProperty)
	{
		int maxLength = dataTypeProperty
			.getMaxLengthPropertyValidation()
			.map(NumericPropertyValidation::getNumber)
			.orElse(255);
		this.columnType = "VARCHAR(" + maxLength + ')';
	}

	@Override
	public void visitString(@Nonnull PrimitiveProperty primitiveProperty)
	{
		this.handleVarchar(primitiveProperty);
	}

	@Override
	public void visitInteger(@Nonnull PrimitiveProperty primitiveProperty)
	{
		this.columnType = "INTEGER";
	}

	@Override
	public void visitLong(@Nonnull PrimitiveProperty primitiveProperty)
	{
		this.columnType = "BIGINT";
	}

	@Override
	public void visitDouble(@Nonnull PrimitiveProperty primitiveProperty)
	{
		this.columnType = "DOUBLE";
	}

	@Override
	public void visitFloat(@Nonnull PrimitiveProperty primitiveProperty)
	{
		this.columnType = "REAL";
	}

	@Override
	public void visitBoolean(@Nonnull PrimitiveProperty primitiveProperty)
	{
		this.columnType = "BIT";
	}

	@Override
	public void visitInstant(@Nonnull PrimitiveProperty primitiveProperty)
	{
		this.columnType = "TIMESTAMP";
	}

	@Override
	public void visitLocalDate(@Nonnull PrimitiveProperty primitiveProperty)
	{
		this.columnType = "DATE";
	}

	@Override
	public void visitTemporalInstant(@Nonnull PrimitiveProperty primitiveProperty)
	{
		this.columnType = "TIMESTAMP";
	}

	@Override
	public void visitTemporalRange(@Nonnull PrimitiveProperty primitiveProperty)
	{
		throw new AssertionError("A temporal range has no column: " + primitiveProperty.getName());
	}
}
