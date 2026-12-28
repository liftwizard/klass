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

package cool.klass.model.reladomo.tree;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.factory.Stacks;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.stack.MutableStack;

public final class ReladomoTreeConverter
{
	public static final Converter<String, String> UPPER_TO_LOWER_CAMEL = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.LOWER_CAMEL
	);

	private ReladomoTreeConverter()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	public static RootReladomoTreeNode getOwnedHierarchy(Klass klass)
	{
		var result = new RootReladomoTreeNode("root", klass);
		addOwnedHierarchy(result, Maps.immutable.empty());
		return result;
	}

	private static void addOwnedHierarchy(ReladomoTreeNode node, ImmutableMap<Klass, ReladomoTreeNode> nodesAbove)
	{
		var klass = (Klass) node.getType();
		Klass rootClass = klass.getSuperClassChainWithThis().getLast();
		addOwnedAssociationEnds(
			getInheritancePath(node, rootClass),
			rootClass,
			nodesAbove.newWithKeyValue(klass, node)
		);
	}

	private static void addOwnedAssociationEnds(
		ReladomoTreeNode node,
		Klass klass,
		ImmutableMap<Klass, ReladomoTreeNode> nodesAbove
	)
	{
		for (AssociationEnd associationEnd : klass.getDeclaredAssociationEnds().select(AssociationEnd::isOwned))
		{
			String name = associationEnd.getName();
			ReladomoTreeNode nodeAbove = nodesAbove.get(associationEnd.getType());
			if (nodeAbove == null)
			{
				var childNode = new ReferencePropertyReladomoTreeNode(name, associationEnd);
				addOwnedHierarchy(node.computeChild(name, childNode), nodesAbove);
			}
			else
			{
				node.computeChild(name, new ReferenceReladomoTreeNode(name, nodeAbove, associationEnd));
			}
		}

		for (Klass subClass : klass.getSubClasses())
		{
			addOwnedAssociationEnds(getInheritancePath(node, subClass), subClass, nodesAbove);
		}
	}

	public static ReladomoTreeNode getInheritancePath(ReladomoTreeNode reladomoNode, Classifier end)
	{
		ReladomoTreeNode eachReladomoNode = reladomoNode;
		var start = (Classifier) reladomoNode.getType();

		if (start.isStrictSubTypeOf(end))
		{
			var eachKlass = (Klass) start;
			while (eachKlass != end)
			{
				Klass superClass = eachKlass.getSuperClass().orElse(null);
				if (superClass == null || !superClass.isSubTypeOf(end))
				{
					return eachReladomoNode;
				}
				String name = UPPER_TO_LOWER_CAMEL.convert(superClass.getName()) + "SuperClass";
				var nextReladomoNode = new SuperClassReladomoTreeNode(name, eachKlass, superClass);
				eachReladomoNode = eachReladomoNode.computeChild(name, nextReladomoNode);
				eachKlass = superClass;
			}
			return eachReladomoNode;
		}

		if (start.isStrictSuperTypeOf(end))
		{
			MutableStack<Klass> stack = Stacks.mutable.empty();
			var eachClassifier = (Klass) end;
			while (eachClassifier != start)
			{
				Klass superClass = eachClassifier.getSuperClass().get();
				stack.push(eachClassifier);
				eachClassifier = superClass;
			}

			var eachClassifier2 = (Klass) start;
			while (stack.notEmpty())
			{
				Klass eachSubClass = stack.pop();
				String name = UPPER_TO_LOWER_CAMEL.convert(eachSubClass.getName()) + "SubClass";
				var nextReladomoNode = new SubClassReladomoTreeNode(name, eachClassifier2, eachSubClass);
				eachReladomoNode = eachReladomoNode.computeChild(name, nextReladomoNode);
				eachClassifier2 = eachSubClass;
			}

			return eachReladomoNode;
		}

		return start == end ? eachReladomoNode : null;
	}
}
