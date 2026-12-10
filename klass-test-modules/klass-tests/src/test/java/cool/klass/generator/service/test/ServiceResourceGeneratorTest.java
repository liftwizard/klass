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

package cool.klass.generator.service.test;

import java.util.Optional;

import cool.klass.generator.service.ServiceResourceGenerator;
import cool.klass.model.converter.compiler.CompilationResult;
import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.KlassCompiler;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationRenderer;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import cool.klass.model.meta.domain.api.service.ServiceGroup;
import cool.klass.model.meta.domain.api.source.DomainModelWithSourceCode;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
import org.eclipse.collections.api.list.ImmutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

@ExtendWith(LogMarkerTestExtension.class)
class ServiceResourceGeneratorTest
{
	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void stackOverflow()
	{
		String sourceCodeText = FileSlurper.slurp("/com/stackoverflow/stackoverflow.klass", this.getClass());
		this.assertServiceGroupSourceCode(sourceCodeText, "StackOverflow", "com.stackoverflow");
	}

	@Test
	void superclassProjection()
	{
		String sourceCodeText = FileSlurper.slurp(
			"/cool/klass/generator/service/test/ServiceResourceGeneratorTest.superclassProjection.klass",
			this.getClass()
		);
		this.assertServiceGroupSourceCode(
			sourceCodeText,
			"SuperclassProjection",
			"cool.klass.generator.service.test.superclass"
		);
	}

	private void assertServiceGroupSourceCode(String sourceCodeText, String applicationName, String rootPackageName)
	{
		CompilationUnit compilationUnit = CompilationUnit.createFromText(
			0,
			Optional.empty(),
			"example.klass",
			sourceCodeText
		);
		var compiler = new KlassCompiler(compilationUnit);
		CompilationResult compilationResult = compiler.compile();

		if (compilationResult.domainModelWithSourceCode().isEmpty())
		{
			var compilerAnnotationRenderer = new CompilerAnnotationRenderer(
				ColorSchemeProvider.getByName("dark"),
				compilationResult.tokenCategories(),
				false
			);
			String message = compilationResult
				.compilerAnnotations()
				.collect(compilerAnnotationRenderer::render)
				.makeString("\n");
			fail(message);
		}
		else
		{
			DomainModelWithSourceCode domainModel = compilationResult.domainModelWithSourceCode().get();
			assertThat(domainModel).isNotNull();

			var serviceResourceGenerator = new ServiceResourceGenerator(domainModel, applicationName, rootPackageName);

			ImmutableList<ServiceGroup> serviceGroups = domainModel.getServiceGroups();
			for (ServiceGroup serviceGroup : serviceGroups)
			{
				String serviceGroupSourceCode = serviceResourceGenerator.getServiceGroupSourceCode(serviceGroup);
				String resourceName = serviceGroup.getKlass().getName() + "Resource.java";

				this.fileMatchExtension.assertFileContents(resourceName, serviceGroupSourceCode);
			}
		}
	}
}
