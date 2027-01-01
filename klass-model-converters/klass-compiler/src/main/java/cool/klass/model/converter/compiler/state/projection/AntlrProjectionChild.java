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

package cool.klass.model.converter.compiler.state.projection;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AbstractAntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrClassifierReferenceOwner;
import cool.klass.model.converter.compiler.state.AntlrReference;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrParameterizedProperty;
import cool.klass.model.converter.compiler.state.property.AntlrProperty;
import cool.klass.model.meta.domain.projection.AbstractProjectionElement.ProjectionChildBuilder;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public interface AntlrProjectionChild
	extends AntlrProjectionElement, AntlrClassifierReferenceOwner
{
	@Nonnull
	@Override
	ProjectionChildBuilder build();

	@Nonnull
	AntlrReference<? extends AntlrProperty> getPropertyReference();

	@Nonnull
	Optional<AntlrClassifierReference> getDeclaringClassifierReference();

	@Nonnull
	default AntlrClassifier getDeclaringClassifier()
	{
		return this.getDeclaringClassifierReference()
			.map(AntlrClassifierReference::getReferencedDeclaration)
			.orElseGet(this.getParent()::getClassifier);
	}

	@Nonnull
	default AntlrProjection getEnclosingProjection()
	{
		return this.getParent().getEnclosingProjection();
	}

	@Nonnull
	default ImmutableList<IAntlrElement> getPropertyPathElements(@Nonnull AntlrProperty property)
	{
		AntlrClassifier owningClassifier = property.getOwningClassifier();
		AbstractAntlrClassifierReference<?, ?, ?> parentReference = this.getParent().getClassifierReference();
		return this.getParent()
			.getClassifierPathElements()
			.newWithAll(
				parentReference.getReferencedDeclaration().getHierarchy().contains(owningClassifier) ?
					parentReference.getPathTo(owningClassifier) :
					Lists.immutable.empty()
			)
			.newWithAll(
				property.getSurroundingElements().contains(owningClassifier) ?
					Lists.immutable.with(owningClassifier) :
					Lists.immutable.empty()
			)
			.newWithAll(property.getQualifiedNameElements())
			.distinct();
	}

	default boolean isClassifierQualifierNotFound()
	{
		return this.getDeclaringClassifierReference()
			.map(AntlrClassifierReference::getReferencedDeclaration)
			.filter(AntlrClassifier::isNotFound)
			.isPresent();
	}

	default void reportClassifierQualifierNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.getDeclaringClassifierReference().ifPresent((classifierReference) ->
		{
			String message = String.format(
				"Cannot find classifier '%s' that qualifies projection member '%s'.",
				classifierReference.getElementContext().getText(),
				this.getName()
			);
			compilerAnnotationHolder.add("ERR_PRJ_QNF", message, this, classifierReference.getElementContext());
		});
	}

	default ImmutableList<AntlrParameterizedProperty> getParameterizedProperties()
	{
		return this.getDeclaringClassifier().getParameterizedPropertiesByName(this.getName());
	}

	default boolean isParameterizedProperty()
	{
		return this.getParameterizedProperties().notEmpty();
	}

	default void reportParameterizedProperty(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<AntlrParameterizedProperty> parameterizedProperties = this.getParameterizedProperties();
		String message = String.format(
			"Projection '%s' includes parameterized property %s. Projections with parameterized properties are not supported yet.",
			this.getEnclosingProjection(),
			parameterizedProperties.collect((each) -> "'" + each + "'").makeString(" and ")
		);
		compilerAnnotationHolder.add(
			"ERR_PRJ_PPR",
			message,
			Lists.immutable.with(this.getPropertyReference()),
			parameterizedProperties.flatCollect(this::getPropertyPathElements).distinct()
		);
	}

	default void reportPrivateProperty(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrProperty property = this.getPropertyReference().getReferencedDeclaration();
		if (!property.isPrivate())
		{
			return;
		}

		String message = String.format(
			"Projection '%s' includes private property '%s'.",
			this.getEnclosingProjection(),
			property
		);
		compilerAnnotationHolder.add(
			"ERR_PRJ_PRV",
			message,
			Lists.immutable
				.<IAntlrElement>with(this.getPropertyReference())
				.newWithAll(property.getModifiersByName("private")),
			this.getPropertyPathElements(property)
		);
	}

	default void reportRedundantClassifierQualifier(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		boolean canResolveWithoutQualifier
	)
	{
		if (!canResolveWithoutQualifier)
		{
			return;
		}

		this.getDeclaringClassifierReference().ifPresent((classifierReference) ->
		{
			String message = String.format(
				"Redundant classifier qualifier '%s' on projection member '%s'. The property can be resolved without the qualifier.",
				classifierReference.getElementContext().getText(),
				this.getName()
			);
			compilerAnnotationHolder.add("ERR_PRJ_CRF", message, this, classifierReference.getElementContext());
		});
	}
}
