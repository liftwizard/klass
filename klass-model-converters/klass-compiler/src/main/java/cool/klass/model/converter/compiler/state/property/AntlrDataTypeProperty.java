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

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.OverridingMethodsMustInvokeSuper;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.validation.AbstractAntlrNumericPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AbstractAntlrPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMaxLengthPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMaxPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMinLengthPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMinPropertyValidation;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.meta.domain.api.DataType;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.property.AbstractDataTypeProperty.DataTypePropertyBuilder;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.domain.property.validation.AbstractPropertyValidation.PropertyValidationBuilder;
import cool.klass.model.meta.domain.property.validation.MaxLengthPropertyValidationImpl.MaxLengthPropertyValidationBuilder;
import cool.klass.model.meta.domain.property.validation.MaxPropertyValidationImpl.MaxPropertyValidationBuilder;
import cool.klass.model.meta.domain.property.validation.MinLengthPropertyValidationImpl.MinLengthPropertyValidationBuilder;
import cool.klass.model.meta.domain.property.validation.MinPropertyValidationImpl.MinPropertyValidationBuilder;
import cool.klass.model.meta.grammar.KlassParser.ClassDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.DigestAlgorithmContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.ObjectStorageModifierContext;
import cool.klass.model.meta.grammar.KlassParser.PrimitivePropertyContext;
import cool.klass.model.meta.grammar.KlassParser.ThisMemberReferencePathContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.impl.tuple.Tuples;

public abstract class AntlrDataTypeProperty<T extends DataType>
	extends AntlrProperty
{
	// <editor-fold desc="AMBIGUOUS">
	public static final AntlrDataTypeProperty AMBIGUOUS = new AntlrDataTypeProperty(
		new ClassDeclarationContext(AMBIGUOUS_PARENT, -1),
		Optional.empty(),
		-1,
		AMBIGUOUS_IDENTIFIER_CONTEXT,
		AntlrClassifier.AMBIGUOUS,
		false
	)
	{
		@Override
		protected ParserRuleContext getTypeParserRuleContext()
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".getTypeParserRuleContext() not implemented yet"
			);
		}

		@Nonnull
		@Override
		public AntlrType getType()
		{
			return AntlrEnumeration.AMBIGUOUS;
		}

		@Nonnull
		@Override
		public DataTypePropertyBuilder build()
		{
			throw new UnsupportedOperationException(this.getClass().getSimpleName() + ".build() not implemented yet");
		}

		@Nonnull
		@Override
		public DataTypePropertyBuilder getElementBuilder()
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".getElementBuilder() not implemented yet"
			);
		}

		@Override
		public String getTypeName()
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".getTypeName() not implemented yet"
			);
		}

		@Override
		protected void reportInvalidIdProperties(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".reportInvalidIdProperties() not implemented yet"
			);
		}
	};
	// </editor-fold>

	// <editor-fold desc="NOT_FOUND">
	public static final AntlrDataTypeProperty NOT_FOUND = new AntlrDataTypeProperty(
		new ClassDeclarationContext(NOT_FOUND_PARENT, -1),
		Optional.empty(),
		-1,
		NOT_FOUND_IDENTIFIER_CONTEXT,
		AntlrClassifier.NOT_FOUND,
		false
	)
	{
		@Override
		protected ParserRuleContext getTypeParserRuleContext()
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".getTypeParserRuleContext() not implemented yet"
			);
		}

		@Nonnull
		@Override
		public AntlrType getType()
		{
			return AntlrEnumeration.NOT_FOUND;
		}

		@Nonnull
		@Override
		public DataTypePropertyBuilder build()
		{
			throw new UnsupportedOperationException(this.getClass().getSimpleName() + ".build() not implemented yet");
		}

		@Nonnull
		@Override
		public DataTypePropertyBuilder getElementBuilder()
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".getElementBuilder() not implemented yet"
			);
		}

		@Override
		public String getTypeName()
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".getTypeName() not implemented yet"
			);
		}

		@Override
		protected void reportInvalidIdProperties(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".reportInvalidIdProperties() not implemented yet"
			);
		}
	};
	// </editor-fold>

	private static final ImmutableList<String> OBJECT_STORAGE_ALGORITHMS = Lists.immutable.with("sha256");

	private static final ImmutableList<PrimitiveType> ALLOWED_VERSION_TYPES = Lists.immutable.with(
		PrimitiveType.INTEGER,
		PrimitiveType.LONG
	);

	protected final boolean isOptional;

	@Nonnull
	protected final AntlrClassifier owningClassifier;

	protected final MutableList<AbstractAntlrPropertyValidation> validations = Lists.mutable.empty();
	protected final MutableList<AntlrMinLengthPropertyValidation> minLengthValidations = Lists.mutable.empty();
	protected final MutableList<AntlrMaxLengthPropertyValidation> maxLengthValidations = Lists.mutable.empty();
	protected final MutableList<AntlrMinPropertyValidation> minValidations = Lists.mutable.empty();
	protected final MutableList<AntlrMaxPropertyValidation> maxValidations = Lists.mutable.empty();

	private final MutableOrderedMap<
		AntlrAssociationEnd,
		MutableList<AntlrDataTypeProperty<?>>
	> keysMatchingThisForeignKey = OrderedMapAdapter.adapt(new LinkedHashMap<>());
	private final MutableOrderedMap<
		AntlrAssociationEnd,
		MutableList<AntlrDataTypeProperty<?>>
	> foreignKeysMatchingThisKey = OrderedMapAdapter.adapt(new LinkedHashMap<>());

	// The digest named by objectStorage(this.digest, "algorithm"), resolved once the class's properties are known
	@Nullable
	private AntlrThisMemberReferencePath objectStorageDigestPath;

	@Nullable
	private DigestAlgorithmContext objectStorageAlgorithmContext;

	protected AntlrDataTypeProperty(
		@Nonnull ParserRuleContext elementContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		int ordinal,
		@Nonnull IdentifierContext nameContext,
		@Nonnull AntlrClassifier owningClassifier,
		boolean isOptional
	)
	{
		super(elementContext, compilationUnit, ordinal, nameContext);
		this.isOptional = isOptional;
		this.owningClassifier = Objects.requireNonNull(owningClassifier);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningClassifier);
	}

	protected abstract ParserRuleContext getTypeParserRuleContext();

	public void setObjectStorage(
		@Nonnull AntlrThisMemberReferencePath objectStorageDigestPath,
		@Nonnull DigestAlgorithmContext objectStorageAlgorithmContext
	)
	{
		if (this.objectStorageDigestPath != null)
		{
			// A second objectStorage(...) on the same property is reported as ERR_DUP_MOD
			return;
		}
		this.objectStorageDigestPath = Objects.requireNonNull(objectStorageDigestPath);
		this.objectStorageAlgorithmContext = Objects.requireNonNull(objectStorageAlgorithmContext);
	}

	public Optional<AntlrThisMemberReferencePath> getObjectStorageDigestPath()
	{
		return Optional.ofNullable(this.objectStorageDigestPath);
	}

	/**
	 * {@return the algorithm named in {@code objectStorage(this.digest, "algorithm")}, without its quotes}
	 */
	public Optional<String> getObjectStorageAlgorithm()
	{
		return Optional.ofNullable(this.objectStorageAlgorithmContext).map((context) ->
		{
			String quoted = context.StringLiteral().getText();
			return quoted.substring(1, quoted.length() - 1);
		});
	}

	public boolean isKey()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isKey);
	}

	public boolean isId()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isId);
	}

	public boolean isUserId()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isUserId);
	}

	public boolean isAudit()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isAudit);
	}

	public boolean isCreatedOn()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isCreatedOn);
	}

	public boolean isOptional()
	{
		return this.isOptional;
	}

	public boolean isSystem()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isSystem);
	}

	public boolean isValid()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isValid);
	}

	public boolean isValidRange()
	{
		return this.isValid() && !this.isFrom() && !this.isTo();
	}

	public boolean isValidFrom()
	{
		return this.isValid() && this.isFrom();
	}

	public boolean isValidTo()
	{
		return this.isValid() && this.isTo();
	}

	public boolean isSystemRange()
	{
		return this.isSystem() && !this.isFrom() && !this.isTo();
	}

	public boolean isSystemFrom()
	{
		return this.isSystem() && this.isFrom();
	}

	public boolean isSystemTo()
	{
		return this.isSystem() && this.isTo();
	}

	public boolean isFrom()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isFrom);
	}

	public boolean isTo()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isTo);
	}

	public void setKeyMatchingThisForeignKey(AntlrAssociationEnd associationEnd, AntlrDataTypeProperty<?> keyProperty)
	{
		this.keysMatchingThisForeignKey.computeIfAbsent(associationEnd, (k) -> Lists.mutable.empty()).add(keyProperty);
	}

	public void setForeignKeyMatchingThisKey(
		AntlrAssociationEnd associationEnd,
		AntlrDataTypeProperty<?> foreignKeyProperty
	)
	{
		this.foreignKeysMatchingThisKey
			.computeIfAbsent(associationEnd, (k) -> Lists.mutable.empty())
			.add(foreignKeyProperty);
	}

	public void addMinLengthValidation(AntlrMinLengthPropertyValidation minLengthValidation)
	{
		this.validations.add(minLengthValidation);
		this.minLengthValidations.add(minLengthValidation);
	}

	public void addMaxLengthValidation(AntlrMaxLengthPropertyValidation maxLengthValidation)
	{
		this.validations.add(maxLengthValidation);
		this.maxLengthValidations.add(maxLengthValidation);
	}

	public void addMinValidation(AntlrMinPropertyValidation minValidation)
	{
		this.validations.add(minValidation);
		this.minValidations.add(minValidation);
	}

	public void addMaxValidation(AntlrMaxPropertyValidation maxValidation)
	{
		this.validations.add(maxValidation);
		this.maxValidations.add(maxValidation);
	}

	public ListIterable<AbstractAntlrPropertyValidation> getValidations()
	{
		return this.validations;
	}

	public ListIterable<AntlrMinLengthPropertyValidation> getMinLengthValidations()
	{
		return this.minLengthValidations;
	}

	public ListIterable<AntlrMaxLengthPropertyValidation> getMaxLengthValidations()
	{
		return this.maxLengthValidations;
	}

	public ListIterable<AntlrMinPropertyValidation> getMinValidations()
	{
		return this.minValidations;
	}

	public ListIterable<AntlrMaxPropertyValidation> getMaxValidations()
	{
		return this.maxValidations;
	}

	@Nonnull
	@Override
	public abstract DataTypePropertyBuilder<T, ?, ?> getElementBuilder();

	@Nonnull
	@Override
	public AntlrClassifier getOwningClassifier()
	{
		return this.owningClassifier;
	}

	public ImmutableList<AntlrDataTypeProperty<?>> getOverriddenProperties()
	{
		return this.owningClassifier.getOverriddenDataTypeProperties(this.getName());
	}

	// <editor-fold desc="Perform Compilation">
	@Nonnull
	@Override
	public abstract DataTypePropertyBuilder<T, ?, ?> build();

	protected void buildValidations()
	{
		Optional<MinLengthPropertyValidationBuilder> minLengthPropertyValidationBuilders = this.minLengthValidations
			.collect(AntlrMinLengthPropertyValidation::build)
			.detectOptional((x) -> true);
		Optional<MaxLengthPropertyValidationBuilder> maxLengthPropertyValidationBuilders = this.maxLengthValidations
			.collect(AntlrMaxLengthPropertyValidation::build)
			.detectOptional((x) -> true);
		Optional<MinPropertyValidationBuilder> minPropertyValidationBuilders = this.minValidations
			.collect(AntlrMinPropertyValidation::build)
			.detectOptional((x) -> true);
		Optional<MaxPropertyValidationBuilder> maxPropertyValidationBuilders = this.maxValidations
			.collect(AntlrMaxPropertyValidation::build)
			.detectOptional((x) -> true);

		MutableList<PropertyValidationBuilder<?>> propertyValidationBuilders = this.validations.collect(
			AbstractAntlrPropertyValidation::getElementBuilder
		);

		this.getElementBuilder().setMinLengthPropertyValidationBuilder(minLengthPropertyValidationBuilders);
		this.getElementBuilder().setMaxLengthPropertyValidationBuilder(maxLengthPropertyValidationBuilders);
		this.getElementBuilder().setMinPropertyValidationBuilder(minPropertyValidationBuilders);
		this.getElementBuilder().setMaxPropertyValidationBuilder(maxPropertyValidationBuilders);
		this.getElementBuilder().setPropertyValidationBuilders(propertyValidationBuilders.toImmutable());
	}

	public void build2()
	{
		MutableOrderedMap<AssociationEndBuilder, DataTypePropertyBuilder<?, ?, ?>> keysMatchingThisForeignKey =
			this.keysMatchingThisForeignKey.collect((associationEnd, dataTypeProperties) ->
				Tuples.pair(associationEnd.getElementBuilder(), dataTypeProperties.getOnly().getElementBuilder())
			);

		this.getElementBuilder().setKeyBuildersMatchingThisForeignKey(keysMatchingThisForeignKey.asUnmodifiable());

		MutableOrderedMap<AssociationEndBuilder, DataTypePropertyBuilder<?, ?, ?>> foreignKeysMatchingThisKey =
			this.foreignKeysMatchingThisKey.collect((associationEnd, dataTypeProperties) ->
				Tuples.pair(associationEnd.getElementBuilder(), dataTypeProperties.getOnly().getElementBuilder())
			);

		this.getElementBuilder().setForeignKeyBuildersMatchingThisKey(foreignKeysMatchingThisKey.asUnmodifiable());

		this.getElementBuilder().setObjectStorageDigestPropertyBuilder(
			this.getObjectStorageDigestPath()
				.map(AntlrThisMemberReferencePath::getDataTypeProperty)
				.<DataTypePropertyBuilder<?, ?, ?>>map(AntlrDataTypeProperty::getElementBuilder)
		);
		this.getElementBuilder().setObjectStorageDigestAssociationEndBuilders(
			this.getObjectStorageDigestPath()
				.map((path) -> path.getAssociationEnds().collect(AntlrAssociationEnd::getElementBuilder))
				.orElse(Lists.immutable.empty())
		);
		this.getObjectStorageDigestPath()
			.flatMap((path) -> path.getAssociationEnds().getLastOptional())
			.ifPresent((lastHop) ->
				lastHop.getType().getElementBuilder().addObjectStorageContentAcrossHops(this.getElementBuilder())
			);
		this.getElementBuilder().setObjectStorageAlgorithm(this.getObjectStorageAlgorithm());
	}

	// </editor-fold>

	// <editor-fold desc="Report Compiler Errors">
	@Override
	@OverridingMethodsMustInvokeSuper
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		super.reportErrors(compilerAnnotationHolder);

		this.reportDuplicateValidations(compilerAnnotationHolder);
		this.reportInvalidIdProperties(compilerAnnotationHolder);
		this.reportInvalidForeignKeyProperties(compilerAnnotationHolder);
		this.reportInvalidUserIdProperties(compilerAnnotationHolder);
		this.reportInvalidVersionProperties(compilerAnnotationHolder);
		this.reportInvalidTemporalProperties(compilerAnnotationHolder);
		this.reportInvalidObjectStorage(compilerAnnotationHolder);
		// TODO: ☑ Check for nullable key properties
	}

	private void reportInvalidObjectStorage(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrModifier modifier = this.getModifiers().detect(
			(each) -> each.getElementContext().getChild(0) instanceof ObjectStorageModifierContext
		);
		if (modifier == null)
		{
			return;
		}

		if (this.objectStorageDigestPath == null && !(this.owningClassifier instanceof AntlrClass))
		{
			// ObjectStorageInferencePhase expands only in classes. The generated digest is a key when the class has none, which an interface can't know for its implementations.
			String message = String.format(
				"Expected 'objectStorage' on interface property '%s' to name its digest, like objectStorage(this.%s, \"sha256\"). Bare 'objectStorage' makes the digest a key when the class has none, and that depends on each implementing class.",
				this.getName(),
				AntlrDataTypeProperty.getObjectStorageDigestName(this)
			);
			compilerAnnotationHolder.add("ERR_OBS_INT", message, this, modifier.getElementContext());
			return;
		}

		if (this.objectStorageDigestPath == null)
		{
			// ObjectStorageInferencePhase skipped the expansion, because the digest's name was taken
			String digestName = AntlrDataTypeProperty.getObjectStorageDigestName(this);
			String message = String.format(
				"Expected bare 'objectStorage' on '%s' to declare digest property '%s', but that name is taken. Name the digest with objectStorage(this.<digest>, \"sha256\").",
				this.getName(),
				digestName
			);
			// One report underlining the member that took the name too, when the snippet can show it
			AntlrProperty taken = this.owningClassifier
				.getAllProperties()
				.detect((each) -> each.getName().equals(digestName));
			if (taken.getCompilationUnit().equals(this.getCompilationUnit()))
			{
				compilerAnnotationHolder.add(
					"ERR_OBS_NAM",
					message,
					this,
					this.getSurroundingElements().newWith(taken),
					Lists.immutable.with(taken.getNameContext(), modifier.getElementContext())
				);
			}
			else
			{
				compilerAnnotationHolder.add("ERR_OBS_NAM", message, this, modifier.getElementContext());
			}
			return;
		}

		AntlrThisMemberReferencePath path = this.objectStorageDigestPath;
		path.reportErrors(compilerAnnotationHolder);

		String algorithm = this.getObjectStorageAlgorithm().get();
		boolean knownAlgorithm = OBJECT_STORAGE_ALGORITHMS.contains(algorithm);
		if (!knownAlgorithm)
		{
			String message = String.format(
				"Expected the algorithm of '%s' to be one of %s but found '%s'.",
				this.getName(),
				OBJECT_STORAGE_ALGORITHMS.collect((each) -> '"' + each + '"').makeString(", "),
				algorithm
			);
			compilerAnnotationHolder.add("ERR_OBS_ALG", message, this, this.objectStorageAlgorithmContext);
		}

		if (!AntlrDataTypeProperty.isString(this))
		{
			String message = String.format(
				"Expected 'objectStorage' property '%s' to have type '%s' but found '%s'.",
				this.getName(),
				PrimitiveType.STRING,
				this.getType().getName()
			);
			compilerAnnotationHolder.add("ERR_OBS_CTY", message, this, this.getTypeParserRuleContext());
		}

		AntlrDataTypeProperty<?> digest = path.getDataTypeProperty();
		if (digest == AntlrEnumerationProperty.NOT_FOUND)
		{
			// Covered by ERR_THS_MEM
			return;
		}

		if (digest == this)
		{
			String message = String.format(
				"Expected the digest of '%s' to be another property, not itself.",
				this.getName()
			);
			compilerAnnotationHolder.add("ERR_OBS_SLF", message, path, path.getElementContext().memberReference());
			return;
		}

		this.reportInvalidHops(compilerAnnotationHolder, path);
		this.reportInvalidDigest(compilerAnnotationHolder, digest);
	}

	/**
	 * Reports the rules between this content and {@code digest}.
	 * A class that inherits this content and redeclares its digest runs them again against the redeclaration.
	 */
	public void reportInvalidDigest(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> digest
	)
	{
		AntlrModifier modifier = this.getModifiers().detect(AntlrModifier::isObjectStorage);
		String algorithm = this.getObjectStorageAlgorithm().get();
		boolean knownAlgorithm = OBJECT_STORAGE_ALGORITHMS.contains(algorithm);

		AntlrModifier digestObjectStorage = digest.getModifiers().detect(AntlrModifier::isObjectStorage);
		if (digestObjectStorage != null)
		{
			String message = String.format(
				"Expected digest '%s' of '%s' to be stored in the database, not in object storage.",
				digest.getName(),
				this.getName()
			);
			this.reportContentAndDigest(
				compilerAnnotationHolder,
				"ERR_OBS_OBS",
				message,
				digest,
				Lists.immutable.with(modifier.getElementContext()),
				Lists.immutable.with(digestObjectStorage.getElementContext())
			);
		}

		boolean stringDigest = AntlrDataTypeProperty.isString(digest);
		if (!stringDigest)
		{
			String message = String.format(
				"Expected digest '%s' of '%s' to have type '%s' but found '%s'.",
				digest.getName(),
				this.getName(),
				PrimitiveType.STRING,
				digest.getType().getName()
			);
			this.reportContentAndDigest(
				compilerAnnotationHolder,
				"ERR_OBS_DTY",
				message,
				digest,
				Lists.immutable.with(modifier.getElementContext()),
				Lists.immutable.with(digest.getTypeParserRuleContext())
			);
		}

		this.reportComputedDigest(compilerAnnotationHolder, digest, modifier);

		// An unknown algorithm or a non-String digest is already reported
		if (knownAlgorithm && stringDigest)
		{
			this.reportInvalidDigestLength(compilerAnnotationHolder, digest, algorithm, modifier);
		}

		if (digest.isOptional() != this.isOptional())
		{
			String message = digest.isKey() ?
				String.format(
					"Expected 'objectStorage' property '%s' to be required, because its digest '%s' is a key.",
					this.getName(),
					digest.getName()
				) :
				String.format(
					"Expected 'objectStorage' property '%s' and its digest '%s' to be both optional or both required.",
					this.getName(),
					digest.getName()
				);
			// The optional side's '?', and the required side's type, or 'key' when that's why it's required
			ParserRuleContext contentContext = this.isOptional() ?
				this.getOptionalMarkerContext() :
				this.getTypeParserRuleContext();
			ParserRuleContext digestContext = digest.isOptional() ?
				digest.getOptionalMarkerContext() :
				digest.isKey() ?
					digest.getModifiers().detect(AntlrModifier::isKey).getElementContext() :
					digest.getTypeParserRuleContext();
			this.reportContentAndDigest(
				compilerAnnotationHolder,
				"ERR_OBS_OPT",
				message,
				digest,
				Lists.immutable.with(contentContext),
				Lists.immutable.with(digestContext)
			);
		}

		var hops = this.objectStorageDigestPath.getAssociationEnds();
		if (digest.isKey() && hops.notEmpty())
		{
			String message = String.format(
				"Expected digest '%s' of '%s' not to be a key, because it is stored across association end '%s'. Only a digest in the content's own class may be a key.",
				digest.getName(),
				this.getName(),
				hops.getLast().getName()
			);
			var key = digest.getModifiers().detect(AntlrModifier::isKey);
			this.reportContentAndDigest(
				compilerAnnotationHolder,
				"ERR_OBS_KEY",
				message,
				digest,
				Lists.immutable.with(modifier.getElementContext()),
				Lists.immutable.with(key.getElementContext())
			);
		}
		else if (digest.isKey() && (!this.isFinal() || !digest.isFinal()))
		{
			String message = String.format(
				"Expected 'objectStorage' property '%s' and its key digest '%s' to be final. A key never changes, so the content it digests can't either.",
				this.getName(),
				digest.getName()
			);
			this.reportContentAndDigest(
				compilerAnnotationHolder,
				"ERR_OBS_FIN",
				message,
				digest,
				this.isFinal() ? Lists.immutable.empty() : Lists.immutable.with(this.getNameContext()),
				digest.isFinal() ? Lists.immutable.empty() : Lists.immutable.with(digest.getNameContext())
			);
		}
	}

	/**
	 * Reports a class that redeclares this inherited {@code objectStorage} content without the same {@code objectStorage(this.digest, "algorithm")}.
	 * A redeclaration that keeps it is checked like any content declared in a class.
	 */
	public void reportInvalidRedeclaredContent(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> redeclared
	)
	{
		AntlrThisMemberReferencePath path = this.getObjectStorageDigestPath().get();
		String message = String.format(
			"Expected property '%s' to redeclare 'objectStorage(%s, \"%s\")' from '%s'.",
			this.getName(),
			path.getElementContext().getText(),
			this.getObjectStorageAlgorithm().get(),
			this.owningClassifier.getName()
		);
		AntlrModifier objectStorage = this.getModifiers().detect(AntlrModifier::isObjectStorage);

		if (!redeclared.isObjectStorage())
		{
			redeclared.reportContentAndDigest(
				compilerAnnotationHolder,
				"ERR_OBS_RED",
				message,
				this,
				Lists.immutable.with(redeclared.getNameContext()),
				Lists.immutable.with(objectStorage.getElementContext())
			);
			return;
		}

		if (redeclared.objectStorageDigestPath == null)
		{
			// Covered by ERR_OBS_NAM
			return;
		}

		ThisMemberReferencePathContext redeclaredPath = redeclared.objectStorageDigestPath.getElementContext();
		if (!redeclaredPath.getText().equals(path.getElementContext().getText()))
		{
			redeclared.reportContentAndDigest(
				compilerAnnotationHolder,
				"ERR_OBS_RED",
				message,
				this,
				Lists.immutable.with(redeclaredPath.memberReference()),
				Lists.immutable.with(path.getElementContext().memberReference())
			);
		}
		// sha256 is the only algorithm, and ERR_OBS_ALG reports any other, so a redeclaration can't change it
	}

	/**
	 * A digest across association ends is written with the content in one unit of work, so each hop must lead to exactly one row that the row before it owns.
	 */
	private void reportInvalidHops(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrThisMemberReferencePath path
	)
	{
		var associationEndReferences = path.getElementContext().associationEndReference();
		path.getAssociationEnds().forEachWithIndex((hop, index) ->
		{
			if (hop == AntlrAssociationEnd.NOT_FOUND || hop == AntlrAssociationEnd.AMBIGUOUS)
			{
				// Covered by the path's own errors
				return;
			}

			ParserRuleContext hopReference = associationEndReferences.get(index);
			if (hop.isVersion())
			{
				// Versioning writes the version row, so the content's unit of work can't own its digest
				String message = String.format(
					"Expected the digest of '%s' not to be stored across version association end '%s.%s'.",
					this.getName(),
					hop.getOwningClassifier().getName(),
					hop.getName()
				);
				var version = hop.getModifiers().detect(AntlrModifier::isVersion);
				this.reportContentAndDigest(
					compilerAnnotationHolder,
					"ERR_OBS_VER",
					message,
					hop,
					Lists.immutable.with(hopReference),
					Lists.immutable.with(version.getElementContext())
				);
				return;
			}

			var toManyEnds = Lists.immutable.with(hop, hop.getOpposite()).reject(AntlrReferenceProperty::isToOne);
			for (AntlrAssociationEnd toManyEnd : toManyEnds)
			{
				String message = String.format(
					"Expected the digest of '%s' to be stored across one-to-one associations, but '%s.%s' is to-many.",
					this.getName(),
					toManyEnd.getOwningClassifier().getName(),
					toManyEnd.getName()
				);
				this.reportContentAndDigest(
					compilerAnnotationHolder,
					"ERR_OBS_ONE",
					message,
					toManyEnd,
					Lists.immutable.with(hopReference),
					Lists.immutable.with(toManyEnd.getMultiplicity().getElementContext())
				);
			}

			if (toManyEnds.isEmpty() && !hop.isOwned())
			{
				String message = String.format(
					"Expected association end '%s.%s' to be owned, because the digest of '%s' is stored across it.",
					hop.getOwningClassifier().getName(),
					hop.getName(),
					this.getName()
				);
				this.reportContentAndDigest(
					compilerAnnotationHolder,
					"ERR_OBS_OWN",
					message,
					hop,
					Lists.immutable.with(hopReference),
					Lists.immutable.with(hop.getNameContext())
				);
			}

			if (hop.isToOneOptional())
			{
				String message = String.format(
					"Expected association end '%s.%s' to be required, because the digest of '%s' is stored across it.",
					hop.getOwningClassifier().getName(),
					hop.getName(),
					this.getName()
				);
				this.reportContentAndDigest(
					compilerAnnotationHolder,
					"ERR_OBS_REQ",
					message,
					hop,
					Lists.immutable.with(hopReference),
					Lists.immutable.with(hop.getMultiplicity().getElementContext())
				);
			}
		});
	}

	/**
	 * Reports one error that underlines both the content and the other side: its digest, an inherited content and its redeclaration, or an association end the digest is stored across.
	 * Like ERR_DUP_PRP, it adds the other element to the surrounding elements, so the snippet shows both lines, including a digest that bare objectStorage grafted in.
	 * An element from another file can't share the snippet, so then each side that has something to underline gets its own report.
	 */
	private void reportContentAndDigest(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull IAntlrElement other,
		@Nonnull ImmutableList<ParserRuleContext> ownContexts,
		@Nonnull ImmutableList<ParserRuleContext> otherContexts
	)
	{
		if (
			other instanceof AntlrDataTypeProperty<?> otherProperty &&
			otherProperty.getOwningClassifier() != this.owningClassifier &&
			otherProperty.getOwningClassifier().getDataTypePropertyByName(this.getName()) == this
		)
		{
			// The other property redeclares a digest in a class that inherits this content, so lead with the class's side
			otherProperty.reportContentAndDigest(
				compilerAnnotationHolder,
				annotationCode,
				message,
				this,
				otherContexts,
				ownContexts
			);
			return;
		}

		if (other.getCompilationUnit().equals(this.getCompilationUnit()))
		{
			compilerAnnotationHolder.add(
				annotationCode,
				message,
				this,
				// The other's classifier too, when it's an inherited or redeclaring one
				this.getSurroundingElements().newWithAll(other.getSurroundingElements()).newWith(other).distinct(),
				ownContexts.newWithAll(otherContexts)
			);
			return;
		}
		if (other.getCompilationUnit().flatMap(CompilationUnit::getGraftContext).isPresent())
		{
			// A digest that bare objectStorage generated is grafted into this file, so the snippet shows it as a '+' line beside the content
			compilerAnnotationHolder.add(
				annotationCode,
				message,
				other,
				other.getSurroundingElements().newWith(this),
				otherContexts.newWithAll(ownContexts)
			);
			return;
		}
		if (ownContexts.notEmpty())
		{
			compilerAnnotationHolder.add(annotationCode, message, this, ownContexts);
		}
		if (otherContexts.notEmpty())
		{
			compilerAnnotationHolder.add(annotationCode, message, other, otherContexts);
		}
	}

	private void reportComputedDigest(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> digest,
		@Nonnull AntlrModifier objectStorage
	)
	{
		ImmutableList<AntlrModifier> computedModifiers = digest
			.getModifiers()
			.select(AntlrModifier::isComputedBySystem)
			.toImmutable();
		if (computedModifiers.isEmpty() && !digest.isAggregate())
		{
			return;
		}

		String message = String.format(
			"Expected digest '%s' of '%s' to be computed from the content, but it is computed as %s.",
			digest.getName(),
			this.getName(),
			digest.isAggregate() ?
				"an aggregate" :
				computedModifiers.collect(AntlrModifier::getKeyword).makeString("'", "', '", "'")
		);
		ImmutableList<ParserRuleContext> computedContexts = digest.isAggregate() ?
			Lists.immutable.with(digest.getAggregationContext()) :
			computedModifiers.collect(AntlrModifier::getElementContext);
		this.reportContentAndDigest(
			compilerAnnotationHolder,
			"ERR_OBS_MOD",
			message,
			digest,
			Lists.immutable.with(objectStorage.getElementContext()),
			computedContexts
		);
	}

	private void reportInvalidDigestLength(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypeProperty<?> digest,
		@Nonnull String algorithm,
		@Nonnull AntlrModifier objectStorage
	)
	{
		int length = AntlrDataTypeProperty.getHexDigestLength(algorithm);
		MutableList<AbstractAntlrNumericPropertyValidation> lengthValidations = Lists.mutable
			.<AbstractAntlrNumericPropertyValidation>withAll(digest.minLengthValidations)
			.withAll(digest.maxLengthValidations);
		boolean exact =
			digest.minLengthValidations.notEmpty() &&
			digest.maxLengthValidations.notEmpty() &&
			lengthValidations.allSatisfy((each) -> each.getNumber() == length);
		if (exact)
		{
			return;
		}

		String message = String.format(
			"Expected digest '%s' of '%s' to declare minLength(%d) maxLength(%d), the length of a hex %s digest, but found %s.",
			digest.getName(),
			this.getName(),
			length,
			length,
			algorithm,
			lengthValidations.isEmpty() ?
				"neither" :
				lengthValidations.collect((each) -> each.getElementContext().getText()).makeString(" ")
		);
		// The algorithm in the content's objectStorage(...) sets the required length
		ImmutableList<ParserRuleContext> digestContexts = lengthValidations.isEmpty() ?
			Lists.immutable.with(digest.getNameContext()) :
			lengthValidations
				.<ParserRuleContext>collect(AbstractAntlrNumericPropertyValidation::getElementContext)
				.toImmutable();
		this.reportContentAndDigest(
			compilerAnnotationHolder,
			"ERR_OBS_LEN",
			message,
			digest,
			Lists.immutable.with(objectStorage.getElementContext()),
			digestContexts
		);
	}

	/**
	 * {@return the name of the digest that bare {@code objectStorage} declares for {@code content}}
	 */
	public static String getObjectStorageDigestName(@Nonnull AntlrDataTypeProperty<?> content)
	{
		return content.getName() + "Digest";
	}

	/**
	 * {@return the number of hex characters in a digest from {@code algorithm}}
	 */
	public static int getHexDigestLength(@Nonnull String algorithm)
	{
		return switch (algorithm)
		{
			// 32 bytes
			case "sha256" -> 64;
			default -> throw new AssertionError("Unknown digest algorithm: " + algorithm);
		};
	}

	private static boolean isString(@Nonnull AntlrDataTypeProperty<?> property)
	{
		return (
			property.getType() instanceof AntlrPrimitiveType primitiveType &&
			primitiveType.getPrimitiveType() == PrimitiveType.STRING
		);
	}

	/**
	 * {@return whether this property is computed by an aggregate like {@code { count(this.associationEnd) }} instead of being stored}
	 */
	public boolean isAggregate()
	{
		ParserRuleContext context = this.getElementContext();
		return (
			(context instanceof PrimitivePropertyContext primitive && primitive.aggregation() != null) ||
			(context instanceof EnumerationPropertyContext enumeration && enumeration.aggregation() != null)
		);
	}

	@Nonnull
	private ParserRuleContext getAggregationContext()
	{
		ParserRuleContext context = this.getElementContext();
		return context instanceof PrimitivePropertyContext primitive ?
			primitive.aggregation() :
			((EnumerationPropertyContext) context).aggregation();
	}

	@Nonnull
	private ParserRuleContext getOptionalMarkerContext()
	{
		ParserRuleContext context = this.getElementContext();
		return context instanceof PrimitivePropertyContext primitive ?
			primitive.optionalMarker() :
			((EnumerationPropertyContext) context).optionalMarker();
	}

	private void reportDuplicateValidations(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportDuplicateValidations(compilerAnnotationHolder, this.minLengthValidations);
		this.reportDuplicateValidations(compilerAnnotationHolder, this.maxLengthValidations);
		this.reportDuplicateValidations(compilerAnnotationHolder, this.minValidations);
		this.reportDuplicateValidations(compilerAnnotationHolder, this.maxValidations);
	}

	private void reportDuplicateValidations(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ListIterable<? extends AbstractAntlrPropertyValidation> validations
	)
	{
		if (validations.size() <= 1)
		{
			return;
		}

		for (AbstractAntlrPropertyValidation minLengthValidation : validations)
		{
			ParserRuleContext offendingToken = minLengthValidation.getElementContext();
			String message = String.format("Duplicate validation '%s'.", offendingToken.getText());
			compilerAnnotationHolder.add(
				"ERR_DUP_VAL",
				message,
				minLengthValidation,
				minLengthValidation.getKeywordToken()
			);
		}
	}

	protected abstract void reportInvalidIdProperties(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder);

	private void reportInvalidForeignKeyProperties(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.keysMatchingThisForeignKey.forEach((associationEnd, keyBuilders) ->
			this.reportInvalidForeignKeyProperties(compilerAnnotationHolder, associationEnd, keyBuilders)
		);
	}

	private void reportInvalidForeignKeyProperties(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrAssociationEnd associationEnd,
		@Nonnull ListIterable<AntlrDataTypeProperty<?>> keyBuilders
	)
	{
		if (keyBuilders.size() > 1)
		{
			throw new AssertionError(
				"TODO: Is it sometimes valid to have a single foreign key relate to many different primary keys on different types?"
			);
		}

		if (!associationEnd.isToOne())
		{
			throw new AssertionError(associationEnd);
		}

		if (associationEnd.isSourceEnd() && associationEnd.getOpposite().hasForeignKeys())
		{
			AntlrAssociationEnd oppositeEnd = associationEnd.getOpposite();
			AntlrDataTypeProperty<?> oppositeForeignKey = oppositeEnd.getForeignKeys().keysView().getFirst();
			String message = String.format(
				"Association '%s' has foreign keys on both sides: '%s.%s' and '%s.%s'.",
				associationEnd.getOwningAssociation().getName(),
				this.owningClassifier.getName(),
				this.getName(),
				oppositeForeignKey.getOwningClassifier().getName(),
				oppositeForeignKey.getName()
			);
			ParserRuleContext thisReferenceContext = associationEnd.getForeignKeyReferenceContext(this);
			ParserRuleContext oppositeReferenceContext = oppositeEnd.getForeignKeyReferenceContext(oppositeForeignKey);
			AntlrAssociation association = associationEnd.getOwningAssociation();
			compilerAnnotationHolder.add(
				"ERR_ASO_KEY",
				message,
				association,
				Lists.immutable
					.<IAntlrElement>with(association.getRelationship())
					.newWithAll(association.getSurroundingElements())
					.distinct(),
				Lists.immutable.with(thisReferenceContext, oppositeReferenceContext)
			);
		}

		if (this.isOptional && associationEnd.isToOneRequired())
		{
			String message = String.format(
				"Association end '%s.%s' has multiplicity [%s] so foreign key '%s.%s' ought to be required.",
				associationEnd.getOwningClassifier().getName(),
				associationEnd.getName(),
				associationEnd.getMultiplicity().getMultiplicity().getPrettyName(),
				this.owningClassifier.getName(),
				this.getName()
			);
			compilerAnnotationHolder.add("ERR_FOR_MUL", message, this, this.getTypeParserRuleContext());
			compilerAnnotationHolder.add("ERR_FOR_MUL", message, associationEnd.getMultiplicity());
		}

		if (!this.isOptional && !this.isKey() && associationEnd.isToOneOptional())
		{
			String message = String.format(
				"Association end '%s.%s' has multiplicity [%s] so foreign key '%s.%s' ought to be optional.",
				associationEnd.getOwningClassifier().getName(),
				associationEnd.getName(),
				associationEnd.getMultiplicity().getMultiplicity().getPrettyName(),
				this.owningClassifier.getName(),
				this.getName()
			);
			compilerAnnotationHolder.add(
				"ERR_FOR_MUL",
				message,
				this,
				this.getTypeParserRuleContext(),
				AnnotationSeverity.WARNING
			);
		}

		if (this.isCreatedBy() || this.isLastUpdatedBy())
		{
			return;
		}

		if (!this.isFinal() && associationEnd.isFinal())
		{
			String message = String.format(
				"Association end '%s.%s' is final [%s] so foreign key '%s.%s' ought to be final.",
				associationEnd.getOwningClassifier().getName(),
				associationEnd.getName(),
				associationEnd.getMultiplicity().getMultiplicity().getPrettyName(),
				this.owningClassifier.getName(),
				this.getName()
			);
			compilerAnnotationHolder.add("ERR_FOR_FIN", message, this);
			for (AntlrModifier modifier : associationEnd.getModifiersByName("final"))
			{
				compilerAnnotationHolder.add("ERR_FOR_FIN", message, modifier);
			}
		}

		if (this.isFinal() && !associationEnd.isFinal())
		{
			String message = String.format(
				"Association end '%s.%s' is not final [%s] but foreign key '%s.%s' is final. The two properties must match.",
				associationEnd.getOwningClassifier().getName(),
				associationEnd.getName(),
				associationEnd.getMultiplicity().getMultiplicity().getPrettyName(),
				this.owningClassifier.getName(),
				this.getName()
			);
			ImmutableList<AntlrModifier> modifiers = this.getModifiersByName("final");
			for (AntlrModifier modifier : modifiers)
			{
				compilerAnnotationHolder.add("ERR_FOR_FIN", message, modifier);
			}
			compilerAnnotationHolder.add("ERR_FOR_FIN", message, associationEnd);
		}
	}

	private void reportInvalidUserIdProperties(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.isUserId() || this.isCreatedBy() || this.isLastUpdatedBy())
		{
			return;
		}

		AntlrType antlrType = this.getType();
		if (
			antlrType instanceof AntlrPrimitiveType primitiveType &&
			primitiveType.getPrimitiveType() == PrimitiveType.STRING
		)
		{
			return;
		}

		AntlrModifier modifier = this.getModifiers().detect(AntlrModifier::isUserId);
		String message = String.format(
			"Expected type '%s' but was '%s' for '%s' property '%s'.",
			PrimitiveType.STRING,
			antlrType.getName(),
			modifier.getKeyword(),
			this
		);
		compilerAnnotationHolder.add(
			"ERR_USR_DTP",
			message,
			this,
			Lists.immutable.with(modifier.getElementContext(), this.getTypeParserRuleContext())
		);
	}

	private void reportInvalidVersionProperties(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.getModifiers().noneSatisfy(AntlrModifier::isVersion))
		{
			return;
		}

		AntlrType antlrType = this.getType();
		if (
			antlrType instanceof AntlrPrimitiveType primitiveType &&
			ALLOWED_VERSION_TYPES.contains(primitiveType.getPrimitiveType())
		)
		{
			return;
		}

		ParserRuleContext offendingToken = this.getTypeParserRuleContext();
		AntlrModifier modifier = this.getModifiers().detect(AntlrModifier::isVersion);
		String message = String.format(
			"Expected types %s but was '%s' for '%s' property '%s'.",
			ALLOWED_VERSION_TYPES,
			antlrType.getName(),
			modifier.getKeyword(),
			this
		);
		compilerAnnotationHolder.add(
			"ERR_VER_DTP",
			message,
			modifier,
			Lists.immutable.with(offendingToken, modifier.getElementContext())
		);
	}

	private void reportInvalidTemporalProperties(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.isValidRange() || this.isSystemRange())
		{
			if (this.getType() != AntlrPrimitiveType.TEMPORAL_RANGE)
			{
				ParserRuleContext offendingToken = this.getTypeParserRuleContext();
				String message = String.format(
					"Expected type '%s' for temporal property but found '%s'.",
					AntlrPrimitiveType.TEMPORAL_RANGE,
					offendingToken.getText()
				);
				ListIterable<AntlrModifier> modifiers = this.getModifiers().select(
					(antlrModifier) -> antlrModifier.isSystem() || antlrModifier.isVersion()
				);
				ListIterable<ParserRuleContext> modifierContexts = modifiers.collect(AntlrElement::getElementContext);
				compilerAnnotationHolder.add(
					"ERR_TMP_RNG",
					message,
					this,
					Lists.immutable.with(offendingToken).newWithAll(modifierContexts)
				);
			}
		}
		else if (this.isFrom() || this.isTo())
		{
			if (!this.isValid() && !this.isSystem())
			{
				ImmutableList<AntlrModifier> modifiers = this.getModifiers()
					.select((modifier) -> modifier.isFrom() || modifier.isTo())
					.toImmutable();
				String message = String.format(
					"Property '%s' with temporal modifier(s) %s must be marked as 'system' or 'valid'.",
					this,
					modifiers
				);
				compilerAnnotationHolder.add(
					"ERR_TMP_SYS",
					message,
					this,
					modifiers.collect(AntlrElement::getElementContext)
				);
			}
			else if (this.getType() != AntlrPrimitiveType.TEMPORAL_INSTANT)
			{
				ParserRuleContext offendingToken = this.getTypeParserRuleContext();
				String message = String.format(
					"Expected type '%s' for temporal property but found '%s'.",
					AntlrPrimitiveType.TEMPORAL_INSTANT,
					offendingToken.getText()
				);
				ListIterable<AntlrModifier> modifiers = this.getModifiers().select(
					(modifier) -> modifier.isSystem() || modifier.isVersion() || modifier.isFrom() || modifier.isTo()
				);
				ListIterable<ParserRuleContext> modifierContexts = modifiers.collect(AntlrElement::getElementContext);
				compilerAnnotationHolder.add(
					"ERR_TMP_INS",
					message,
					this,
					Lists.immutable.with(offendingToken).newWithAll(modifierContexts)
				);
			}
			else if (this.isFrom() && this.isTo())
			{
				ImmutableList<AntlrModifier> modifiers = this.getModifiers()
					.select((modifier) -> modifier.isFrom() || modifier.isTo())
					.toImmutable();
				ImmutableList<ParserRuleContext> modifierContexts = modifiers.collect(AntlrElement::getElementContext);
				var message = "Property may not have both 'from' and to' modifiers.";
				compilerAnnotationHolder.add("ERR_TMP_FTO", message, this, modifierContexts);
			}
		}
	}

	@Override
	protected void reportInvalidAuditProperties(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		super.reportInvalidAuditProperties(compilerAnnotationHolder);

		if (this.isUserId())
		{
			if (!this.isKey() && !this.isCreatedBy() && !this.isLastUpdatedBy())
			{
				AntlrModifier modifier = this.getModifiers().detect(AntlrModifier::isUserId);
				String message = String.format(
					"Expected property '%s' with modifier '%s' to be a key, createdBy, or lastUpdatedBy.",
					this,
					modifier.getKeyword()
				);
				compilerAnnotationHolder.add(
					"ERR_AUD_KEY",
					message,
					this,
					Lists.immutable.with(modifier.getElementContext())
				);
			}
		}

		if (this.isCreatedBy() || this.isLastUpdatedBy())
		{
			AntlrType antlrType = this.getType();
			if (
				!(antlrType instanceof AntlrPrimitiveType) ||
				((AntlrPrimitiveType) antlrType).getPrimitiveType() != PrimitiveType.STRING
			)
			{
				AntlrModifier modifier = this.getModifiers().detect(
					(antlrModifier) -> antlrModifier.isCreatedBy() || antlrModifier.isLastUpdatedBy()
				);
				String message = String.format(
					"Expected type '%s' but was '%s' for '%s' property '%s'.",
					PrimitiveType.STRING,
					antlrType.getName(),
					modifier.getKeyword(),
					this
				);
				compilerAnnotationHolder.add(
					"ERR_AUD_DTP",
					message,
					this,
					Lists.immutable.with(modifier.getElementContext(), this.getTypeParserRuleContext())
				);
			}
			else if (!this.isUserId())
			{
				AntlrModifier modifier = this.getModifiers().detect(
					(antlrModifier) -> antlrModifier.isCreatedBy() || antlrModifier.isLastUpdatedBy()
				);
				String message = String.format(
					"Expected property '%s' with modifier '%s' to also have the userId modifier.",
					this,
					modifier.getKeyword()
				);
				compilerAnnotationHolder.add(
					"ERR_AUD_UID",
					message,
					this,
					Lists.immutable.with(modifier.getElementContext())
				);
			}
			else if (!this.isPrivate())
			{
				AntlrModifier modifier = this.getModifiers().detect(
					(antlrModifier) -> antlrModifier.isCreatedBy() || antlrModifier.isLastUpdatedBy()
				);
				String message = String.format(
					"Expected property '%s' with modifier '%s' to also have the private modifier.",
					this,
					modifier.getKeyword()
				);
				compilerAnnotationHolder.add(
					"ERR_AUD_PRI",
					message,
					this,
					Lists.immutable.with(modifier.getElementContext())
				);
			}
		}

		if (this.isCreatedOn())
		{
			AntlrType antlrType = this.getType();
			if (
				!(antlrType instanceof AntlrPrimitiveType) ||
				((AntlrPrimitiveType) antlrType).getPrimitiveType() != PrimitiveType.INSTANT
			)
			{
				AntlrModifier modifier = this.getModifiers().detect(AntlrModifier::isCreatedOn);
				String message = String.format(
					"Expected type '%s' but was '%s' for '%s' property '%s'.",
					PrimitiveType.INSTANT,
					antlrType.getName(),
					modifier.getKeyword(),
					this
				);
				compilerAnnotationHolder.add(
					"ERR_AUD_DTP",
					message,
					this,
					Lists.immutable.with(modifier.getElementContext(), this.getTypeParserRuleContext())
				);
			}
			else if (!this.isFinal())
			{
				AntlrModifier modifier = this.getModifiers().detect(AntlrModifier::isCreatedOn);

				String message = String.format("Expected createdOn property '%s' to be final.", this);
				compilerAnnotationHolder.add(
					"ERR_CON_FIN",
					message,
					this,
					Lists.immutable.with(modifier.getElementContext())
				);
			}
		}

		if (this.isCreatedBy() && this.isLastUpdatedBy())
		{
			return;
		}

		if (this.isCreatedBy())
		{
			AntlrModifier modifier = this.getModifiers().detect(AntlrModifier::isCreatedBy);
			if (!this.getName().equals("createdById"))
			{
				String message = String.format("Expected createdBy property '%s' to be named 'createdById'.", this);
				compilerAnnotationHolder.add(
					"WRN_CRT_NAM",
					message,
					this,
					Lists.immutable.with(this.getNameContext(), modifier.getElementContext()),
					AnnotationSeverity.WARNING
				);
			}
		}

		if (this.isLastUpdatedBy())
		{
			AntlrModifier modifier = this.getModifiers().detect(AntlrModifier::isLastUpdatedBy);
			if (!this.getName().equals("lastUpdatedById"))
			{
				String message = String.format(
					"Expected lastUpdatedBy property '%s' to be named 'lastUpdatedById'.",
					this
				);
				compilerAnnotationHolder.add(
					"WRN_LUB_NAM",
					message,
					this,
					Lists.immutable.with(this.getNameContext(), modifier.getElementContext()),
					AnnotationSeverity.WARNING
				);
			}
		}
	}

	public void reportIdPropertyWithKeyProperties(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format(
			"Class '%s' may have id properties or non-id key properties, but not both. Found id property: %s.",
			this.owningClassifier.getName(),
			this
		);
		compilerAnnotationHolder.add("ERR_KEY_IDS", message, this);
	}

	public void reportKeyPropertyWithIdProperties(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format(
			"Class '%s' may have id properties or non-id key properties, but not both. Found non-id key property: %s.",
			this.owningClassifier.getName(),
			this
		);
		compilerAnnotationHolder.add("ERR_KEY_IDS", message, this);
	}

	public void reportTransientIdProperties(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<AntlrModifier> idModifiers = this.getModifiersByName("id");
		if (idModifiers.isEmpty())
		{
			return;
		}

		String message = String.format(
			"Transient class '%s' may not have id properties.",
			this.owningClassifier.getName()
		);
		compilerAnnotationHolder.add(
			"ERR_TNS_IDP",
			message,
			this,
			idModifiers.collect(AntlrElement::getElementContext)
		);
	}

	// </editor-fold>

	@Override
	public String toString()
	{
		return String.format("%s.%s", this.owningClassifier.getName(), this.getShortString());
	}

	@Override
	public String getShortString()
	{
		MutableList<String> sourceCodeStrings = Lists.mutable.empty();

		String typeSourceCode = this.getType().getName();
		sourceCodeStrings.add(typeSourceCode);

		this.getModifiers().asLazy().collect(AntlrElement::toString).into(sourceCodeStrings);

		this.getValidations().asLazy().collect(AntlrElement::toString).into(sourceCodeStrings);

		return String.format("%s: %s", this.getName(), sourceCodeStrings.makeString(" "));
	}

	public OrderedMap<AntlrAssociationEnd, MutableList<AntlrDataTypeProperty<?>>> getKeysMatchingThisForeignKey()
	{
		return Objects.requireNonNull(this.keysMatchingThisForeignKey);
	}

	public boolean isForeignKey()
	{
		return this.keysMatchingThisForeignKey.notEmpty();
	}
}
