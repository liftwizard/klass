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

package cool.klass.model.meta.domain;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.MappingColumn;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.property.AbstractDataTypeProperty.DataTypePropertyBuilder;

public final class MappingColumnImpl
	implements MappingColumn
{
	@Nonnull
	private final String name;

	@Nonnull
	private final DataTypeProperty keyProperty;

	private MappingColumnImpl(@Nonnull String name, @Nonnull DataTypeProperty keyProperty)
	{
		this.name = Objects.requireNonNull(name);
		this.keyProperty = Objects.requireNonNull(keyProperty);
	}

	@Nonnull
	@Override
	public String getName()
	{
		return this.name;
	}

	@Nonnull
	@Override
	public DataTypeProperty getKeyProperty()
	{
		return this.keyProperty;
	}

	@Override
	public String toString()
	{
		return this.name;
	}

	public static final class MappingColumnBuilder
	{
		@Nonnull
		private final String name;

		@Nonnull
		private final DataTypePropertyBuilder<?, ?, ?> keyPropertyBuilder;

		public MappingColumnBuilder(@Nonnull String name, @Nonnull DataTypePropertyBuilder<?, ?, ?> keyPropertyBuilder)
		{
			this.name = Objects.requireNonNull(name);
			this.keyPropertyBuilder = Objects.requireNonNull(keyPropertyBuilder);
		}

		/**
		 * Builds the column after the classes, so the key property's element already exists.
		 */
		@Nonnull
		public MappingColumnImpl build()
		{
			return new MappingColumnImpl(this.name, this.keyPropertyBuilder.getElement());
		}
	}
}
