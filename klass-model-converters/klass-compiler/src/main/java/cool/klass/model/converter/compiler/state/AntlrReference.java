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

package cool.klass.model.converter.compiler.state;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public interface AntlrReference<T extends IAntlrElement>
	extends IAntlrElement
{
	@Nonnull
	T getReferencedDeclaration();

	default void reportNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".reportNotFound() not implemented yet"
		);
	}

	boolean isForwardReference(IAntlrElement other);

	default void reportForwardReference(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".reportForwardReference() not implemented yet"
		);
	}

	default void reportForwardReference(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull String description
	)
	{
		this.reportForwardReference(
			compilerAnnotationHolder,
			annotationCode,
			description,
			Lists.immutable.with(this.getReferencedDeclaration())
		);
	}

	default void reportForwardReference(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull String description,
		@Nonnull ImmutableList<IAntlrElement> relatedElements
	)
	{
		String message = String.format(
			"%s on line %d, which is declared later in the source file '%s' on line %d.",
			description,
			this.getElementContext().getStart().getLine(),
			this.getCompilationUnit().get(),
			this.getReferencedDeclaration().getElementContext().getStart().getLine()
		);
		compilerAnnotationHolder.add(annotationCode, message, Lists.immutable.with(this), relatedElements);
	}
}
