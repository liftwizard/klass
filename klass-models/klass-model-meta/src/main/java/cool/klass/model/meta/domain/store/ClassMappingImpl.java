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
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.mapping.ClassMapping;
import cool.klass.model.meta.domain.api.mapping.PropertyMapping;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.list.ImmutableList;

final class ClassMappingImpl
	implements ClassMapping
{
	@Nonnull
	private final Klass klass;

	@Nonnull
	private final Table table;

	@Nonnull
	private final Optional<Join> superClassJoin;

	private ImmutableList<PropertyMapping> propertyMappings;

	ClassMappingImpl(@Nonnull Klass klass, @Nonnull Table table, @Nonnull Optional<Join> superClassJoin)
	{
		this.klass = Objects.requireNonNull(klass);
		this.table = Objects.requireNonNull(table);
		this.superClassJoin = Objects.requireNonNull(superClassJoin);
	}

	@Nonnull
	@Override
	public Klass getKlass()
	{
		return this.klass;
	}

	@Nonnull
	@Override
	public Table getTable()
	{
		return this.table;
	}

	@Nonnull
	@Override
	public Optional<Join> getSuperClassJoin()
	{
		return this.superClassJoin;
	}

	void setPropertyMappings(@Nonnull ImmutableList<PropertyMapping> propertyMappings)
	{
		if (this.propertyMappings != null)
		{
			throw new IllegalStateException();
		}
		this.propertyMappings = Objects.requireNonNull(propertyMappings);
	}

	@Nonnull
	@Override
	public ImmutableList<PropertyMapping> getPropertyMappings()
	{
		return this.propertyMappings;
	}

	@Nonnull
	@Override
	public Optional<PropertyMapping> findPropertyMapping(@Nonnull DataTypeProperty property)
	{
		return this.propertyMappings
			.detectOptional((propertyMapping) -> propertyMapping.getProperty().getName().equals(property.getName()))
			.or(() ->
				this.klass
					.getSuperClass()
					.flatMap((superClass) -> superClass.getMapping().findPropertyMapping(property))
			);
	}

	@Nonnull
	@Override
	public PropertyMapping getPropertyMapping(@Nonnull DataTypeProperty property)
	{
		return this.findPropertyMapping(property).orElseThrow(() ->
			new IllegalStateException("No PropertyMapping for '" + property.getName() + "' on " + this.klass.getName())
		);
	}
}
