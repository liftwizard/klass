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

package cool.klass.model.meta.domain;

import java.util.List;
import java.util.Objects;

import javax.annotation.Nonnull;

import com.google.common.base.Splitter;
import cool.klass.model.meta.domain.AbstractElement.ElementBuilder;
import cool.klass.model.meta.domain.api.Element;
import cool.klass.model.meta.domain.api.source.SourceCode;
import org.antlr.v4.runtime.BufferedTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.eclipse.collections.api.list.ImmutableList;

public final class SourceCodeImpl
	implements SourceCode
{
	@Nonnull
	private final String sourceName;

	@Nonnull
	private final String sourceCodeText;

	@Nonnull
	private final BufferedTokenStream tokenStream;

	@Nonnull
	private final ParserRuleContext parserContext;

	@Nonnull
	private final ImmutableList<SourceCode> macroSourceCodes;

	private ImmutableList<Element> macroElements;

	public SourceCodeImpl(
		@Nonnull String sourceName,
		@Nonnull String sourceCodeText,
		@Nonnull BufferedTokenStream tokenStream,
		@Nonnull ParserRuleContext parserContext,
		@Nonnull ImmutableList<SourceCode> macroSourceCodes
	)
	{
		this.sourceName = Objects.requireNonNull(sourceName);
		this.sourceCodeText = Objects.requireNonNull(sourceCodeText);
		this.tokenStream = Objects.requireNonNull(tokenStream);
		this.parserContext = Objects.requireNonNull(parserContext);
		this.macroSourceCodes = Objects.requireNonNull(macroSourceCodes);
	}

	@Override
	@Nonnull
	public String getSourceName()
	{
		return this.sourceName;
	}

	@Nonnull
	@Override
	public String getFullPathSourceName()
	{
		if (this.macroElements.isEmpty())
		{
			List<String> split = Splitter.on('/').splitToList(this.sourceName);
			return split.getLast();
		}

		String macroElementPositions = this.macroElements
			.distinct()
			.collect(SourceCodeImpl::getFullPathPosition)
			.makeString(", ");
		return "%s --> %s".formatted(macroElementPositions, this.sourceName);
	}

	@Nonnull
	private static String getFullPathPosition(@Nonnull Element macroElement)
	{
		var abstractElement = (AbstractElement) macroElement;
		Token startToken = abstractElement.getElementContext().getStart();
		return "%s:%d:%d".formatted(
			abstractElement.getSourceCodeObject().getFullPathSourceName(),
			startToken.getLine(),
			startToken.getCharPositionInLine()
		);
	}

	@Override
	@Nonnull
	public String getSourceCodeText()
	{
		return this.sourceCodeText;
	}

	@Override
	@Nonnull
	public BufferedTokenStream getTokenStream()
	{
		return this.tokenStream;
	}

	@Override
	@Nonnull
	public ParserRuleContext getParserContext()
	{
		return this.parserContext;
	}

	@Nonnull
	@Override
	public ImmutableList<SourceCode> getMacroSourceCodes()
	{
		return this.macroSourceCodes;
	}

	@Override
	public String toString()
	{
		return this.sourceName;
	}

	public void setMacroElements(ImmutableList<Element> macroElements)
	{
		if (this.macroElements != null)
		{
			throw new IllegalStateException();
		}
		this.macroElements = macroElements;
	}

	public static final class SourceCodeBuilderImpl
		implements SourceCodeBuilder
	{
		@Nonnull
		private final String sourceName;

		@Nonnull
		private final String sourceCodeText;

		@Nonnull
		private final BufferedTokenStream tokenStream;

		@Nonnull
		private final ParserRuleContext parserContext;

		@Nonnull
		private final ImmutableList<SourceCodeBuilderImpl> macroSourceCodeBuilders;

		private SourceCodeImpl sourceCode;
		private ImmutableList<ElementBuilder<?>> macroElements;

		public SourceCodeBuilderImpl(
			@Nonnull String sourceName,
			@Nonnull String sourceCodeText,
			@Nonnull BufferedTokenStream tokenStream,
			@Nonnull ParserRuleContext parserContext,
			@Nonnull ImmutableList<SourceCodeBuilderImpl> macroSourceCodeBuilders
		)
		{
			this.sourceName = Objects.requireNonNull(sourceName);
			this.sourceCodeText = Objects.requireNonNull(sourceCodeText);
			this.tokenStream = Objects.requireNonNull(tokenStream);
			this.parserContext = Objects.requireNonNull(parserContext);
			this.macroSourceCodeBuilders = Objects.requireNonNull(macroSourceCodeBuilders);
		}

		@Override
		public SourceCodeImpl build()
		{
			if (this.sourceCode == null)
			{
				this.sourceCode = new SourceCodeImpl(
					this.sourceName,
					this.sourceCodeText,
					this.tokenStream,
					this.parserContext,
					this.macroSourceCodeBuilders.collect(SourceCodeBuilderImpl::build)
				);
			}
			return this.sourceCode;
		}

		public void setMacroElements(ImmutableList<ElementBuilder<?>> macroElements)
		{
			if (this.macroElements != null)
			{
				throw new IllegalStateException();
			}
			this.macroElements = macroElements;
		}

		public void build2()
		{
			this.sourceCode.setMacroElements(this.macroElements.collect(ElementBuilder::getElement));
		}
	}
}
