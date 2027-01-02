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

package cool.klass.model.converter.compiler;

import java.util.Objects;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassReferenceOwner;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrCompilationUnit;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrInterface;
import cool.klass.model.converter.compiler.state.AntlrRelationship;
import cool.klass.model.converter.compiler.state.AntlrTopLevelElement;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteriaOwner;
import cool.klass.model.converter.compiler.state.order.AntlrOrderBy;
import cool.klass.model.converter.compiler.state.order.AntlrOrderByMemberReferencePath;
import cool.klass.model.converter.compiler.state.order.AntlrOrderByOwner;
import cool.klass.model.converter.compiler.state.parameter.AntlrParameterOwner;
import cool.klass.model.converter.compiler.state.projection.AntlrProjection;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionParent;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionProjectionReference;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionReferenceOwner;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEndSignature;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrDisplay;
import cool.klass.model.converter.compiler.state.property.AntlrEnumerationProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.AntlrObjectStorage;
import cool.klass.model.converter.compiler.state.property.AntlrParameterizedProperty;
import cool.klass.model.converter.compiler.state.property.AntlrPrimitiveProperty;
import cool.klass.model.converter.compiler.state.property.AntlrReferenceProperty;
import cool.klass.model.converter.compiler.state.service.AntlrService;
import cool.klass.model.converter.compiler.state.service.AntlrServiceGroup;
import cool.klass.model.converter.compiler.state.service.url.AntlrUrl;
import cool.klass.model.meta.grammar.KlassBaseListener;
import cool.klass.model.meta.grammar.KlassListener;
import cool.klass.model.meta.grammar.KlassParser.AssociationDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndSignatureContext;
import cool.klass.model.meta.grammar.KlassParser.ClassDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ClassMemberContext;
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ClassifierModifierContext;
import cool.klass.model.meta.grammar.KlassParser.CompilationUnitContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaEdgePointContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.DisplayModifierContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.ExtendsDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.InterfaceDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.InterfaceMemberContext;
import cool.klass.model.meta.grammar.KlassParser.ObjectStorageModifierContext;
import cool.klass.model.meta.grammar.KlassParser.OrderByDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.OrderByMemberReferencePathContext;
import cool.klass.model.meta.grammar.KlassParser.PackageDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.PackageNameContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterizedPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.PrimitivePropertyContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionParameterizedPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionProjectionReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionReferencePropertyContext;
import cool.klass.model.meta.grammar.KlassParser.RelationshipContext;
import cool.klass.model.meta.grammar.KlassParser.ServiceCriteriaDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ServiceDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ServiceGroupDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ServiceProjectionDispatchContext;
import cool.klass.model.meta.grammar.KlassParser.TopLevelDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.UrlDeclarationContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Stacks;
import org.eclipse.collections.api.stack.MutableStack;

public class CompilerWalkState
{
	private final AntlrDomainModel domainModel;

	@Nullable
	private AntlrCompilationUnit compilationUnit;

	@Nullable
	private PackageNameContext packageNameContext;

	@Nullable
	private String packageName;

	@Nullable
	private AntlrTopLevelElement topLevelDeclaration;

	@Nullable
	private AntlrClassifier classifier;

	@Nullable
	private AntlrInterface iface;

	@Nullable
	private AntlrClass klass;

	@Nullable
	private AntlrEnumeration enumeration;

	@Nullable
	private AntlrAssociation association;

	@Nullable
	private AntlrReferenceProperty<?> referenceProperty;

	@Nullable
	private AntlrAssociationEnd associationEnd;

	@Nullable
	private AntlrAssociationEndSignature associationEndSignature;

	@Nullable
	private AntlrDisplay display;

	@Nullable
	private AntlrProjection projection;

	private final MutableStack<AntlrProjectionParent> projectionParents = Stacks.mutable.empty();

	@Nullable
	private AntlrServiceGroup serviceGroup;

	@Nullable
	private AntlrUrl url;

	@Nullable
	private AntlrService service;

	private int numClassifierMembers;

	@Nullable
	private AntlrDataTypeProperty<?> dataTypeProperty;

	@Nullable
	private AntlrPrimitiveProperty primitiveProperty;

	@Nullable
	private AntlrEnumerationProperty enumerationProperty;

	@Nullable
	private AntlrObjectStorage objectStorage;

	@Nullable
	private AntlrParameterizedProperty parameterizedProperty;

	@Nullable
	private AntlrModifier classifierModifier;

	@Nullable
	private AntlrOrderBy orderBy;

	@Nullable
	private AntlrOrderByMemberReferencePath orderByMemberReferencePath;

	@Nullable
	private AntlrClassifier thisReference;

	@Nullable
	private AntlrOrderByOwner orderByOwner;

	@Nullable
	private AntlrParameterOwner parameterOwner;

	@Nullable
	private AntlrCriteriaOwner criteriaOwner;

	@Nullable
	private AntlrCriteria criteria;

	@Nullable
	private AntlrClassReferenceOwner classReferenceOwner;

	@Nullable
	private AntlrProjectionReferenceOwner projectionReferenceOwner;

	public CompilerWalkState(AntlrDomainModel domainModel)
	{
		this.domainModel = domainModel;
	}

	private static void assertNull(@Nullable Object object)
	{
		if (object != null)
		{
			throw new IllegalStateException("Expected null but was " + object);
		}
	}

	private static void assertZero(int number)
	{
		if (number != 0)
		{
			throw new IllegalStateException("Expected 0 but was " + number);
		}
	}

	@Nullable
	public AntlrCompilationUnit getCompilationUnit()
	{
		return Objects.requireNonNull(this.compilationUnit);
	}

	@Nullable
	public PackageNameContext getPackageNameContext()
	{
		return this.packageNameContext;
	}

	@Nullable
	public String getPackageName()
	{
		return this.packageName;
	}

	@Nullable
	public AntlrClassifier getClassifier()
	{
		return this.classifier;
	}

	@Nullable
	public AntlrInterface getInterface()
	{
		return this.iface;
	}

	@Nullable
	public AntlrClass getKlass()
	{
		return this.klass;
	}

	@Nullable
	public AntlrAssociation getAssociation()
	{
		return this.association;
	}

	@Nullable
	public AntlrReferenceProperty<?> getReferenceProperty()
	{
		return this.referenceProperty;
	}

	@Nullable
	public AntlrAssociationEnd getAssociationEnd()
	{
		return this.associationEnd;
	}

	@Nullable
	public AntlrAssociationEndSignature getAssociationEndSignature()
	{
		return this.associationEndSignature;
	}

	@Nullable
	public AntlrDisplay getDisplay()
	{
		return this.display;
	}

	@Nullable
	public AntlrProjection getProjection()
	{
		return this.projection;
	}

	@Nullable
	public AntlrProjectionParent getProjectionParent()
	{
		return this.projectionParents.peek();
	}

	@Nullable
	public AntlrServiceGroup getServiceGroup()
	{
		return this.serviceGroup;
	}

	@Nullable
	public AntlrUrl getUrl()
	{
		return this.url;
	}

	@Nullable
	public AntlrService getService()
	{
		return this.service;
	}

	public int getNumClassifierMembers()
	{
		return this.numClassifierMembers;
	}

	@Nullable
	public AntlrDataTypeProperty<?> getDataTypeProperty()
	{
		return this.dataTypeProperty;
	}

	@Nullable
	public AntlrPrimitiveProperty getPrimitiveProperty()
	{
		return this.primitiveProperty;
	}

	@Nullable
	public AntlrEnumerationProperty getEnumerationProperty()
	{
		return this.enumerationProperty;
	}

	@Nullable
	public AntlrObjectStorage getObjectStorage()
	{
		return this.objectStorage;
	}

	@Nullable
	public AntlrModifier getClassifierModifier()
	{
		return this.classifierModifier;
	}

	@Nullable
	public AntlrOrderBy getOrderBy()
	{
		return this.orderBy;
	}

	@Nullable
	public AntlrOrderByMemberReferencePath getOrderByMemberReferencePath()
	{
		return this.orderByMemberReferencePath;
	}

	@Nullable
	public AntlrClassifier getThisReference()
	{
		return this.thisReference;
	}

	@Nullable
	public AntlrOrderByOwner getOrderByOwner()
	{
		return this.orderByOwner;
	}

	@Nullable
	public AntlrParameterOwner getParameterOwner()
	{
		return this.parameterOwner;
	}

	@Nullable
	public AntlrCriteriaOwner getCriteriaOwner()
	{
		return this.criteriaOwner;
	}

	@Nullable
	public AntlrCriteria getCriteria()
	{
		return this.criteria;
	}

	@Nullable
	public AntlrClassReferenceOwner getClassReferenceOwner()
	{
		return this.classReferenceOwner;
	}

	@Nullable
	public AntlrProjectionReferenceOwner getProjectionReferenceOwner()
	{
		return this.projectionReferenceOwner;
	}

	public void assertEmpty()
	{
		if (this.packageNameContext != null)
		{
			throw new AssertionError();
		}
		if (this.packageName != null)
		{
			throw new AssertionError();
		}
		if (this.classifier != null)
		{
			throw new AssertionError();
		}
		if (this.iface != null)
		{
			throw new AssertionError();
		}
		if (this.klass != null)
		{
			throw new AssertionError();
		}
		if (this.enumeration != null)
		{
			throw new AssertionError();
		}
		if (this.association != null)
		{
			throw new AssertionError();
		}
		if (this.referenceProperty != null)
		{
			throw new AssertionError();
		}
		if (this.associationEnd != null)
		{
			throw new AssertionError();
		}
		if (this.display != null)
		{
			throw new AssertionError();
		}
		if (this.projection != null)
		{
			throw new AssertionError();
		}
		if (this.projectionParents.notEmpty())
		{
			throw new AssertionError();
		}
		if (this.serviceGroup != null)
		{
			throw new AssertionError();
		}
		if (this.url != null)
		{
			throw new AssertionError();
		}
		if (this.service != null)
		{
			throw new AssertionError();
		}
		if (this.numClassifierMembers != 0)
		{
			throw new AssertionError();
		}
		if (this.dataTypeProperty != null)
		{
			throw new AssertionError();
		}
		if (this.primitiveProperty != null)
		{
			throw new AssertionError();
		}
		if (this.enumerationProperty != null)
		{
			throw new AssertionError();
		}
		if (this.objectStorage != null)
		{
			throw new AssertionError();
		}
		if (this.parameterizedProperty != null)
		{
			throw new AssertionError();
		}
		if (this.classifierModifier != null)
		{
			throw new AssertionError();
		}
		if (this.orderBy != null)
		{
			throw new AssertionError();
		}
		if (this.orderByMemberReferencePath != null)
		{
			throw new AssertionError();
		}
		if (this.thisReference != null)
		{
			throw new AssertionError();
		}
		if (this.orderByOwner != null)
		{
			throw new AssertionError();
		}
		if (this.parameterOwner != null)
		{
			throw new AssertionError();
		}
		if (this.criteriaOwner != null)
		{
			throw new AssertionError();
		}
		if (this.criteria != null)
		{
			throw new AssertionError();
		}
		if (this.classReferenceOwner != null)
		{
			throw new AssertionError();
		}
		if (this.projectionReferenceOwner != null)
		{
			throw new AssertionError();
		}
	}

	public void assertEquals(@Nonnull CompilerWalkState other)
	{
		if (!Objects.equals(this.domainModel, other.domainModel))
		{
			throw new AssertionError();
		}
		if (this.compilationUnit != other.compilationUnit)
		{
			throw new AssertionError();
		}
		if (!Objects.equals(this.packageName, other.packageName))
		{
			throw new AssertionError();
		}
		if (this.topLevelDeclaration != other.topLevelDeclaration)
		{
			throw new AssertionError();
		}
		if (this.classifier != other.classifier)
		{
			throw new AssertionError();
		}
		if (this.iface != other.iface)
		{
			throw new AssertionError();
		}
		if (this.klass != other.klass)
		{
			throw new AssertionError();
		}
		if (this.enumeration != other.enumeration)
		{
			throw new AssertionError();
		}
		if (this.association != other.association)
		{
			throw new AssertionError();
		}
		if (this.referenceProperty != other.referenceProperty)
		{
			throw new AssertionError();
		}
		if (this.associationEnd != other.associationEnd)
		{
			throw new AssertionError();
		}
		if (this.associationEndSignature != other.associationEndSignature)
		{
			throw new AssertionError();
		}
		if (this.display != other.display)
		{
			throw new AssertionError();
		}
		if (this.projection != other.projection)
		{
			throw new AssertionError();
		}
		if (!this.projectionParents.equals(other.projectionParents))
		{
			throw new AssertionError();
		}
		if (this.serviceGroup != other.serviceGroup)
		{
			throw new AssertionError();
		}
		if (this.url != other.url)
		{
			throw new AssertionError();
		}
		if (this.service != other.service)
		{
			throw new AssertionError();
		}
		if (this.numClassifierMembers != other.numClassifierMembers)
		{
			throw new AssertionError();
		}
		if (this.dataTypeProperty != other.dataTypeProperty)
		{
			throw new AssertionError();
		}
		if (this.primitiveProperty != other.primitiveProperty)
		{
			throw new AssertionError();
		}
		if (this.enumerationProperty != other.enumerationProperty)
		{
			throw new AssertionError();
		}
		if (this.objectStorage != other.objectStorage)
		{
			throw new AssertionError();
		}
		if (this.parameterizedProperty != other.parameterizedProperty)
		{
			throw new AssertionError();
		}
		if (this.classifierModifier != other.classifierModifier)
		{
			throw new AssertionError();
		}
		if (this.orderBy != other.orderBy)
		{
			throw new AssertionError();
		}
		if (this.orderByMemberReferencePath != other.orderByMemberReferencePath)
		{
			throw new AssertionError();
		}
		if (this.thisReference != other.thisReference)
		{
			throw new AssertionError();
		}
		if (this.orderByOwner != other.orderByOwner)
		{
			throw new AssertionError();
		}
		if (this.parameterOwner != other.parameterOwner)
		{
			throw new AssertionError();
		}
		if (this.criteriaOwner != other.criteriaOwner)
		{
			throw new AssertionError();
		}
		if (this.criteria != other.criteria)
		{
			throw new AssertionError();
		}
		if (this.classReferenceOwner != other.classReferenceOwner)
		{
			throw new AssertionError();
		}
		if (this.projectionReferenceOwner != other.projectionReferenceOwner)
		{
			throw new AssertionError();
		}
	}

	@Nonnull
	public KlassListener asListener()
	{
		return new ListenerView();
	}

	public class ListenerView
		extends KlassBaseListener
	{
		@Override
		public void enterCompilationUnit(CompilationUnitContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.compilationUnit);
			CompilerWalkState.this.compilationUnit = CompilerWalkState.this.domainModel.getCompilationUnitByContext(
				ctx
			);
		}

		@Override
		public void exitCompilationUnit(CompilationUnitContext ctx)
		{
			CompilerWalkState.this.compilationUnit = null;
			CompilerWalkState.this.packageName = null;
			CompilerWalkState.this.packageNameContext = null;
		}

		@Override
		public void enterPackageDeclaration(@Nonnull PackageDeclarationContext packageContext)
		{
			CompilerWalkState.this.packageNameContext = packageContext.packageName();
			CompilerWalkState.this.packageName = CompilerWalkState.this.packageNameContext.getText();
		}

		@Override
		public void enterTopLevelDeclaration(@Nonnull TopLevelDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.topLevelDeclaration);
			CompilerWalkState.this.topLevelDeclaration = CompilerWalkState.this.domainModel.getTopLevelElementByContext(
				ctx
			);
		}

		@Override
		public void exitTopLevelDeclaration(@Nonnull TopLevelDeclarationContext ctx)
		{
			CompilerWalkState.this.topLevelDeclaration = null;
		}

		@Override
		public void enterInterfaceDeclaration(@Nonnull InterfaceDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.classifier);
			CompilerWalkState.assertNull(CompilerWalkState.this.iface);
			CompilerWalkState.assertNull(CompilerWalkState.this.thisReference);
			CompilerWalkState.assertZero(CompilerWalkState.this.numClassifierMembers);

			AntlrInterface interfaceByContext = CompilerWalkState.this.domainModel.getInterfaceByContext(ctx);

			CompilerWalkState.this.classifier = interfaceByContext;
			CompilerWalkState.this.iface = interfaceByContext;
			CompilerWalkState.this.thisReference = interfaceByContext;
		}

		@Override
		public void exitInterfaceDeclaration(@Nonnull InterfaceDeclarationContext ctx)
		{
			CompilerWalkState.this.classifier = null;
			CompilerWalkState.this.iface = null;
			CompilerWalkState.this.thisReference = null;
			CompilerWalkState.this.numClassifierMembers = 0;
		}

		@Override
		public void enterClassDeclaration(@Nonnull ClassDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.classifier);
			CompilerWalkState.assertNull(CompilerWalkState.this.klass);
			CompilerWalkState.assertNull(CompilerWalkState.this.thisReference);
			CompilerWalkState.assertZero(CompilerWalkState.this.numClassifierMembers);

			AntlrClass classByContext = CompilerWalkState.this.domainModel.getClassByContext(ctx);

			CompilerWalkState.this.classifier = classByContext;
			CompilerWalkState.this.klass = classByContext;
			CompilerWalkState.this.thisReference = classByContext;
		}

		@Override
		public void exitClassDeclaration(@Nonnull ClassDeclarationContext ctx)
		{
			CompilerWalkState.this.classifier = null;
			CompilerWalkState.this.klass = null;
			CompilerWalkState.this.thisReference = null;
			CompilerWalkState.this.numClassifierMembers = 0;
		}

		@Override
		public void enterExtendsDeclaration(@Nonnull ExtendsDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.classReferenceOwner);
			CompilerWalkState.this.classReferenceOwner = CompilerWalkState.this.klass;
		}

		@Override
		public void exitClassReference(@Nonnull ClassReferenceContext ctx)
		{
			CompilerWalkState.this.classReferenceOwner = null;
			if (CompilerWalkState.this.associationEnd != null)
			{
				CompilerWalkState.this.thisReference = CompilerWalkState.this.associationEnd.getType();
			}
		}

		@Override
		public void enterEnumerationDeclaration(@Nonnull EnumerationDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.enumeration);
			CompilerWalkState.this.enumeration = CompilerWalkState.this.domainModel.getEnumerationByContext(ctx);
		}

		@Override
		public void exitEnumerationDeclaration(@Nonnull EnumerationDeclarationContext ctx)
		{
			CompilerWalkState.this.enumeration = null;
		}

		@Override
		public void enterAssociationDeclaration(@Nonnull AssociationDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.association);
			CompilerWalkState.this.association = CompilerWalkState.this.domainModel.getAssociationByContext(ctx);
		}

		@Override
		public void exitAssociationDeclaration(@Nonnull AssociationDeclarationContext ctx)
		{
			CompilerWalkState.this.association = null;
		}

		@Override
		public void enterAssociationEnd(@Nonnull AssociationEndContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.referenceProperty);
			CompilerWalkState.assertNull(CompilerWalkState.this.associationEnd);
			CompilerWalkState.assertNull(CompilerWalkState.this.thisReference);
			CompilerWalkState.assertNull(CompilerWalkState.this.orderByOwner);

			if (CompilerWalkState.this.association == null)
			{
				return;
			}

			CompilerWalkState.this.associationEnd = CompilerWalkState.this.association.getAssociationEndByContext(ctx);
			if (CompilerWalkState.this.associationEnd == null)
			{
				return;
			}
			CompilerWalkState.this.referenceProperty = CompilerWalkState.this.associationEnd;
			CompilerWalkState.this.orderByOwner = CompilerWalkState.this.associationEnd;
		}

		@Override
		public void exitAssociationEnd(@Nonnull AssociationEndContext ctx)
		{
			CompilerWalkState.this.referenceProperty = null;
			CompilerWalkState.this.associationEnd = null;
			CompilerWalkState.this.orderByOwner = null;
			CompilerWalkState.this.thisReference = null;
		}

		@Override
		public void enterDisplayModifier(@Nonnull DisplayModifierContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.display);

			if (CompilerWalkState.this.associationEnd == null)
			{
				return;
			}

			CompilerWalkState.this.display = CompilerWalkState.this.associationEnd.getDisplayByContext(ctx);
		}

		@Override
		public void exitDisplayModifier(@Nonnull DisplayModifierContext ctx)
		{
			CompilerWalkState.this.display = null;
		}

		@Override
		public void enterAssociationEndSignature(@Nonnull AssociationEndSignatureContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.referenceProperty);
			CompilerWalkState.assertNull(CompilerWalkState.this.associationEndSignature);
			CompilerWalkState.assertNull(CompilerWalkState.this.orderByOwner);

			if (CompilerWalkState.this.classifier == null)
			{
				return;
			}

			CompilerWalkState.this.associationEndSignature =
				CompilerWalkState.this.classifier.getDeclaredAssociationEndSignatureByContext(ctx);
			if (CompilerWalkState.this.associationEndSignature == null)
			{
				return;
			}
			CompilerWalkState.this.referenceProperty = CompilerWalkState.this.associationEndSignature;
			CompilerWalkState.this.orderByOwner = CompilerWalkState.this.associationEndSignature;
		}

		@Override
		public void exitAssociationEndSignature(@Nonnull AssociationEndSignatureContext ctx)
		{
			CompilerWalkState.this.referenceProperty = null;
			CompilerWalkState.this.associationEndSignature = null;
			CompilerWalkState.this.orderByOwner = null;
		}

		@Override
		public void enterRelationship(@Nonnull RelationshipContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.thisReference);
			CompilerWalkState.assertNull(CompilerWalkState.this.criteriaOwner);

			if (CompilerWalkState.this.association == null)
			{
				return;
			}

			CompilerWalkState.this.thisReference = CompilerWalkState.this.association
				.getAssociationEnds()
				.getFirstOptional()
				.map(AntlrAssociationEnd::getType)
				.orElse(AntlrClass.NOT_FOUND);

			AntlrRelationship relationship = CompilerWalkState.this.association.getRelationship();
			if (relationship != null && relationship.getElementContext() != ctx)
			{
				throw new AssertionError();
			}
			CompilerWalkState.this.criteriaOwner = relationship;
		}

		@Override
		public void exitRelationship(@Nonnull RelationshipContext ctx)
		{
			CompilerWalkState.this.thisReference = null;
			CompilerWalkState.this.criteriaOwner = null;
		}

		@Override
		public void enterProjectionDeclaration(@Nonnull ProjectionDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.projection);

			CompilerWalkState.this.projection = CompilerWalkState.this.domainModel.getProjectionByContext(ctx);
			CompilerWalkState.this.projectionParents.push(CompilerWalkState.this.projection);
		}

		@Override
		public void exitProjectionDeclaration(@Nonnull ProjectionDeclarationContext ctx)
		{
			CompilerWalkState.this.projection = null;
			CompilerWalkState.this.projectionParents.pop();
		}

		@Override
		public void enterProjectionReferenceProperty(@Nonnull ProjectionReferencePropertyContext ctx)
		{
			this.enterProjectionParent(ctx);
		}

		@Override
		public void exitProjectionReferenceProperty(@Nonnull ProjectionReferencePropertyContext ctx)
		{
			CompilerWalkState.this.projectionParents.pop();
		}

		@Override
		public void enterProjectionParameterizedProperty(@Nonnull ProjectionParameterizedPropertyContext ctx)
		{
			this.enterProjectionParent(ctx);
		}

		@Override
		public void exitProjectionParameterizedProperty(@Nonnull ProjectionParameterizedPropertyContext ctx)
		{
			CompilerWalkState.this.projectionParents.pop();
		}

		@Override
		public void enterProjectionProjectionReference(@Nonnull ProjectionProjectionReferenceContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.projectionReferenceOwner);

			AntlrProjectionParent projectionParent = CompilerWalkState.this.projectionParents.peek();
			if (projectionParent == null)
			{
				return;
			}
			CompilerWalkState.this.projectionReferenceOwner =
				(AntlrProjectionProjectionReference) projectionParent.getChildByContext(ctx);
		}

		@Override
		public void enterServiceProjectionDispatch(@Nonnull ServiceProjectionDispatchContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.projectionReferenceOwner);

			if (CompilerWalkState.this.service == null)
			{
				return;
			}
			CompilerWalkState.this.service
				.getServiceProjectionDispatch()
				.ifPresent(
					(projectionDispatch) -> CompilerWalkState.this.projectionReferenceOwner = projectionDispatch
				);
		}

		@Override
		public void exitProjectionReference(@Nonnull ProjectionReferenceContext ctx)
		{
			CompilerWalkState.this.projectionReferenceOwner = null;
		}

		private void enterProjectionParent(@Nonnull ParserRuleContext ctx)
		{
			AntlrProjectionParent projectionParent = CompilerWalkState.this.projectionParents.peek();
			CompilerWalkState.this.projectionParents.push(
				projectionParent == null ? null : (AntlrProjectionParent) projectionParent.getChildByContext(ctx)
			);
		}

		@Override
		public void enterServiceGroupDeclaration(@Nonnull ServiceGroupDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.serviceGroup);
			CompilerWalkState.assertNull(CompilerWalkState.this.thisReference);

			CompilerWalkState.this.serviceGroup = CompilerWalkState.this.domainModel.getServiceGroupByContext(ctx);
			if (CompilerWalkState.this.serviceGroup == null)
			{
				return;
			}
			CompilerWalkState.this.thisReference = CompilerWalkState.this.serviceGroup
				.getClassReference()
				.getReferencedDeclaration();
		}

		@Override
		public void exitServiceGroupDeclaration(@Nonnull ServiceGroupDeclarationContext ctx)
		{
			CompilerWalkState.this.serviceGroup = null;
			CompilerWalkState.this.thisReference = null;
		}

		@Override
		public void enterUrlDeclaration(@Nonnull UrlDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.url);
			CompilerWalkState.assertNull(CompilerWalkState.this.parameterOwner);
			if (CompilerWalkState.this.serviceGroup == null)
			{
				return;
			}
			CompilerWalkState.this.url = CompilerWalkState.this.serviceGroup.getUrlByContext(ctx);
			CompilerWalkState.this.parameterOwner = CompilerWalkState.this.url;
		}

		@Override
		public void exitUrlDeclaration(@Nonnull UrlDeclarationContext ctx)
		{
			CompilerWalkState.this.url = null;
			CompilerWalkState.this.parameterOwner = null;
		}

		@Override
		public void enterServiceDeclaration(@Nonnull ServiceDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.service);
			CompilerWalkState.assertNull(CompilerWalkState.this.orderByOwner);

			if (CompilerWalkState.this.url == null)
			{
				return;
			}
			CompilerWalkState.this.service = CompilerWalkState.this.url.getServiceByContext(ctx);
			if (CompilerWalkState.this.service == null)
			{
				return;
			}
			CompilerWalkState.this.orderByOwner = CompilerWalkState.this.service;
		}

		@Override
		public void exitServiceDeclaration(@Nonnull ServiceDeclarationContext ctx)
		{
			CompilerWalkState.this.service = null;
			CompilerWalkState.this.orderByOwner = null;
		}

		@Override
		public void enterServiceCriteriaDeclaration(@Nonnull ServiceCriteriaDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.criteriaOwner);

			if (CompilerWalkState.this.service == null)
			{
				return;
			}
			CompilerWalkState.this.criteriaOwner = CompilerWalkState.this.service.getServiceCriteriaByContext(ctx);
		}

		@Override
		public void exitServiceCriteriaDeclaration(@Nonnull ServiceCriteriaDeclarationContext ctx)
		{
			CompilerWalkState.this.criteriaOwner = null;
		}

		@Override
		public void enterCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.criteria);
			CompilerWalkState.this.criteria = CompilerWalkState.this.domainModel.getCriteriaByContext(ctx);
		}

		@Override
		public void exitCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
		{
			CompilerWalkState.this.criteria = null;
		}

		@Override
		public void enterCriteriaEdgePoint(@Nonnull CriteriaEdgePointContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.criteria);
			CompilerWalkState.this.criteria = CompilerWalkState.this.domainModel.getCriteriaByContext(ctx);
		}

		@Override
		public void exitCriteriaEdgePoint(@Nonnull CriteriaEdgePointContext ctx)
		{
			CompilerWalkState.this.criteria = null;
		}

		@Override
		public void enterInterfaceMember(InterfaceMemberContext ctx)
		{
			CompilerWalkState.this.numClassifierMembers++;
		}

		@Override
		public void enterClassMember(ClassMemberContext ctx)
		{
			CompilerWalkState.this.numClassifierMembers++;
		}

		@Override
		public void enterPrimitiveProperty(@Nonnull PrimitivePropertyContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.dataTypeProperty);
			CompilerWalkState.assertNull(CompilerWalkState.this.primitiveProperty);

			if (CompilerWalkState.this.classifier == null)
			{
				return;
			}

			var primitivePropertyByContext =
				(AntlrPrimitiveProperty) CompilerWalkState.this.classifier.getDeclaredDataTypePropertyByContext(ctx);

			CompilerWalkState.this.dataTypeProperty = primitivePropertyByContext;
			CompilerWalkState.this.primitiveProperty = primitivePropertyByContext;
		}

		@Override
		public void exitPrimitiveProperty(@Nonnull PrimitivePropertyContext ctx)
		{
			CompilerWalkState.this.dataTypeProperty = null;
			CompilerWalkState.this.primitiveProperty = null;
		}

		@Override
		public void enterEnumerationProperty(@Nonnull EnumerationPropertyContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.dataTypeProperty);
			CompilerWalkState.assertNull(CompilerWalkState.this.enumerationProperty);

			if (CompilerWalkState.this.classifier == null)
			{
				return;
			}

			var enumerationPropertyByContext =
				(AntlrEnumerationProperty) CompilerWalkState.this.classifier.getDeclaredDataTypePropertyByContext(ctx);

			CompilerWalkState.this.dataTypeProperty = enumerationPropertyByContext;
			CompilerWalkState.this.enumerationProperty = enumerationPropertyByContext;
		}

		@Override
		public void exitEnumerationProperty(@Nonnull EnumerationPropertyContext ctx)
		{
			CompilerWalkState.this.dataTypeProperty = null;
			CompilerWalkState.this.enumerationProperty = null;
		}

		@Override
		public void enterObjectStorageModifier(@Nonnull ObjectStorageModifierContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.objectStorage);

			if (CompilerWalkState.this.dataTypeProperty == null)
			{
				return;
			}

			CompilerWalkState.this.objectStorage = CompilerWalkState.this.dataTypeProperty.getObjectStorageByContext(
				ctx
			);
		}

		@Override
		public void exitObjectStorageModifier(@Nonnull ObjectStorageModifierContext ctx)
		{
			CompilerWalkState.this.objectStorage = null;
		}

		@Override
		public void enterParameterizedProperty(@Nonnull ParameterizedPropertyContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.referenceProperty);
			CompilerWalkState.assertNull(CompilerWalkState.this.parameterizedProperty);
			CompilerWalkState.assertNull(CompilerWalkState.this.orderByOwner);
			CompilerWalkState.assertNull(CompilerWalkState.this.parameterOwner);
			CompilerWalkState.assertNull(CompilerWalkState.this.criteriaOwner);
			CompilerWalkState.assertNull(CompilerWalkState.this.classReferenceOwner);

			if (CompilerWalkState.this.klass == null)
			{
				return;
			}
			CompilerWalkState.this.parameterizedProperty =
				CompilerWalkState.this.klass.getParameterizedPropertyByContext(ctx);
			CompilerWalkState.this.referenceProperty = CompilerWalkState.this.parameterizedProperty;
			CompilerWalkState.this.orderByOwner = CompilerWalkState.this.parameterizedProperty;
			CompilerWalkState.this.parameterOwner = CompilerWalkState.this.parameterizedProperty;
			CompilerWalkState.this.criteriaOwner = CompilerWalkState.this.parameterizedProperty;
			CompilerWalkState.this.classReferenceOwner = CompilerWalkState.this.parameterizedProperty;
		}

		@Override
		public void exitParameterizedProperty(@Nonnull ParameterizedPropertyContext ctx)
		{
			CompilerWalkState.this.referenceProperty = null;
			CompilerWalkState.this.parameterizedProperty = null;
			CompilerWalkState.this.orderByOwner = null;
			CompilerWalkState.this.parameterOwner = null;
			CompilerWalkState.this.criteriaOwner = null;
		}

		@Override
		public void enterClassifierModifier(@Nonnull ClassifierModifierContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.classifierModifier);

			if (CompilerWalkState.this.classifier == null)
			{
				return;
			}

			CompilerWalkState.this.classifierModifier = CompilerWalkState.this.classifier.getDeclaredModifierByContext(
				ctx
			);
		}

		@Override
		public void exitClassifierModifier(@Nonnull ClassifierModifierContext ctx)
		{
			CompilerWalkState.this.classifierModifier = null;
		}

		@Override
		public void enterOrderByDeclaration(OrderByDeclarationContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.orderBy);

			if (CompilerWalkState.this.orderByOwner == null)
			{
				return;
			}

			CompilerWalkState.this.orderByOwner
				.getOrderBy()
				.ifPresent((antlrOrderBy) -> CompilerWalkState.this.orderBy = antlrOrderBy);
		}

		@Override
		public void exitOrderByDeclaration(OrderByDeclarationContext ctx)
		{
			CompilerWalkState.this.orderBy = null;
		}

		@Override
		public void enterOrderByMemberReferencePath(OrderByMemberReferencePathContext ctx)
		{
			CompilerWalkState.assertNull(CompilerWalkState.this.orderByMemberReferencePath);

			if (CompilerWalkState.this.orderBy == null)
			{
				return;
			}

			CompilerWalkState.this.orderByMemberReferencePath = Objects.requireNonNull(
				CompilerWalkState.this.orderBy.getOrderByMemberReferencePath(ctx)
			);
		}

		@Override
		public void exitOrderByMemberReferencePath(OrderByMemberReferencePathContext ctx)
		{
			CompilerWalkState.this.orderByMemberReferencePath = null;
		}
	}
}
