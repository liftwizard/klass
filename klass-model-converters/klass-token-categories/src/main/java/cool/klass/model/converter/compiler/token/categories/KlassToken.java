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

package cool.klass.model.converter.compiler.token.categories;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonToken;
import org.antlr.v4.runtime.TokenSource;
import org.antlr.v4.runtime.misc.Pair;

public final class KlassToken
	extends CommonToken
{
	@Nullable
	private TokenCategory tokenCategory;

	public KlassToken(
		@Nonnull Pair<TokenSource, CharStream> source,
		int type,
		int channel,
		int start,
		int stop,
		@Nullable TokenCategory tokenCategory
	)
	{
		super(source, type, channel, start, stop);
		this.tokenCategory = tokenCategory;
	}

	@Nonnull
	public Optional<TokenCategory> getTokenCategory()
	{
		return Optional.ofNullable(this.tokenCategory);
	}

	public void setTokenCategory(@Nonnull TokenCategory tokenCategory)
	{
		if (this.tokenCategory != null)
		{
			throw new AssertionError(this);
		}
		this.tokenCategory = Objects.requireNonNull(tokenCategory);
	}
}
