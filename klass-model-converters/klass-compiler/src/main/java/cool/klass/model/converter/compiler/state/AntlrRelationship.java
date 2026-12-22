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

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteriaOwner;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionContext;
import cool.klass.model.meta.grammar.KlassParser.RelationshipContext;
import cool.klass.model.meta.grammar.KlassParser.StringLiteralContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

public class AntlrRelationship
	extends AntlrElement
	implements AntlrCriteriaOwner
{
	private final AntlrAssociation association;

	private AntlrCriteria criteria;

	private OrderedMap<CriteriaExpressionContext, String> unsupportedCriteria = OrderedMapAdapter.adapt(
		new LinkedHashMap<>()
	);

	private ImmutableList<StringLiteralContext> stringLiteralsOutsideAscii = Lists.immutable.empty();

	public AntlrRelationship(
		@Nonnull RelationshipContext elementContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		AntlrAssociation association
	)
	{
		super(elementContext, compilationUnit);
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

	/**
	 * Sets each criteria that this relationship cannot use, with the problem, as found by the phase that walks the criteria.
	 */
	public void setUnsupportedCriteria(@Nonnull OrderedMap<CriteriaExpressionContext, String> unsupportedCriteria)
	{
		this.unsupportedCriteria = Objects.requireNonNull(unsupportedCriteria);
	}

	public void setStringLiteralsOutsideAscii(@Nonnull ImmutableList<StringLiteralContext> stringLiteralsOutsideAscii)
	{
		this.stringLiteralsOutsideAscii = Objects.requireNonNull(stringLiteralsOutsideAscii);
	}

	public AntlrCriteria getCriteria()
	{
		return this.criteria;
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
		this.reportUnsupportedCriteria(compilerAnnotationHolder);
		this.reportStringLiteralsOutsideAscii(compilerAnnotationHolder);
		this.criteria.reportErrors(compilerAnnotationHolder);
	}

	private void reportStringLiteralsOutsideAscii(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		for (StringLiteralContext stringLiteral : this.stringLiteralsOutsideAscii)
		{
			String message =
				"Relationship in association '%s' compares with string literal %s, but a string literal in a relationship can only hold ASCII characters.".formatted(
					this.association.getName(),
					stringLiteral.getText()
				);
			compilerAnnotationHolder.add("ERR_REL_STR", message, this.criteria, stringLiteral);
		}
	}

	private void reportUnsupportedCriteria(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.unsupportedCriteria.forEachKeyValue((offendingContext, problem) ->
			this.reportUnsupportedCriteria(compilerAnnotationHolder, offendingContext, problem)
		);
	}

	private void reportUnsupportedCriteria(
		CompilerAnnotationHolder compilerAnnotationHolder,
		CriteriaExpressionContext offendingContext,
		String problem
	)
	{
		compilerAnnotationHolder.add(
			"ERR_REL_CRT",
			"Relationship in association '%s' %s.".formatted(this.association.getName(), problem),
			this.criteria,
			offendingContext
		);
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
