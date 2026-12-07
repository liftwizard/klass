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

package cool.klass.model.converter.bootstrap.writer;

import java.util.Optional;
import java.util.UUID;

import com.gs.fw.common.mithra.MithraUniqueIndexViolationException;
import cool.klass.data.store.reladomo.ReladomoDataStore;
import cool.klass.model.converter.compiler.CompilationResult;
import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.KlassCompiler;
import cool.klass.model.meta.domain.api.DomainModel;
import io.liftwizard.junit.extension.liquibase.migrations.LiquibaseTestExtension;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.reladomo.test.extension.ReladomoExtensionBuilder;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(LogMarkerTestExtension.class)
class KlassBootstrapWriterTest
{
	private static final String SOURCE_CODE = """
		package cool.klass.test

		class Node
		{
		    id: Long id key;
		    parentId: Long? private;
		    name: String;
		}

		association NodeHasChildren
		{
		    parent: Node[0..1];
		    children: Node[0..*];

		    relationship this.id == Node.parentId
		}

		projection NodeProjection on Node
		{
		    name: "Node name",
		}

		service NodeResource on Node
		{
		    /node/{grandparentName: String[1..1]}
		        GET
		        {
		            multiplicity: many;
		            criteria    : this.parent.parent.name == grandparentName;
		            projection  : NodeProjection;
		            orderBy     : this.id ascending;
		        }
		}
		""";

	@Order(1)
	@RegisterExtension
	final LiquibaseTestExtension liquibaseTestExtension = new LiquibaseTestExtension(
		"cool/klass/model/converter/bootstrap/writer/migrations.xml"
	);

	@Order(2)
	@RegisterExtension
	final ReladomoExtensionBuilder reladomoTestExtension = new ReladomoExtensionBuilder().setRuntimeConfigurationPath(
		"reladomo-runtime-configuration/ReladomoRuntimeH2MemConfiguration.xml"
	);

	@Test
	void memberReferencePathAcrossTheSameAssociationEndTwice()
	{
		CompilationUnit compilationUnit = CompilationUnit.createFromText(
			0,
			Optional.empty(),
			"example.klass",
			SOURCE_CODE
		);
		CompilationResult compilationResult = new KlassCompiler(compilationUnit).compile();
		assertThat(compilationResult.compilerAnnotations()).isEmpty();
		DomainModel domainModel = compilationResult.domainModelWithSourceCode().orElseThrow();

		var dataStore = new ReladomoDataStore(UUID::randomUUID, 0);
		var klassBootstrapWriter = new KlassBootstrapWriter(domainModel, dataStore);

		assertThatThrownBy(klassBootstrapWriter::bootstrapMetaModel)
			.isInstanceOf(MithraUniqueIndexViolationException.class)
			.hasMessageContaining(
				"Primary Key: associationEndName: 'parent' / associationOwningClassName: 'Node' / memberReferencePathId: 3 /  Primary Key: associationEndName: 'parent' / associationOwningClassName: 'Node' / memberReferencePathId: 3 /"
			);
	}
}
