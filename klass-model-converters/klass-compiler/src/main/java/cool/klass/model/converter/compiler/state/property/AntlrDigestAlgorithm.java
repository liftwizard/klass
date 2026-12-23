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

package cool.klass.model.converter.compiler.state.property;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.meta.grammar.KlassParser.DigestAlgorithmContext;

public class AntlrDigestAlgorithm
	extends AntlrElement
{
	@Nonnull
	private final AntlrDataTypeProperty<?> owningProperty;

	public AntlrDigestAlgorithm(
		@Nonnull DigestAlgorithmContext elementContext,
		@Nonnull AntlrDataTypeProperty<?> owningProperty
	)
	{
		super(elementContext);
		this.owningProperty = Objects.requireNonNull(owningProperty);
	}

	@Nonnull
	@Override
	public DigestAlgorithmContext getElementContext()
	{
		return (DigestAlgorithmContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningProperty);
	}

	@Nonnull
	public String getName()
	{
		String quoted = this.getElementContext().StringLiteral().getText();
		return quoted.substring(1, quoted.length() - 1);
	}
}
