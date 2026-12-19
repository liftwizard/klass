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
import cool.klass.model.converter.compiler.state.AntlrInterface;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.AntlrType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteria;
import cool.klass.model.converter.compiler.state.property.validation.AbstractAntlrPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMaxLengthPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMaxPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMinLengthPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMinPropertyValidation;
import cool.klass.model.meta.domain.api.DataType;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.property.AggregateFunction;
import cool.klass.model.meta.domain.property.AbstractDataTypeProperty.DataTypePropertyBuilder;
import cool.klass.model.meta.domain.property.AbstractDataTypeProperty.DataTypePropertyBuilder.AggregationBuilder;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.domain.property.validation.AbstractPropertyValidation.PropertyValidationBuilder;
import cool.klass.model.meta.domain.property.validation.MaxLengthPropertyValidationImpl.MaxLengthPropertyValidationBuilder;
import cool.klass.model.meta.domain.property.validation.MaxPropertyValidationImpl.MaxPropertyValidationBuilder;
import cool.klass.model.meta.domain.property.validation.MinLengthPropertyValidationImpl.MinLengthPropertyValidationBuilder;
import cool.klass.model.meta.domain.property.validation.MinPropertyValidationImpl.MinPropertyValidationBuilder;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ClassDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.MemberReferenceContext;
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
	private AntlrAggregation aggregation;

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
		if (this.aggregation != null)
		{
			throw new IllegalStateException();
		}
		this.aggregation = Objects.requireNonNull(aggregation);
	}

	public boolean hasAggregation()
	{
		return this.aggregation != null;
	}

	public AntlrAggregation getAggregation()
	{
		return Objects.requireNonNull(this.aggregation);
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

		Optional<AggregationBuilder> aggregationBuilder = Optional.ofNullable(this.aggregation).map(
			AntlrAggregation::build
		);
		this.getElementBuilder().setAggregationBuilder(aggregationBuilder);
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
		this.reportInvalidAggregation(compilerAnnotationHolder);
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
				this,
				declaredModifiers.collect(AntlrElement::getElementContext),
				AnnotationSeverity.WARNING
			);
		}
	}

	private void reportInvalidAggregation(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.aggregation == null)
		{
			return;
		}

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
					Lists.immutable.with(modifier.getElementContext(), this.aggregation.getElementContext())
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
				Lists.immutable.with(modifier.getElementContext(), this.aggregation.getElementContext())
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
				Lists.immutable.with(validation.getElementContext(), this.aggregation.getElementContext())
			);
		}

		AggregateFunction function = this.getAggregateFunction();
		String functionName = function.getPrettyName();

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
				this.aggregation.getElementContext(),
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
				this.aggregation.getElementContext(),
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
				this.aggregation.getElementContext(),
				owningClass,
				owningClass.getElementContext().classHeader().abstractDeclaration()
			);
		}

		this.reportInvalidAggregateOptionality(compilerAnnotationHolder, function);

		AssociationEndReferenceContext associationEndReference = this.aggregation
			.getElementContext()
			.associationEndReference();
		String associationEndName = associationEndReference.getText();
		AntlrAssociationEnd associationEnd = this.aggregation.getAssociationEnd();
		if (associationEnd == AntlrAssociationEnd.AMBIGUOUS)
		{
			// Covered by ERR_DUP_PRP
			return;
		}
		if (associationEnd == AntlrAssociationEnd.NOT_FOUND)
		{
			this.owningClassifier.reportMemberNotFound(
				compilerAnnotationHolder,
				"ERR_AGG_END",
				this,
				associationEndReference
			);
			return;
		}

		if (!associationEnd.isToMany())
		{
			String message = String.format(
				"Aggregation '%s' requires a to-many association end, but '%s.%s' has multiplicity %s.",
				functionName,
				this.owningClassifier.getName(),
				associationEndName,
				associationEnd.getMultiplicity().getMultiplicity().getPrettyName()
			);
			this.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_MUL",
				message,
				associationEndReference,
				associationEnd,
				associationEnd.getMultiplicity().getElementContext()
			);
			return;
		}

		AntlrAssociation association = associationEnd.getOwningAssociation();
		ImmutableList<AntlrCriteria> unsupportedFilterCriteria = association.hasFilteredRelationship() ?
			association
				.getRelationship()
				.getCriteria()
				.getFilterCriteria()
				.reject(AntlrCriteria::canFilterAggregation) :
			Lists.immutable.empty();
		if (unsupportedFilterCriteria.notEmpty())
		{
			String message = String.format(
				"Aggregations on reference properties require simple joins, but association end '%s.%s' has additional criteria other than foreign key equality and comparisons with literals.",
				this.owningClassifier.getName(),
				associationEndName
			);
			this.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_FKY",
				message,
				associationEndReference,
				association.getRelationship(),
				unsupportedFilterCriteria.collect(AntlrCriteria::getElementContext)
			);
		}
		else if (!associationEnd.getOpposite().hasForeignKeys())
		{
			String message = String.format(
				"Aggregations on reference properties require simple joins, but association end '%s.%s' is not joined by foreign key equality.",
				this.owningClassifier.getName(),
				associationEndName
			);
			compilerAnnotationHolder.add("ERR_AGG_FKY", message, this, associationEndReference);
		}

		MemberReferenceContext memberReference = this.aggregation.getElementContext().memberReference();
		if (!function.aggregatesProperty())
		{
			if (memberReference != null)
			{
				String message = String.format(
					"Aggregation '%s' takes a reference property, like '%s.%s', not a data type property of it. Remove '.%s', as in '%s(this.%s)'.",
					functionName,
					this.owningClassifier.getName(),
					associationEndName,
					memberReference.getText(),
					functionName,
					associationEndName
				);
				compilerAnnotationHolder.add("ERR_AGG_PTH", message, this, memberReference);
			}
			this.reportInvalidAggregateType(compilerAnnotationHolder, function, Optional.empty());
			return;
		}

		if (memberReference == null)
		{
			String message = String.format(
				"Aggregation '%s' takes a primitive property of a reference property, like '%s.%s'. Name it, as in '%s(this.%s.<property>)'.",
				functionName,
				this.owningClassifier.getName(),
				associationEndName,
				functionName,
				associationEndName
			);
			compilerAnnotationHolder.add("ERR_AGG_PTH", message, this, associationEndReference);
			return;
		}

		String aggregatedPropertyName = memberReference.getText();
		AntlrClass aggregatedClass = associationEnd.getType();
		AntlrDataTypeProperty<?> aggregatedProperty = aggregatedClass.getDataTypePropertyByName(aggregatedPropertyName);
		if (aggregatedProperty == AntlrDataTypeProperty.AMBIGUOUS)
		{
			// Covered by ERR_DUP_PRP
			return;
		}
		if (aggregatedProperty == AntlrEnumerationProperty.NOT_FOUND)
		{
			aggregatedClass.reportMemberNotFound(compilerAnnotationHolder, "ERR_AGG_PRP", this, memberReference);
			return;
		}

		if (aggregatedProperty.isDerived())
		{
			String message = String.format(
				"Aggregation '%s' reads property '%s.%s' in the database, but that property is derived, so application code computes it and the database never stores it.",
				functionName,
				aggregatedClass.getName(),
				aggregatedPropertyName
			);
			this.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_DRV",
				message,
				memberReference,
				aggregatedProperty,
				aggregatedProperty.getModifiers().detect(AntlrModifier::isDerived).getElementContext()
			);
			return;
		}

		// TODO: Support aggregations of aggregate properties
		if (aggregatedProperty.hasAggregation())
		{
			String message = String.format(
				"Aggregation '%s' reads property '%s.%s', but that property is an aggregate. Aggregations of aggregate properties are not supported yet.",
				functionName,
				aggregatedClass.getName(),
				aggregatedPropertyName
			);
			this.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_NST",
				message,
				memberReference,
				aggregatedProperty,
				aggregatedProperty.aggregation.getElementContext()
			);
			return;
		}

		this.reportInvalidAggregateType(compilerAnnotationHolder, function, Optional.of(aggregatedProperty));
	}

	private void addAggregationError(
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

	private void addAggregationError(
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

	private void reportInvalidAggregateOptionality(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AggregateFunction function
	)
	{
		if (function.isNullWhenEmpty() && !this.isOptional)
		{
			String message = String.format(
				"Aggregation '%s' produces null when there are no rows, so property '%s' must be optional, as in '%s?'.",
				function.getPrettyName(),
				this.getName(),
				this.getTypeName()
			);
			compilerAnnotationHolder.add(
				"ERR_AGG_OPT",
				message,
				this,
				Lists.immutable.with(
					this.getTypeParserRuleContext(),
					this.aggregation.getElementContext().aggregateFunction()
				)
			);
		}
		else if (!function.isNullWhenEmpty() && this.isOptional)
		{
			String message = String.format(
				"Aggregation '%s' always produces a value, so property '%s' must be required, as in '%s'.",
				function.getPrettyName(),
				this.getName(),
				this.getTypeName()
			);
			ParserRuleContext optionalMarker = this.getElementContext().getRuleContext(OptionalMarkerContext.class, 0);
			compilerAnnotationHolder.add(
				"ERR_AGG_OPT",
				message,
				this,
				Lists.immutable.with(
					this.getTypeParserRuleContext(),
					optionalMarker,
					this.aggregation.getElementContext().aggregateFunction()
				)
			);
		}
	}

	private void reportInvalidAggregateType(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AggregateFunction function,
		@Nonnull Optional<AntlrDataTypeProperty<?>> aggregatedProperty
	)
	{
		Optional<PrimitiveType> aggregatedType = aggregatedProperty.flatMap(AntlrDataTypeProperty::getPrimitiveType);
		if (aggregatedProperty.isPresent() && !AntlrDataTypeProperty.canAggregate(function, aggregatedType))
		{
			String message = String.format(
				"Aggregation '%s' needs %s, but property '%s.%s' has type %s.",
				function.getPrettyName(),
				function == AggregateFunction.SUM || function == AggregateFunction.AVERAGE ?
					"a number: Integer, Long, Float or Double" :
					"an ordered type: a number, String, Instant or LocalDate",
				aggregatedProperty.get().getOwningClassifier().getName(),
				aggregatedProperty.get().getName(),
				aggregatedProperty.get().getTypeName()
			);
			this.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_ARG",
				message,
				this.aggregation.getElementContext().memberReference(),
				aggregatedProperty.get(),
				aggregatedProperty.get().getTypeParserRuleContext()
			);
			return;
		}

		ImmutableList<PrimitiveType> expectedTypes = AntlrDataTypeProperty.getAggregateTypes(function, aggregatedType);
		Optional<PrimitiveType> actualType = this.getPrimitiveType();
		if (actualType.isPresent() && expectedTypes.contains(actualType.get()))
		{
			return;
		}

		String message = String.format(
			"Aggregation '%s' produces %s, so property '%s' must have type %s, but its type is %s.",
			function.getPrettyName(),
			expectedTypes.size() == 1 ? "a " + expectedTypes.getOnly().getPrettyName() : "a number",
			this.getName(),
			expectedTypes.collect(PrimitiveType::getPrettyName).makeString(" or "),
			this.getTypeName()
		);
		aggregatedProperty
			.filter((ignored) -> function != AggregateFunction.AVERAGE)
			.ifPresentOrElse(
				(property) ->
					this.addAggregationError(
						compilerAnnotationHolder,
						"ERR_AGG_TYP",
						String.format(
							function == AggregateFunction.SUM ?
								"Aggregation 'sum' of '%1$s.%2$s', which has type %3$s, produces a %4$s, so property '%5$s' must have type %4$s, but its type is %6$s." :
								"Aggregation '%7$s' produces the type of the property it reads, and '%1$s.%2$s' has type %3$s, so property '%5$s' must have type %4$s, but its type is %6$s.",
							property.getOwningClassifier().getName(),
							property.getName(),
							property.getTypeName(),
							expectedTypes.getOnly().getPrettyName(),
							this.getName(),
							this.getTypeName(),
							function.getPrettyName()
						),
						this.getTypeParserRuleContext(),
						property,
						property.getTypeParserRuleContext()
					),
				() ->
					compilerAnnotationHolder.add(
						"ERR_AGG_TYP",
						message,
						this,
						Lists.immutable.with(
							this.getTypeParserRuleContext(),
							this.aggregation.getElementContext().aggregateFunction()
						)
					)
			);
	}

	private static boolean canAggregate(
		@Nonnull AggregateFunction function,
		@Nonnull Optional<PrimitiveType> aggregatedType
	)
	{
		return aggregatedType
			.filter(
				(type) ->
					switch (function)
					{
						case SUM, AVERAGE -> type.isNumeric();
						case MIN, MAX -> type.isComparable();
						case COUNT, EXISTS, NOT_EXISTS -> throw new AssertionError(function);
					}
			)
			.isPresent();
	}

	@Nonnull
	private static ImmutableList<PrimitiveType> getAggregateTypes(
		@Nonnull AggregateFunction function,
		@Nonnull Optional<PrimitiveType> aggregatedType
	)
	{
		return switch (function)
		{
			case COUNT -> Lists.immutable.with(PrimitiveType.INTEGER, PrimitiveType.LONG);
			case EXISTS, NOT_EXISTS -> Lists.immutable.with(PrimitiveType.BOOLEAN);
			case AVERAGE -> Lists.immutable.with(PrimitiveType.DOUBLE);
			// A sum overflows the type of the values it adds long before one value does
			case SUM -> Lists.immutable.with(
				aggregatedType
					.filter((type) -> type == PrimitiveType.FLOAT || type == PrimitiveType.DOUBLE)
					.map((type) -> PrimitiveType.DOUBLE)
					.orElse(PrimitiveType.LONG)
			);
			case MIN, MAX -> Lists.immutable.with(aggregatedType.orElseThrow());
		};
	}

	@Nonnull
	public AggregateFunction getAggregateFunction()
	{
		return this.aggregation.getFunction();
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
