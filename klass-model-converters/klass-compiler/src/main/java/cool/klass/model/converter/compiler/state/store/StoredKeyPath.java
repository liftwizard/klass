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

package cool.klass.model.converter.compiler.state.store;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public record StoredKeyPath(
	@Nonnull ImmutableList<AntlrAssociationEnd> associationEnds,
	@Nonnull AntlrDataTypeProperty<?> property
)
{
	public StoredKeyPath
	{
		Objects.requireNonNull(associationEnds);
		Objects.requireNonNull(property);
	}

	@Nonnull
	public StoredKeyPath through(@Nonnull AntlrAssociationEnd associationEnd)
	{
		return new StoredKeyPath(Lists.immutable.with(associationEnd).newWithAll(this.associationEnds), this.property);
	}
}
