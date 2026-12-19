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

package cool.klass.model.converter.compiler.parser;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.impl.tuple.Tuples;

/**
 * Collects the syntax errors that the parser reports for one source file.
 */
public class SyntaxErrorListener
	extends BaseErrorListener
{
	private final MutableList<Pair<Token, String>> syntaxErrors = Lists.mutable.empty();

	@Override
	public void syntaxError(
		Recognizer<?, ?> recognizer,
		Object offendingSymbol,
		int line,
		int charPositionInLine,
		String msg,
		RecognitionException e
	)
	{
		this.syntaxErrors.add(Tuples.pair((Token) offendingSymbol, msg));
	}

	/**
	 * {@return the first syntax error of the source file, without the later ones that the parser reports while it recovers from the first}
	 */
	// TODO: Report every syntax error that does not follow from an earlier one
	@Nonnull
	public Optional<SyntaxError> getFirstSyntaxError(@Nonnull CompilationUnit compilationUnit)
	{
		return this.syntaxErrors
			.getFirstOptional()
			.map((each) -> new SyntaxError(compilationUnit, each.getOne(), each.getTwo()));
	}
}
