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

import java.io.File;
import java.util.Optional;

import cool.klass.model.converter.compiler.CompilationUnit;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Parses every .klass file in src/test/inputresources/cool/klass/model/converter/compiler/syntax, each of which has a syntax error, and matches the parser's error message against a recorded .log file with the same name.
 */
@ExtendWith(LogMarkerTestExtension.class)
class SyntaxErrorTest
{
	private static final File INPUT_DIRECTORY = new File(
		"src/test/inputresources/cool/klass/model/converter/compiler/syntax"
	);

	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void syntaxErrors()
	{
		String[] sourceNames = INPUT_DIRECTORY.list((directory, name) -> name.endsWith(".klass"));
		ImmutableList<String> sortedSourceNames = Lists.immutable.with(sourceNames).toImmutableSortedList();
		assertThat(sortedSourceNames).isNotEmpty();

		for (String sourceName : sortedSourceNames)
		{
			String sourceCodeText = FileSlurper.slurp(sourceName, this.getClass());
			Throwable syntaxError = catchThrowable(() ->
				CompilationUnit.createFromText(0, Optional.empty(), sourceName, sourceCodeText)
			);
			assertThat(syntaxError).as("Expected a syntax error in %s", sourceName).isNotNull();

			String expectedFileName = sourceName.replace(".klass", ".log");
			this.fileMatchExtension.assertFileContents(expectedFileName, syntaxError.getMessage() + "\n");
		}
	}
}
