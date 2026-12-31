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
	extends AntlrProjectionElement, AntlrClassifierReferenceOwner, AntlrReference<AntlrProperty>
{
	@Nonnull
	@Override
	ProjectionChildBuilder build();

	@Nonnull
	AntlrClassifier getDeclaringClassifier();

	@Nonnull
	Optional<AntlrClassifierReference> getClassifierReference();

	default boolean isClassifierQualifierNotFound()
	{
		return this.getClassifierReference().isPresent() && this.getDeclaringClassifier().isNotFound();
	}

	default void reportClassifierQualifierNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrClassifierReference classifierReference = this.getClassifierReference().orElseThrow();
		String message = String.format(
			"Cannot find classifier '%s' that qualifies projection member '%s'.",
			classifierReference,
			this.getName()
		);
		compilerAnnotationHolder.add("ERR_PRJ_QNF", message, classifierReference);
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
		String message = String.format(
			"Projection includes parameterized property '%s'. Projections with parameterized properties are not supported yet.",
			this.getName()
		);
		compilerAnnotationHolder.add(
			"ERR_PRJ_PPR",
			message,
			Lists.immutable.with(this),
			this.getParameterizedProperties()
		);
	}

	default void reportPrivateProperty(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrProperty property
	)
	{
		if (!property.isPrivate())
		{
			return;
		}

		String message = String.format(
			"Projection includes private property '%s.%s'.",
			property.getOwningClassifier().getName(),
			this.getName()
		);
		compilerAnnotationHolder.add(
			"ERR_PRJ_PRV",
			message,
			Lists.immutable.<IAntlrElement>with(this).newWithAll(property.getModifiersByName("private")),
			property.getQualifiedNameElements()
		);
	}

	default void reportRedundantClassifierQualifier(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		boolean canResolveWithoutQualifier
	)
	{
		this.getClassifierReference()
			.filter((ignored) -> canResolveWithoutQualifier)
			.ifPresent((classifierReference) ->
			{
				String message = String.format(
					"Redundant classifier qualifier '%s' on projection member '%s'. The property can be resolved without the qualifier.",
					classifierReference,
					this.getName()
				);
				compilerAnnotationHolder.add("ERR_PRJ_CRF", message, classifierReference);
			});
	}
}
