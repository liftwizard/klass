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

package cool.klass.model.converter.compiler;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.google.common.base.Splitter;
import cool.klass.model.converter.compiler.parser.SyntaxErrorListener;
import cool.klass.model.converter.compiler.phase.AbstractCompilerPhase;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.token.categorizing.lexer.KlassTokenFactory;
import cool.klass.model.meta.domain.SourceCodeImpl.SourceCodeBuilderImpl;
import cool.klass.model.meta.grammar.KlassLexer;
import cool.klass.model.meta.grammar.KlassParser;
import org.antlr.v4.runtime.ANTLRErrorListener;
import org.antlr.v4.runtime.BufferedTokenStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CodePointCharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.list.ImmutableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CompilationUnit
{
	private static final Logger LOGGER = LoggerFactory.getLogger(CompilationUnit.class);

	private final int ordinal;

	@Nonnull
	private final ImmutableList<AntlrElement> macroElements;

	@Nonnull
	private final Optional<AntlrElement> spliceLocationElement;

	@Nonnull
	private final String sourceName;

	@Nonnull
	private final String sourceCodeText;

	@Nonnull
	private final BufferedTokenStream tokenStream;

	@Nonnull
	private final ParserRuleContext parserContext;

	private SourceCodeBuilderImpl sourceCodeBuilder;

	private CompilationUnit(
		int ordinal,
		@Nonnull ImmutableList<AntlrElement> macroElements,
		@Nonnull Optional<AntlrElement> spliceLocationElement,
		@Nonnull String sourceName,
		@Nonnull String sourceCodeText,
		@Nonnull BufferedTokenStream tokenStream,
		@Nonnull ParserRuleContext parserRuleContext
	)
	{
		this.ordinal = ordinal;
		this.macroElements = Objects.requireNonNull(macroElements);
		this.spliceLocationElement = Objects.requireNonNull(spliceLocationElement);
		this.sourceName = Objects.requireNonNull(sourceName);
		this.sourceCodeText = Objects.requireNonNull(sourceCodeText);
		this.tokenStream = Objects.requireNonNull(tokenStream);
		this.parserContext = Objects.requireNonNull(parserRuleContext);

		if (macroElements.notEmpty() && !sourceName.contains("macro"))
		{
			throw new AssertionError(sourceName);
		}
	}

	public int getOrdinal()
	{
		return this.ordinal;
	}

	@Nonnull
	public ImmutableList<AntlrElement> getMacroElements()
	{
		return this.macroElements;
	}

	@Nonnull
	public Optional<AntlrElement> getSpliceLocationElement()
	{
		return this.spliceLocationElement;
	}

	@Nonnull
	public ParserRuleContext getParserContext()
	{
		return this.parserContext;
	}

	/**
	 * {@return the context an in-place macro's parse tree was grafted under, or empty for a source file or a root macro}
	 */
	@Nonnull
	public Optional<ParserRuleContext> getGraftContext()
	{
		return Optional.ofNullable(this.parserContext.getParent());
	}

	public boolean isGrafted()
	{
		return this.getGraftContext().isPresent();
	}

	@Nonnull
	public String getSourceName()
	{
		return this.sourceName;
	}

	/**
	 * {@return the file name shown in compiler annotation locations: the last path segment of a source file, or the whole synthetic name of a macro}
	 */
	@Nonnull
	public String getFilenameWithoutDirectory()
	{
		if (this.macroElements.notEmpty())
		{
			return this.sourceName;
		}
		return this.sourceName.substring(this.sourceName.lastIndexOf('/') + 1);
	}

	@Nonnull
	public String getFullPathSourceName()
	{
		if (this.macroElements.isEmpty())
		{
			List<String> split = Splitter.on('/').splitToList(this.sourceName);
			return split.getLast();
		}

		String macroElementPositions = this.macroElements
			.distinct()
			.collect(CompilationUnit::getFullPathPosition)
			.makeString(", ");
		return "%s --> %s".formatted(macroElementPositions, this.sourceName);
	}

	@Nonnull
	private static String getFullPathPosition(@Nonnull AntlrElement macroElement)
	{
		Token startToken = macroElement.getElementContext().getStart();
		return "%s:%d:%d".formatted(
			macroElement.getCompilationUnit().orElseThrow().getFullPathSourceName(),
			startToken.getLine(),
			startToken.getCharPositionInLine()
		);
	}

	@Nonnull
	public String getSourceCodeText()
	{
		return this.sourceCodeText;
	}

	@Nonnull
	public BufferedTokenStream getTokenStream()
	{
		return this.tokenStream;
	}

	@Nonnull
	static CompilationUnit parse(
		int ordinal,
		@Nonnull ImmutableList<AntlrElement> macroElements,
		@Nonnull Optional<AntlrElement> spliceLocationElement,
		@Nonnull String sourceName,
		@Nonnull String sourceCodeText,
		@Nonnull Function<? super KlassParser, ? extends ParserRuleContext> parserRule,
		@Nonnull ANTLRErrorListener errorListener
	)
	{
		CodePointCharStream charStream = CharStreams.fromString(sourceCodeText, sourceName);
		var lexer = new CompilationUnitLexer(charStream);
		lexer.setTokenFactory(new KlassTokenFactory());
		var tokenStream = new CommonTokenStream(lexer);
		var parser = new KlassParser(tokenStream);
		parser.removeErrorListeners();
		parser.addErrorListener(errorListener);
		ParserRuleContext parserRuleContext = parserRule.apply(parser);
		lexer.compilationUnit = new CompilationUnit(
			ordinal,
			macroElements,
			spliceLocationElement,
			sourceName,
			sourceCodeText,
			tokenStream,
			parserRuleContext
		);
		return lexer.compilationUnit;
	}

	@Nonnull
	public static Optional<CompilationUnit> getByContext(@Nonnull ParserRuleContext ctx)
	{
		return Optional.ofNullable(ctx.getStart()).map(
			(token) -> ((CompilationUnitLexer) token.getTokenSource()).compilationUnit
		);
	}

	@Nonnull
	public static CompilationUnit getMacroCompilationUnit(
		int ordinal,
		@Nonnull ImmutableList<AntlrElement> macroElements,
		@Nonnull Optional<AntlrElement> spliceLocationElement,
		@Nonnull AbstractCompilerPhase macroExpansionCompilerPhase,
		@Nonnull String sourceCodeText,
		@Nonnull Function<? super KlassParser, ? extends ParserRuleContext> parserRule
	)
	{
		String sourceName = macroExpansionCompilerPhase.getName() + " macro";
		var syntaxErrorListener = new SyntaxErrorListener();
		CompilationUnit result = CompilationUnit.parse(
			ordinal,
			macroElements,
			spliceLocationElement,
			sourceName,
			sourceCodeText,
			parserRule,
			syntaxErrorListener
		);
		syntaxErrorListener.getFirstSyntaxError(result).ifPresent((syntaxError) ->
		{
			throw new AssertionError("Expected the source of " + sourceName + " to parse, but got: " + syntaxError);
		});
		LOGGER.debug("{}\n{}\n", result.getFullPathSourceName(), sourceCodeText);
		return result;
	}

	@Override
	public String toString()
	{
		return this.sourceName;
	}

	public SourceCodeBuilderImpl build()
	{
		if (this.sourceCodeBuilder == null)
		{
			ImmutableList<SourceCodeBuilderImpl> macroSourceCodeBuilders = IAntlrElement.getCompilationUnits(
				this.macroElements
			)
				.collect(CompilationUnit::build)
				.toImmutable();

			this.sourceCodeBuilder = this.getSourceCodeBuilder(macroSourceCodeBuilders);
		}
		return this.sourceCodeBuilder;
	}

	public void build2()
	{
		this.sourceCodeBuilder.setMacroElements(this.macroElements.collect(AntlrElement::getElementBuilder));
	}

	private SourceCodeBuilderImpl getSourceCodeBuilder(ImmutableList<SourceCodeBuilderImpl> macroSourceCodeBuilders)
	{
		return new SourceCodeBuilderImpl(
			this.sourceName,
			this.sourceCodeText,
			this.tokenStream,
			this.parserContext,
			macroSourceCodeBuilders
		);
	}

	private static final class CompilationUnitLexer
		extends KlassLexer
	{
		private CompilationUnit compilationUnit;

		private CompilationUnitLexer(@Nonnull CodePointCharStream charStream)
		{
			super(charStream);
		}
	}
}
