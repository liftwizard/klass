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

import java.nio.file.Path;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import cool.klass.generator.file.AbstractFileGenerator;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;

public class RelationalSchemaGenerator
	extends AbstractFileGenerator
{
	private static final Converter<String, String> CONVERTER = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.UPPER_UNDERSCORE
	);

	public RelationalSchemaGenerator(DomainModel domainModel)
	{
		super(domainModel);
	}

	public void writeRelationalSchema(@Nonnull Path path)
	{
		for (Klass klass : this.domainModel.getClasses())
		{
			String tableName = CONVERTER.convert(klass.getName());

			Path parentPath = this.getPackageDirectory(path, klass.getPackageName());

			Path ddlOutputPath = parentPath.resolve(tableName + ".ddl");
			if (!ddlOutputPath.toFile().exists())
			{
				this.writeFile(ddlOutputPath, DdlGenerator.getDdl(klass));
			}

			Path idxOutputPath = parentPath.resolve(tableName + ".idx");
			if (!idxOutputPath.toFile().exists())
			{
				this.writeFile(idxOutputPath, IdxGenerator.getIdx(klass));
			}

			Path fkOutputPath = parentPath.resolve(tableName + ".fk");
			if (!fkOutputPath.toFile().exists())
			{
				Optional<String> sourceCode = FkGenerator.getFk(klass);
				sourceCode.ifPresent((s) -> this.writeFile(fkOutputPath, s));
			}

			Path viewOutputPath = parentPath.resolve(ViewGenerator.getViewName(klass) + ".view");
			if (!viewOutputPath.toFile().exists())
			{
				Optional<String> sourceCode = ViewGenerator.getView(klass);
				sourceCode.ifPresent((s) -> this.writeFile(viewOutputPath, s));
			}
		}
	}
}
