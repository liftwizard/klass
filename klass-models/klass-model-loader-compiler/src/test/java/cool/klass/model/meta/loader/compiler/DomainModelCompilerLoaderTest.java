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

package cool.klass.model.meta.loader.compiler;

import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.JsonAnsiColorScheme;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.source.DomainModelWithSourceCode;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(LogMarkerTestExtension.class)
class DomainModelCompilerLoaderTest
{
	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void loadWithUnrenderedCompilerWarning()
	{
		var loader = new DomainModelCompilerLoader(
			Lists.immutable.with("cool.klass.model.meta.loader.compiler.warning"),
			Thread.currentThread().getContextClassLoader(),
			DomainModelCompilerLoader::logCompilerError,
			new JsonAnsiColorScheme(() ->
			{
				throw new AssertionError("Expected no color scheme to load when no compiler annotation is rendered");
			}),
			false
		);

		DomainModelWithSourceCode domainModel = loader.load();

		assertThat(domainModel.getClasses().collect(NamedElement::getName)).isEqualTo(
			Lists.immutable.with("WarningClass")
		);
	}

	@Test
	void loadWithRenderedCompilerErrors()
	{
		MutableList<String> renderedCompilerAnnotations = Lists.mutable.empty();

		var loader = new DomainModelCompilerLoader(
			Lists.immutable.with("cool.klass.model.meta.loader.compiler.invalid"),
			Thread.currentThread().getContextClassLoader(),
			(compilerAnnotation, compilerAnnotationRenderer) ->
				renderedCompilerAnnotations.add(compilerAnnotationRenderer.render(compilerAnnotation)),
			ColorSchemeProvider.getByName("dark"),
			false
		);

		assertThatThrownBy(loader::load)
			.isExactlyInstanceOf(RuntimeException.class)
			.hasMessage("There were compiler errors.");

		// The compiler names a source file by its absolute path, which differs between machines
		String sourceName = this.getClass().getResource("invalid/InvalidModel.klass").getFile();
		this.fileMatchExtension.assertFileContents(
			this.getClass().getSimpleName() + ".loadWithRenderedCompilerErrors.log",
			renderedCompilerAnnotations.makeString("\n").replace(sourceName, "InvalidModel.klass")
		);
	}
}
