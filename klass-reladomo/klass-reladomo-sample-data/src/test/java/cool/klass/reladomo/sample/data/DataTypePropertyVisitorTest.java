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

package cool.klass.reladomo.sample.data;

import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.source.DomainModelWithSourceCode;
import cool.klass.model.meta.loader.compiler.DomainModelCompilerLoader;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

@ExtendWith(LogMarkerTestExtension.class)
class DataTypePropertyVisitorTest
{
	private static final String SKIPPED_PACKAGE = "cool.klass.reladomo.sample.data.skipped";

	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@Test
	void smokeTest()
	{
		var domainModelCompilerLoader = new DomainModelCompilerLoader(
			Lists.immutable.with("cool.klass.reladomo.sample.data", SKIPPED_PACKAGE),
			Thread.currentThread().getContextClassLoader(),
			DomainModelCompilerLoader::logCompilerError,
			ColorSchemeProvider.getByName("dark"),
			false
		);
		DomainModelWithSourceCode domainModel = domainModelCompilerLoader.load();

		var requiredVisitor = new RequiredDataTypePropertyVisitor();
		var optionalVisitor = new OptionalDataTypePropertyVisitor();
		ImmutableList<Klass> rowClasses = domainModel
			.getClasses()
			.reject(Klass::isAbstract)
			.reject((klass) -> klass.getPackageName().equals(SKIPPED_PACKAGE));
		for (Klass klass : rowClasses)
		{
			String values = klass
				.getDataTypeProperties()
				.collect((property) ->
					String.format(
						"%s: required '%s', optional '%s'%n",
						property.getName(),
						DataTypePropertyVisitorTest.getValue(requiredVisitor, property),
						DataTypePropertyVisitorTest.getValue(optionalVisitor, property)
					)
				)
				.makeString("");
			this.fileMatchExtension.assertFileContents(klass.getName() + ".txt", values);
		}
	}

	private static Object getValue(AbstractDataTypePropertyVisitor visitor, DataTypeProperty property)
	{
		try
		{
			property.visit(visitor);
			return visitor.getResult();
		}
		catch (UnsupportedOperationException e)
		{
			// TODO: Generate sample data for a String foreign key that matches one inherited key through associations to a superclass and a subclass
			return e.getMessage();
		}
	}
}
