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

package cool.klass.model.converter.compiler.state.store;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrType;

public class StoredColumn
{
	@Nonnull
	private final StoredTable table;

	@Nonnull
	private final String name;

	@Nonnull
	private final AntlrType type;

	private final boolean isOptional;
	private boolean isTemporalTo;

	@Nonnull
	private final Optional<AntlrColumn> declaration;

	@Nonnull
	private final Optional<Integer> maxLength;

	private boolean isKey;
	private boolean isMapped;

	public StoredColumn(
		@Nonnull StoredTable table,
		@Nonnull String name,
		@Nonnull AntlrType type,
		boolean isOptional,
		boolean isKey,
		boolean isTemporalTo,
		@Nonnull Optional<AntlrColumn> declaration,
		@Nonnull Optional<Integer> maxLength
	)
	{
		this.table = Objects.requireNonNull(table);
		this.name = Objects.requireNonNull(name);
		this.type = Objects.requireNonNull(type);
		this.isOptional = isOptional;
		this.isKey = isKey;
		this.isTemporalTo = isTemporalTo;
		this.declaration = Objects.requireNonNull(declaration);
		this.maxLength = Objects.requireNonNull(maxLength);
	}

	@Nonnull
	public static StoredColumn declared(@Nonnull StoredTable table, @Nonnull AntlrColumn declaration)
	{
		return new StoredColumn(
			table,
			declaration.getName(),
			declaration.getType(),
			declaration.getOptionalMarker().isPresent(),
			declaration.isKey(),
			false,
			Optional.of(declaration),
			declaration.getMaxLength()
		);
	}

	@Nonnull
	public StoredTable getTable()
	{
		return this.table;
	}

	@Nonnull
	public String getName()
	{
		return this.name;
	}

	@Nonnull
	public AntlrType getType()
	{
		return this.type;
	}

	public boolean isOptional()
	{
		return this.isOptional;
	}

	public boolean isTemporalTo()
	{
		return this.isTemporalTo;
	}

	public void setTemporalTo(boolean isTemporalTo)
	{
		this.isTemporalTo = isTemporalTo;
	}

	@Nonnull
	public Optional<AntlrColumn> getDeclaration()
	{
		return this.declaration;
	}

	public boolean isDeclared()
	{
		return this.declaration.isPresent();
	}

	@Nonnull
	public Optional<Integer> getMaxLength()
	{
		return this.maxLength;
	}

	public boolean isKey()
	{
		return this.isKey;
	}

	public void setKey(boolean isKey)
	{
		this.isKey = isKey;
	}

	public boolean isMapped()
	{
		return this.isMapped;
	}

	public void setMapped()
	{
		this.isMapped = true;
	}

	@Override
	public String toString()
	{
		return this.table.getName() + "." + this.name;
	}
}
