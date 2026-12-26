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

package cool.klass.model.converter.compiler.state.value;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.domain.value.TypeMemberReferencePathImpl.TypeMemberReferencePathBuilder;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrTypeMemberReferencePath
	extends AntlrMemberReferencePath
{
	private TypeMemberReferencePathBuilder elementBuilder;

	public AntlrTypeMemberReferencePath(
		@Nonnull TypeMemberReferencePathContext elementContext,
		@Nonnull AntlrClass klass,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, klass, expressionValueOwner);
	}

	@Override
	public boolean isThisMember()
	{
		return false;
	}

	@Nonnull
	@Override
	public TypeMemberReferencePathBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		ImmutableList<AssociationEndBuilder> associationEndBuilders = this.getAssociationEnds().collect(
			AntlrAssociationEnd::getElementBuilder
		);

		this.elementBuilder = new TypeMemberReferencePathBuilder(
			(TypeMemberReferencePathContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.klass.getElementBuilder(),
			associationEndBuilders,
			this.getDataTypeProperty().getElementBuilder()
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public TypeMemberReferencePathBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.klass.isAmbiguous())
		{
			// Covered by ERR_DUP_TOP
			return;
		}

		if (this.klass.isNotFound())
		{
			ClassReferenceContext offendingToken = this.getElementContext().classReference();

			String message = String.format("Cannot find class or enumeration '%s'.", offendingToken.getText());

			compilerAnnotationHolder.add("ERR_MEM_TYP", message, this, offendingToken);
			return;
		}

		List<AssociationEndReferenceContext> associationEndReferenceContexts =
			this.getElementContext().associationEndReference();
		AntlrClass currentClass = this.reportErrorsAssociationEnds(
			compilerAnnotationHolder,
			associationEndReferenceContexts
		);
		if (currentClass == null)
		{
			return;
		}

		if (this.getDataTypeProperty().isNotFound())
		{
			IdentifierContext identifier = this.getElementContext().dataTypePropertyReference().identifier();
			currentClass.reportMemberNotFound(compilerAnnotationHolder, "ERR_TYP_MEM", this, identifier);
		}
	}

	@Nonnull
	@Override
	public ImmutableList<AntlrType> getPossibleTypes()
	{
		AntlrType type = this.getDataTypeProperty().getType();
		return type.isError() ? Lists.immutable.empty() : Lists.immutable.with(type);
	}

	@Nonnull
	@Override
	public Optional<String> getRelationshipProblem()
	{
		if (this.klass.isError())
		{
			return Optional.empty();
		}

		return this.getSurroundingElement(AntlrAssociation.class)
			.map((association) -> association.getTargetEnd().getType())
			.filter((targetType) -> targetType != this.klass && !targetType.isError())
			.map((targetType) ->
				"references '%s', and a relationship can only reference 'this' and '%s'".formatted(
					this.klass.getName(),
					targetType.getName()
				)
			);
	}

	@Override
	public boolean allowsForeignKeys()
	{
		AntlrAssociation association = this.getSurroundingElement(AntlrAssociation.class).get();
		return (
			this.getAssociationEnds().isEmpty() &&
			this.klass == association.getTargetEnd().getType() &&
			!this.klass.isError()
		);
	}

	@Override
	public void visit(AntlrExpressionValueVisitor visitor)
	{
		visitor.visitTypeMember(this);
	}

	@Nonnull
	@Override
	public TypeMemberReferencePathContext getElementContext()
	{
		return (TypeMemberReferencePathContext) super.getElementContext();
	}
}
