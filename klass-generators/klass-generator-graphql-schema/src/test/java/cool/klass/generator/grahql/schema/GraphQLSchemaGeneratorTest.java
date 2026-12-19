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

package cool.klass.generator.grahql.schema;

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
class GraphQLSchemaGeneratorTest
{
	private static final String CATALOG_PACKAGE = "cool.klass.generator.grahql.schema.catalog";
	private static final String PEOPLE_PACKAGE = "cool.klass.generator.grahql.schema.people";

	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void twoPackages(@TempDir Path outputPath)
		throws IOException
	{
		var domainModelCompilerLoader = new DomainModelCompilerLoader(
			Lists.immutable.with(CATALOG_PACKAGE, PEOPLE_PACKAGE),
			Thread.currentThread().getContextClassLoader(),
			DomainModelCompilerLoader::logCompilerError,
			ColorSchemeProvider.getByName("dark"),
			false
		);

		DomainModelWithSourceCode domainModel = domainModelCompilerLoader.load();

		var generator = new GraphQLSchemaGenerator(domainModel);
		generator.writeFiles(outputPath);

		// Each file defines only the types of its own package, and refers by name to the types that the other file defines.
		this.assertSchema("catalog", readSchema(outputPath, CATALOG_PACKAGE));
		this.assertSchema("people", readSchema(outputPath, PEOPLE_PACKAGE));
	}

	private void assertSchema(String packageName, String schema)
	{
		String resourceClassPathLocation =
			this.getClass().getSimpleName() + ".twoPackages." + packageName + ".graphqls";
		this.fileMatchExtension.assertFileContents(resourceClassPathLocation, schema);
	}

	private static String readSchema(Path outputPath, String fullyQualifiedPackage)
		throws IOException
	{
		Path schemaPath = outputPath
			.resolve(fullyQualifiedPackage.replace('.', '/'))
			.resolve("graphql")
			.resolve("schema")
			.resolve("GraphQLSchema.graphqls");

		return Files.readString(schemaPath);
	}
}
