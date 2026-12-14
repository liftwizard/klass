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

package cool.klass.model.converter.compiler.parser;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.syntax.highlighter.ansi.TokenCategoryToAnsiColor;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.AnsiColorScheme;
import cool.klass.model.converter.compiler.token.categories.TokenCategory;
import cool.klass.model.converter.compiler.token.categorizing.lexer.LexerBasedTokenCategorizer;
import cool.klass.model.meta.grammar.KlassLexer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.MapIterable;
import org.fusesource.jansi.Ansi;
import org.fusesource.jansi.Ansi.Color;

/**
 * The first syntax error in a source file, laid out like a compiler annotation: a banner with the error code, the message, the source lines with line numbers, an underline beneath the offending token, and the location.
 * The message of the exception is rendered without a color scheme, and {@link #render(AnsiColorScheme)} highlights the source lines as far as the lexer alone can categorize their tokens.
 * Like every compiler annotation, both have escape codes only while ANSI output is enabled.
 */
public final class SyntaxErrorException
	extends ParseCancellationException
{
	public static final String ANNOTATION_CODE = "ERR_SYNTAX";

	private static final long serialVersionUID = 1L;

	@Nonnull
	private final String sourceName;

	@Nonnull
	private final String sourceCodeText;

	private final int line;
	private final int charPositionInLine;

	@Nonnull
	private final String syntaxMessage;

	@Nonnull
	private final transient ImmutableList<ContextLine> contextLines;

	private final int underlineStart;
	private final int underlineLength;

	/**
	 * @param underlineStart the char index in the source code text of the first underlined char, which is only used when underlineLength is positive
	 */
	SyntaxErrorException(
		@Nonnull String sourceName,
		@Nonnull String sourceCodeText,
		int line,
		int charPositionInLine,
		@Nonnull String syntaxMessage,
		@Nonnull ImmutableList<ContextLine> contextLines,
		int underlineStart,
		int underlineLength
	)
	{
		this.sourceName = Objects.requireNonNull(sourceName);
		this.sourceCodeText = Objects.requireNonNull(sourceCodeText);
		this.line = line;
		this.charPositionInLine = charPositionInLine;
		this.syntaxMessage = Objects.requireNonNull(syntaxMessage);
		this.contextLines = Objects.requireNonNull(contextLines);
		this.underlineStart = underlineStart;
		this.underlineLength = underlineLength;
	}

	@Override
	public String getMessage()
	{
		return this.render(null);
	}

	public int getLine()
	{
		return this.line;
	}

	public int getCharPositionInLine()
	{
		return this.charPositionInLine;
	}

	@Nonnull
	public String getSyntaxMessage()
	{
		return this.syntaxMessage;
	}

	/**
	 * {@return the syntax error with colors, and with the tokens of its source lines colored by the color scheme when there is one}
	 */
	@Nonnull
	public String render(@Nullable AnsiColorScheme colorScheme)
	{
		String annotationCodeString = Ansi.ansi().fg(Color.MAGENTA).a(ANNOTATION_CODE).reset().toString();
		String headlineString = Ansi.ansi()
			.fg(Color.RED)
			.a("Error: " + this.syntaxMessage)
			.reset()
			.toString();
		String shortLocation = "%s:%d:%d".formatted(
			this.getFilenameWithoutDirectory(),
			this.line,
			this.charPositionInLine + 1
		);

		var format = """
			════════════════════════════════════════ %s ════════════════════════════════════════
			%s

			At (%s)

			%s%s
			═════════════════════════════════════════════════════════════════════════════════════════════
			""";

		return String.format(
			format,
			annotationCodeString,
			headlineString,
			shortLocation,
			this.getContextString(colorScheme),
			this.getLocationMessage(shortLocation)
		);
	}

	@Nonnull
	private String getFilenameWithoutDirectory()
	{
		return this.sourceName.substring(this.sourceName.lastIndexOf('/') + 1);
	}

	@Nonnull
	private String getLocationMessage(@Nonnull String shortLocation)
	{
		// @formatter:off
		return Ansi.ansi().a("\n")
				.fg(Color.CYAN).a("Location:  ").reset().a(shortLocation).reset().a("\n")
				.fg(Color.CYAN).a("File:      ").reset().a(this.sourceName).reset().a("\n")
				.fg(Color.CYAN).a("Line:      ").reset().a(this.line).reset().a("\n")
				.fg(Color.CYAN).a("Character: ").reset().a(this.charPositionInLine + 1)
				.toString();
		// @formatter:on
	}

	@Nonnull
	private String getContextString(@Nullable AnsiColorScheme colorScheme)
	{
		int lineNumberWidth = this.contextLines.collectInt((each) -> String.valueOf(each.lineNumber()).length()).max();
		Optional<SourceLineColorizer> colorizer = Optional.ofNullable(colorScheme).map(SourceLineColorizer::new);

		Ansi ansi = Ansi.ansi();
		for (ContextLine contextLine : this.contextLines)
		{
			String gutter = ("%" + lineNumberWidth + "s║").formatted(contextLine.lineNumber());
			ansi.fgDefault().a(gutter).a(" ");
			colorizer.ifPresentOrElse(
				(each) -> each.colorizeLine(ansi, contextLine),
				() -> ansi.a(this.sourceCodeText, contextLine.start(), contextLine.end())
			);
			ansi.a("\n");

			if (this.isUnderlined(contextLine))
			{
				String indent = this.sourceCodeText
					.substring(contextLine.start(), this.underlineStart)
					// Keep tabs so the carets line up under source lines indented with tabs.
					.replaceAll("[^\t]", " ");
				String emptyGutter = ("%" + lineNumberWidth + "s║").formatted("");
				ansi.fgDefault()
					.a(emptyGutter)
					.a(" ")
					.fg(Color.RED)
					.a(indent + "^".repeat(this.underlineLength))
					.a("\n");
			}
		}
		return ansi.reset().toString();
	}

	private boolean isUnderlined(@Nonnull ContextLine contextLine)
	{
		return (
			this.underlineLength > 0 &&
			contextLine.start() <= this.underlineStart &&
			this.underlineStart < contextLine.end()
		);
	}

	/**
	 * A source line shown with the syntax error.
	 *
	 * @param start the char index in the source code text of the first char of the line
	 * @param end the char index after the last char of the line, before its line break
	 */
	record ContextLine(int lineNumber, int start, int end)
	{
	}

	/**
	 * Colors source lines by the categories that the lexer alone gives their tokens, since a file with a syntax error has no parse tree to categorize the rest.
	 */
	private final class SourceLineColorizer
	{
		@Nonnull
		private final AnsiColorScheme colorScheme;

		@Nonnull
		private final CommonTokenStream tokenStream;

		@Nonnull
		private final MapIterable<Token, TokenCategory> tokenCategories;

		// Token offsets count code points, and the source code text is indexed by chars
		private final int[] charIndexByCodePoint;

		private SourceLineColorizer(@Nonnull AnsiColorScheme colorScheme)
		{
			this.colorScheme = Objects.requireNonNull(colorScheme);
			var lexer = new KlassLexer(
				CharStreams.fromString(SyntaxErrorException.this.sourceCodeText, SyntaxErrorException.this.sourceName)
			);
			lexer.removeErrorListeners();
			this.tokenStream = new CommonTokenStream(lexer);
			this.tokenStream.fill();
			this.tokenCategories = LexerBasedTokenCategorizer.findTokenCategoriesFromLexer(this.tokenStream);
			this.charIndexByCodePoint = this.getCharIndexByCodePoint();
		}

		private int[] getCharIndexByCodePoint()
		{
			String text = SyntaxErrorException.this.sourceCodeText;
			int codePointCount = text.codePointCount(0, text.length());
			var result = new int[codePointCount + 1];
			var charIndex = 0;
			for (var codePointIndex = 0; codePointIndex < codePointCount; codePointIndex++)
			{
				result[codePointIndex] = charIndex;
				charIndex += Character.charCount(text.codePointAt(charIndex));
			}
			result[codePointCount] = charIndex;
			return result;
		}

		private void colorizeLine(@Nonnull Ansi ansi, @Nonnull ContextLine contextLine)
		{
			String text = SyntaxErrorException.this.sourceCodeText;
			int position = contextLine.start();
			for (Token token : this.tokenStream.getTokens())
			{
				if (token.getType() == Token.EOF)
				{
					break;
				}
				int tokenStart = Math.max(this.charIndexByCodePoint[token.getStartIndex()], position);
				int tokenEnd = Math.min(this.charIndexByCodePoint[token.getStopIndex() + 1], contextLine.end());
				if (tokenStart >= tokenEnd)
				{
					continue;
				}

				// The lexer skips a char it does not recognize, so no token covers it
				ansi.reset().a(text, position, tokenStart);
				TokenCategory tokenCategory = this.tokenCategories.get(token);
				if (tokenCategory != null)
				{
					TokenCategoryToAnsiColor.applyColor(tokenCategory, ansi, this.colorScheme);
				}
				ansi.a(text, tokenStart, tokenEnd);
				position = tokenEnd;
			}
			ansi.reset().a(text, position, contextLine.end());
		}
	}
}
