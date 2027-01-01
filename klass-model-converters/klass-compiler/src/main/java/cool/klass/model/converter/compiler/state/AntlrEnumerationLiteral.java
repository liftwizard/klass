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
import java.util.regex.Pattern;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.EnumerationLiteralImpl.EnumerationLiteralBuilder;
import cool.klass.model.meta.grammar.KlassParser.EnumerationLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import org.antlr.v4.runtime.ParserRuleContext;

public class AntlrEnumerationLiteral
	extends AntlrIdentifierElement
{
	public static final AntlrEnumerationLiteral AMBIGUOUS = new AntlrEnumerationLiteral(
		new EnumerationLiteralContext(AMBIGUOUS_PARENT, -1),
		-1,
		Optional.empty(),
		AntlrEnumeration.AMBIGUOUS
	)
	{
		@Nonnull
		@Override
		public IdentifierContext getNameContext()
		{
			return AMBIGUOUS_IDENTIFIER_CONTEXT;
		}
	};

	public static final AntlrEnumerationLiteral NOT_FOUND = new AntlrEnumerationLiteral(
		new EnumerationLiteralContext(NOT_FOUND_PARENT, -1),
		-1,
		Optional.empty(),
		AntlrEnumeration.NOT_FOUND
	)
	{
		@Nonnull
		@Override
		public IdentifierContext getNameContext()
		{
			return NOT_FOUND_IDENTIFIER_CONTEXT;
		}
	};

	@Nonnull
	private final Optional<String> prettyName;

	@Nonnull
	private final AntlrEnumeration owningEnumeration;

	private EnumerationLiteralBuilder elementBuilder;

	public AntlrEnumerationLiteral(
		@Nonnull EnumerationLiteralContext elementContext,
		int ordinal,
		@Nonnull Optional<String> prettyName,
		@Nonnull AntlrEnumeration owningEnumeration
	)
	{
		super(elementContext, ordinal);
		this.prettyName = prettyName;
		this.owningEnumeration = Objects.requireNonNull(owningEnumeration);
	}

	@Nonnull
	@Override
	public IdentifierContext getNameContext()
	{
		return this.getElementContext().identifier();
	}

	@Nonnull
	@Override
	public EnumerationLiteralContext getElementContext()
	{
		return (EnumerationLiteralContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningEnumeration);
	}

	@Override
	public TokenRange getContextBefore()
	{
		return this.getEntireContext();
	}

	@Nonnull
	public Optional<String> getPrettyName()
	{
		return this.prettyName;
	}

	/**
	 * {@return the text that represents this literal in the database and in JSON}
	 */
	@Nonnull
	public String getStoredValue()
	{
		return this.prettyName.orElseGet(this::getName);
	}

	@Nonnull
	public ParserRuleContext getStoredValueContext()
	{
		return this.prettyName.isPresent() ? this.getElementContext().enumerationPrettyName() : this.getNameContext();
	}

	@Nonnull
	@Override
	protected Pattern getNamePattern()
	{
		return CONSTANT_NAME_PATTERN;
	}

	public EnumerationLiteralBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}

		this.elementBuilder = new EnumerationLiteralBuilder(
			this.getElementContext(),
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getNameContext(),
			this.prettyName,
			this.owningEnumeration.getElementBuilder()
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public EnumerationLiteralBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}

	@Override
	public boolean isContext()
	{
		return true;
	}
}
