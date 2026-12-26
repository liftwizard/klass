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

package cool.klass.model.converter.compiler.state.criteria;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.operator.AntlrEqualityOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrInequalityOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrStringOperator;
import cool.klass.model.converter.compiler.state.parameter.AntlrParameter;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValueOwner;
import cool.klass.model.converter.compiler.state.value.AntlrMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrTypeMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.literal.AbstractAntlrLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrBooleanLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrFloatingPointLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrIntegerLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrNullLiteral;
import cool.klass.model.converter.compiler.state.value.literal.AntlrStringLiteralValue;
import cool.klass.model.meta.domain.criteria.OperatorCriteriaImpl.OperatorCriteriaBuilder;
import cool.klass.model.meta.grammar.KlassParser.CriteriaOperatorContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.map.OrderedMap;

public class OperatorAntlrCriteria
	extends AntlrCriteria
	implements AntlrExpressionValueOwner
{
	private AntlrOperator operator;

	private AntlrExpressionValue sourceValue;
	private AntlrExpressionValue targetValue;
	private OperatorCriteriaBuilder elementBuilder;

	public OperatorAntlrCriteria(@Nonnull CriteriaOperatorContext elementContext, @Nonnull IAntlrElement criteriaOwner)
	{
		super(elementContext, criteriaOwner);
	}

	public void enterOperator(@Nonnull AntlrOperator operator)
	{
		if (this.operator != null)
		{
			throw new AssertionError();
		}
		this.operator = Objects.requireNonNull(operator);
	}

	@Nonnull
	@Override
	public CriteriaOperatorContext getElementContext()
	{
		return (CriteriaOperatorContext) super.getElementContext();
	}

	@Nonnull
	public AntlrOperator getOperator()
	{
		return this.operator;
	}

	@Nullable
	public AntlrExpressionValue getSourceValue()
	{
		return Objects.requireNonNull(this.sourceValue);
	}

	@Override
	public void enterExpressionValue(@Nonnull AntlrExpressionValue expressionValue)
	{
		if (this.sourceValue == null)
		{
			this.sourceValue = Objects.requireNonNull(expressionValue);
		}
		else if (this.targetValue == null)
		{
			this.targetValue = Objects.requireNonNull(expressionValue);
		}
		else
		{
			throw new IllegalStateException(this.targetValue.toString());
		}
	}

	@Nullable
	public AntlrExpressionValue getTargetValue()
	{
		return Objects.requireNonNull(this.targetValue);
	}

	@Nonnull
	@Override
	public OperatorCriteriaBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException("Element builder already set: " + this.elementBuilder);
		}
		// TODO: Refactor to build the parent before the children
		this.elementBuilder = new OperatorCriteriaBuilder(
			(CriteriaOperatorContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.operator.build(),
			this.sourceValue.build(),
			this.targetValue.build()
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public OperatorCriteriaBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportRelationshipProblem(compilerAnnotationHolder);
		this.sourceValue.reportErrors(compilerAnnotationHolder);
		this.targetValue.reportErrors(compilerAnnotationHolder);
		ListIterable<AntlrType> sourceTypes = this.sourceValue.getPossibleTypes();
		ListIterable<AntlrType> targetTypes = this.targetValue.getPossibleTypes();
		this.operator.checkTypes(compilerAnnotationHolder, sourceTypes, targetTypes);
	}

	@Nonnull
	@Override
	protected Optional<String> getRelationshipProblem()
	{
		String source = this.sourceValue.getElementContext().getText();
		String target = this.targetValue.getElementContext().getText();

		if (this.operator instanceof AntlrStringOperator)
		{
			return Optional.of("cannot use the operator '%s'".formatted(this.operator.getOperatorText()));
		}

		if (this.sourceValue instanceof AntlrNullLiteral)
		{
			return Optional.of("compares null with '%s', and null has to be on the right".formatted(target));
		}

		if (this.targetValue instanceof AntlrNullLiteral && !(this.operator instanceof AntlrEqualityOperator))
		{
			return Optional.of(
				"compares '%s' with null using '%s', and only '==' and '!=' can compare with null".formatted(
					source,
					this.operator.getOperatorText()
				)
			);
		}

		if (this.isJoin() && this.isInsideOr())
		{
			return Optional.of(
				"compares '%s' with '%s' inside '||', which can only combine filters that compare a property with a literal or null".formatted(
					source,
					target
				)
			);
		}

		return this.sourceValue.getRelationshipProblem().or(this.targetValue::getRelationshipProblem);
	}

	@Nonnull
	@Override
	public ImmutableList<OperatorAntlrCriteria> getMemberFilters()
	{
		boolean filtersMember =
			this.sourceValue instanceof AntlrMemberReferencePath ||
			this.targetValue instanceof AntlrMemberReferencePath;
		return filtersMember && !this.isJoin() && this.getRelationshipProblem().isEmpty() ?
			Lists.immutable.with(this) :
			Lists.immutable.empty();
	}

	@Nonnull
	public AntlrMemberReferencePath getFilteredMember()
	{
		return this.sourceValue instanceof AntlrMemberReferencePath memberReferencePath ?
			memberReferencePath :
			(AntlrMemberReferencePath) this.targetValue;
	}

	@Override
	public void resolveServiceVariables(@Nonnull OrderedMap<String, AntlrParameter> formalParametersByName)
	{
		this.sourceValue.resolveServiceVariables(formalParametersByName);
		this.targetValue.resolveServiceVariables(formalParametersByName);
	}

	@Override
	public void resolveTypes()
	{
		ImmutableList<AntlrType> sourcePossibleTypes = this.sourceValue.getPossibleTypes();
		ImmutableList<AntlrType> targetPossibleTypes = this.targetValue.getPossibleTypes();

		if (this.sourceValue instanceof AbstractAntlrLiteralValue literalValue)
		{
			if (targetPossibleTypes.size() != 1)
			{
				return;
			}
			literalValue.setInferredType(targetPossibleTypes.getOnly());
		}
		if (this.targetValue instanceof AbstractAntlrLiteralValue literalValue)
		{
			if (sourcePossibleTypes.size() != 1)
			{
				return;
			}
			literalValue.setInferredType(sourcePossibleTypes.getOnly());
		}
	}

	@Override
	public boolean isMissingJoin()
	{
		return !this.isJoin() && this.getRelationshipProblem().isEmpty();
	}

	@Override
	public boolean allowsForeignKeys()
	{
		// TODO: check time ranges against time instants
		// TODO: Not sure if a literal should count. But the example is:
		// this.key == Comment.blueprintKey
		//         && Comment.replyToId == null
		return (
			this.sourceValue.allowsForeignKeys() &&
			this.targetValue.allowsForeignKeys() &&
			(!this.isJoin() || ("==".equals(this.operator.getOperatorText()) && !this.isInsideOr()))
		);
	}

	@Override
	public void addForeignKeys()
	{
		AntlrAssociation association = this.getSurroundingElement(AntlrAssociation.class).get();

		AntlrAssociationEnd sourceEnd = association.getSourceEnd();
		AntlrAssociationEnd targetEnd = association.getTargetEnd();

		if (!this.isJoin())
		{
			// This criteria compares a property with a literal or null, so it only filters rows and has no foreign keys to add
			return;
		}

		AntlrThisMemberReferencePath thisMemberReferencePath = this.getThisMemberReferencePath();
		AntlrTypeMemberReferencePath typeMemberReferencePath = this.getTypeMemberReferencePath();

		AntlrDataTypeProperty<?> thisDataTypeProperty = thisMemberReferencePath.getDataTypeProperty();
		AntlrDataTypeProperty<?> typeDataTypeProperty = typeMemberReferencePath.getDataTypeProperty();

		if (sourceEnd.isToMany() && targetEnd.isToMany())
		{
			throw new AssertionError("TODO: Support many-to-many associations");
		}

		AntlrAssociationEnd endWithForeignKeys = this.getEndWithForeignKeys(
			association,
			thisDataTypeProperty,
			typeDataTypeProperty
		);

		if (endWithForeignKeys == null)
		{
			return;
		}

		AntlrClass typeWithForeignKeys = endWithForeignKeys.getOwningClassifier();
		if (typeWithForeignKeys.isError())
		{
			return;
		}

		if (!endWithForeignKeys.isToOne())
		{
			throw new AssertionError();
		}

		boolean isTargetEnd = endWithForeignKeys.isTargetEnd();

		AntlrDataTypeProperty<?> foreignKeyProperty = isTargetEnd ? thisDataTypeProperty : typeDataTypeProperty;
		AntlrDataTypeProperty<?> keyProperty = isTargetEnd ? typeDataTypeProperty : thisDataTypeProperty;
		// TODO: Implement unique properties, and assert that the matched key property is EITHER key or unique
		AntlrMemberReferencePath foreignKeyPath = isTargetEnd ? thisMemberReferencePath : typeMemberReferencePath;
		AntlrMemberReferencePath keyPath = isTargetEnd ? typeMemberReferencePath : thisMemberReferencePath;

		endWithForeignKeys.addForeignKeyPropertyMatchingProperty(
			foreignKeyProperty,
			keyProperty,
			foreignKeyPath.getDataTypePropertyReference(),
			keyPath.getDataTypePropertyReference()
		);
	}

	@Override
	public boolean filtersRows()
	{
		// A criteria that compares a property with a literal or null excludes the rows that do not match
		return !this.isJoin();
	}

	@Override
	public boolean canFilterAggregation()
	{
		boolean comparesValues =
			this.operator instanceof AntlrEqualityOperator || this.operator instanceof AntlrInequalityOperator;
		boolean comparesPropertyWithLiteral =
			(this.sourceValue instanceof AntlrMemberReferencePath &&
				OperatorAntlrCriteria.isComparableLiteral(this.targetValue)) ||
			(OperatorAntlrCriteria.isComparableLiteral(this.sourceValue) &&
				this.targetValue instanceof AntlrMemberReferencePath);
		return comparesValues && comparesPropertyWithLiteral;
	}

	private static boolean isComparableLiteral(AntlrExpressionValue expressionValue)
	{
		return (
			expressionValue instanceof AntlrStringLiteralValue ||
			expressionValue instanceof AntlrIntegerLiteralValue ||
			expressionValue instanceof AntlrFloatingPointLiteralValue ||
			expressionValue instanceof AntlrBooleanLiteralValue ||
			expressionValue instanceof AntlrNullLiteral
		);
	}

	@Override
	public void visit(AntlrCriteriaVisitor visitor)
	{
		visitor.visitOperator(this);
	}

	@Nullable
	private AntlrAssociationEnd getEndWithForeignKeys(
		@Nonnull AntlrAssociation association,
		@Nonnull AntlrDataTypeProperty<?> thisDataTypeProperty,
		@Nonnull AntlrDataTypeProperty<?> typeDataTypeProperty
	)
	{
		AntlrAssociationEnd sourceEnd = association.getSourceEnd();
		AntlrAssociationEnd targetEnd = association.getTargetEnd();

		if (targetEnd.isToMany())
		{
			return sourceEnd;
		}

		if (sourceEnd.isToMany())
		{
			return targetEnd;
		}

		// These happen for associations where the owned type has a generated id key.
		// association ServiceHasQueryCriteria
		// {
		//     queryService                  : Service[0..1];
		//     queryCriteria                 : Criteria[0..1] owned;
		//     relationship this.queryCriteriaId == Criteria.id
		// }

		if (thisDataTypeProperty.isKey() && !typeDataTypeProperty.isKey())
		{
			return sourceEnd;
		}

		if (typeDataTypeProperty.isKey() && !thisDataTypeProperty.isKey())
		{
			return targetEnd;
		}

		if (sourceEnd.isToOneRequired() && targetEnd.isToOneOptional())
		{
			return sourceEnd;
		}

		if (targetEnd.isToOneRequired() && sourceEnd.isToOneOptional())
		{
			return targetEnd;
		}

		if (sourceEnd.isToOne() && targetEnd.isToOne())
		{
			if (sourceEnd.isOwned() && !targetEnd.isOwned())
			{
				return targetEnd;
			}
			if (!sourceEnd.isOwned() && targetEnd.isOwned())
			{
				return sourceEnd;
			}
		}

		return null;
	}

	private boolean isJoin()
	{
		boolean hasThisReference =
			this.sourceValue instanceof AntlrThisMemberReferencePath ||
			this.targetValue instanceof AntlrThisMemberReferencePath;
		boolean hasTypeReference =
			this.sourceValue instanceof AntlrTypeMemberReferencePath ||
			this.targetValue instanceof AntlrTypeMemberReferencePath;
		return hasThisReference && hasTypeReference;
	}

	@Nonnull
	private AntlrThisMemberReferencePath getThisMemberReferencePath()
	{
		if (this.sourceValue instanceof AntlrThisMemberReferencePath memberReferencePath)
		{
			return memberReferencePath;
		}

		if (this.targetValue instanceof AntlrThisMemberReferencePath memberReferencePath)
		{
			return memberReferencePath;
		}

		throw new AssertionError();
	}

	@Nonnull
	private AntlrTypeMemberReferencePath getTypeMemberReferencePath()
	{
		if (this.sourceValue instanceof AntlrTypeMemberReferencePath memberReferencePath)
		{
			return memberReferencePath;
		}

		if (this.targetValue instanceof AntlrTypeMemberReferencePath memberReferencePath)
		{
			return memberReferencePath;
		}

		throw new AssertionError();
	}
}
