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

package cool.klass.model.converter.compiler.annotation.projection;

import cool.klass.model.converter.compiler.annotation.AbstractKlassCompilerErrorTestCase;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectionParameterizedPropertyErrorTest
	extends AbstractKlassCompilerErrorTestCase
{
	@Test
	@Override
	public void smokeTest()
	{
		assertThatThrownBy(super::smokeTest)
			.isInstanceOf(RuntimeException.class)
			.hasMessage(
				"Exception in compiler during phase: ProjectionPhase for compilation unit: ProjectionParameterizedPropertyErrorTest.klass"
			)
			.hasRootCauseInstanceOf(UnsupportedOperationException.class);
	}
}
