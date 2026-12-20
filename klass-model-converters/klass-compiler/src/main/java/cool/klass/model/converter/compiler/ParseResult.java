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

import java.util.Optional;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.parser.RecoveredParseTreeWalker;
import cool.klass.model.converter.compiler.parser.SyntaxError;
import cool.klass.model.converter.compiler.token.categorizing.parser.ParserBasedTokenCategorizer;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public record ParseResult(ImmutableList<CompilationUnit> compilationUnits, ImmutableList<SyntaxError> syntaxErrors)
{
	public static ParseResult combine(RichIterable<ParseResult> parseResults)
	{
		return new ParseResult(
			parseResults.flatCollect(ParseResult::compilationUnits).toImmutableList(),
			parseResults.flatCollect(ParseResult::syntaxErrors).toImmutableList()
		);
	}

	/**
	 * Compiles the source files, or reports only their syntax errors if there are any, because the compiler phases need complete parse trees.
	 */
	public CompilationResult compile()
	{
		return this.syntaxErrors.isEmpty() ?
			new KlassCompiler(this.compilationUnits).compile() :
			this.getSyntaxErrorResult();
	}

	private CompilationResult getSyntaxErrorResult()
	{
		var compilerAnnotationHolder = new CompilerAnnotationHolder(Lists.immutable.empty());
		var parserBasedTokenCategorizer = new ParserBasedTokenCategorizer(true);
		var parseTreeWalker = new RecoveredParseTreeWalker();
		for (SyntaxError syntaxError : this.syntaxErrors)
		{
			compilerAnnotationHolder.addSyntaxError(syntaxError);
			parseTreeWalker.walk(parserBasedTokenCategorizer, syntaxError.compilationUnit().getParserContext());
		}
		return new CompilationResult(compilerAnnotationHolder.getCompilerAnnotations(), Optional.empty());
	}
}
