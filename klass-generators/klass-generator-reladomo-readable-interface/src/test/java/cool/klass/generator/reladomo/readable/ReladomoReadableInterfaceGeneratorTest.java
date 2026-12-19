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

package cool.klass.generator.reladomo.readable;

import java.util.Optional;

import cool.klass.model.converter.compiler.CompilationResult;
import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.KlassCompiler;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotation;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationRenderer;
import cool.klass.model.converter.compiler.parser.SyntaxError;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.source.DomainModelWithSourceCode;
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
import static org.assertj.core.api.Assertions.fail;

@ExtendWith(LogMarkerTestExtension.class)
class ReladomoReadableInterfaceGeneratorTest
{
	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void smokeTest()
	{
		String klassSourceCodeName = this.getClass().getSimpleName() + ".smokeTest.klass";

		String klassSourceCode = FileSlurper.slurp(klassSourceCodeName, this.getClass());

		MutableList<SyntaxError> syntaxErrors = Lists.mutable.empty();
		CompilationUnit compilationUnit = CompilationUnit.createFromText(
			0,
			Optional.empty(),
			"example.klass",
			klassSourceCode,
			syntaxErrors::add
		);
		var compiler = new KlassCompiler(compilationUnit, syntaxErrors.toImmutable());
		CompilationResult compilationResult = compiler.compile();

		if (compilationResult.domainModelWithSourceCode().isEmpty())
		{
			ImmutableList<CompilerAnnotation> compilerAnnotations = compilationResult.compilerAnnotations();
			var compilerAnnotationRenderer = new CompilerAnnotationRenderer(
				ColorSchemeProvider.getByName("dark"),
				compilationResult.tokenCategories(),
				false
			);
			String message = compilerAnnotations.collect(compilerAnnotationRenderer::render).makeString("\n");
			fail(message);
		}
		else
		{
			DomainModelWithSourceCode domainModel = compilationResult.domainModelWithSourceCode().get();
			assertThat(domainModel).isNotNull();

			var generator = new ReladomoReadableInterfaceGenerator(domainModel);

			Klass klass = domainModel.getClassByName("ClassWithDerivedProperty");
			String javaSourceCode = generator.getSourceCode(klass);

			String resourceClassPathLocation = this.getClass().getSimpleName() + ".smokeTest.java";
			this.fileMatchExtension.assertFileContents(resourceClassPathLocation, javaSourceCode);
		}
	}
}
