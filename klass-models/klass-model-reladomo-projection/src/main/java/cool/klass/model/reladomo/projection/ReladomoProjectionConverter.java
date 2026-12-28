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

package cool.klass.model.reladomo.projection;

import java.util.LinkedHashMap;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.Interface;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.projection.Projection;
import cool.klass.model.meta.domain.api.projection.ProjectionChild;
import cool.klass.model.meta.domain.api.projection.ProjectionDataTypeProperty;
import cool.klass.model.meta.domain.api.projection.ProjectionParent;
import cool.klass.model.meta.domain.api.projection.ProjectionProjectionReference;
import cool.klass.model.meta.domain.api.projection.ProjectionReferenceProperty;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.Property;
import cool.klass.model.meta.domain.projection.write.WriteProjectionAssociationEndAdapter;
import cool.klass.model.meta.domain.projection.write.WriteProjectionKlassAdapter;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.factory.Stacks;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.set.ImmutableSet;
import org.eclipse.collections.api.stack.MutableStack;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

public final class ReladomoProjectionConverter
{
	public static final Converter<String, String> UPPER_TO_LOWER_CAMEL = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.LOWER_CAMEL
	);

	public static final int DEFAULT_MAX_DEPTH = 10;

	private final MutableOrderedMap<Projection, RootReladomoNode> rootNodesByProjection = OrderedMapAdapter.adapt(
		new LinkedHashMap<>()
	);

	private final MutableOrderedMap<
		ProjectionProjectionReference,
		ProjectionElementReladomoNode
	> projectionHoldersByProjectionReference = OrderedMapAdapter.adapt(new LinkedHashMap<>());

	private final int maxDepth;
	private final boolean typeNames;

	public ReladomoProjectionConverter()
	{
		this(DEFAULT_MAX_DEPTH);
	}

	public ReladomoProjectionConverter(int maxDepth)
	{
		this(maxDepth, false);
	}

	private ReladomoProjectionConverter(int maxDepth, boolean typeNames)
	{
		this.maxDepth = maxDepth;
		this.typeNames = typeNames;
	}

	public static ReladomoProjectionConverter withTypeNames()
	{
		return new ReladomoProjectionConverter(DEFAULT_MAX_DEPTH, true);
	}

	@Nonnull
	public RootReladomoNode getRootReladomoNode(Classifier classifier, Projection projection)
	{
		var projectionReladomoNode = new RootReladomoNode("root", classifier, projection);
		this.projectionChildrenToReladomoTree(projectionReladomoNode, projection, 0);
		Classifier projectionClassifier = projection.getClassifier();
		boolean isOnSuperClass =
			projectionClassifier instanceof Klass && classifier.isStrictSubTypeOf(projectionClassifier);
		this.addTypeNameSubClassNodes(
			isOnSuperClass ? getInheritancePath(projectionReladomoNode, projectionClassifier) : projectionReladomoNode,
			classifier
		);
		this.rootNodesByProjection.put(projection, projectionReladomoNode);

		this.projectionHoldersByProjectionReference
			.toImmutable()
			.forEachKeyValue((eachProjectionReference, eachProjectionReferenceNode) ->
			{
				RootReladomoNode rootReladomoNode = this.rootNodesByProjection.getIfAbsent(
					eachProjectionReference.getProjection(),
					() ->
						this.getRootReladomoNode(
							eachProjectionReference.getClassifier(),
							eachProjectionReference.getProjection()
						)
				);

				eachProjectionReferenceNode.setProjection(rootReladomoNode);
				this.projectionHoldersByProjectionReference.remove(eachProjectionReference);
			});

		return projectionReladomoNode;
	}

	@Nonnull
	public static RootReladomoNode getOwnedHierarchyRootReladomoNode(Klass klass)
	{
		Projection projection = new WriteProjectionKlassAdapter(klass);
		var rootReladomoNode = new RootReladomoNode("root", klass, projection);
		addOwnedHierarchy(rootReladomoNode, projection, Sets.immutable.empty());
		return rootReladomoNode;
	}

	private static void addOwnedHierarchy(
		ProjectionElementReladomoNode reladomoNode,
		ProjectionParent projectionParent,
		ImmutableSet<Klass> rootClassesAbove
	)
	{
		Klass rootClass = ((Klass) reladomoNode.getType()).getSuperClassChainWithThis().getLast();
		if (rootClassesAbove.contains(rootClass))
		{
			return;
		}
		ProjectionElementReladomoNode rootNode = getInheritancePath(reladomoNode, rootClass);
		addOwnedAssociationEnds(rootNode, rootClass, projectionParent, rootClassesAbove.newWith(rootClass));
	}

	private static void addOwnedAssociationEnds(
		ProjectionElementReladomoNode reladomoNode,
		Klass klass,
		ProjectionParent projectionParent,
		ImmutableSet<Klass> rootClassesAbove
	)
	{
		for (AssociationEnd associationEnd : klass.getDeclaredAssociationEnds().select(AssociationEnd::isOwned))
		{
			var projectionChild = new WriteProjectionAssociationEndAdapter(projectionParent, associationEnd);
			ProjectionElementReladomoNode childNode = reladomoNode.computeChild(
				associationEnd.getName(),
				new ProjectionReferencePropertyReladomoNode(associationEnd.getName(), projectionChild)
			);
			addOwnedHierarchy(childNode, projectionChild, rootClassesAbove);
		}

		for (Klass subClass : klass.getSubClasses())
		{
			ProjectionElementReladomoNode subClassNode = getInheritancePath(reladomoNode, subClass);
			addOwnedAssociationEnds(subClassNode, subClass, projectionParent, rootClassesAbove);
		}
	}

	private void projectionChildrenToReladomoTree(
		ProjectionElementReladomoNode reladomoNode,
		ProjectionParent projectionParent,
		int depth
	)
	{
		if (depth >= this.maxDepth)
		{
			return;
		}
		for (ProjectionChild projectionChild : projectionParent.getChildren())
		{
			this.projectionElementToReladomoTree(reladomoNode, projectionChild, depth);
		}
	}

	private void projectionElementToReladomoTree(
		ProjectionElementReladomoNode projectionReladomoNode,
		ProjectionChild projectionChild,
		int depth
	)
	{
		Property property = projectionChild.getProperty();
		String name = property.getName();
		Classifier owningClassifier = property.getOwningClassifier();

		if (
			owningClassifier instanceof Interface owningInterface &&
			projectionReladomoNode.getType() instanceof Klass klass &&
			!klass.isSubTypeOf(owningInterface)
		)
		{
			for (Klass subClass : getTopmostClassesImplementing(klass, owningInterface))
			{
				ProjectionElementReladomoNode subClassNode = getInheritancePath(projectionReladomoNode, subClass);
				this.projectionElementToReladomoTree(subClassNode, projectionChild, depth);
			}
			return;
		}

		ProjectionElementReladomoNode reladomoNode = projectionReladomoNode;
		reladomoNode = getInheritancePath(reladomoNode, owningClassifier);
		if (reladomoNode == null)
		{
			return;
		}

		if (projectionChild instanceof ProjectionProjectionReference projectionProjectionReference)
		{
			var childNode = new ProjectionProjectionReferenceReladomoNode(name, projectionProjectionReference);
			reladomoNode = reladomoNode.computeChild(name, childNode);
			reladomoNode = getInheritancePath(
				reladomoNode,
				projectionProjectionReference.getProjection().getClassifier()
			);
			this.projectionHoldersByProjectionReference.put(projectionProjectionReference, reladomoNode);
		}
		else if (projectionChild instanceof ProjectionReferenceProperty projectionReferenceProperty)
		{
			var childNode = new ProjectionReferencePropertyReladomoNode(name, projectionReferenceProperty);
			reladomoNode = reladomoNode.computeChild(name, childNode);
			this.projectionChildrenToReladomoTree(reladomoNode, projectionReferenceProperty, depth + 1);
			if (projectionReferenceProperty.getProperty().isOwned())
			{
				this.addTypeNameSubClassNodes(reladomoNode, (Classifier) reladomoNode.getType());
			}
		}
		else if (projectionChild instanceof ProjectionDataTypeProperty projectionDataTypeProperty)
		{
			var childNode = new ProjectionDataTypePropertyReladomoNode(name, projectionDataTypeProperty);
			reladomoNode = reladomoNode.computeChild(name, childNode);
		}
		else
		{
			throw new AssertionError(
				"Expected ProjectionProjectionReference or ProjectionReferenceProperty but got " +
					projectionChild.getClass().getCanonicalName()
			);
		}
	}

	private static ImmutableList<Klass> getTopmostClassesImplementing(
		@Nonnull Klass klass,
		@Nonnull Interface anInterface
	)
	{
		if (klass.isSubTypeOf(anInterface))
		{
			return Lists.immutable.with(klass);
		}
		return klass
			.getSubClasses()
			.flatCollectWith(ReladomoProjectionConverter::getTopmostClassesImplementing, anInterface);
	}

	private void addTypeNameSubClassNodes(ProjectionElementReladomoNode reladomoNode, Classifier lineClassifier)
	{
		if (
			this.typeNames &&
			reladomoNode.getType() instanceof Klass klass &&
			klass.isAbstract() &&
			lineClassifier instanceof Klass lineClass
		)
		{
			ReladomoProjectionConverter.addSubClassNodes(reladomoNode, klass, lineClass);
		}
	}

	private static void addSubClassNodes(ProjectionElementReladomoNode reladomoNode, Klass klass, Klass lineClass)
	{
		for (Klass subClass : klass.getSubClassesInLineWith(lineClass))
		{
			ProjectionElementReladomoNode subClassNode = ReladomoProjectionConverter.getInheritancePath(
				reladomoNode,
				subClass
			);
			ReladomoProjectionConverter.addSubClassNodes(subClassNode, subClass, lineClass);
		}
	}

	public static ProjectionElementReladomoNode getInheritancePath(
		ProjectionElementReladomoNode reladomoNode,
		Classifier end
	)
	{
		ProjectionElementReladomoNode eachReladomoNode = reladomoNode;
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
				var nextReladomoNode = new SuperClassReladomoNode(name, eachKlass, superClass);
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
				var nextReladomoNode = new SubClassReladomoNode(name, eachClassifier2, eachSubClass);
				eachReladomoNode = eachReladomoNode.computeChild(name, nextReladomoNode);
				eachClassifier2 = eachSubClass;
			}

			return eachReladomoNode;
		}

		if (start == end)
		{
			return eachReladomoNode;
		}

		return null;
	}
}
