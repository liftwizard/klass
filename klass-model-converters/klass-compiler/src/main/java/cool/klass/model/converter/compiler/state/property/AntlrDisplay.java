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

package cool.klass.model.converter.compiler.state.property;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValueOwner;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.meta.domain.value.ThisMemberReferencePathImpl.ThisMemberReferencePathBuilder;
import cool.klass.model.meta.grammar.KlassParser.DisplayModifierContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrDisplay
	extends AntlrElement
	implements AntlrExpressionValueOwner
{
	@Nonnull
	private final AntlrReferenceProperty<?> associationEnd;

	@Nonnull
	private final AntlrModifierKeyword keyword;

	private AntlrThisMemberReferencePath thisMemberReferencePath;

	public AntlrDisplay(
		@Nonnull DisplayModifierContext elementContext,
		@Nonnull AntlrReferenceProperty<?> associationEnd,
		@Nonnull AntlrModifierKeyword keyword
	)
	{
		super(elementContext);
		this.associationEnd = Objects.requireNonNull(associationEnd);
		this.keyword = Objects.requireNonNull(keyword);
	}

	@Nonnull
	@Override
	public DisplayModifierContext getElementContext()
	{
		return (DisplayModifierContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.associationEnd);
	}

	@Nonnull
	public AntlrModifierKeyword getKeyword()
	{
		return this.keyword;
	}

	@Override
	public void enterExpressionValue(@Nonnull AntlrExpressionValue expressionValue)
	{
		if (this.thisMemberReferencePath != null)
		{
			throw new IllegalStateException();
		}
		this.thisMemberReferencePath = (AntlrThisMemberReferencePath) Objects.requireNonNull(expressionValue);
	}

	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.associationEnd.getType().isError())
		{
			return;
		}

		ImmutableList<AntlrAssociationEnd> associationEnds = this.thisMemberReferencePath.getAssociationEnds();
		if (associationEnds.notEmpty() && associationEnds.noneSatisfy(AntlrAssociationEnd::isError))
		{
			if (associationEnds.anySatisfy(AntlrAssociationEnd::isToMany))
			{
				this.thisMemberReferencePath.reportToManyAssociationEnds(
					compilerAnnotationHolder,
					"ERR_DSP_MNY",
					"a display path may not go through a to-many association end"
				);
				return;
			}

			this.reportAssociationEndHop(compilerAnnotationHolder, associationEnds);
			return;
		}

		this.thisMemberReferencePath.reportErrors(
			compilerAnnotationHolder,
			Lists.immutable.with(this.associationEnd.getTypeReference())
		);
		this.reportPrivateProperty(compilerAnnotationHolder);
	}

	private void reportAssociationEndHop(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<AntlrAssociationEnd> associationEnds
	)
	{
		String message = String.format(
			"Association end '%s' may not display a property reached through %s.",
			this.associationEnd,
			associationEnds.collect("association end '%s'"::formatted).makeString(" and ")
		);
		compilerAnnotationHolder.add(
			"ERR_DSP_HOP",
			message,
			this.thisMemberReferencePath.getAssociationEndReferences(),
			this.getAssociationEndNames()
				.newWithAll(associationEnds.flatCollect(AntlrAssociationEnd::getOwnerReferences))
				.newWithAll(associationEnds)
		);
	}

	@Nonnull
	private ImmutableList<IAntlrElement> getAssociationEndNames()
	{
		return this.associationEnd
			.getOwnerReferences()
			.newWith(this.associationEnd)
			.newWith(this.associationEnd.getTypeReference());
	}

	private void reportPrivateProperty(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrDataTypeProperty<?> property = this.thisMemberReferencePath.getDataTypeProperty();
		if (!property.isPrivate())
		{
			return;
		}

		String message = String.format(
			"Association end '%s' may not display private property '%s'.",
			this.associationEnd,
			property
		);
		compilerAnnotationHolder.add(
			"ERR_DSP_PRV",
			message,
			Lists.immutable.<IAntlrElement>with(this.keyword).newWithAll(property.getModifiersByName("private")),
			this.getAssociationEndNames()
				.newWith(this.thisMemberReferencePath.getDataTypePropertyReference())
				.newWith(property.getOwningClassifier())
				.newWithAll(property.getQualifiedNameElements())
		);
	}

	@Nonnull
	public ThisMemberReferencePathBuilder build()
	{
		return this.thisMemberReferencePath.build();
	}
}
