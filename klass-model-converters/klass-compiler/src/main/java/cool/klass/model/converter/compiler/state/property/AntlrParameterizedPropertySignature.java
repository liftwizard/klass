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

package cool.klass.model.converter.compiler.state.property;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrClassifierReferenceOwner;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrInterface;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.meta.grammar.KlassParser.ParameterizedPropertySignatureContext;

// TODO: Model the name, parameters, multiplicity and modifiers of a parameterized property signature, report their errors, and build it into the domain model.
public class AntlrParameterizedPropertySignature
	extends AntlrElement
	implements AntlrClassifierReferenceOwner
{
	@Nonnull
	private final AntlrInterface owningInterface;

	private AntlrClassifierReference classifierReference;

	public AntlrParameterizedPropertySignature(
		@Nonnull ParameterizedPropertySignatureContext elementContext,
		@Nonnull AntlrInterface owningInterface
	)
	{
		super(elementContext);
		this.owningInterface = Objects.requireNonNull(owningInterface);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningInterface);
	}

	@Override
	public boolean isContext()
	{
		return true;
	}

	@Override
	public TokenRange getContextBefore()
	{
		return this.getEntireContext();
	}

	@Override
	public void enterClassifierReference(@Nonnull AntlrClassifierReference classifierReference)
	{
		if (this.classifierReference != null)
		{
			throw new AssertionError();
		}
		this.classifierReference = Objects.requireNonNull(classifierReference);
	}

	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.classifierReference.getReferencedDeclaration().isNotFound())
		{
			return;
		}

		String message = String.format(
			"Cannot find classifier '%s'.",
			this.classifierReference.getElementContext().getText()
		);
		compilerAnnotationHolder.add("ERR_REF_TYP", message, this.classifierReference);
	}
}
