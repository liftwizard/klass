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
import cool.klass.model.converter.compiler.state.AntlrReference;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrReferenceProperty;
import cool.klass.model.meta.grammar.KlassParser.ReferencePropertyReferenceContext;

public class AntlrReferencePropertyReference
	extends AntlrElement
	implements AntlrReference<AntlrReferenceProperty<?>>
{
	@Nonnull
	private final IAntlrElement surroundingElement;

	@Nonnull
	private final AntlrReferenceProperty<?> referenceProperty;

	public AntlrReferencePropertyReference(
		@Nonnull ReferencePropertyReferenceContext referencePropertyReferenceContext,
		@Nonnull IAntlrElement surroundingElement,
		@Nonnull AntlrReferenceProperty<?> referenceProperty
	)
	{
		super(referencePropertyReferenceContext);
		this.surroundingElement = Objects.requireNonNull(surroundingElement);
		this.referenceProperty = Objects.requireNonNull(referenceProperty);
	}

	@Nonnull
	@Override
	public AntlrReferenceProperty<?> getReferencedDeclaration()
	{
		return this.referenceProperty;
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.surroundingElement);
	}
}
