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

package cool.klass.model.meta.domain.api.store;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.mapping.ClassMapping;
import org.eclipse.collections.api.list.ImmutableList;

public interface Table
{
	@Nonnull
	String getName();

	@Nonnull
	String getPackageName();

	boolean isSystemTemporal();

	boolean isExternal();

	@Nonnull
	ImmutableList<Column> getColumns();

	@Nonnull
	Optional<Column> findColumnByName(@Nonnull String name);

	@Nonnull
	Column getColumnByName(@Nonnull String name);

	@Nonnull
	ImmutableList<Column> getKeyColumns();

	@Nonnull
	ImmutableList<Column> getPrimaryKeyColumns();

	@Nonnull
	ImmutableList<ForeignKey> getForeignKeys();

	@Nonnull
	ImmutableList<ForeignKey> getReferencingForeignKeys();

	@Nonnull
	Optional<ClassMapping> getClassMapping();
}
