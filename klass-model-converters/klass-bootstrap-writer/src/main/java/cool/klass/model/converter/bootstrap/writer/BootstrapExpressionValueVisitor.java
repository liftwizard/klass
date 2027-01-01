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

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.value.ExpressionValue;
import cool.klass.model.meta.domain.api.value.ExpressionValueVisitor;
import cool.klass.model.meta.domain.api.value.ParameterReference;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import cool.klass.model.meta.domain.api.value.TypeMemberReferencePath;
import cool.klass.model.meta.domain.api.value.literal.BooleanLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.EnumerationLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.FloatingPointLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.IntegerLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.LiteralListValue;
import cool.klass.model.meta.domain.api.value.literal.NullLiteral;
import cool.klass.model.meta.domain.api.value.literal.StringLiteralValue;
import cool.klass.model.meta.domain.api.value.literal.UserLiteral;
import klass.model.meta.domain.BooleanLiteral;
import klass.model.meta.domain.FloatingPointLiteral;
import klass.model.meta.domain.IntegerLiteral;
import klass.model.meta.domain.LiteralList;
import klass.model.meta.domain.LiteralListElement;
import klass.model.meta.domain.LiteralValue;
import klass.model.meta.domain.MemberReferencePath;
import klass.model.meta.domain.MemberReferencePathAssociationEndMapping;
import klass.model.meta.domain.StringLiteral;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ImmutableMap;

public class BootstrapExpressionValueVisitor
	implements ExpressionValueVisitor
{
	private final ImmutableMap<
		ExpressionValue,
		klass.model.meta.domain.ExpressionValue
	> expressionValuesByExpressionValue;

	private final MutableList<MemberReferencePath> bootstrappedMemberReferencePaths = Lists.mutable.empty();
	private final MutableList<MemberReferencePathAssociationEndMapping> bootstrappedMemberReferencePathAssociationEndMappings =
		Lists.mutable.empty();
	private final MutableList<klass.model.meta.domain.TypeMemberReferencePath> bootstrappedTypeMemberReferencePaths =
		Lists.mutable.empty();
	private final MutableList<klass.model.meta.domain.ThisMemberReferencePath> bootstrappedThisMemberReferencePaths =
		Lists.mutable.empty();

	private final MutableList<LiteralValue> bootstrappedLiteralValues = Lists.mutable.empty();
	private final MutableList<klass.model.meta.domain.NullLiteral> bootstrappedNullLiterals = Lists.mutable.empty();
	private final MutableList<BooleanLiteral> bootstrappedBooleanLiterals = Lists.mutable.empty();
	private final MutableList<IntegerLiteral> bootstrappedIntegerLiterals = Lists.mutable.empty();
	private final MutableList<FloatingPointLiteral> bootstrappedFloatingPointLiterals = Lists.mutable.empty();
	private final MutableList<StringLiteral> bootstrappedStringLiterals = Lists.mutable.empty();
	private final MutableList<klass.model.meta.domain.EnumerationLiteralValue> bootstrappedEnumerationLiteralValues =
		Lists.mutable.empty();
	private final MutableList<LiteralList> bootstrappedLiteralLists = Lists.mutable.empty();
	private final MutableList<LiteralListElement> bootstrappedLiteralListElements = Lists.mutable.empty();

	public BootstrapExpressionValueVisitor(
		ImmutableMap<ExpressionValue, klass.model.meta.domain.ExpressionValue> expressionValuesByExpressionValue
	)
	{
		this.expressionValuesByExpressionValue = Objects.requireNonNull(expressionValuesByExpressionValue);
	}

	public MutableList<MemberReferencePath> getBootstrappedMemberReferencePaths()
	{
		return this.bootstrappedMemberReferencePaths;
	}

	public MutableList<MemberReferencePathAssociationEndMapping> getBootstrappedMemberReferencePathAssociationEndMappings()
	{
		return this.bootstrappedMemberReferencePathAssociationEndMappings;
	}

	public MutableList<klass.model.meta.domain.TypeMemberReferencePath> getBootstrappedTypeMemberReferencePaths()
	{
		return this.bootstrappedTypeMemberReferencePaths;
	}

	public MutableList<klass.model.meta.domain.ThisMemberReferencePath> getBootstrappedThisMemberReferencePaths()
	{
		return this.bootstrappedThisMemberReferencePaths;
	}

	public MutableList<LiteralValue> getBootstrappedLiteralValues()
	{
		return this.bootstrappedLiteralValues;
	}

	public MutableList<klass.model.meta.domain.NullLiteral> getBootstrappedNullLiterals()
	{
		return this.bootstrappedNullLiterals;
	}

	public MutableList<BooleanLiteral> getBootstrappedBooleanLiterals()
	{
		return this.bootstrappedBooleanLiterals;
	}

	public MutableList<IntegerLiteral> getBootstrappedIntegerLiterals()
	{
		return this.bootstrappedIntegerLiterals;
	}

	public MutableList<FloatingPointLiteral> getBootstrappedFloatingPointLiterals()
	{
		return this.bootstrappedFloatingPointLiterals;
	}

	public MutableList<StringLiteral> getBootstrappedStringLiterals()
	{
		return this.bootstrappedStringLiterals;
	}

	public MutableList<klass.model.meta.domain.EnumerationLiteralValue> getBootstrappedEnumerationLiteralValues()
	{
		return this.bootstrappedEnumerationLiteralValues;
	}

	public MutableList<LiteralList> getBootstrappedLiteralLists()
	{
		return this.bootstrappedLiteralLists;
	}

	public MutableList<LiteralListElement> getBootstrappedLiteralListElements()
	{
		return this.bootstrappedLiteralListElements;
	}

	@Override
	public void visitTypeMember(@Nonnull TypeMemberReferencePath typeMemberExpressionValue)
	{
		var bootstrappedExpressionValue = this.addMemberReferencePath(typeMemberExpressionValue);

		var bootstrappedTypeMemberReferencePath = new klass.model.meta.domain.TypeMemberReferencePath();
		this.bootstrappedTypeMemberReferencePaths.add(bootstrappedTypeMemberReferencePath);
		bootstrappedTypeMemberReferencePath.setId(bootstrappedExpressionValue.getId());
	}

	@Override
	public void visitThisMember(@Nonnull ThisMemberReferencePath thisMemberExpressionValue)
	{
		var bootstrappedExpressionValue = this.addMemberReferencePath(thisMemberExpressionValue);

		var bootstrappedThisMemberReferencePath = new klass.model.meta.domain.ThisMemberReferencePath();
		this.bootstrappedThisMemberReferencePaths.add(bootstrappedThisMemberReferencePath);
		bootstrappedThisMemberReferencePath.setId(bootstrappedExpressionValue.getId());
	}

	@Nonnull
	private klass.model.meta.domain.ExpressionValue addMemberReferencePath(
		@Nonnull cool.klass.model.meta.domain.api.value.MemberReferencePath memberReferencePath
	)
	{
		var bootstrappedExpressionValue = this.expressionValuesByExpressionValue.get(memberReferencePath);

		Klass klass = memberReferencePath.getKlass();
		DataTypeProperty property = memberReferencePath.getProperty();

		var bootstrappedMemberReferencePath = new MemberReferencePath();
		this.bootstrappedMemberReferencePaths.add(bootstrappedMemberReferencePath);
		bootstrappedMemberReferencePath.setId(bootstrappedExpressionValue.getId());
		bootstrappedMemberReferencePath.setKlassName(klass.getName());
		bootstrappedMemberReferencePath.setDataTypePropertyOwningClassifierName(
			property.getOwningClassifier().getName()
		);
		bootstrappedMemberReferencePath.setDataTypePropertyName(property.getName());

		memberReferencePath.getAssociationEnds().forEachWithIndex((associationEnd, index) ->
		{
			var bootstrappedMapping = new MemberReferencePathAssociationEndMapping();
			this.bootstrappedMemberReferencePathAssociationEndMappings.add(bootstrappedMapping);
			bootstrappedMapping.setMemberReferencePathId(bootstrappedExpressionValue.getId());
			bootstrappedMapping.setAssociationEndOwningClassifierName(associationEnd.getOwningClassifier().getName());
			bootstrappedMapping.setAssociationEndName(associationEnd.getName());
			bootstrappedMapping.setOrdinal(index);
		});
		return bootstrappedExpressionValue;
	}

	@Override
	public void visitParameterReference(@Nonnull ParameterReference parameterReference)
	{
		// Inserted by BootstrapParameterExpressionValueVisitor, after the parameters it refers to
	}

	@Override
	public void visitBooleanLiteral(@Nonnull BooleanLiteralValue booleanLiteralValue)
	{
		var bootstrappedExpressionValue = this.addLiteralValue(booleanLiteralValue);
		var bootstrappedBooleanLiteral = new BooleanLiteral();
		this.bootstrappedBooleanLiterals.add(bootstrappedBooleanLiteral);
		bootstrappedBooleanLiteral.setId(bootstrappedExpressionValue.getId());
		bootstrappedBooleanLiteral.setValue(booleanLiteralValue.getValue());
	}

	@Nonnull
	private klass.model.meta.domain.ExpressionValue addLiteralValue(
		@Nonnull cool.klass.model.meta.domain.api.value.literal.LiteralValue literalValue
	)
	{
		var bootstrappedExpressionValue = this.expressionValuesByExpressionValue.get(literalValue);
		var bootstrappedLiteralValue = new LiteralValue();
		this.bootstrappedLiteralValues.add(bootstrappedLiteralValue);
		bootstrappedLiteralValue.setId(bootstrappedExpressionValue.getId());
		return bootstrappedExpressionValue;
	}

	@Override
	public void visitIntegerLiteral(@Nonnull IntegerLiteralValue integerLiteralValue)
	{
		var bootstrappedExpressionValue = this.addLiteralValue(integerLiteralValue);
		var bootstrappedIntegerLiteral = new IntegerLiteral();
		this.bootstrappedIntegerLiterals.add(bootstrappedIntegerLiteral);
		bootstrappedIntegerLiteral.setId(bootstrappedExpressionValue.getId());
		bootstrappedIntegerLiteral.setValue(integerLiteralValue.getValue());
	}

	@Override
	public void visitFloatingPointLiteral(@Nonnull FloatingPointLiteralValue floatingPointLiteralValue)
	{
		var bootstrappedExpressionValue = this.addLiteralValue(floatingPointLiteralValue);
		var bootstrappedFloatingPointLiteral = new FloatingPointLiteral();
		this.bootstrappedFloatingPointLiterals.add(bootstrappedFloatingPointLiteral);
		bootstrappedFloatingPointLiteral.setId(bootstrappedExpressionValue.getId());
		bootstrappedFloatingPointLiteral.setValue(floatingPointLiteralValue.getValue());
	}

	@Override
	public void visitStringLiteral(@Nonnull StringLiteralValue stringLiteralValue)
	{
		var bootstrappedExpressionValue = this.addLiteralValue(stringLiteralValue);
		var bootstrappedStringLiteral = new StringLiteral();
		this.bootstrappedStringLiterals.add(bootstrappedStringLiteral);
		bootstrappedStringLiteral.setId(bootstrappedExpressionValue.getId());
		bootstrappedStringLiteral.setValue(stringLiteralValue.getValue());
	}

	@Override
	public void visitEnumerationLiteral(@Nonnull EnumerationLiteralValue enumerationLiteralValue)
	{
		var bootstrappedExpressionValue = this.addLiteralValue(enumerationLiteralValue);
		var bootstrappedEnumerationLiteralValue = new klass.model.meta.domain.EnumerationLiteralValue();
		this.bootstrappedEnumerationLiteralValues.add(bootstrappedEnumerationLiteralValue);
		bootstrappedEnumerationLiteralValue.setId(bootstrappedExpressionValue.getId());
		EnumerationLiteral enumerationLiteral = enumerationLiteralValue.getEnumerationLiteral();
		bootstrappedEnumerationLiteralValue.setEnumerationLiteralEnumerationName(
			enumerationLiteral.getType().getName()
		);
		bootstrappedEnumerationLiteralValue.setEnumerationLiteralName(enumerationLiteral.getName());
	}

	@Override
	public void visitLiteralList(@Nonnull LiteralListValue literalListValue)
	{
		var bootstrappedExpressionValue = this.expressionValuesByExpressionValue.get(literalListValue);
		var bootstrappedLiteralList = new LiteralList();
		this.bootstrappedLiteralLists.add(bootstrappedLiteralList);
		bootstrappedLiteralList.setId(bootstrappedExpressionValue.getId());

		literalListValue.getLiteralValues().forEachWithIndex((literalValue, ordinal) ->
		{
			literalValue.visit(this);

			var bootstrappedLiteral = this.expressionValuesByExpressionValue.get(literalValue);
			var bootstrappedLiteralListElement = new LiteralListElement();
			this.bootstrappedLiteralListElements.add(bootstrappedLiteralListElement);
			bootstrappedLiteralListElement.setLiteralListId(bootstrappedExpressionValue.getId());
			bootstrappedLiteralListElement.setLiteralId(bootstrappedLiteral.getId());
			bootstrappedLiteralListElement.setOrdinal(ordinal);
		});
	}

	@Override
	public void visitUserLiteral(@Nonnull UserLiteral userLiteral)
	{
		// UserLiteral is inserted by BootstrapParameterExpressionValueVisitor
		this.addLiteralValue(userLiteral);
	}

	@Override
	public void visitNullLiteral(@Nonnull NullLiteral nullLiteral)
	{
		var bootstrappedExpressionValue = this.addLiteralValue(nullLiteral);
		var bootstrappedNullLiteral = new klass.model.meta.domain.NullLiteral();
		this.bootstrappedNullLiterals.add(bootstrappedNullLiteral);
		bootstrappedNullLiteral.setId(bootstrappedExpressionValue.getId());
	}
}
