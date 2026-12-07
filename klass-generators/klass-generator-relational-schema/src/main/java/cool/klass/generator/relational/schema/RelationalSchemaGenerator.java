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

package cool.klass.generator.relational.schema;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.MappingTable;

public class RelationalSchemaGenerator
{
	private static final Converter<String, String> CONVERTER = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.UPPER_UNDERSCORE
	);

	private final DomainModel domainModel;

	public RelationalSchemaGenerator(DomainModel domainModel)
	{
		this.domainModel = Objects.requireNonNull(domainModel);
	}

	public void writeRelationalSchema(@Nonnull Path path)
	{
		for (Klass klass : this.domainModel.getClasses())
		{
			this.writeTableFiles(
				path,
				klass.getPackageName(),
				klass.getName(),
				() -> DdlGenerator.getDdl(klass),
				() -> IdxGenerator.getIdx(klass),
				() -> FkGenerator.getFk(klass)
			);
		}

		for (MappingTable mappingTable : this.domainModel.getMappingTables())
		{
			this.writeTableFiles(
				path,
				mappingTable.getPackageName(),
				mappingTable.getName(),
				() -> DdlGenerator.getDdl(mappingTable),
				() -> IdxGenerator.getIdx(mappingTable),
				() -> FkGenerator.getFk(mappingTable)
			);
		}
	}

	private void writeTableFiles(
		@Nonnull Path path,
		String packageName,
		String name,
		Supplier<String> ddlSupplier,
		Supplier<String> idxSupplier,
		Supplier<Optional<String>> fkSupplier
	)
	{
		String tableName = CONVERTER.convert(name);

		String relativePath = packageName.replaceAll("\\.", "/");
		Path parentPath = path.resolve(relativePath);
		createDirectories(parentPath);

		Path ddlOutputPath = parentPath.resolve(tableName + ".ddl");
		if (!ddlOutputPath.toFile().exists())
		{
			this.printStringToFile(ddlOutputPath, ddlSupplier.get());
		}

		Path idxOutputPath = parentPath.resolve(tableName + ".idx");
		if (!idxOutputPath.toFile().exists())
		{
			this.printStringToFile(idxOutputPath, idxSupplier.get());
		}

		Path fkOutputPath = parentPath.resolve(tableName + ".fk");
		if (!fkOutputPath.toFile().exists())
		{
			fkSupplier.get().ifPresent((s) -> this.printStringToFile(fkOutputPath, s));
		}
	}

	private static void createDirectories(Path dir)
	{
		try
		{
			Files.createDirectories(dir);
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	private void printStringToFile(@Nonnull Path path, String contents)
	{
		try (var printStream = new PrintStream(new FileOutputStream(path.toFile()), true, StandardCharsets.UTF_8))
		{
			printStream.print(contents);
		}
		catch (FileNotFoundException e)
		{
			throw new RuntimeException(e);
		}
	}
}
