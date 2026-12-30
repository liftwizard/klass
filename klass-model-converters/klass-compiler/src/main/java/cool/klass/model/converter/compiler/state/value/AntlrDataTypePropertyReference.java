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

package cool.klass.model.converter.compiler.state.value;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrDataTypePropertyReference
	extends AntlrElement
{
	@Nonnull
	private final IAntlrElement surroundingElement;

	@Nonnull
	private final AntlrDataTypeProperty<?> dataTypeProperty;

	public AntlrDataTypePropertyReference(
		@Nonnull DataTypePropertyReferenceContext dataTypePropertyReferenceContext,
		@Nonnull IAntlrElement surroundingElement,
		@Nonnull AntlrDataTypeProperty<?> dataTypeProperty
	)
	{
		super(dataTypePropertyReferenceContext);
		this.surroundingElement = Objects.requireNonNull(surroundingElement);
		this.dataTypeProperty = Objects.requireNonNull(dataTypeProperty);
	}

	@Nonnull
	public AntlrDataTypeProperty<?> getDataTypeProperty()
	{
		return this.dataTypeProperty;
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.surroundingElement);
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getReferencedDeclarations()
	{
		return Lists.immutable.with(this.dataTypeProperty);
	}
}
