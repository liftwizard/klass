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
import cool.klass.model.converter.compiler.state.AbstractAntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.domain.value.ThisMemberReferencePathImpl.ThisMemberReferencePathBuilder;
import cool.klass.model.meta.grammar.KlassParser.ThisMemberReferencePathContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrThisMemberReferencePath
	extends AntlrMemberReferencePath
{
	@Nonnull
	private final AntlrClass klass;

	private ThisMemberReferencePathBuilder elementBuilder;

	public AntlrThisMemberReferencePath(
		@Nonnull ThisMemberReferencePathContext elementContext,
		@Nonnull AntlrClass klass,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, expressionValueOwner);
		this.klass = Objects.requireNonNull(klass);
	}

	@Nonnull
	@Override
	public AntlrClass getKlass()
	{
		return this.klass;
	}

	@Override
	public boolean isThisMember()
	{
		return true;
	}

	@Nonnull
	@Override
	protected AntlrAssociationEnd getAssociationEnd(@Nonnull AntlrAssociation association)
	{
		return association.getSourceEnd();
	}

	@Nonnull
	@Override
	protected ImmutableList<IAntlrElement> getWrittenClassReferences()
	{
		return Lists.immutable.empty();
	}

	@Nonnull
	@Override
	public ThisMemberReferencePathBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		ImmutableList<AssociationEndBuilder> associationEndBuilders = this.getAssociationEnds().collect(
			AntlrAssociationEnd::getElementBuilder
		);

		this.elementBuilder = new ThisMemberReferencePathBuilder(
			(ThisMemberReferencePathContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.klass.getElementBuilder(),
			associationEndBuilders,
			this.getDataTypePropertyReference().getReferencedDeclaration().getElementBuilder()
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public ThisMemberReferencePathBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportErrors(compilerAnnotationHolder, Lists.immutable.empty());
	}

	public void reportErrors(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> klassReferences
	)
	{
		AntlrClass currentClass = this.reportErrorsAssociationEnds(compilerAnnotationHolder, klassReferences);
		if (currentClass == null || currentClass.isAmbiguous())
		{
			// Covered by ERR_DUP_TOP
			return;
		}

		if (this.getDataTypePropertyReference().getReferencedDeclaration().isNotFound())
		{
			currentClass.reportMemberNotFound(
				compilerAnnotationHolder,
				"ERR_THS_MEM",
				this.getDataTypePropertyReference(),
				this.getOwnerReferences(this.getAssociationEndReferences().size(), klassReferences)
			);
		}
	}

	@Nonnull
	@Override
	public ImmutableList<AntlrType> getPossibleTypes()
	{
		AntlrType type = this.getDataTypePropertyReference().getReferencedDeclaration().getType();
		return type.isError() ? Lists.immutable.empty() : Lists.immutable.with(type);
	}

	@Override
	public void visit(AntlrExpressionValueVisitor visitor)
	{
		visitor.visitThisMember(this);
	}

	@Nonnull
	@Override
	public ThisMemberReferencePathContext getElementContext()
	{
		return (ThisMemberReferencePathContext) super.getElementContext();
	}
}
