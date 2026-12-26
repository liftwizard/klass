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
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.grammar.KlassParser.ObjectStorageModifierContext;
import org.eclipse.collections.api.factory.Lists;

public class AntlrObjectStorage
	extends AntlrElement
	implements AntlrExpressionValueOwner
{
	@Nonnull
	private final AntlrDataTypeProperty<?> owningProperty;

	@Nonnull
	private final AntlrDigestAlgorithm algorithm;

	private AntlrThisMemberReferencePath digestPath;

	public AntlrObjectStorage(
		@Nonnull ObjectStorageModifierContext elementContext,
		@Nonnull AntlrDataTypeProperty<?> owningProperty,
		@Nonnull AntlrDigestAlgorithm algorithm
	)
	{
		super(elementContext);
		this.owningProperty = Objects.requireNonNull(owningProperty);
		this.algorithm = Objects.requireNonNull(algorithm);
	}

	@Nonnull
	@Override
	public ObjectStorageModifierContext getElementContext()
	{
		return (ObjectStorageModifierContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningProperty);
	}

	@Nonnull
	public AntlrThisMemberReferencePath getDigestPath()
	{
		return this.digestPath;
	}

	@Override
	public void enterExpressionValue(@Nonnull AntlrExpressionValue expressionValue)
	{
		if (this.digestPath != null)
		{
			throw new IllegalStateException();
		}
		this.digestPath = (AntlrThisMemberReferencePath) Objects.requireNonNull(expressionValue);
	}

	@Nonnull
	public AntlrDigestAlgorithm getAlgorithm()
	{
		return this.algorithm;
	}

	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.digestPath.reportErrors(compilerAnnotationHolder);
		this.algorithm.reportErrors(compilerAnnotationHolder);
		this.reportNonStringContent(compilerAnnotationHolder);

		AntlrDataTypeProperty<?> digest = this.digestPath.getDataTypeProperty();
		if (digest.isNotFound())
		{
			return;
		}
		if (digest == this.owningProperty)
		{
			this.reportSelfDigest(compilerAnnotationHolder);
			return;
		}

		this.reportObjectStorageDigest(compilerAnnotationHolder, digest);
	}

	private void reportNonStringContent(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (AntlrObjectStorage.isString(this.owningProperty))
		{
			return;
		}

		String message = String.format(
			"Expected 'objectStorage' property '%s' to have type '%s' but found '%s'.",
			this.owningProperty,
			PrimitiveType.STRING,
			this.owningProperty.getType().getName()
		);
		compilerAnnotationHolder.add(
			"ERR_OBS_CTY",
			message,
			this,
			Lists.immutable.with(
				this.owningProperty.getTypeParserRuleContext(),
				this.getElementContext().objectStorageKeyword()
			)
		);
	}

	private void reportSelfDigest(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format(
			"Expected the digest of '%s' to be another property, not itself.",
			this.owningProperty
		);
		compilerAnnotationHolder.add(
			"ERR_OBS_SLF",
			message,
			Lists.immutable.with(this.digestPath.getDataTypePropertyReference()),
			Lists.immutable.with(this.owningProperty)
		);
	}

	private void reportObjectStorageDigest(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> digest
	)
	{
		if (digest.getObjectStorages().size() != 1)
		{
			return;
		}

		String message = String.format(
			"Expected property '%s' to either be a digest or have one, but it is the digest of '%s' and has its own 'objectStorage'.",
			digest,
			this.owningProperty
		);
		compilerAnnotationHolder.add(
			"ERR_OBS_OBS",
			message,
			Lists.immutable.with(this.digestPath.getDataTypePropertyReference(), digest.getObjectStorages().getOnly()),
			Lists.immutable.with(digest)
		);
	}

	private static boolean isString(@Nonnull AntlrDataTypeProperty<?> property)
	{
		return property.getPrimitiveType().equals(Optional.of(PrimitiveType.STRING));
	}
}
