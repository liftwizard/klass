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

package cool.klass.model.converter.compiler.phase.criteria;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrEnumeration;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.value.AntlrAssociationEndReference;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import cool.klass.model.converter.compiler.state.value.AntlrMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrParameterReference;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.AntlrTypeMemberReferencePath;
import cool.klass.model.converter.compiler.state.value.literal.AbstractAntlrLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrEnumerationLiteralValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrLiteralListValue;
import cool.klass.model.converter.compiler.state.value.literal.AntlrUserLiteral;
import cool.klass.model.meta.grammar.KlassBaseVisitor;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.LiteralContext;
import cool.klass.model.meta.grammar.KlassParser.LiteralListContext;
import cool.klass.model.meta.grammar.KlassParser.NativeLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.ThisMemberReferencePathContext;
import cool.klass.model.meta.grammar.KlassParser.TypeMemberReferencePathContext;
import cool.klass.model.meta.grammar.KlassVisitor;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.impl.list.mutable.ListAdapter;

public class ExpressionValueVisitor
	extends KlassBaseVisitor<AntlrExpressionValue>
{
	@Nonnull
	private final CompilerState compilerState;

	@Nonnull
	private final AntlrClassifier thisReference;

	@Nonnull
	private final IAntlrElement expressionValueOwner;

	public ExpressionValueVisitor(
		@Nonnull CompilerState compilerState,
		@Nonnull AntlrClassifier thisReference,
		IAntlrElement expressionValueOwner
	)
	{
		this.compilerState = Objects.requireNonNull(compilerState);
		this.thisReference = Objects.requireNonNull(thisReference);
		this.expressionValueOwner = Objects.requireNonNull(expressionValueOwner);
	}

	@Nonnull
	@Override
	public AntlrExpressionValue visitTerminal(TerminalNode node)
	{
		throw new AssertionError();
	}

	@Nonnull
	@Override
	public AntlrLiteralListValue visitLiteralList(@Nonnull LiteralListContext ctx)
	{
		var literalListValue = new AntlrLiteralListValue(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			this.expressionValueOwner
		);

		ImmutableList<AbstractAntlrLiteralValue> literals = ListAdapter.adapt(ctx.literal())
			.collectWith(this::getAntlrLiteralValue, literalListValue)
			.toImmutable();
		literalListValue.setLiterals(literals);

		return literalListValue;
	}

	private AbstractAntlrLiteralValue getAntlrLiteralValue(
		@Nonnull LiteralContext literalCtx,
		@Nonnull IAntlrElement expressionValueOwner
	)
	{
		// TODO: Recurse here using a different owner?
		KlassVisitor<AbstractAntlrLiteralValue> visitor = new LiteralValueVisitor(
			this.compilerState,
			expressionValueOwner
		);
		return visitor.visitLiteral(literalCtx);
	}

	@Nonnull
	@Override
	public AntlrExpressionValue visitNativeLiteral(@Nonnull NativeLiteralContext ctx)
	{
		String keyword = ctx.getText();
		return switch (keyword)
		{
			case "user" -> new AntlrUserLiteral(
				ctx,
				Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
				this.expressionValueOwner,
				this.compilerState.getDomainModel().getUserClass()
			);
			default -> throw new AssertionError(keyword);
		};
	}

	@Nonnull
	@Override
	public AntlrParameterReference visitParameterReference(@Nonnull ParameterReferenceContext ctx)
	{
		IdentifierContext identifier = ctx.identifier();
		String variableName = identifier.getText();
		return new AntlrParameterReference(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			variableName,
			this.expressionValueOwner
		);
	}

	@Nonnull
	@Override
	public AntlrThisMemberReferencePath visitThisMemberReferencePath(@Nonnull ThisMemberReferencePathContext ctx)
	{
		MutableList<AntlrAssociationEnd> associationEnds = Lists.mutable.empty();
		AntlrDataTypeProperty<?> dataTypeProperty = ExpressionValueVisitor.resolveMemberReference(
			(AntlrClass) this.thisReference,
			ctx.associationEndReference(),
			ctx.dataTypePropertyReference(),
			associationEnds
		);

		var memberReferencePath = new AntlrThisMemberReferencePath(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			(AntlrClass) this.thisReference,
			associationEnds.toImmutable(),
			dataTypeProperty,
			this.expressionValueOwner
		);
		this.enterAssociationEndReferences(memberReferencePath, ctx.associationEndReference());
		this.enterDataTypePropertyReference(memberReferencePath, ctx.dataTypePropertyReference());
		return memberReferencePath;
	}

	@Nonnull
	@Override
	public AntlrExpressionValue visitTypeMemberReferencePath(@Nonnull TypeMemberReferencePathContext ctx)
	{
		String className = ctx.classReference().identifier().getText();
		AntlrDomainModel domainModel = this.compilerState.getDomainModel();
		if (domainModel.isEnumerationLiteral(ctx))
		{
			AntlrEnumeration enumeration = domainModel.getEnumerationByName(className);
			return new AntlrEnumerationLiteralValue(
				ctx,
				Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
				enumeration,
				enumeration.getEnumerationLiteralByName(ctx.dataTypePropertyReference().identifier().getText()),
				this.expressionValueOwner
			);
		}

		AntlrClass klass = domainModel.getClassByName(className);
		MutableList<AntlrAssociationEnd> associationEnds = Lists.mutable.empty();
		AntlrDataTypeProperty<?> dataTypeProperty = ExpressionValueVisitor.resolveMemberReference(
			klass,
			ctx.associationEndReference(),
			ctx.dataTypePropertyReference(),
			associationEnds
		);

		var memberReferencePath = new AntlrTypeMemberReferencePath(
			ctx,
			Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
			klass,
			associationEnds.toImmutable(),
			dataTypeProperty,
			this.expressionValueOwner
		);
		this.enterAssociationEndReferences(memberReferencePath, ctx.associationEndReference());
		this.enterDataTypePropertyReference(memberReferencePath, ctx.dataTypePropertyReference());
		return memberReferencePath;
	}

	private void enterAssociationEndReferences(
		@Nonnull AntlrMemberReferencePath memberReferencePath,
		@Nonnull List<AssociationEndReferenceContext> associationEndReferenceContexts
	)
	{
		memberReferencePath
			.getAssociationEnds()
			.forEachWithIndex((associationEnd, index) ->
				memberReferencePath.enterAssociationEndReference(
					new AntlrAssociationEndReference(
						associationEndReferenceContexts.get(index),
						Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
						memberReferencePath,
						associationEnd
					)
				)
			);
	}

	private void enterDataTypePropertyReference(
		@Nonnull AntlrMemberReferencePath memberReferencePath,
		@Nonnull DataTypePropertyReferenceContext dataTypePropertyReferenceContext
	)
	{
		memberReferencePath.enterDataTypePropertyReference(
			new AntlrDataTypePropertyReference(
				dataTypePropertyReferenceContext,
				Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
				memberReferencePath
			)
		);
	}

	@Nonnull
	private static AntlrDataTypeProperty<?> resolveMemberReference(
		@Nonnull AntlrClass startClass,
		@Nonnull List<AssociationEndReferenceContext> associationEndReferenceContexts,
		@Nonnull DataTypePropertyReferenceContext dataTypePropertyReferenceContext,
		@Nonnull MutableList<AntlrAssociationEnd> associationEnds
	)
	{
		AntlrClass currentClass = startClass;
		for (AssociationEndReferenceContext associationEndReferenceContext : associationEndReferenceContexts)
		{
			// TODO: Or parameterizedPropertyName?
			String associationEndName = associationEndReferenceContext.identifier().getText();
			AntlrAssociationEnd associationEnd = currentClass.getAssociationEndByName(associationEndName);
			associationEnds.add(associationEnd);
			currentClass = associationEnd.getType();
		}

		String memberName = dataTypePropertyReferenceContext.identifier().getText();
		return currentClass.getDataTypePropertyByName(memberName);
	}

	@Override
	public AbstractAntlrLiteralValue visitLiteral(LiteralContext ctx)
	{
		return this.getAntlrLiteralValue(ctx, this.expressionValueOwner);
	}
}
