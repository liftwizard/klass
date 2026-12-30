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

package cool.klass.model.converter.compiler.state;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteriaOwner;
import cool.klass.model.meta.grammar.KlassParser;
import cool.klass.model.meta.grammar.KlassParser.RelationshipContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.Trees;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrRelationship
	extends AntlrElement
	implements AntlrCriteriaOwner
{
	public static final char LAST_STRING_LITERAL_CHARACTER = '\u00FF';

	private final AntlrAssociation association;

	private AntlrCriteria criteria;

	public AntlrRelationship(@Nonnull RelationshipContext elementContext, AntlrAssociation association)
	{
		super(elementContext);
		this.association = Objects.requireNonNull(association);
	}

	@Nonnull
	@Override
	public RelationshipContext getElementContext()
	{
		return (RelationshipContext) super.getElementContext();
	}

	@Override
	public void setCriteria(@Nonnull AntlrCriteria criteria)
	{
		if (this.criteria != null)
		{
			throw new IllegalStateException();
		}
		this.criteria = Objects.requireNonNull(criteria);
	}

	public AntlrAssociation getAssociation()
	{
		return this.association;
	}

	public AntlrCriteria getCriteria()
	{
		return this.criteria;
	}

	public boolean isThisReferencedIn(@Nonnull ParserRuleContext context)
	{
		return Trees.findAllRuleNodes(this.elementContext, KlassParser.RULE_thisMemberReferencePath)
			.stream()
			.anyMatch(
				(path) -> path == context || Trees.isAncestorOf(path, context) || Trees.isAncestorOf(context, path)
			);
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getClassReferences(@Nonnull ImmutableList<ParserRuleContext> underlinedContexts)
	{
		return !this.isGrafted() && underlinedContexts.anySatisfy(this::isThisReferencedIn) ?
			Lists.immutable.with(this.association.getSourceEnd().getTypeReference()) :
			Lists.immutable.empty();
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getElementsShownTogether()
	{
		return this.isGrafted() ?
			Lists.immutable.empty() :
			Lists.immutable.withAll(this.association.getAssociationEnds());
	}

	private boolean isGrafted()
	{
		return this.getCompilationUnit().orElseThrow().isGrafted();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.ofNullable(this.association);
	}

	@Override
	public boolean isContext()
	{
		return true;
	}

	@Override
	public TokenRange getContextBefore()
	{
		return this.getEntireContext();
	}

	// <editor-fold desc="Report Compiler Errors">
	public void reportErrors(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportInferredRelationship(compilerAnnotationHolder);
		this.reportMissingJoin(compilerAnnotationHolder);
		this.criteria.reportErrors(compilerAnnotationHolder);
	}

	private void reportMissingJoin(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.criteria.isMissingJoin())
		{
			this.reportUnsupported(
				compilerAnnotationHolder,
				"ERR_REL_CRT",
				this.criteria,
				"needs a join between a property of 'this' and a property of '%s'".formatted(
					this.association.getTargetEnd().getType().getName()
				)
			);
		}
	}

	public void reportUnsupported(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull IAntlrElement element,
		@Nonnull String problem
	)
	{
		if (!this.association.isManyToMany())
		{
			String message = "Relationship in association '%s' %s.".formatted(this.association.getName(), problem);
			compilerAnnotationHolder.add(annotationCode, message, element);
		}
	}

	private void reportInferredRelationship(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.compilationUnit.flatMap(CompilationUnit::getMacroElement).isPresent())
		{
			return;
		}

		var inferredRelationshipText = this.association.getInferredRelationshipText();
		if (inferredRelationshipText.isEmpty())
		{
			return;
		}

		var criteriaExpressionContext = this.getElementContext().criteriaExpression();
		var sourceText = AntlrRelationship.withoutSpaces(AntlrElement.getSourceText(criteriaExpressionContext));

		if (AntlrRelationship.withoutSpaces(inferredRelationshipText.get()).equals(sourceText))
		{
			compilerAnnotationHolder.add(
				"ERR_REL_INF",
				"Relationship in association '%s' is inferred and can be removed.".formatted(
					this.association.getName()
				),
				this.criteria,
				criteriaExpressionContext,
				AnnotationSeverity.WARNING
			);
		}
	}

	private static String withoutSpaces(String text)
	{
		return text.replaceAll("\\s+", "");
	}

	// </editor-fold>
}
