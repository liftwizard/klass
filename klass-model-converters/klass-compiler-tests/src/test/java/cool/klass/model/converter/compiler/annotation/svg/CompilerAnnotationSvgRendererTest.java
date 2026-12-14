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

package cool.klass.model.converter.compiler.annotation.svg;

import java.util.Optional;

import cool.klass.model.converter.compiler.CompilationResult;
import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.KlassCompiler;
import cool.klass.model.converter.compiler.annotation.AnsiPalette;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotation;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationSvgRenderer;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;

class CompilerAnnotationSvgRendererTest
{
	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void error()
	{
		this.assertSvgs(
			"""
				package dummy

				class Example
				{
					key: String key;
					name: String maximumLength(10);
					name: String maximumLength(20);
				}
				""",
			Lists.immutable.with(
				"CompilerAnnotationSvgRendererTest-6-ERR_DUP_PRP.svg",
				"CompilerAnnotationSvgRendererTest-7-ERR_DUP_PRP.svg"
			)
		);
	}

	@Test
	void warning()
	{
		this.assertSvgs(
			"""
				package dummy

				class Example
				{
				    key: String key;
				    isEnabled: Boolean;
				}
				""",
			Lists.immutable.with("CompilerAnnotationSvgRendererTest-6-WRN_BOL_PFX.svg")
		);
	}

	@Test
	void macro()
	{
		this.assertSvgs(
			"""
				package dummy

				class Example
				    systemTemporal
				    versioned
				    audited
				{
				    key: String key;
				}
				""",
			Lists.immutable.with(
				"CompilerAnnotationSvgRendererTest-6-ERR_ADT_MOD.svg",
				"CompilerAnnotationSvgRendererTest-5_3-ERR_ADT_MOD.svg"
			)
		);
	}

	private void assertSvgs(String sourceCodeText, ImmutableList<String> expectedFileNames)
	{
		CompilationUnit compilationUnit = CompilationUnit.createFromText(
			0,
			Optional.empty(),
			"Example.klass",
			sourceCodeText
		);
		CompilationResult compilationResult = new KlassCompiler(compilationUnit).compile();
		var renderer = new CompilerAnnotationSvgRenderer(
			ColorSchemeProvider.getByName("dark"),
			compilationResult.tokenCategories(),
			AnsiPalette.GITHUB_DARK
		);

		MutableList<String> fileNames = Lists.mutable.empty();
		for (CompilerAnnotation compilerAnnotation : compilationResult.compilerAnnotations())
		{
			String fileName = "%s-%s-%s.svg".formatted(
				this.getClass().getSimpleName(),
				compilerAnnotation.getLines().toReversed().makeString("_"),
				compilerAnnotation.getAnnotationCode()
			);
			fileNames.add(fileName);
			this.fileMatchExtension.assertFileContents(fileName, renderer.render(compilerAnnotation));
		}

		assertThat(fileNames).isEqualTo(expectedFileNames);
	}
}
