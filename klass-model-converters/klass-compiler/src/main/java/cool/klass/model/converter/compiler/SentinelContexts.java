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

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.parser.SyntaxErrorListener;
import cool.klass.model.meta.grammar.KlassParser.AssociationDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndSignatureContext;
import cool.klass.model.meta.grammar.KlassParser.ClassDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ClassMemberContext;
import cool.klass.model.meta.grammar.KlassParser.ClassifierModifierContext;
import cool.klass.model.meta.grammar.KlassParser.CompilationUnitContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationLiteralContext;
import cool.klass.model.meta.grammar.KlassParser.EnumerationPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.InterfaceDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterizedPropertyContext;
import cool.klass.model.meta.grammar.KlassParser.PrimitiveParameterDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.PrimitivePropertyContext;
import cool.klass.model.meta.grammar.KlassParser.ProjectionDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ServiceDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ServiceGroupDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.UrlDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.VerbContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;

/**
 * The parser contexts of the {@code AMBIGUOUS} and {@code NOT_FOUND} sentinel elements.
 * Each set comes from parsing a Klass source file that declares one element of every kind that has a sentinel.
 */
public final class SentinelContexts
{
	public static final SentinelContexts AMBIGUOUS = new SentinelContexts(-1, "AmbiguousSentinels.klass");
	public static final SentinelContexts NOT_FOUND = new SentinelContexts(-2, "NotFoundSentinels.klass");

	@Nonnull
	private final CompilationUnit sentinelCompilationUnit;

	private CompilationUnitContext compilationUnitContext;

	private SentinelContexts(int ordinal, @Nonnull String sourceName)
	{
		var syntaxErrorListener = new SyntaxErrorListener();
		this.sentinelCompilationUnit = CompilationUnit.parse(
			ordinal,
			Lists.immutable.empty(),
			Optional.empty(),
			sourceName,
			SentinelContexts.slurp(sourceName),
			(parser) ->
			{
				this.compilationUnitContext = parser.compilationUnit();
				return this.compilationUnitContext;
			},
			syntaxErrorListener
		);
		syntaxErrorListener.getFirstSyntaxError(this.sentinelCompilationUnit).ifPresent((syntaxError) ->
		{
			throw new AssertionError("Expected " + sourceName + " to parse, but got: " + syntaxError);
		});
	}

	@Nonnull
	private static String slurp(@Nonnull String sourceName)
	{
		try (InputStream inputStream = SentinelContexts.class.getResourceAsStream(sourceName))
		{
			return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
		}
		catch (IOException e)
		{
			throw new UncheckedIOException(e);
		}
	}

	/**
	 * {@return whether the context belongs to this set of sentinel contexts}
	 */
	public boolean contains(@Nonnull ParserRuleContext context)
	{
		return CompilationUnit.getByContext(context).filter(this.sentinelCompilationUnit::equals).isPresent();
	}

	@Nonnull
	public CompilationUnitContext compilationUnit()
	{
		return this.compilationUnitContext;
	}

	@Nonnull
	public EnumerationDeclarationContext enumerationDeclaration()
	{
		return this.compilationUnitContext.topLevelDeclaration(0).enumerationDeclaration();
	}

	@Nonnull
	public EnumerationLiteralContext enumerationLiteral()
	{
		return this.enumerationDeclaration().enumerationBlock().enumerationBody().enumerationLiteral(0);
	}

	@Nonnull
	public InterfaceDeclarationContext interfaceDeclaration()
	{
		return this.compilationUnitContext.topLevelDeclaration(1).interfaceDeclaration();
	}

	@Nonnull
	public AssociationEndSignatureContext associationEndSignature()
	{
		return this.interfaceDeclaration()
			.interfaceBlock()
			.interfaceBody()
			.interfaceMember(0)
			.associationEndSignature();
	}

	@Nonnull
	public ClassDeclarationContext classDeclaration()
	{
		return this.compilationUnitContext.topLevelDeclaration(2).classDeclaration();
	}

	@Nonnull
	public ClassifierModifierContext classifierModifier()
	{
		return this.classDeclaration().classHeader().classifierModifier(0);
	}

	@Nonnull
	public PrimitivePropertyContext primitiveProperty()
	{
		return this.classMember(0).dataTypeProperty().primitiveProperty();
	}

	@Nonnull
	public EnumerationPropertyContext enumerationProperty()
	{
		return this.classMember(1).dataTypeProperty().enumerationProperty();
	}

	@Nonnull
	public ParameterizedPropertyContext parameterizedProperty()
	{
		return this.classMember(2).parameterizedProperty();
	}

	@Nonnull
	public PrimitiveParameterDeclarationContext parameterDeclaration()
	{
		return this.parameterizedProperty().parameterDeclaration(0).primitiveParameterDeclaration();
	}

	@Nonnull
	public ClassDeclarationContext classifierDeclaration()
	{
		return this.compilationUnitContext.topLevelDeclaration(3).classDeclaration();
	}

	@Nonnull
	public AssociationDeclarationContext associationDeclaration()
	{
		return this.compilationUnitContext.topLevelDeclaration(4).associationDeclaration();
	}

	@Nonnull
	public AssociationEndContext associationEnd()
	{
		return this.associationDeclaration().associationBlock().associationBody().associationEnd(0);
	}

	@Nonnull
	public AssociationEndContext referenceProperty()
	{
		return this.associationDeclaration().associationBlock().associationBody().associationEnd(1);
	}

	@Nonnull
	public ProjectionDeclarationContext projectionDeclaration()
	{
		return this.compilationUnitContext.topLevelDeclaration(5).projectionDeclaration();
	}

	@Nonnull
	public ServiceGroupDeclarationContext serviceGroupDeclaration()
	{
		return this.compilationUnitContext.topLevelDeclaration(6).serviceGroupDeclaration();
	}

	@Nonnull
	public UrlDeclarationContext urlDeclaration()
	{
		return this.serviceGroupDeclaration().serviceGroupBlock().serviceGroupBody().urlDeclaration(0);
	}

	@Nonnull
	public ServiceDeclarationContext serviceDeclaration()
	{
		return this.urlDeclaration().serviceDeclaration(0);
	}

	@Nonnull
	public VerbContext verb()
	{
		return this.serviceDeclaration().verb();
	}

	@Nonnull
	private ClassMemberContext classMember(int index)
	{
		return this.classDeclaration().classBlock().classBody().classMember(index);
	}
}
