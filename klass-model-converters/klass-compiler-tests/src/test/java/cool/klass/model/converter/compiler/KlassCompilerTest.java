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

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotation;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationRenderer;
import cool.klass.model.converter.compiler.parser.SyntaxError;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.AnsiColorScheme;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(LogMarkerTestExtension.class)
class KlassCompilerTest
{
	@Test
	void stackOverflow()
	{
		this.assertNoCompilerErrors("/com/stackoverflow/stackoverflow.klass");
	}

	@Test
	void factorioPrints()
	{
		this.assertNoCompilerErrors("factorio-prints.klass");
	}

	@Test
	void emoji()
	{
		this.assertNoCompilerErrors("emoji.klass");
	}

	@Test
	void projectionOnInterface()
	{
		this.assertNoCompilerErrors("projectionOnInterface.klass");
	}

	@Test
	void coverageExample()
	{
		this.assertNoCompilerErrors("/cool/klass/xample/coverage/coverage-example.klass");
	}

	private void assertNoCompilerErrors(@Nonnull String sourceCodeName)
	{
		String sourceCodeText = FileSlurper.slurp(sourceCodeName, this.getClass());
		MutableList<SyntaxError> syntaxErrors = Lists.mutable.empty();
		CompilationUnit compilationUnit = CompilationUnit.createFromText(
			0,
			Optional.empty(),
			sourceCodeName,
			sourceCodeText,
			syntaxErrors::add
		);
		AnsiColorScheme colorScheme = ColorSchemeProvider.getByName("dark");
		var compiler = new KlassCompiler(compilationUnit, syntaxErrors.toImmutable());
		CompilationResult compilationResult = compiler.compile();
		ImmutableList<CompilerAnnotation> compilerAnnotations = compilationResult
			.compilerAnnotations()
			.select(CompilerAnnotation::isError);

		var compilerAnnotationRenderer = new CompilerAnnotationRenderer(
			colorScheme,
			compilationResult.tokenCategories(),
			false
		);
		String message = compilerAnnotations.collect(compilerAnnotationRenderer::render).makeString("\n");
		assertThat(compilerAnnotations).as(message).isEqualTo(Lists.immutable.empty());

		assertThat(compilationResult.domainModelWithSourceCode()).isPresent();
	}
}
