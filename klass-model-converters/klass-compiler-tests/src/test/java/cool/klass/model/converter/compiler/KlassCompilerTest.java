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

package cool.klass.model.converter.compiler;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotation;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationRenderer;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.AnsiColorScheme;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.ColorSchemeProvider;
import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(LogMarkerTestExtension.class)
class KlassCompilerTest
{
	@Test
	void stackOverflow()
	{
		this.assertNoCompilerErrors("/com/stackoverflow/stackoverflow.klass");
	}

	@Test
	void factorioPrints()
	{
		this.assertNoCompilerErrors("factorio-prints.klass");
	}

	@Test
	void emoji()
	{
		this.assertNoCompilerErrors("emoji.klass");
	}

	@Test
	void projectionOnInterface()
	{
		this.assertNoCompilerErrors("projectionOnInterface.klass");
	}

	@Test
	void coverageExample()
	{
		this.assertNoCompilerErrors("/cool/klass/xample/coverage/coverage-example.klass");
	}

	@Test
	void manyToMany()
	{
		DomainModel domainModel = this.assertNoCompilerErrors("many-to-many.klass");

		Association targetHasParent = domainModel.getAssociationByName("TargetHasParent");
		ImmutableList<String> actual = domainModel
			.getMappingTables()
			.collect(
				(mappingTable) ->
					mappingTable.getFullyQualifiedName() +
					(mappingTable.isSystemTemporal() ? " systemTemporal" : "") +
					mappingTable
						.getForeignKeys()
						.collect(
							(foreignKey) ->
								" " +
								foreignKey.getName() +
								foreignKey
									.getColumns()
									.collect(
										(column) ->
											column.getName() +
											"->" +
											column.getKeyProperty().getOwningClassifier().getName() +
											"." +
											column.getKeyProperty().getName()
									)
									.makeString("(", ", ", ")")
						)
						.makeString("")
			)
			.newWith("TargetHasParent mappingTable=" + targetHasParent.getMappingTable())
			.newWith("TargetHasParent criteria present=" + targetHasParent.getCriteria().isPresent())
			.newWith("classes=" + domainModel.getClasses().collect(Klass::getName));
		assertThat(actual).isEqualTo(
			Lists.immutable.with(
				"cool.klass.model.converter.compiler.manytomany.QuestionTag systemTemporal question(questionId->Question.id) tag(tagName->Tag.name)",
				"cool.klass.model.converter.compiler.manytomany.SourceTarget source(sourceKey->Source.key) target(targetParentKey->Target.parentKey, targetName->Target.name)",
				"cool.klass.model.converter.compiler.manytomany.ManagersHaveReports manager(managerId->Employee.id) report(reportId->Employee.id)",
				"TargetHasParent mappingTable=Optional.empty",
				"TargetHasParent criteria present=true",
				"classes=[Question, Tag, TargetParent, Target, Source, Employee]"
			)
		);
	}

	private DomainModel assertNoCompilerErrors(@Nonnull String sourceCodeName)
	{
		String sourceCodeText = FileSlurper.slurp(sourceCodeName, this.getClass());
		CompilationUnit compilationUnit = CompilationUnit.createFromText(
			0,
			Optional.empty(),
			sourceCodeName,
			sourceCodeText
		);
		AnsiColorScheme colorScheme = ColorSchemeProvider.getByName("dark");
		var compiler = new KlassCompiler(compilationUnit);
		CompilationResult compilationResult = compiler.compile();
		ImmutableList<CompilerAnnotation> compilerAnnotations = compilationResult
			.compilerAnnotations()
			.select(CompilerAnnotation::isError);

		var compilerAnnotationRenderer = new CompilerAnnotationRenderer(
			colorScheme,
			compilationResult.tokenCategories(),
			false
		);
		String message = compilerAnnotations.collect(compilerAnnotationRenderer::render).makeString("\n");
		assertThat(compilerAnnotations).as(message).isEqualTo(Lists.immutable.empty());

		return compilationResult.domainModelWithSourceCode().orElseThrow();
	}
}
