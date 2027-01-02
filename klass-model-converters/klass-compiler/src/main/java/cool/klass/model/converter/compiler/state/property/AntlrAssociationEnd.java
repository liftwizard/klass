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

package cool.klass.model.converter.compiler.state.property;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AbstractAntlrClassifierReference;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.order.AntlrOrderBy;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
import cool.klass.model.meta.domain.order.OrderByImpl.OrderByBuilder;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.domain.property.ModifierImpl.ModifierBuilder;
import cool.klass.model.meta.domain.value.ThisMemberReferencePathImpl.ThisMemberReferencePathBuilder;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.partition.list.PartitionImmutableList;
import org.eclipse.collections.api.set.ImmutableSet;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

public class AntlrAssociationEnd
	extends AntlrClassReferenceProperty
{
	/**
	 * The modifiers that each modifier implies on an association end, in the order they are inferred when not written.
	 */
	private static final ImmutableMap<String, ImmutableList<String>> IMPLIED_MODIFIER_KEYWORDS = Maps.immutable.of(
		"createdBy",
		Lists.immutable.with("final"),
		"version",
		Lists.immutable.with("owned", "final")
	);

	// <editor-fold desc="AMBIGUOUS">
	public static final AntlrAssociationEnd AMBIGUOUS = new AntlrAssociationEnd(
		new AssociationEndContext(AMBIGUOUS_PARENT, -1),
		-1,
		AMBIGUOUS_IDENTIFIER_CONTEXT,
		AntlrAssociation.AMBIGUOUS
	)
	{
		@Nonnull
		@Override
		public AntlrClass getType()
		{
			return AntlrClass.AMBIGUOUS;
		}

		@Override
		public String toString()
		{
			return AntlrAssociationEnd.class.getSimpleName() + ".AMBIGUOUS";
		}
	};
	// </editor-fold>

	// <editor-fold desc="NOT_FOUND">
	public static final AntlrAssociationEnd NOT_FOUND = new AntlrAssociationEnd(
		new AssociationEndContext(NOT_FOUND_PARENT, -1),
		-1,
		NOT_FOUND_IDENTIFIER_CONTEXT,
		AntlrAssociation.NOT_FOUND
	)
	{
		@Nonnull
		@Override
		public AntlrClass getType()
		{
			return AntlrClass.NOT_FOUND;
		}

		@Override
		public String toString()
		{
			return AntlrAssociationEnd.class.getSimpleName() + ".NOT_FOUND";
		}
	};

	// </editor-fold>

	@Nonnull
	private final AntlrAssociation owningAssociation;

	private AntlrClass owningClass;
	private AntlrAssociationEnd opposite;

	private AssociationEndBuilder associationEnd;

	private final MutableOrderedMap<AntlrDataTypeProperty<?>, AntlrDataTypeProperty<?>> foreignKeys =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());
	private final MutableOrderedMap<
		AntlrDataTypeProperty<?>,
		MutableList<AntlrDataTypePropertyReference>
	> foreignKeyReferences = OrderedMapAdapter.adapt(new LinkedHashMap<>());
	private final MutableOrderedMap<
		AntlrDataTypeProperty<?>,
		MutableList<AntlrDataTypePropertyReference>
	> keyReferences = OrderedMapAdapter.adapt(new LinkedHashMap<>());

	public AntlrAssociationEnd(
		@Nonnull AssociationEndContext elementContext,
		int ordinal,
		@Nonnull IdentifierContext nameContext,
		@Nonnull AntlrAssociation owningAssociation
	)
	{
		super(elementContext, ordinal, nameContext);
		this.owningAssociation = Objects.requireNonNull(owningAssociation);
	}

	@Nonnull
	@Override
	public Optional<IAntlrElement> getSurroundingElement()
	{
		return Optional.of(this.owningAssociation);
	}

	@Nonnull
	public AntlrAssociation getOwningAssociation()
	{
		return this.owningAssociation;
	}

	@Nonnull
	@Override
	public AssociationEndBuilder build()
	{
		if (this.associationEnd != null)
		{
			throw new IllegalStateException();
		}

		// TODO: 🔗 Set association end's opposite
		this.associationEnd = new AssociationEndBuilder(
			this.getElementContext(),
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getNameContext(),
			this.getType().getElementBuilder(),
			this.owningClass.getElementBuilder(),
			this.owningAssociation.getElementBuilder(),
			this.multiplicity.getMultiplicity(),
			this.hasForeignKeys()
		);

		ImmutableList<ModifierBuilder> modifiers = this.getModifiers().collect(AntlrModifier::build).toImmutable();

		this.associationEnd.setModifiers(modifiers);

		return this.associationEnd;
	}

	public void build2()
	{
		Optional<OrderByBuilder> orderBy = this.orderBy.map(AntlrOrderBy::build);
		this.associationEnd.setOrderBy(orderBy);

		Optional<ThisMemberReferencePathBuilder> display = this.displays.getFirstOptional().map(AntlrDisplay::build);
		this.associationEnd.setDisplay(display);
	}

	@Nonnull
	public static ImmutableList<String> getImpliedModifierKeywords(@Nonnull String keyword)
	{
		return IMPLIED_MODIFIER_KEYWORDS.getIfAbsentValue(keyword, Lists.immutable.empty());
	}

	// <editor-fold desc="Report Compiler Errors">
	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		super.reportErrors(compilerAnnotationHolder);

		this.orderBy.ifPresent((o) -> o.reportErrors(compilerAnnotationHolder));
		this.reportDuplicateDisplays(compilerAnnotationHolder);
		if (this.displays.size() == 1)
		{
			this.displays.getOnly().reportErrors(compilerAnnotationHolder);
		}

		this.reportInvalidMultiplicity(compilerAnnotationHolder);
		this.reportNonVersionEnd(compilerAnnotationHolder);
		this.reportFinalWithoutForeignKeys(compilerAnnotationHolder);
		this.reportPluralName(compilerAnnotationHolder);
		this.reportDeclarationOrderTypes(compilerAnnotationHolder);
		this.reportForwardReference(compilerAnnotationHolder);
		this.reportForeignKeyMismatches(compilerAnnotationHolder);
		this.reportForeignKeysPartlyInKey(compilerAnnotationHolder);
		this.reportInheritedForeignKeys(compilerAnnotationHolder);
		this.reportUnownedSharedKey(compilerAnnotationHolder);
		this.reportFinalImpliedByForeignKeys(compilerAnnotationHolder);
	}

	private void reportUnownedSharedKey(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (
			!this.isToOneOptional() ||
			!this.opposite.isToOneRequired() ||
			this.isOwned() ||
			this.opposite.isOwned() ||
			!this.opposite.isFinalImpliedByForeignKeys() ||
			!this.getType().getAllKeyProperties().allSatisfy(this.opposite.foreignKeys::containsKey)
		)
		{
			return;
		}

		ImmutableList<AntlrDataTypeProperty<?>> oppositeForeignKeys = this.opposite.foreignKeys
			.keysView()
			.toImmutableList();
		ImmutableList<AntlrDataTypeProperty<?>> matchedKeys = this.opposite.foreignKeys.valuesView().toImmutableList();
		String message = String.format(
			"Association end '%s' must be owned, because '%s' cannot exist without its '%s'. Its whole key %s is a foreign key to %s.",
			this,
			this.getType(),
			this.opposite.getType(),
			oppositeForeignKeys,
			matchedKeys
		);
		ImmutableList<AntlrDataTypeProperty<?>> sharedKeys = matchedKeys.newWithAll(oppositeForeignKeys);
		compilerAnnotationHolder.add(
			"ERR_OWN_KEY",
			message,
			Lists.immutable.with(this),
			Lists.immutable
				.<IAntlrElement>with(this.opposite.classReference, this.classReference)
				.newWithAll(sharedKeys)
				.newWithAll(sharedKeys.flatCollect(AntlrProperty::getModifiers).select(AntlrModifier::isKey))
				.newWithAll(oppositeForeignKeys.flatCollect(this.opposite::getForeignKeyReferences))
				.newWithAll(oppositeForeignKeys.flatCollect(this.opposite::getKeyReferences))
		);
	}

	private void reportFinalImpliedByForeignKeys(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		// The modifiers that imply final are reported with the other inferred modifiers
		if (
			!this.isFinalImpliedByForeignKeys() ||
			this.getModifiers().anySatisfy((modifier) ->
				AntlrAssociationEnd.getImpliedModifierKeywords(modifier.getKeyword()).contains("final")
			)
		)
		{
			return;
		}

		ImmutableList<AntlrModifier> declaredModifiers = this.getModifiersByName("final").reject(
			AntlrElement::hasMacro
		);
		if (declaredModifiers.isEmpty())
		{
			return;
		}

		String message = String.format(
			"Modifier 'final' on association end '%s' is inferred and can be removed, because all of its foreign keys are part of the key.",
			this
		);
		compilerAnnotationHolder.add(
			"ERR_MOD_INF",
			message,
			declaredModifiers,
			Lists.immutable
				.<IAntlrElement>with(this.opposite.classReference)
				.newWithAll(this.foreignKeys.keysView())
				.newWithAll(
					this.foreignKeys.keysView().flatCollect(AntlrProperty::getModifiers).select(AntlrModifier::isKey)
				)
				.newWithAll(this.foreignKeys.keysView().flatCollect(this::getForeignKeyReferences)),
			AnnotationSeverity.WARNING
		);
	}

	private void reportNonVersionEnd(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.getType() == AntlrClass.NOT_FOUND || this.getType() == AntlrClass.AMBIGUOUS)
		{
			return;
		}

		if (this.isVersion() && !this.getType().isVersion())
		{
			String message = String.format(
				"Expected version association end '%s' to have version type, but %s has no version property.",
				this,
				this.getType()
			);
			compilerAnnotationHolder.add(
				"ERR_VER_END",
				message,
				Lists.immutable.<IAntlrElement>with(this.classReference).newWithAll(this.getModifiersByName("version")),
				Lists.immutable.with(this.opposite.classReference)
			);
		}
		if (
			!this.getOwningClassifier().isUser() &&
			!this.isVersion() &&
			this.getType().isVersion() &&
			!this.opposite.isCreatedBy() &&
			!this.opposite.isLastUpdatedBy()
		)
		{
			String message = String.format(
				"Association end '%s' has version type %s, but is missing the version modifier.",
				this,
				this.getType()
			);
			compilerAnnotationHolder.add(
				"ERR_VER_TYP",
				message,
				Lists.immutable.<IAntlrElement>with(this).newWithAll(this.getType().getVersionModifiers()),
				Lists.immutable.with(this.classReference, this.opposite.classReference)
			);
		}
	}

	private void reportFinalWithoutForeignKeys(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<AntlrModifier> finalModifiers = this.getModifiersByName("final").reject(AntlrModifier::hasMacro);
		ImmutableList<AntlrDataTypeProperty<?>> oppositeForeignKeys = this.opposite.foreignKeys
			.keysView()
			.toImmutableList();
		if (
			finalModifiers.isEmpty() ||
			this.foreignKeys.notEmpty() ||
			oppositeForeignKeys.isEmpty() ||
			this.getModifiers().anySatisfy((modifier) ->
				AntlrAssociationEnd.getImpliedModifierKeywords(modifier.getKeyword()).contains("final")
			)
		)
		{
			return;
		}

		String message = String.format(
			"Association end '%s' may not be final because it has no foreign keys. The foreign keys %s of association '%s' belong to association end '%s'.",
			this,
			oppositeForeignKeys,
			this.owningAssociation,
			this.opposite
		);
		compilerAnnotationHolder.add(
			"ERR_FOR_ABS",
			message,
			finalModifiers,
			Lists.immutable
				.<IAntlrElement>with(this.opposite)
				.newWithAll(oppositeForeignKeys)
				.newWithAll(oppositeForeignKeys.flatCollect(this.opposite::getForeignKeyReferences))
		);
	}

	private void reportPluralName(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.multiplicity.isToMany())
		{
			if (
				this.classReference
					.getElementContext()
					.identifier()
					.getText()
					.toLowerCase(Locale.ROOT)
					.endsWith(this.getName().toLowerCase(Locale.ROOT))
			)
			{
				String message =
					"Expected to-many association end '%s' to have a plural name, but name exactly matched type association end type '%s'.".formatted(
						this,
						this.classReference.getElementContext().identifier().getText()
					);
				compilerAnnotationHolder.add(
					"ERR_ASS_PLU",
					message,
					Lists.immutable.with(this),
					Lists.immutable.with(this.classReference, this.multiplicity, this.opposite.classReference)
				);
			}
		}
	}

	private void reportDeclarationOrderTypes(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.isToOneRequired())
		{
			return;
		}

		if (this.foreignKeys.isEmpty())
		{
			return;
		}

		if (this.opposite.classReference.refersToEarlierDeclarationThan(this.classReference))
		{
			String message = String.format(
				"Association '%s' establishes that type '%s' requires type '%s', so it ought to be declared later in the source file. '%s' is declared on line %d and '%s' is declared on line %d in source file '%s'.",
				this.owningAssociation,
				this.opposite.getType(),
				this.getType(),
				this.opposite.getType(),
				this.opposite.getType().getElementContext().getStart().getLine(),
				this.getType(),
				this.getType().getElementContext().getStart().getLine(),
				this.getCompilationUnit().get()
			);
			compilerAnnotationHolder.add("ERR_ASO_ORD", message, this.classReference);
		}
	}

	private void reportForwardReference(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.classReference.isForwardReference())
		{
			return;
		}
		String message = String.format(
			"Association end '%s' has a forward reference to type '%s' on line %d, which is declared later in the source file '%s' on line %d.",
			this,
			this.getType(),
			this.classReference.getElementContext().getStart().getLine(),
			this.getCompilationUnit().get(),
			this.getType().getElementContext().getStart().getLine()
		);
		compilerAnnotationHolder.add(
			"ERR_ASO_ORD",
			message,
			Lists.immutable.with(this.classReference),
			Lists.immutable.with(this.getType())
		);
	}

	private void reportForeignKeyMismatches(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<AntlrDataTypeProperty<?>> allForeignKeys = this.foreignKeys
			.keysView()
			.reject((foreignKey) -> foreignKey.getOwningClassifier().isError())
			.toImmutableList();
		if (allForeignKeys.isEmpty())
		{
			return;
		}

		String multiplicity = this.getMultiplicity().getMultiplicity().getPrettyName();

		if (this.isToOneRequired())
		{
			ImmutableList<AntlrDataTypeProperty<?>> optionalForeignKeys = allForeignKeys.select(
				AntlrDataTypeProperty::isOptional
			);
			this.reportForeignKeyMismatch(
				compilerAnnotationHolder,
				"ERR_FOR_MUL",
				AntlrAssociationEnd.getMismatch(
					"is required, with multiplicity [" + multiplicity + "],",
					"optional",
					optionalForeignKeys
				),
				optionalForeignKeys,
				Lists.immutable
					.<IAntlrElement>with(this.getMultiplicity())
					.newWithAll(optionalForeignKeys.collect(AntlrDataTypeProperty::getOptionalMarker)),
				AnnotationSeverity.ERROR
			);
		}

		if (this.isToOneOptional() && !this.getOwningAssociation().hasFilteredRelationship())
		{
			ImmutableList<AntlrDataTypeProperty<?>> requiredForeignKeys = allForeignKeys.reject(
				(foreignKey) -> foreignKey.isOptional() || foreignKey.isKey()
			);
			this.reportForeignKeyMismatch(
				compilerAnnotationHolder,
				"ERR_FOR_MUL",
				"is optional, with multiplicity [" + multiplicity + "], so %s ought to be optional.",
				requiredForeignKeys,
				Lists.immutable
					.<IAntlrElement>with(this.getMultiplicity())
					.newWithAll(requiredForeignKeys.collect(AntlrDataTypeProperty::getDataTypeReference)),
				AnnotationSeverity.WARNING
			);
		}

		ImmutableList<AntlrDataTypeProperty<?>> nonAuditForeignKeys = allForeignKeys.reject(
			(foreignKey) -> foreignKey.isCreatedBy() || foreignKey.isLastUpdatedBy()
		);
		boolean endIsFinal = this.isFinal();
		ImmutableList<AntlrDataTypeProperty<?>> mismatchedForeignKeys = endIsFinal ?
			nonAuditForeignKeys.reject(AntlrProperty::isFinal) :
			allForeignKeys.allSatisfy(AntlrProperty::isFinal) ?
				nonAuditForeignKeys :
				Lists.immutable.empty();
		String mismatch = AntlrAssociationEnd.getMismatch(
			endIsFinal ? "is final" : "is not final",
			endIsFinal ? "not final" : "final",
			mismatchedForeignKeys
		);
		ImmutableList<IAntlrElement> offendingElements = endIsFinal ?
			Lists.immutable.<IAntlrElement>withAll(this.getModifiersByName("final")).newWithAll(mismatchedForeignKeys) :
			Lists.immutable
				.<IAntlrElement>with(this)
				.newWithAll(mismatchedForeignKeys.flatCollect((foreignKey) -> foreignKey.getModifiersByName("final")));
		this.reportForeignKeyMismatch(
			compilerAnnotationHolder,
			"ERR_FOR_FIN",
			mismatch,
			mismatchedForeignKeys,
			offendingElements,
			AnnotationSeverity.ERROR
		);
	}

	private static String getMismatch(
		@Nonnull String endState,
		@Nonnull String foreignKeyState,
		@Nonnull ImmutableList<AntlrDataTypeProperty<?>> mismatchedForeignKeys
	)
	{
		boolean onlyOne = mismatchedForeignKeys.size() == 1;
		return (
			endState +
			" but %s " +
			(onlyOne ? "is " : "are ") +
			foreignKeyState +
			". The " +
			(onlyOne ? "two " : "") +
			"properties must match."
		);
	}

	private void reportForeignKeyMismatch(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull String mismatch,
		@Nonnull ImmutableList<AntlrDataTypeProperty<?>> mismatchedForeignKeys,
		@Nonnull ImmutableList<IAntlrElement> offendingElements,
		@Nonnull AnnotationSeverity severity
	)
	{
		if (mismatchedForeignKeys.isEmpty())
		{
			return;
		}

		ImmutableList<String> names = mismatchedForeignKeys.collect((foreignKey) ->
			"%s.%s".formatted(foreignKey.getOwningClassifier(), foreignKey.getName())
		);
		String message = String.format(
			"Association end '%s' " + mismatch,
			this,
			names.size() == 1 ? "foreign key '%s'".formatted(names.getOnly()) : "foreign keys %s".formatted(names)
		);

		ImmutableList<AntlrDataTypePropertyReference> references = mismatchedForeignKeys.flatCollect(
			this::getForeignKeyReferences
		);
		ImmutableList<IAntlrElement> relatedElements = Lists.immutable
			.<IAntlrElement>withAll(mismatchedForeignKeys.reject(offendingElements::contains))
			.newWithAll(references);
		compilerAnnotationHolder.add(annotationCode, message, offendingElements, relatedElements, severity);
	}

	private void reportForeignKeysPartlyInKey(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<AntlrDataTypeProperty<?>> allForeignKeys = this.foreignKeys.keysView().toImmutableList();
		PartitionImmutableList<AntlrDataTypeProperty<?>> foreignKeysByKey = allForeignKeys.partition(
			AntlrDataTypeProperty::isKey
		);
		ImmutableList<AntlrDataTypeProperty<?>> keyForeignKeys = foreignKeysByKey.getSelected();
		ImmutableList<AntlrDataTypeProperty<?>> otherForeignKeys = foreignKeysByKey.getRejected();
		if (keyForeignKeys.isEmpty() || otherForeignKeys.isEmpty())
		{
			return;
		}

		String message = String.format(
			"Association end '%s' has foreign keys %s that are part of the key and foreign keys %s that are not. The foreign keys of an association end must either all be part of the key, or none of them.",
			this,
			keyForeignKeys,
			otherForeignKeys
		);
		compilerAnnotationHolder.add(
			"ERR_FOR_PRT",
			message,
			allForeignKeys.flatCollect(this::getForeignKeyReferences),
			Lists.immutable
				.<IAntlrElement>withAll(allForeignKeys)
				.newWithAll(keyForeignKeys.flatCollect(AntlrProperty::getModifiers).select(AntlrModifier::isKey))
		);
	}

	private void reportInheritedForeignKeys(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		// TODO: Support an association end whose foreign keys are inherited from a superclass and not part of the key.
		ImmutableSet<AntlrClassifier> superClassHierarchy = this.owningClass
			.getSuperClass()
			.map((superClass) -> superClass.getHierarchy().toImmutableSet())
			.orElseGet(Sets.immutable::empty);
		ImmutableList<AntlrDataTypeProperty<?>> inheritedForeignKeys = this.foreignKeys
			.keysView()
			.reject(AntlrDataTypeProperty::isKey)
			.select((foreignKey) -> superClassHierarchy.contains(foreignKey.getOwningClassifier()))
			.toImmutableList();
		if (inheritedForeignKeys.isEmpty())
		{
			return;
		}

		String message = String.format(
			"Association end '%s' has inherited foreign keys %s that are not part of the key. Foreign keys that are not part of the key must be declared in the class of the association end, because inheriting them is not supported yet.",
			this,
			inheritedForeignKeys
		);
		ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> superClassifierReferences = inheritedForeignKeys
			.<AntlrClassifier>collect(AntlrProperty::getOwningClassifier)
			.distinct()
			.flatCollect(this.owningClass::getSuperClassifierReferencesTo)
			.distinct();
		compilerAnnotationHolder.add(
			"ERR_FOR_INH",
			message,
			inheritedForeignKeys.flatCollect(this::getForeignKeyReferences),
			Lists.immutable
				.<IAntlrElement>with(this, this.opposite.classReference, this.owningClass)
				.newWithAll(inheritedForeignKeys)
				.newWithAll(superClassifierReferences)
				.newWithAll(
					superClassifierReferences
						.<AntlrClassifier>collect(AbstractAntlrClassifierReference::getReferencedDeclaration)
						.distinct()
				)
		);
	}

	// </editor-fold>

	@Nonnull
	@Override
	public AntlrClass getOwningClassifier()
	{
		return Objects.requireNonNull(this.owningClass);
	}

	@Override
	public ImmutableList<IAntlrElement> getOwnerReferences()
	{
		return Lists.immutable.with(this.opposite.classReference);
	}

	public void setOwningClass(@Nonnull AntlrClass owningClass)
	{
		if (this.owningClass != null)
		{
			throw new IllegalStateException();
		}
		this.owningClass = Objects.requireNonNull(owningClass);
	}

	public boolean isVersioned()
	{
		return this.opposite.isVersion();
	}

	public AntlrAssociationEnd getOpposite()
	{
		return this.opposite;
	}

	@Nonnull
	@Override
	public ImmutableList<IAntlrElement> getQualifiedNameElements()
	{
		return Lists.immutable.with(this.opposite.getTypeReference(), this);
	}

	public void setOpposite(@Nonnull AntlrAssociationEnd opposite)
	{
		this.opposite = Objects.requireNonNull(opposite);
	}

	@Override
	@Nonnull
	public AssociationEndBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.associationEnd);
	}

	@Nonnull
	@Override
	public AssociationEndContext getElementContext()
	{
		return (AssociationEndContext) super.getElementContext();
	}

	public boolean hasForeignKeys()
	{
		return this.foreignKeys.notEmpty();
	}

	public boolean isFinalImpliedByForeignKeys()
	{
		return this.hasForeignKeys() && this.foreignKeys.keysView().allSatisfy(AntlrDataTypeProperty::isKey);
	}

	@Nonnull
	public ImmutableList<AntlrElement> getForeignKeyModifiers()
	{
		return this.foreignKeys
			.keysView()
			.flatCollect(AntlrDataTypeProperty::getModifiers)
			.select(AntlrModifier::isKey)
			.flatCollect((modifier) ->
				modifier.hasMacro() ? modifier.getMacroElements() : Lists.immutable.<AntlrElement>with(modifier)
			)
			.toImmutableList();
	}

	@Override
	protected ImmutableList<IAntlrElement> getInferredFinalRelatedElements()
	{
		if (this.getModifiersByName("final").noneSatisfy(AntlrElement::hasMacro))
		{
			return Lists.immutable.empty();
		}
		ImmutableList<AntlrDataTypeProperty<?>> foreignKeyProperties = this.foreignKeys.keysView().toImmutableList();
		return Lists.immutable
			.<IAntlrElement>withAll(foreignKeyProperties)
			.newWithAll(foreignKeyProperties.flatCollect(this::getForeignKeyReferences));
	}

	public MutableOrderedMap<AntlrDataTypeProperty<?>, AntlrDataTypeProperty<?>> getForeignKeys()
	{
		return this.foreignKeys;
	}

	@Nonnull
	public String getKeyRelationship()
	{
		return this.foreignKeys
			.keyValuesView()
			.collect((pair) ->
				"this.%s == %s.%s".formatted(pair.getOne().getName(), this.getType().getName(), pair.getTwo().getName())
			)
			.makeString(" && ");
	}

	public void addForeignKeyPropertyMatchingProperty(
		@Nonnull AntlrDataTypeProperty<?> foreignKeyProperty,
		@Nonnull AntlrDataTypeProperty<?> keyProperty,
		@Nonnull AntlrDataTypePropertyReference foreignKeyReference,
		@Nonnull AntlrDataTypePropertyReference keyReference
	)
	{
		this.foreignKeys.put(foreignKeyProperty, keyProperty);
		this.foreignKeyReferences
			.computeIfAbsent(foreignKeyProperty, (ignored) -> Lists.mutable.empty())
			.add(foreignKeyReference);
		this.keyReferences.computeIfAbsent(foreignKeyProperty, (ignored) -> Lists.mutable.empty()).add(keyReference);
		foreignKeyProperty.setKeyMatchingThisForeignKey(this, keyProperty);
		keyProperty.setForeignKeyMatchingThisKey(this, foreignKeyProperty);
	}

	/**
	 * {@return every reference to the foreign key in this end's relationship, one for each key it is matched to}
	 */
	public ListIterable<AntlrDataTypePropertyReference> getForeignKeyReferences(
		@Nonnull AntlrDataTypeProperty<?> foreignKeyProperty
	)
	{
		return this.foreignKeyReferences.get(foreignKeyProperty);
	}

	public ListIterable<AntlrDataTypePropertyReference> getKeyReferences(
		@Nonnull AntlrDataTypeProperty<?> foreignKeyProperty
	)
	{
		return this.keyReferences.get(foreignKeyProperty);
	}

	public boolean isExclusiveWith(@Nonnull AntlrAssociationEnd other)
	{
		return (
			this.owningClass.canShareObjectsWith(other.owningClass) &&
			!this.getType().canShareObjectsWith(other.getType()) &&
			this.getType().hasCommonSuperClassWith(other.getType())
		);
	}

	@Override
	protected String getKindName()
	{
		return "association end";
	}

	public boolean isSourceEnd()
	{
		return this == this.owningAssociation.getSourceEnd();
	}

	public boolean isTargetEnd()
	{
		return this == this.owningAssociation.getTargetEnd();
	}
}
