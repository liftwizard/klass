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

import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrToken;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.validation.AbstractAntlrNumericPropertyValidation;
import cool.klass.model.converter.compiler.state.value.AbstractAntlrThisMemberReferencePathOwner;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.grammar.KlassParser.ObjectStorageModifierContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;

public class AntlrObjectStorage
	extends AbstractAntlrThisMemberReferencePathOwner
{
	@Nonnull
	private final AntlrDataTypeProperty<?> owningProperty;

	@Nonnull
	private final AntlrToken objectStorageKeyword;

	@Nonnull
	private final AntlrDigestAlgorithm algorithm;

	public AntlrObjectStorage(
		@Nonnull ObjectStorageModifierContext elementContext,
		@Nonnull AntlrDataTypeProperty<?> owningProperty,
		@Nonnull AntlrToken objectStorageKeyword,
		@Nonnull AntlrDigestAlgorithm algorithm
	)
	{
		super(elementContext);
		this.owningProperty = Objects.requireNonNull(owningProperty);
		this.objectStorageKeyword = Objects.requireNonNull(objectStorageKeyword);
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
	public AntlrToken getObjectStorageKeyword()
	{
		return this.objectStorageKeyword;
	}

	@Nonnull
	public AntlrDigestAlgorithm getAlgorithm()
	{
		return this.algorithm;
	}

	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.thisMemberReferencePath.getAssociationEnds().notEmpty())
		{
			this.reportAssociationEndHop(compilerAnnotationHolder);
			return;
		}

		this.thisMemberReferencePath.reportErrors(compilerAnnotationHolder);
		this.algorithm.reportErrors(compilerAnnotationHolder);
		this.reportNonStringContent(compilerAnnotationHolder);

		AntlrDataTypeProperty<?> digest = this.thisMemberReferencePath
			.getDataTypePropertyReference()
			.getReferencedDeclaration();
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
		this.reportNonStringDigest(compilerAnnotationHolder, digest);
		this.reportComputedDigest(compilerAnnotationHolder, digest);
		this.reportInvalidDigestLength(compilerAnnotationHolder, digest);
		this.reportOptionalityMismatch(compilerAnnotationHolder, digest);
		this.reportNonFinalContent(compilerAnnotationHolder, digest);
	}

	// TODO: Allow a digest reached through to-one association ends. It isn't allowed yet because computing the digest on save assumes it sits beside the content in one object.
	private void reportAssociationEndHop(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format(
			"Expected the digest of '%s' to be a property of its own class, not one reached through an association end.",
			this.owningProperty
		);
		compilerAnnotationHolder.add(
			"ERR_OBS_HOP",
			message,
			this.thisMemberReferencePath.getAssociationEndReferences(),
			Lists.immutable
				.<IAntlrElement>withAll(
					this.thisMemberReferencePath.getAssociationEnds().reject(AntlrAssociationEnd::isNotFound)
				)
				.newWithAll(
					this.thisMemberReferencePath
						.getAssociationEnds()
						.flatCollect(AntlrAssociationEnd::getOwnerReferences)
				)
		);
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
			Lists.immutable.with(this.owningProperty.getDataTypeReference(), this.objectStorageKeyword)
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
			Lists.immutable.with(this.thisMemberReferencePath.getDataTypePropertyReference()),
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
			this.thisMemberReferencePath.getDataTypePropertyReference(),
			Lists.immutable
				.with(this.objectStorageKeyword)
				.newWithAll(digest.getObjectStorages().collect((objectStorage) -> objectStorage.objectStorageKeyword)),
			Lists.immutable.with(this.thisMemberReferencePath.getDataTypePropertyReference(), digest),
			AnnotationSeverity.ERROR
		);
	}

	private void reportNonStringDigest(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> digest
	)
	{
		if (AntlrObjectStorage.isString(digest))
		{
			return;
		}

		String message = String.format(
			"Expected digest '%s' of '%s' to have type '%s' but found '%s'.",
			digest,
			this.owningProperty,
			PrimitiveType.STRING,
			digest.getType().getName()
		);
		compilerAnnotationHolder.add(
			"ERR_OBS_DTY",
			message,
			this.thisMemberReferencePath.getDataTypePropertyReference(),
			Lists.immutable.with(this.objectStorageKeyword, digest.getDataTypeReference()),
			Lists.immutable.with(this.thisMemberReferencePath.getDataTypePropertyReference(), digest),
			AnnotationSeverity.ERROR
		);
	}

	private void reportComputedDigest(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> digest
	)
	{
		ListIterable<AntlrModifier> computedModifiers = digest.getModifiers().select(AntlrModifier::isComputedBySystem);
		ListIterable<? extends IAntlrElement> computedElements = digest
			.getAggregation()
			.<ListIterable<? extends IAntlrElement>>map(Lists.immutable::with)
			.orElse(computedModifiers);
		if (computedElements.isEmpty())
		{
			return;
		}

		String message = String.format(
			"Expected digest '%s' of '%s' to be computed from the content, but it is computed as %s.",
			digest,
			this.owningProperty,
			digest
				.getAggregation()
				.map((aggregation) -> "an aggregate")
				.orElseGet(() ->
					computedModifiers.collect((modifier) -> "'" + modifier.getKeyword() + "'").makeString()
				)
		);
		compilerAnnotationHolder.add(
			"ERR_OBS_MOD",
			message,
			this.thisMemberReferencePath.getDataTypePropertyReference(),
			Lists.mutable.<IAntlrElement>with(this.objectStorageKeyword).withAll(computedElements),
			Lists.immutable.with(this.thisMemberReferencePath.getDataTypePropertyReference(), digest),
			AnnotationSeverity.ERROR
		);
	}

	private void reportInvalidDigestLength(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> digest
	)
	{
		if (!this.algorithm.isKnown() || !AntlrObjectStorage.isString(digest) || digest.getAggregation().isPresent())
		{
			return;
		}

		int length = this.algorithm.getHexDigestLength();
		MutableList<AbstractAntlrNumericPropertyValidation> lengthValidations = Lists.mutable
			.<AbstractAntlrNumericPropertyValidation>withAll(digest.getMinLengthValidations())
			.withAll(digest.getMaxLengthValidations());
		boolean missing = digest.getMinLengthValidations().isEmpty() || digest.getMaxLengthValidations().isEmpty();
		if (!missing && lengthValidations.allSatisfy((each) -> each.getNumber() == length))
		{
			return;
		}

		String message = String.format(
			"Expected digest '%s' of '%s' to declare minLength(%d) maxLength(%d), the length of a hex %s digest, but found %s.",
			digest,
			this.owningProperty,
			length,
			length,
			this.algorithm.getName(),
			lengthValidations.isEmpty() ?
				"neither" :
				lengthValidations.collect((each) -> each.getElementContext().getText()).makeString(" ")
		);
		AntlrElement reference = this.thisMemberReferencePath.getDataTypePropertyReference();
		if (lengthValidations.isEmpty())
		{
			compilerAnnotationHolder.add(
				"ERR_OBS_LEN",
				message,
				reference,
				Lists.immutable.with(this.objectStorageKeyword, digest),
				Lists.immutable.with(reference),
				AnnotationSeverity.ERROR
			);
			return;
		}
		compilerAnnotationHolder.add(
			"ERR_OBS_LEN",
			message,
			reference,
			Lists.mutable.<IAntlrElement>with(this.objectStorageKeyword).withAll(lengthValidations),
			Lists.immutable.with(reference, digest),
			AnnotationSeverity.ERROR
		);
	}

	private void reportOptionalityMismatch(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> digest
	)
	{
		if (digest.isOptional() == this.owningProperty.isOptional())
		{
			return;
		}

		if (digest.isKey())
		{
			String message = String.format(
				"Expected 'objectStorage' property '%s' to be required, because its digest '%s' is a key.",
				this.owningProperty,
				digest
			);
			compilerAnnotationHolder.add(
				"ERR_OBS_OPT",
				message,
				Lists.immutable.with(this.owningProperty.getOptionalMarker()),
				Lists.mutable
					.<IAntlrElement>with(this.thisMemberReferencePath.getDataTypePropertyReference(), digest)
					.withAll(digest.getModifiersByName("key"))
			);
			return;
		}

		String message = String.format(
			"Expected 'objectStorage' property '%s' and its digest '%s' to be both optional or both required.",
			this.owningProperty,
			digest
		);
		compilerAnnotationHolder.add(
			"ERR_OBS_OPT",
			message,
			Lists.immutable.with(
				AntlrObjectStorage.getOptionalityElement(this.owningProperty),
				AntlrObjectStorage.getOptionalityElement(digest)
			),
			Lists.immutable.with(this.thisMemberReferencePath.getDataTypePropertyReference(), digest)
		);
	}

	@Nonnull
	private static IAntlrElement getOptionalityElement(@Nonnull AntlrDataTypeProperty<?> property)
	{
		return property.isOptional() ? property.getOptionalMarker() : property.getDataTypeReference();
	}

	private void reportNonFinalContent(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> digest
	)
	{
		if (!digest.isKey() || this.owningProperty.isFinal())
		{
			return;
		}

		String message = String.format(
			"Expected 'objectStorage' property '%s' to be final, because its digest '%s' is a key.",
			this.owningProperty,
			digest
		);
		compilerAnnotationHolder.add(
			"ERR_OBS_FIN",
			message,
			Lists.immutable.with(this.owningProperty),
			Lists.mutable
				.<IAntlrElement>with(this.thisMemberReferencePath.getDataTypePropertyReference(), digest)
				.withAll(digest.getModifiersByName("key"))
		);
	}

	private static boolean isString(@Nonnull AntlrDataTypeProperty<?> property)
	{
		return property.getPrimitiveType().equals(Optional.of(PrimitiveType.STRING));
	}
}
