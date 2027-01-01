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

package cool.klass.model.converter.compiler.state.store;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrNamedElement;
import cool.klass.model.converter.compiler.state.AntlrReference;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.meta.grammar.KlassParser.PropertyMapContext;

public class AntlrPropertyMap
	extends AntlrNamedElement
	implements AntlrReference<AntlrDataTypeProperty<?>>
{
	@Nonnull
	private final AntlrClassMap owningClassMap;

	@Nonnull
	private final AntlrColumnReference columnReference;

	public AntlrPropertyMap(
		@Nonnull PropertyMapContext elementContext,
		int ordinal,
		@Nonnull AntlrClassMap owningClassMap
	)
	{
		super(elementContext, ordinal, elementContext.dataTypePropertyReference());
		this.owningClassMap = Objects.requireNonNull(owningClassMap);
		this.columnReference = new AntlrColumnReference(
			elementContext.columnReference(),
			this,
			owningClassMap.getTableReference()
		);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningClassMap);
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
	protected Pattern getNamePattern()
	{
		return MEMBER_NAME_PATTERN;
	}

	@Nonnull
	public AntlrColumnReference getColumnReference()
	{
		return this.columnReference;
	}

	@Nonnull
	@Override
	public AntlrDataTypeProperty<?> getReferencedDeclaration()
	{
		return this.owningClassMap.getReferencedDeclaration().getDataTypePropertyByName(this.getName());
	}
}
