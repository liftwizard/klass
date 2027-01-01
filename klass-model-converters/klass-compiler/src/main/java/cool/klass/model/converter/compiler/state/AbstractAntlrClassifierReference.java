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

package cool.klass.model.converter.compiler.state;

import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public abstract class AbstractAntlrClassifierReference<
		ContextType extends ParserRuleContext,
		OwnerType extends IAntlrElement,
		ClassifierType extends AntlrClassifier
	>
	extends AntlrElement
	implements AntlrReference<ClassifierType>
{
	@Nonnull
	protected final OwnerType owner;

	@Nonnull
	private final ClassifierType classifier;

	@Nonnull
	private final String notFoundAnnotationCode;

	protected AbstractAntlrClassifierReference(
		@Nonnull ContextType elementContext,
		@Nonnull OwnerType owner,
		@Nonnull ClassifierType classifier,
		@Nonnull String notFoundAnnotationCode
	)
	{
		super(elementContext);
		this.owner = Objects.requireNonNull(owner);
		this.classifier = Objects.requireNonNull(classifier);
		this.notFoundAnnotationCode = Objects.requireNonNull(notFoundAnnotationCode);
	}

	@Nonnull
	protected abstract String getReferencedKind();

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owner);
	}

	@Nonnull
	@Override
	public ClassifierType getReferencedDeclaration()
	{
		return this.classifier;
	}

	@Nonnull
	public ImmutableList<IAntlrElement> getPathTo(@Nonnull AntlrClassifier owningClassifier)
	{
		return this.classifier == owningClassifier ?
			Lists.immutable.with(this) :
			Lists.immutable
				.<IAntlrElement>with(this, this.classifier)
				.newWithAll(this.classifier.getInheritancePathTo(owningClassifier));
	}

	@Override
	public void reportNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format(
			"Cannot find %s '%s'.",
			this.getReferencedKind(),
			this.getElementContext().getText()
		);
		compilerAnnotationHolder.add(this.notFoundAnnotationCode, message, this);
	}
}
