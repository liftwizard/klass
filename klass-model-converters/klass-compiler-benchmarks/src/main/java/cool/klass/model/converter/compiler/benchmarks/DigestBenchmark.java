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

package cool.klass.model.converter.compiler.benchmarks;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.concurrent.TimeUnit;

import cool.klass.reladomo.persistent.writer.DigestUtil;
import net.openhft.hashing.LongTupleHashFunction;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * Compares the objectStorage sha256 digest with a non-cryptographic xxh3-128 baseline that objectStorage does not offer, over content from a short string to a large blueprint.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 1)
@Fork(3)
public class DigestBenchmark
{
	private static final String XXH3_128 = "xxh3-128";

	@Param({ "sha256", "xxh3-128" })
	public String algorithm;

	@Param({ "64", "4096", "1048576" })
	public int length;

	private String content;

	@Setup
	public void setUp()
	{
		// Printable ASCII, so UTF-8 encoding is one byte per character
		var builder = new StringBuilder(this.length);
		for (var i = 0; i < this.length; i++)
		{
			builder.append((char) ('!' + (i % 94)));
		}
		this.content = builder.toString();
	}

	@Benchmark
	public String digestHex()
	{
		return XXH3_128.equals(this.algorithm) ?
			DigestBenchmark.xxh3Hex(this.content) :
			DigestUtil.digestHex(this.algorithm, this.content);
	}

	// Encodes and formats like DigestUtil, so only the hash differs
	private static String xxh3Hex(String input)
	{
		long[] hash = LongTupleHashFunction.xx128().hashBytes(input.getBytes(StandardCharsets.UTF_8));
		return HexFormat.of().toHexDigits(hash[0]) + HexFormat.of().toHexDigits(hash[1]);
	}
}
