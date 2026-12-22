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

import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.CompilerWalkState;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrClassifierReferenceOwner;
import cool.klass.model.converter.compiler.state.AntlrDataTypeReference;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.AntlrMultiplicity;
import cool.klass.model.converter.compiler.state.AntlrMultiplicityOwner;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEndSignature;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrEnumerationProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.AntlrOptionalMarker;
import cool.klass.model.converter.compiler.state.property.AntlrPrimitiveProperty;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMaxLengthPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMaxPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMinLengthPropertyValidation;
import cool.klass.model.converter.compiler.state.property.validation.AntlrMinPropertyValidation;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndModifierContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndSignatureContext;
import cool.klass.model.meta.grammar.KlassParser.ClassifierReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyModifierContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.IntegerLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.MaxLengthValidationContext;
import cool.klass.model.meta.grammar.KlassParser.MaxValidationContext;
import cool.klass.model.meta.grammar.KlassParser.MinLengthValidationContext;
import cool.klass.model.meta.grammar.KlassParser.MinValidationContext;
import cool.klass.model.meta.grammar.KlassParser.MultiplicityContext;
import cool.klass.model.meta.grammar.KlassParser.OptionalMarkerContext;
import cool.klass.model.meta.grammar.KlassParser.PrimitivePropertyContext;

public class PropertyPhase
	extends AbstractCompilerPhase
{
	@Nullable
	private AntlrClassifierReferenceOwner classifierReferenceOwner;

	@Nullable
	private AntlrMultiplicityOwner multiplicityOwner;

	public PropertyPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterAssociationEndSignature(@Nonnull AssociationEndSignatureContext ctx)
	{
		if (this.classifierReferenceOwner != null)
		{
			throw new IllegalStateException();
		}
		if (this.multiplicityOwner != null)
		{
			throw new IllegalStateException();
		}

		CompilerWalkState compilerWalk = this.compilerState.getCompilerWalk();
		var associationEndSignature = new AntlrAssociationEndSignature(
			ctx,
			Optional.of(compilerWalk.getCurrentCompilationUnit()),
			compilerWalk.getNumClassifierMembers(),
			ctx.identifier(),
			this.getClassifier()
		);
		this.classifierReferenceOwner = associationEndSignature;
		this.multiplicityOwner = associationEndSignature;
		this.getClassifier().enterAssociationEndSignature(associationEndSignature);

		super.enterAssociationEndSignature(ctx);
	}

	@Override
	public void exitAssociationEndSignature(@Nonnull AssociationEndSignatureContext ctx)
	{
		this.classifierReferenceOwner = null;
		this.multiplicityOwner = null;
		super.exitAssociationEndSignature(ctx);
	}

	@Override
	public void enterPrimitiveProperty(@Nonnull PrimitivePropertyContext ctx)
	{
		boolean isOptional = ctx.optionalMarker() != null;
		String primitiveTypeName = ctx.primitiveType().getText();
		PrimitiveType primitiveType = PrimitiveType.byPrettyName(primitiveTypeName);
		AntlrPrimitiveType primitiveTypeState = AntlrPrimitiveType.valueOf(primitiveType);

		CompilerWalkState compilerWalk = this.compilerState.getCompilerWalk();
		var primitiveProperty = new AntlrPrimitiveProperty(
			ctx,
			Optional.of(compilerWalk.getCurrentCompilationUnit()),
			compilerWalk.getNumClassifierMembers(),
			ctx.identifier(),
			this.getClassifier(),
			isOptional,
			primitiveTypeState
		);

		primitiveProperty.enterPrimitiveTypeReference(
			new AntlrDataTypeReference(
				ctx.primitiveType(),
				Optional.of(compilerWalk.getCurrentCompilationUnit()),
				primitiveProperty
			)
		);
		this.getClassifier().enterDataTypeProperty(primitiveProperty);

		super.enterPrimitiveProperty(ctx);
	}

	@Override
	public void enterEnumerationProperty(@Nonnull EnumerationPropertyContext ctx)
	{
		boolean isOptional = ctx.optionalMarker() != null;
		AntlrDomainModel domainModel = this.compilerState.getDomainModel();
		String enumerationName = ctx.enumerationReference().getText();
		AntlrEnumeration enumeration = domainModel.getEnumerationByName(enumerationName);

		CompilerWalkState compilerWalk = this.compilerState.getCompilerWalk();
		var enumerationProperty = new AntlrEnumerationProperty(
			ctx,
			Optional.of(compilerWalk.getCurrentCompilationUnit()),
			compilerWalk.getNumClassifierMembers(),
			ctx.identifier(),
			this.getClassifier(),
			isOptional,
			enumeration
		);

		enumerationProperty.enterEnumerationReference(
			new AntlrDataTypeReference(
				ctx.enumerationReference(),
				Optional.of(compilerWalk.getCurrentCompilationUnit()),
				enumerationProperty
			)
		);
		this.getClassifier().enterDataTypeProperty(enumerationProperty);

		super.enterEnumerationProperty(ctx);
	}

	@Override
	public void enterMinLengthValidation(@Nonnull MinLengthValidationContext ctx)
	{
		super.enterMinLengthValidation(ctx);

		IntegerLiteralContext integerLiteralContext = ctx.integerValidationParameter().integerLiteral();
		int length = this.getIntegerFromLiteral(integerLiteralContext);
		AntlrDataTypeProperty<?> dataTypeProperty = this.compilerState.getCompilerWalk().getDataTypeProperty();
		var minLengthValidation = new AntlrMinLengthPropertyValidation(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			dataTypeProperty,
			length
		);
		dataTypeProperty.addMinLengthValidation(minLengthValidation);
	}

	@Override
	public void enterMaxLengthValidation(@Nonnull MaxLengthValidationContext ctx)
	{
		super.enterMaxLengthValidation(ctx);

		IntegerLiteralContext integerLiteralContext = ctx.integerValidationParameter().integerLiteral();
		int length = this.getIntegerFromLiteral(integerLiteralContext);
		AntlrDataTypeProperty<?> dataTypeProperty = this.compilerState.getCompilerWalk().getDataTypeProperty();
		var maxLengthValidation = new AntlrMaxLengthPropertyValidation(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			dataTypeProperty,
			length
		);
		dataTypeProperty.addMaxLengthValidation(maxLengthValidation);
	}

	@Override
	public void enterMinValidation(@Nonnull MinValidationContext ctx)
	{
		super.enterMinValidation(ctx);

		IntegerLiteralContext integerLiteralContext = ctx.integerValidationParameter().integerLiteral();
		int minimum = this.getIntegerFromLiteral(integerLiteralContext);
		AntlrDataTypeProperty<?> dataTypeProperty = this.compilerState.getCompilerWalk().getDataTypeProperty();
		var minValidation = new AntlrMinPropertyValidation(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			dataTypeProperty,
			minimum
		);
		dataTypeProperty.addMinValidation(minValidation);
	}

	@Override
	public void enterMaxValidation(@Nonnull MaxValidationContext ctx)
	{
		super.enterMaxValidation(ctx);

		IntegerLiteralContext integerLiteralContext = ctx.integerValidationParameter().integerLiteral();
		int maximum = this.getIntegerFromLiteral(integerLiteralContext);
		AntlrDataTypeProperty<?> dataTypeProperty = this.compilerState.getCompilerWalk().getDataTypeProperty();
		var maxValidation = new AntlrMaxPropertyValidation(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			dataTypeProperty,
			maximum
		);
		dataTypeProperty.addMaxValidation(maxValidation);
	}

	@Override
	public void enterMultiplicity(@Nonnull MultiplicityContext ctx)
	{
		super.enterMultiplicity(ctx);

		if (this.multiplicityOwner == null)
		{
			return;
		}

		var multiplicity = new AntlrMultiplicity(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			this.multiplicityOwner
		);

		this.multiplicityOwner.enterMultiplicity(multiplicity);
	}

	@Override
	public void enterOptionalMarker(@Nonnull OptionalMarkerContext ctx)
	{
		super.enterOptionalMarker(ctx);
		CompilerWalkState compilerWalk = this.compilerState.getCompilerWalk();
		AntlrDataTypeProperty<?> dataTypeProperty = compilerWalk.getDataTypeProperty();
		dataTypeProperty.enterOptionalMarker(
			new AntlrOptionalMarker(ctx, Optional.of(compilerWalk.getCurrentCompilationUnit()), dataTypeProperty)
		);
	}

	@Override
	public void enterDataTypePropertyModifier(DataTypePropertyModifierContext ctx)
	{
		super.enterDataTypePropertyModifier(ctx);
		AntlrDataTypeProperty<?> dataTypeProperty = this.compilerState.getCompilerWalk().getDataTypeProperty();
		var modifier = new AntlrModifier(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			dataTypeProperty.getNumModifiers() + 1,
			dataTypeProperty
		);
		dataTypeProperty.enterModifier(modifier);
	}

	@Override
	public void enterAssociationEndModifier(@Nonnull AssociationEndModifierContext ctx)
	{
		super.enterAssociationEndModifier(ctx);

		AntlrAssociationEndSignature associationEndSignature = this.compilerState
			.getCompilerWalk()
			.getAssociationEndSignature();
		if (associationEndSignature == null)
		{
			return;
		}

		var antlrAssociationEndModifier = new AntlrModifier(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			associationEndSignature.getNumModifiers() + 1,
			associationEndSignature
		);
		associationEndSignature.enterModifier(antlrAssociationEndModifier);
	}

	@Override
	public void enterClassifierReference(@Nonnull ClassifierReferenceContext ctx)
	{
		super.enterClassifierReference(ctx);

		if (this.classifierReferenceOwner == null)
		{
			return;
		}

		String classifierName = ctx.identifier().getText();
		AntlrDomainModel domainModel = this.compilerState.getDomainModel();
		AntlrClassifier classifier = domainModel.getClassifierByName(classifierName);
		var classifierReference = new AntlrClassifierReference(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			this.classifierReferenceOwner,
			classifier
		);

		this.classifierReferenceOwner.enterClassifierReference(classifierReference);
	}

	private int getIntegerFromLiteral(@Nonnull IntegerLiteralContext integerLiteralContext)
	{
		String integerText = integerLiteralContext.getText();
		String withoutUnderscores = integerText.replaceAll("_", "");
		return Integer.decode(withoutUnderscores);
	}

	@Nullable
	private AntlrClassifier getClassifier()
	{
		return this.compilerState.getCompilerWalk().getClassifier();
	}
}
