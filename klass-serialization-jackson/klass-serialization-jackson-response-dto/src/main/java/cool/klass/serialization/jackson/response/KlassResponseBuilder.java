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
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.projection.Projection;

public class KlassResponseBuilder
{
	// Matches a timestamp literal as Reladomo's Operation.toString() prints it: java.sql.Timestamp.toString() in double quotes.
	private static final Pattern TIMESTAMP_LITERAL = Pattern.compile(
		"\"(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{1,9})\""
	);

	// Prints an Instant in UTC in the same format as java.sql.Timestamp.toString(), which trims trailing zeros from the fraction but keeps at least one digit.
	private static final DateTimeFormatter UTC_TIMESTAMP_FORMATTER = new DateTimeFormatterBuilder()
		.appendPattern("uuuu-MM-dd HH:mm:ss")
		.appendFraction(ChronoField.NANO_OF_SECOND, 1, 9, true)
		.toFormatter(Locale.ROOT)
		.withZone(ZoneOffset.UTC);

	@Nullable
	private final Object data;

	@Nonnull
	private final Klass klass;

	@Nonnull
	private final Projection projection;

	@Nonnull
	private final Multiplicity multiplicity;

	@Nonnull
	private final Optional<Instant> transactionTimestamp;

	@Nonnull
	private Optional<KlassResponsePagination> pagination = Optional.empty();

	@Nonnull
	private Optional<? extends Principal> principal = Optional.empty();

	@Nonnull
	private Optional<String> criteria = Optional.empty();

	@Nonnull
	private Optional<List<KlassResponseOrderBy>> orderBy = Optional.empty();

	public KlassResponseBuilder(
		@Nullable Object data,
		@Nonnull Klass klass,
		@Nonnull Projection projection,
		@Nonnull Multiplicity multiplicity
	)
	{
		this(data, klass, projection, multiplicity, Optional.empty());
	}

	public KlassResponseBuilder(
		@Nullable Object data,
		@Nonnull Klass klass,
		@Nonnull Projection projection,
		@Nonnull Multiplicity multiplicity,
		@Nonnull Instant transactionTimestamp
	)
	{
		this(data, klass, projection, multiplicity, Optional.of(transactionTimestamp));
	}

	private KlassResponseBuilder(
		@Nullable Object data,
		@Nonnull Klass klass,
		@Nonnull Projection projection,
		@Nonnull Multiplicity multiplicity,
		@Nonnull Optional<Instant> transactionTimestamp
	)
	{
		this.data = data;
		this.klass = Objects.requireNonNull(klass);
		this.projection = Objects.requireNonNull(projection);
		this.multiplicity = Objects.requireNonNull(multiplicity);
		this.transactionTimestamp = Objects.requireNonNull(transactionTimestamp);
	}

	public KlassResponseBuilder setPagination(int pageSize, int numberOfPages, int pageNumber)
	{
		if (!this.multiplicity.isToMany())
		{
			throw new IllegalStateException();
		}

		if (this.pagination.isPresent())
		{
			throw new IllegalStateException();
		}

		var klassResponsePagination = new KlassResponsePagination(pageSize, numberOfPages, pageNumber);
		this.pagination = Optional.of(klassResponsePagination);
		return this;
	}

	public KlassResponseBuilder setPrincipal(@Nonnull Principal principal)
	{
		if (this.principal.isPresent())
		{
			throw new IllegalStateException();
		}
		this.principal = Optional.of(principal);
		return this;
	}

	public KlassResponseBuilder setCriteria(@Nonnull String criteria)
	{
		this.criteria = Optional.of(KlassResponseBuilder.convertTimestampLiteralsToUtc(criteria));
		return this;
	}

	// Reladomo prints timestamp literals in the JVM's default time zone, so parse each one in that zone and print it in UTC.
	private static String convertTimestampLiteralsToUtc(@Nonnull String criteria)
	{
		Matcher matcher = KlassResponseBuilder.TIMESTAMP_LITERAL.matcher(criteria);
		return matcher.replaceAll((matchResult) ->
		{
			Instant instant = Timestamp.valueOf(matchResult.group(1)).toInstant();
			String utcTimestamp = KlassResponseBuilder.UTC_TIMESTAMP_FORMATTER.format(instant);
			return Matcher.quoteReplacement("\"" + utcTimestamp + "\"");
		});
	}

	public KlassResponseBuilder setOrderBy(@Nonnull List<KlassResponseOrderBy> orderBy)
	{
		this.orderBy = Optional.of(orderBy);
		return this;
	}

	public KlassResponse build()
	{
		var metadata = new KlassResponseMetadata(
			this.criteria,
			this.orderBy,
			this.multiplicity,
			this.klass,
			this.projection,
			this.transactionTimestamp,
			this.pagination,
			this.principal
		);
		return new KlassResponse(metadata, this.data);
	}

	@Override
	public String toString()
	{
		return (
			"KlassResponseBuilder{" +
			"projection=" +
			this.projection +
			", multiplicity=" +
			this.multiplicity +
			", transactionTimestamp=" +
			this.transactionTimestamp +
			", pagination=" +
			this.pagination +
			", principal=" +
			this.principal +
			", criteria=" +
			this.criteria +
			", orderBy=" +
			this.orderBy +
			"}"
		);
	}
}
