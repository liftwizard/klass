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
import javax.annotation.OverridingMethodsMustInvokeSuper;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.meta.grammar.KlassParser;
import cool.klass.model.meta.grammar.KlassParser.EnumerationPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.PrimitivePropertyContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.ImmutableMap;

/**
 * A phase that, on leaving each data type property, splices a generated modifier into the property for each modifier implied by its modifiers but not written, such as {@code key} for {@code id}.
 */
public class DataTypePropertyModifierInferencePhase
	extends AbstractCompilerPhase
{
	/**
	 * The modifiers that each modifier implies on a data type property, in the order they are inferred when not written.
	 */
	private static final ImmutableMap<String, ImmutableList<String>> IMPLIED_MODIFIER_KEYWORDS = Maps.immutable.of(
		"id",
		Lists.immutable.with("key"),
		"createdBy",
		Lists.immutable.with("userId", "final", "private"),
		"lastUpdatedBy",
		Lists.immutable.with("userId", "private"),
		"createdOn",
		Lists.immutable.with("final")
	);

	public DataTypePropertyModifierInferencePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Nonnull
	@Override
	public String getName()
	{
		return "Implied modifier";
	}

	@Override
	@OverridingMethodsMustInvokeSuper
	public void exitPrimitiveProperty(@Nonnull PrimitivePropertyContext ctx)
	{
		this.runCompilerMacro();
		super.exitPrimitiveProperty(ctx);
	}

	@Override
	@OverridingMethodsMustInvokeSuper
	public void exitEnumerationProperty(@Nonnull EnumerationPropertyContext ctx)
	{
		this.runCompilerMacro();
		super.exitEnumerationProperty(ctx);
	}

	private void runCompilerMacro()
	{
		AntlrDataTypeProperty<?> dataTypeProperty = this.compilerState.getCompilerWalk().getDataTypeProperty();
		if (dataTypeProperty == null)
		{
			return;
		}

		for (AntlrModifier modifier : dataTypeProperty.getModifiers().toImmutable())
		{
			for (String impliedKeyword : DataTypePropertyModifierInferencePhase.getImpliedModifierKeywords(
				modifier.getKeyword()
			))
			{
				if (dataTypeProperty.getModifiersByName(impliedKeyword).isEmpty())
				{
					this.runCompilerMacro(dataTypeProperty.getElementContext(), modifier, impliedKeyword);
				}
			}
		}
	}

	private void runCompilerMacro(ParserRuleContext inPlaceContext, AntlrModifier modifier, String impliedKeyword)
	{
		ParseTreeListener compilerPhase = new PropertyPhase(this.compilerState);

		this.compilerState.runInPlaceCompilerMacro(
			modifier,
			this,
			impliedKeyword,
			KlassParser::dataTypePropertyModifier,
			inPlaceContext,
			compilerPhase
		);
	}

	@Nonnull
	public static ImmutableList<String> getImpliedModifierKeywords(@Nonnull String keyword)
	{
		return IMPLIED_MODIFIER_KEYWORDS.getIfAbsentValue(keyword, Lists.immutable.empty());
	}
}
