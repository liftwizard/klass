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

import java.util.Optional;
import java.util.function.Function;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.CompilerWalkState;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassReference;
import cool.klass.model.converter.compiler.state.AntlrDataTypeReference;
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
import cool.klass.model.converter.compiler.state.operator.AntlrEqualityOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrInOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrInequalityOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrStringOperator;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.value.AntlrAssociationEndReference;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValueOwner;
import cool.klass.model.converter.compiler.state.value.AntlrMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrParameterReference;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrTypeMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.literal.AbstractAntlrLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrBooleanLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrEnumerationLiteralReference;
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
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaAllContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaEdgePointContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionAndContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionOrContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaNativeContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.DisplayModifierContext;
import cool.klass.model.meta.grammar.KlassParser.EqualityOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.FloatingPointLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.InOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.InequalityOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.IntegerLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.LiteralListContext;
import cool.klass.model.meta.grammar.KlassParser.NativeLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.NullLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.ObjectStorageModifierContext;
import cool.klass.model.meta.grammar.KlassParser.OrderByMemberReferencePathContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.RelationshipContext;
import cool.klass.model.meta.grammar.KlassParser.StringLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.StringOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.ThisMemberReferencePathContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.eclipse.collections.api.factory.Stacks;
import org.eclipse.collections.api.stack.MutableStack;

public class CriteriaPhase
	extends AbstractCompilerPhase
{
	private final MutableStack<IAntlrElement> expressionValueOwners = Stacks.mutable.empty();

	@Nullable
	private AntlrMemberReferencePath memberReferencePath;

	public CriteriaPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void exitRelationship(@Nonnull RelationshipContext ctx)
	{
		AntlrAssociation association = this.compilerState.getCompilerWalk().getAssociation();
		AntlrCriteria criteria = association.getRelationship().getCriteria();
		if (association.getAssociationEnds().size() == 2 && !association.isManyToMany() && criteria.allowsForeignKeys())
		{
			criteria.addForeignKeys();
		}

		super.exitRelationship(ctx);
	}

	@Override
	public void enterCriteriaExpressionAnd(@Nonnull CriteriaExpressionAndContext ctx)
	{
		super.enterCriteriaExpressionAnd(ctx);
		this.enterCriteriaElement((owner) -> new AntlrAndCriteria(ctx, owner), true);
	}

	@Override
	public void exitCriteriaExpressionAnd(@Nonnull CriteriaExpressionAndContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitCriteriaExpressionAnd(ctx);
	}

	@Override
	public void enterCriteriaExpressionOr(@Nonnull CriteriaExpressionOrContext ctx)
	{
		super.enterCriteriaExpressionOr(ctx);
		this.enterCriteriaElement((owner) -> new AntlrOrCriteria(ctx, owner), true);
	}

	@Override
	public void exitCriteriaExpressionOr(@Nonnull CriteriaExpressionOrContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitCriteriaExpressionOr(ctx);
	}

	@Override
	public void enterCriteriaAll(@Nonnull CriteriaAllContext ctx)
	{
		super.enterCriteriaAll(ctx);
		this.enterCriteriaElement((owner) -> new AllAntlrCriteria(ctx, owner), false);
	}

	@Override
	public void enterCriteriaNative(@Nonnull CriteriaNativeContext ctx)
	{
		super.enterCriteriaNative(ctx);
		this.enterCriteriaElement((owner) -> new NativeAntlrCriteria(ctx, owner), false);
	}

	@Override
	public void enterCriteriaEdgePoint(@Nonnull CriteriaEdgePointContext ctx)
	{
		super.enterCriteriaEdgePoint(ctx);
		this.enterCriteriaElement((owner) -> new EdgePointAntlrCriteria(ctx, owner), true);
	}

	@Override
	public void exitCriteriaEdgePoint(@Nonnull CriteriaEdgePointContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitCriteriaEdgePoint(ctx);
	}

	@Override
	public void enterCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
	{
		super.enterCriteriaOperator(ctx);
		this.enterCriteriaElement((owner) -> new OperatorAntlrCriteria(ctx, owner), true);
	}

	@Override
	public void exitCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitCriteriaOperator(ctx);
	}

	@Override
	public void enterEqualityOperator(@Nonnull EqualityOperatorContext ctx)
	{
		super.enterEqualityOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrEqualityOperator(ctx, ctx.getText(), criteria));
	}

	@Override
	public void enterInequalityOperator(@Nonnull InequalityOperatorContext ctx)
	{
		super.enterInequalityOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrInequalityOperator(ctx, ctx.getText(), criteria));
	}

	@Override
	public void enterInOperator(@Nonnull InOperatorContext ctx)
	{
		super.enterInOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrInOperator(ctx, ctx.getText(), criteria));
	}

	@Override
	public void enterStringOperator(@Nonnull StringOperatorContext ctx)
	{
		super.enterStringOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrStringOperator(ctx, ctx.getText(), criteria));
	}

	@Override
	public void enterLiteralList(@Nonnull LiteralListContext ctx)
	{
		super.enterLiteralList(ctx);
		if (!this.isInExpressionValueOwner())
		{
			return;
		}
		var literalListValue = new AntlrLiteralListValue(ctx, this.getOwner());
		this.enterExpressionValue(literalListValue);
		this.expressionValueOwners.push(literalListValue);
	}

	@Override
	public void exitLiteralList(@Nonnull LiteralListContext ctx)
	{
		if (this.isInExpressionValueOwner())
		{
			this.expressionValueOwners.pop();
		}
		super.exitLiteralList(ctx);
	}

	@Override
	public void enterIntegerLiteral(@Nonnull IntegerLiteralContext ctx)
	{
		super.enterIntegerLiteral(ctx);
		this.enterLiteralValue((owner) -> new AntlrIntegerLiteralValue(ctx, Long.parseLong(ctx.getText()), owner));
	}

	@Override
	public void enterFloatingPointLiteral(@Nonnull FloatingPointLiteralContext ctx)
	{
		super.enterFloatingPointLiteral(ctx);
		this.enterLiteralValue((owner) ->
			new AntlrFloatingPointLiteralValue(ctx, Double.parseDouble(ctx.getText()), owner)
		);
	}

	@Override
	public void enterBooleanLiteral(@Nonnull BooleanLiteralContext ctx)
	{
		super.enterBooleanLiteral(ctx);
		this.enterLiteralValue((owner) ->
			new AntlrBooleanLiteralValue(ctx, Boolean.parseBoolean(ctx.getText()), owner)
		);
	}

	@Override
	public void enterCharacterLiteral(@Nonnull CharacterLiteralContext ctx)
	{
		super.enterCharacterLiteral(ctx);
		this.enterLiteralValue((owner) ->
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
		String value = AntlrStringLiteralValue.unquote(ctx.getText());
		this.enterLiteralValue((owner) -> new AntlrStringLiteralValue(ctx, value, owner));
	}

	@Override
	public void enterNullLiteral(@Nonnull NullLiteralContext ctx)
	{
		super.enterNullLiteral(ctx);
		this.enterLiteralValue((owner) -> new AntlrNullLiteral(ctx, owner));
	}

	private void enterLiteralValue(@Nonnull Function<IAntlrElement, AbstractAntlrLiteralValue> literalValueFactory)
	{
		if (this.isInExpressionValueOwner())
		{
			this.enterExpressionValue(literalValueFactory.apply(this.getOwner()));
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
			new AntlrUserLiteral(ctx, this.getOwner(), this.compilerState.getDomainModel().getUserClass())
		);
	}

	@Override
	public void enterParameterReference(@Nonnull ParameterReferenceContext ctx)
	{
		super.enterParameterReference(ctx);
		if (this.isInExpressionValueOwner())
		{
			var parameterReference = new AntlrParameterReference(ctx, ctx.identifier().getText(), this.getOwner());
			Optional.ofNullable(this.compilerState.getCompilerWalk().getService()).ifPresent((service) ->
				service.addParameterReference(parameterReference)
			);
			this.enterExpressionValue(parameterReference);
		}
	}

	@Override
	public void enterObjectStorageModifier(@Nonnull ObjectStorageModifierContext ctx)
	{
		super.enterObjectStorageModifier(ctx);
		// TODO: Once AntlrMemberReferencePath supports classifiers, where it currently only supports classes, resolve the digest path of an interface property too.
		CompilerWalkState compilerWalk = this.compilerState.getCompilerWalk();
		this.expressionValueOwners.push(
			compilerWalk.getThisReference() instanceof AntlrClass ? compilerWalk.getObjectStorage() : null
		);
	}

	@Override
	public void exitObjectStorageModifier(@Nonnull ObjectStorageModifierContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitObjectStorageModifier(ctx);
	}

	@Override
	public void enterOrderByMemberReferencePath(@Nonnull OrderByMemberReferencePathContext ctx)
	{
		super.enterOrderByMemberReferencePath(ctx);
		this.expressionValueOwners.push(this.compilerState.getCompilerWalk().getOrderByMemberReferencePath());
	}

	@Override
	public void exitOrderByMemberReferencePath(@Nonnull OrderByMemberReferencePathContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitOrderByMemberReferencePath(ctx);
	}

	@Override
	public void enterDisplayModifier(@Nonnull DisplayModifierContext ctx)
	{
		super.enterDisplayModifier(ctx);
		// TODO: Once AntlrMemberReferencePath supports classifiers, where it currently only supports classes, resolve the display path of an association end signature too.
		this.expressionValueOwners.push(this.compilerState.getCompilerWalk().getDisplay());
	}

	@Override
	public void exitDisplayModifier(@Nonnull DisplayModifierContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitDisplayModifier(ctx);
	}

	@Override
	public void enterThisMemberReferencePath(@Nonnull ThisMemberReferencePathContext ctx)
	{
		super.enterThisMemberReferencePath(ctx);
		if (this.isInExpressionValueOwner())
		{
			this.memberReferencePath = new AntlrThisMemberReferencePath(
				ctx,
				(AntlrClass) this.compilerState.getCompilerWalk().getThisReference(),
				this.getOwner()
			);
			this.enterExpressionValue(this.memberReferencePath);
		}
	}

	@Override
	public void exitThisMemberReferencePath(@Nonnull ThisMemberReferencePathContext ctx)
	{
		this.memberReferencePath = null;
		super.exitThisMemberReferencePath(ctx);
	}

	@Override
	public void enterTypeMemberReferencePath(@Nonnull TypeMemberReferencePathContext ctx)
	{
		super.enterTypeMemberReferencePath(ctx);
		String className = ctx.classReference().identifier().getText();
		AntlrDomainModel domainModel = this.compilerState.getDomainModel();
		if (this.getOwner() instanceof AntlrLiteralListValue || domainModel.isEnumerationLiteral(ctx))
		{
			AntlrEnumeration enumeration = domainModel.getEnumerationByName(className);
			var enumerationLiteralValue = new AntlrEnumerationLiteralValue(ctx, this.getOwner());
			enumerationLiteralValue.enterEnumerationReference(
				new AntlrDataTypeReference<>(ctx.classReference(), enumerationLiteralValue, enumeration)
			);
			ctx.associationEndReference().forEach((each) ->
				enumerationLiteralValue.enterAssociationEndReference(
					new AntlrAssociationEndReference(each, enumerationLiteralValue, AntlrAssociationEnd.NOT_FOUND)
				)
			);
			enumerationLiteralValue.enterEnumerationLiteralReference(
				new AntlrEnumerationLiteralReference(
					ctx.dataTypePropertyReference(),
					enumerationLiteralValue,
					enumeration.getEnumerationLiteralByName(ctx.dataTypePropertyReference().identifier().getText())
				)
			);
			this.enterExpressionValue(enumerationLiteralValue);
			return;
		}

		this.memberReferencePath = new AntlrTypeMemberReferencePath(ctx, this.getOwner());
		this.enterExpressionValue(this.memberReferencePath);
	}

	@Override
	public void exitTypeMemberReferencePath(@Nonnull TypeMemberReferencePathContext ctx)
	{
		this.memberReferencePath = null;
		super.exitTypeMemberReferencePath(ctx);
	}

	@Override
	public void enterClassReference(@Nonnull ClassReferenceContext ctx)
	{
		super.enterClassReference(ctx);
		if (this.memberReferencePath instanceof AntlrTypeMemberReferencePath typeMemberReferencePath)
		{
			AntlrClass klass = this.compilerState.getDomainModel().getClassByName(ctx.identifier().getText());
			typeMemberReferencePath.enterClassReference(new AntlrClassReference(ctx, typeMemberReferencePath, klass));
		}
	}

	@Override
	public void enterAssociationEndReference(@Nonnull AssociationEndReferenceContext ctx)
	{
		super.enterAssociationEndReference(ctx);
		if (this.memberReferencePath != null)
		{
			// TODO: Or parameterizedPropertyName?
			AntlrAssociationEnd associationEnd = this.memberReferencePath
				.getReferencedClass()
				.getAssociationEndByName(ctx.identifier().getText());
			this.memberReferencePath.enterAssociationEndReference(
				new AntlrAssociationEndReference(ctx, this.memberReferencePath, associationEnd)
			);
		}
	}

	@Override
	public void enterDataTypePropertyReference(@Nonnull DataTypePropertyReferenceContext ctx)
	{
		super.enterDataTypePropertyReference(ctx);
		if (this.memberReferencePath != null)
		{
			AntlrDataTypeProperty<?> dataTypeProperty = this.memberReferencePath
				.getReferencedClass()
				.getDataTypePropertyByName(ctx.identifier().getText());
			this.compilerState.getDomainModel().addReferencedDataTypeProperty(dataTypeProperty);
			this.memberReferencePath.enterDataTypePropertyReference(
				new AntlrDataTypePropertyReference(ctx, this.memberReferencePath, dataTypeProperty)
			);
		}
	}

	private void enterCriteriaElement(
		@Nonnull Function<IAntlrElement, AntlrCriteria> criteriaFactory,
		boolean ownsChildren
	)
	{
		IAntlrElement owner = this.getOwner();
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
			this.expressionValueOwners.push(criteria);
		}
	}

	private void enterExpressionValue(@Nonnull AntlrExpressionValue expressionValue)
	{
		((AntlrExpressionValueOwner) this.getOwner()).enterExpressionValue(expressionValue);
	}

	private boolean isInExpressionValueOwner()
	{
		return this.getOwner() != null;
	}

	@Nullable
	private IAntlrElement getOwner()
	{
		return this.expressionValueOwners.isEmpty() ?
			this.compilerState.getCompilerWalk().getCriteriaOwner() :
			this.expressionValueOwners.peek();
	}

	@Nonnull
	private OperatorAntlrCriteria getOperatorCriteria()
	{
		return (OperatorAntlrCriteria) this.getOwner();
	}
}
