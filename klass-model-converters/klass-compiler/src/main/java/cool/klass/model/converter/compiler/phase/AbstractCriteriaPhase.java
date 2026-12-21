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
import java.util.Optional;
import java.util.function.Function;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.CompilerWalkState;
import cool.klass.model.converter.compiler.phase.criteria.LiteralValueVisitor;
import cool.klass.model.converter.compiler.phase.criteria.OperatorVisitor;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.criteria.AllAntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrAndCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrBinaryCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteriaOwner;
import cool.klass.model.converter.compiler.state.criteria.AntlrOrCriteria;
import cool.klass.model.converter.compiler.state.criteria.EdgePointAntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.NativeAntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.OperatorAntlrCriteria;
import cool.klass.model.converter.compiler.state.operator.AntlrOperator;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.converter.compiler.state.value.AntlrMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrParameterReference;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrTypeMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.literal.AbstractAntlrLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrEnumerationLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrLiteralListValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrUserLiteral;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaAllContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaEdgePointContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionAndContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionOrContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaNativeContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.LiteralContext;
import cool.klass.model.meta.grammar.KlassParser.LiteralListContext;
import cool.klass.model.meta.grammar.KlassParser.NativeLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ThisMemberReferencePathContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;

/**
 * Builds the criteria and expression values under the criteria owner that a subclass enters, keeping each owner on the compiler walk's stack while the walk recurses into it.
 */
public abstract class AbstractCriteriaPhase
	extends AbstractCompilerPhase
{
	protected AbstractCriteriaPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterCriteriaExpressionAnd(@Nonnull CriteriaExpressionAndContext ctx)
	{
		super.enterCriteriaExpressionAnd(ctx);
		this.enterCriteriaElement((owner) -> new AntlrAndCriteria(ctx, this.getCompilationUnit(), owner), true);
	}

	@Override
	public void exitCriteriaExpressionAnd(@Nonnull CriteriaExpressionAndContext ctx)
	{
		this.exitExpressionValueOwner();
		super.exitCriteriaExpressionAnd(ctx);
	}

	@Override
	public void enterCriteriaExpressionOr(@Nonnull CriteriaExpressionOrContext ctx)
	{
		super.enterCriteriaExpressionOr(ctx);
		this.enterCriteriaElement((owner) -> new AntlrOrCriteria(ctx, this.getCompilationUnit(), owner), true);
	}

	@Override
	public void exitCriteriaExpressionOr(@Nonnull CriteriaExpressionOrContext ctx)
	{
		this.exitExpressionValueOwner();
		super.exitCriteriaExpressionOr(ctx);
	}

	@Override
	public void enterCriteriaAll(@Nonnull CriteriaAllContext ctx)
	{
		super.enterCriteriaAll(ctx);
		this.enterCriteriaElement((owner) -> new AllAntlrCriteria(ctx, this.getCompilationUnit(), owner), false);
	}

	@Override
	public void enterCriteriaNative(@Nonnull CriteriaNativeContext ctx)
	{
		super.enterCriteriaNative(ctx);
		this.enterCriteriaElement((owner) -> new NativeAntlrCriteria(ctx, this.getCompilationUnit(), owner), false);
	}

	@Override
	public void enterCriteriaEdgePoint(@Nonnull CriteriaEdgePointContext ctx)
	{
		super.enterCriteriaEdgePoint(ctx);
		this.enterCriteriaElement((owner) -> new EdgePointAntlrCriteria(ctx, this.getCompilationUnit(), owner), true);
	}

	@Override
	public void exitCriteriaEdgePoint(@Nonnull CriteriaEdgePointContext ctx)
	{
		this.exitExpressionValueOwner();
		super.exitCriteriaEdgePoint(ctx);
	}

	@Override
	public void enterCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
	{
		super.enterCriteriaOperator(ctx);
		this.enterCriteriaElement((owner) ->
		{
			AntlrOperator operator = new OperatorVisitor(this.compilerState).visitOperator(ctx.operator());
			var operatorAntlrCriteria = new OperatorAntlrCriteria(ctx, this.getCompilationUnit(), owner, operator);
			// TODO: This is probably backwards
			operator.setOwningOperatorAntlrCriteria(operatorAntlrCriteria);
			return operatorAntlrCriteria;
		}, true);
	}

	@Override
	public void exitCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
	{
		this.exitExpressionValueOwner();
		super.exitCriteriaOperator(ctx);
	}

	@Override
	public void enterLiteralList(@Nonnull LiteralListContext ctx)
	{
		super.enterLiteralList(ctx);
		if (!this.isInExpressionValueOwner())
		{
			return;
		}
		var literalListValue = new AntlrLiteralListValue(ctx, this.getCompilationUnit(), this.getOwner());
		this.enterExpressionValue(ctx, literalListValue);
		this.compilerState.getCompilerWalk().enterExpressionValueOwner(literalListValue);
	}

	@Override
	public void exitLiteralList(@Nonnull LiteralListContext ctx)
	{
		if (this.isInExpressionValueOwner())
		{
			this.compilerState.getCompilerWalk().exitExpressionValueOwner();
		}
		super.exitLiteralList(ctx);
	}

	@Override
	public void enterLiteral(@Nonnull LiteralContext ctx)
	{
		super.enterLiteral(ctx);
		if (this.isInExpressionValueOwner())
		{
			this.enterExpressionValue(
				ctx,
				new LiteralValueVisitor(this.compilerState, this.getOwner()).visitLiteral(ctx)
			);
		}
	}

	@Override
	public void enterNativeLiteral(@Nonnull NativeLiteralContext ctx)
	{
		super.enterNativeLiteral(ctx);
		if (!this.isInExpressionValueOwner())
		{
			return;
		}
		String keyword = ctx.getText();
		if (!"user".equals(keyword))
		{
			throw new AssertionError(keyword);
		}
		this.enterExpressionValue(
			ctx,
			new AntlrUserLiteral(
				ctx,
				this.getCompilationUnit(),
				this.getOwner(),
				this.compilerState.getDomainModel().getUserClass()
			)
		);
	}

	@Override
	public void enterParameterReference(@Nonnull ParameterReferenceContext ctx)
	{
		super.enterParameterReference(ctx);
		if (this.isInExpressionValueOwner())
		{
			this.enterExpressionValue(
				ctx,
				new AntlrParameterReference(ctx, this.getCompilationUnit(), ctx.identifier().getText(), this.getOwner())
			);
		}
	}

	@Override
	public void enterThisMemberReferencePath(@Nonnull ThisMemberReferencePathContext ctx)
	{
		super.enterThisMemberReferencePath(ctx);
		if (this.isInExpressionValueOwner())
		{
			this.enterExpressionValue(ctx, this.newThisMemberReferencePath(ctx, this.getOwner()));
		}
	}

	@Override
	public void enterTypeMemberReferencePath(@Nonnull TypeMemberReferencePathContext ctx)
	{
		super.enterTypeMemberReferencePath(ctx);
		if (this.isInExpressionValueOwner())
		{
			this.enterExpressionValue(ctx, this.newTypeMemberReferencePath(ctx));
		}
	}

	@Nonnull
	protected AntlrThisMemberReferencePath newThisMemberReferencePath(
		@Nonnull ThisMemberReferencePathContext ctx,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		var thisReference = (AntlrClass) this.compilerState.getCompilerWalk().getThisReference();
		MutableList<AntlrAssociationEnd> associationEnds = Lists.mutable.empty();
		AntlrDataTypeProperty<?> dataTypeProperty = AbstractCriteriaPhase.resolveMemberReference(
			thisReference,
			ctx.associationEndReference(),
			ctx.dataTypePropertyReference(),
			associationEnds
		);

		var memberReferencePath = new AntlrThisMemberReferencePath(
			ctx,
			this.getCompilationUnit(),
			thisReference,
			associationEnds.toImmutable(),
			dataTypeProperty,
			expressionValueOwner
		);
		this.enterDataTypePropertyReference(memberReferencePath, ctx.dataTypePropertyReference());
		return memberReferencePath;
	}

	@Nonnull
	private AntlrExpressionValue newTypeMemberReferencePath(@Nonnull TypeMemberReferencePathContext ctx)
	{
		String className = ctx.classReference().identifier().getText();
		AntlrDomainModel domainModel = this.compilerState.getDomainModel();
		if (domainModel.isEnumerationLiteral(ctx))
		{
			AntlrEnumeration enumeration = domainModel.getEnumerationByName(className);
			return new AntlrEnumerationLiteralValue(
				ctx,
				this.getCompilationUnit(),
				enumeration,
				enumeration.getEnumerationLiteralByName(ctx.dataTypePropertyReference().identifier().getText()),
				this.getOwner()
			);
		}

		AntlrClass klass = domainModel.getClassByName(className);
		MutableList<AntlrAssociationEnd> associationEnds = Lists.mutable.empty();
		AntlrDataTypeProperty<?> dataTypeProperty = AbstractCriteriaPhase.resolveMemberReference(
			klass,
			ctx.associationEndReference(),
			ctx.dataTypePropertyReference(),
			associationEnds
		);

		var memberReferencePath = new AntlrTypeMemberReferencePath(
			ctx,
			this.getCompilationUnit(),
			klass,
			associationEnds.toImmutable(),
			dataTypeProperty,
			this.getOwner()
		);
		this.enterDataTypePropertyReference(memberReferencePath, ctx.dataTypePropertyReference());
		return memberReferencePath;
	}

	private void enterDataTypePropertyReference(
		@Nonnull AntlrMemberReferencePath memberReferencePath,
		@Nonnull DataTypePropertyReferenceContext dataTypePropertyReferenceContext
	)
	{
		memberReferencePath.enterDataTypePropertyReference(
			new AntlrDataTypePropertyReference(
				dataTypePropertyReferenceContext,
				this.getCompilationUnit(),
				memberReferencePath
			)
		);
	}

	@Nonnull
	private static AntlrDataTypeProperty<?> resolveMemberReference(
		@Nonnull AntlrClass startClass,
		@Nonnull List<AssociationEndReferenceContext> associationEndReferenceContexts,
		@Nonnull DataTypePropertyReferenceContext dataTypePropertyReferenceContext,
		@Nonnull MutableList<AntlrAssociationEnd> associationEnds
	)
	{
		AntlrClass currentClass = startClass;
		for (AssociationEndReferenceContext associationEndReferenceContext : associationEndReferenceContexts)
		{
			// TODO: Or parameterizedPropertyName?
			String associationEndName = associationEndReferenceContext.identifier().getText();
			AntlrAssociationEnd associationEnd = currentClass.getAssociationEndByName(associationEndName);
			associationEnds.add(associationEnd);
			currentClass = associationEnd.getType();
		}

		String memberName = dataTypePropertyReferenceContext.identifier().getText();
		return currentClass.getDataTypePropertyByName(memberName);
	}

	private void enterCriteriaElement(
		@Nonnull Function<IAntlrElement, AntlrCriteria> criteriaFactory,
		boolean ownsChildren
	)
	{
		CompilerWalkState compilerWalk = this.compilerState.getCompilerWalk();
		if (!compilerWalk.hasExpressionValueOwner())
		{
			return;
		}

		IAntlrElement owner = compilerWalk.getExpressionValueOwner();
		AntlrCriteria criteria = criteriaFactory.apply(owner);
		if (owner instanceof AntlrBinaryCriteria binaryCriteria)
		{
			if (binaryCriteria.getLeft() == null)
			{
				binaryCriteria.setLeft(criteria);
			}
			else
			{
				binaryCriteria.setRight(criteria);
			}
		}
		else
		{
			((AntlrCriteriaOwner) owner).setCriteria(criteria);
		}

		if (ownsChildren)
		{
			compilerWalk.enterExpressionValueOwner(criteria);
		}
	}

	private void exitExpressionValueOwner()
	{
		if (this.compilerState.getCompilerWalk().hasExpressionValueOwner())
		{
			this.compilerState.getCompilerWalk().exitExpressionValueOwner();
		}
	}

	private void enterExpressionValue(@Nonnull ParserRuleContext ctx, @Nonnull AntlrExpressionValue expressionValue)
	{
		IAntlrElement owner = this.getOwner();
		if (owner instanceof OperatorAntlrCriteria operatorCriteria)
		{
			if (ctx.getParent() == operatorCriteria.getElementContext().source)
			{
				operatorCriteria.setSourceValue(expressionValue);
			}
			else
			{
				operatorCriteria.setTargetValue(expressionValue);
			}
		}
		else if (owner instanceof EdgePointAntlrCriteria edgePointCriteria)
		{
			edgePointCriteria.setMemberExpressionValue((AntlrMemberReferencePath) expressionValue);
		}
		else
		{
			((AntlrLiteralListValue) owner).enterLiteral((AbstractAntlrLiteralValue) expressionValue);
		}
	}

	private boolean isInExpressionValueOwner()
	{
		CompilerWalkState compilerWalk = this.compilerState.getCompilerWalk();
		if (!compilerWalk.hasExpressionValueOwner())
		{
			return false;
		}
		IAntlrElement owner = compilerWalk.getExpressionValueOwner();
		return (
			owner instanceof OperatorAntlrCriteria ||
			owner instanceof EdgePointAntlrCriteria ||
			owner instanceof AntlrLiteralListValue
		);
	}

	@Nonnull
	private IAntlrElement getOwner()
	{
		return this.compilerState.getCompilerWalk().getExpressionValueOwner();
	}

	@Nonnull
	private Optional<CompilationUnit> getCompilationUnit()
	{
		return Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit());
	}
}
