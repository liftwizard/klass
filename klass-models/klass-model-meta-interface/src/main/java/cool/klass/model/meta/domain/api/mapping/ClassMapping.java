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

package cool.klass.model.meta.domain.api.mapping;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import org.eclipse.collections.api.list.ImmutableList;

public interface ClassMapping
{
	@Nonnull
	Klass getKlass();

	@Nonnull
	Table getTable();

	@Nonnull
	ImmutableList<PropertyMapping> getPropertyMappings();

	@Nonnull
	Optional<PropertyMapping> findPropertyMapping(@Nonnull DataTypeProperty property);

	@Nonnull
	PropertyMapping getPropertyMapping(@Nonnull DataTypeProperty property);

	@Nonnull
	Optional<Join> getSuperClassJoin();
}
