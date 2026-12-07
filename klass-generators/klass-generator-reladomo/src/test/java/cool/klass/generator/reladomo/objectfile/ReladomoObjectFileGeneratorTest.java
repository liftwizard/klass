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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import cool.klass.generator.reladomo.classlist.ReladomoClassListGenerator;
import cool.klass.generator.reladomo.runtimeconfig.ReladomoRuntimeConfigurationGenerator;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.MappingTable;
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
	void reladomoFiles(@TempDir Path outputPath)
		throws IOException
	{
		var domainModelCompilerLoader = new DomainModelCompilerLoader(
			Lists.immutable.with("cool.klass.generator.reladomo.objectfile"),
			Thread.currentThread().getContextClassLoader(),
			DomainModelCompilerLoader::logCompilerError,
			ColorSchemeProvider.getByName("dark"),
			false
		);
		DomainModelWithSourceCode domainModel = domainModelCompilerLoader.load();

		new ReladomoObjectFileGenerator(domainModel).writeObjectFiles(outputPath);
		for (Klass klass : domainModel.getClasses())
		{
			String fileName = klass.getName() + ".xml";
			this.assertFileContents(fileName, ReladomoObjectFileGeneratorTest.readFile(outputPath, fileName));
		}
		for (MappingTable mappingTable : domainModel.getMappingTables())
		{
			String fileName = mappingTable.getName() + ".xml";
			this.assertFileContents(fileName, ReladomoObjectFileGeneratorTest.readFile(outputPath, fileName));
		}

		// The class list and runtime configuration generators write no trailing newline, but the end-of-file-fixer hook adds one to every recorded file.
		new ReladomoClassListGenerator(domainModel).writeClassListFile(outputPath.resolve("ReladomoClassList.xml"));
		this.assertFileContents(
			"ReladomoClassList.xml",
			ReladomoObjectFileGeneratorTest.readFile(outputPath, "ReladomoClassList.xml") + "\n"
		);

		new ReladomoRuntimeConfigurationGenerator(
			domainModel,
			"io.liftwizard.reladomo.connectionmanager.h2.memory.H2InMemoryConnectionManager",
			null,
			"cool.klass.generator.reladomo.objectfile",
			"partial"
		).writeRuntimeConfigFile(outputPath.resolve("ReladomoRuntimeConfiguration.xml"));
		this.assertFileContents(
			"ReladomoRuntimeConfiguration.xml",
			ReladomoObjectFileGeneratorTest.readFile(outputPath, "ReladomoRuntimeConfiguration.xml") + "\n"
		);
	}

	private static String readFile(Path outputPath, String fileName)
		throws IOException
	{
		return Files.readString(outputPath.resolve(fileName), StandardCharsets.UTF_8);
	}

	private void assertFileContents(String fileName, String actual)
	{
		this.fileMatchExtension.assertFileContents(this.getClass().getSimpleName() + "." + fileName, actual);
	}
}
