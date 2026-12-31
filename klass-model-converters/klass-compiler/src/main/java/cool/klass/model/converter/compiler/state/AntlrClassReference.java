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

import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;

public class AntlrClassReference
	extends AbstractAntlrClassifierReference<ClassReferenceContext, AntlrClassReferenceOwner, AntlrClass>
	implements AntlrSelfReportingReference<AntlrClass>
{
	@Nonnull
	private final String notFoundAnnotationCode;

	public AntlrClassReference(
		@Nonnull ClassReferenceContext classReferenceContext,
		@Nonnull AntlrClassReferenceOwner classReferenceOwner,
		@Nonnull AntlrClass klass,
		@Nonnull String notFoundAnnotationCode
	)
	{
		super(classReferenceContext, classReferenceOwner, klass);
		this.notFoundAnnotationCode = Objects.requireNonNull(notFoundAnnotationCode);
	}

	@Nonnull
	@Override
	public ClassReferenceContext getElementContext()
	{
		return (ClassReferenceContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public String getReferenceKind()
	{
		return "class";
	}

	@Nonnull
	@Override
	public String getNotFoundAnnotationCode()
	{
		return this.notFoundAnnotationCode;
	}
}
