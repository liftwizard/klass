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
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.CompilerWalkState;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.AntlrParameterizedProperty;
import cool.klass.model.meta.grammar.KlassParser.ParameterDeclarationListContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterizedPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterizedPropertyModifierContext;

public class ParameterizedPropertyPhase
	extends ReferencePropertyPhase
{
	@Nullable
	private AntlrParameterizedProperty parameterizedProperty;

	public ParameterizedPropertyPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterParameterizedProperty(@Nonnull ParameterizedPropertyContext ctx)
	{
		super.enterParameterizedProperty(ctx);

		if (this.parameterizedProperty != null)
		{
			throw new IllegalStateException();
		}
		if (this.classReferenceOwner != null)
		{
			throw new IllegalStateException();
		}
		if (this.multiplicityOwner != null)
		{
			throw new IllegalStateException();
		}

		// TODO: Parameterized Property modifiers

		CompilerWalkState compilerWalk = this.compilerState.getCompilerWalk();
		var thisReference = (AntlrClass) compilerWalk.getThisReference();

		this.parameterizedProperty = new AntlrParameterizedProperty(
			ctx,
			compilerWalk.getNumClassifierMembers(),
			ctx.identifier(),
			thisReference
		);

		thisReference.enterParameterizedProperty(this.parameterizedProperty);

		this.classReferenceOwner = this.parameterizedProperty;
		this.multiplicityOwner = this.parameterizedProperty;

		this.handleClassReference(ctx.classReference());
		this.handleMultiplicity(ctx.multiplicity());
	}

	@Override
	public void exitParameterizedProperty(@Nonnull ParameterizedPropertyContext ctx)
	{
		this.parameterizedProperty = null;
		this.classReferenceOwner = null;
		this.multiplicityOwner = null;

		super.exitParameterizedProperty(ctx);
	}

	@Override
	public void enterParameterDeclarationList(@Nonnull ParameterDeclarationListContext ctx)
	{
		super.enterParameterDeclarationList(ctx);
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".enterParameterDeclarationList() not implemented yet"
		);
	}

	@Override
	public void exitParameterDeclarationList(@Nonnull ParameterDeclarationListContext ctx)
	{
		super.exitParameterDeclarationList(ctx);
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".exitParameterDeclarationList() not implemented yet"
		);
	}

	@Override
	public void enterParameterizedPropertyModifier(@Nonnull ParameterizedPropertyModifierContext ctx)
	{
		super.enterParameterizedPropertyModifier(ctx);

		// Parameterized property signatures in interfaces are not recorded, so neither are their modifiers.
		if (this.parameterizedProperty == null)
		{
			return;
		}

		var modifier = new AntlrModifier(
			ctx,
			this.parameterizedProperty.getNumModifiers() + 1,
			this.parameterizedProperty
		);
		this.parameterizedProperty.enterModifier(modifier);
	}
}
