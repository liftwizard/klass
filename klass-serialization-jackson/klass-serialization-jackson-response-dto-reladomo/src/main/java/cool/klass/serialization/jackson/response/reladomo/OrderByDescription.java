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

package cool.klass.serialization.jackson.response.reladomo;

import javax.annotation.Nonnull;

import com.gs.fw.common.mithra.attribute.Attribute;
import com.gs.fw.common.mithra.finder.orderby.AttributeBasedOrderBy;
import com.gs.fw.common.mithra.finder.orderby.OrderBy;
import cool.klass.serialization.jackson.response.KlassResponseBuilder;

/**
 * Describes a Reladomo order by for {@link KlassResponseBuilder#setOrderBy}.
 */
public final class OrderByDescription
{
	private OrderByDescription()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	/**
	 * Describes an order by as its attribute and direction, like {@code com/example/Question.createdOn descending}.
	 *
	 * <p>Reladomo keeps the direction private, but {@link AttributeBasedOrderBy#equals} compares it, so an order by is
	 * ascending exactly when it equals its attribute's {@link Attribute#ascendingOrderBy()}.
	 *
	 * @throws IllegalArgumentException if the order by chains several attributes, because Reladomo keeps its parts private
	 */
	@Nonnull
	public static String describe(@Nonnull OrderBy orderBy)
	{
		if (!(orderBy instanceof AttributeBasedOrderBy attributeBasedOrderBy))
		{
			throw new IllegalArgumentException(
				"Expected an order by of a single attribute but got " + orderBy.getClass().getCanonicalName()
			);
		}
		Attribute<?, ?> attribute = attributeBasedOrderBy.getAttribute();
		String direction = orderBy.equals(attribute.ascendingOrderBy()) ? "ascending" : "descending";
		return attribute + " " + direction;
	}
}
