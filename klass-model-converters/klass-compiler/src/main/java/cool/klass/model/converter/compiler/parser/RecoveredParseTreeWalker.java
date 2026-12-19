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

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

/**
 * Walks the rule nodes of a parse tree that the parser recovered after a syntax error, firing the enter and exit events of the complete rules only.
 * A rule that failed to match, or whose child rule failed to match, can lack the children that a listener reads from it.
 */
public final class RecoveredParseTreeWalker
	extends ParseTreeWalker
{
	@Override
	public void walk(ParseTreeListener listener, ParseTree tree)
	{
		if (!(tree instanceof ParserRuleContext ctx))
		{
			return;
		}

		List<ParseTree> children = ctx.children == null ? List.of() : ctx.children;
		boolean complete =
			!RecoveredParseTreeWalker.isFailed(ctx) && children.stream().noneMatch(RecoveredParseTreeWalker::isFailed);
		if (complete)
		{
			ctx.enterRule(listener);
		}
		for (ParseTree child : children)
		{
			this.walk(listener, child);
		}
		if (complete)
		{
			ctx.exitRule(listener);
		}
	}

	private static boolean isFailed(ParseTree tree)
	{
		return tree instanceof ParserRuleContext ctx && ctx.exception != null;
	}
}
