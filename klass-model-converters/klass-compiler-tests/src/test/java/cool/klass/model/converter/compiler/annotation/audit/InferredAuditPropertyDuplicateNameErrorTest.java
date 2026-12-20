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

package cool.klass.model.converter.compiler.annotation.audit;

import cool.klass.model.converter.compiler.annotation.AbstractKlassCompilerErrorTestCase;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InferredAuditPropertyDuplicateNameErrorTest
	extends AbstractKlassCompilerErrorTestCase
{
	// TODO: Report the duplicate of an audit property inferred in a class whose temporal properties are inferred too.
	@Override
	@Test
	public void smokeTest()
	{
		AssertionError assertionError = assertThrows(AssertionError.class, () -> this.assertCompilationSucceeds(false));
		assertThat(assertionError.getMessage()).isEqualTo(
			"Expected Audit modifier macro to be grafted into InferredAuditPropertyDuplicateNameErrorTest.klass"
		);
	}
}
