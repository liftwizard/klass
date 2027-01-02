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

import java.util.Objects;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrClassifierReferenceOwner;
import cool.klass.model.converter.compiler.state.projection.AntlrProjection;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionBlock;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionDataTypeProperty;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionHeader;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionParameterizedProperty;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionParent;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionProjectionReference;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionReference;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionReferenceProperty;
import cool.klass.model.converter.compiler.state.projection.AntlrReferencePropertyReferenceOwner;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrParameterizedProperty;
import cool.klass.model.converter.compiler.state.property.AntlrReferenceProperty;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
import cool.klass.model.converter.compiler.state.value.AntlrParameterizedPropertyReference;
import cool.klass.model.converter.compiler.state.value.AntlrReferencePropertyReference;
import cool.klass.model.meta.grammar.KlassParser.ClassifierReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.HeaderContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterizedPropertyReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionBlockContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionParameterizedPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionPrimitiveMemberContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionProjectionReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionReferencePropertyContext;
import cool.klass.model.meta.grammar.KlassParser.ReferencePropertyReferenceContext;
import org.eclipse.collections.api.factory.Stacks;
import org.eclipse.collections.api.stack.MutableStack;

public class ProjectionPhase
	extends AbstractCompilerPhase
{
	private final MutableStack<AntlrProjectionParent> elementStack = Stacks.mutable.empty();

	@Nullable
	private AntlrClassifierReferenceOwner classifierReferenceOwner;

	@Nullable
	private AntlrProjectionDataTypeProperty projectionDataTypeProperty;

	@Nullable
	private AntlrReferencePropertyReferenceOwner referencePropertyReferenceOwner;

	@Nullable
	private AntlrProjectionProjectionReference projectionProjectionReference;

	@Nullable
	private AntlrProjectionParameterizedProperty projectionParameterizedProperty;

	public ProjectionPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterProjectionDeclaration(@Nonnull ProjectionDeclarationContext ctx)
	{
		super.enterProjectionDeclaration(ctx);

		AntlrProjection projection = this.compilerState.getCompilerWalk().getProjection();
		Objects.requireNonNull(projection);
		this.elementStack.push(projection);
	}

	@Override
	public void exitProjectionDeclaration(@Nonnull ProjectionDeclarationContext ctx)
	{
		this.elementStack.pop();
		super.exitProjectionDeclaration(ctx);
	}

	@Override
	public void enterProjectionPrimitiveMember(@Nonnull ProjectionPrimitiveMemberContext ctx)
	{
		super.enterProjectionPrimitiveMember(ctx);

		AntlrProjectionParent projectionParent = this.elementStack.peek();
		Objects.requireNonNull(projectionParent);

		this.projectionDataTypeProperty = new AntlrProjectionDataTypeProperty(
			ctx,
			projectionParent.getNumChildren() + 1,
			projectionParent
		);

		projectionParent.enterAntlrProjectionMember(this.projectionDataTypeProperty);
		this.classifierReferenceOwner = this.projectionDataTypeProperty;
	}

	@Override
	public void exitProjectionPrimitiveMember(@Nonnull ProjectionPrimitiveMemberContext ctx)
	{
		this.projectionDataTypeProperty = null;
		this.classifierReferenceOwner = null;
		super.exitProjectionPrimitiveMember(ctx);
	}

	@Override
	public void enterHeader(@Nonnull HeaderContext ctx)
	{
		super.enterHeader(ctx);
		this.projectionDataTypeProperty.enterHeader(new AntlrProjectionHeader(ctx, this.projectionDataTypeProperty));
	}

	@Override
	public void enterDataTypePropertyReference(@Nonnull DataTypePropertyReferenceContext ctx)
	{
		super.enterDataTypePropertyReference(ctx);
		if (this.projectionDataTypeProperty != null)
		{
			AntlrDataTypeProperty<?> dataTypeProperty = this.projectionDataTypeProperty
				.getDeclaringClassifier()
				.getDataTypePropertyByName(ctx.identifier().getText());
			this.projectionDataTypeProperty.enterDataTypePropertyReference(
				new AntlrDataTypePropertyReference(ctx, this.projectionDataTypeProperty, dataTypeProperty)
			);
		}
	}

	@Override
	public void enterProjectionReferenceProperty(@Nonnull ProjectionReferencePropertyContext ctx)
	{
		super.enterProjectionReferenceProperty(ctx);

		AntlrProjectionParent projectionParent = this.elementStack.peek();

		var projectionReferenceProperty = new AntlrProjectionReferenceProperty(
			ctx,
			projectionParent.getNumChildren() + 1,
			projectionParent
		);

		projectionParent.enterAntlrProjectionMember(projectionReferenceProperty);

		this.elementStack.push(projectionReferenceProperty);
		this.classifierReferenceOwner = projectionReferenceProperty;
		this.referencePropertyReferenceOwner = projectionReferenceProperty;
	}

	@Override
	public void exitProjectionReferenceProperty(@Nonnull ProjectionReferencePropertyContext ctx)
	{
		this.classifierReferenceOwner = null;
		this.referencePropertyReferenceOwner = null;
		this.elementStack.pop();
		super.exitProjectionReferenceProperty(ctx);
	}

	@Override
	public void enterProjectionBlock(@Nonnull ProjectionBlockContext ctx)
	{
		super.enterProjectionBlock(ctx);
		AntlrProjectionParent projectionParent = this.elementStack.peek();
		projectionParent.enterBlock(new AntlrProjectionBlock(ctx, projectionParent));
	}

	@Override
	public void enterProjectionProjectionReference(@Nonnull ProjectionProjectionReferenceContext ctx)
	{
		super.enterProjectionProjectionReference(ctx);

		AntlrProjectionParent projectionParent = this.elementStack.peek();

		this.projectionProjectionReference = new AntlrProjectionProjectionReference(
			ctx,
			projectionParent.getNumChildren() + 1,
			projectionParent
		);
		projectionParent.enterAntlrProjectionMember(this.projectionProjectionReference);
		this.classifierReferenceOwner = this.projectionProjectionReference;
		this.referencePropertyReferenceOwner = this.projectionProjectionReference;
	}

	@Override
	public void exitProjectionProjectionReference(@Nonnull ProjectionProjectionReferenceContext ctx)
	{
		this.projectionProjectionReference = null;
		this.classifierReferenceOwner = null;
		this.referencePropertyReferenceOwner = null;
		super.exitProjectionProjectionReference(ctx);
	}

	@Override
	public void enterProjectionReference(@Nonnull ProjectionReferenceContext ctx)
	{
		super.enterProjectionReference(ctx);
		if (this.projectionProjectionReference != null)
		{
			AntlrProjection projection = this.compilerState
				.getDomainModel()
				.getProjectionByName(ctx.identifier().getText());
			this.projectionProjectionReference.enterProjectionReference(
				new AntlrProjectionReference(ctx, this.projectionProjectionReference, projection)
			);
		}
	}

	@Override
	public void enterReferencePropertyReference(@Nonnull ReferencePropertyReferenceContext ctx)
	{
		super.enterReferencePropertyReference(ctx);
		AntlrReferenceProperty<?> referenceProperty = this.referencePropertyReferenceOwner
			.getDeclaringClassifier()
			.getReferencePropertyByName(ctx.identifier().getText());
		this.referencePropertyReferenceOwner.enterReferencePropertyReference(
			new AntlrReferencePropertyReference(ctx, this.referencePropertyReferenceOwner, referenceProperty)
		);
	}

	@Override
	public void enterProjectionParameterizedProperty(@Nonnull ProjectionParameterizedPropertyContext ctx)
	{
		super.enterProjectionParameterizedProperty(ctx);

		AntlrProjectionParent projectionParent = this.elementStack.peek();

		var projectionParameterizedProperty = new AntlrProjectionParameterizedProperty(
			ctx,
			projectionParent.getNumChildren() + 1,
			projectionParent
		);

		projectionParent.enterAntlrProjectionMember(projectionParameterizedProperty);

		this.elementStack.push(projectionParameterizedProperty);
		this.classifierReferenceOwner = projectionParameterizedProperty;
		this.projectionParameterizedProperty = projectionParameterizedProperty;
	}

	@Override
	public void enterParameterizedPropertyReference(@Nonnull ParameterizedPropertyReferenceContext ctx)
	{
		super.enterParameterizedPropertyReference(ctx);
		AntlrParameterizedProperty parameterizedProperty = this.projectionParameterizedProperty
			.getDeclaringClassifier()
			.getParameterizedPropertyByName(ctx.identifier().getText());
		this.projectionParameterizedProperty.enterParameterizedPropertyReference(
			new AntlrParameterizedPropertyReference(ctx, this.projectionParameterizedProperty, parameterizedProperty)
		);
	}

	@Override
	public void exitProjectionParameterizedProperty(@Nonnull ProjectionParameterizedPropertyContext ctx)
	{
		this.classifierReferenceOwner = null;
		this.projectionParameterizedProperty = null;
		this.elementStack.pop();
		super.exitProjectionParameterizedProperty(ctx);
	}

	@Override
	public void enterClassifierReference(@Nonnull ClassifierReferenceContext ctx)
	{
		super.enterClassifierReference(ctx);

		if (this.classifierReferenceOwner == null)
		{
			return;
		}

		AntlrClassifier classifier = this.compilerState.getDomainModel().getClassifierByName(ctx.getText());
		this.classifierReferenceOwner.enterClassifierReference(
			new AntlrClassifierReference(ctx, this.classifierReferenceOwner, classifier)
		);
	}
}
