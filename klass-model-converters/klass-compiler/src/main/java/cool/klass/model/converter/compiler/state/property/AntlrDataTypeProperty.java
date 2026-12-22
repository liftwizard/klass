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
import cool.klass.model.converter.compiler.state.AntlrDataTypeReference;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrInterface;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.validation.AbstractAntlrPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMaxLengthPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMaxPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMinLengthPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMinPropertyValidation;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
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
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.OptionalMarkerContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.set.ImmutableSet;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.impl.tuple.Tuples;

public abstract class AntlrDataTypeProperty<T extends DataType>
	extends AntlrProperty
{
	/**
	 * The modifiers that each modifier implies on a data type property, in the order they are inferred when not written.
	 */
	private static final ImmutableMap<String, ImmutableList<String>> IMPLIED_MODIFIER_KEYWORDS = Maps.immutable.of(
		"id",
		Lists.immutable.with("key"),
		"createdBy",
		Lists.immutable.with("userId", "final", "private"),
		"lastUpdatedBy",
		Lists.immutable.with("userId", "private"),
		"createdOn",
		Lists.immutable.with("final")
	);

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

		@Override
		public AntlrDataTypeReference getDataTypeReference()
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".getDataTypeReference() not implemented yet"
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

		@Override
		public AntlrDataTypeReference getDataTypeReference()
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".getDataTypeReference() not implemented yet"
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

	@Nullable
	private AntlrOptionalMarker optionalMarker;

	@Nullable
	private Optional<AntlrAggregation> aggregation = Optional.empty();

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

	@Nonnull
	public abstract AntlrDataTypeReference getDataTypeReference();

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

	public boolean isCreatedOn()
	{
		return this.getModifiers().anySatisfy(AntlrModifier::isCreatedOn);
	}

	public boolean isOptional()
	{
		return this.isOptional;
	}

	public void enterOptionalMarker(@Nonnull AntlrOptionalMarker optionalMarker)
	{
		if (this.optionalMarker != null)
		{
			throw new AssertionError();
		}
		this.optionalMarker = Objects.requireNonNull(optionalMarker);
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

	public void enterAggregation(@Nonnull AntlrAggregation aggregation)
	{
		if (this.aggregation.isPresent())
		{
			throw new IllegalStateException();
		}
		this.aggregation = Optional.of(aggregation);
	}

	@Nonnull
	public Optional<AntlrAggregation> getAggregation()
	{
		return this.aggregation;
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

		this.getElementBuilder().setAggregationBuilder(this.aggregation.map(AntlrAggregation::build));
	}

	// </editor-fold>

	@Nonnull
	public static ImmutableList<String> getImpliedModifierKeywords(@Nonnull String keyword)
	{
		return IMPLIED_MODIFIER_KEYWORDS.getIfAbsentValue(keyword, Lists.immutable.empty());
	}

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
		this.reportOptionalKeyProperty(compilerAnnotationHolder);
		this.reportInferredModifiers(compilerAnnotationHolder);
		this.aggregation.ifPresent((aggregation) ->
			this.reportInvalidAggregation(compilerAnnotationHolder, aggregation)
		);
	}

	private void reportOptionalKeyProperty(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.isOptional || !this.isKey())
		{
			return;
		}

		String message = String.format(
			"Key property '%s.%s' may not be optional.",
			this.owningClassifier.getName(),
			this.getName()
		);
		ParserRuleContext optionalMarker = this.getElementContext().getRuleContext(OptionalMarkerContext.class, 0);
		AntlrModifier keyModifier = this.getModifiers().detect(AntlrModifier::isKey);
		ImmutableList<ParserRuleContext> offendingContexts = Lists.immutable.with(
			optionalMarker,
			keyModifier.getElementContext()
		);
		compilerAnnotationHolder.add("ERR_OPT_KEY", message, this, offendingContexts);
	}

	private void reportInferredModifiers(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		for (AntlrModifier modifier : this.getModifiers())
		{
			ImmutableList<AntlrModifier> declaredModifiers = AntlrDataTypeProperty.getImpliedModifierKeywords(
				modifier.getKeyword()
			)
				.flatCollect(this::getModifiersByName)
				.reject(AntlrElement::hasMacro);
			if (declaredModifiers.isEmpty())
			{
				continue;
			}

			ImmutableList<String> keywords = declaredModifiers.collect(AntlrModifier::getKeyword);
			String message = String.format(
				keywords.size() == 1 ?
					"Modifier '%s' on %s property '%s.%s' is inferred and can be removed." :
					"Modifiers %s on %s property '%s.%s' are inferred and can be removed.",
				keywords.size() == 1 ? keywords.getOnly() : keywords,
				modifier.getKeyword(),
				this.owningClassifier.getName(),
				this.getName()
			);
			compilerAnnotationHolder.add(
				"ERR_MOD_INF",
				message,
				declaredModifiers,
				Lists.immutable.with(modifier),
				AnnotationSeverity.WARNING
			);
		}
	}

	private void reportInvalidAggregation(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrAggregation aggregation
	)
	{
		boolean derived = this.isDerived();
		for (AntlrModifier modifier : this.getModifiers())
		{
			// Reported through the declared modifier that implies it
			if (modifier.hasMacro())
			{
				continue;
			}

			if (modifier.isDerived())
			{
				String message = String.format(
					"Aggregate property '%s' may not have modifier 'derived'. The database computes its value, and 'derived' marks a property computed in application code.",
					this.getName()
				);
				compilerAnnotationHolder.add(
					"ERR_AGG_MOD",
					message,
					this,
					Lists.immutable.with(modifier.getElementContext(), aggregation.getElementContext())
				);
				continue;
			}

			// Covered by reportDerivedPrivateProperty()
			if (modifier.isPrivate() && derived)
			{
				continue;
			}

			String message = String.format(
				"Aggregate property '%s' may not have modifier '%s'.",
				this.getName(),
				modifier.getKeyword()
			);
			String annotationCode = modifier.isPrivate() ? "ERR_AGG_PRI" : "ERR_AGG_MOD";
			compilerAnnotationHolder.add(
				annotationCode,
				message,
				this,
				Lists.immutable.with(modifier.getElementContext(), aggregation.getElementContext())
			);
		}

		for (AbstractAntlrPropertyValidation validation : this.validations)
		{
			String message = String.format(
				"Aggregate property '%s' may not have validation '%s'. The database computes its value, so there is no input to validate.",
				this.getName(),
				validation.getKeywordToken().getText()
			);
			compilerAnnotationHolder.add(
				"ERR_AGG_VLD",
				message,
				this,
				Lists.immutable.with(validation.getElementContext(), aggregation.getElementContext())
			);
		}

		// TODO: Support aggregate properties on interfaces
		if (this.owningClassifier instanceof AntlrInterface owningInterface)
		{
			String message = String.format(
				"Aggregate property '%s.%s' may not be declared on an interface. Declare it on each implementing class instead.",
				owningInterface.getName(),
				this.getName()
			);
			this.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_INT",
				message,
				aggregation.getElementContext(),
				owningInterface,
				owningInterface.getElementContext().interfaceHeader().interfaceKeyword()
			);
			return;
		}

		if (this.owningClassifier instanceof AntlrClass owningClass && owningClass.isTransient())
		{
			String message = String.format(
				"Aggregate property '%s.%s' may not be declared on a transient class, which has no table for the database to compute it from.",
				owningClass.getName(),
				this.getName()
			);
			AntlrModifier transientModifier = owningClass.getModifierByName("transient");
			this.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_TNS",
				message,
				aggregation.getElementContext(),
				transientModifier,
				transientModifier.getElementContext()
			);
		}

		// TODO: Support aggregate properties on abstract classes
		if (this.owningClassifier instanceof AntlrClass owningClass && owningClass.isAbstract())
		{
			String message = String.format(
				"Aggregate property '%s.%s' may not be declared on an abstract class. Declare it on each concrete subclass instead.",
				owningClass.getName(),
				this.getName()
			);
			this.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_ABS",
				message,
				aggregation.getElementContext(),
				owningClass,
				owningClass.getElementContext().classHeader().abstractDeclaration()
			);
		}

		aggregation.reportErrors(compilerAnnotationHolder);
	}

	void addAggregationError(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull ParserRuleContext reference,
		@Nonnull IAntlrElement referencedElement,
		@Nonnull ParserRuleContext referencedContext
	)
	{
		this.addAggregationError(
			compilerAnnotationHolder,
			annotationCode,
			message,
			reference,
			referencedElement,
			Lists.immutable.with(referencedContext)
		);
	}

	void addAggregationError(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull String message,
		@Nonnull ParserRuleContext reference,
		@Nonnull IAntlrElement referencedElement,
		@Nonnull ImmutableList<ParserRuleContext> referencedContexts
	)
	{
		// TODO: Show the referenced element when it is declared in another file
		if (!referencedElement.getCompilationUnit().equals(this.getCompilationUnit()))
		{
			compilerAnnotationHolder.add(annotationCode, message, this, reference);
			return;
		}

		compilerAnnotationHolder.add(
			annotationCode,
			message,
			this,
			this.getSurroundingElements()
				.newWith(referencedElement)
				.newWithAll(referencedElement.getSurroundingElements())
				.distinct(),
			Lists.immutable.with(reference).newWithAll(referencedContexts)
		);
	}

	@Nonnull
	protected Optional<PrimitiveType> getPrimitiveType()
	{
		return Optional.empty();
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

		AbstractAntlrPropertyValidation firstValidation = validations.getFirst();
		String message = String.format("Duplicate validation '%s'.", firstValidation.getElementContext().getText());
		ImmutableList<ParserRuleContext> keywordTokens = validations
			.<ParserRuleContext>collect(AbstractAntlrPropertyValidation::getKeywordToken)
			.toImmutable();
		compilerAnnotationHolder.add("ERR_DUP_VAL", message, firstValidation, keywordTokens);
	}

	protected abstract void reportInvalidIdProperties(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder);

	private void reportInvalidForeignKeyProperties(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportForeignKeyMatchingDifferentKeys(compilerAnnotationHolder);
		this.reportForeignKeySharedByExclusiveRequiredEnds(compilerAnnotationHolder);
		this.keysMatchingThisForeignKey.forEachKey((associationEnd) ->
			this.reportInvalidForeignKeyProperties(compilerAnnotationHolder, associationEnd)
		);
	}

	private void reportInvalidForeignKeyProperties(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrAssociationEnd associationEnd
	)
	{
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
			AntlrAssociation association = associationEnd.getOwningAssociation();
			compilerAnnotationHolder.add(
				"ERR_ASO_KEY",
				message,
				association,
				Lists.immutable
					.<IAntlrElement>with(association.getRelationship())
					.newWithAll(association.getSurroundingElements())
					.distinct(),
				Lists.immutable
					.withAll(associationEnd.getForeignKeyReferences(this))
					.newWithAll(oppositeEnd.getForeignKeyReferences(oppositeForeignKey))
					.collect(AntlrElement::getElementContext)
			);
		}

		// An inferred relationship is drawn by underlining its whole association, which would hide the conflicting parts.
		ListIterable<AntlrDataTypePropertyReference> foreignKeyReferences = associationEnd
			.getForeignKeyReferences(this)
			.reject(AntlrElement::hasMacro);
		ImmutableList<IAntlrElement> foreignKeyDeclarationAndReferences = Lists.immutable
			.<IAntlrElement>with(this)
			.newWithAll(foreignKeyReferences);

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
			compilerAnnotationHolder.add(
				"ERR_FOR_MUL",
				message,
				Lists.immutable.with(this.optionalMarker, associationEnd.getMultiplicity()),
				foreignKeyDeclarationAndReferences
			);
			compilerAnnotationHolder.add(
				"ERR_FOR_MUL",
				message,
				Lists.immutable.with(associationEnd.getMultiplicity(), this.optionalMarker),
				foreignKeyDeclarationAndReferences
			);
		}

		if (
			!this.isOptional &&
			!this.isKey() &&
			associationEnd.isToOneOptional() &&
			!associationEnd.getOwningAssociation().hasFilteredRelationship()
		)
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
				Lists.immutable.with(this.getDataTypeReference(), associationEnd.getMultiplicity()),
				foreignKeyDeclarationAndReferences,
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
			ImmutableList<AntlrModifier> modifiers = associationEnd.getModifiersByName("final");
			compilerAnnotationHolder.add(
				"ERR_FOR_FIN",
				message,
				Lists.immutable.<IAntlrElement>with(this).newWithAll(modifiers),
				foreignKeyReferences
			);
			for (AntlrModifier modifier : modifiers)
			{
				compilerAnnotationHolder.add(
					"ERR_FOR_FIN",
					message,
					Lists.immutable.with(modifier, this),
					foreignKeyReferences
				);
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
				compilerAnnotationHolder.add(
					"ERR_FOR_FIN",
					message,
					Lists.immutable.with(modifier, associationEnd),
					foreignKeyDeclarationAndReferences
				);
			}
			compilerAnnotationHolder.add(
				"ERR_FOR_FIN",
				message,
				Lists.immutable.<IAntlrElement>with(associationEnd).newWithAll(modifiers),
				foreignKeyDeclarationAndReferences
			);
		}
	}

	private void reportForeignKeyMatchingDifferentKeys(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		MutableList<AntlrDataTypeProperty<?>> keys = this.keysMatchingThisForeignKey
			.valuesView()
			.<AntlrDataTypeProperty<?>>flatCollect((keysOfEnd) -> keysOfEnd)
			.toList()
			.distinct();
		// A second version end pointing at this property's class is reported as ERR_DUP_END.
		if (keys.size() <= 1 || this.keysMatchingThisForeignKey.keysView().count(AntlrAssociationEnd::isVersioned) > 1)
		{
			return;
		}

		MutableList<String> keyNames = keys.collect((key) ->
			"'%s.%s'".formatted(key.getOwningClassifier().getName(), key.getName())
		);
		MutableList<String> keyClassNames = keys.collect((key) -> key.getOwningClassifier().getName()).distinct();
		MutableList<String> classNames = Lists.mutable
			.with(this.owningClassifier.getName())
			.withAll(keyClassNames)
			.distinct()
			.collect("'%s'"::formatted);
		String sharedKeyClassFix =
			keyClassNames.size() == 1 ?
				"" :
				", or declare a class with the shared value as its key and relate %s and %s to it".formatted(
					classNames.take(classNames.size() - 1).makeString(),
					classNames.getLast()
				);
		MutableList<IAntlrElement> offendingElements = Lists.mutable.empty();
		this.keysMatchingThisForeignKey.forEachKey((associationEnd) ->
			offendingElements.addAllIterable(associationEnd.getForeignKeyReferences(this))
		);
		keys.forEach((key) -> offendingElements.addAllIterable(key.getModifiersByName("key")));
		String message = String.format(
			"Foreign key '%s.%s' matches different keys: %s and %s. Give each key its own foreign key property%s.",
			this.owningClassifier.getName(),
			this.getName(),
			keyNames.take(keyNames.size() - 1).makeString(),
			keyNames.getLast(),
			sharedKeyClassFix
		);
		compilerAnnotationHolder.add(
			"ERR_FOR_KEY",
			message,
			offendingElements,
			Lists.mutable
				.<IAntlrElement>with(this)
				.withAll(keys)
				.withAll(
					this.keysMatchingThisForeignKey
						.keysView()
						.flatCollect((associationEnd) -> associationEnd.getKeyReferences(this))
				)
		);
	}

	private void reportForeignKeySharedByExclusiveRequiredEnds(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder
	)
	{
		ImmutableSet<AntlrDataTypeProperty<?>> keys = this.keysMatchingThisForeignKey
			.valuesView()
			.<AntlrDataTypeProperty<?>>flatCollect((keysOfEnd) -> keysOfEnd)
			.toImmutableSet();
		// TODO: Report compound foreign keys too, which identify an object only when all their properties are shared.
		ImmutableList<AntlrAssociationEnd> requiredEnds = this.keysMatchingThisForeignKey
			.keysView()
			.select((end) -> end.isToOneRequired() && end.getForeignKeys().keysView().size() == 1)
			.toImmutableList();
		ImmutableList<AntlrAssociationEnd> exclusiveEnds = requiredEnds.select((end) ->
			requiredEnds.anySatisfyWith(AntlrAssociationEnd::isExclusiveWith, end)
		);
		// A foreign key that matches different keys is reported as ERR_FOR_KEY.
		if (keys.size() > 1 || exclusiveEnds.isEmpty())
		{
			return;
		}

		AntlrDataTypeProperty<?> key = keys.getOnly();
		ImmutableList<String> endNames = exclusiveEnds.collect((end) ->
			"'%s.%s'".formatted(end.getOwningClassifier().getName(), end.getName())
		);
		ImmutableList<AntlrClass> types = exclusiveEnds.collect(AntlrAssociationEnd::getType).distinct();
		ImmutableList<String> typeNames = types.collect((type) -> "'%s'".formatted(type.getName()));
		String message = String.format(
			"Foreign key '%s.%s' cannot be shared by required association ends %s and %s. Each value matches the inherited key '%s.%s' of a single object, which cannot belong to classes %s and %s at the same time.",
			this.owningClassifier.getName(),
			this.getName(),
			endNames.take(endNames.size() - 1).makeString(),
			endNames.getLast(),
			key.getOwningClassifier().getName(),
			key.getName(),
			typeNames.take(typeNames.size() - 1).makeString(),
			typeNames.getLast()
		);
		compilerAnnotationHolder.add(
			"ERR_FOR_REQ",
			message,
			exclusiveEnds.flatCollectWith(AntlrAssociationEnd::getKeyReferences, this),
			Lists.mutable
				.<IAntlrElement>with(this, key)
				.withAll(types.flatCollectWith(AntlrClass::getSuperClassifierReferencesTo, key.getOwningClassifier()))
				.withAll(exclusiveEnds.collect((end) -> end.getOwningAssociation().getSourceEnd().classReference))
				.withAll(exclusiveEnds.flatCollectWith(AntlrAssociationEnd::getForeignKeyReferences, this))
				.distinct(),
			exclusiveEnds.flatCollect((end) -> end.getOwningAssociation().getAssociationEnds()),
			AnnotationSeverity.ERROR
		);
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
