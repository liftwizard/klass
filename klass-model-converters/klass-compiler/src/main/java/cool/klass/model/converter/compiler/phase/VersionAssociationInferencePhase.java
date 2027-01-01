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

import com.google.common.base.CaseFormat;
import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.AntlrProperty;
import cool.klass.model.converter.compiler.state.property.AntlrReferenceProperty;
import cool.klass.model.meta.grammar.KlassParser;
import cool.klass.model.meta.grammar.KlassParser.ClassifierModifierContext;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class VersionAssociationInferencePhase
	extends AbstractCompilerPhase
{
	public VersionAssociationInferencePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Nonnull
	@Override
	public String getName()
	{
		return "Version association";
	}

	@Override
	public void enterClassifierModifier(@Nonnull ClassifierModifierContext ctx)
	{
		super.enterClassifierModifier(ctx);
		String modifierText = ctx.getText();
		if (!"versioned".equals(modifierText))
		{
			return;
		}

		AntlrClass klass = this.compilerState.getCompilerWalk().getKlass();
		boolean hasVersion = klass
			.getAllProperties()
			.selectInstancesOf(AntlrReferenceProperty.class)
			.asLazy()
			.anySatisfy(AntlrReferenceProperty::isVersion);
		if (hasVersion || klass.hasVersionedSuperClass())
		{
			return;
		}

		AntlrClass versionClass = this.compilerState.getDomainModel().getClassByName(klass.getName() + "Version");
		ImmutableList<AntlrDataTypeProperty<?>> allKeyProperties = klass.getAllKeyProperties();
		boolean versionHasKeyProperties = allKeyProperties.noneSatisfy((property) ->
			versionClass.getDataTypePropertyByName(property.getName()).isNotFound()
		);

		AntlrModifier classifierModifierState = this.compilerState.getCompilerWalk().getClassifierModifier();
		String klassSourceCode = this.getSourceCode(
			versionHasKeyProperties ? allKeyProperties : Lists.immutable.empty()
		);

		ImmutableList<ParseTreeListener> compilerPhases = Lists.immutable.with(
			new CompilationUnitPhase(this.compilerState),
			new TopLevelElementsPhase(this.compilerState),
			new AssociationPhase(this.compilerState)
		);

		this.compilerState.runRootCompilerMacro(
			classifierModifierState,
			this,
			klassSourceCode,
			KlassParser::compilationUnit,
			compilerPhases
		);
	}

	@Nonnull
	private String getSourceCode(@Nonnull ImmutableList<AntlrDataTypeProperty<?>> keyProperties)
	{
		AntlrClass klass = this.compilerState.getCompilerWalk().getKlass();
		String className = klass.getName();

		String relationshipKeyClauses = keyProperties
			.collect(AntlrProperty::getName)
			.collect((each) -> "this." + each + " == " + className + "Version." + each)
			.makeString("\n        && ");

		String associationEndName = CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_CAMEL, className);

		// language=Klass
		return (
			"" +
			"package " +
			klass.getPackageName() +
			"\n" +
			"\n" +
			"association " +
			className +
			"HasVersion\n" +
			"{\n" +
			"    " +
			associationEndName +
			": " +
			className +
			"[1..1];\n" +
			"    version: " +
			className +
			"Version[1..1] owned version;\n" +
			(keyProperties.isEmpty() ? "" : "\n    relationship " + relationshipKeyClauses + "\n") +
			"}\n"
		);
	}
}
