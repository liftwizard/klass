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

package cool.klass.serialization.jackson.response;

import java.util.Objects;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.annotation.JsonProperty;
import cool.klass.model.meta.domain.api.order.OrderByDirection;

public class KlassResponseOrderBy
{
	@Nonnull
	private final String thisMemberReferencePath;

	@Nonnull
	private final OrderByDirection orderByDirection;

	public KlassResponseOrderBy(@Nonnull String thisMemberReferencePath, @Nonnull OrderByDirection orderByDirection)
	{
		this.thisMemberReferencePath = Objects.requireNonNull(thisMemberReferencePath);
		this.orderByDirection = Objects.requireNonNull(orderByDirection);
	}

	@JsonProperty
	@Nonnull
	public String getThisMemberReferencePath()
	{
		return this.thisMemberReferencePath;
	}

	@JsonProperty
	@Nonnull
	public String getOrderByDirection()
	{
		return this.orderByDirection.getPrettyName();
	}

	@Override
	public String toString()
	{
		return this.thisMemberReferencePath + " " + this.orderByDirection;
	}
}
