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

package cool.klass.model.reladomo.tree.converter.graphql;

import java.util.List;
import java.util.Objects;

import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.reladomo.tree.DataTypePropertyReladomoTreeNode;
import cool.klass.model.reladomo.tree.ReferencePropertyReladomoTreeNode;
import cool.klass.model.reladomo.tree.ReladomoTreeConverter;
import cool.klass.model.reladomo.tree.ReladomoTreeNode;
import cool.klass.model.reladomo.tree.RootReladomoTreeNode;
import graphql.schema.DataFetchingFieldSelectionSet;
import graphql.schema.SelectedField;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public final class ReladomoTreeGraphqlConverter
{
	private final DomainModel domainModel;

	public ReladomoTreeGraphqlConverter(DomainModel domainModel)
	{
		this.domainModel = Objects.requireNonNull(domainModel);
	}

	public RootReladomoTreeNode convert(Klass klass, DataFetchingFieldSelectionSet selectionSet)
	{
		var result = new RootReladomoTreeNode("root", klass);

		for (SelectedField selectedField : selectionSet.getImmediateFields())
		{
			this.convertSelectedField(selectedField, result);
		}
		ReladomoTreeGraphqlConverter.addSubClassNodes(result);

		return result;
	}

	private static void addSubClassNodes(ReladomoTreeNode treeNode)
	{
		for (Klass subClass : ((Klass) treeNode.getType()).getSubClassChain())
		{
			ReladomoTreeConverter.getInheritancePath(treeNode, subClass);
		}
	}

	private void convertSelectedField(SelectedField selectedField, ReladomoTreeNode parentTreeNode)
	{
		String name = selectedField.getName();
		List<String> objectTypeNames = selectedField.getObjectTypeNames();

		List<SelectedField> childrenFields = selectedField.getSelectionSet().getImmediateFields();

		Klass commonClass = this.findCommonSuperClass(objectTypeNames);

		ReladomoTreeNode inheritancePath = ReladomoTreeConverter.getInheritancePath(parentTreeNode, commonClass);
		ReladomoTreeNode eachParentTreeNode = inheritancePath;
		var eachClass = (Klass) eachParentTreeNode.getType();

		if (childrenFields.isEmpty())
		{
			if (name.equals("__typename") || name.equals("_klassTypeName"))
			{
				return;
			}
			DataTypeProperty dataTypeProperty = eachClass.getDataTypePropertyByName(name);
			eachParentTreeNode = ReladomoTreeConverter.getInheritancePath(
				eachParentTreeNode,
				dataTypeProperty.getOwningClassifier()
			);

			var dataTypePropertyReladomoTreeNode = new DataTypePropertyReladomoTreeNode(name, dataTypeProperty);
			eachParentTreeNode.computeChild(name, dataTypePropertyReladomoTreeNode);
			return;
		}

		AssociationEnd associationEnd = eachClass.getAssociationEndByName(name);
		eachParentTreeNode = ReladomoTreeConverter.getInheritancePath(
			eachParentTreeNode,
			associationEnd.getOwningClassifier()
		);

		var associationEndReladomoTreeNode = new ReferencePropertyReladomoTreeNode(name, associationEnd);

		ReladomoTreeNode reladomoTreeNode = eachParentTreeNode.computeChild(name, associationEndReladomoTreeNode);

		for (SelectedField childSelectedField : childrenFields)
		{
			this.convertSelectedField(childSelectedField, reladomoTreeNode);
		}
		ReladomoTreeGraphqlConverter.addSubClassNodes(reladomoTreeNode);
	}

	private Klass findCommonSuperClass(List<String> objectTypeNames)
	{
		ImmutableList<Klass> classes = Lists.immutable
			.withAll(objectTypeNames)
			.collect(this.domainModel::getClassByName);

		if (classes.size() == 1)
		{
			return classes.getOnly();
		}

		MutableBag<Klass> classCounts = classes.flatCollect(Klass::getSuperClassChainWithThis).toBag();

		Klass result = classes
			.getFirst()
			.getSuperClassChainWithThis()
			.detect((each) -> classCounts.occurrencesOf(each) == classes.size());
		return Objects.requireNonNull(result);
	}
}
