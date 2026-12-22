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

import java.util.List;
import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.meta.grammar.KlassBaseListener;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaAllContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionOrContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaNativeContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.ExpressionValueContext;
import cool.klass.model.meta.grammar.KlassParser.LiteralContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;

public class PossibleJoinCriteriaListener
	extends KlassBaseListener
{
	@Nonnull
	private final AntlrDomainModel domainModel;

	@Nonnull
	private final AntlrClass targetType;

	private boolean allCriteriaSupported = true;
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

	public boolean hasForeignKeys()
	{
		return (
			this.allCriteriaSupported &&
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
		this.allCriteriaSupported = false;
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
			this.allCriteriaSupported = false;
			return;
		}

		if (!"==".equals(ctx.operator().getText()))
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

	@Override
	public void enterLiteral(@Nonnull LiteralContext ctx)
	{
		super.enterLiteral(ctx);
		// TODO: Not sure if this should count. But the example is:
		// this.key == Comment.blueprintKey
		//         && Comment.replyToId == null
	}
}
