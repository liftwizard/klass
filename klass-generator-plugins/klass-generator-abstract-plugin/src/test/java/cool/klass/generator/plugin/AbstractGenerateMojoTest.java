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

package cool.klass.generator.plugin;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.DefaultArtifact;
import org.apache.maven.artifact.handler.DefaultArtifactHandler;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.logging.SystemStreamLog;
import org.apache.maven.project.MavenProject;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(LogMarkerTestExtension.class)
class AbstractGenerateMojoTest
{
	private static final String KLASS_SOURCE_PACKAGE = "cool.klass.generator.plugin.fingerprint";
	private static final Instant JAR_ENTRY_TIME = Instant.parse("2026-12-06T00:00:00Z");

	@TempDir
	private Path temporaryDirectory;

	@Test
	void generationIsSkippedUntilTheInputsOrTheGeneratorChange()
		throws Exception
	{
		Path projectClasses = this.temporaryDirectory.resolve("project/target/classes");
		Path klassFile = projectClasses.resolve("cool/klass/generator/plugin/fingerprint/model.klass");
		Path generatorJar = this.temporaryDirectory.resolve("generator.jar");
		Path modelClasses = this.temporaryDirectory.resolve("model/target/classes");
		Path modelClassFile = modelClasses.resolve("cool/klass/model/Klass.class");
		Path outputDirectory = this.temporaryDirectory.resolve("project/target/generated");

		writeFile(klassFile, this.slurp("model.klass"));
		writeJar(generatorJar, "generator version 1");
		writeFile(modelClassFile, "model version 1");

		var mojo = new TestGenerateMojo(
			outputDirectory,
			projectClasses,
			Lists.immutable.with(generatorJar, modelClasses)
		);

		MutableList<String> outcomes = Lists.mutable.empty();
		outcomes.add("first build: " + mojo.generate());
		outcomes.add("nothing changed: " + mojo.generate());

		writeJar(generatorJar, "generator version 1");
		outcomes.add("generator jar rebuilt with the same bytes: " + mojo.generate());

		writeJar(generatorJar, "generator version 2");
		outcomes.add("generator jar changed: " + mojo.generate());
		outcomes.add("nothing changed: " + mojo.generate());

		writeFile(modelClassFile, "model version 2");
		outcomes.add("generator dependency's classes directory changed: " + mojo.generate());
		outcomes.add("nothing changed: " + mojo.generate());

		writeFile(klassFile, this.slurp("modelChanged.klass"));
		outcomes.add("klass input changed: " + mojo.generate());
		outcomes.add("nothing changed: " + mojo.generate());

		assertThat(outcomes).containsExactly(
			"first build: generated",
			"nothing changed: skipped",
			"generator jar rebuilt with the same bytes: skipped",
			"generator jar changed: generated",
			"nothing changed: skipped",
			"generator dependency's classes directory changed: generated",
			"nothing changed: skipped",
			"klass input changed: generated",
			"nothing changed: skipped"
		);
	}

	private String slurp(String suffix)
	{
		return FileSlurper.slurp(this.getClass().getSimpleName() + "." + suffix, this.getClass());
	}

	private static void writeFile(Path path, String content)
		throws IOException
	{
		Files.createDirectories(path.getParent());
		Files.writeString(path, content);
	}

	private static void writeJar(Path path, String classContent)
		throws IOException
	{
		try (
			OutputStream outputStream = Files.newOutputStream(path);
			var zipOutputStream = new ZipOutputStream(outputStream)
		)
		{
			var zipEntry = new ZipEntry("cool/klass/generator/Generator.class");
			zipEntry.setTime(JAR_ENTRY_TIME.toEpochMilli());
			zipOutputStream.putNextEntry(zipEntry);
			zipOutputStream.write(classContent.getBytes(StandardCharsets.UTF_8));
			zipOutputStream.closeEntry();
		}
	}

	private static final class TestGenerateMojo
		extends AbstractGenerateMojo
	{
		private final File outputDirectory;

		private TestGenerateMojo(Path outputDirectory, Path classesDirectory, Iterable<Path> generatorClasspath)
		{
			this.outputDirectory = outputDirectory.toFile();
			this.klassSourcePackages = List.of(KLASS_SOURCE_PACKAGE);
			this.cachingEnabled = true;

			this.mavenProject = new MavenProject();
			this.mavenProject.getBuild().setOutputDirectory(classesDirectory.toString());

			this.pluginArtifacts = Lists.mutable.withAll(generatorClasspath).collect(TestGenerateMojo::getArtifact);

			this.setLog(
				new SystemStreamLog()
				{
					@Override
					public void info(CharSequence content)
					{
						// Keep the test output quiet. Warnings and errors are still printed.
					}
				}
			);
		}

		private static Artifact getArtifact(Path file)
		{
			var artifact = new DefaultArtifact(
				"cool.klass",
				file.getFileName().toString(),
				"1.0.0",
				Artifact.SCOPE_RUNTIME,
				"jar",
				null,
				new DefaultArtifactHandler("jar")
			);
			artifact.setFile(file.toFile());
			return artifact;
		}

		@Override
		protected InputSource getInputSource()
		{
			return InputSource.CLASSPATH;
		}

		@Override
		public void execute()
		{
			throw new UnsupportedOperationException("The test calls generate() instead");
		}

		private String generate()
			throws MojoExecutionException
		{
			boolean wasGenerated = this.executeWithCaching(this.outputDirectory, () ->
			{
				Files.writeString(this.outputDirectory.toPath().resolve("generated.txt"), "generated");
				return null;
			});
			return wasGenerated ? "generated" : "skipped";
		}
	}
}
