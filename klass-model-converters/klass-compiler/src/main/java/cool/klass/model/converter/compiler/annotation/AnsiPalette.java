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

package cool.klass.model.converter.compiler.annotation;

import javax.annotation.Nonnull;

import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * The colors a terminal gives to text that names no color and to the sixteen named ANSI colors.
 * A terminal chooses these itself, so an image of terminal output has to choose them too.
 *
 * @param background the color behind the text, as a hex color like {@code #0d1117}
 * @param foreground the color of text that names no color
 * @param namedColors the eight normal colors followed by the eight bright colors, in ANSI order
 */
public record AnsiPalette(
	@Nonnull String background,
	@Nonnull String foreground,
	@Nonnull ImmutableList<String> namedColors
)
{
	/**
	 * The default colors of xterm.
	 */
	public static final AnsiPalette XTERM = new AnsiPalette(
		"#000000",
		"#e5e5e5",
		Lists.immutable.with(
			"#000000",
			"#cd0000",
			"#00cd00",
			"#cdcd00",
			"#0000ee",
			"#cd00cd",
			"#00cdcd",
			"#e5e5e5",
			"#7f7f7f",
			"#ff0000",
			"#00ff00",
			"#ffff00",
			"#5c5cff",
			"#ff00ff",
			"#00ffff",
			"#ffffff"
		)
	);

	/**
	 * The terminal colors of GitHub's dark theme, which stay readable on both light and dark pages because the background is opaque.
	 */
	public static final AnsiPalette GITHUB_DARK = new AnsiPalette(
		"#0d1117",
		"#e6edf3",
		Lists.immutable.with(
			"#484f58",
			"#ff7b72",
			"#3fb950",
			"#d29922",
			"#58a6ff",
			"#bc8cff",
			"#39c5cf",
			"#b1bac4",
			"#6e7681",
			"#ffa198",
			"#56d364",
			"#e3b341",
			"#79c0ff",
			"#d2a8ff",
			"#56d4dd",
			"#ffffff"
		)
	);

	private static final int[] CUBE_LEVELS =
	{
		0,
		95,
		135,
		175,
		215,
		255,
	};

	public AnsiPalette
	{
		if (namedColors.size() != 16)
		{
			throw new IllegalArgumentException("Expected 16 named colors but got " + namedColors.size());
		}
	}

	/**
	 * {@return the hex color of an index into the 256-color palette, whose colors above the sixteen named ones are the same in every terminal}
	 */
	@Nonnull
	public String indexedColor(int index)
	{
		if (index < 0 || index > 255)
		{
			throw new IllegalArgumentException("Expected a color index from 0 to 255 but got " + index);
		}
		if (index < 16)
		{
			return this.namedColors.get(index);
		}
		if (index < 232)
		{
			int cubeIndex = index - 16;
			return AnsiPalette.rgb(
				CUBE_LEVELS[cubeIndex / 36],
				CUBE_LEVELS[(cubeIndex / 6) % 6],
				CUBE_LEVELS[cubeIndex % 6]
			);
		}
		int gray = 8 + 10 * (index - 232);
		return AnsiPalette.rgb(gray, gray, gray);
	}

	@Nonnull
	public static String rgb(int red, int green, int blue)
	{
		return "#%02x%02x%02x".formatted(red, green, blue);
	}
}
