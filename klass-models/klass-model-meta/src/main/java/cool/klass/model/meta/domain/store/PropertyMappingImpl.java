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

package cool.klass.model.meta.domain.store;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.mapping.ClassMapping;
import cool.klass.model.meta.domain.api.mapping.PropertyMapping;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.store.Column;

final class PropertyMappingImpl
	implements PropertyMapping
{
	@Nonnull
	private final ClassMapping classMapping;

	@Nonnull
	private final DataTypeProperty property;

	@Nonnull
	private final Column column;

	PropertyMappingImpl(@Nonnull ClassMapping classMapping, @Nonnull DataTypeProperty property, @Nonnull Column column)
	{
		this.classMapping = Objects.requireNonNull(classMapping);
		this.property = Objects.requireNonNull(property);
		this.column = Objects.requireNonNull(column);
	}

	@Nonnull
	@Override
	public ClassMapping getClassMapping()
	{
		return this.classMapping;
	}

	@Nonnull
	@Override
	public DataTypeProperty getProperty()
	{
		return this.property;
	}

	@Nonnull
	@Override
	public Column getColumn()
	{
		return this.column;
	}
}
