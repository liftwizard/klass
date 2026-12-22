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

package cool.klass.model.converter.compiler.phase;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.meta.grammar.KlassParser.ClassDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.InterfaceDeclarationContext;
import org.eclipse.collections.api.factory.Stacks;
import org.eclipse.collections.api.factory.primitive.ObjectIntMaps;
import org.eclipse.collections.api.map.primitive.MutableObjectIntMap;
import org.eclipse.collections.api.stack.MutableStack;

/**
 * Detects circular inheritance once InheritancePhase has linked every superclass and interface, before any later phase looks up an inherited property.
 * The declarations share one walk of the inheritance graph, Tarjan's strongly connected components algorithm, which visits each classifier and each inheritance edge once.
 */
public class CircularInheritancePhase
	extends AbstractCompilerPhase
{
	// Tarjan's index of each classifier on the stack. A finished classifier keeps its entry, so strongConnect never walks it again, but with Integer.MAX_VALUE in place of its index, which stands for onStack being false.
	private final MutableObjectIntMap<AntlrClassifier> indexes = ObjectIntMaps.mutable.empty();
	private final MutableStack<AntlrClassifier> stack = Stacks.mutable.empty();

	public CircularInheritancePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterInterfaceDeclaration(@Nonnull InterfaceDeclarationContext ctx)
	{
		super.enterInterfaceDeclaration(ctx);
		this.strongConnect(this.compilerState.getDomainModel().getInterfaceByContext(ctx));
	}

	@Override
	public void enterClassDeclaration(@Nonnull ClassDeclarationContext ctx)
	{
		super.enterClassDeclaration(ctx);
		this.strongConnect(this.compilerState.getDomainModel().getClassByContext(ctx));
	}

	/**
	 * Returns the lowlink of this classifier: the smallest index of a classifier still on the stack that this classifier reaches.
	 */
	private int strongConnect(AntlrClassifier classifier)
	{
		if (this.indexes.containsKey(classifier))
		{
			return this.indexes.get(classifier);
		}

		int index = this.indexes.size();
		this.indexes.put(classifier, index);
		this.stack.push(classifier);
		int lowlink = Math.min(
			index,
			classifier.getDeclaredSuperClassifiers().collectInt(this::strongConnect).minIfEmpty(index)
		);
		if (lowlink == index)
		{
			boolean inheritsFromItself =
				this.stack.peek() != classifier || classifier.getDeclaredSuperClassifiers().contains(classifier);
			AntlrClassifier member;
			do
			{
				member = this.stack.pop();
				member.recordCircularInheritance(inheritsFromItself, classifier);
				this.indexes.put(member, Integer.MAX_VALUE);
			}
			while (member != classifier);
		}
		return lowlink;
	}
}
