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

import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.AnsiColorScheme;
import cool.klass.model.converter.compiler.token.categories.TokenCategories;

/**
 * Renders compiler annotations as SVG images of the text that {@link CompilerAnnotationRenderer} prints to a terminal.
 * Sites that show files without interpreting ANSI escape codes, like GitHub, show the image with its colors and alignment.
 */
public final class CompilerAnnotationSvgRenderer
{
	@Nonnull
	private final CompilerAnnotationRenderer textRenderer;

	@Nonnull
	private final AnsiSvgWriter svgWriter;

	public CompilerAnnotationSvgRenderer(
		@Nonnull AnsiColorScheme colorScheme,
		@Nonnull TokenCategories tokenCategories,
		@Nonnull AnsiPalette palette
	)
	{
		this.textRenderer = new CompilerAnnotationRenderer(colorScheme, tokenCategories, false);
		this.svgWriter = new AnsiSvgWriter(palette);
	}

	@Nonnull
	public String render(@Nonnull CompilerAnnotation annotation)
	{
		String title = "%s %s at %s:%d:%d".formatted(
			annotation.isError() ? "Error" : "Warning",
			annotation.getAnnotationCode(),
			annotation.getCompilationUnit().getFilenameWithoutDirectory(),
			annotation.getLine(),
			annotation.getCharPositionInLine() + 1
		);
		return this.svgWriter.write(title, annotation.getMessage(), this.textRenderer.render(annotation));
	}
}
