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

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.meta.domain.value.AbstractMemberReferencePath.AbstractMemberReferencePathBuilder;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;

public abstract class AntlrMemberReferencePath
	extends AntlrExpressionValue
{
	@Nonnull
	protected final AntlrClass klass;

	@Nonnull
	protected final ImmutableList<AntlrAssociationEnd> associationEnds;

	@Nonnull
	protected final AntlrDataTypeProperty<?> dataTypeProperty;

	private final MutableList<AntlrAssociationEndReference> associationEndReferences = Lists.mutable.empty();

	private AntlrDataTypePropertyReference dataTypePropertyReference;

	protected AntlrMemberReferencePath(
		@Nonnull ParserRuleContext elementContext,
		@Nonnull AntlrClass klass,
		@Nonnull ImmutableList<AntlrAssociationEnd> associationEnds,
		@Nonnull AntlrDataTypeProperty<?> dataTypeProperty,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		super(elementContext, expressionValueOwner);
		this.klass = Objects.requireNonNull(klass);
		this.associationEnds = Objects.requireNonNull(associationEnds);
		this.dataTypeProperty = Objects.requireNonNull(dataTypeProperty);
	}

	@Nonnull
	public AntlrClass getKlass()
	{
		return this.klass;
	}

	@Nonnull
	public ImmutableList<AntlrAssociationEnd> getAssociationEnds()
	{
		return this.associationEnds;
	}

	@Nonnull
	public AntlrDataTypeProperty<?> getDataTypeProperty()
	{
		return this.dataTypeProperty;
	}

	@Nonnull
	@Override
	public String getKindAndName()
	{
		return String.format(
			"property '%s.%s'",
			this.dataTypeProperty.getOwningClassifier().getName(),
			this.dataTypeProperty.getName()
		);
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getReferences()
	{
		return Lists.immutable.with(this.getDataTypePropertyReference());
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getMismatchedTypeElements(@Nonnull ListIterable<AntlrType> expectedTypes)
	{
		return Lists.immutable.with(this.dataTypeProperty.getDataTypeReference());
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
		@Nonnull List<AssociationEndReferenceContext> associationEndReferenceContexts
	)
	{
		AntlrClass currentClass = this.klass;
		for (var i = 0; i < this.associationEnds.size(); i++)
		{
			AntlrAssociationEnd associationEnd = this.associationEnds.get(i);
			if (associationEnd.isNotFound())
			{
				IdentifierContext identifier = associationEndReferenceContexts.get(i).identifier();
				currentClass.reportMemberNotFound(compilerAnnotationHolder, "ERR_MEM_EXP", this, identifier);
				return null;
			}
			currentClass = associationEnd.getType();
		}
		return currentClass;
	}
}
