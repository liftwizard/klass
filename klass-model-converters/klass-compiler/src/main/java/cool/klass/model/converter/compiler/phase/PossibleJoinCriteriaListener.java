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

package cool.klass.model.converter.compiler.phase;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.phase.criteria.LiteralValueVisitor;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.meta.grammar.KlassBaseListener;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaAllContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionOrContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaNativeContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.ExpressionValueContext;
import cool.klass.model.meta.grammar.KlassParser.NativeLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.OperatorContext;
import cool.klass.model.meta.grammar.KlassParser.RelationshipContext;
import cool.klass.model.meta.grammar.KlassParser.StringLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

public class PossibleJoinCriteriaListener
	extends KlassBaseListener
{
	@Nonnull
	private final AntlrDomainModel domainModel;

	@Nonnull
	private final AntlrClass targetType;

	private final MutableOrderedMap<CriteriaExpressionContext, String> unsupportedCriteria = OrderedMapAdapter.adapt(
		new LinkedHashMap<>()
	);

	private boolean criteriaNativeUsed;
	private boolean allEqualityOperators = true;
	private boolean hasJoin;
	private int orDepth;
	private ExpressionValueContext firstFilteredMemberInOr;
	private boolean allMemberReferencesAreDirect = true;
	private boolean allReferencesResolve = true;

	public PossibleJoinCriteriaListener(@Nonnull AntlrDomainModel domainModel, @Nonnull AntlrClass targetType)
	{
		this.domainModel = Objects.requireNonNull(domainModel);
		this.targetType = Objects.requireNonNull(targetType);
	}

	/**
	 * Returns each criteria that a relationship cannot use, with the problem, for AntlrRelationship to report as a compiler error.
	 */
	@Nonnull
	public OrderedMap<CriteriaExpressionContext, String> getUnsupportedCriteria()
	{
		return this.unsupportedCriteria.asUnmodifiable();
	}

	public boolean hasForeignKeys()
	{
		return (
			this.unsupportedCriteria.isEmpty() &&
			!this.criteriaNativeUsed &&
			this.allEqualityOperators &&
			this.hasJoin &&
			this.allMemberReferencesAreDirect &&
			this.allReferencesResolve
		);
	}

	@Override
	public void enterCriteriaNative(@Nonnull CriteriaNativeContext ctx)
	{
		// NativeAntlrCriteria reports this as a compiler error
		this.criteriaNativeUsed = true;
	}

	@Override
	public void enterCriteriaAll(@Nonnull CriteriaAllContext ctx)
	{
		this.unsupportedCriteria.put(ctx, "cannot use 'all'");
	}

	@Override
	public void enterCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
	{
		super.enterCriteriaOperator(ctx);

		ExpressionValueContext source = ctx.source;
		ExpressionValueContext target = ctx.target;
		OperatorContext operator = ctx.operator();

		if (operator.inOperator() != null || operator.stringOperator() != null)
		{
			// TODO: Support 'in' with a list of literals
			this.unsupportedCriteria.putIfAbsent(ctx, "cannot use the operator '%s'".formatted(operator.getText()));
			return;
		}

		if (PossibleJoinCriteriaListener.isNull(source))
		{
			this.unsupportedCriteria.putIfAbsent(
				ctx,
				"compares null with '%s', and null has to be on the right".formatted(target.getText())
			);
			return;
		}

		if (PossibleJoinCriteriaListener.isNull(target) && operator.equalityOperator() == null)
		{
			this.unsupportedCriteria.putIfAbsent(
				ctx,
				"compares '%s' with null using '%s', and only '==' and '!=' can compare with null".formatted(
					source.getText(),
					operator.getText()
				)
			);
			return;
		}

		boolean noThisReference = source.thisMemberReferencePath() == null && target.thisMemberReferencePath() == null;
		boolean noTypeReference = source.typeMemberReferencePath() == null && target.typeMemberReferencePath() == null;
		if (noThisReference || noTypeReference)
		{
			// This criteria compares a property with a literal or null, so it only filters rows and no foreign key is inferred from it
			this.checkFilterInOr(ctx);
			return;
		}

		this.hasJoin = true;

		if (this.orDepth > 0)
		{
			this.unsupportedCriteria.put(
				ctx,
				"compares '%s' with '%s' inside '||', which can only combine filters that compare a property with a literal or null".formatted(
					source.getText(),
					target.getText()
				)
			);
			return;
		}

		if (ctx.operator().equalityOperator() == null)
		{
			this.allEqualityOperators = false;
		}

		// TODO: check time ranges against time instants
	}

	private static boolean isNull(@Nonnull ExpressionValueContext expressionValue)
	{
		return expressionValue.literal() != null && expressionValue.literal().nullLiteral() != null;
	}

	private void checkFilterInOr(@Nonnull CriteriaOperatorContext ctx)
	{
		if (this.orDepth == 0)
		{
			return;
		}

		ExpressionValueContext filteredMember = PossibleJoinCriteriaListener.isMemberReference(ctx.source) ?
			ctx.source :
			ctx.target;
		if (!PossibleJoinCriteriaListener.isMemberReference(filteredMember))
		{
			return;
		}

		if (this.firstFilteredMemberInOr == null)
		{
			this.firstFilteredMemberInOr = filteredMember;
			return;
		}

		boolean firstIsThis = this.firstFilteredMemberInOr.thisMemberReferencePath() != null;
		boolean currentIsThis = filteredMember.thisMemberReferencePath() != null;
		if (firstIsThis != currentIsThis)
		{
			this.unsupportedCriteria.putIfAbsent(
				ctx,
				"filters '%s' inside the same '||' as '%s', and every filter inside one '||' has to be on the same class".formatted(
					filteredMember.getText(),
					this.firstFilteredMemberInOr.getText()
				)
			);
		}
	}

	private static boolean isMemberReference(@Nonnull ExpressionValueContext expressionValue)
	{
		return expressionValue.thisMemberReferencePath() != null || expressionValue.typeMemberReferencePath() != null;
	}

	@Override
	public void enterCriteriaExpressionOr(@Nonnull CriteriaExpressionOrContext ctx)
	{
		if (this.orDepth == 0)
		{
			this.firstFilteredMemberInOr = null;
		}
		this.orDepth++;
	}

	@Override
	public void exitCriteriaExpressionOr(@Nonnull CriteriaExpressionOrContext ctx)
	{
		this.orDepth--;
	}

	@Override
	public void exitRelationship(@Nonnull RelationshipContext ctx)
	{
		if (!this.hasJoin && this.unsupportedCriteria.isEmpty() && !this.criteriaNativeUsed)
		{
			this.unsupportedCriteria.put(
				ctx.criteriaExpression(),
				"needs a join between a property of 'this' and a property of '%s'".formatted(this.targetType.getName())
			);
		}
	}

	@Override
	public void enterTypeMemberReferencePath(@Nonnull TypeMemberReferencePathContext ctx)
	{
		super.enterTypeMemberReferencePath(ctx);

		ClassReferenceContext classReferenceContext = ctx.classReference();
		List<AssociationEndReferenceContext> associationEndReferenceContexts = ctx.associationEndReference();

		AntlrClass klass = this.domainModel.getClassByName(classReferenceContext.identifier().getText());

		if (klass == AntlrClass.NOT_FOUND || klass == AntlrClass.AMBIGUOUS)
		{
			// The reference phases report this as a compiler error
			this.allReferencesResolve = false;
			return;
		}

		if (klass != this.targetType)
		{
			this.unsupportedCriteria.putIfAbsent(
				PossibleJoinCriteriaListener.getCriteria(ctx),
				"references '%s', and a relationship can only reference 'this' and '%s'".formatted(
					klass.getName(),
					this.targetType.getName()
				)
			);
			return;
		}

		if (!associationEndReferenceContexts.isEmpty())
		{
			this.allMemberReferencesAreDirect = false;
		}
	}

	@Override
	public void enterNativeLiteral(@Nonnull NativeLiteralContext ctx)
	{
		this.unsupportedCriteria.putIfAbsent(
			PossibleJoinCriteriaListener.getCriteria(ctx),
			"cannot use '%s'".formatted(ctx.getText())
		);
	}

	@Override
	public void enterStringLiteral(@Nonnull StringLiteralContext ctx)
	{
		String quotedText = ctx.getText();
		String value = LiteralValueVisitor.replaceEscapeSequences(quotedText.substring(1, quotedText.length() - 1));
		value
			.codePoints()
			.filter((codePoint) -> codePoint > 0xFF)
			.findFirst()
			.ifPresent((codePoint) ->
				// TODO: Support characters above U+00FF
				this.unsupportedCriteria.putIfAbsent(
					PossibleJoinCriteriaListener.getCriteria(ctx),
					"has a string literal with the character '%s' (U+%04X), and a relationship can only use characters up to U+00FF".formatted(
						Character.toString(codePoint),
						codePoint
					)
				)
			);
	}

	@Nonnull
	private static CriteriaExpressionContext getCriteria(@Nonnull ParserRuleContext ctx)
	{
		ParserRuleContext current = ctx;
		while (!(current instanceof CriteriaExpressionContext))
		{
			current = current.getParent();
		}
		return (CriteriaExpressionContext) current;
	}
}
