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
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.AntlrModifierKeyword;
import cool.klass.model.meta.grammar.KlassParser.AssociationDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndModifierContext;
import cool.klass.model.meta.grammar.KlassParser.DisplayModifierContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import org.antlr.v4.runtime.ParserRuleContext;

public class AssociationPhase
	extends ReferencePropertyPhase
{
	@Nullable
	private AntlrAssociation association;

	public AssociationPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterAssociationDeclaration(@Nonnull AssociationDeclarationContext ctx)
	{
		if (this.association != null)
		{
			throw new IllegalStateException();
		}

		IdentifierContext identifier = ctx.identifier();
		this.association = new AntlrAssociation(
			ctx,
			this.compilerState.getCompilerWalk().getCompilationUnit(),
			this.compilerState.getOrdinal(ctx),
			identifier
		);
		this.compilerState.getDomainModel().enterAssociationDeclaration(this.association);

		super.enterAssociationDeclaration(ctx);
	}

	@Override
	public void exitAssociationDeclaration(@Nonnull AssociationDeclarationContext ctx)
	{
		this.association.exitAssociationDeclaration();
		this.association = null;

		super.exitAssociationDeclaration(ctx);
	}

	@Override
	public void enterAssociationEnd(@Nonnull AssociationEndContext ctx)
	{
		if (this.classReferenceOwner != null)
		{
			throw new IllegalStateException();
		}
		if (this.multiplicityOwner != null)
		{
			throw new IllegalStateException();
		}

		var associationEnd = new AntlrAssociationEnd(
			ctx,
			this.association.getNumAssociationEnds() + 1,
			ctx.identifier(),
			this.association
		);

		this.classReferenceOwner = associationEnd;
		this.multiplicityOwner = associationEnd;
		this.association.enterAssociationEnd(associationEnd);

		this.handleClassReference(ctx.classReference());
		this.handleMultiplicity(ctx.multiplicity());

		super.enterAssociationEnd(ctx);
	}

	@Override
	public void exitAssociationEnd(@Nonnull AssociationEndContext ctx)
	{
		this.classReferenceOwner = null;
		this.multiplicityOwner = null;
		super.exitAssociationEnd(ctx);
	}

	@Override
	public void enterAssociationEndModifier(@Nonnull AssociationEndModifierContext ctx)
	{
		super.enterAssociationEndModifier(ctx);
		this.addAssociationEndModifier(ctx, ctx);
	}

	@Override
	public void enterDisplayModifier(@Nonnull DisplayModifierContext ctx)
	{
		super.enterDisplayModifier(ctx);
		this.addAssociationEndModifier(ctx, ctx.displayKeyword());
	}

	private void addAssociationEndModifier(
		@Nonnull ParserRuleContext modifierContext,
		@Nonnull ParserRuleContext keywordContext
	)
	{
		// The modifiers of an association end signature in a class or interface are handled by PropertyPhase.
		AntlrAssociationEnd associationEnd = this.compilerState.getCompilerWalk().getAssociationEnd();
		if (associationEnd == null)
		{
			return;
		}

		var keyword = new AntlrModifierKeyword(keywordContext, associationEnd);
		var modifier = new AntlrModifier(
			modifierContext,
			associationEnd.getNumModifiers() + 1,
			associationEnd,
			keyword
		);
		associationEnd.enterModifier(modifier);
	}
}
