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

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrDataTypeReference;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.value.AntlrAssociationEndReference;
import cool.klass.model.converter.compiler.state.value.AntlrEnumerationLiteralReference;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValueVisitor;
import cool.klass.model.meta.domain.value.literal.EnumerationLiteralValueImpl.EnumerationLiteralValueBuilder;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;

public final class AntlrEnumerationLiteralValue
	extends AbstractAntlrLiteralValue
{
	@Nonnull
	private final AntlrEnumeration enumeration;

	private final MutableList<AntlrAssociationEndReference> associationEndReferences = Lists.mutable.empty();

	private AntlrDataTypeReference enumerationReference;

	private AntlrEnumerationLiteralReference enumerationLiteralReference;

	private EnumerationLiteralValueBuilder elementBuilder;

	public AntlrEnumerationLiteralValue(
		@Nonnull TypeMemberReferencePathContext elementContext,
		@Nonnull AntlrEnumeration enumeration,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, expressionValueOwner);
		this.enumeration = Objects.requireNonNull(enumeration);
	}

	public void enterEnumerationReference(@Nonnull AntlrDataTypeReference enumerationReference)
	{
		if (this.enumerationReference != null)
		{
			throw new IllegalStateException();
		}
		this.enumerationReference = Objects.requireNonNull(enumerationReference);
	}

	public void enterAssociationEndReference(@Nonnull AntlrAssociationEndReference associationEndReference)
	{
		this.associationEndReferences.add(Objects.requireNonNull(associationEndReference));
	}

	public void enterEnumerationLiteralReference(@Nonnull AntlrEnumerationLiteralReference enumerationLiteralReference)
	{
		if (this.enumerationLiteralReference != null)
		{
			throw new IllegalStateException();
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
		if (this.enumeration.isNotFound())
		{
			String message = String.format(
				"Cannot find enumeration '%s'.",
				this.enumerationReference.getElementContext().getText()
			);
			compilerAnnotationHolder.add("ERR_ENM_REF", message, this.enumerationReference);
			return;
		}

		String enumerationLiteralName = this.enumerationLiteralReference.getElementContext().getText();
		if (this.associationEndReferences.notEmpty())
		{
			String message = String.format(
				"Enumeration '%s' has no association ends, so its literal must follow it directly, as in '%s.%s'.",
				this.enumeration.getName(),
				this.enumeration.getName(),
				enumerationLiteralName
			);
			compilerAnnotationHolder.add("ERR_ENM_END", message, this.associationEndReferences);
			return;
		}

		if (this.enumerationLiteralReference.getEnumerationLiteral().isNotFound())
		{
			String message = String.format(
				"Cannot find enumeration literal '%s.%s'.",
				this.enumeration.getName(),
				enumerationLiteralName
			);
			compilerAnnotationHolder.add("ERR_ENM_LIT", message, this.enumerationLiteralReference);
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
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.enumerationLiteralReference.getEnumerationLiteral().getElementBuilder()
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
		return this.enumeration.isNotFound() ? Lists.immutable.empty() : Lists.immutable.with(this.enumeration);
	}

	@Override
	public void visit(AntlrExpressionValueVisitor visitor)
	{
		visitor.visitEnumerationLiteral(this);
	}
}
