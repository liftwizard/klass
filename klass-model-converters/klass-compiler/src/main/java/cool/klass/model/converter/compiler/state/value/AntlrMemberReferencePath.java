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
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AbstractAntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrRelationship;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.meta.domain.value.AbstractMemberReferencePath.AbstractMemberReferencePathBuilder;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;

public abstract class AntlrMemberReferencePath
	extends AntlrExpressionValue
{
	private final MutableList<AntlrAssociationEndReference> associationEndReferences = Lists.mutable.empty();

	private AntlrDataTypePropertyReference dataTypePropertyReference;

	protected AntlrMemberReferencePath(
		@Nonnull ParserRuleContext elementContext,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, expressionValueOwner);
	}

	@Nonnull
	public abstract AntlrClass getKlass();

	@Nonnull
	public ImmutableList<IAntlrElement> getKlassReferences()
	{
		return this.getSurroundingElement(AntlrRelationship.class)
			.map((relationship) -> this.getAssociationEnd(relationship.getAssociation()))
			.filter((associationEnd) -> associationEnd.getType() == this.getKlass())
			.map((associationEnd) -> Lists.immutable.<IAntlrElement>with(associationEnd.getTypeReference()))
			.orElseGet(this::getWrittenClassReferences);
	}

	@Nonnull
	protected abstract AntlrAssociationEnd getAssociationEnd(@Nonnull AntlrAssociation association);

	@Nonnull
	protected abstract ImmutableList<IAntlrElement> getWrittenClassReferences();

	@Nonnull
	public ImmutableList<AntlrAssociationEnd> getAssociationEnds()
	{
		return this.associationEndReferences
			.collect(AntlrAssociationEndReference::getReferencedDeclaration)
			.toImmutable();
	}

	@Nonnull
	public AntlrClass getReferencedClass()
	{
		return this.associationEndReferences.isEmpty() ?
			this.getKlass() :
			this.associationEndReferences.getLast().getReferencedDeclaration().getType();
	}

	@Nonnull
	@Override
	public String getKindAndName()
	{
		return String.format("property '%s'", this.dataTypePropertyReference.getReferencedDeclaration());
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getReferences()
	{
		return Lists.immutable.with(this.getDataTypePropertyReference());
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getReferencedDeclarations()
	{
		return Lists.immutable.with(this.dataTypePropertyReference.getReferencedDeclaration());
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getMismatchedTypeElements(@Nonnull ListIterable<AntlrType> expectedTypes)
	{
		return Lists.immutable.with(this.dataTypePropertyReference.getReferencedDeclaration().getDataTypeReference());
	}

	public void enterAssociationEndReference(@Nonnull AntlrAssociationEndReference associationEndReference)
	{
		this.associationEndReferences.add(Objects.requireNonNull(associationEndReference));
	}

	@Nonnull
	public ListIterable<AntlrAssociationEndReference> getAssociationEndReferences()
	{
		return this.associationEndReferences.asUnmodifiable();
	}

	public void enterDataTypePropertyReference(@Nonnull AntlrDataTypePropertyReference dataTypePropertyReference)
	{
		if (this.dataTypePropertyReference != null)
		{
			throw new AssertionError();
		}
		this.dataTypePropertyReference = Objects.requireNonNull(dataTypePropertyReference);
	}

	@Nonnull
	public AntlrDataTypePropertyReference getDataTypePropertyReference()
	{
		return this.dataTypePropertyReference;
	}

	@Nonnull
	@Override
	public abstract AbstractMemberReferencePathBuilder<?> build();

	@Nullable
	protected AntlrClass reportErrorsAssociationEnds(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> klassReferences
	)
	{
		AntlrClass currentClass = this.getKlass();
		for (var i = 0; i < this.associationEndReferences.size(); i++)
		{
			if (currentClass.isError())
			{
				return null;
			}
			AntlrAssociationEnd associationEnd = this.associationEndReferences.get(i).getReferencedDeclaration();
			if (associationEnd.isNotFound())
			{
				currentClass.reportMemberNotFound(
					compilerAnnotationHolder,
					"ERR_MEM_EXP",
					this.associationEndReferences.get(i),
					this.getOwnerReferences(i, klassReferences)
				);
				return null;
			}
			currentClass = associationEnd.getType();
		}
		return currentClass.isError() ? null : currentClass;
	}

	@Nonnull
	protected ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> getOwnerReferences(
		int numAssociationEnds,
		@Nonnull ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> klassReferences
	)
	{
		return numAssociationEnds == 0 ?
			klassReferences :
			Lists.immutable.with(
				this.associationEndReferences
					.get(numAssociationEnds - 1)
					.getReferencedDeclaration()
					.getTypeReference()
			);
	}

	public void reportToManyAssociationEnds(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull String expectation
	)
	{
		ImmutableList<AntlrAssociationEndReference> toManyReferences = this.associationEndReferences
			.select((each) -> each.getReferencedDeclaration().isToMany())
			.toImmutableList();
		if (toManyReferences.isEmpty())
		{
			return;
		}

		ImmutableList<AntlrAssociationEnd> toManyEnds = toManyReferences
			.collect(AntlrAssociationEndReference::getReferencedDeclaration)
			.distinct();
		ImmutableList<String> names = toManyEnds.collect((each) -> String.format("'%s'", each));
		String message =
			names.size() == 1 ?
				String.format("Association end %s is to-many, but %s.", names.getOnly(), expectation) :
				String.format(
					"Association ends %s and %s are to-many, but %s.",
					names.take(names.size() - 1).makeString(),
					names.getLast(),
					expectation
				);
		compilerAnnotationHolder.add(
			annotationCode,
			message,
			Lists.immutable
				.<IAntlrElement>withAll(toManyReferences)
				.newWithAll(toManyEnds.collect(AntlrAssociationEnd::getMultiplicity)),
			toManyEnds.flatCollect(AntlrAssociationEnd::getQualifiedNameElements)
		);
	}
}
