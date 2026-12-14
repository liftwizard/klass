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

import org.antlr.v4.runtime.CommonToken;
import org.antlr.v4.runtime.Token;
import org.fusesource.jansi.Ansi;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ThrowingErrorListenerTest
{
	private static final String SOURCE_CODE_TEXT = "first\r\nsecond\nthird\n";

	private boolean ansiEnabled;

	@BeforeEach
	void disableAnsi()
	{
		this.ansiEnabled = Ansi.isEnabled();
		Ansi.setEnabled(false);
	}

	@AfterEach
	void restoreAnsi()
	{
		Ansi.setEnabled(this.ansiEnabled);
	}

	@Test
	void syntaxErrorOnFirstLine()
	{
		var listener = new ThrowingErrorListener("dir/example.klass", SOURCE_CODE_TEXT);

		assertThatThrownBy(() -> listener.syntaxError(null, null, 1, 2, "bad token", null))
			.isInstanceOf(SyntaxErrorException.class)
			.hasMessage(
				"""
					════════════════════════════════════════ ERR_SYNTAX ════════════════════════════════════════
					Error: bad token

					At (example.klass:1:3)

					1║ first
					 ║   ^

					Location:  example.klass:1:3
					File:      dir/example.klass
					Line:      1
					Character: 3
					═════════════════════════════════════════════════════════════════════════════════════════════
					"""
			);
	}

	@Test
	void syntaxErrorOnLaterLineIncludesPreviousLine()
	{
		var listener = new ThrowingErrorListener("dir/example.klass", SOURCE_CODE_TEXT);

		assertThatThrownBy(() -> listener.syntaxError(null, null, 3, 0, "bad token", null))
			.isInstanceOf(SyntaxErrorException.class)
			.hasMessageContaining("\n2║ second\n3║ third\n ║ ^\n\nLocation:  example.klass:3:1\n");
	}

	@Test
	void syntaxErrorAtEndOfFileAfterTrailingNewline()
	{
		var listener = new ThrowingErrorListener("dir/example.klass", SOURCE_CODE_TEXT);

		assertThatThrownBy(() -> listener.syntaxError(null, null, 4, 0, "bad token", null))
			.isInstanceOf(SyntaxErrorException.class)
			.hasMessageContaining("\n\n3║ third\n\nLocation:  example.klass:4:1\n");
	}

	@Test
	void syntaxErrorTreatsOnlyLineFeedsAsLineBreaksLikeAntlr()
	{
		var listener = new ThrowingErrorListener("dir/example.klass", "a\rb\nc\n");

		assertThatThrownBy(() -> listener.syntaxError(null, null, 2, 0, "bad token", null))
			.isInstanceOf(SyntaxErrorException.class)
			.hasMessageContaining("\n1║ a\rb\n2║ c\n ║ ^\n\nLocation:  example.klass:2:1\n");
	}

	@Test
	void syntaxErrorFindsLineFromOffendingTokenCodePointOffset()
	{
		var sourceCodeText = "😀\nsecond\nthird\n";
		var listener = new ThrowingErrorListener("dir/example.klass", sourceCodeText);
		// The emoji is one code point but two chars, so "third" starts at code point 9 and char 10
		Token offendingToken = new CommonToken(1, "third");
		((CommonToken) offendingToken).setStartIndex(9);

		assertThatThrownBy(() -> listener.syntaxError(null, offendingToken, 3, 0, "bad token", null))
			.isInstanceOf(SyntaxErrorException.class)
			.hasMessageContaining("\n2║ second\n3║ third\n ║ ^^^^^\n\nLocation:  example.klass:3:1\n");
	}

	@Test
	void syntaxErrorAtEndOfFileAfterBlankLinesShowsLastLineWithCode()
	{
		var listener = new ThrowingErrorListener("dir/example.klass", "first\nsecond\r\n\n  \r\n\n");

		assertThatThrownBy(() -> listener.syntaxError(null, null, 6, 0, "bad token", null))
			.isInstanceOf(SyntaxErrorException.class)
			.hasMessageContaining("\n\n2║ second\n\nLocation:  example.klass:6:1\n");
	}
}
