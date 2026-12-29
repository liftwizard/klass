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

import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrNamedElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.meta.grammar.KlassParser.ClassifierModifierContext;
import org.antlr.v4.runtime.ParserRuleContext;

public class AntlrModifierKeyword
	extends AntlrElement
{
	public static final AntlrModifierKeyword AMBIGUOUS = new AntlrModifierKeyword(
		new ClassifierModifierContext(AMBIGUOUS_PARENT, -1),
		AntlrClassifier.AMBIGUOUS
	);

	public static final AntlrModifierKeyword NOT_FOUND = new AntlrModifierKeyword(
		new ClassifierModifierContext(NOT_FOUND_PARENT, -1),
		AntlrClassifier.NOT_FOUND
	);

	@Nonnull
	private final AntlrNamedElement surroundingElement;

	@Nonnull
	private final String text;

	public AntlrModifierKeyword(
		@Nonnull ParserRuleContext elementContext,
		@Nonnull AntlrNamedElement surroundingElement
	)
	{
		super(elementContext);
		this.surroundingElement = Objects.requireNonNull(surroundingElement);
		if (elementContext.getChildCount() > 1)
		{
			throw new AssertionError(elementContext.getText());
		}
		this.text = elementContext.getText();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.surroundingElement);
	}

	@Nonnull
	public String getText()
	{
		return this.text;
	}
}
