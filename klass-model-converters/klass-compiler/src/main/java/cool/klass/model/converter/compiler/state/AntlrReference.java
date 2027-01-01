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

package cool.klass.model.converter.compiler.state;

import javax.annotation.Nonnull;

public interface AntlrReference<T extends IAntlrElement>
	extends IAntlrElement
{
	@Nonnull
	T getReferencedDeclaration();

	default boolean isForwardReference()
	{
		return this.isDeclaredBefore(this, this.getReferencedDeclaration());
	}

	default boolean refersToEarlierDeclarationThan(@Nonnull AntlrReference<?> other)
	{
		return this.isDeclaredBefore(this.getReferencedDeclaration(), other.getReferencedDeclaration());
	}

	private boolean isDeclaredBefore(IAntlrElement earlier, IAntlrElement later)
	{
		return (
			earlier.getCompilationUnit().isPresent() &&
			earlier.getCompilationUnit().equals(later.getCompilationUnit()) &&
			earlier.getElementContext().getStart().getStartIndex() <
				later.getElementContext().getStart().getStartIndex()
		);
	}
}
