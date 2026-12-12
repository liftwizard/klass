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

package cool.klass.generator.file;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.DomainModel;

/**
 * A generator that turns a domain model into files.
 * It holds the domain model, resolves the directory of a package under an output root, and writes the files.
 */
public abstract class AbstractFileGenerator
{
	@Nonnull
	protected final DomainModel domainModel;

	protected AbstractFileGenerator(@Nonnull DomainModel domainModel)
	{
		this.domainModel = Objects.requireNonNull(domainModel);
	}

	/**
	 * Returns the directory under the output root that holds the files of a package, without creating it.
	 */
	@Nonnull
	protected Path getPackageDirectory(@Nonnull Path outputRoot, @Nonnull String packageName)
	{
		return outputRoot.resolve(packageName.replace('.', '/'));
	}

	/**
	 * Writes a file into the directory of a package under the output root.
	 */
	protected void writeFile(
		@Nonnull Path outputRoot,
		@Nonnull String packageName,
		@Nonnull String fileName,
		@Nonnull String contents
	)
	{
		this.writeFile(this.getPackageDirectory(outputRoot, packageName).resolve(fileName), contents);
	}

	/**
	 * Writes UTF-8 text to a file, creating its parent directories and replacing any existing file.
	 */
	protected void writeFile(@Nonnull Path path, @Nonnull String contents)
	{
		try
		{
			Files.createDirectories(path.getParent());
			Files.writeString(path, contents, StandardCharsets.UTF_8);
		}
		catch (IOException e)
		{
			throw new UncheckedIOException("Could not write generated file: " + path, e);
		}
	}
}
