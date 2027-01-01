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
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AbstractAntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.criteria.OperatorAntlrCriteria;
import cool.klass.model.converter.compiler.state.operator.AntlrEqualityOperator;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.store.StoredKeyPath;
import cool.klass.model.converter.compiler.state.value.literal.AntlrNullLiteral;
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

	@Nonnull
	private Optional<AntlrAssociationEnd> comparedReference = Optional.empty();

	@Nonnull
	private Optional<StoredKeyPath> comparedKeyPath = Optional.empty();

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
	public ImmutableList<AntlrAssociationEnd> getAssociationEnds()
	{
		return this.associationEndReferences
			.collect(AntlrAssociationEndReference::getReferencedDeclaration)
			.toImmutable()
			.newWithAll(this.comparedKeyPath.map(StoredKeyPath::associationEnds).orElseGet(Lists.immutable::empty));
	}

	@Nonnull
	public AntlrDataTypeProperty<?> getDataTypeProperty()
	{
		return this.comparedKeyPath
			.<AntlrDataTypeProperty<?>>map(StoredKeyPath::property)
			.orElseGet(this.dataTypePropertyReference::getReferencedDeclaration);
	}

	@Nonnull
	public Optional<AntlrAssociationEnd> getComparedReference()
	{
		return this.comparedReference;
	}

	public void enterComparedReference(@Nonnull AntlrAssociationEnd associationEnd)
	{
		this.comparedReference = Optional.of(associationEnd);
	}

	public void setComparedKeyPath(@Nonnull StoredKeyPath comparedKeyPath)
	{
		this.comparedKeyPath = Optional.of(comparedKeyPath);
	}

	protected boolean isWithinClass()
	{
		return this.associationEndReferences.isEmpty();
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
		return String.format("property '%s'", this.getDataTypeProperty());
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
		return Lists.immutable.with(this.getDataTypeProperty());
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getMismatchedTypeElements(@Nonnull ListIterable<AntlrType> expectedTypes)
	{
		return Lists.immutable.with(this.getDataTypeProperty().getDataTypeReference());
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

	protected void reportComparedReference(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrAssociationEnd associationEnd
	)
	{
		if (!this.isComparedWithNull())
		{
			compilerAnnotationHolder.add(
				"ERR_REF_CMP",
				"Association end '%s' can only be compared with null, using one of ['==', '!='].".formatted(
					associationEnd
				),
				this,
				Lists.immutable.with(this.getSurroundingElement().orElseThrow()),
				associationEnd.getQualifiedNameElements(),
				AnnotationSeverity.ERROR
			);
			return;
		}
		if (associationEnd.getOwningAssociation().hasFilteredRelationship())
		{
			compilerAnnotationHolder.add(
				"ERR_REF_FLT",
				"Association end '%s' has a filtered relationship, so it can't be compared with null.".formatted(
					associationEnd
				),
				Lists.immutable
					.<IAntlrElement>with(this)
					.newWithAll(
						associationEnd.getOwningAssociation().getRelationship().getCriteria().getFilterCriteria()
					),
				associationEnd.getQualifiedNameElements()
			);
			return;
		}
		if (associationEnd.getOwningClassifier() != this.getReferencedClass())
		{
			// TODO: Join to the superclass's table to compare a reference that it holds
			compilerAnnotationHolder.add(
				"ERR_REF_INH",
				"Comparing association end '%s' with null is not supported yet because '%s' inherits it.".formatted(
					associationEnd,
					this.getReferencedClass()
				),
				Lists.immutable.with(this),
				associationEnd.getQualifiedNameElements().newWith(this.getReferencedClass())
			);
			return;
		}
		if (this.comparedKeyPath.isEmpty() && associationEnd.getOwningAssociation().isJoined())
		{
			AntlrAssociation association = associationEnd.getOwningAssociation();
			compilerAnnotationHolder.add(
				"ERR_REF_COL",
				"Association end '%s' can't be compared with null because the reference is held by '%s'.".formatted(
					associationEnd,
					association.isManyToMany() ? association : associationEnd.getOpposite()
				),
				Lists.immutable.with(this),
				associationEnd
					.getQualifiedNameElements()
					.newWithAll(
						association.isManyToMany() ?
							Lists.immutable.with(association) :
							associationEnd.getOpposite().getQualifiedNameElements()
					)
			);
		}
	}

	private boolean isComparedWithNull()
	{
		return (
			this.getSurroundingElement().orElseThrow() instanceof OperatorAntlrCriteria criteria &&
			criteria.getOperator() instanceof AntlrEqualityOperator &&
			criteria.getTargetValue() instanceof AntlrNullLiteral
		);
	}

	@Nullable
	protected AntlrClass reportErrorsAssociationEnds(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> klassReferences
	)
	{
		AntlrClass currentClass = this.getKlass();
		for (var i = 0; i < this.associationEndReferences.size(); i++)
		{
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
		return currentClass;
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
