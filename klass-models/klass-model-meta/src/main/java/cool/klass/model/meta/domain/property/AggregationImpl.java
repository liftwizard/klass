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

package cool.klass.model.meta.domain.property;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.property.AggregateFunction;
import cool.klass.model.meta.domain.api.property.Aggregation;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;

public final class AggregationImpl
	implements Aggregation
{
	@Nonnull
	private final DataTypeProperty owningProperty;

	@Nonnull
	private final AggregateFunction function;

	@Nonnull
	private final AssociationEnd associationEnd;

	@Nonnull
	private final Optional<PrimitiveProperty> aggregatedProperty;

	public AggregationImpl(
		@Nonnull DataTypeProperty owningProperty,
		@Nonnull AggregateFunction function,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Optional<PrimitiveProperty> aggregatedProperty
	)
	{
		this.owningProperty = Objects.requireNonNull(owningProperty);
		this.function = Objects.requireNonNull(function);
		this.associationEnd = Objects.requireNonNull(associationEnd);
		this.aggregatedProperty = Objects.requireNonNull(aggregatedProperty);
	}

	@Nonnull
	@Override
	public DataTypeProperty getOwningProperty()
	{
		return this.owningProperty;
	}

	@Nonnull
	@Override
	public AggregateFunction getFunction()
	{
		return this.function;
	}

	@Nonnull
	@Override
	public AssociationEnd getAssociationEnd()
	{
		return this.associationEnd;
	}

	@Nonnull
	@Override
	public Optional<PrimitiveProperty> getAggregatedProperty()
	{
		return this.aggregatedProperty;
	}

	@Override
	public String toString()
	{
		String path = this.aggregatedProperty.map((property) -> "." + property.getName()).orElse("");
		return "%s(this.%s%s)".formatted(this.function.getPrettyName(), this.associationEnd.getName(), path);
	}
}
