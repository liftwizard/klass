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

package cool.klass.model.converter.compiler.syntax.highlighter;

import java.time.Duration;
import java.util.stream.Stream;

import com.google.common.base.Stopwatch;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.AnsiTokenColorizer;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.AnsiColorScheme;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import cool.klass.model.converter.compiler.token.categories.TokenCategories;
import cool.klass.model.converter.compiler.token.categories.TokenCategory;
import cool.klass.model.converter.compiler.token.categorizing.lexer.LexerBasedTokenCategorizer;
import cool.klass.model.converter.compiler.token.categorizing.parser.ParserBasedTokenCategorizer;
import cool.klass.model.meta.grammar.KlassLexer;
import cool.klass.model.meta.grammar.KlassParser;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CodePointCharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.antlr.v4.runtime.tree.ParseTree;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.MapIterable;
import org.fusesource.jansi.Ansi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(LogMarkerTestExtension.class)
class SyntaxHighlighterListenerTest
{
	private static final Logger LOGGER = LoggerFactory.getLogger(SyntaxHighlighterListenerTest.class);

	private static final BaseErrorListener THROWING_ERROR_LISTENER = new BaseErrorListener()
	{
		@Override
		public void syntaxError(
			Recognizer<?, ?> recognizer,
			Object offendingSymbol,
			int line,
			int charPositionInLine,
			String msg,
			RecognitionException e
		)
		{
			throw new ParseCancellationException("line " + line + ":" + charPositionInLine + " " + msg);
		}
	};

	private static Stream<Arguments> colorSchemeProvider()
	{
		return Stream.of(
			Arguments.of("light"),
			Arguments.of("light-rgb"),
			Arguments.of("dark"),
			Arguments.of("dark-cube"),
			Arguments.of("dark-rgb"),
			Arguments.of("empty")
		);
	}

	@Test
	void lexerTokenCategories()
	{
		CodePointCharStream charStream = CharStreams.fromString(
			"id: Long[0..1]; // note\n/* doc */ (x != 42 && true) { \"Alice\", 'c' }\n"
		);
		var lexer = new KlassLexer(charStream);
		var tokenStream = new CommonTokenStream(lexer);
		tokenStream.fill();

		MapIterable<Token, TokenCategory> tokenCategories = LexerBasedTokenCategorizer.findTokenCategoriesFromLexer(
			tokenStream
		);

		ImmutableList<String> actual = tokenCategories
			.keyValuesView()
			.collect((pair) -> pair.getOne().getText().replace("\n", "\\n") + " -> " + pair.getTwo())
			.toList()
			.toImmutable();

		assertThat(actual).isEqualTo(
			Lists.immutable.with(
				": -> COLON",
				"  -> WHITESPACE",
				"[ -> SQUARE_BRACKET_LEFT",
				"0 -> INTEGER_LITERAL",
				".. -> DOTDOT",
				"1 -> INTEGER_LITERAL",
				"] -> SQUARE_BRACKET_RIGHT",
				"; -> SEMICOLON",
				"  -> WHITESPACE",
				"// note -> LINE_COMMENT",
				"\\n -> NEWLINE",
				"/* doc */ -> BLOCK_COMMENT",
				"  -> WHITESPACE",
				"( -> PARENTHESIS_LEFT",
				"  -> WHITESPACE",
				"!= -> OPERATOR_NOT_EQUALS",
				"  -> WHITESPACE",
				"42 -> INTEGER_LITERAL",
				"  -> WHITESPACE",
				"&& -> OPERATOR_AND",
				"  -> WHITESPACE",
				"true -> BOOLEAN_LITERAL",
				") -> PARENTHESIS_RIGHT",
				"  -> WHITESPACE",
				"{ -> CURLY_LEFT",
				"  -> WHITESPACE",
				"\"Alice\" -> STRING_LITERAL",
				", -> COMMA",
				"  -> WHITESPACE",
				"'c' -> CHARACTER_LITERAL",
				"  -> WHITESPACE",
				"} -> CURLY_RIGHT",
				"\\n -> NEWLINE",
				"<EOF> -> END_OF_FILE"
			)
		);
	}

	@Test
	void parserTokenCategoriesForKeywordAsIdentifier()
	{
		String sourceCodeText = FileSlurper.slurp("keywordAsIdentifier.klass", this.getClass());
		var lexer = new KlassLexer(CharStreams.fromString(sourceCodeText));
		var parser = new KlassParser(new CommonTokenStream(lexer));
		parser.removeErrorListeners();
		parser.addErrorListener(THROWING_ERROR_LISTENER);
		ParseTree parseTree = parser.compilationUnit();

		assertThatThrownBy(() -> ParserBasedTokenCategorizer.findTokenCategoriesFromParser(parseTree))
			.isInstanceOf(RuntimeException.class)
			.hasMessage("Duplicate token: read");
	}

	@ParameterizedTest
	@MethodSource("colorSchemeProvider")
	void colorScheme(String schemeName)
	{
		AnsiColorScheme colorScheme = ColorSchemeProvider.getByName(schemeName);
		Stopwatch lexerStopwatch = Stopwatch.createStarted();
		String sourceCodeText = FileSlurper.slurp("/com/stackoverflow/stackoverflow.klass", this.getClass());
		var sourceName = "example.klass";
		CodePointCharStream charStream = CharStreams.fromString(sourceCodeText, sourceName);
		var lexer = new KlassLexer(charStream);
		lexer.addErrorListener(THROWING_ERROR_LISTENER);
		var tokenStream = new CommonTokenStream(lexer);
		lexerStopwatch.stop();
		Duration elapsedLexer = lexerStopwatch.elapsed();
		LOGGER.info("elapsedLexer = {}", elapsedLexer);

		Stopwatch parserStopwatch = Stopwatch.createStarted();
		var parser = new KlassParser(tokenStream);
		parser.removeErrorListeners();
		parser.addErrorListener(THROWING_ERROR_LISTENER);
		ParseTree parseTree = parser.compilationUnit();
		parserStopwatch.stop();
		Duration elapsedParser = parserStopwatch.elapsed();
		LOGGER.info("elapsedParser = {}", elapsedParser);

		Stopwatch tokenCategorizerStopwatch = Stopwatch.createStarted();
		MapIterable<Token, TokenCategory> tokenCategoriesFromLexer =
			LexerBasedTokenCategorizer.findTokenCategoriesFromLexer(tokenStream);
		MapIterable<Token, TokenCategory> tokenCategoriesFromParser =
			ParserBasedTokenCategorizer.findTokenCategoriesFromParser(parseTree);
		tokenCategorizerStopwatch.stop();
		Duration elapsedTokenCategorizer = tokenCategorizerStopwatch.elapsed();
		LOGGER.info("elapsedTokenCategorizer = {}", elapsedTokenCategorizer);

		Stopwatch rewriteStopwatch = Stopwatch.createStarted();
		var ansiTokenColorizer = new AnsiTokenColorizer(
			colorScheme,
			new TokenCategories(tokenCategoriesFromLexer, tokenCategoriesFromParser)
		);

		Ansi ansi = Ansi.ansi();
		colorScheme.background(ansi);

		tokenStream.getTokens().forEach((token) -> ansiTokenColorizer.colorizeText(ansi, token));
		ansi.reset();

		rewriteStopwatch.stop();
		Duration elapsedRewrite = rewriteStopwatch.elapsed();
		LOGGER.info("elapsedRewrite = {}", elapsedRewrite);

		LOGGER.info("rewriteText =\n{}", ansi);
	}
}
