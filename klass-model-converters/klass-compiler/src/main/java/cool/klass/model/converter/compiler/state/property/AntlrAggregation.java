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
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrRelationship;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteria;
import cool.klass.model.converter.compiler.state.value.AntlrAssociationEndReference;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.property.AggregateFunction;
import cool.klass.model.meta.domain.property.AbstractDataTypeProperty.DataTypePropertyBuilder.AggregationBuilder;
import cool.klass.model.meta.grammar.KlassParser.AggregationContext;
import cool.klass.model.meta.grammar.KlassParser.OptionalMarkerContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class AntlrAggregation
	extends AntlrElement
{
	@Nonnull
	private final AntlrDataTypeProperty<?> owningProperty;

	@Nonnull
	private final AggregateFunction function;

	@Nonnull
	private final AntlrAggregateFunction functionKeyword;

	@Nonnull
	private final AntlrAssociationEndReference associationEndReference;

	@Nonnull
	private final AntlrAssociationEnd associationEnd;

	@Nonnull
	private final Optional<AntlrDataTypePropertyReference> aggregatedPropertyReference;

	@Nonnull
	private final Optional<AntlrDataTypeProperty<?>> aggregatedProperty;

	public AntlrAggregation(
		@Nonnull AggregationContext elementContext,
		@Nonnull AntlrDataTypeProperty<?> owningProperty,
		@Nonnull AggregateFunction function,
		@Nonnull AntlrAssociationEndReference associationEndReference,
		@Nonnull Optional<AntlrDataTypePropertyReference> aggregatedPropertyReference
	)
	{
		super(elementContext);
		this.owningProperty = Objects.requireNonNull(owningProperty);
		this.function = Objects.requireNonNull(function);
		this.functionKeyword = new AntlrAggregateFunction(elementContext.aggregateFunction(), this);
		this.associationEndReference = Objects.requireNonNull(associationEndReference);
		this.associationEnd = associationEndReference.getAssociationEnd();
		this.aggregatedPropertyReference = Objects.requireNonNull(aggregatedPropertyReference);
		this.aggregatedProperty = aggregatedPropertyReference.map(AntlrDataTypePropertyReference::getDataTypeProperty);
	}

	@Nonnull
	@Override
	public AggregationContext getElementContext()
	{
		return (AggregationContext) super.getElementContext();
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningProperty);
	}

	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportInvalidAggregateOptionality(compilerAnnotationHolder, this.function);

		if (this.associationEnd == AntlrAssociationEnd.AMBIGUOUS)
		{
			// Covered by ERR_DUP_PRP
			return;
		}
		if (this.associationEnd == AntlrAssociationEnd.NOT_FOUND)
		{
			this.reportAssociationEndNotFound(compilerAnnotationHolder);
			return;
		}
		if (!this.associationEnd.isToMany())
		{
			this.reportToOneAssociationEnd(compilerAnnotationHolder);
			return;
		}

		this.reportUnsupportedJoin(compilerAnnotationHolder);

		if (!this.function.aggregatesProperty())
		{
			this.aggregatedPropertyReference.ifPresent((reference) ->
				this.reportUnexpectedAggregatedProperty(compilerAnnotationHolder, reference)
			);
			this.reportInvalidAggregateType(compilerAnnotationHolder, this.function, Optional.empty());
			return;
		}

		this.aggregatedPropertyReference.ifPresentOrElse(
			(reference) -> this.reportInvalidAggregatedProperty(compilerAnnotationHolder, this.function, reference),
			() -> this.reportMissingAggregatedProperty(compilerAnnotationHolder)
		);
	}

	private void reportAssociationEndNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.owningProperty
			.getOwningClassifier()
			.reportMemberNotFound(
				compilerAnnotationHolder,
				"ERR_AGG_END",
				this.owningProperty,
				this.getElementContext().associationEndReference()
			);
	}

	private void reportToOneAssociationEnd(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format(
			"Aggregation '%s' requires a to-many association end, but '%s.%s' has multiplicity %s.",
			this.function.getPrettyName(),
			this.owningProperty.getOwningClassifier().getName(),
			this.associationEnd.getName(),
			this.associationEnd.getMultiplicity().getMultiplicity().getPrettyName()
		);
		compilerAnnotationHolder.add(
			"ERR_AGG_MUL",
			message,
			this.associationEndReference,
			Lists.immutable.with(this.functionKeyword, this.associationEnd.getMultiplicity()),
			this.associationEnd.getQualifiedNameElements().newWith(this.associationEndReference),
			AnnotationSeverity.ERROR
		);
	}

	private void reportUnsupportedJoin(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrAssociation association = this.associationEnd.getOwningAssociation();
		ImmutableList<AntlrCriteria> unsupportedFilterCriteria = association.hasFilteredRelationship() ?
			association
				.getRelationship()
				.getCriteria()
				.getFilterCriteria()
				.reject(AntlrCriteria::canFilterAggregation) :
			Lists.immutable.empty();
		if (unsupportedFilterCriteria.notEmpty())
		{
			this.reportUnsupportedJoin(
				compilerAnnotationHolder,
				"has additional criteria other than foreign key equality and comparisons with literals",
				unsupportedFilterCriteria
			);
		}
		else if (!this.associationEnd.getOpposite().hasForeignKeys())
		{
			this.reportUnsupportedJoin(
				compilerAnnotationHolder,
				"is not joined by foreign key equality",
				Lists.immutable.fromStream(
					Optional.ofNullable(association.getRelationship()).map(AntlrRelationship::getCriteria).stream()
				)
			);
		}
	}

	private void reportUnsupportedJoin(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String reason,
		@Nonnull ImmutableList<AntlrCriteria> unsupportedCriteria
	)
	{
		String message = String.format(
			"Aggregations on reference properties require simple joins, but association end '%s.%s' %s.",
			this.owningProperty.getOwningClassifier().getName(),
			this.associationEnd.getName(),
			reason
		);
		ImmutableList<IAntlrElement> declarations = unsupportedCriteria.flatCollect(
			AntlrCriteria::getReferencedDeclarations
		);
		compilerAnnotationHolder.add(
			"ERR_AGG_FKY",
			message,
			this.associationEndReference,
			Lists.immutable.<IAntlrElement>with(this.functionKeyword).newWithAll(unsupportedCriteria),
			Lists.immutable
				.<IAntlrElement>with(this.associationEndReference)
				.newWithAll(
					unsupportedCriteria.isEmpty() ?
						this.associationEnd.getQualifiedNameElements() :
						Lists.immutable.with(this.associationEnd)
				)
				.newWithAll(declarations)
				.newWithAll(
					declarations
						.selectInstancesOf(AntlrProperty.class)
						.flatCollect(AntlrProperty::getModifiers)
						.select(AntlrModifier::isKey)
				),
			AnnotationSeverity.ERROR
		);
	}

	private void reportUnexpectedAggregatedProperty(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrDataTypePropertyReference reference
	)
	{
		String functionName = this.function.getPrettyName();
		String associationEndName = this.associationEnd.getName();
		String message = String.format(
			"Aggregation '%s' takes a reference property, like '%s.%s', not a data type property of it. Remove '.%s', as in '%s(this.%s)'.",
			functionName,
			this.owningProperty.getOwningClassifier().getName(),
			associationEndName,
			reference.getElementContext().getText(),
			functionName,
			associationEndName
		);
		compilerAnnotationHolder.add(
			"ERR_AGG_PTH",
			message,
			reference,
			Lists.immutable.with(this.functionKeyword, reference),
			Lists.immutable.with(reference.getDataTypeProperty()).reject(IAntlrElement::isError),
			AnnotationSeverity.ERROR
		);
	}

	private void reportMissingAggregatedProperty(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String functionName = this.function.getPrettyName();
		String associationEndName = this.associationEnd.getName();
		String message = String.format(
			"Aggregation '%s' takes a primitive property of a reference property, like '%s.%s.<property>'. Name it, as in '%s(this.%s.<property>)'.",
			functionName,
			this.owningProperty.getOwningClassifier().getName(),
			associationEndName,
			functionName,
			associationEndName
		);
		compilerAnnotationHolder.add(
			"ERR_AGG_PTH",
			message,
			this.associationEndReference,
			Lists.immutable.with(this.functionKeyword, this.associationEndReference),
			this.associationEnd.getQualifiedNameElements(),
			AnnotationSeverity.ERROR
		);
	}

	private void reportInvalidAggregatedProperty(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AggregateFunction function,
		@Nonnull AntlrDataTypePropertyReference reference
	)
	{
		String functionName = function.getPrettyName();
		AntlrDataTypeProperty<?> aggregatedProperty = reference.getDataTypeProperty();
		String aggregatedPropertyName = reference.getElementContext().getText();
		AntlrClass aggregatedClass = this.associationEnd.getType();
		if (aggregatedProperty == AntlrDataTypeProperty.AMBIGUOUS)
		{
			// Covered by ERR_DUP_PRP
			return;
		}
		if (aggregatedProperty == AntlrEnumerationProperty.NOT_FOUND)
		{
			aggregatedClass.reportMemberNotFound(
				compilerAnnotationHolder,
				"ERR_AGG_PRP",
				this.owningProperty,
				reference.getElementContext()
			);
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
			compilerAnnotationHolder.add(
				"ERR_AGG_DRV",
				message,
				reference,
				Lists.immutable.with(
					this.functionKeyword,
					aggregatedProperty.getModifiers().detect(AntlrModifier::isDerived)
				),
				Lists.immutable.with(reference, aggregatedProperty),
				AnnotationSeverity.ERROR
			);
			return;
		}

		// TODO: Support aggregations of aggregate properties
		aggregatedProperty.getAggregation().ifPresentOrElse(
			(nestedAggregation) ->
			{
				String message = String.format(
					"Aggregation '%s' reads property '%s.%s', but that property is an aggregate. Aggregations of aggregate properties are not supported yet.",
					functionName,
					aggregatedClass.getName(),
					aggregatedPropertyName
				);
				compilerAnnotationHolder.add(
					"ERR_AGG_NST",
					message,
					reference,
					Lists.immutable.with(this.functionKeyword, nestedAggregation),
					Lists.immutable.with(reference, aggregatedProperty),
					AnnotationSeverity.ERROR
				);
			},
			() -> this.reportInvalidAggregateType(compilerAnnotationHolder, function, Optional.of(aggregatedProperty))
		);
	}

	private void reportInvalidAggregateOptionality(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AggregateFunction function
	)
	{
		if (function.isNullWhenEmpty() && !this.owningProperty.isOptional())
		{
			String message = String.format(
				"Aggregation '%s' produces null when there are no rows, so property '%s' must be optional, as in '%s?'.",
				function.getPrettyName(),
				this.owningProperty.getName(),
				this.owningProperty.getTypeName()
			);
			compilerAnnotationHolder.add(
				"ERR_AGG_OPT",
				message,
				this.owningProperty,
				Lists.immutable.with(
					this.owningProperty.getTypeParserRuleContext(),
					this.getElementContext().aggregateFunction()
				)
			);
		}
		else if (!function.isNullWhenEmpty() && this.owningProperty.isOptional())
		{
			String message = String.format(
				"Aggregation '%s' always produces a value, so property '%s' must be required, as in '%s'.",
				function.getPrettyName(),
				this.owningProperty.getName(),
				this.owningProperty.getTypeName()
			);
			ParserRuleContext optionalMarker = this.owningProperty
				.getElementContext()
				.getRuleContext(OptionalMarkerContext.class, 0);
			compilerAnnotationHolder.add(
				"ERR_AGG_OPT",
				message,
				this.owningProperty,
				Lists.immutable.with(
					this.owningProperty.getTypeParserRuleContext(),
					optionalMarker,
					this.getElementContext().aggregateFunction()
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
		aggregatedProperty
			.filter((property) -> !AntlrAggregation.canAggregate(function, property.getPrimitiveType()))
			.ifPresentOrElse(
				(property) ->
				{
					String message = String.format(
						"Aggregation '%s' needs %s, but property '%s' has type %s.",
						function.getPrettyName(),
						function == AggregateFunction.SUM || function == AggregateFunction.AVERAGE ?
							"a number: Integer, Long, Float or Double" :
							"an ordered type: a number, String, Instant or LocalDate",
						property,
						property.getTypeName()
					);
					compilerAnnotationHolder.add(
						"ERR_AGG_ARG",
						message,
						this.aggregatedPropertyReference.orElseThrow(),
						Lists.immutable.with(this.functionKeyword, property.getDataTypeReference()),
						Lists.immutable.with(this.aggregatedPropertyReference.orElseThrow(), property),
						AnnotationSeverity.ERROR
					);
				},
				() -> this.reportInvalidAggregateResultType(compilerAnnotationHolder, function, aggregatedProperty)
			);
	}

	private void reportInvalidAggregateResultType(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AggregateFunction function,
		@Nonnull Optional<AntlrDataTypeProperty<?>> aggregatedProperty
	)
	{
		Optional<PrimitiveType> aggregatedType = aggregatedProperty.flatMap(AntlrDataTypeProperty::getPrimitiveType);
		ImmutableList<PrimitiveType> expectedTypes = AntlrAggregation.getAggregateTypes(function, aggregatedType);
		if (this.owningProperty.getPrimitiveType().filter(expectedTypes::contains).isPresent())
		{
			return;
		}

		String message = String.format(
			"Aggregation '%s' produces %s, so property '%s' must have type %s, but its type is %s.",
			function.getPrettyName(),
			expectedTypes.size() == 1 ? "a " + expectedTypes.getOnly().getPrettyName() : "a number",
			this.owningProperty.getName(),
			expectedTypes.collect(PrimitiveType::getPrettyName).makeString(" or "),
			this.owningProperty.getTypeName()
		);
		aggregatedProperty
			.filter((ignored) -> function != AggregateFunction.AVERAGE)
			.ifPresentOrElse(
				(property) ->
				{
					String expectedType = expectedTypes.getOnly().getPrettyName();
					String propertyMessage =
						function == AggregateFunction.SUM ?
							String.format(
								"Aggregation '%s' of '%s', which has type %s, produces a %s, so property '%s' must have type %s, but its type is %s.",
								function.getPrettyName(),
								property,
								property.getTypeName(),
								expectedType,
								this.owningProperty.getName(),
								expectedType,
								this.owningProperty.getTypeName()
							) :
							String.format(
								"Aggregation '%s' produces the type of the property it reads, and '%s' has type %s, so property '%s' must have type %s, but its type is %s.",
								function.getPrettyName(),
								property,
								property.getTypeName(),
								this.owningProperty.getName(),
								expectedType,
								this.owningProperty.getTypeName()
							);
					this.owningProperty.addAggregationError(
						compilerAnnotationHolder,
						"ERR_AGG_TYP",
						propertyMessage,
						this.owningProperty.getTypeParserRuleContext(),
						property,
						property.getTypeParserRuleContext()
					);
				},
				() ->
					compilerAnnotationHolder.add(
						"ERR_AGG_TYP",
						message,
						this.owningProperty,
						Lists.immutable.with(
							this.owningProperty.getTypeParserRuleContext(),
							this.getElementContext().aggregateFunction()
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
	public AggregationBuilder build()
	{
		return new AggregationBuilder(
			this.function,
			this.associationEnd.getElementBuilder(),
			this.aggregatedProperty
				.map(AntlrPrimitiveProperty.class::cast)
				.map(AntlrPrimitiveProperty::getElementBuilder)
		);
	}
}
