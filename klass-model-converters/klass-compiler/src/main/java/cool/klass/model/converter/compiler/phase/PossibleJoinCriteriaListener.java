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
import cool.klass.model.meta.grammar.KlassParser.LiteralContext;
import cool.klass.model.meta.grammar.KlassParser.RelationshipContext;
import cool.klass.model.meta.grammar.KlassParser.StringLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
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

	private final MutableList<StringLiteralContext> stringLiteralsOutsideAscii = Lists.mutable.empty();

	private boolean criteriaNativeUsed;
	private boolean allEqualityOperators = true;
	private boolean hasJoin;
	private int orDepth;
	private boolean allMemberReferencesAreDirect = true;
	private boolean allTypeMembersMatch = true;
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
			this.allTypeMembersMatch &&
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

		boolean noThisReference = source.thisMemberReferencePath() == null && target.thisMemberReferencePath() == null;
		boolean noTypeReference = !this.isTypeMember(source) && !this.isTypeMember(target);
		if (noThisReference || noTypeReference)
		{
			// This criteria compares a property with a literal or null, so it only filters rows and no foreign key is inferred from it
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

	private boolean isTypeMember(@Nonnull ExpressionValueContext expressionValue)
	{
		TypeMemberReferencePathContext typeMemberReferencePath = expressionValue.typeMemberReferencePath();
		return typeMemberReferencePath != null && !this.domainModel.isEnumerationLiteral(typeMemberReferencePath);
	}

	@Override
	public void enterCriteriaExpressionOr(@Nonnull CriteriaExpressionOrContext ctx)
	{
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

		if (this.domainModel.isEnumerationLiteral(ctx))
		{
			return;
		}

		ClassReferenceContext classReferenceContext = ctx.classReference();
		List<AssociationEndReferenceContext> associationEndReferenceContexts = ctx.associationEndReference();

		AntlrClass klass = this.domainModel.getClassByName(classReferenceContext.identifier().getText());

		if (!associationEndReferenceContexts.isEmpty())
		{
			this.allMemberReferencesAreDirect = false;
		}
		else if (klass != this.targetType)
		{
			this.allTypeMembersMatch = false;
		}
		else if (klass.isError())
		{
			this.allReferencesResolve = false;
		}
	}

	/**
	 * Returns each string literal that a relationship cannot use, for AntlrRelationship to report as a compiler error.
	 */
	@Nonnull
	public ImmutableList<StringLiteralContext> getStringLiteralsOutsideAscii()
	{
		return this.stringLiteralsOutsideAscii.toImmutable();
	}

	@Override
	public void enterStringLiteral(@Nonnull StringLiteralContext ctx)
	{
		super.enterStringLiteral(ctx);

		if (
			ctx
				.getText()
				.chars()
				.anyMatch((character) -> character > 127)
		)
		{
			this.stringLiteralsOutsideAscii.add(ctx);
		}
	}

	@Override
	public void enterLiteral(@Nonnull LiteralContext ctx)
	{
		super.enterLiteral(ctx);
		// TODO: Not sure if this should count. But the example is:
		// this.key == Comment.blueprintKey
		//         && Comment.replyToId == null
	}
}
