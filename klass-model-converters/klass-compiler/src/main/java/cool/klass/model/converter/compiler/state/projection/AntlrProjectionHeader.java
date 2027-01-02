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

package cool.klass.model.converter.compiler.state.projection;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.meta.grammar.KlassParser.HeaderContext;

public class AntlrProjectionHeader
	extends AntlrElement
{
	@Nonnull
	private final AntlrProjectionDataTypeProperty projectionDataTypeProperty;

	@Nonnull
	private final String text;

	public AntlrProjectionHeader(
		@Nonnull HeaderContext elementContext,
		@Nonnull AntlrProjectionDataTypeProperty projectionDataTypeProperty
	)
	{
		super(elementContext);
		this.projectionDataTypeProperty = Objects.requireNonNull(projectionDataTypeProperty);
		String quotedText = elementContext.StringLiteral().getText();
		// TODO: ❓ Unescaping header text?
		this.text = quotedText.substring(1, quotedText.length() - 1);
	}

	@Nonnull
	public String getText()
	{
		return this.text;
	}

	@Nonnull
	@Override
	public HeaderContext getElementContext()
	{
		return (HeaderContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.projectionDataTypeProperty);
	}
}
