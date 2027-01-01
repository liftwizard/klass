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

import java.util.LinkedHashMap;
import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.meta.domain.EnumerationImpl.EnumerationBuilder;
import cool.klass.model.meta.domain.EnumerationLiteralImpl.EnumerationLiteralBuilder;
import cool.klass.model.meta.grammar.KlassParser.EnumerationBlockContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

public class AntlrEnumeration
	extends AntlrPackageableElement
	implements AntlrType, AntlrTopLevelElement
{
	// <editor-fold desc="AMBIGUOUS">
	public static final AntlrEnumeration AMBIGUOUS = new AntlrEnumeration(
		new EnumerationDeclarationContext(AMBIGUOUS_PARENT, -1),
		AntlrCompilationUnit.AMBIGUOUS,
		-1
	)
	{
		@Nonnull
		@Override
		public IdentifierContext getNameContext()
		{
			return AMBIGUOUS_IDENTIFIER_CONTEXT;
		}

		@Override
		public String toString()
		{
			return AntlrEnumeration.class.getSimpleName() + ".AMBIGUOUS";
		}
	};
	// </editor-fold>

	// <editor-fold desc="NOT_FOUND">
	public static final AntlrEnumeration NOT_FOUND = new AntlrEnumeration(
		new EnumerationDeclarationContext(NOT_FOUND_PARENT, -1),
		AntlrCompilationUnit.NOT_FOUND,
		-1
	)
	{
		@Nonnull
		@Override
		public IdentifierContext getNameContext()
		{
			return NOT_FOUND_IDENTIFIER_CONTEXT;
		}

		@Override
		public String toString()
		{
			return AntlrEnumeration.class.getSimpleName() + ".NOT_FOUND";
		}
	};
	// </editor-fold>

	private final MutableList<AntlrEnumerationLiteral> enumerationLiterals = Lists.mutable.empty();
	private final MutableOrderedMap<String, AntlrEnumerationLiteral> enumerationLiteralsByName =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());

	private EnumerationBuilder enumerationBuilder;

	public AntlrEnumeration(
		@Nonnull EnumerationDeclarationContext elementContext,
		@Nonnull AntlrCompilationUnit compilationUnitState,
		int ordinal
	)
	{
		super(elementContext, compilationUnitState, ordinal);
	}

	public int getNumLiterals()
	{
		return this.enumerationLiterals.size();
	}

	public void enterEnumerationLiteral(@Nonnull AntlrEnumerationLiteral enumerationLiteral)
	{
		this.enumerationLiterals.add(enumerationLiteral);
		this.enumerationLiteralsByName.compute(enumerationLiteral.getName(), (name, builder) ->
			builder == null ? enumerationLiteral : AntlrEnumerationLiteral.AMBIGUOUS
		);
	}

	public AntlrEnumerationLiteral getEnumerationLiteralByName(String name)
	{
		return this.enumerationLiteralsByName.getIfAbsentValue(name, AntlrEnumerationLiteral.NOT_FOUND);
	}

	public EnumerationBuilder build()
	{
		if (this.enumerationBuilder != null)
		{
			throw new IllegalStateException();
		}

		this.enumerationBuilder = new EnumerationBuilder(
			this.getElementContext(),
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getElementContext().identifier(),
			this.getPackageName()
		);

		ImmutableList<EnumerationLiteralBuilder> enumerationLiteralBuilders = this.enumerationLiterals
			.collect(AntlrEnumerationLiteral::build)
			.toImmutable();

		this.enumerationBuilder.setEnumerationLiteralBuilders(enumerationLiteralBuilders);
		return this.enumerationBuilder;
	}

	@Nonnull
	@Override
	public IdentifierContext getNameContext()
	{
		return this.getElementContext().identifier();
	}

	@Nonnull
	@Override
	public EnumerationDeclarationContext getElementContext()
	{
		return (EnumerationDeclarationContext) super.getElementContext();
	}

	@Override
	public EnumerationBlockContext getBlockContext()
	{
		return this.getElementContext().enumerationBlock();
	}

	@Nonnull
	@Override
	public EnumerationBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.enumerationBuilder);
	}

	// <editor-fold desc="Report Compiler Errors">
	@Override
	public void reportNameErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		super.reportNameErrors(compilerAnnotationHolder);
		this.enumerationLiterals.forEachWith(AntlrEnumerationLiteral::reportNameErrors, compilerAnnotationHolder);
	}

	@Override
	public void reportErrors(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.logDuplicateLiteralNames(compilerAnnotationHolder);
		this.logDuplicateStoredValues(compilerAnnotationHolder);
	}

	// </editor-fold>

	public void logDuplicateLiteralNames(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.enumerationLiterals.groupBy(AntlrNamedElement::getName).forEachKeyMultiValues((name, literalsWithName) ->
		{
			if (literalsWithName.size() > 1)
			{
				ImmutableList<AntlrEnumerationLiteral> duplicates = Lists.immutable.withAll(literalsWithName);
				compilerAnnotationHolder.add(
					"ERR_DUP_ENM",
					"Duplicate enumeration literal: '%s'.".formatted(name),
					duplicates.getFirst(),
					duplicates.flatCollect(IAntlrElement::getSurroundingElements).distinct(),
					duplicates.collect(AntlrNamedElement::getNameContext)
				);
			}
		});
	}

	private void logDuplicateStoredValues(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.enumerationLiterals
			.groupBy(AntlrEnumerationLiteral::getStoredValue)
			.forEachKeyMultiValues((storedValue, literalsWithStoredValue) ->
			{
				ImmutableList<AntlrEnumerationLiteral> duplicates = Lists.immutable.withAll(literalsWithStoredValue);
				int numPrettyNames = duplicates.count((each) -> each.getPrettyName().isPresent());
				// Literals that clash only because they have the same name are reported by logDuplicateLiteralNames
				if (numPrettyNames <= 1 && duplicates.collect(AntlrNamedElement::getName).distinct().size() == 1)
				{
					return;
				}

				String message =
					numPrettyNames == duplicates.size() ?
						"Duplicate enumeration pretty name: '%s'." :
						"Enumeration pretty name '%s' is also the name of another literal.";
				compilerAnnotationHolder.add(
					"ERR_DUP_LIT",
					message.formatted(storedValue),
					duplicates.getFirst(),
					duplicates.flatCollect(IAntlrElement::getSurroundingElements).distinct(),
					duplicates.collect(AntlrEnumerationLiteral::getStoredValueContext)
				);
			});
	}

	@Override
	public String toString()
	{
		return String.format("%s.%s", this.getPackageName(), this.getName());
	}

	@Override
	public EnumerationBuilder getTypeGetter()
	{
		return Objects.requireNonNull(this.enumerationBuilder);
	}
}
