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

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.validation.AbstractAntlrPropertyValidation;
import cool.klass.model.meta.grammar.KlassParser;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndContext;
import cool.klass.model.meta.grammar.KlassParser.ClassifierModifierContext;
import cool.klass.model.meta.grammar.KlassParser.CompilationUnitContext;
import cool.klass.model.meta.grammar.KlassParser.TopLevelDeclarationContext;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.impl.utility.ListIterate;

public class VersionClassInferencePhase
	extends AbstractCompilerPhase
{
	public VersionClassInferencePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Nonnull
	@Override
	public String getName()
	{
		return "Version class";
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
		if (this.compilerState.getCompilerWalk().getKlass().hasVersionedSuperClass() || this.isVersionClassDeclared())
		{
			return;
		}

		String klassSourceCode = this.getSourceCode();

		AntlrModifier classifierModifierState = this.compilerState.getCompilerWalk().getClassifierModifier();

		ImmutableList<ParseTreeListener> compilerPhases = Lists.immutable.with(
			new CompilationUnitPhase(this.compilerState),
			new TopLevelElementsPhase(this.compilerState),
			new ClassifierPhase(this.compilerState),
			new PropertyPhase(this.compilerState)
		);

		this.compilerState.runRootCompilerMacro(
			classifierModifierState,
			this,
			klassSourceCode,
			KlassParser::compilationUnit,
			compilerPhases
		);
	}

	private boolean isVersionClassDeclared()
	{
		String className = this.compilerState.getCompilerWalk().getKlass().getName();
		String versionClassName = className + "Version";
		if (this.compilerState.getDomainModel().getClassByName(versionClassName) != AntlrClass.NOT_FOUND)
		{
			return true;
		}

		// Associations don't exist yet, because they can refer to the class that this macro adds
		return this.compilerState
			.getCompilerInput()
			.getCompilationUnits()
			.collect(CompilationUnit::getParserContext)
			.selectInstancesOf(CompilationUnitContext.class)
			.flatCollect(CompilationUnitContext::topLevelDeclaration)
			.collect(TopLevelDeclarationContext::associationDeclaration)
			.select(Objects::nonNull)
			.collect((association) -> association.associationBlock().associationBody().associationEnd())
			.select((associationEnds) -> associationEnds.size() == 2)
			.anySatisfy(
				(associationEnds) ->
					VersionClassInferencePhase.isOtherVersion(
						associationEnds.getFirst(),
						associationEnds.get(1),
						className,
						versionClassName
					) ||
					VersionClassInferencePhase.isOtherVersion(
						associationEnds.get(1),
						associationEnds.getFirst(),
						className,
						versionClassName
					)
			);
	}

	private static boolean isOtherVersion(
		AssociationEndContext versionedEnd,
		AssociationEndContext versionEnd,
		String className,
		String versionClassName
	)
	{
		return (
			versionedEnd.classReference().getText().equals(className) &&
			!versionEnd.classReference().getText().equals(versionClassName) &&
			ListIterate.anySatisfy(versionEnd.associationEndModifier(), (modifier) ->
				"version".equals(modifier.getText())
			)
		);
	}

	@Nonnull
	private String getSourceCode()
	{
		AntlrClass klass = this.compilerState.getCompilerWalk().getKlass();
		String propertySourceCode = klass
			.getAllDataTypeProperties()
			.select((property) -> property.isKey() || property.isValid() || property.isSystem() || property.isAudit())
			.collect(this::getSourceCode)
			.collect((each) -> String.format("    %s%n", each))
			.makeString("");

		AntlrModifier auditedModifier = klass.getModifierByName("audited");
		String auditedSourceCode = auditedModifier.isNotFound() ? "" : " audited";

		// TODO: If main class is transient, version should also be transient, so copy classifier modifiers
		// language=Klass
		return (
			"package " +
			klass.getPackageName() +
			"\n" +
			"\n" +
			"class " +
			klass.getName() +
			"Version systemTemporal" +
			auditedSourceCode +
			"\n" +
			"{\n" +
			propertySourceCode +
			"    number: Integer version;\n" +
			"}\n"
		);
	}

	private String getSourceCode(@Nonnull AntlrDataTypeProperty<?> dataTypeProperty)
	{
		String isOptionalString = dataTypeProperty.isOptional() ? "?" : "";

		ListIterable<AntlrModifier> modifiers = dataTypeProperty.getModifiers().reject(AntlrModifier::isId);
		String modifierSourceCode = modifiers.isEmpty() ?
			"" :
			modifiers.collect(AntlrModifier::getKeyword).makeString(" ", " ", "");

		ListIterable<AbstractAntlrPropertyValidation> validations = dataTypeProperty.getValidations();
		String validationSourceCode = validations.isEmpty() ? "" : validations.makeString(" ", " ", "");

		return String.format(
			"%s: %s%s%s%s;",
			dataTypeProperty.getName(),
			dataTypeProperty.getType().getName(),
			isOptionalString,
			modifierSourceCode,
			validationSourceCode
		);
	}
}
