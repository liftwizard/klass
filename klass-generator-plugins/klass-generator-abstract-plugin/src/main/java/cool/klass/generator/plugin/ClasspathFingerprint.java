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

package cool.klass.generator.plugin;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.stream.Stream;

/**
 * Digests the files on a classpath, so that generated output can be tied to the code that generated it.
 * A classpath element is either a jar or a directory of classes, which is what a module in the same reactor resolves to before it is packaged.
 * A jar contributes its bytes, and a directory contributes the relative path and bytes of each of its files.
 */
final class ClasspathFingerprint
{
	private ClasspathFingerprint()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	static void update(MessageDigest digest, Iterable<File> classpathElements)
		throws IOException
	{
		for (File classpathElement : classpathElements)
		{
			if (classpathElement.isDirectory())
			{
				ClasspathFingerprint.updateWithDirectory(digest, classpathElement.toPath());
			}
			else
			{
				digest.update(Files.readAllBytes(classpathElement.toPath()));
			}
		}
	}

	private static void updateWithDirectory(MessageDigest digest, Path directory)
		throws IOException
	{
		try (Stream<Path> paths = Files.walk(directory))
		{
			for (Path path : (Iterable<Path>) paths.filter(Files::isRegularFile).sorted()::iterator)
			{
				digest.update(directory.relativize(path).toString().getBytes(StandardCharsets.UTF_8));
				digest.update(Files.readAllBytes(path));
			}
		}
	}
}
