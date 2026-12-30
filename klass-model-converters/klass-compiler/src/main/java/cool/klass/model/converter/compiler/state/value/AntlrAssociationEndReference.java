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
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;

public class AntlrAssociationEndReference
	extends AntlrElement
	implements AntlrReference<AntlrAssociationEnd>
{
	@Nonnull
	private final IAntlrElement surroundingElement;

	@Nonnull
	private final AntlrAssociationEnd associationEnd;

	public AntlrAssociationEndReference(
		@Nonnull AssociationEndReferenceContext associationEndReferenceContext,
		@Nonnull IAntlrElement surroundingElement,
		@Nonnull AntlrAssociationEnd associationEnd
	)
	{
		super(associationEndReferenceContext);
		this.surroundingElement = Objects.requireNonNull(surroundingElement);
		this.associationEnd = Objects.requireNonNull(associationEnd);
	}

	@Nonnull
	@Override
	public AntlrAssociationEnd getReferencedDeclaration()
	{
		return this.associationEnd;
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.surroundingElement);
	}
}
