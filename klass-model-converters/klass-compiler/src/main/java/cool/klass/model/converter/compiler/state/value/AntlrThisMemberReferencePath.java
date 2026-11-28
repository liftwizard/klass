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

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrEnumerationProperty;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.domain.value.ThisMemberReferencePathImpl.ThisMemberReferencePathBuilder;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.ThisMemberReferencePathContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrThisMemberReferencePath
	extends AntlrMemberReferencePath
{
	// A class, or an interface for objectStorage(this.digest, "algorithm") on an interface property
	@Nonnull
	private final AntlrClassifier classifier;

	private ThisMemberReferencePathBuilder elementBuilder;

	public AntlrThisMemberReferencePath(
		@Nonnull ThisMemberReferencePathContext elementContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		@Nonnull AntlrClassifier classifier,
		@Nonnull ImmutableList<AntlrAssociationEnd> associationEnds,
		@Nonnull AntlrDataTypeProperty<?> dataTypeProperty,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, compilationUnit, associationEnds, dataTypeProperty, expressionValueOwner);
		this.classifier = Objects.requireNonNull(classifier);
	}

	@Nonnull
	@Override
	public ThisMemberReferencePathBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		ImmutableList<AssociationEndBuilder> associationEndBuilders = this.associationEnd.collect(
			AntlrAssociationEnd::getElementBuilder
		);

		this.elementBuilder = new ThisMemberReferencePathBuilder(
			(ThisMemberReferencePathContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.getKlass().getElementBuilder(),
			associationEndBuilders,
			this.dataTypeProperty.getElementBuilder()
		);
		return this.elementBuilder;
	}

	@Nonnull
	private AntlrClass getKlass()
	{
		if (this.classifier instanceof AntlrClass klass)
		{
			return klass;
		}
		// Only criteria build paths, and criteria are declared in classes. An interface's objectStorage path is never built.
		throw new IllegalStateException("Expected a class but found " + this.classifier);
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
		List<AssociationEndReferenceContext> associationEndReferenceContexts =
			this.getElementContext().associationEndReference();
		AntlrClassifier currentClass = this.reportErrorsAssociationEnds(
			compilerAnnotationHolder,
			this.classifier,
			associationEndReferenceContexts
		);
		if (currentClass == null || currentClass == AntlrClass.AMBIGUOUS)
		{
			// Covered by ERR_DUP_TOP
			return;
		}

		if (this.dataTypeProperty == AntlrEnumerationProperty.NOT_FOUND)
		{
			IdentifierContext identifier = this.getElementContext().memberReference().identifier();
			String message = String.format("Cannot find member '%s.%s'.", currentClass.getName(), identifier.getText());
			compilerAnnotationHolder.add("ERR_THS_MEM", message, this, identifier);
		}

		this.reportObjectStorageMember(compilerAnnotationHolder, this.getElementContext().memberReference());
	}

	@Nonnull
	@Override
	public ImmutableList<AntlrType> getPossibleTypes()
	{
		AntlrType type = this.dataTypeProperty.getType();
		return type == AntlrEnumeration.NOT_FOUND || type == AntlrEnumeration.AMBIGUOUS ?
			Lists.immutable.empty() :
			Lists.immutable.with(type);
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
