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

package cool.klass.model.converter.compiler.syntax;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import cool.klass.model.converter.compiler.CompilationResult;
import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.KlassCompiler;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotation;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationRenderer;
import cool.klass.model.converter.compiler.parser.SyntaxError;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.AnsiColorScheme;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Compiles every .klass file on the classpath in this test's package, each of which has a syntax error, and matches the rendered compiler annotation against a recorded .log file with the same name.
 */
@ExtendWith(LogMarkerTestExtension.class)
class SyntaxErrorTest
{
	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void syntaxErrors()
		throws IOException, URISyntaxException
	{
		AnsiColorScheme colorScheme = ColorSchemeProvider.getByName("dark");
		ImmutableList<String> sourceNames = this.getSourceNames();
		assertThat(sourceNames).isNotEmpty();

		for (String sourceName : sourceNames)
		{
			String sourceCodeText = FileSlurper.slurp(sourceName, this.getClass());
			MutableList<SyntaxError> syntaxErrors = Lists.mutable.empty();
			CompilationUnit compilationUnit = CompilationUnit.createFromText(
				0,
				Optional.empty(),
				sourceName,
				sourceCodeText,
				syntaxErrors::add
			);
			CompilationResult compilationResult = new KlassCompiler(
				compilationUnit,
				syntaxErrors.toImmutable()
			).compile();
			assertThat(compilationResult.domainModelWithSourceCode()).as(sourceName).isEmpty();
			assertThat(compilationResult.compilerAnnotations()).as(sourceName).hasSize(1);
			CompilerAnnotation compilerAnnotation = compilationResult.compilerAnnotations().getOnly();
			var renderer = new CompilerAnnotationRenderer(colorScheme, compilationResult.tokenCategories(), false);

			String expectedFileName = sourceName.replace(".klass", ".log");
			this.fileMatchExtension.assertFileContents(expectedFileName, renderer.render(compilerAnnotation));
		}
	}

	private ImmutableList<String> getSourceNames()
		throws IOException, URISyntaxException
	{
		URL packageUrl = Objects.requireNonNull(this.getClass().getResource(""));
		try (Stream<Path> paths = Files.list(Path.of(packageUrl.toURI())))
		{
			return Lists.immutable
				.fromStream(paths.map((path) -> path.getFileName().toString()))
				.selectWith(String::endsWith, ".klass")
				.toImmutableSortedList();
		}
	}
}
