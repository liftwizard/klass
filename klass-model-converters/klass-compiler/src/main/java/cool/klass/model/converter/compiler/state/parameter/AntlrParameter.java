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

package cool.klass.model.converter.compiler.state.parameter;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.SentinelContexts;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrDataTypeReference;
import cool.klass.model.converter.compiler.state.AntlrIdentifierElement;
import cool.klass.model.converter.compiler.state.AntlrMultiplicity;
import cool.klass.model.converter.compiler.state.AntlrMultiplicityOwner;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.AntlrParameterizedProperty;
import cool.klass.model.meta.domain.api.DataType.DataTypeGetter;
import cool.klass.model.meta.domain.parameter.ParameterImpl.ParameterBuilder;
import cool.klass.model.meta.grammar.KlassParser.EnumerationParameterDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;

// TODO: Specific subclasses for the specific antlr context types
public abstract class AntlrParameter
	extends AntlrIdentifierElement
	implements AntlrMultiplicityOwner
{
	public static final AntlrParameter AMBIGUOUS = new AntlrParameter(
		SentinelContexts.AMBIGUOUS.parameterDeclaration(),
		-1,
		AntlrParameterizedProperty.AMBIGUOUS
	)
	{
		@Nonnull
		@Override
		public IdentifierContext getNameContext()
		{
			return SentinelContexts.AMBIGUOUS.parameterDeclaration().identifier();
		}

		@Override
		public String toString()
		{
			return "Ambiguous parameter";
		}
	};

	public static final AntlrParameter NOT_FOUND = new AntlrParameter(
		SentinelContexts.NOT_FOUND.parameterDeclaration(),
		-1,
		AntlrParameterizedProperty.AMBIGUOUS
	)
	{
		@Nonnull
		@Override
		public IdentifierContext getNameContext()
		{
			return SentinelContexts.NOT_FOUND.parameterDeclaration().identifier();
		}

		@Override
		public String toString()
		{
			return "Not found parameter";
		}
	};

	@Nonnull
	private final AntlrParameterOwner parameterOwner;

	// TODO: Factor modifiers into type checking
	private final MutableList<AntlrModifier> modifiers = Lists.mutable.empty();

	@Nullable
	private AntlrMultiplicity multiplicity;

	private AntlrDataTypeReference<?> dataTypeReference;

	@Nullable
	private ParameterBuilder elementBuilder;

	protected AntlrParameter(
		@Nonnull ParserRuleContext elementContext,
		int ordinal,
		@Nonnull AntlrParameterOwner parameterOwner
	)
	{
		super(elementContext, ordinal);
		this.parameterOwner = Objects.requireNonNull(parameterOwner);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.parameterOwner);
	}

	@Override
	public TokenRange getContextBefore()
	{
		return this.getEntireContext();
	}

	@Override
	protected Pattern getNamePattern()
	{
		return MEMBER_NAME_PATTERN;
	}

	public int getNumModifiers()
	{
		return this.modifiers.size();
	}

	@Override
	public void enterMultiplicity(@Nonnull AntlrMultiplicity multiplicity)
	{
		if (this.multiplicity != null)
		{
			throw new IllegalStateException();
		}
		this.multiplicity = Objects.requireNonNull(multiplicity);
	}

	public void enterModifier(AntlrModifier modifier)
	{
		this.modifiers.add(modifier);
	}

	// <editor-fold desc="Report Compiler Errors">
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportNameErrors(compilerAnnotationHolder);
		this.reportTypeErrors(compilerAnnotationHolder);
	}

	private void reportTypeErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.dataTypeReference.getReferencedDeclaration().isNotFound())
		{
			return;
		}

		var elementContext = (EnumerationParameterDeclarationContext) this.getElementContext();
		EnumerationReferenceContext offendingToken = elementContext.enumerationReference();
		String message = String.format("Cannot find enumeration '%s'.", offendingToken.getText());
		compilerAnnotationHolder.add("ERR_ENM_PAR", message, this, offendingToken);
	}

	// </editor-fold>

	public void enterDataTypeReference(@Nonnull AntlrDataTypeReference<?> dataTypeReference)
	{
		if (this.dataTypeReference != null)
		{
			throw new AssertionError();
		}
		this.dataTypeReference = Objects.requireNonNull(dataTypeReference);
	}

	@Nonnull
	public AntlrDataTypeReference<?> getDataTypeReference()
	{
		return this.dataTypeReference;
	}

	@Nonnull
	public ParameterBuilder build()
	{
		if (this.elementBuilder != null)
		{
			throw new IllegalStateException();
		}
		this.elementBuilder = new ParameterBuilder(
			this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getNameContext(),
			// TODO: Fuller interface hierarchy with AntlrType, AntlrDataType, etc.
			(DataTypeGetter) this.dataTypeReference.getReferencedDeclaration().getElementBuilder(),
			this.multiplicity.getMultiplicity()
		);
		return this.elementBuilder;
	}

	@Override
	@Nonnull
	public ParameterBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.elementBuilder);
	}
}
