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
import java.util.Optional;

import javax.annotation.Nonnull;

import org.antlr.v4.runtime.ParserRuleContext;

public class AntlrDataTypeReference<T extends AntlrType>
	extends AntlrElement
	implements AntlrSelfReportingReference<T>
{
	@Nonnull
	private final IAntlrElement dataTypeReferenceOwner;

	@Nonnull
	private final T dataType;

	@Nonnull
	private final Optional<String> notFoundAnnotationCode;

	public AntlrDataTypeReference(
		@Nonnull ParserRuleContext dataTypeReferenceContext,
		@Nonnull IAntlrElement dataTypeReferenceOwner,
		@Nonnull T dataType
	)
	{
		this(dataTypeReferenceContext, dataTypeReferenceOwner, dataType, Optional.empty());
	}

	public AntlrDataTypeReference(
		@Nonnull ParserRuleContext dataTypeReferenceContext,
		@Nonnull IAntlrElement dataTypeReferenceOwner,
		@Nonnull T dataType,
		@Nonnull Optional<String> notFoundAnnotationCode
	)
	{
		super(dataTypeReferenceContext);
		this.dataTypeReferenceOwner = Objects.requireNonNull(dataTypeReferenceOwner);
		this.dataType = Objects.requireNonNull(dataType);
		this.notFoundAnnotationCode = Objects.requireNonNull(notFoundAnnotationCode);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.dataTypeReferenceOwner);
	}

	@Nonnull
	@Override
	public T getReferencedDeclaration()
	{
		return this.dataType;
	}

	@Nonnull
	@Override
	public String getReferenceKind()
	{
		return "enumeration";
	}

	@Nonnull
	@Override
	public String getNotFoundAnnotationCode()
	{
		return this.notFoundAnnotationCode.orElseThrow();
	}
}
