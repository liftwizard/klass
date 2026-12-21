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
import java.util.function.BiFunction;
import java.util.function.Function;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.CompilerWalkState;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrRelationship;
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
import cool.klass.model.converter.compiler.state.operator.AntlrEqualityOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrInOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrInequalityOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrStringOperator;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.converter.compiler.state.value.AntlrMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrParameterReference;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrTypeMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.literal.AbstractAntlrLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrBooleanLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrEnumerationLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrFloatingPointLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrIntegerLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrLiteralListValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrNullLiteral;
import cool.klass.model.converter.compiler.state.value.literal.AntlrStringLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrUserLiteral;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.BooleanLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.CharacterLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaAllContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaEdgePointContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionAndContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionOrContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaNativeContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.EqualityOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.FloatingPointLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.InOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.InequalityOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.IntegerLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.LiteralListContext;
import cool.klass.model.meta.grammar.KlassParser.NativeLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.NullLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.OrderByMemberReferencePathContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterizedPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.RelationshipContext;
import cool.klass.model.meta.grammar.KlassParser.ServiceCriteriaDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.StringLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.StringOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.ThisMemberReferencePathContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;

public class CriteriaPhase
	extends AbstractCompilerPhase
{
	public CriteriaPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterRelationship(@Nonnull RelationshipContext ctx)
	{
		super.enterRelationship(ctx);
		this.compilerState
			.getCompilerWalk()
			.enterExpressionValueOwner(this.compilerState.getCompilerWalk().getAssociation().getRelationship());
	}

	@Override
	public void exitRelationship(@Nonnull RelationshipContext ctx)
	{
		this.compilerState.getCompilerWalk().exitExpressionValueOwner();

		AntlrAssociation association = this.compilerState.getCompilerWalk().getAssociation();
		AntlrRelationship relationship = association.getRelationship();
		if (association.getAssociationEnds().size() == 2 && !association.isManyToMany())
		{
			var listener = new PossibleJoinCriteriaListener(
				this.compilerState.getDomainModel(),
				association.getTargetEnd().getType()
			);
			new ParseTreeWalker().walk(listener, ctx);
			relationship.setUnsupportedCriteria(listener.getUnsupportedCriteria());
			relationship.setStringLiteralsOutsideAscii(listener.getStringLiteralsOutsideAscii());

			if (listener.hasForeignKeys())
			{
				relationship.getCriteria().addForeignKeys();
			}
		}

		super.exitRelationship(ctx);
	}

	@Override
	public void enterParameterizedProperty(@Nonnull ParameterizedPropertyContext ctx)
	{
		super.enterParameterizedProperty(ctx);
		this.compilerState
			.getCompilerWalk()
			.enterExpressionValueOwner(
				this.compilerState.getCompilerWalk().getKlass().getParameterizedPropertyByContext(ctx)
			);
	}

	@Override
	public void exitParameterizedProperty(@Nonnull ParameterizedPropertyContext ctx)
	{
		this.compilerState.getCompilerWalk().exitExpressionValueOwner();
		super.exitParameterizedProperty(ctx);
	}

	@Override
	public void enterServiceCriteriaDeclaration(@Nonnull ServiceCriteriaDeclarationContext ctx)
	{
		super.enterServiceCriteriaDeclaration(ctx);
		this.compilerState
			.getCompilerWalk()
			.enterExpressionValueOwner(
				this.compilerState.getCompilerWalk().getService().getServiceCriteriaByContext(ctx)
			);
	}

	@Override
	public void exitServiceCriteriaDeclaration(@Nonnull ServiceCriteriaDeclarationContext ctx)
	{
		this.compilerState.getCompilerWalk().exitExpressionValueOwner();
		super.exitServiceCriteriaDeclaration(ctx);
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
		this.enterCriteriaElement((owner) -> new OperatorAntlrCriteria(ctx, this.getCompilationUnit(), owner), true);
	}

	@Override
	public void exitCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
	{
		this.exitExpressionValueOwner();
		super.exitCriteriaOperator(ctx);
	}

	@Override
	public void enterEqualityOperator(@Nonnull EqualityOperatorContext ctx)
	{
		super.enterEqualityOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrEqualityOperator(ctx, this.getCompilationUnit(), ctx.getText(), criteria));
	}

	@Override
	public void enterInequalityOperator(@Nonnull InequalityOperatorContext ctx)
	{
		super.enterInequalityOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrInequalityOperator(ctx, this.getCompilationUnit(), ctx.getText(), criteria));
	}

	@Override
	public void enterInOperator(@Nonnull InOperatorContext ctx)
	{
		super.enterInOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrInOperator(ctx, this.getCompilationUnit(), ctx.getText(), criteria));
	}

	@Override
	public void enterStringOperator(@Nonnull StringOperatorContext ctx)
	{
		super.enterStringOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrStringOperator(ctx, this.getCompilationUnit(), ctx.getText(), criteria));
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
	public void enterIntegerLiteral(@Nonnull IntegerLiteralContext ctx)
	{
		super.enterIntegerLiteral(ctx);
		this.enterLiteralValue(ctx, (cu, owner) ->
			new AntlrIntegerLiteralValue(ctx, cu, Long.parseLong(ctx.getText()), owner)
		);
	}

	@Override
	public void enterFloatingPointLiteral(@Nonnull FloatingPointLiteralContext ctx)
	{
		super.enterFloatingPointLiteral(ctx);
		this.enterLiteralValue(ctx, (cu, owner) ->
			new AntlrFloatingPointLiteralValue(ctx, cu, Double.parseDouble(ctx.getText()), owner)
		);
	}

	@Override
	public void enterBooleanLiteral(@Nonnull BooleanLiteralContext ctx)
	{
		super.enterBooleanLiteral(ctx);
		this.enterLiteralValue(ctx, (cu, owner) ->
			new AntlrBooleanLiteralValue(ctx, cu, Boolean.parseBoolean(ctx.getText()), owner)
		);
	}

	@Override
	public void enterCharacterLiteral(@Nonnull CharacterLiteralContext ctx)
	{
		super.enterCharacterLiteral(ctx);
		this.enterLiteralValue(ctx, (cu, owner) ->
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".enterCharacterLiteral() not implemented yet"
			);
		});
	}

	@Override
	public void enterStringLiteral(@Nonnull StringLiteralContext ctx)
	{
		super.enterStringLiteral(ctx);
		String quotedText = ctx.getText();
		this.enterLiteralValue(ctx, (cu, owner) ->
			new AntlrStringLiteralValue(ctx, cu, quotedText.substring(1, quotedText.length() - 1), owner)
		);
	}

	@Override
	public void enterNullLiteral(@Nonnull NullLiteralContext ctx)
	{
		super.enterNullLiteral(ctx);
		this.enterLiteralValue(ctx, (cu, owner) -> new AntlrNullLiteral(ctx, cu, owner));
	}

	private void enterLiteralValue(
		@Nonnull ParserRuleContext ctx,
		@Nonnull BiFunction<Optional<CompilationUnit>, IAntlrElement, AbstractAntlrLiteralValue> literalValueFactory
	)
	{
		if (this.isInExpressionValueOwner())
		{
			var literalContext = (ParserRuleContext) ctx.getParent();
			this.enterExpressionValue(
				literalContext,
				literalValueFactory.apply(this.getCompilationUnit(), this.getOwner())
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
			var parameterReference = new AntlrParameterReference(
				ctx,
				this.getCompilationUnit(),
				ctx.identifier().getText(),
				this.getOwner()
			);
			Optional.ofNullable(this.compilerState.getCompilerWalk().getService()).ifPresent((service) ->
				service.addParameterReference(parameterReference)
			);
			this.enterExpressionValue(ctx, parameterReference);
		}
	}

	@Override
	public void enterThisMemberReferencePath(@Nonnull ThisMemberReferencePathContext ctx)
	{
		super.enterThisMemberReferencePath(ctx);
		if (!(ctx.getParent() instanceof OrderByMemberReferencePathContext))
		{
			this.enterExpressionValue(
				ctx,
				CriteriaPhase.newThisMemberReferencePath(this.compilerState, ctx, this.getOwner())
			);
		}
	}

	@Override
	public void enterTypeMemberReferencePath(@Nonnull TypeMemberReferencePathContext ctx)
	{
		super.enterTypeMemberReferencePath(ctx);
		this.enterExpressionValue(ctx, this.newTypeMemberReferencePath(ctx));
	}

	@Nonnull
	public static AntlrThisMemberReferencePath newThisMemberReferencePath(
		@Nonnull CompilerState compilerState,
		@Nonnull ThisMemberReferencePathContext ctx,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		var compilationUnit = Optional.of(compilerState.getCompilerWalk().getCurrentCompilationUnit());
		var thisReference = (AntlrClass) compilerState.getCompilerWalk().getThisReference();
		MutableList<AntlrAssociationEnd> associationEnds = Lists.mutable.empty();
		AntlrDataTypeProperty<?> dataTypeProperty = CriteriaPhase.resolveMemberReference(
			thisReference,
			ctx.associationEndReference(),
			ctx.dataTypePropertyReference(),
			associationEnds
		);
		compilerState.getDomainModel().addReferencedDataTypeProperty(dataTypeProperty);

		var memberReferencePath = new AntlrThisMemberReferencePath(
			ctx,
			compilationUnit,
			thisReference,
			associationEnds.toImmutable(),
			dataTypeProperty,
			expressionValueOwner
		);
		CriteriaPhase.enterDataTypePropertyReference(
			memberReferencePath,
			ctx.dataTypePropertyReference(),
			compilationUnit
		);
		return memberReferencePath;
	}

	private static void enterDataTypePropertyReference(
		@Nonnull AntlrMemberReferencePath memberReferencePath,
		@Nonnull DataTypePropertyReferenceContext dataTypePropertyReferenceContext,
		@Nonnull Optional<CompilationUnit> compilationUnit
	)
	{
		memberReferencePath.enterDataTypePropertyReference(
			new AntlrDataTypePropertyReference(dataTypePropertyReferenceContext, compilationUnit, memberReferencePath)
		);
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
		AntlrDataTypeProperty<?> dataTypeProperty = CriteriaPhase.resolveMemberReference(
			klass,
			ctx.associationEndReference(),
			ctx.dataTypePropertyReference(),
			associationEnds
		);
		domainModel.addReferencedDataTypeProperty(dataTypeProperty);

		var memberReferencePath = new AntlrTypeMemberReferencePath(
			ctx,
			this.getCompilationUnit(),
			klass,
			associationEnds.toImmutable(),
			dataTypeProperty,
			this.getOwner()
		);
		CriteriaPhase.enterDataTypePropertyReference(
			memberReferencePath,
			ctx.dataTypePropertyReference(),
			this.getCompilationUnit()
		);
		return memberReferencePath;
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
		this.compilerState.getCompilerWalk().exitExpressionValueOwner();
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
		return this.compilerState.getCompilerWalk().hasExpressionValueOwner();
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

	@Nonnull
	private OperatorAntlrCriteria getOperatorCriteria()
	{
		return (OperatorAntlrCriteria) this.getOwner();
	}
}
