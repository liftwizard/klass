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

import cool.klass.model.converter.compiler.parser.SyntaxErrorException.ContextLine;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class ThrowingErrorListener
	extends BaseErrorListener
{
	private final String sourceName;
	private final String sourceCodeText;

	public ThrowingErrorListener(String sourceName, String sourceCodeText)
	{
		this.sourceName = Objects.requireNonNull(sourceName);
		this.sourceCodeText = Objects.requireNonNull(sourceCodeText);
	}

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
		int offendingLineStart = this.getOffendingLineStart(offendingSymbol, line);
		int offendingLineEnd = this.getLineEnd(offendingLineStart);
		if (this.sourceCodeText.substring(offendingLineStart, offendingLineEnd).isBlank())
		{
			// Errors at the end of the file land on the blank line after the last line of code
			throw new SyntaxErrorException(
				this.sourceName,
				this.sourceCodeText,
				line,
				charPositionInLine,
				msg,
				Lists.immutable.with(this.getLastLineWithCode(offendingLineStart, line)),
				0,
				0
			);
		}

		var offendingLine = new ContextLine(line, offendingLineStart, offendingLineEnd);
		ImmutableList<ContextLine> contextLines =
			offendingLineStart == 0 ?
				Lists.immutable.with(offendingLine) :
				Lists.immutable.with(this.getLine(line - 1, this.getLineStart(offendingLineStart - 1)), offendingLine);

		int underlineStart = Math.min(
			this.sourceCodeText.offsetByCodePoints(
				offendingLineStart,
				Math.min(charPositionInLine, this.sourceCodeText.codePointCount(offendingLineStart, offendingLineEnd))
			),
			offendingLineEnd
		);
		int underlineLength = Math.min(
			ThrowingErrorListener.getOffendingLength(offendingSymbol),
			offendingLineEnd - underlineStart
		);
		throw new SyntaxErrorException(
			this.sourceName,
			this.sourceCodeText,
			line,
			charPositionInLine,
			msg,
			contextLines,
			underlineStart,
			underlineLength
		);
	}

	private static int getOffendingLength(Object offendingSymbol)
	{
		if (!(offendingSymbol instanceof Token token))
		{
			// Lexer errors have no offending token, and report the char that no token can start with
			return 1;
		}
		if (token.getType() == Token.EOF || token.getText() == null)
		{
			return 0;
		}
		return token.getText().length();
	}

	private ContextLine getLine(int lineNumber, int lineStart)
	{
		return new ContextLine(lineNumber, lineStart, this.getLineEnd(lineStart));
	}

	private ContextLine getLastLineWithCode(int blankLineStart, int blankLineNumber)
	{
		int lineStart = blankLineStart;
		int lineNumber = blankLineNumber;
		while (lineStart > 0)
		{
			lineStart = this.getLineStart(lineStart - 1);
			lineNumber--;
			ContextLine contextLine = this.getLine(lineNumber, lineStart);
			if (!this.sourceCodeText.substring(contextLine.start(), contextLine.end()).isBlank())
			{
				return contextLine;
			}
		}
		return new ContextLine(blankLineNumber, blankLineStart, blankLineStart);
	}

	private int getOffendingLineStart(Object offendingSymbol, int line)
	{
		// Tokens conjured during error recovery have no offset
		if (offendingSymbol instanceof Token token && token.getStartIndex() >= 0)
		{
			return this.getLineStartFromToken(token);
		}
		return this.getLineStartFromLineNumber(line);
	}

	private int getLineStartFromToken(Token token)
	{
		// Parser errors carry the offending token, whose start index counts code points rather than chars
		int charIndex = this.sourceCodeText.offsetByCodePoints(0, token.getStartIndex());
		return this.getLineStart(charIndex);
	}

	private int getLineStartFromLineNumber(int line)
	{
		// Lexer errors have no offending token, so count line feeds like ANTLR does
		var lineStart = 0;
		for (var i = 1; i < line; i++)
		{
			int lineFeedIndex = this.sourceCodeText.indexOf('\n', lineStart);
			if (lineFeedIndex == -1)
			{
				return this.sourceCodeText.length();
			}
			lineStart = lineFeedIndex + 1;
		}
		return lineStart;
	}

	private int getLineStart(int charIndex)
	{
		return this.sourceCodeText.lastIndexOf('\n', charIndex - 1) + 1;
	}

	private int getLineEnd(int lineStart)
	{
		int lineFeedIndex = this.sourceCodeText.indexOf('\n', lineStart);
		int lineEnd = lineFeedIndex == -1 ? this.sourceCodeText.length() : lineFeedIndex;
		if (lineEnd > lineStart && this.sourceCodeText.charAt(lineEnd - 1) == '\r')
		{
			return lineEnd - 1;
		}
		return lineEnd;
	}
}
