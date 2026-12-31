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

package cool.klass.model.converter.compiler.annotation.store;

import cool.klass.model.converter.compiler.annotation.AbstractKlassCompilerErrorTestCase;
import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.mapping.ClassMapping;
import cool.klass.model.meta.domain.api.source.DomainModelWithSourceCode;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class AbstractStorageTestCase
	extends AbstractKlassCompilerErrorTestCase
{
	@Override
	@Test
	public void smokeTest()
	{
		DomainModelWithSourceCode domainModel = this.assertCompilationSucceeds();
		String storage = AbstractStorageTestCase.print(domainModel);
		this.fileMatchExtension.assertFileContents(this.getClass().getSimpleName() + ".storage.klass", storage);

		DomainModelWithSourceCode declaredDomainModel = this.compile(this.getSourceWithoutStorage() + "\n" + storage);
		assertThat(AbstractStorageTestCase.print(declaredDomainModel)).isEqualTo(storage);
	}

	private String getSourceWithoutStorage()
	{
		return this.slurpSource().replaceAll("(?s)\n(table|map) .*?\n}\n", "\n");
	}

	private static String print(DomainModel domainModel)
	{
		String storage =
			domainModel
				.getTables()
				.toSortedListBy(Table::getName)
				.collect(AbstractStorageTestCase::print)
				.makeString("") +
			domainModel
				.getClasses()
				.toSortedListBy(Klass::getName)
				.collect(Klass::getMapping)
				.collect(AbstractStorageTestCase::print)
				.makeString("") +
			domainModel
				.getAssociations()
				.toSortedListBy(Association::getName)
				.collect(AbstractStorageTestCase::print)
				.makeString("");
		return storage.replaceFirst("\n\n$", "\n");
	}

	private static String print(Table table)
	{
		return "table %s%s%s\n{\n%s}\n\n".formatted(
			table.getName(),
			table.isSystemTemporal() ? " systemTemporal" : "",
			table.isExternal() ? " external" : "",
			table.getColumns().toSortedListBy(Column::getName).collect(AbstractStorageTestCase::print).makeString("")
		);
	}

	private static String print(Column column)
	{
		return "    %s: %s%s%s%s;%s\n".formatted(
			column.getName(),
			column.getType(),
			column.isOptional() ? "?" : "",
			column.isKey() ? " key" : "",
			column.getMaxLength().map(" maxLength(%d)"::formatted).orElse(""),
			column.isTemporalTo() ? " // ends a time range" : ""
		);
	}

	private static String print(ClassMapping classMapping)
	{
		return "map class %s to %s\n{\n%s%s}\n\n".formatted(
			classMapping.getKlass().getName(),
			classMapping.getTable().getName(),
			classMapping.getSuperClassJoin().map(AbstractStorageTestCase::print).orElse(""),
			classMapping
				.getPropertyMappings()
				.collect((propertyMapping) ->
					"    %s: %s;\n".formatted(
						propertyMapping.getProperty().getName(),
						propertyMapping.getColumn().getName()
					)
				)
				.toSortedList()
				.makeString("")
		);
	}

	private static String print(Association association)
	{
		return "map association %s\n{\n%s}\n\n".formatted(
			association.getName(),
			association.getMapping().getJoins().collect(AbstractStorageTestCase::print).makeString("")
		);
	}

	private static String print(Join join)
	{
		return "    join %s;\n".formatted(
			join
				.getColumnPairs()
				.collect((pair) ->
					"%s.%s == %s.%s".formatted(
						join.getSource().getName(),
						pair.source().getName(),
						join.getTarget().getName(),
						pair.target().getName()
					)
				)
				.toSortedList()
				.makeString(" && ")
		);
	}
}
