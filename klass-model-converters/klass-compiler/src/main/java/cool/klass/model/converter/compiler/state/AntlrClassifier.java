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

package cool.klass.model.converter.compiler.state;

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.OverridingMethodsMustInvokeSuper;

import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.parser.AntlrUtils;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEndSignature;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrEnumerationProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.AntlrParameterizedProperty;
import cool.klass.model.converter.compiler.state.property.AntlrProperty;
import cool.klass.model.converter.compiler.state.property.AntlrReferenceProperty;
import cool.klass.model.meta.domain.AbstractClassifier.ClassifierBuilder;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndSignatureContext;
import cool.klass.model.meta.grammar.KlassParser.ClassDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.InterfaceReferenceContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.bag.Bag;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.multimap.list.MutableListMultimap;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.impl.factory.Multimaps;
import org.eclipse.collections.impl.list.Interval;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.impl.tuple.Tuples;
import org.eclipse.collections.impl.utility.Iterate;
import org.eclipse.collections.impl.utility.LazyIterate;

public abstract class AntlrClassifier
	extends AntlrPackageableElement
	implements AntlrType, AntlrTopLevelElement
{
	// <editor-fold desc="AMBIGUOUS">
	public static final AntlrClassifier AMBIGUOUS = new AntlrClassifier(
		new ClassDeclarationContext(AMBIGUOUS_PARENT, -1),
		AntlrCompilationUnit.AMBIGUOUS,
		-1,
		AMBIGUOUS_IDENTIFIER_CONTEXT
	)
	{
		@Override
		public AntlrReferenceProperty<?> getReferencePropertyByName(@Nonnull String name)
		{
			return AntlrReferenceProperty.AMBIGUOUS;
		}

		@Override
		public AntlrDataTypeProperty<?> getDataTypePropertyByName(String name)
		{
			return AntlrDataTypeProperty.AMBIGUOUS;
		}

		@Override
		public String toString()
		{
			return AntlrClassifier.class.getSimpleName() + ".AMBIGUOUS";
		}
	};
	// </editor-fold>

	// <editor-fold desc="NOT_FOUND">
	public static final AntlrClassifier NOT_FOUND = new AntlrClassifier(
		new ClassDeclarationContext(NOT_FOUND_PARENT, -1),
		AntlrCompilationUnit.AMBIGUOUS,
		-1,
		NOT_FOUND_IDENTIFIER_CONTEXT
	)
	{
		@Override
		public AntlrReferenceProperty<?> getReferencePropertyByName(@Nonnull String name)
		{
			return AntlrReferenceProperty.NOT_FOUND;
		}

		@Override
		public AntlrDataTypeProperty<?> getDataTypePropertyByName(String name)
		{
			return AntlrDataTypeProperty.NOT_FOUND;
		}

		@Override
		public String toString()
		{
			return AntlrClassifier.class.getSimpleName() + ".NOT_FOUND";
		}
	};
	// </editor-fold>

	protected final MutableList<AntlrModifier> declaredModifiers = Lists.mutable.empty();
	protected final MutableList<AntlrProperty> declaredProperties = Lists.mutable.empty();
	protected final MutableListMultimap<String, AntlrProperty> declaredPropertiesByName =
		Multimaps.mutable.list.empty();
	protected final MutableList<AntlrDataTypeProperty<?>> declaredDataTypeProperties = Lists.mutable.empty();
	protected final MutableList<AntlrReferenceProperty<?>> declaredReferenceProperties = Lists.mutable.empty();
	protected final MutableList<AntlrAssociationEndSignature> declaredAssociationEndSignatures = Lists.mutable.empty();
	protected final MutableList<AntlrInterface> declaredInterfaces = Lists.mutable.empty();
	// Whether this classifier is itself in an inheritance cycle, set by CircularInheritancePhase
	protected boolean inheritsFromItself;
	// Whether this classifier or anything it inherits from is in an inheritance cycle, set by CircularInheritancePhase before any phase looks up an inherited property
	protected boolean inheritsFromCycle;

	protected final MutableOrderedMap<String, AntlrModifier> declaredModifiersByName = OrderedMapAdapter.adapt(
		new LinkedHashMap<>()
	);
	protected final MutableOrderedMap<ParserRuleContext, AntlrModifier> declaredModifiersByContext =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());
	protected final MutableOrderedMap<String, AntlrDataTypeProperty<?>> declaredDataTypePropertiesByName =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());
	protected final MutableOrderedMap<ParserRuleContext, AntlrDataTypeProperty<?>> declaredDataTypePropertiesByContext =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());
	protected final MutableOrderedMap<String, AntlrReferenceProperty<?>> declaredReferencePropertiesByName =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());
	protected final MutableOrderedMap<
		ParserRuleContext,
		AntlrReferenceProperty<?>
	> declaredReferencePropertiesByContext = OrderedMapAdapter.adapt(new LinkedHashMap<>());
	protected final MutableOrderedMap<String, AntlrAssociationEndSignature> declaredAssociationEndSignaturesByName =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());

	protected final MutableOrderedMap<
		AssociationEndSignatureContext,
		AntlrAssociationEndSignature
	> declaredAssociationEndSignaturesByContext = OrderedMapAdapter.adapt(new LinkedHashMap<>());

	protected AntlrClassifier(
		@Nonnull ParserRuleContext elementContext,
		@Nonnull AntlrCompilationUnit compilationUnitState,
		int ordinal,
		@Nonnull IdentifierContext nameContext
	)
	{
		super(elementContext, compilationUnitState, ordinal, nameContext);
	}

	public abstract AntlrReferenceProperty<?> getReferencePropertyByName(@Nonnull String name);

	public AntlrDataTypeProperty<?> getDataTypePropertyByName(String name)
	{
		return this.<AntlrDataTypeProperty<?>>getNearestDeclaration(
			this.declaredDataTypePropertiesByName.get(name),
			(parent) -> parent.getDataTypePropertyByName(name),
			AntlrEnumerationProperty.NOT_FOUND,
			AntlrDataTypeProperty.AMBIGUOUS
		);
	}

	/**
	 * Returns the declaration that this classifier uses: its own, else what its superclass and interfaces each resolve with the given lookup.
	 * Each parent stops at its own nearest declaration, so only the parents named in this classifier's header are compared.
	 * Among those, a class's declaration wins, then the interface declaration that overrides every other.
	 * When unrelated interfaces declare it, returns the ambiguous sentinel, and reportAmbiguousInheritedProperties reports it once.
	 * Inside an inheritance cycle it also returns the ambiguous sentinel, because the cycle is already reported and a not-found error would only follow from it.
	 */
	protected <T extends AntlrProperty> T getNearestDeclaration(
		T declared,
		Function<? super AntlrClassifier, ? extends T> lookup,
		T notFound,
		T ambiguous
	)
	{
		if (declared != null)
		{
			return declared;
		}
		if (this.inheritsFromCycle)
		{
			return ambiguous;
		}

		ImmutableList<T> inherited = this.getInheritedDeclarations(lookup);
		return getMostSpecific(inherited).orElseGet(() -> inherited.isEmpty() ? notFound : ambiguous);
	}

	/**
	 * Returns the distinct declarations that the superclass and the interfaces named in this classifier's header resolve with the given lookup.
	 */
	private <T extends AntlrProperty> ImmutableList<T> getInheritedDeclarations(
		Function<? super AntlrClassifier, ? extends T> lookup
	)
	{
		return this.getDeclaredParents().<T>collect(lookup).reject(IAntlrElement::isNotFound).distinct();
	}

	/**
	 * Returns a parent's ambiguous result if there is one, otherwise a class's declaration, otherwise the declaration whose interface extends every other declarer.
	 */
	private static <T extends AntlrProperty> Optional<T> getMostSpecific(ImmutableList<T> inherited)
	{
		return inherited
			.detectOptional(IAntlrElement::isAmbiguous)
			.or(() ->
				inherited.detectOptional(
					(each) ->
						each.getOwningClassifier() instanceof AntlrClass ||
						inherited
							.newWithout(each)
							.allSatisfy((other) -> each.getOwningClassifier().isSubTypeOf(other.getOwningClassifier()))
				)
			);
	}

	public AntlrModifier getModifierByName(String name)
	{
		return this.getHierarchy()
			.collect((each) -> each.declaredModifiersByName.get(name))
			.detectIfNone(Objects::nonNull, () -> AntlrModifier.NOT_FOUND);
	}

	@Nonnull
	@Override
	public ClassifierBuilder<?> getElementBuilder()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getElementBuilder() not implemented yet"
		);
	}

	@Nonnull
	@Override
	public ClassifierBuilder<?> getTypeGetter()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getTypeGetter() not implemented yet"
		);
	}

	public final ImmutableList<AntlrProperty> getAllProperties()
	{
		// TODO: Include parameterized properties in a classifier's properties.
		ImmutableList<AntlrProperty> declaredProperties = this.declaredProperties
			.reject(AntlrParameterizedProperty.class::isInstance)
			.toImmutable();
		MutableSet<String> propertyNames = declaredProperties.collect(AntlrNamedElement::getName).toSet();

		ImmutableList<AntlrProperty> inheritedProperties = this.getInheritedProperties().reject((inheritedProperty) ->
			propertyNames.contains(inheritedProperty.getName())
		);

		return declaredProperties.newWithAll(inheritedProperties);
	}

	protected ImmutableList<AntlrProperty> getInheritedProperties()
	{
		if (this.inheritsFromCycle)
		{
			return Lists.immutable.empty();
		}

		return this.declaredInterfaces
			.flatCollect(AntlrClassifier::getAllProperties)
			.distinctBy(AntlrNamedElement::getName)
			.toImmutable();
	}

	public final ImmutableList<AntlrDataTypeProperty<?>> getAllDataTypeProperties()
	{
		MutableSet<String> propertyNames = this.declaredDataTypeProperties.collect(AntlrNamedElement::getName).toSet();

		ImmutableList<AntlrDataTypeProperty<?>> inheritedProperties = this.getInheritedDataTypeProperties().reject(
			(inheritedProperty) -> propertyNames.contains(inheritedProperty.getName())
		);

		return this.declaredDataTypeProperties.toImmutable().newWithAll(inheritedProperties);
	}

	protected ImmutableList<AntlrDataTypeProperty<?>> getInheritedDataTypeProperties()
	{
		if (this.inheritsFromCycle)
		{
			return Lists.immutable.empty();
		}

		return this.declaredInterfaces
			.flatCollect(AntlrClassifier::getAllDataTypeProperties)
			.distinctBy(AntlrNamedElement::getName)
			.toImmutable();
	}

	protected ImmutableList<AntlrModifier> getAllModifiers()
	{
		MutableSet<String> modifierNames = this.declaredModifiers.collect(AntlrModifier::getKeyword).toSet();

		ImmutableList<AntlrModifier> inheritedModifiers = this.getInheritedModifiers().reject((inheritedProperty) ->
			modifierNames.contains(inheritedProperty.getKeyword())
		);

		return this.declaredModifiers.toImmutable().newWithAll(inheritedModifiers);
	}

	protected ImmutableList<AntlrModifier> getInheritedModifiers()
	{
		if (this.inheritsFromCycle)
		{
			return Lists.immutable.empty();
		}

		return this.declaredInterfaces
			.flatCollect(AntlrClassifier::getAllModifiers)
			.distinctBy(AntlrModifier::getKeyword)
			.toImmutable();
	}

	public boolean isUser()
	{
		return false;
	}

	public boolean isTransient()
	{
		return this.getAllModifiers().anySatisfy(AntlrModifier::isTransient);
	}

	public void enterDataTypeProperty(@Nonnull AntlrDataTypeProperty<?> antlrDataTypeProperty)
	{
		Objects.requireNonNull(antlrDataTypeProperty);
		this.declaredProperties.add(antlrDataTypeProperty);
		this.declaredPropertiesByName.put(antlrDataTypeProperty.getName(), antlrDataTypeProperty);
		this.declaredDataTypeProperties.add(antlrDataTypeProperty);
		this.declaredDataTypePropertiesByName.compute(antlrDataTypeProperty.getName(), (name, builder) ->
			builder == null ? antlrDataTypeProperty : AntlrDataTypeProperty.AMBIGUOUS
		);
		AntlrDataTypeProperty<?> duplicate = this.declaredDataTypePropertiesByContext.put(
			antlrDataTypeProperty.getElementContext(),
			antlrDataTypeProperty
		);
		if (duplicate != null)
		{
			throw new AssertionError();
		}
	}

	public AntlrDataTypeProperty<?> getDeclaredDataTypePropertyByContext(@Nonnull ParserRuleContext ctx)
	{
		Objects.requireNonNull(ctx);
		return this.declaredDataTypePropertiesByContext.get(ctx);
	}

	public AntlrAssociationEndSignature getDeclaredAssociationEndSignatureByContext(
		@Nonnull AssociationEndSignatureContext ctx
	)
	{
		Objects.requireNonNull(ctx);
		return this.declaredAssociationEndSignaturesByContext.get(ctx);
	}

	public AntlrReferenceProperty<?> getDeclaredReferencePropertyByContext(@Nonnull ParserRuleContext ctx)
	{
		Objects.requireNonNull(ctx);
		return this.declaredReferencePropertiesByContext.get(ctx);
	}

	public void enterAssociationEndSignature(@Nonnull AntlrAssociationEndSignature associationEndSignature)
	{
		Objects.requireNonNull(associationEndSignature);
		this.declaredProperties.add(associationEndSignature);
		this.declaredPropertiesByName.put(associationEndSignature.getName(), associationEndSignature);
		this.declaredAssociationEndSignatures.add(associationEndSignature);
		this.declaredAssociationEndSignaturesByName.compute(associationEndSignature.getName(), (name, builder) ->
			builder == null ? associationEndSignature : AntlrAssociationEndSignature.AMBIGUOUS
		);
		AntlrAssociationEndSignature duplicate1 = this.declaredAssociationEndSignaturesByContext.put(
			associationEndSignature.getElementContext(),
			associationEndSignature
		);
		if (duplicate1 != null)
		{
			throw new AssertionError();
		}

		this.declaredReferenceProperties.add(associationEndSignature);
		this.declaredReferencePropertiesByName.compute(associationEndSignature.getName(), (name, builder) ->
			builder == null ? associationEndSignature : AntlrAssociationEndSignature.AMBIGUOUS
		);
		AntlrReferenceProperty<?> duplicate2 = this.declaredReferencePropertiesByContext.put(
			associationEndSignature.getElementContext(),
			associationEndSignature
		);
		if (duplicate2 != null)
		{
			throw new AssertionError();
		}
	}

	public void enterModifier(@Nonnull AntlrModifier modifier)
	{
		Objects.requireNonNull(modifier);
		this.declaredModifiers.add(modifier);
		this.declaredModifiersByName.compute(modifier.getKeyword(), (name, builder) ->
			builder == null ? modifier : AntlrModifier.AMBIGUOUS
		);

		AntlrModifier duplicate = this.declaredModifiersByContext.put(modifier.getElementContext(), modifier);
		if (duplicate != null)
		{
			throw new AssertionError();
		}
	}

	public MutableList<AntlrModifier> getDeclaredModifiers()
	{
		return this.declaredModifiers.asUnmodifiable();
	}

	public AntlrModifier getDeclaredModifierByContext(@Nonnull ParserRuleContext modifierContext)
	{
		Objects.requireNonNull(modifierContext);
		return this.declaredModifiersByContext.get(modifierContext);
	}

	public int getNumClassifierModifiers()
	{
		return this.declaredModifiers.size();
	}

	public void enterImplementsDeclaration(@Nonnull AntlrInterface iface)
	{
		Objects.requireNonNull(iface);
		this.declaredInterfaces.add(iface);
	}

	// <editor-fold desc="Report Compiler Errors">
	@Override
	@OverridingMethodsMustInvokeSuper
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportDuplicatePropertyNames(compilerAnnotationHolder);
		this.reportMultiplePropertiesWithModifiers(compilerAnnotationHolder, this.declaredDataTypeProperties, "id");
		this.reportMultiplePropertiesWithModifiers(
			compilerAnnotationHolder,
			this.declaredDataTypeProperties,
			"version"
		);
		this.reportMultiplePropertiesWithModifiers(
			compilerAnnotationHolder,
			this.declaredDataTypeProperties,
			"createdBy"
		);
		this.reportMultiplePropertiesWithModifiers(
			compilerAnnotationHolder,
			this.declaredDataTypeProperties,
			"lastUpdatedBy"
		);
		this.reportMultiplePropertiesWithModifiers(
			compilerAnnotationHolder,
			this.declaredReferenceProperties,
			"version"
		);
		this.reportMultiplePropertiesWithModifiers(
			compilerAnnotationHolder,
			this.declaredReferenceProperties,
			"createdBy"
		);
		this.reportMultiplePropertiesWithModifiers(
			compilerAnnotationHolder,
			this.declaredReferenceProperties,
			"lastUpdatedBy"
		);
		this.reportIdAndKeyProperties(compilerAnnotationHolder);
		this.reportInterfaceNotFound(compilerAnnotationHolder);
		this.reportCircularInheritance(compilerAnnotationHolder);
		if (!this.inheritsFromCycle)
		{
			this.reportRedundantInterface(compilerAnnotationHolder);
			MutableListMultimap<String, AntlrProperty> inheritedNameConflicts = this.getInheritedNameConflicts();
			this.reportAmbiguousInheritedProperties(compilerAnnotationHolder, inheritedNameConflicts);
			this.reportInheritedNameConflicts(compilerAnnotationHolder, inheritedNameConflicts);
			this.reportForwardReference(compilerAnnotationHolder);
		}
		this.reportPropertyDeclarationOrder(compilerAnnotationHolder);
		this.reportRedundantTemporalModifiers(compilerAnnotationHolder);
	}

	private void reportAmbiguousInheritedProperties(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull MutableListMultimap<String, AntlrProperty> inheritedNameConflicts
	)
	{
		// Each element lists the unrelated declarations of one name.
		ImmutableList<ImmutableList<AntlrProperty>> ambiguous = this.getAllProperties()
			.collect(AntlrNamedElement::getName)
			.reject(this.declaredPropertiesByName::containsKey)
			// ERR_OVR_INH already lists every inherited definition of this name.
			.reject(inheritedNameConflicts::containsKey)
			.collect((name) -> this.getInheritedDeclarations((parent) -> parent.getPropertyByName(name)))
			.select((inherited) -> inherited.notEmpty() && getMostSpecific(inherited).isEmpty());
		if (ambiguous.isEmpty())
		{
			return;
		}

		ImmutableList<String> descriptions = ambiguous.collect((inherited) ->
			String.format(
				"property '%s' from unrelated interfaces %s",
				inherited.getFirst().getName(),
				inherited.collect((each) -> "'" + each.getOwningClassifier().getName() + "'").makeString(" and ")
			)
		);
		String message = String.format(
			"%s '%s' inherits %s. Expected '%s' to declare %s.",
			this instanceof AntlrClass ? "Class" : "Interface",
			this.getName(),
			descriptions.size() == 1 ?
				descriptions.getOnly() :
				descriptions.take(descriptions.size() - 1).makeString(", ") + ", and " + descriptions.getLast(),
			this.getName(),
			descriptions.size() == 1 ? "it" : "them"
		);
		ImmutableList<ParserRuleContext> parentReferences = this.getOffendingParentReferences()
			.select((parent) ->
				ambiguous.anySatisfy((inherited) ->
					inherited.contains(parent.getOne().getPropertyByName(inherited.getFirst().getName()))
				)
			)
			.collect(Pair::getTwo);
		compilerAnnotationHolder.add("ERR_OVR_AMB", message, this, parentReferences);
	}

	/**
	 * Returns the data type property that this classifier uses for the name, else the reference property.
	 */
	private AntlrProperty getPropertyByName(String name)
	{
		AntlrDataTypeProperty<?> dataTypeProperty = this.getDataTypePropertyByName(name);
		return dataTypeProperty.isNotFound() ? this.getReferencePropertyByName(name) : dataTypeProperty;
	}

	/**
	 * Returns, by name, each inherited property that conflicts here first with another inherited property of the same name, nearest first.
	 */
	private MutableListMultimap<String, AntlrProperty> getInheritedNameConflicts()
	{
		// TODO: Simplify this and isNewInheritedNameConflict, which may be possible once every kind of property, such as parameterized properties, is handled consistently, and the inheritance rules match Java's for every kind of property.
		MutableListMultimap<String, AntlrProperty> result = Multimaps.mutable.list.empty();
		this.getHierarchy()
			.reject((each) -> each == this)
			.flatCollect((each) -> each.declaredProperties)
			.reject(AntlrAssociationEndSignature.class::isInstance)
			.reject((each) -> this.declaredPropertiesByName.containsKey(each.getName()))
			.groupBy(AntlrNamedElement::getName)
			.forEachKeyMultiValues((name, properties) ->
				result.putAll(
					name,
					Iterate.select(properties, (each) ->
						Iterate.anySatisfy(properties, (other) -> this.isNewInheritedNameConflict(each, other))
					)
				)
			);
		return result;
	}

	private void reportInheritedNameConflicts(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull MutableListMultimap<String, AntlrProperty> inheritedNameConflicts
	)
	{
		inheritedNameConflicts.forEachKeyMultiValues((name, properties) ->
		{
			ImmutableList<AntlrProperty> conflicting = Lists.immutable.withAll(properties);
			ImmutableList<String> descriptions = conflicting.collect((each) ->
				String.format(
					"%s '%s.%s'",
					AntlrProperty.getPropertyKind(each),
					each.getOwningClassifier().getName(),
					name
				)
			);
			String message = String.format(
				"%s '%s' inherits %s and %s with the same name.",
				this instanceof AntlrClass ? "Class" : "Interface",
				this.getName(),
				descriptions.take(descriptions.size() - 1).makeString(", "),
				descriptions.getLast()
			);
			ImmutableList<AntlrClassifier> owners = conflicting.collect(AntlrProperty::getOwningClassifier);
			MutableList<Pair<IAntlrElement, ParserRuleContext>> offendingElements = Lists.mutable.empty();
			this.getOffendingParentReferences()
				.select((parent) -> parent.getOne().getHierarchy().anySatisfy(owners::contains))
				.forEach((parent) -> offendingElements.add(Tuples.pair(this, parent.getTwo())));
			conflicting.forEach((each) -> offendingElements.add(Tuples.pair(each, each.getNameContext())));
			compilerAnnotationHolder.add("ERR_OVR_INH", message, offendingElements);
		});
	}

	/**
	 * Returns whether two inherited properties with the same name conflict here first: neither classifier inherits the other, and no declared parent of this classifier inherits both.
	 */
	private boolean isNewInheritedNameConflict(@Nonnull AntlrProperty property, @Nonnull AntlrProperty other)
	{
		AntlrClassifier propertyClassifier = property.getOwningClassifier();
		AntlrClassifier otherClassifier = other.getOwningClassifier();
		return (
			property != other &&
			!property.mayShareNameWith(other) &&
			!propertyClassifier.isSubTypeOf(otherClassifier) &&
			!otherClassifier.isSubTypeOf(propertyClassifier) &&
			this.getDeclaredParents()
				.collect(AntlrClassifier::getHierarchy)
				.noneSatisfy(
					(hierarchy) -> hierarchy.contains(propertyClassifier) && hierarchy.contains(otherClassifier)
				)
		);
	}

	/**
	 * Returns the superclass and the interfaces that this classifier names in its header, each with its reference there.
	 */
	protected ImmutableList<Pair<AntlrClassifier, ParserRuleContext>> getOffendingParentReferences()
	{
		return this.declaredInterfaces
			.<Pair<AntlrClassifier, ParserRuleContext>>collectWithIndex((each, index) ->
				Tuples.pair(each, this.getOffendingInterfaceReference(index))
			)
			.toImmutable();
	}

	private void reportDuplicatePropertyNames(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		Bag<String> duplicatePropertyNames = this.getDuplicatePropertyNames();
		// TODO: Report duplicate names and errors of parameterized properties here, instead of only their errors in AntlrClass.reportErrors.
		ImmutableList<AntlrProperty> declaredProperties = this.declaredProperties
			.reject(AntlrParameterizedProperty.class::isInstance)
			.toImmutable();
		declaredProperties
			.select((property) -> duplicatePropertyNames.contains(property.getName()))
			// A duplicate generated by an in-place macro lives in another compilation unit grafted into the same parse tree, so it counts as the same file.
			.groupBy((property) ->
				Tuples.pair(property.getName(), AntlrUtils.getRootContext(property.getElementContext()))
			)
			.forEachKeyMultiValues((nameAndFile, properties) ->
			{
				// Report the duplicates in one file once, at the first of them.
				ImmutableList<AntlrProperty> duplicatesInSameFile = Lists.immutable.withAll(properties);
				var firstDuplicate = duplicatesInSameFile
					.asLazy()
					.reject((each) -> each.getCompilationUnit().get().isGrafted())
					.minByOptional((each) -> each.getNameContext().getStart().getTokenIndex())
					.orElseGet(duplicatesInSameFile::getFirst);
				firstDuplicate.reportDuplicatePropertyName(
					compilerAnnotationHolder,
					duplicatesInSameFile.reject((each) -> each == firstDuplicate)
				);
			});
		declaredProperties.forEachWith(AntlrProperty::reportErrors, compilerAnnotationHolder);
	}

	protected <T extends AntlrProperty> void reportMultiplePropertiesWithModifiers(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		MutableList<T> properties,
		String... modifiersArray
	)
	{
		ImmutableList<String> modifiers = Lists.immutable.with(modifiersArray);
		MutableList<T> duplicatePropertyWithModifiers = properties.select((property) ->
			modifiers.allSatisfy((modifier) -> property.getModifiers().anySatisfyWith(AntlrModifier::is, modifier))
		);

		if (duplicatePropertyWithModifiers.size() <= 1)
		{
			return;
		}

		for (AntlrProperty property : duplicatePropertyWithModifiers)
		{
			property.reportDuplicatePropertyWithModifiers(compilerAnnotationHolder, modifiers);
		}
	}

	private void reportIdAndKeyProperties(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		MutableList<AntlrDataTypeProperty<?>> idProperties = this.declaredDataTypeProperties.select(
			AntlrDataTypeProperty::isId
		);
		if (idProperties.isEmpty())
		{
			return;
		}

		ImmutableList<AntlrDataTypeProperty<?>> nonIdKeyProperties = this.getAllKeyProperties().reject(
			AntlrDataTypeProperty::isId
		);
		if (nonIdKeyProperties.isEmpty())
		{
			return;
		}

		String message = String.format(
			"Class '%s' may have id properties or non-id key properties, but not both. Id properties: %s. Non-id key properties: %s.",
			this.getName(),
			idProperties.collect(AntlrNamedElement::getName).makeString(),
			nonIdKeyProperties.collect(AntlrNamedElement::getName).makeString()
		);
		ImmutableList<AntlrDataTypeProperty<?>> offendingProperties = this.declaredDataTypeProperties
			.select((property) -> property.isId() || property.isKey())
			.toImmutable();
		compilerAnnotationHolder.add(
			"ERR_KEY_IDS",
			message,
			this,
			this.getSurroundingElements().newWithAll(offendingProperties),
			offendingProperties.collect(AntlrNamedElement::getNameContext)
		);
	}

	private void reportInterfaceNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		for (var i = 0; i < this.declaredInterfaces.size(); i++)
		{
			AntlrInterface iface = this.declaredInterfaces.get(i);
			if (iface.isNotFound())
			{
				InterfaceReferenceContext offendingToken = this.getOffendingInterfaceReference(i);
				String message = String.format("Cannot find interface '%s'.", offendingToken.getText());
				compilerAnnotationHolder.add("ERR_IMP_INT", message, this, offendingToken);
			}
		}
	}

	private void reportRedundantInterface(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		MutableSet<AntlrInterface> visitedInterfaces = Sets.mutable.empty();

		for (var i = 0; i < this.declaredInterfaces.size(); i++)
		{
			AntlrInterface iface = this.declaredInterfaces.get(i);
			if (iface.isNotFound())
			{
				continue;
			}

			if (visitedInterfaces.add(iface))
			{
				ImmutableList<ParserRuleContext> references = Interval.fromTo(i, this.declaredInterfaces.size() - 1)
					.select((each) -> this.declaredInterfaces.get(each) == iface)
					.<ParserRuleContext>collect(this::getOffendingInterfaceReference)
					.toImmutableList();
				if (references.size() > 1)
				{
					String message = String.format(
						"Interface '%s' appears more than once in the implements clause of '%s'.",
						iface.getName(),
						this.getName()
					);
					compilerAnnotationHolder.add("ERR_DUP_INT", message, this, references);
				}
			}

			if (this.isInterfaceRedundant(i, iface))
			{
				InterfaceReferenceContext offendingToken = this.getOffendingInterfaceReference(i);
				String message = String.format("Redundant interface '%s'.", offendingToken.getText());
				compilerAnnotationHolder.add("ERR_RED_INT", message, this, offendingToken);
			}
		}
	}

	private void reportRedundantTemporalModifiers(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		boolean hasSystemTemporal = this.declaredModifiers.anySatisfy(AntlrModifier::isSystemTemporal);
		boolean hasValidTemporal = this.declaredModifiers.anySatisfy(AntlrModifier::isValidTemporal);
		boolean hasBitemporal = this.declaredModifiers.anySatisfy(AntlrModifier::isBitemporal);

		if (!hasBitemporal || (!hasSystemTemporal && !hasValidTemporal))
		{
			return;
		}

		MutableList<AntlrModifier> temporalModifiers = this.declaredModifiers.select(AntlrModifier::isTemporal);

		String message = String.format(
			"Class '%s' has redundant temporal modifiers. The 'bitemporal' modifier is redundant with 'systemTemporal' and 'validTemporal'.",
			this.getName()
		);

		compilerAnnotationHolder.add(
			"ERR_RED_TMP",
			message,
			this,
			temporalModifiers.collect(AntlrModifier::getElementContext).toImmutable()
		);
	}

	/**
	 * Called by CircularInheritancePhase after it has detected every declared parent outside this classifier's inheritance cycle.
	 * A detected parent's inheritsFromCycle already covers all of its own ancestors, so checking one level of parents covers the whole hierarchy.
	 */
	public void recordCircularInheritance(boolean inheritsFromItself)
	{
		this.inheritsFromItself = inheritsFromItself;
		this.inheritsFromCycle =
			this.inheritsFromItself || this.getDeclaredParents().anySatisfy((parent) -> parent.inheritsFromCycle);
	}

	public ImmutableList<AntlrClassifier> getDeclaredParents()
	{
		return this.getSuperClass()
			.<ImmutableList<AntlrClassifier>>map(Lists.immutable::with)
			.orElseGet(Lists.immutable::empty)
			.newWithAll(this.declaredInterfaces);
	}

	protected void reportCircularInheritance(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".reportCircularInheritance() not implemented yet"
		);
	}

	protected void reportPropertyDeclarationOrder(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<AntlrDataTypeProperty<?>> dataTypeProperties = this.declaredDataTypeProperties
			.reject(AntlrElement::hasMacro)
			.toImmutable();

		MutableList<AntlrDataTypeProperty<?>> orderedDataTypeProperties = Lists.mutable.empty();

		ImmutableList<AntlrDataTypeProperty<?>> foreignKeys = dataTypeProperties.select(
			AntlrDataTypeProperty::isForeignKey
		);

		ImmutableList<AntlrDataTypeProperty<?>> keysAndForeignKeys = foreignKeys
			.select(AntlrDataTypeProperty::isKey)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(keysAndForeignKeys);
		ImmutableList<AntlrDataTypeProperty<?>> keys = dataTypeProperties
			.select(AntlrDataTypeProperty::isKey)
			.reject(AntlrDataTypeProperty::isForeignKey)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(keys);
		ImmutableList<AntlrDataTypeProperty<?>> nonKeyForeignKeys = foreignKeys
			.reject(AntlrDataTypeProperty::isKey)
			.reject(AntlrDataTypeProperty::isCreatedBy)
			.reject(AntlrDataTypeProperty::isLastUpdatedBy)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(nonKeyForeignKeys);
		ImmutableList<AntlrDataTypeProperty<?>> system = dataTypeProperties
			.select(AntlrDataTypeProperty::isSystemRange)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(system);
		ImmutableList<AntlrDataTypeProperty<?>> systemFrom = dataTypeProperties
			.select(AntlrDataTypeProperty::isSystemFrom)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(systemFrom);
		ImmutableList<AntlrDataTypeProperty<?>> systemTo = dataTypeProperties
			.select(AntlrDataTypeProperty::isSystemTo)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(systemTo);
		ImmutableList<AntlrDataTypeProperty<?>> valid = dataTypeProperties
			.select(AntlrDataTypeProperty::isValidRange)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(valid);
		ImmutableList<AntlrDataTypeProperty<?>> validFrom = dataTypeProperties
			.select(AntlrDataTypeProperty::isValidFrom)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(validFrom);
		ImmutableList<AntlrDataTypeProperty<?>> validTo = dataTypeProperties
			.select(AntlrDataTypeProperty::isValidTo)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(validTo);
		ImmutableList<AntlrDataTypeProperty<?>> createdBy = dataTypeProperties
			.select(AntlrDataTypeProperty::isCreatedBy)
			.reject(AntlrDataTypeProperty::isKey)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(createdBy);
		ImmutableList<AntlrDataTypeProperty<?>> createdOn = dataTypeProperties
			.select(AntlrDataTypeProperty::isCreatedOn)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(createdOn);
		ImmutableList<AntlrDataTypeProperty<?>> lastUpdatedBy = dataTypeProperties
			.select(AntlrDataTypeProperty::isLastUpdatedBy)
			.reject(AntlrDataTypeProperty::isKey)
			.reject(orderedDataTypeProperties::contains);
		orderedDataTypeProperties.addAllIterable(lastUpdatedBy);
		ImmutableList<AntlrDataTypeProperty<?>> otherDataTypeProperties = dataTypeProperties.reject(
			orderedDataTypeProperties::contains
		);
		orderedDataTypeProperties.addAllIterable(otherDataTypeProperties);

		if (!orderedDataTypeProperties.equals(orderedDataTypeProperties.distinct()))
		{
			throw new AssertionError(orderedDataTypeProperties);
		}

		if (!dataTypeProperties.equals(orderedDataTypeProperties))
		{
			String allAdditionalContext =
				"" +
				this.getContext("keys and foreign keys:     ", keysAndForeignKeys) +
				this.getContext("keys:                      ", keys) +
				this.getContext("foreign keys but not keys: ", nonKeyForeignKeys) +
				this.getContext("system range:              ", system) +
				this.getContext("system from:               ", systemFrom) +
				this.getContext("system to:                 ", systemTo) +
				this.getContext("valid range:               ", valid) +
				this.getContext("valid from:                ", validFrom) +
				this.getContext("valid to:                  ", validTo) +
				this.getContext("created by:                ", createdBy) +
				this.getContext("created on:                ", createdOn) +
				this.getContext("last updated by:           ", lastUpdatedBy) +
				this.getContext("Other:                     ", otherDataTypeProperties);

			String message = String.format(
				"The properties of class '%s' are not declared in the correct order. Expected '%s' but found '%s'.%n%s",
				this.getName(),
				orderedDataTypeProperties.collect(AntlrNamedElement::getName),
				dataTypeProperties.collect(AntlrNamedElement::getName),
				allAdditionalContext
			);
			compilerAnnotationHolder.add("ERR_DTP_ORD", message, this);
		}
	}

	@Nonnull
	private String getContext(String description, ImmutableList<AntlrDataTypeProperty<?>> properties)
	{
		return properties.isEmpty() ? "" : description + properties.collect(AntlrNamedElement::getName) + ".\n";
	}

	@OverridingMethodsMustInvokeSuper
	public void reportAuditErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.reportAuditErrors(compilerAnnotationHolder, this.declaredModifiers, this);
		this.declaredDataTypeProperties.each((each) -> each.reportAuditErrors(compilerAnnotationHolder));
	}

	protected void reportForwardReference(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		for (var i = 0; i < this.declaredInterfaces.size(); i++)
		{
			AntlrInterface iface = this.declaredInterfaces.get(i);
			if (this.isForwardReference(iface))
			{
				String message = String.format(
					"Class '%s' is declared on line %d and has a forward reference to implemented interface '%s' which is declared later in the source file '%s' on line %d.",
					this.getName(),
					this.getElementContext().getStart().getLine(),
					iface.getName(),
					this.getCompilationUnit().get().getSourceName(),
					iface.getElementContext().getStart().getLine()
				);
				compilerAnnotationHolder.add("ERR_FWD_REF", message, this, this.getOffendingInterfaceReference(i));
			}
		}
	}

	// </editor-fold>

	protected boolean isInterfaceRedundant(int index, @Nonnull AntlrInterface iface)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".isInterfaceRedundant() not implemented yet"
		);
	}

	protected boolean interfaceNotAtIndexImplements(int index, @Nonnull AntlrInterface iface)
	{
		return Interval.zeroTo(this.declaredInterfaces.size() - 1)
			.asLazy()
			.reject((i) -> i == index)
			.collect(this.declaredInterfaces::get)
			.anySatisfyWith(AntlrClassifier::implementsInterface, iface);
	}

	protected InterfaceReferenceContext getOffendingInterfaceReference(int index)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getOffendingInterfaceReference() not implemented yet"
		);
	}

	protected Bag<String> getDuplicatePropertyNames()
	{
		return this.declaredPropertiesByName.keyBag().selectByOccurrences((occurrences) -> occurrences > 1);
	}

	public boolean isSubTypeOf(AntlrClassifier classifier)
	{
		if (classifier instanceof AntlrInterface iface)
		{
			return this.implementsInterface(iface);
		}

		if (classifier instanceof AntlrClass klass)
		{
			if (this instanceof AntlrClass thisClass)
			{
				return thisClass.isSubClassOf(klass);
			}
			return false;
		}

		throw new AssertionError(
			"Expected AntlrInterface or AntlrClass but found " + classifier.getClass().getSimpleName()
		);
	}

	@OverridingMethodsMustInvokeSuper
	public boolean implementsInterface(AntlrInterface iface)
	{
		return (
			this.declaredInterfaces.contains(iface) ||
			this.declaredInterfaces.anySatisfyWith(AntlrClassifier::implementsInterface, iface)
		);
	}

	public ImmutableList<AntlrDataTypeProperty<?>> getAllKeyProperties()
	{
		return this.getAllDataTypeProperties().select(AntlrDataTypeProperty::isKey);
	}

	public ImmutableList<AntlrDataTypeProperty<?>> getOverriddenDataTypeProperties(String name)
	{
		return this.getHierarchy()
			.<AntlrDataTypeProperty<?>>collect((each) -> each.declaredDataTypePropertiesByName.get(name))
			.select(Objects::nonNull)
			.toList()
			.toImmutable();
	}

	public Optional<AntlrClass> getSuperClass()
	{
		return Optional.empty();
	}

	/**
	 * Returns the properties that this classifier declares with the name.
	 */
	public ImmutableList<AntlrProperty> getDeclaredPropertiesNamed(String name)
	{
		return this.declaredPropertiesByName.get(name).toImmutable();
	}

	/**
	 * Returns this classifier, then its superclass and everything that inherits, then each of its interfaces and everything they inherit, so that a lookup finds the nearest declaration first.
	 * The walk is lazy, so a lookup stops at the first classifier that declares what it looks for.
	 * Each classifier appears once, and a classifier whose hierarchy reaches a cycle walks only itself.
	 */
	public LazyIterable<AntlrClassifier> getHierarchy()
	{
		LazyIterable<AntlrClassifier> self = Lists.immutable.<AntlrClassifier>with(this).asLazy();
		if (this.inheritsFromCycle)
		{
			return self;
		}
		return LazyIterate.concatenate(
			self,
			this.getDeclaredParents().asLazy().flatCollect(AntlrClassifier::getHierarchy)
		).distinct();
	}
}
