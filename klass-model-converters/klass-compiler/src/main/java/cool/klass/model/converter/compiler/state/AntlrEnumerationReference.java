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

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.property.AntlrEnumerationProperty;
import cool.klass.model.meta.grammar.KlassParser.EnumerationReferenceContext;

public class AntlrEnumerationReference
	extends AntlrDataTypeReference<AntlrEnumeration>
{
	@Nonnull
	private final AntlrEnumerationProperty enumerationProperty;

	@Nonnull
	private final String notFoundAnnotationCode;

	public AntlrEnumerationReference(
		@Nonnull EnumerationReferenceContext enumerationReferenceContext,
		@Nonnull AntlrEnumerationProperty enumerationProperty,
		@Nonnull AntlrEnumeration enumeration,
		@Nonnull String notFoundAnnotationCode
	)
	{
		super(enumerationReferenceContext, enumerationProperty, enumeration);
		this.enumerationProperty = Objects.requireNonNull(enumerationProperty);
		this.notFoundAnnotationCode = Objects.requireNonNull(notFoundAnnotationCode);
	}

	@Override
	public void reportNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format("Cannot find enumeration '%s'.", this.getElementContext().getText());
		compilerAnnotationHolder.add(this.notFoundAnnotationCode, message, this);
	}

	@Override
	public void reportForwardReference(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String description = String.format(
			"Enumeration property '%s' has a forward reference to enumeration '%s'",
			this.enumerationProperty,
			this
		);
		this.reportForwardReference(
			compilerAnnotationHolder,
			"ERR_FWD_REF",
			description,
			this.enumerationProperty.getQualifiedNameElements().newWith(this.getReferencedDeclaration())
		);
	}
}
