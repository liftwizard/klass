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

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassReference;
import cool.klass.model.converter.compiler.state.AntlrClassReferenceOwner;
import cool.klass.model.converter.compiler.state.AntlrRelationship.RelationshipProblem;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.domain.value.TypeMemberReferencePathImpl.TypeMemberReferencePathBuilder;
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrTypeMemberReferencePath
	extends AntlrMemberReferencePath
	implements AntlrClassReferenceOwner
{
	private AntlrClassReference classReference;

	private TypeMemberReferencePathBuilder elementBuilder;

	public AntlrTypeMemberReferencePath(
		@Nonnull TypeMemberReferencePathContext elementContext,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, expressionValueOwner);
	}

	@Nonnull
	@Override
	public AntlrClass getKlass()
	{
		return this.getClassReference().getReferencedDeclaration();
	}

	@Nonnull
	@Override
	protected AntlrAssociationEnd getAssociationEnd(@Nonnull AntlrAssociation association)
	{
		return association.getTargetEnd();
	}

	@Nonnull
	@Override
	protected ImmutableList<IAntlrElement> getWrittenClassReferences()
	{
		return Lists.immutable.with(this.getClassReference());
	}

	@Override
	public void enterClassReference(@Nonnull AntlrClassReference classReference)
	{
		if (this.classReference != null)
		{
			throw new AssertionError();
		}
		this.classReference = Objects.requireNonNull(classReference);
	}

	@Nonnull
	public AntlrClassReference getClassReference()
	{
		return Objects.requireNonNull(this.classReference);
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
			this.getKlass().getElementBuilder(),
			associationEndBuilders,
			this.getDataTypePropertyReference().getReferencedDeclaration().getElementBuilder()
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
		AntlrClass klass = this.getKlass();
		if (klass.isAmbiguous())
		{
			// Covered by ERR_DUP_TOP
			return;
		}

		if (klass.isNotFound())
		{
			ClassReferenceContext offendingToken = this.getElementContext().classReference();

			String message = String.format("Cannot find class or enumeration '%s'.", offendingToken.getText());

			compilerAnnotationHolder.add("ERR_MEM_TYP", message, this, offendingToken);
			return;
		}

		AntlrClass currentClass = this.reportErrorsAssociationEnds(compilerAnnotationHolder, Lists.immutable.empty());
		if (currentClass == null)
		{
			return;
		}

		if (this.getDataTypePropertyReference().getReferencedDeclaration().isNotFound())
		{
			IdentifierContext identifier = this.getElementContext().dataTypePropertyReference().identifier();
			currentClass.reportMemberNotFound(compilerAnnotationHolder, "ERR_TYP_MEM", this, identifier);
		}
	}

	@Nonnull
	@Override
	public ImmutableList<AntlrType> getPossibleTypes()
	{
		AntlrType type = this.getDataTypePropertyReference().getReferencedDeclaration().getType();
		return type.isError() ? Lists.immutable.empty() : Lists.immutable.with(type);
	}

	@Nonnull
	@Override
	public ImmutableList<RelationshipProblem> getRelationshipProblems(@Nonnull IAntlrElement criteria)
	{
		if (this.getKlass().isError())
		{
			return Lists.immutable.empty();
		}

		return this.getSurroundingElement(AntlrAssociation.class)
			.filter(this::isNotTargetTypeOf)
			.map((association) ->
				Lists.immutable.with(
					new RelationshipProblem(
						Lists.immutable.with(criteria),
						association.getAssociationEnds().collect(AntlrAssociationEnd::getTypeReference),
						"can only reference 'this' and '%s'".formatted(association.getTargetEnd().getType().getName())
					)
				)
			)
			.orElseGet(Lists.immutable::empty);
	}

	private boolean isNotTargetTypeOf(@Nonnull AntlrAssociation association)
	{
		AntlrClass targetType = association.getTargetEnd().getType();
		return targetType != this.getKlass() && !targetType.isError();
	}

	@Override
	public boolean allowsForeignKeys()
	{
		AntlrAssociation association = this.getSurroundingElement(AntlrAssociation.class).get();
		return (
			this.getAssociationEnds().isEmpty() &&
			this.getKlass() == association.getTargetEnd().getType() &&
			!this.getKlass().isError()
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
