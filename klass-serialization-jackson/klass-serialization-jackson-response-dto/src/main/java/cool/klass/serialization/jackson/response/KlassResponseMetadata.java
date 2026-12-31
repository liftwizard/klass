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

import java.security.Principal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.projection.Projection;
import io.liftwizard.logging.slf4j.mdc.MultiMDCCloseable;

public class KlassResponseMetadata
{
	@Nonnull
	private final Optional<String> criteria;

	@Nonnull
	private final Optional<List<KlassResponseOrderBy>> orderBy;

	@Nonnull
	private final Multiplicity multiplicity;

	@Nonnull
	private final Klass klass;

	@Nonnull
	private final Projection projection;

	@Nonnull
	private final Optional<Instant> transactionTimestamp;

	@Nonnull
	private final Optional<KlassResponsePagination> pagination;

	@Nonnull
	private final Optional<? extends Principal> principal;

	public KlassResponseMetadata(
		@Nonnull Optional<String> criteria,
		@Nonnull Optional<List<KlassResponseOrderBy>> orderBy,
		@Nonnull Multiplicity multiplicity,
		@Nonnull Klass klass,
		@Nonnull Projection projection,
		@Nonnull Optional<Instant> transactionTimestamp,
		@Nonnull Optional<KlassResponsePagination> pagination,
		@Nonnull Optional<? extends Principal> principal
	)
	{
		this.klass = Objects.requireNonNull(klass);
		this.projection = Objects.requireNonNull(projection);
		this.multiplicity = Objects.requireNonNull(multiplicity);
		this.pagination = Objects.requireNonNull(pagination);
		this.transactionTimestamp = Objects.requireNonNull(transactionTimestamp);
		this.principal = Objects.requireNonNull(principal);
		this.criteria = Objects.requireNonNull(criteria);
		this.orderBy = Objects.requireNonNull(orderBy);
	}

	@JsonProperty
	@Nonnull
	public Optional<String> getCriteria()
	{
		return this.criteria;
	}

	@JsonProperty
	@Nonnull
	public Optional<List<KlassResponseOrderBy>> getOrderBy()
	{
		return this.orderBy;
	}

	@JsonProperty
	@Nonnull
	public Multiplicity getMultiplicity()
	{
		return this.multiplicity;
	}

	/**
	 * Returns the class of the data, which is the projection's classifier or a subtype of it.
	 */
	@JsonIgnore
	@Nonnull
	public Klass getKlass()
	{
		return this.klass;
	}

	@JsonProperty
	@Nonnull
	public Projection getProjection()
	{
		return this.projection;
	}

	@JsonProperty
	@JsonInclude(JsonInclude.Include.ALWAYS)
	@Nonnull
	public Optional<Instant> getTransactionTimestamp()
	{
		return this.transactionTimestamp;
	}

	@JsonProperty
	@Nonnull
	public Optional<KlassResponsePagination> getPagination()
	{
		return this.pagination;
	}

	@JsonProperty
	@Nonnull
	public Optional<? extends Principal> getPrincipal()
	{
		return this.principal;
	}

	@Override
	public String toString()
	{
		return String.format(
			"{\"criteria\":%s,\"orderBy\":%s,\"multiplicity\":%s,\"projection\":%s,\"transactionTimestamp\":%s,\"pagination\":%s,\"principal\":%s}",
			this.criteria.orElse(null),
			this.orderBy.orElse(null),
			this.multiplicity.getPrettyName(),
			this.projection,
			this.transactionTimestamp.orElse(null),
			this.pagination.orElse(null),
			this.principal.orElse(null)
		);
	}

	public void withMDC(MultiMDCCloseable mdc)
	{
		mdc.put("klass.response.criteria", this.criteria.orElse(null));
		mdc.put("klass.response.orderBy", this.orderBy.map(Object::toString).orElse(null));
		mdc.put("klass.response.multiplicity", this.multiplicity.getPrettyName());
		mdc.put("klass.response.projection.name", String.valueOf(this.projection));
		mdc.put("klass.response.projection.classifier", this.projection.getClassifier().getFullyQualifiedName());
		mdc.put("klass.response.transactionTimestamp", this.transactionTimestamp.map(Instant::toString).orElse(null));
		mdc.put("klass.response.principal", this.principal.map(Object::toString).orElse(null));
		this.pagination.ifPresent((responsePagination) -> responsePagination.withMDC(mdc));
	}
}
