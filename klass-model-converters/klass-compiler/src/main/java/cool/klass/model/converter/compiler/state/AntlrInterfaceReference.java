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
import cool.klass.model.meta.grammar.KlassParser.InterfaceReferenceContext;

public class AntlrInterfaceReference
	extends AbstractAntlrClassifierReference<InterfaceReferenceContext, AntlrInterfaceReferenceOwner, AntlrInterface>
{
	public AntlrInterfaceReference(
		@Nonnull InterfaceReferenceContext interfaceReferenceContext,
		@Nonnull AntlrInterfaceReferenceOwner interfaceReferenceOwner,
		@Nonnull AntlrInterface iface,
		@Nonnull String notFoundAnnotationCode
	)
	{
		super(interfaceReferenceContext, interfaceReferenceOwner, iface, notFoundAnnotationCode);
	}

	@Nonnull
	@Override
	protected String getReferencedKind()
	{
		return "interface";
	}

	@Override
	public void reportForwardReference(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.owner.reportForwardReference(compilerAnnotationHolder, this);
	}
}
