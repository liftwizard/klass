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

package cool.klass.generator.reladomo.objectfile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import cool.klass.model.meta.domain.api.source.DomainModelWithSourceCode;
import cool.klass.model.meta.loader.compiler.DomainModelCompilerLoader;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
import org.eclipse.collections.api.factory.Lists;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(LogMarkerTestExtension.class)
class ReladomoObjectFileGeneratorTest
{
	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void relationshipWithEnumerationLiteral(@TempDir Path outputPath)
		throws IOException
	{
		this.assertObjectFiles(outputPath, "relationshipWithEnumerationLiteral", "Poll", "PollVote");
	}

	@Test
	void relationshipWithLiteralList(@TempDir Path outputPath)
		throws IOException
	{
		this.assertObjectFiles(outputPath, "relationshipWithLiteralList", "Survey", "SurveyAnswer");
	}

	@Test
	void storage(@TempDir Path outputPath)
		throws IOException
	{
		this.assertObjectFiles(
			outputPath,
			"storage",
			"MappedSource",
			"MappedSourceVersion",
			"MappedTarget",
			"MappedVote",
			"MappedSourceHasTargets"
		);
	}

	private void assertObjectFiles(Path outputPath, String testName, String... objectNames)
		throws IOException
	{
		var domainModelCompilerLoader = new DomainModelCompilerLoader(
			Lists.immutable.with("cool.klass.generator.reladomo.objectfile"),
			Thread.currentThread().getContextClassLoader(),
			DomainModelCompilerLoader::logCompilerError,
			ColorSchemeProvider.getByName("dark")
		);
		DomainModelWithSourceCode domainModel = domainModelCompilerLoader.load();

		new ReladomoObjectFileGenerator(domainModel).writeObjectFiles(outputPath);

		for (String objectName : objectNames)
		{
			this.fileMatchExtension.assertFileContents(
				this.getClass().getSimpleName() + "." + testName + "." + objectName + ".xml",
				Files.readString(outputPath.resolve(objectName + ".xml"))
			);
		}
	}
}
