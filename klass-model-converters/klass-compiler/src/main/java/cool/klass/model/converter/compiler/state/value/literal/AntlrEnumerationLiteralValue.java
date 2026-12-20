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
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrEnumerationLiteral;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValueVisitor;
import cool.klass.model.meta.domain.value.literal.EnumerationLiteralValueImpl.EnumerationLiteralValueBuilder;
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public final class AntlrEnumerationLiteralValue
	extends AbstractAntlrLiteralValue
{
	@Nonnull
	private final AntlrEnumeration enumeration;

	@Nonnull
	private final AntlrEnumerationLiteral enumerationLiteral;

	private EnumerationLiteralValueBuilder elementBuilder;

	public AntlrEnumerationLiteralValue(
		@Nonnull TypeMemberReferencePathContext elementContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		@Nonnull AntlrEnumeration enumeration,
		@Nonnull AntlrEnumerationLiteral enumerationLiteral,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, compilationUnit, expressionValueOwner);
		this.enumeration = Objects.requireNonNull(enumeration);
		this.enumerationLiteral = Objects.requireNonNull(enumerationLiteral);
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
			// Only a literal list holds a name that is not known to be an enumeration
			ClassReferenceContext enumerationReference = this.getElementContext().classReference();
			String message = String.format("Cannot find enumeration '%s'.", enumerationReference.getText());
			compilerAnnotationHolder.add("ERR_ENM_REF", message, this, enumerationReference);
			return;
		}

		ImmutableList<ParserRuleContext> associationEndReferences = Lists.immutable.withAll(
			this.getElementContext().associationEndReference()
		);
		if (associationEndReferences.notEmpty())
		{
			String message = String.format(
				"Enumeration '%s' has no association ends, so its literal must follow it directly, as in '%s.%s'.",
				this.enumeration.getName(),
				this.enumeration.getName(),
				this.getElementContext().dataTypePropertyReference().getText()
			);
			compilerAnnotationHolder.add("ERR_ENM_END", message, this, associationEndReferences);
			return;
		}

		if (this.enumerationLiteral.isNotFound())
		{
			DataTypePropertyReferenceContext memberReference = this.getElementContext().dataTypePropertyReference();
			String message = String.format(
				"Cannot find enumeration literal '%s.%s'.",
				this.enumeration.getName(),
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
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.enumerationLiteral.getElementBuilder()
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
