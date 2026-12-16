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

/**
 * A phase that, on leaving each data type property that has the {@code id} modifier and no {@code key} modifier, splices a generated {@code key} modifier into the property.
 */
public class DataTypePropertyModifierInferencePhase
	extends AbstractCompilerPhase
{
	public DataTypePropertyModifierInferencePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Nonnull
	@Override
	public String getName()
	{
		return "Id modifier";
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
		if (dataTypeProperty == null || dataTypeProperty.isKey())
		{
			return;
		}

		dataTypeProperty
			.getModifiers()
			.detectOptional(AntlrModifier::isId)
			.ifPresent((idModifier) -> this.runCompilerMacro(dataTypeProperty.getElementContext(), idModifier));
	}

	private void runCompilerMacro(ParserRuleContext inPlaceContext, AntlrModifier idModifier)
	{
		ParseTreeListener compilerPhase = new PropertyPhase(this.compilerState);

		this.compilerState.runInPlaceCompilerMacro(
			idModifier,
			this,
			"key",
			KlassParser::dataTypePropertyModifier,
			inPlaceContext,
			compilerPhase
		);
	}
}
