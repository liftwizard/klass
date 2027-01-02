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

package cool.klass.model.converter.compiler.state.value.literal;

import java.util.List;
import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrDataTypeReference;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.value.AntlrAssociationEndReference;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValueVisitor;
import cool.klass.model.meta.domain.value.literal.EnumerationLiteralValueImpl.EnumerationLiteralValueBuilder;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;

public final class AntlrEnumerationLiteralValue
	extends AbstractAntlrLiteralValue
{
	private final MutableList<AntlrAssociationEndReference> associationEndReferences = Lists.mutable.empty();

	private AntlrDataTypeReference<AntlrEnumeration> enumerationReference;

	private AntlrEnumerationLiteralReference enumerationLiteralReference;

	private EnumerationLiteralValueBuilder elementBuilder;

	public AntlrEnumerationLiteralValue(
		@Nonnull TypeMemberReferencePathContext elementContext,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, expressionValueOwner);
	}

	public void enterEnumerationReference(@Nonnull AntlrDataTypeReference<AntlrEnumeration> enumerationReference)
	{
		if (this.enumerationReference != null)
		{
			throw new AssertionError();
		}
		this.enumerationReference = Objects.requireNonNull(enumerationReference);
	}

	@Nonnull
	public AntlrDataTypeReference<AntlrEnumeration> getEnumerationReference()
	{
		return Objects.requireNonNull(this.enumerationReference);
	}

	public void enterAssociationEndReference(@Nonnull AntlrAssociationEndReference associationEndReference)
	{
		this.associationEndReferences.add(Objects.requireNonNull(associationEndReference));
	}

	public void enterEnumerationLiteralReference(@Nonnull AntlrEnumerationLiteralReference enumerationLiteralReference)
	{
		if (this.enumerationLiteralReference != null)
		{
			throw new AssertionError();
		}
		this.enumerationLiteralReference = Objects.requireNonNull(enumerationLiteralReference);
	}

	@Nonnull
	@Override
	public TypeMemberReferencePathContext getElementContext()
	{
		return (TypeMemberReferencePathContext) super.getElementContext();
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrEnumeration enumeration = this.enumerationReference.getReferencedDeclaration();
		if (enumeration.isNotFound())
		{
			ClassReferenceContext enumerationReference = this.getElementContext().classReference();
			String message = String.format("Cannot find enumeration '%s'.", enumerationReference.getText());
			compilerAnnotationHolder.add("ERR_ENM_REF", message, this, enumerationReference);
			return;
		}

		List<AssociationEndReferenceContext> endReferences = this.getElementContext().associationEndReference();
		if (!endReferences.isEmpty())
		{
			String message = String.format(
				"Enumeration '%s' has no association ends, so its literal must follow it directly, as in '%s.%s'.",
				enumeration.getName(),
				enumeration.getName(),
				this.getElementContext().dataTypePropertyReference().getText()
			);
			compilerAnnotationHolder.add("ERR_ENM_END", message, this, Lists.immutable.withAll(endReferences));
			return;
		}

		if (this.enumerationLiteralReference.getReferencedDeclaration().isNotFound())
		{
			DataTypePropertyReferenceContext memberReference = this.getElementContext().dataTypePropertyReference();
			String message = String.format(
				"Cannot find enumeration literal '%s.%s'.",
				enumeration.getName(),
				memberReference.getText()
			);
			compilerAnnotationHolder.add("ERR_ENM_LIT", message, this, memberReference);
		}
	}

	@Nonnull
	@Override
	public EnumerationLiteralValueBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.elementBuilder = new EnumerationLiteralValueBuilder(
			this.getElementContext(),
			this.getSourceCodeBuilder(),
			this.enumerationLiteralReference.getReferencedDeclaration().getElementBuilder()
		);
		return this.elementBuilder;
	}

	@Nonnull
	@Override
	public EnumerationLiteralValueBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}

	@Nonnull
	@Override
	public ImmutableList<AntlrType> getPossibleTypes()
	{
		AntlrEnumeration enumeration = this.enumerationReference.getReferencedDeclaration();
		return enumeration.isNotFound() ? Lists.immutable.empty() : Lists.immutable.with(enumeration);
	}

	@Override
	public void visit(AntlrExpressionValueVisitor visitor)
	{
		visitor.visitEnumerationLiteral(this);
	}
}
