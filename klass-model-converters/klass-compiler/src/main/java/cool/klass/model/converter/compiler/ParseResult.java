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

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.parser.RecoveredParseTreeWalker;
import cool.klass.model.converter.compiler.parser.SyntaxError;
import cool.klass.model.converter.compiler.parser.SyntaxErrorListener;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.token.categorizing.parser.ParserBasedTokenCategorizer;
import cool.klass.model.meta.grammar.KlassParser;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public record ParseResult(ImmutableList<CompilationUnit> compilationUnits, ImmutableList<SyntaxError> syntaxErrors)
{
	@Nonnull
	public static ParseResult createFromFile(int ordinal, @Nonnull File file)
	{
		String sourceCodeText = ParseResult.slurp(file);
		String sourceName = file.getAbsolutePath();
		return ParseResult.createFromText(ordinal, Optional.empty(), sourceName, sourceCodeText);
	}

	@Nonnull
	public static ParseResult createFromClasspathLocation(
		int ordinal,
		@Nonnull String classpathLocation,
		@Nonnull ClassLoader classLoader
	)
	{
		String sourceCodeText = ParseResult.slurp(classpathLocation, classLoader);
		URL resource = classLoader.getResource(classpathLocation);
		String file = resource.getFile();
		String sourceName = classpathLocation.contains("jar!/") ? classpathLocation : file;
		return ParseResult.createFromText(ordinal, Optional.empty(), sourceName, sourceCodeText);
	}

	@Nonnull
	public static ParseResult createFromClasspathLocation(int ordinal, @Nonnull String classpathLocation)
	{
		return ParseResult.createFromClasspathLocation(ordinal, classpathLocation, ParseResult.class.getClassLoader());
	}

	@Nonnull
	private static String slurp(File file)
	{
		try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8).useDelimiter("\\A"))
		{
			return scanner.hasNext() ? scanner.next() : "";
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	@Nonnull
	private static String slurp(@Nonnull String classpathLocation, @Nonnull ClassLoader classLoader)
	{
		InputStream inputStream = classLoader.getResourceAsStream(classpathLocation);
		Objects.requireNonNull(inputStream);
		return ParseResult.slurp(inputStream);
	}

	@Nonnull
	private static String slurp(@Nonnull InputStream inputStream)
	{
		try (Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8).useDelimiter("\\A"))
		{
			return scanner.hasNext() ? scanner.next() : "";
		}
	}

	@Nonnull
	public static ParseResult createFromText(
		int ordinal,
		@Nonnull Optional<AntlrElement> macroElement,
		@Nonnull String sourceName,
		@Nonnull String sourceCodeText
	)
	{
		var syntaxErrorListener = new SyntaxErrorListener();
		CompilationUnit compilationUnit = CompilationUnit.parse(
			ordinal,
			Lists.immutable.fromStream(macroElement.stream()),
			Optional.empty(),
			sourceName,
			sourceCodeText,
			KlassParser::compilationUnit,
			syntaxErrorListener
		);
		return syntaxErrorListener
			.getFirstSyntaxError(compilationUnit)
			.map((syntaxError) -> new ParseResult(Lists.immutable.empty(), Lists.immutable.with(syntaxError)))
			.orElseGet(() -> new ParseResult(Lists.immutable.with(compilationUnit), Lists.immutable.empty()));
	}

	public static ParseResult combine(RichIterable<ParseResult> parseResults)
	{
		return new ParseResult(
			parseResults.flatCollect(ParseResult::compilationUnits).toImmutableList(),
			parseResults.flatCollect(ParseResult::syntaxErrors).toImmutableList()
		);
	}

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
			parserBasedTokenCategorizer.categorizeUnmatchedTokens(
				syntaxError.compilationUnit().getTokenStream().getTokens()
			);
		}
		return new CompilationResult(compilerAnnotationHolder.getCompilerAnnotations(), Optional.empty());
	}
}
