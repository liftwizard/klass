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

package cool.klass.reladomo.test.extension;

import java.lang.reflect.Method;

import com.gs.fw.common.mithra.MithraManagerProvider;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;

import static org.assertj.core.api.Assertions.assertThat;

public class ReladomoDatabaseCountExtension
	implements InvocationInterceptor
{
	@Override
	public void interceptTestMethod(
		Invocation<Void> invocation,
		ReflectiveInvocationContext<Method> invocationContext,
		ExtensionContext extensionContext
	)
		throws Throwable
	{
		int expectedCount = extensionContext.getRequiredTestMethod().getAnnotation(ReladomoDatabaseCount.class).value();
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedCount, invocation::proceed);
	}

	public static <ThrowableType extends Throwable> void assertDatabaseCount(
		int expectedCount,
		ThrowingRunnable<ThrowableType> runnable
	)
		throws ThrowableType
	{
		MithraManagerProvider.getMithraManager().clearAllQueryCaches();
		int countBefore = MithraManagerProvider.getMithraManager().getDatabaseRetrieveCount();
		runnable.run();
		int countAfter = MithraManagerProvider.getMithraManager().getDatabaseRetrieveCount();
		assertThat(countAfter - countBefore)
			.as("Reladomo database retrieve count")
			.isEqualTo(expectedCount);
	}

	@FunctionalInterface
	public interface ThrowingRunnable<ThrowableType extends Throwable>
	{
		void run()
			throws ThrowableType;
	}
}
