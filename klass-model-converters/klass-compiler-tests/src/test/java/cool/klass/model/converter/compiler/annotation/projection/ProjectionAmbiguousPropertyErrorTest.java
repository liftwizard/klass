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

import java.util.Optional;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.KlassCompiler;
import io.liftwizard.junit.extension.match.FileSlurper;
import org.eclipse.collections.api.factory.Lists;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectionAmbiguousPropertyErrorTest
{
	@Test
	void nestedMember()
	{
		assertThatThrownBy(() -> this.compile("nestedMember"))
			.isInstanceOf(UnsupportedOperationException.class)
			.hasMessage(".getTypeName() not implemented yet");
	}

	@Test
	void projectionReference()
	{
		assertThatThrownBy(() -> this.compile("projectionReference"))
			.isInstanceOf(UnsupportedOperationException.class)
			.hasMessage(".getTypeName() not implemented yet");
	}

	@Test
	void leafMember()
	{
		assertThatThrownBy(() -> this.compile("leafMember")).isInstanceOf(NullPointerException.class);
	}

	private void compile(String testName)
	{
		String className = this.getClass().getSimpleName();
		var compilationUnits = Lists.immutable
			.with(className + ".klass", className + "." + testName + ".klass")
			.collectWithIndex((sourceName, index) ->
				CompilationUnit.createFromText(
					index,
					Optional.empty(),
					sourceName,
					FileSlurper.slurp(sourceName, this.getClass())
				)
			);
		new KlassCompiler(compilationUnits).compile();
	}
}
