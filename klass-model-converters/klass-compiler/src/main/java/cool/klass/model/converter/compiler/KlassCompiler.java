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

package cool.klass.model.converter.compiler;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import javax.annotation.Nonnull;

import com.google.common.base.Stopwatch;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotation;
import cool.klass.model.converter.compiler.parser.RuleOnlyParseTreeWalker;
import cool.klass.model.converter.compiler.phase.AggregationPhase;
import cool.klass.model.converter.compiler.phase.AssociationEndModifierInferencePhase;
import cool.klass.model.converter.compiler.phase.AssociationPhase;
import cool.klass.model.converter.compiler.phase.AuditAssociationInferencePhase;
import cool.klass.model.converter.compiler.phase.AuditPropertyInferencePhase;
import cool.klass.model.converter.compiler.phase.CircularInheritancePhase;
import cool.klass.model.converter.compiler.phase.ClassReferencePhase;
import cool.klass.model.converter.compiler.phase.ClassTemporalPropertyInferencePhase;
import cool.klass.model.converter.compiler.phase.ClassifierPhase;
import cool.klass.model.converter.compiler.phase.CompilationUnitPhase;
import cool.klass.model.converter.compiler.phase.CriteriaPhase;
import cool.klass.model.converter.compiler.phase.DataTypePropertyModifierInferencePhase;
import cool.klass.model.converter.compiler.phase.DisplayPhase;
import cool.klass.model.converter.compiler.phase.EnumerationsPhase;
import cool.klass.model.converter.compiler.phase.ExpressionValuePhase;
import cool.klass.model.converter.compiler.phase.InheritancePhase;
import cool.klass.model.converter.compiler.phase.KeyAssociationEndModifierInferencePhase;
import cool.klass.model.converter.compiler.phase.ObjectStoragePhase;
import cool.klass.model.converter.compiler.phase.OrderByDirectionInferencePhase;
import cool.klass.model.converter.compiler.phase.OrderByDirectionPhase;
import cool.klass.model.converter.compiler.phase.OrderByPhase;
import cool.klass.model.converter.compiler.phase.ParameterPhase;
import cool.klass.model.converter.compiler.phase.ParameterizedPropertyPhase;
import cool.klass.model.converter.compiler.phase.ProjectionDeclarationPhase;
import cool.klass.model.converter.compiler.phase.ProjectionPhase;
import cool.klass.model.converter.compiler.phase.ProjectionReferencePhase;
import cool.klass.model.converter.compiler.phase.PropertyPhase;
import cool.klass.model.converter.compiler.phase.RelationshipInferencePhase;
import cool.klass.model.converter.compiler.phase.RelationshipPhase;
import cool.klass.model.converter.compiler.phase.ServiceCriteriaInferencePhase;
import cool.klass.model.converter.compiler.phase.ServiceCriteriaPhase;
import cool.klass.model.converter.compiler.phase.ServiceMultiplicityInferencePhase;
import cool.klass.model.converter.compiler.phase.ServiceMultiplicityPhase;
import cool.klass.model.converter.compiler.phase.ServicePhase;
import cool.klass.model.converter.compiler.phase.TopLevelElementsPhase;
import cool.klass.model.converter.compiler.phase.VariableResolutionPhase;
import cool.klass.model.converter.compiler.phase.VersionAssociationInferencePhase;
import cool.klass.model.converter.compiler.phase.VersionClassInferencePhase;
import cool.klass.model.converter.compiler.token.categorizing.parser.ParserBasedTokenCategorizer;
import cool.klass.model.meta.grammar.KlassListener;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KlassCompiler
{
	public static final ImmutableList<Function<CompilerState, KlassListener>> COMPILER_PHASE_BUILDERS =
		Lists.immutable.with(
			CompilationUnitPhase::new,
			TopLevelElementsPhase::new,
			EnumerationsPhase::new,
			ClassifierPhase::new,
			PropertyPhase::new,
			DataTypePropertyModifierInferencePhase::new,
			ParameterizedPropertyPhase::new,
			ClassReferencePhase::new,
			InheritancePhase::new,
			CircularInheritancePhase::new,
			VersionClassInferencePhase::new,
			ClassTemporalPropertyInferencePhase::new,
			AuditPropertyInferencePhase::new,
			AssociationPhase::new,
			AssociationEndModifierInferencePhase::new,
			VersionAssociationInferencePhase::new,
			AuditAssociationInferencePhase::new,
			RelationshipPhase::new,
			RelationshipInferencePhase::new,
			AggregationPhase::new,
			ObjectStoragePhase::new,
			ProjectionDeclarationPhase::new,
			ProjectionPhase::new,
			ServicePhase::new,
			ProjectionReferencePhase::new,
			ServiceMultiplicityPhase::new,
			ServiceMultiplicityInferencePhase::new,
			ParameterPhase::new,
			ServiceCriteriaPhase::new,
			ServiceCriteriaInferencePhase::new,
			OrderByPhase::new,
			DisplayPhase::new,
			CriteriaPhase::new,
			ExpressionValuePhase::new,
			KeyAssociationEndModifierInferencePhase::new,
			VariableResolutionPhase::new,
			OrderByDirectionPhase::new,
			OrderByDirectionInferencePhase::new
		);

	private static final Logger LOGGER = LoggerFactory.getLogger(KlassCompiler.class);

	private final CompilerState compilerState;

	public KlassCompiler(CompilationUnit compilationUnit)
	{
		this(Lists.immutable.with(compilationUnit));
	}

	public KlassCompiler(ImmutableList<CompilationUnit> compilationUnits)
	{
		this.compilerState = new CompilerState(compilationUnits);
	}

	private void executeCompilerPhase(KlassListener compilerPhase)
	{
		Stopwatch stopwatch = Stopwatch.createStarted();

		// Compiler macros may add new compilation units within a compiler phase, so take an immutable copy
		ImmutableList<CompilationUnit> immutableCompilationUnits = this.compilerState
			.getCompilerInput()
			.getCompilationUnits()
			.toImmutable();

		var parseTreeWalker = new RuleOnlyParseTreeWalker();
		for (CompilationUnit compilationUnit : immutableCompilationUnits)
		{
			try
			{
				this.compilerState.getCompilerWalk().assertEmpty();
				parseTreeWalker.walk(compilerPhase, compilationUnit.getParserContext());
				this.compilerState.getCompilerWalk().assertEmpty();
			}
			catch (RuntimeException e)
			{
				String message = "Exception in compiler during phase: %s for compilation unit: %s".formatted(
					compilerPhase.getClass().getSimpleName(),
					compilationUnit.getFullPathSourceName()
				);
				throw new RuntimeException(message, e);
			}
		}

		Stopwatch stopped = stopwatch.stop();
		long sElapsed = stopped.elapsed(TimeUnit.SECONDS);
		long msElapsed = stopped.elapsed(TimeUnit.MILLISECONDS);
		LOGGER.info(
			"Executed compiler phase {} in {}s {}ms.",
			compilerPhase.getClass().getSimpleName(),
			sElapsed,
			msElapsed
		);
	}

	@Nonnull
	public CompilationResult compile()
	{
		ImmutableList<KlassListener> compilerPhases = COMPILER_PHASE_BUILDERS.collectWith(
			Function::apply,
			this.compilerState
		);
		for (KlassListener compilerPhase : compilerPhases)
		{
			this.executeCompilerPhase(compilerPhase);
		}

		CompilerInputState compilerInputState = this.compilerState.getCompilerInput();
		ImmutableList<CompilationUnit> compilationUnits = compilerInputState.getCompilationUnits().toImmutable();
		// No in-place compilation units here: CompilerState.runInPlaceCompilerMacro grafts each macro's parse tree into its surrounding compilation unit, so walking that unit reaches the macro's rules too
		this.categorizeTokens(compilationUnits);

		this.compilerState.reportErrors();
		ImmutableList<CompilerAnnotation> compilerAnnotations = this.compilerState
			.getCompilerAnnotationHolder()
			.getCompilerAnnotations();

		return this.compilerState.getCompilationResult(compilerAnnotations);
	}

	private void categorizeTokens(ImmutableList<CompilationUnit> compilationUnits)
	{
		var listener = new ParserBasedTokenCategorizer();

		// The categorizer only listens to rule events, so it can skip terminals like the compiler phases do
		var parseTreeWalker = new RuleOnlyParseTreeWalker();
		for (CompilationUnit compilationUnit : compilationUnits)
		{
			parseTreeWalker.walk(listener, compilationUnit.getParserContext());
		}
	}
}
