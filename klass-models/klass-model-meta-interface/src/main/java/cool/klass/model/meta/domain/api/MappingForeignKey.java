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

package cool.klass.model.meta.domain.api;

import cool.klass.model.meta.domain.api.property.AssociationEnd;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * The columns of a mapping table that reference the type of one association end.
 */
public interface MappingForeignKey
{
	/**
	 * Returns the end whose type the columns reference, like {@code questions: Question[0..*]}.
	 */
	AssociationEnd getAssociationEnd();

	/**
	 * Returns the singular of the end name, like {@code question}.
	 */
	String getName();

	ImmutableList<MappingColumn> getColumns();
}
