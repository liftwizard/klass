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

import cool.klass.model.converter.compiler.CompilationResult;
import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.KlassCompiler;
import cool.klass.model.meta.domain.api.criteria.Criteria;
import cool.klass.model.meta.domain.api.service.Service;
import cool.klass.model.meta.domain.api.service.ServiceGroup;
import cool.klass.model.meta.domain.api.service.url.Url;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import klass.model.meta.domain.ExpressionValueList;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(LogMarkerTestExtension.class)
class BootstrapExpressionValueVisitor2Test
{
	private static final String SOURCE_CODE = """
		package cool.klass.test

		class Question
		{
		    id: Long id key;
		    title: String;
		}

		class Answer
		{
		    id: Long id key;
		    questionId: Long private;
		    body: String;
		}

		class Comment
		{
		    id: Long id key;
		    answerId: Long private;
		    text: String;
		}

		association QuestionHasAnswers
		{
		    question: Question[1..1];
		    answers: Answer[0..*];
		}

		association AnswerHasComments
		{
		    answer: Answer[1..1];
		    comments: Comment[0..*];
		}

		projection CommentProjection on Comment
		{
		    text: "Comment text",
		}

		service CommentResource on Comment
		{
		    /comment/{title: String[1..1]}
		        GET
		        {
		            multiplicity: many;
		            criteria    : this.answer.question.title == title;
		            projection  : CommentProjection;
		            orderBy     : this.id ascending;
		        }
		}
		""";

	@Test
	void memberReferencePathAcrossAssociationEnds()
	{
		CompilationUnit compilationUnit = CompilationUnit.createFromText(
			0,
			Optional.empty(),
			"example.klass",
			SOURCE_CODE
		);
		CompilationResult compilationResult = new KlassCompiler(compilationUnit).compile();
		assertThat(compilationResult.compilerAnnotations()).isEmpty();

		ServiceGroup serviceGroup = compilationResult
			.domainModelWithSourceCode()
			.orElseThrow()
			.getServiceGroups()
			.getOnly();
		Url url = serviceGroup.getUrls().getOnly();
		Service service = url.getServices().getOnly();
		Criteria criteria = service.getQueryCriteria().orElseThrow();

		var expressionValueVisitor1 = new BootstrapExpressionValueVisitor1();
		criteria.visit(new BootstrapExpressionValueCriteriaVisitor(expressionValueVisitor1));
		// Stands in for the ids that the database assigns when KlassBootstrapWriter inserts the expression values.
		ExpressionValueList expressionValues = expressionValueVisitor1.getBootstrappedExpressionValues();
		for (var index = 0; index < expressionValues.size(); index++)
		{
			expressionValues.get(index).setId(index + 1L);
		}

		var expressionValueVisitor2 = new BootstrapExpressionValueVisitor2(
			expressionValueVisitor1.getExpressionValuesByExpressionValue()
		);
		criteria.visit(new BootstrapExpressionValueCriteriaVisitor(expressionValueVisitor2));

		ImmutableList<String> mappings = expressionValueVisitor2
			.getBootstrappedMemberReferencePathAssociationEndMappings()
			.collect((mapping) ->
				"%d %s.%s %d".formatted(
					mapping.getMemberReferencePathId(),
					mapping.getAssociationOwningClassName(),
					mapping.getAssociationEndName(),
					mapping.getOrdinal()
				)
			)
			.toImmutable();
		assertThat(mappings).isEqualTo(Lists.immutable.with("1 Comment.answer 0", "1 Answer.question 1"));
	}
}
