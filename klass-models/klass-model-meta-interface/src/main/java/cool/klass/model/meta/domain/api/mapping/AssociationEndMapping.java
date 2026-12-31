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

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.store.Join;
import org.eclipse.collections.api.list.ImmutableList;

public interface AssociationEndMapping
{
	@Nonnull
	AssociationMapping getAssociationMapping();

	@Nonnull
	AssociationEnd getAssociationEnd();

	@Nonnull
	ImmutableList<Join> getJoins();

	boolean isReferenceHeldByOwner();
}
