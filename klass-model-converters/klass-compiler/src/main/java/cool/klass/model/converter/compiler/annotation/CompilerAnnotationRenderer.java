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

package cool.klass.model.converter.compiler.annotation;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilationUnit;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.TokenRange;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.AnsiTokenColorizer;
import cool.klass.model.converter.compiler.syntax.highlighter.ansi.scheme.AnsiColorScheme;
import cool.klass.model.converter.compiler.token.categories.TokenCategories;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.set.mutable.SetAdapter;
import org.fusesource.jansi.Ansi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Renders compiler annotations as text, with syntax-colored source snippets and optional IDE links.
 * Annotations are pure data, so the color scheme and the IDE-link setting live here instead, chosen by the caller and combined with the TokenCategories of the CompilationResult.
 */
public final class CompilerAnnotationRenderer
{
	private static final Logger LOGGER = LoggerFactory.getLogger(CompilerAnnotationRenderer.class);

	@Nonnull
	private final AnsiColorScheme colorScheme;

	@Nonnull
	private final AnsiTokenColorizer ansiTokenColorizer;

	private final boolean enableIdeLinks;

	public CompilerAnnotationRenderer(
		@Nonnull AnsiColorScheme colorScheme,
		@Nonnull TokenCategories tokenCategories,
		boolean enableIdeLinks
	)
	{
		this.colorScheme = Objects.requireNonNull(colorScheme);
		this.ansiTokenColorizer = new AnsiTokenColorizer(colorScheme, tokenCategories);
		this.enableIdeLinks = enableIdeLinks;
	}

	@Nonnull
	public String render(@Nonnull CompilerAnnotation annotation)
	{
		Snippet snippet = annotation.getSnippet();
		Consumer<Ansi> caretColor = this.getCaretColor(annotation.getSeverity());
		String contextString = this.getContextString(snippet, caretColor);
		// Code grafted by an in-place macro is shown spliced into the surrounding lines, so it is located at the macro element that inferred it.
		Snippet locationSnippet =
			snippet.snippetSource().annotatedCompilationUnit() == snippet.snippetSource().rootCompilationUnit() ?
				snippet :
				snippet.getMacroCause().orElseThrow();
		String causeString = this.getCauseString(locationSnippet);
		String otherSnippetsString = annotation
			.getOtherSnippets()
			.collect((otherSnippet) -> this.renderOtherSnippet(otherSnippet, caretColor))
			.makeString("");
		String locationMessage = this.getLocationMessage(CompilerAnnotationRenderer.getRootCause(locationSnippet));
		String ideUrlMessage = this.getIdeUrlMessage(annotation);
		String severityName = annotation.isError() ? "Error" : "Warning";

		// Avoid Ansi.render(): Maven 3.10's org.fusesource.jansi compatibility shim ignores Ansi.isEnabled() there
		Ansi annotationCodeAnsi = Ansi.ansi();
		this.colorScheme.annotationCode(annotationCodeAnsi);
		String annotationCodeString = annotationCodeAnsi.a(annotation.getAnnotationCode()).reset().toString();
		Ansi headlineAnsi = Ansi.ansi();
		caretColor.accept(headlineAnsi);
		String headlineString = headlineAnsi
			.a(severityName + ": " + annotation.getMessage())
			.reset()
			.toString();

		var format = """
			════════════════════════════════════════ %s ════════════════════════════════════════
			%s

			At %s

			%s%s%s%s%s
			═════════════════════════════════════════════════════════════════════════════════════════════
			""";

		return String.format(
			format,
			annotationCodeString,
			headlineString,
			CompilerAnnotationRenderer.getShortLocationString(locationSnippet),
			contextString,
			causeString,
			otherSnippetsString,
			locationMessage,
			ideUrlMessage
		);
	}

	/**
	 * Draws no location block, because the annotation is located at its first snippet.
	 */
	@Nonnull
	private String renderOtherSnippet(@Nonnull Snippet snippet, @Nonnull Consumer<Ansi> caretColor)
	{
		return (
			"\n" +
			"And at " +
			CompilerAnnotationRenderer.getShortLocationString(snippet) +
			"\n\n" +
			this.getContextString(snippet, caretColor) +
			this.getCauseString(snippet)
		);
	}

	@Nonnull
	private String renderCause(@Nonnull Snippet cause)
	{
		return (
			"\n" +
			"Which was generated by macro at location " +
			CompilerAnnotationRenderer.getShortLocationString(cause) +
			"\n" +
			this.getContextString(cause, this.colorScheme::annotationMacro) +
			this.getCauseString(cause)
		);
	}

	@Nonnull
	private Consumer<Ansi> getCaretColor(@Nonnull AnnotationSeverity severity)
	{
		return switch (severity)
		{
			case ERROR -> this.colorScheme::annotationError;
			case WARNING -> this.colorScheme::annotationWarning;
		};
	}

	@Nonnull
	private String getCauseString(@Nonnull Snippet snippet)
	{
		return snippet.getMacroCause().map(this::renderCause).orElse("");
	}

	private static Snippet getRootCause(@Nonnull Snippet snippet)
	{
		return snippet.getMacroCause().map(CompilerAnnotationRenderer::getRootCause).orElse(snippet);
	}

	private String getContextString(@Nonnull Snippet snippet, @Nonnull Consumer<Ansi> caretColor)
	{
		ImmutableList<AbstractContextString> contextStrings = this.getContextStrings(snippet, caretColor);

		int lineNumberWidth = contextStrings.collectInt(AbstractContextString::getLineNumberWidth).max();

		String entireContext = contextStrings
			.collectWith(AbstractContextString::toString, lineNumberWidth)
			.makeString("", "\n", "\n");
		return Ansi.ansi().a(entireContext).reset().toString();
	}

	private ImmutableList<AbstractContextString> getContextStrings(
		@Nonnull Snippet snippet,
		@Nonnull Consumer<Ansi> caretColor
	)
	{
		SnippetSource snippetSource = snippet.snippetSource();
		MutableSet<Token> contextTokens = CompilerAnnotationRenderer.getContextTokens(snippet);

		MutableSet<Token> underlinedTokens = snippet
			.offendingContexts()
			.asLazy()
			.flatCollectWith(CompilerAnnotationRenderer::getUnderlinedTokenRange, snippetSource)
			.into(SetAdapter.adapt(new LinkedHashSet<>()));

		MutableSet<Token> relatedTokens = snippet
			.relatedContexts()
			.asLazy()
			.flatCollectWith(CompilerAnnotationRenderer::getUnderlinedTokenRange, snippetSource)
			.reject(underlinedTokens::contains)
			.into(SetAdapter.adapt(new LinkedHashSet<>()));

		ImmutableList<TokenLine> tokenLines = snippetSource.getTokenLines(contextTokens);
		if (!tokenLines.flatCollect(TokenLine::getTokens).containsAll(underlinedTokens))
		{
			String message = snippet
				.offendingContexts()
				.asLazy()
				.flatCollectWith(CompilerAnnotationRenderer::getUnderlinedTokenRange, snippetSource)
				.collect(Token::getText)
				.toList()
				.makeString("");
			LOGGER.warn("Not all underlined tokens are in the context: {}", message);
		}

		MutableSet<Token> macroTokens = CompilerAnnotationRenderer.getMacroTokens(snippetSource);
		MutableList<AbstractContextString> contextStrings = Lists.mutable.empty();

		for (TokenLine tokenLine : tokenLines)
		{
			Ansi ansi = Ansi.ansi();
			for (Token token : tokenLine.getTokens())
			{
				// A spliced token has no whitespace of its own in the line it is spliced into.
				if (tokenLine.isSpliced(token))
				{
					ansi.a(" ");
				}
				this.ansiTokenColorizer.colorizeText(ansi, token);
			}

			if (!ansi.toString().endsWith(System.getProperty("line.separator")))
			{
				ansi.newline();
			}
			contextStrings.add(new ContextString(tokenLine.getLine(), ansi.toString(), tokenLine.isGenerated()));
			if (
				tokenLine
					.getTokens()
					.anySatisfy(
						(token) ->
							underlinedTokens.contains(token) ||
							relatedTokens.contains(token) ||
							macroTokens.contains(token)
					)
			)
			{
				String underline = this.getUnderline(
					tokenLine,
					underlinedTokens,
					relatedTokens,
					macroTokens,
					caretColor
				);
				contextStrings.add(new UnderlineContextString(tokenLine.getLine(), underline));
			}
		}

		return contextStrings.toImmutable();
	}

	@Nonnull
	private static MutableSet<Token> getContextTokens(@Nonnull Snippet snippet)
	{
		SnippetSource snippetSource = snippet.snippetSource();
		MutableSet<Token> contextTokens = SetAdapter.adapt(new LinkedHashSet<>());

		snippet
			.sourceContexts()
			.asReversed()
			.collect(IAntlrElement::getContextBefore)
			.flatCollectWith(CompilerAnnotationRenderer::getTokens, snippetSource)
			.into(contextTokens);

		snippet
			.sourceContexts()
			.asLazy()
			.collect(IAntlrElement::getContextAfter)
			.select(Optional::isPresent)
			.collect(Optional::get)
			.flatCollectWith(CompilerAnnotationRenderer::getTokens, snippetSource)
			.into(contextTokens);
		return contextTokens;
	}

	/**
	 * {@return the in-place macro element's tokens, which are underlined in the cause color, because the code it generated is shown spliced into the same lines instead of in a separate cause}
	 */
	@Nonnull
	private static MutableSet<Token> getMacroTokens(@Nonnull SnippetSource snippetSource)
	{
		ImmutableList<CompilationUnit> macroCompilationUnits = snippetSource.graftedCompilationUnits();
		return macroCompilationUnits
			.collect((each) -> each.getMacroElement().orElseThrow().getElementContext())
			.flatCollectWith(CompilerAnnotationRenderer::getUnderlinedTokenRange, snippetSource)
			.toSet();
	}

	private String getUnderline(
		TokenLine tokenLine,
		MutableSet<Token> underlinedTokens,
		MutableSet<Token> relatedTokens,
		MutableSet<Token> macroTokens,
		@Nonnull Consumer<Ansi> caretColor
	)
	{
		ImmutableList<Token> tokens = tokenLine.getTokens();
		ImmutableList<String> segments = tokens.collect((token) ->
			CompilerAnnotationRenderer.getSpaceOrUnderline(
				tokenLine,
				token,
				underlinedTokens,
				relatedTokens,
				macroTokens
			)
		);
		int remaining = segments.makeString("").stripTrailing().length();

		Ansi ansi = Ansi.ansi();
		caretColor.accept(ansi);
		for (var i = 0; i < segments.size() && remaining > 0; i++)
		{
			String segment = segments.get(i).substring(0, Math.min(remaining, segments.get(i).length()));
			remaining -= segment.length();
			Token token = tokens.get(i);
			if (relatedTokens.contains(token))
			{
				this.colorScheme.annotationRelated(ansi);
				caretColor.accept(ansi.a(segment));
			}
			else if (macroTokens.contains(token) && !underlinedTokens.contains(token))
			{
				this.colorScheme.annotationMacro(ansi);
				caretColor.accept(ansi.a(segment));
			}
			else
			{
				ansi.a(segment);
			}
		}
		return ansi.a("\n").toString();
	}

	private static String getSpaceOrUnderline(
		TokenLine tokenLine,
		Token token,
		MutableSet<Token> underlinedTokens,
		MutableSet<Token> relatedTokens,
		MutableSet<Token> macroTokens
	)
	{
		String text = token.getText();
		if (tokenLine.isSpliced(token))
		{
			// Mark a spliced token with plus signs, because it is not in the source.
			return " " + "+".repeat(text.length());
		}
		if (underlinedTokens.contains(token) || macroTokens.contains(token))
		{
			// Underline a token in a generated line with plus signs too.
			return (tokenLine.isGenerated() ? "+" : "^").repeat(text.length());
		}
		if (relatedTokens.contains(token))
		{
			return (tokenLine.isGenerated() ? "+" : "-").repeat(text.length());
		}
		// Keep tabs so the carets line up under source lines indented with tabs.
		return text.replaceAll("[^\t]", " ");
	}

	private static ImmutableList<Token> getUnderlinedTokenRange(
		@Nonnull ParserRuleContext ctx,
		@Nonnull SnippetSource snippetSource
	)
	{
		return CompilerAnnotationRenderer.getTokens(new TokenRange(ctx.getStart(), ctx.getStop()), snippetSource);
	}

	private static ImmutableList<Token> getTokens(@Nonnull TokenRange tokenRange, @Nonnull SnippetSource snippetSource)
	{
		List<Token> tokens = snippetSource
			.getTokenStream(tokenRange.start())
			.get(tokenRange.start().getTokenIndex(), tokenRange.stop().getTokenIndex());
		return Lists.immutable.withAll(tokens);
	}

	private static String getShortLocationString(@Nonnull Snippet snippet)
	{
		if (snippet.getMacroCause().isPresent())
		{
			return String.format("(%s)", snippet.getCompilationUnit());
		}
		return String.format(
			"(%s:%d:%d)",
			snippet.getCompilationUnit().getFilenameWithoutDirectory(),
			snippet.getLine(),
			snippet.getCharPositionInLine() + 1
		);
	}

	@Nonnull
	private String getLocationMessage(@Nonnull Snippet snippet)
	{
		// @formatter:off
		Ansi ansi = Ansi.ansi().a("\n");
		this.label(ansi, "Location:  ").a(snippet.getCompilationUnit().getFilenameWithoutDirectory()).a(":").a(snippet.getLine()).a(":").a(snippet.getCharPositionInLine() + 1).reset().a("\n");
		this.label(ansi, "File:      ").a(snippet.getCompilationUnit()).reset().a("\n");
		this.label(ansi, "Line:      ").a(snippet.getLine()).reset().a("\n");
		return this.label(ansi, "Character: ").a(snippet.getCharPositionInLine() + 1).toString();
		// @formatter:on
	}

	private Ansi label(Ansi ansi, String label)
	{
		this.colorScheme.annotationLabel(ansi);
		return ansi.a(label).reset();
	}

	@Nonnull
	private String getIdeUrlMessage(@Nonnull CompilerAnnotation annotation)
	{
		if (!this.enableIdeLinks)
		{
			return "";
		}

		String absolutePath = annotation.getCompilationUnit().getSourceName();
		int line = annotation.getLine();
		int column = annotation.getCharPositionInLine() + 1;

		String vscodeUrl = String.format("vscode://file/%s:%d:%d", absolutePath, line, column);
		String jetbrainsUrl = String.format(
			"jetbrains://idea/navigate/reference?project=&file=%s&line=%d&column=%d",
			absolutePath,
			line,
			column
		);

		// @formatter:off
		Ansi ansi = Ansi.ansi().a("\n");
		this.label(ansi, "VS Code:   ").a(vscodeUrl).a("\n");
		return this.label(ansi, "JetBrains: ").a(jetbrainsUrl).toString();
		// @formatter:on
	}
}
