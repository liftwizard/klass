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

package cool.klass.model.meta.domain.api.property;

import java.util.Optional;

import javax.annotation.Nonnull;

import org.eclipse.collections.api.map.OrderedMap;

/**
 * How the database computes an aggregate property, like {@code sum(this.votes.score)}.
 */
public interface Aggregation
{
	@Nonnull
	DataTypeProperty getOwningProperty();

	@Nonnull
	AggregateFunction getFunction();

	@Nonnull
	AssociationEnd getAssociationEnd();

	/**
	 * {@return the property the function reads, like {@code score} in {@code sum(this.votes.score)}, or empty for count, exists and notExists}
	 */
	@Nonnull
	Optional<DataTypeProperty> getAggregatedProperty();

	/**
	 * {@return the foreign keys of the aggregated class, mapped to the keys of the owning class}
	 */
	@Nonnull
	default OrderedMap<DataTypeProperty, DataTypeProperty> getForeignKeys()
	{
		AssociationEnd associationEnd = this.getAssociationEnd();
		OrderedMap<DataTypeProperty, DataTypeProperty> foreignKeys = associationEnd
			.getType()
			.getForeignKeys()
			.get(associationEnd.getOpposite());
		if (foreignKeys == null || foreignKeys.isEmpty())
		{
			throw new IllegalStateException(
				"Expected foreign keys on " +
					associationEnd.getType().getName() +
					" for aggregation of " +
					this.getOwningProperty()
			);
		}
		return foreignKeys;
	}
}
