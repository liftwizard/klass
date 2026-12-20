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

package cool.klass.dropwizard.bundle.graphql;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.Property;
import cool.klass.model.reladomo.tree.ReladomoTreeNode;
import cool.klass.model.reladomo.tree.RootReladomoTreeNode;
import cool.klass.model.reladomo.tree.converter.graphql.ReladomoTreeGraphqlConverter;
import org.eclipse.collections.impl.list.mutable.ListAdapter;

/**
 * Rewrites GraphQL finder and order-by inputs so that each inherited property is nested under the relationship to the superclass that stores it.
 * The GraphQL finder of a class names the properties of the class and of its superclasses alike, and the Reladomo finder of a class has only the properties stored with the class.
 */
final class InheritedPropertyNester
{
	private InheritedPropertyNester()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	static Map<String, Object> nestFinderInput(Klass klass, Map<String, ?> finderInput)
	{
		Map<String, Object> result = new LinkedHashMap<>();
		finderInput.forEach((name, value) -> InheritedPropertyNester.nestProperty(result, klass, name, value));
		return result;
	}

	private static void nestProperty(Map<String, Object> result, Klass klass, String name, Object value)
	{
		switch (name)
		{
			case "AND", "OR" -> result.put(
				name,
				ListAdapter.adapt((List<Map<String, ?>>) value).collectWith(
					(finderInput, eachKlass) -> InheritedPropertyNester.nestFinderInput(eachKlass, finderInput),
					klass
				)
			);
			case "exists", "notExists", "recursiveNotExists" -> result.put(
				name,
				InheritedPropertyNester.nestFinderInput(klass, (Map<String, ?>) value)
			);
			default -> InheritedPropertyNester.nestProperty(result, klass, klass.getPropertyByName(name), value);
		}
	}

	private static void nestProperty(Map<String, Object> result, Klass klass, Property property, Object value)
	{
		if (property instanceof DataTypeProperty dataTypeProperty && dataTypeProperty.isKey())
		{
			result.put(property.getName(), value);
			return;
		}

		ReladomoTreeNode eachNode = new RootReladomoTreeNode("root", klass);
		ReladomoTreeGraphqlConverter.getInheritancePath(eachNode, property.getOwningClassifier());
		Map<String, Object> eachInput = result;
		while (!eachNode.isLeaf())
		{
			eachNode = eachNode.getChildren().getOnly();
			eachInput = (Map<String, Object>) eachInput.computeIfAbsent(eachNode.getName(), (ignored) ->
				new LinkedHashMap<>()
			);
		}
		eachInput.put(property.getName(), InheritedPropertyNester.nestValue(property, value));
	}

	private static Object nestValue(Property property, Object value)
	{
		if (property instanceof AssociationEnd associationEnd)
		{
			return InheritedPropertyNester.nestFinderInput(associationEnd.getType(), (Map<String, ?>) value);
		}
		return value;
	}

	static List<Map<String, ?>> nestOrderBys(Klass klass, List<Map<String, ?>> orderBys)
	{
		return ListAdapter.adapt(orderBys).collectWith(InheritedPropertyNester::nestOrderBy, klass);
	}

	private static Map<String, ?> nestOrderBy(Map<String, ?> orderBy, Klass klass)
	{
		Map<String, Object> result = new LinkedHashMap<>(orderBy);
		result.computeIfPresent("attribute", (key, attribute) ->
			InheritedPropertyNester.nestFinderInput(klass, (Map<String, ?>) attribute)
		);
		return result;
	}
}
