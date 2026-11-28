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

package cool.klass.reladomo.persistent.writer;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import javax.annotation.Nonnull;

/**
 * Computes the digest named by {@code objectStorage(this.digest, "algorithm")} from the content it stores.
 */
public final class DigestUtil
{
	private DigestUtil()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	/**
	 * {@return the digest of the UTF-8 bytes of {@code input} with the named algorithm, as lowercase hex}
	 */
	@Nonnull
	public static String digestHex(@Nonnull String algorithm, @Nonnull String input)
	{
		byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
		byte[] digest = switch (algorithm)
		{
			case "sha256" -> DigestUtil.sha256(bytes);
			default -> throw new AssertionError("The compiler rejects unknown digest algorithm: " + algorithm);
		};
		return HexFormat.of().formatHex(digest);
	}

	@Nonnull
	private static byte[] sha256(@Nonnull byte[] bytes)
	{
		try
		{
			return MessageDigest.getInstance("SHA-256").digest(bytes);
		}
		catch (NoSuchAlgorithmException e)
		{
			throw new AssertionError("Every Java platform supports SHA-256", e);
		}
	}
}
