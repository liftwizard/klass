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

import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.OverridingMethodsMustInvokeSuper;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.meta.grammar.KlassParser;
import cool.klass.model.meta.grammar.KlassParser.ClassBodyContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyModifierContext;
import cool.klass.model.meta.grammar.KlassParser.ObjectStorageModifierContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.eclipse.collections.api.list.ImmutableList;

/**
 * Expands bare {@code objectStorage} into {@code objectStorage(this.<property>Digest, "sha256")}, and declares that digest in front of the content, so nothing refers forward.
 * In a class with a key, the digest is an ordinary property.
 * In a class without one, the digest becomes the key, at the top of the class, and the content becomes final because a key never changes.
 */
public class ObjectStorageInferencePhase
	extends AbstractCompilerPhase
{
	private static final String DEFAULT_ALGORITHM = "sha256";

	public ObjectStorageInferencePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Nonnull
	@Override
	public String getName()
	{
		return "objectStorage modifier";
	}

	@Override
	@OverridingMethodsMustInvokeSuper
	public void exitClassBody(ClassBodyContext ctx)
	{
		AntlrClassifier classifier = this.compilerState.getCompilerWalk().getClassifier();
		if (classifier instanceof AntlrClass)
		{
			// Copied, because each expansion declares another property
			ImmutableList<AntlrDataTypeProperty<?>> declaredDataTypeProperties =
				classifier.getDeclaredDataTypeProperties();
			for (AntlrDataTypeProperty<?> content : declaredDataTypeProperties)
			{
				ObjectStorageInferencePhase.getBareObjectStorage(content).ifPresent((modifier) ->
					this.runCompilerMacro(ctx, classifier, content, modifier)
				);
			}
		}
		super.exitClassBody(ctx);
	}

	@Nonnull
	private static Optional<AntlrModifier> getBareObjectStorage(@Nonnull AntlrDataTypeProperty<?> property)
	{
		return property
			.getModifiers()
			.detectOptional(
				(modifier) ->
					modifier.getElementContext().getChild(0) instanceof ObjectStorageModifierContext objectStorage &&
					objectStorage.objectStorageArguments() == null
			);
	}

	private void runCompilerMacro(
		@Nonnull ClassBodyContext classBody,
		@Nonnull AntlrClassifier classifier,
		@Nonnull AntlrDataTypeProperty<?> content,
		@Nonnull AntlrModifier objectStorage
	)
	{
		String digestName = AntlrDataTypeProperty.getObjectStorageDigestName(content);
		if (classifier.getAllProperties().anySatisfy((each) -> each.getName().equals(digestName)))
		{
			// Reported as ERR_OBS_NAM
			return;
		}

		int length = AntlrDataTypeProperty.getHexDigestLength(DEFAULT_ALGORITHM);
		boolean hasKey = classifier.getAllDataTypeProperties().anySatisfy(AntlrDataTypeProperty::isKey);
		// Without a key, the digest becomes the key, at the top of the class
		AntlrDataTypeProperty<?> successor = hasKey ? content : classifier.getDeclaredDataTypeProperties().getFirst();
		// Concatenated rather than formatted: this is Klass source, so its newline is '\n' on every platform, never %n
		String digestSourceCode =
			"    " +
			digestName +
			": String" +
			// A key is required, so optional content without a key reports ERR_OBS_OPT on the generated digest
			(hasKey && content.isOptional() ? "?" : "") +
			(hasKey ? "" : " key final") +
			" minLength(" +
			length +
			") maxLength(" +
			length +
			");\n";
		this.compilerState.runInPlaceCompilerMacroBefore(
			objectStorage,
			this,
			digestSourceCode,
			KlassParser::classBody,
			classBody,
			ObjectStorageInferencePhase.getClassMember(classBody, successor),
			new PropertyPhase(this.compilerState)
		);
		AntlrDataTypeProperty<?> digest = classifier.getDataTypePropertyByName(digestName);
		classifier.moveDeclaredDataTypePropertyBefore(digest, successor);

		this.compilerState.runInPlaceCompilerMacro(
			objectStorage,
			this,
			String.format("(this.%s, \"%s\")", digestName, DEFAULT_ALGORITHM),
			KlassParser::objectStorageArguments,
			(ParserRuleContext) objectStorage.getElementContext().getChild(0)
		);

		if (!hasKey && !content.isFinal())
		{
			this.compilerState.runInPlaceCompilerMacro(
				objectStorage,
				this,
				"final",
				KlassParser::dataTypePropertyModifier,
				content.getElementContext(),
				new ContentModifierPhase(this.compilerState, content)
			);
		}
	}

	@Nonnull
	private static ParseTree getClassMember(
		@Nonnull ClassBodyContext classBody,
		@Nonnull AntlrDataTypeProperty<?> property
	)
	{
		ParseTree result = property.getElementContext();
		while (result.getParent() != classBody)
		{
			result = result.getParent();
		}
		return result;
	}

	/**
	 * Declares the modifiers grafted into the content property, the way {@link PropertyPhase} declares the ones in source.
	 */
	private static final class ContentModifierPhase
		extends AbstractCompilerPhase
	{
		@Nonnull
		private final AntlrDataTypeProperty<?> content;

		private ContentModifierPhase(@Nonnull CompilerState compilerState, @Nonnull AntlrDataTypeProperty<?> content)
		{
			super(compilerState);
			this.content = content;
		}

		@Override
		@OverridingMethodsMustInvokeSuper
		public void enterDataTypePropertyModifier(DataTypePropertyModifierContext ctx)
		{
			super.enterDataTypePropertyModifier(ctx);
			var modifier = new AntlrModifier(
				ctx,
				Optional.of(this.compilerState.getCompilerWalk().getCurrentCompilationUnit()),
				this.content.getNumModifiers() + 1,
				this.content
			);
			this.content.enterModifier(modifier);
		}
	}
}
