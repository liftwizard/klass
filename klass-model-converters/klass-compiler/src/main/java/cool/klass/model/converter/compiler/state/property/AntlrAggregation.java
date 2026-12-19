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

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteria;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.property.AggregateFunction;
import cool.klass.model.meta.domain.property.AbstractDataTypeProperty.DataTypePropertyBuilder.AggregationBuilder;
import cool.klass.model.meta.grammar.KlassParser.AggregationContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;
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
	private final AntlrAssociationEnd associationEnd;

	@Nonnull
	private final Optional<AntlrDataTypeProperty<?>> aggregatedProperty;

	public AntlrAggregation(
		@Nonnull AggregationContext elementContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		@Nonnull AntlrDataTypeProperty<?> owningProperty,
		@Nonnull AggregateFunction function,
		@Nonnull AntlrAssociationEnd associationEnd,
		@Nonnull Optional<AntlrDataTypeProperty<?>> aggregatedProperty
	)
	{
		super(elementContext, compilationUnit);
		this.owningProperty = Objects.requireNonNull(owningProperty);
		this.function = Objects.requireNonNull(function);
		this.associationEnd = Objects.requireNonNull(associationEnd);
		this.aggregatedProperty = Objects.requireNonNull(aggregatedProperty);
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

	@Nonnull
	public AntlrDataTypeProperty<?> getOwningProperty()
	{
		return this.owningProperty;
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
			this.aggregatedProperty.ifPresent((ignored) ->
				this.reportUnexpectedAggregatedProperty(compilerAnnotationHolder)
			);
			this.reportInvalidAggregateType(compilerAnnotationHolder, this.function, Optional.empty());
			return;
		}

		this.aggregatedProperty.ifPresentOrElse(
			(property) -> this.reportInvalidAggregatedProperty(compilerAnnotationHolder, this.function, property),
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
		AssociationEndReferenceContext associationEndReference = this.getElementContext().associationEndReference();
		String message = String.format(
			"Aggregation '%s' requires a to-many association end, but '%s.%s' has multiplicity %s.",
			this.function.getPrettyName(),
			this.owningProperty.getOwningClassifier().getName(),
			associationEndReference.getText(),
			this.associationEnd.getMultiplicity().getMultiplicity().getPrettyName()
		);
		this.owningProperty.addAggregationError(
			compilerAnnotationHolder,
			"ERR_AGG_MUL",
			message,
			associationEndReference,
			this.associationEnd,
			this.associationEnd.getMultiplicity().getElementContext()
		);
	}

	private void reportUnsupportedJoin(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AssociationEndReferenceContext associationEndReference = this.getElementContext().associationEndReference();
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
			String message = String.format(
				"Aggregations on reference properties require simple joins, but association end '%s.%s' has additional criteria other than foreign key equality and comparisons with literals.",
				this.owningProperty.getOwningClassifier().getName(),
				associationEndReference.getText()
			);
			this.owningProperty.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_FKY",
				message,
				associationEndReference,
				association.getRelationship(),
				unsupportedFilterCriteria.collect(AntlrCriteria::getElementContext)
			);
		}
		else if (!this.associationEnd.getOpposite().hasForeignKeys())
		{
			String message = String.format(
				"Aggregations on reference properties require simple joins, but association end '%s.%s' is not joined by foreign key equality.",
				this.owningProperty.getOwningClassifier().getName(),
				associationEndReference.getText()
			);
			compilerAnnotationHolder.add("ERR_AGG_FKY", message, this.owningProperty, associationEndReference);
		}
	}

	private void reportUnexpectedAggregatedProperty(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String functionName = this.function.getPrettyName();
		String associationEndName = this.getElementContext().associationEndReference().getText();
		DataTypePropertyReferenceContext dataTypePropertyReference =
			this.getElementContext().dataTypePropertyReference();
		String message = String.format(
			"Aggregation '%s' takes a reference property, like '%s.%s', not a data type property of it. Remove '.%s', as in '%s(this.%s)'.",
			functionName,
			this.owningProperty.getOwningClassifier().getName(),
			associationEndName,
			dataTypePropertyReference.getText(),
			functionName,
			associationEndName
		);
		compilerAnnotationHolder.add("ERR_AGG_PTH", message, this.owningProperty, dataTypePropertyReference);
	}

	private void reportMissingAggregatedProperty(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String functionName = this.function.getPrettyName();
		AssociationEndReferenceContext associationEndReference = this.getElementContext().associationEndReference();
		String associationEndName = associationEndReference.getText();
		String message = String.format(
			"Aggregation '%s' takes a primitive property of a reference property, like '%s.%s'. Name it, as in '%s(this.%s.<property>)'.",
			functionName,
			this.owningProperty.getOwningClassifier().getName(),
			associationEndName,
			functionName,
			associationEndName
		);
		compilerAnnotationHolder.add("ERR_AGG_PTH", message, this.owningProperty, associationEndReference);
	}

	private void reportInvalidAggregatedProperty(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AggregateFunction function,
		@Nonnull AntlrDataTypeProperty<?> aggregatedProperty
	)
	{
		String functionName = function.getPrettyName();
		DataTypePropertyReferenceContext dataTypePropertyReference =
			this.getElementContext().dataTypePropertyReference();
		String aggregatedPropertyName = dataTypePropertyReference.getText();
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
				dataTypePropertyReference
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
			this.owningProperty.addAggregationError(
				compilerAnnotationHolder,
				"ERR_AGG_DRV",
				message,
				dataTypePropertyReference,
				aggregatedProperty,
				aggregatedProperty.getModifiers().detect(AntlrModifier::isDerived).getElementContext()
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
				this.owningProperty.addAggregationError(
					compilerAnnotationHolder,
					"ERR_AGG_NST",
					message,
					dataTypePropertyReference,
					aggregatedProperty,
					nestedAggregation.getElementContext()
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
						"Aggregation '%s' needs %s, but property '%s.%s' has type %s.",
						function.getPrettyName(),
						function == AggregateFunction.SUM || function == AggregateFunction.AVERAGE ?
							"a number: Integer, Long, Float or Double" :
							"an ordered type: a number, String, Instant or LocalDate",
						property.getOwningClassifier().getName(),
						property.getName(),
						property.getTypeName()
					);
					this.owningProperty.addAggregationError(
						compilerAnnotationHolder,
						"ERR_AGG_ARG",
						message,
						this.getElementContext().dataTypePropertyReference(),
						property,
						property.getTypeParserRuleContext()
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
								"Aggregation '%s' of '%s.%s', which has type %s, produces a %s, so property '%s' must have type %s, but its type is %s.",
								function.getPrettyName(),
								property.getOwningClassifier().getName(),
								property.getName(),
								property.getTypeName(),
								expectedType,
								this.owningProperty.getName(),
								expectedType,
								this.owningProperty.getTypeName()
							) :
							String.format(
								"Aggregation '%s' produces the type of the property it reads, and '%s.%s' has type %s, so property '%s' must have type %s, but its type is %s.",
								function.getPrettyName(),
								property.getOwningClassifier().getName(),
								property.getName(),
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
