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

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.meta.grammar.KlassParser.ClassifierReferenceContext;

public class AntlrClassifierReference
	extends AbstractAntlrClassifierReference<ClassifierReferenceContext, AntlrClassifierReferenceOwner, AntlrClassifier>
{
	public AntlrClassifierReference(
		@Nonnull ClassifierReferenceContext classifierReferenceContext,
		@Nonnull AntlrClassifierReferenceOwner classifierReferenceOwner,
		@Nonnull AntlrClassifier classifier,
		@Nonnull String notFoundAnnotationCode
	)
	{
		super(classifierReferenceContext, classifierReferenceOwner, classifier, notFoundAnnotationCode);
	}

	@Nonnull
	@Override
	protected String getReferencedKind()
	{
		return "classifier";
	}

	@Override
	public void reportForwardReference(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.owner.reportForwardReference(compilerAnnotationHolder, this);
	}
}
