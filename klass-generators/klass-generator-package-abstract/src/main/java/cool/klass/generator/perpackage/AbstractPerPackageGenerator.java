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

package cool.klass.generator.perpackage;

import java.nio.file.Path;

import javax.annotation.Nonnull;

import cool.klass.generator.file.AbstractFileGenerator;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.PackageableElement;
import org.eclipse.collections.api.list.ImmutableList;

public abstract class AbstractPerPackageGenerator
	extends AbstractFileGenerator
{
	protected AbstractPerPackageGenerator(@Nonnull DomainModel domainModel)
	{
		super(domainModel);
	}

	public void writeFiles(@Nonnull Path outputPath)
	{
		ImmutableList<String> packageNames = this.getPackageNames();
		for (String packageName : packageNames)
		{
			this.writeFile(packageName, outputPath);
		}
	}

	protected ImmutableList<String> getPackageNames()
	{
		return this.domainModel
			.getClasses()
			.asLazy()
			.collect(PackageableElement::getPackageName)
			.distinct()
			.toImmutableList();
	}

	protected void writeFile(String fullyQualifiedPackage, Path outputPath)
	{
		Path packageDirectory = this.getPackageDirectory(outputPath, fullyQualifiedPackage);
		Path klassOutputPath = this.getPluginRelativePath(packageDirectory).resolve(this.getFileName());

		this.writeFile(klassOutputPath, this.getPackageSourceCode(fullyQualifiedPackage));
	}

	@Nonnull
	protected abstract Path getPluginRelativePath(Path path);

	@Nonnull
	protected abstract String getFileName();

	@Nonnull
	protected abstract String getPackageSourceCode(@Nonnull String fullyQualifiedPackage);
}
