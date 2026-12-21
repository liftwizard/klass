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

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;

public class AntlrClassReference
	extends AntlrClassifierReference
{
	public AntlrClassReference(
		@Nonnull ClassReferenceContext classReferenceContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		@Nonnull AntlrClassReferenceOwner classReferenceOwner,
		@Nonnull AntlrClass klass
	)
	{
		super(classReferenceContext, compilationUnit, classReferenceOwner, klass);
	}

	public AntlrClassReference(
		@Nonnull ClassReferenceContext classReferenceContext,
		@Nonnull Optional<CompilationUnit> compilationUnit,
		@Nonnull AntlrClass subClass,
		@Nonnull AntlrClass superClass
	)
	{
		super(classReferenceContext, compilationUnit, subClass, superClass);
	}

	@Nonnull
	@Override
	public ClassReferenceContext getElementContext()
	{
		return (ClassReferenceContext) super.getElementContext();
	}

	@Nonnull
	public AntlrClass getKlass()
	{
		return (AntlrClass) this.getClassifier();
	}
}
