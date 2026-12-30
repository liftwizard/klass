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

package cool.klass.model.converter.compiler.state;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrDataTypeReference
	extends AntlrElement
{
	@Nonnull
	private final IAntlrElement dataTypeReferenceOwner;

	@Nonnull
	private final AntlrType dataType;

	public AntlrDataTypeReference(
		@Nonnull ParserRuleContext dataTypeReferenceContext,
		@Nonnull IAntlrElement dataTypeReferenceOwner,
		@Nonnull AntlrType dataType
	)
	{
		super(dataTypeReferenceContext);
		this.dataTypeReferenceOwner = Objects.requireNonNull(dataTypeReferenceOwner);
		this.dataType = Objects.requireNonNull(dataType);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.dataTypeReferenceOwner);
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getReferencedDeclarations()
	{
		return Lists.immutable.with(this.dataType);
	}
}
