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

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.meta.grammar.KlassParser.DigestAlgorithmContext;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.map.ImmutableMap;

public class AntlrDigestAlgorithm
	extends AntlrElement
{
	private static final ImmutableMap<String, Integer> HEX_DIGEST_LENGTHS = Maps.immutable.with("sha256", 64);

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

	public boolean isKnown()
	{
		return HEX_DIGEST_LENGTHS.containsKey(this.getName());
	}

	public int getHexDigestLength()
	{
		return HEX_DIGEST_LENGTHS.get(this.getName());
	}

	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.isKnown())
		{
			return;
		}

		String message = String.format(
			"Expected the algorithm of '%s' to be one of %s but found %s.",
			this.owningProperty,
			HEX_DIGEST_LENGTHS.keysView().collect((each) -> '"' + each + '"'),
			this.getElementContext().getText()
		);
		compilerAnnotationHolder.add("ERR_OBS_ALG", message, this);
	}
}
