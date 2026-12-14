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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Draws text that carries ANSI escape codes as an SVG image of a terminal showing it.
 * Each run of text is placed by its column on a fixed character grid and stretched to its width on that grid, so the image stays aligned whichever monospace font the viewer has.
 * A run of carets also draws a wavy underline beneath the same columns of the row above it.
 */
final class AnsiSvgWriter
{
	private static final String FONT_FAMILY = "ui-monospace, SFMono-Regular, Menlo, Consolas, monospace";

	// The grid is in whole numbers: a 10 unit font is 6 units wide in every common monospace font.
	private static final int FONT_SIZE = 10;
	private static final int COLUMN_WIDTH = 6;
	private static final int ROW_HEIGHT = 14;
	private static final int BASELINE = 10;
	private static final int PADDING = 8;
	// Pixels per ten units, so the font is 13 pixels high at the image's natural size.
	private static final int SCALE_TENTHS = 13;

	private static final int TAB_WIDTH = 4;
	private static final int WRAP_COLUMNS = 100;
	private static final int GUTTER = '║';
	private static final int CARET = '^';

	@Nonnull
	private final AnsiPalette palette;

	AnsiSvgWriter(@Nonnull AnsiPalette palette)
	{
		this.palette = palette;
	}

	@Nonnull
	String write(@Nonnull String title, @Nonnull String description, @Nonnull String ansiText)
	{
		List<List<Cell>> rows = AnsiSvgWriter.wrap(this.parse(ansiText));
		int columns = rows.stream().mapToInt(List::size).max().orElse(0);
		int width = columns * COLUMN_WIDTH + 2 * PADDING;
		int height = rows.size() * ROW_HEIGHT + 2 * PADDING;

		var svg = new StringBuilder();
		svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" width=\"")
			.append(AnsiSvgWriter.scale(width))
			.append("\" height=\"")
			.append(AnsiSvgWriter.scale(height))
			.append("\" viewBox=\"0 0 ")
			.append(width)
			.append(' ')
			.append(height)
			.append("\" font-family=\"")
			.append(FONT_FAMILY)
			.append("\" font-size=\"")
			.append(FONT_SIZE)
			.append("\" fill=\"")
			.append(this.palette.foreground())
			.append("\" xml:space=\"preserve\">\n");
		svg.append("<title>").append(AnsiSvgWriter.escape(title)).append("</title>\n");
		svg.append("<desc>").append(AnsiSvgWriter.escape(description)).append("</desc>\n");
		svg.append("<rect width=\"")
			.append(width)
			.append("\" height=\"")
			.append(height)
			.append("\" fill=\"")
			.append(this.palette.background())
			.append("\"/>\n");

		for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++)
		{
			List<Cell> row = rows.get(rowIndex);
			int top = PADDING + rowIndex * ROW_HEIGHT;
			AnsiSvgWriter.appendBackgrounds(svg, row, top);
			this.appendText(svg, row, top);
		}

		svg.append("</svg>\n");
		return svg.toString();
	}

	private static void appendBackgrounds(@Nonnull StringBuilder svg, @Nonnull List<Cell> row, int top)
	{
		int start = 0;
		while (start < row.size())
		{
			String background = row.get(start).style().background();
			int end = start + 1;
			while (end < row.size() && Objects.equals(row.get(end).style().background(), background))
			{
				end++;
			}
			if (background != null)
			{
				svg.append("<rect x=\"")
					.append(AnsiSvgWriter.x(start))
					.append("\" y=\"")
					.append(top)
					.append("\" width=\"")
					.append((end - start) * COLUMN_WIDTH)
					.append("\" height=\"")
					.append(ROW_HEIGHT)
					.append("\" fill=\"")
					.append(background)
					.append("\"/>\n");
			}
			start = end;
		}
	}

	private void appendText(@Nonnull StringBuilder svg, @Nonnull List<Cell> row, int top)
	{
		var text = new StringBuilder();
		var underlines = new StringBuilder();

		int start = 0;
		while (start < row.size())
		{
			if (row.get(start).isSpace())
			{
				start++;
				continue;
			}

			int end = AnsiSvgWriter.endOfRun(row, start);
			Style style = row.get(start).style();
			var content = new StringBuilder();
			boolean carets = true;
			for (Cell cell : row.subList(start, end))
			{
				content.appendCodePoint(cell.codePoint());
				carets &= cell.codePoint() == CARET;
			}

			text.append("<tspan x=\"").append(AnsiSvgWriter.x(start)).append('"');
			if (end - start > 1)
			{
				text.append(" textLength=\"")
					.append((end - start) * COLUMN_WIDTH)
					.append('"');
			}
			if (style.foreground() != null)
			{
				text.append(" fill=\"").append(style.foreground()).append('"');
			}
			if (style.bold())
			{
				text.append(" font-weight=\"bold\"");
			}
			if (style.italic())
			{
				text.append(" font-style=\"italic\"");
			}
			if (style.underline())
			{
				text.append(" text-decoration=\"underline\"");
			}
			text.append('>').append(AnsiSvgWriter.escape(content.toString())).append("</tspan>");

			if (carets)
			{
				String color = style.foreground() == null ? this.palette.foreground() : style.foreground();
				// The wave sits under the descenders of the row above, one crest per character.
				underlines
					.append("<path d=\"M")
					.append(AnsiSvgWriter.x(start))
					.append(' ')
					.append(top - ROW_HEIGHT + BASELINE + 3)
					.append("q1.5 2 3 0")
					.append("t3 0".repeat(2 * (end - start) - 1))
					.append("\" fill=\"none\" stroke=\"")
					.append(color)
					.append("\" stroke-width=\"0.8\"/>\n");
			}
			start = end;
		}

		if (!text.isEmpty())
		{
			svg.append("<text y=\"")
				.append(top + BASELINE)
				.append("\">")
				.append(text)
				.append("</text>\n");
		}
		svg.append(underlines);
	}

	/**
	 * {@return the end of the run of text starting at a cell: the cells that share its style, up to the first gap wider than one space}
	 */
	private static int endOfRun(@Nonnull List<Cell> row, int start)
	{
		Style style = row.get(start).style();
		int end = start + 1;
		while (end < row.size() && row.get(end).style().sameText(style))
		{
			if (row.get(end).isSpace())
			{
				boolean wordFollows =
					end + 1 < row.size() &&
					!row.get(end + 1).isSpace() &&
					row
						.get(end + 1)
						.style()
						.sameText(style);
				if (!wordFollows)
				{
					break;
				}
			}
			end++;
		}
		return end;
	}

	private static int x(int column)
	{
		return PADDING + column * COLUMN_WIDTH;
	}

	@Nonnull
	private static String scale(int units)
	{
		int tenths = units * SCALE_TENTHS;
		return tenths % 10 == 0 ? String.valueOf(tenths / 10) : tenths / 10 + "." + (tenths % 10);
	}

	@Nonnull
	private static String escape(@Nonnull String text)
	{
		var escaped = new StringBuilder();
		text.codePoints().forEach((codePoint) ->
		{
			switch (codePoint)
			{
				case '&' -> escaped.append("&amp;");
				case '<' -> escaped.append("&lt;");
				case '>' -> escaped.append("&gt;");
				case '"' -> escaped.append("&quot;");
				default -> escaped.appendCodePoint(AnsiSvgWriter.isXmlCharacter(codePoint) ? codePoint : '�');
			}
		});
		return escaped.toString();
	}

	private static boolean isXmlCharacter(int codePoint)
	{
		return (
			codePoint == '\t' ||
			codePoint == '\n' ||
			(codePoint >= 0x20 && codePoint <= 0xD7FF) ||
			(codePoint >= 0xE000 && codePoint <= 0xFFFD) ||
			codePoint >= 0x10000
		);
	}

	/**
	 * Wraps rows wider than the terminal at a word boundary, as a terminal would.
	 * Source lines, which have a line number gutter, stay whole so the carets under them still line up.
	 */
	@Nonnull
	private static List<List<Cell>> wrap(@Nonnull List<List<Cell>> rows)
	{
		List<List<Cell>> wrapped = new ArrayList<>();
		for (List<Cell> row : rows)
		{
			List<Cell> rest = row;
			boolean sourceLine = row.stream().anyMatch((cell) -> cell.codePoint() == GUTTER);
			while (rest.size() > WRAP_COLUMNS && !sourceLine)
			{
				int space = WRAP_COLUMNS;
				while (space > 0 && !rest.get(space).isSpace())
				{
					space--;
				}
				if (space == 0)
				{
					wrapped.add(rest.subList(0, WRAP_COLUMNS));
					rest = rest.subList(WRAP_COLUMNS, rest.size());
				}
				else
				{
					wrapped.add(rest.subList(0, space));
					rest = rest.subList(space + 1, rest.size());
				}
			}
			wrapped.add(rest);
		}
		return wrapped;
	}

	@Nonnull
	private List<List<Cell>> parse(@Nonnull String ansiText)
	{
		List<List<Cell>> rows = new ArrayList<>();
		List<Cell> row = new ArrayList<>();
		Style style = Style.PLAIN;

		int index = 0;
		while (index < ansiText.length())
		{
			int codePoint = ansiText.codePointAt(index);
			index += Character.charCount(codePoint);

			if (codePoint == '\u001B' && index < ansiText.length() && ansiText.charAt(index) == '[')
			{
				int end = index + 1;
				while (end < ansiText.length() && (ansiText.charAt(end) < '@' || ansiText.charAt(end) > '~'))
				{
					end++;
				}
				if (end < ansiText.length() && ansiText.charAt(end) == 'm')
				{
					style = this.selectGraphicRendition(style, ansiText.substring(index + 1, end));
				}
				index = Math.min(end + 1, ansiText.length());
			}
			else if (codePoint == '\n')
			{
				rows.add(AnsiSvgWriter.withoutTrailingSpaces(row));
				row = new ArrayList<>();
			}
			else if (codePoint == '\t')
			{
				// A fixed width, not a tab stop, so the indentation does not depend on the width of the line number gutter.
				for (int i = 0; i < TAB_WIDTH; i++)
				{
					row.add(new Cell(' ', style));
				}
			}
			else if (codePoint != '\r')
			{
				row.add(new Cell(codePoint, style));
			}
		}
		if (!row.isEmpty())
		{
			rows.add(AnsiSvgWriter.withoutTrailingSpaces(row));
		}
		return rows;
	}

	@Nonnull
	private static List<Cell> withoutTrailingSpaces(@Nonnull List<Cell> row)
	{
		int end = row.size();
		while (
			end > 0 &&
			row.get(end - 1).isSpace() &&
			row
				.get(end - 1)
				.style()
				.background() == null
		)
		{
			end--;
		}
		return row.subList(0, end);
	}

	@Nonnull
	private Style selectGraphicRendition(@Nonnull Style style, @Nonnull String parameters)
	{
		String[] strings = parameters.isEmpty() ?
			new String[]
			{
				"0",
			} :
			parameters.split(";", -1);
		int[] codes = new int[strings.length];
		for (int i = 0; i < strings.length; i++)
		{
			codes[i] = strings[i].isEmpty() ? 0 : Integer.parseInt(strings[i]);
		}

		Style result = style;
		for (int i = 0; i < codes.length; i++)
		{
			int code = codes[i];
			if (code == 38 || code == 48)
			{
				boolean indexed = i + 2 < codes.length && codes[i + 1] == 5;
				boolean trueColor = i + 4 < codes.length && codes[i + 1] == 2;
				if (!indexed && !trueColor)
				{
					throw new IllegalArgumentException("Unsupported color escape code: " + parameters);
				}
				String color = indexed ?
					this.palette.indexedColor(codes[i + 2]) :
					AnsiPalette.rgb(codes[i + 2], codes[i + 3], codes[i + 4]);
				result = code == 38 ? result.withForeground(color) : result.withBackground(color);
				i += indexed ? 2 : 4;
			}
			else
			{
				result = this.selectGraphicRendition(result, code);
			}
		}
		return result;
	}

	@Nonnull
	private Style selectGraphicRendition(@Nonnull Style style, int code)
	{
		if (code >= 30 && code <= 37)
		{
			return style.withForeground(this.palette.indexedColor(code - 30));
		}
		if (code >= 40 && code <= 47)
		{
			return style.withBackground(this.palette.indexedColor(code - 40));
		}
		if (code >= 90 && code <= 97)
		{
			return style.withForeground(this.palette.indexedColor(code - 90 + 8));
		}
		if (code >= 100 && code <= 107)
		{
			return style.withBackground(this.palette.indexedColor(code - 100 + 8));
		}
		return switch (code)
		{
			case 0 -> Style.PLAIN;
			case 1 -> new Style(style.foreground(), style.background(), true, style.italic(), style.underline());
			case 3 -> new Style(style.foreground(), style.background(), style.bold(), true, style.underline());
			case 4 -> new Style(style.foreground(), style.background(), style.bold(), style.italic(), true);
			case 22 -> new Style(style.foreground(), style.background(), false, style.italic(), style.underline());
			case 23 -> new Style(style.foreground(), style.background(), style.bold(), false, style.underline());
			case 24 -> new Style(style.foreground(), style.background(), style.bold(), style.italic(), false);
			case 39 -> style.withForeground(null);
			case 49 -> style.withBackground(null);
			default -> throw new IllegalArgumentException("Unsupported escape code: " + code);
		};
	}

	private record Cell(int codePoint, @Nonnull Style style)
	{
		boolean isSpace()
		{
			return this.codePoint == ' ';
		}
	}

	private record Style(
		@Nullable String foreground,
		@Nullable String background,
		boolean bold,
		boolean italic,
		boolean underline
	)
	{
		private static final Style PLAIN = new Style(null, null, false, false, false);

		@Nonnull
		Style withForeground(@Nullable String color)
		{
			return new Style(color, this.background, this.bold, this.italic, this.underline);
		}

		@Nonnull
		Style withBackground(@Nullable String color)
		{
			return new Style(this.foreground, color, this.bold, this.italic, this.underline);
		}

		boolean sameText(@Nonnull Style other)
		{
			return this.withBackground(null).equals(other.withBackground(null));
		}
	}
}
