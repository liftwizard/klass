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

import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.parser.AntlrUtils;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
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
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.LazyIterable;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.Bag;
import org.eclipse.collections.api.block.function.Function;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.multimap.list.MutableListMultimap;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.factory.Multimaps;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.impl.utility.LazyIterate;

public abstract class AntlrClassifier
	extends AntlrPackageableElement
	implements AntlrType, AntlrTopLevelElement, AntlrInterfaceReferenceOwner
{
	private static final ImmutableList<ImmutableList<String>> MODIFIERS_OF_AT_MOST_ONE_DATA_TYPE_PROPERTY =
		Lists.immutable.with(
			Lists.immutable.with("id"),
			Lists.immutable.with("version"),
			Lists.immutable.with("createdBy"),
			Lists.immutable.with("createdOn"),
			Lists.immutable.with("lastUpdatedBy"),
			Lists.immutable.with("system"),
			Lists.immutable.with("valid")
		);

	private static final ImmutableList<String> BOUND_MODIFIERS = Lists.immutable.with("from", "to");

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
	protected final MutableList<AntlrInterfaceReference> interfaceReferences = Lists.mutable.empty();
	protected final MutableListMultimap<String, AntlrInterfaceReference> interfaceReferencesByName =
		Multimaps.mutable.list.empty();
	// Whether this classifier is itself in an inheritance cycle, set by CircularInheritancePhase
	protected boolean inheritsFromItself;
	protected AntlrClassifier stronglyConnectedComponentRoot;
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
			(superClassifier) -> superClassifier.getDataTypePropertyByName(name),
			AntlrEnumerationProperty.NOT_FOUND,
			AntlrDataTypeProperty.AMBIGUOUS
		);
	}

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
		return this.getDeclaredSuperClassifiers()
			.<T>collect(lookup)
			.reject(IAntlrElement::isNotFound)
			.distinct()
			.toImmutableList();
	}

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

	public ImmutableList<AntlrParameterizedProperty> getParameterizedPropertiesByName(@Nonnull String name)
	{
		return this.getHierarchy()
			.flatCollectWith(AntlrClassifier::getDeclaredPropertiesNamed, name)
			.selectInstancesOf(AntlrParameterizedProperty.class)
			.toImmutableList();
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

		return this.getDeclaredInterfaces()
			.flatCollect(AntlrClassifier::getAllProperties)
			.toImmutableList()
			.distinctBy(AntlrNamedElement::getName);
	}

	public ImmutableList<AntlrDataTypeProperty<?>> getInheritedFirstDataTypeProperties()
	{
		if (this.inheritsFromCycle)
		{
			return this.declaredDataTypeProperties.toImmutable();
		}
		return this.getDeclaredInterfaces()
			.flatCollect(AntlrClassifier::getInheritedFirstDataTypeProperties)
			.toImmutableList()
			.newWithAll(
				this.getSuperClass()
					.map(AntlrClassifier::getInheritedFirstDataTypeProperties)
					.orElseGet(Lists.immutable::empty)
			)
			.newWithAll(this.declaredDataTypeProperties)
			.toReversed()
			.distinctBy(AntlrNamedElement::getName)
			.toReversed();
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

		return this.getDeclaredInterfaces()
			.flatCollect(AntlrClassifier::getAllDataTypeProperties)
			.toImmutableList()
			.distinctBy(AntlrNamedElement::getName);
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

		return this.getDeclaredInterfaces()
			.flatCollect(AntlrClassifier::getAllModifiers)
			.toImmutableList()
			.distinctBy(AntlrModifier::getKeyword);
	}

	public boolean isUser()
	{
		return false;
	}

	public boolean isTransient()
	{
		return this.getAllModifiers().anySatisfy(AntlrModifier::isTransient);
	}

	public boolean isSystemTemporal()
	{
		return this.getAllDataTypeProperties().anySatisfy(AntlrDataTypeProperty::isSystemRange);
	}

	public boolean isValidTemporal()
	{
		return this.getAllDataTypeProperties().anySatisfy(AntlrDataTypeProperty::isValidRange);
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

	protected LazyIterable<AntlrInterface> getDeclaredInterfaces()
	{
		return this.interfaceReferences.asLazy().collect(AntlrInterfaceReference::getReferencedDeclaration);
	}

	@Override
	public void enterInterfaceReference(@Nonnull AntlrInterfaceReference interfaceReference)
	{
		this.interfaceReferences.add(Objects.requireNonNull(interfaceReference));
		AntlrInterface iface = interfaceReference.getReferencedDeclaration();
		if (!iface.isNotFound())
		{
			this.interfaceReferencesByName.put(iface.getName(), interfaceReference);
		}
	}

	// <editor-fold desc="Report Compiler Errors">
	@Override
	@OverridingMethodsMustInvokeSuper
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<String> mixedMemberNames = this.getMixedMemberNames();
		this.reportMembersOfDifferentKinds(compilerAnnotationHolder, mixedMemberNames);
		// TODO: Report a data type property that overrides an inherited property with a different type.
		this.reportDuplicatePropertyNames(compilerAnnotationHolder, mixedMemberNames);
		for (ImmutableList<String> modifiers : MODIFIERS_OF_AT_MOST_ONE_DATA_TYPE_PROPERTY)
		{
			this.reportMultiplePropertiesWithModifiers(
				compilerAnnotationHolder,
				this.declaredDataTypeProperties,
				modifiers
			);
		}
		for (String modifier : Lists.immutable.with("version", "createdBy", "lastUpdatedBy"))
		{
			this.reportMultiplePropertiesWithModifiers(
				compilerAnnotationHolder,
				this.declaredReferenceProperties,
				Lists.immutable.with(modifier)
			);
		}
		this.reportIdAndKeyProperties(compilerAnnotationHolder);
		this.reportInterfaceNotFound(compilerAnnotationHolder);
		this.reportCircularInheritance(compilerAnnotationHolder);
		if (!this.inheritsFromCycle)
		{
			this.reportRedundantInterface(compilerAnnotationHolder);
			this.reportAmbiguousInheritedProperties(compilerAnnotationHolder, mixedMemberNames);
			this.reportForwardReference(compilerAnnotationHolder);
		}
		this.reportPropertyDeclarationOrder(compilerAnnotationHolder);
		this.reportRedundantTemporalModifiers(compilerAnnotationHolder);
		this.reportForeignKeysMatchedOnlyByFilteredRelationships(compilerAnnotationHolder);
	}

	private void reportAmbiguousInheritedProperties(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<String> mixedMemberNames
	)
	{
		// Each element lists the unrelated declarations of one name.
		ImmutableList<ImmutableList<AntlrProperty>> ambiguous = this.getAllProperties()
			.collect(AntlrNamedElement::getName)
			.reject(this.declaredPropertiesByName::containsKey)
			// ERR_MEM_KND already lists every inherited definition of this name.
			.reject(mixedMemberNames::contains)
			.collect((name) ->
				this.getInheritedDeclarations((superClassifier) -> superClassifier.getPropertyByName(name))
			)
			.select((inherited) -> inherited.notEmpty() && getMostSpecific(inherited).isEmpty());
		if (ambiguous.isEmpty())
		{
			return;
		}

		ImmutableList<String> descriptions = ambiguous.collect((inherited) ->
			String.format(
				"property '%s' from unrelated interfaces %s",
				inherited.getFirst().getName(),
				inherited.collect((each) -> "'" + each.getOwningClassifier() + "'").makeString(" and ")
			)
		);
		String message = String.format(
			"%s '%s' inherits %s. Expected '%s' to declare %s.",
			this.getClassifierKind(),
			this,
			descriptions.size() == 1 ?
				descriptions.getOnly() :
				descriptions.take(descriptions.size() - 1).makeString(", ") + ", and " + descriptions.getLast(),
			this,
			descriptions.size() == 1 ? "it" : "them"
		);
		ImmutableList<IAntlrElement> relatedElements = Lists.immutable.<IAntlrElement>withAll(
			this.getSuperClassifierReferences().select((each) ->
				ambiguous.anySatisfy((inherited) ->
					inherited.contains(
						each.getReferencedDeclaration().getPropertyByName(inherited.getFirst().getName())
					)
				)
			)
		);
		ImmutableList<AntlrProperty> ambiguousProperties = ambiguous.flatCollect((inherited) -> inherited);
		compilerAnnotationHolder.add(
			"ERR_OVR_AMB",
			message,
			relatedElements.getFirst(),
			ambiguousProperties,
			ambiguousProperties
				.collect(AntlrProperty::getOwningClassifier)
				.flatCollect(this::getInheritancePathTo)
				.distinct(),
			AnnotationSeverity.ERROR
		);
	}

	protected AntlrProperty getPropertyByName(String name)
	{
		ImmutableList<AntlrProperty> declared = this.getDeclaredPropertiesNamed(name);
		return this.<AntlrProperty>getNearestDeclaration(
			declared.size() > 1 ? AntlrReferenceProperty.AMBIGUOUS : declared.getFirst(),
			(superClassifier) -> superClassifier.getPropertyByName(name),
			AntlrReferenceProperty.NOT_FOUND,
			AntlrReferenceProperty.AMBIGUOUS
		);
	}

	private ImmutableList<String> getMixedMemberNames()
	{
		return this.getHierarchy()
			.flatCollect((each) -> each.declaredProperties)
			.collect(AntlrNamedElement::getName)
			.distinct()
			// TODO: Simplify this and hasMembersOfDifferentKinds, which may be possible once every kind of property, such as parameterized properties, is handled consistently, and the inheritance rules match Java's for every kind of property.
			.select(this::hasMembersOfDifferentKinds)
			// A parent that has the same mix already reports it.
			.reject((name) ->
				this.getDeclaredSuperClassifiers().anySatisfyWith(AntlrClassifier::hasMembersOfDifferentKinds, name)
			)
			.toImmutableList();
	}

	private boolean hasMembersOfDifferentKinds(String name)
	{
		// TODO: Report an association end signature that shares its name with a member it may not share it with.
		ImmutableList<AntlrProperty> members = this.getMembersNamed(name).reject(
			AntlrAssociationEndSignature.class::isInstance
		);
		return (
			members.collect(AntlrProperty::getPropertyKind).distinct().size() > 1 ||
			members
				.selectInstancesOf(AntlrAssociationEnd.class)
				.collect(AntlrAssociationEnd::getOwningClassifier)
				.distinct()
				.size() > 1
		);
	}

	private ImmutableList<AntlrProperty> getMembersNamed(String name)
	{
		return this.getHierarchy()
			.flatCollect((each) -> each.getDeclaredPropertiesNamed(name))
			.toImmutableList();
	}

	private void reportMembersOfDifferentKinds(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<String> mixedMemberNames
	)
	{
		for (String name : mixedMemberNames)
		{
			ImmutableList<AntlrProperty> members = this.getMembersNamed(name);
			ImmutableList<AntlrProperty> declared = this.getDeclaredPropertiesNamed(name);
			ImmutableList<AntlrProperty> inherited = members.reject(declared::contains);
			ImmutableList<String> descriptions = members.collect((each) ->
				String.format(
					"%s%s '%s.%s'",
					inherited.contains(each) ? "inherited " : "",
					AntlrProperty.getPropertyKind(each),
					each.getOwningClassifier(),
					name
				)
			);
			boolean isMixOfKinds = members.collect(AntlrProperty::getPropertyKind).distinct().size() > 1;
			String message = String.format(
				isMixOfKinds ?
					"%s '%s' has members named '%s' of different kinds: %s and %s." :
					"%s '%s' has multiple association ends named '%s': %s and %s.",
				this.getClassifierKind(),
				this,
				name,
				descriptions.take(descriptions.size() - 1).makeString(),
				descriptions.getLast()
			);
			ImmutableList<AntlrClassifier> inheritedOwners = inherited.collect(AntlrProperty::getOwningClassifier);
			ImmutableList<IAntlrElement> parentReferences = Lists.immutable.withAll(
				this.getSuperClassifierReferences().select((each) ->
					each.getReferencedDeclaration().getHierarchy().anySatisfy(inheritedOwners::contains)
				)
			);
			compilerAnnotationHolder.add(
				"ERR_MEM_KND",
				message,
				declared.isEmpty() ? parentReferences.getFirst() : declared.getFirst(),
				members,
				inheritedOwners
					.flatCollect(this::getInheritancePathTo)
					.newWithAll(inheritedOwners)
					.newWithAll(members.flatCollect(AntlrProperty::getOwnerReferences))
					.distinct(),
				AnnotationSeverity.ERROR
			);
		}
	}

	/**
	 * Returns the superclass and the interfaces that this classifier names in its header, each with its reference there.
	 */
	protected ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> getSuperClassifierReferences()
	{
		return Lists.immutable.withAll(this.interfaceReferences);
	}

	public ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> getSuperClassifierReferencesTo(
		@Nonnull AntlrClassifier superClassifier
	)
	{
		return this.getHierarchy()
			.flatCollect(AntlrClassifier::getSuperClassifierReferences)
			.select((each) -> each.getReferencedDeclaration().getHierarchy().contains(superClassifier))
			.toImmutableList();
	}

	public ImmutableList<IAntlrElement> getInheritancePathTo(@Nonnull AntlrClassifier superClassifier)
	{
		return this.getSuperClassifierReferencesTo(superClassifier).flatCollect((reference) ->
			reference.getReferencedDeclaration() == superClassifier ?
				Lists.immutable.<IAntlrElement>with(reference) :
				Lists.immutable.<IAntlrElement>with(reference, reference.getReferencedDeclaration())
		);
	}

	private void reportDuplicatePropertyNames(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<String> mixedMemberNames
	)
	{
		Bag<String> duplicatePropertyNames = this.getDuplicatePropertyNames();
		// TODO: Report duplicate names and errors of parameterized properties here, instead of only their errors in AntlrClass.reportErrors.
		ImmutableList<AntlrProperty> declaredProperties = this.declaredProperties
			.reject(AntlrParameterizedProperty.class::isInstance)
			.toImmutable();
		declaredProperties
			.select((property) -> duplicatePropertyNames.contains(property.getName()))
			.reject((property) -> mixedMemberNames.contains(property.getName()))
			.groupBy(AntlrNamedElement::getName)
			.forEachKeyMultiValues((name, properties) ->
			{
				ImmutableList<AntlrProperty> duplicates = Lists.immutable.withAll(properties);
				// Report the duplicates once, at the first of them in the file of the first one declared.
				// A duplicate generated by an in-place macro lives in another compilation unit grafted into the same parse tree, so it counts as the same file.
				ParserRuleContext firstFile = AntlrUtils.getRootContext(duplicates.getFirst().getElementContext());
				var firstDuplicate = duplicates
					.asLazy()
					.select((each) -> AntlrUtils.getRootContext(each.getElementContext()) == firstFile)
					.reject((each) -> each.getCompilationUnit().get().isGrafted())
					.minByOptional((each) -> each.getNameContext().getStart().getTokenIndex())
					.orElseGet(duplicates::getFirst);
				firstDuplicate.reportDuplicatePropertyName(
					compilerAnnotationHolder,
					duplicates.reject((each) -> each == firstDuplicate)
				);
			});
		declaredProperties.forEachWith(AntlrProperty::reportErrors, compilerAnnotationHolder);
	}

	protected <T extends AntlrProperty> void reportMultiplePropertiesWithModifiers(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		MutableList<T> properties,
		ImmutableList<String> modifiers
	)
	{
		properties
			.select((property) ->
				modifiers.allSatisfy((modifier) -> property.getModifiers().anySatisfyWith(AntlrModifier::is, modifier))
			)
			.groupBy((property) ->
				BOUND_MODIFIERS.select((bound) -> property.getModifiers().anySatisfyWith(AntlrModifier::is, bound))
			)
			.forEachKeyMultiValues((bounds, propertiesWithBounds) ->
				this.reportMultiplePropertiesWithModifiers(
					compilerAnnotationHolder,
					propertiesWithBounds,
					modifiers.newWithAll(bounds)
				)
			);
	}

	private <T extends AntlrProperty> void reportMultiplePropertiesWithModifiers(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		RichIterable<T> properties,
		ImmutableList<String> modifiers
	)
	{
		if (properties.size() <= 1)
		{
			return;
		}

		String message = String.format("Multiple properties on '%s' with modifiers %s.", this, modifiers);
		compilerAnnotationHolder.add(
			"ERR_PRP_MOD",
			message,
			properties.toList().flatCollect((property) -> modifiers.flatCollect(property::getModifiersByName))
		);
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
			this,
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
		for (AntlrInterfaceReference interfaceReference : this.interfaceReferences)
		{
			if (interfaceReference.getReferencedDeclaration().isNotFound())
			{
				String message = String.format(
					"Cannot find interface '%s'.",
					interfaceReference.getElementContext().getText()
				);
				compilerAnnotationHolder.add("ERR_IMP_INT", message, interfaceReference);
			}
		}
	}

	public void reportMemberNotFound(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull IAntlrElement element,
		@Nonnull ParserRuleContext memberReference
	)
	{
		String message = String.format("Cannot find member '%s.%s'.", this.getName(), memberReference.getText());
		compilerAnnotationHolder.add(annotationCode, message, element, memberReference);
	}

	public void reportMemberNotFound(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull IAntlrElement memberReference,
		@Nonnull ImmutableList<? extends IAntlrElement> relatedElements
	)
	{
		String message = String.format(
			"Cannot find member '%s.%s'.",
			this.getName(),
			memberReference.getElementContext().getText()
		);
		compilerAnnotationHolder.add(annotationCode, message, Lists.immutable.with(memberReference), relatedElements);
	}

	private void reportRedundantInterface(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.interfaceReferencesByName.forEachKeyMultiValues((interfaceName, references) ->
		{
			if (references.size() > 1)
			{
				String message = String.format(
					"Interface '%s' appears more than once in the implements clause of '%s'.",
					interfaceName,
					this
				);
				compilerAnnotationHolder.add("ERR_DUP_INT", message, references.toList());
			}
		});

		for (AntlrInterfaceReference interfaceReference : this.interfaceReferences)
		{
			AntlrInterface iface = interfaceReference.getReferencedDeclaration();
			if (!iface.isNotFound() && this.isInterfaceRedundant(interfaceReference))
			{
				String message = String.format(
					"Redundant interface '%s'.",
					interfaceReference.getElementContext().getText()
				);
				compilerAnnotationHolder.add("ERR_RED_INT", message, interfaceReference);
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
			this
		);

		compilerAnnotationHolder.add(
			"ERR_RED_TMP",
			message,
			this,
			temporalModifiers.collect(AntlrModifier::getElementContext).toImmutable()
		);
	}

	private void reportForeignKeysMatchedOnlyByFilteredRelationships(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder
	)
	{
		MutableOrderedMap<
			ImmutableList<AntlrAssociationEnd>,
			MutableList<AntlrDataTypeProperty<?>>
		> foreignKeysByAssociationEnds = OrderedMapAdapter.adapt(new LinkedHashMap<>());
		this.declaredDataTypeProperties
			.select(AntlrDataTypeProperty::isMatchedOnlyByFilteredRelationships)
			.each((foreignKey) ->
				foreignKeysByAssociationEnds
					.getIfAbsentPut(
						foreignKey.getKeysMatchingThisForeignKey().keysView().toImmutableList(),
						Lists.mutable::empty
					)
					.add(foreignKey)
			);
		foreignKeysByAssociationEnds.forEachKeyValue((associationEnds, foreignKeys) ->
			this.reportForeignKeysMatchedOnlyByFilteredRelationships(
				compilerAnnotationHolder,
				associationEnds,
				foreignKeys
			)
		);
	}

	private void reportForeignKeysMatchedOnlyByFilteredRelationships(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<AntlrAssociationEnd> associationEnds,
		@Nonnull MutableList<AntlrDataTypeProperty<?>> foreignKeys
	)
	{
		AntlrAssociationEnd associationEnd = associationEnds.getFirst();
		String suggestion = "Add an association from '%s' to '%s' with the relationship '%s'.".formatted(
			associationEnd.getOwningClassifier(),
			associationEnd.getType(),
			associationEnd.getKeyRelationship()
		);
		String message =
			foreignKeys.size() == 1 ?
				"Foreign key '%s' is only matched in relationships that have criteria beyond matching keys, so no association end can set it. %s".formatted(
					foreignKeys.getOnly(),
					suggestion
				) :
				"Foreign keys %s are only matched in relationships that have criteria beyond matching keys, so no association end can set them. %s".formatted(
					foreignKeys,
					suggestion
				);
		compilerAnnotationHolder.add(
			"ERR_FOR_FLT",
			message,
			associationEnds
				.collect(AntlrAssociationEnd::getOwningAssociation)
				.flatCollect((association) -> association.getRelationship().getCriteria().getFilterCriteria())
		);
	}

	public void recordCircularInheritance(
		boolean inheritsFromItself,
		@Nonnull AntlrClassifier stronglyConnectedComponentRoot
	)
	{
		this.inheritsFromItself = inheritsFromItself;
		this.stronglyConnectedComponentRoot = Objects.requireNonNull(stronglyConnectedComponentRoot);
		this.inheritsFromCycle =
			this.inheritsFromItself || this.getDeclaredSuperClassifiers().anySatisfy((each) -> each.inheritsFromCycle);
	}

	public LazyIterable<AntlrClassifier> getDeclaredSuperClassifiers()
	{
		return this.getSuperClass()
			.<ImmutableList<AntlrClassifier>>map(Lists.immutable::with)
			.orElseGet(Lists.immutable::empty)
			.asLazy()
			.concatenate(this.interfaceReferences.asLazy().collect(AntlrInterfaceReference::getReferencedDeclaration));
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
				this,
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
		for (AntlrInterfaceReference interfaceReference : this.interfaceReferences)
		{
			AntlrInterface iface = interfaceReference.getReferencedDeclaration();
			if (this.isForwardReference(iface))
			{
				String message = String.format(
					"%s '%s' has a forward reference to implemented interface '%s' on line %d, which is declared later in the source file '%s' on line %d.",
					this.getClassifierKind(),
					this,
					iface,
					interfaceReference.getElementContext().getStart().getLine(),
					this.getCompilationUnit().get(),
					iface.getElementContext().getStart().getLine()
				);
				compilerAnnotationHolder.add(
					"ERR_FWD_REF",
					message,
					Lists.immutable.with(interfaceReference),
					Lists.immutable.with(iface)
				);
			}
		}
	}

	// </editor-fold>

	protected String getClassifierKind()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getClassifierKind() not implemented yet"
		);
	}

	protected boolean isInterfaceRedundant(@Nonnull AntlrInterfaceReference interfaceReference)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".isInterfaceRedundant() not implemented yet"
		);
	}

	protected boolean anotherInterfaceImplements(@Nonnull AntlrInterfaceReference interfaceReference)
	{
		return this.interfaceReferences
			.asLazy()
			.reject(interfaceReference::equals)
			.collect(AntlrInterfaceReference::getReferencedDeclaration)
			.anySatisfyWith(AntlrClassifier::implementsInterface, interfaceReference.getReferencedDeclaration());
	}

	protected Bag<String> getDuplicatePropertyNames()
	{
		return this.declaredPropertiesByName.keyBag().selectDuplicates();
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
			this.getDeclaredInterfaces().contains(iface) ||
			this.getDeclaredInterfaces().anySatisfyWith(AntlrClassifier::implementsInterface, iface)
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
		LazyIterable<AntlrClassifier> hierarchy = LazyIterate.concatenate(
			self,
			this.getDeclaredSuperClassifiers().flatCollect(AntlrClassifier::getHierarchy)
		);
		return hierarchy.distinct();
	}
}
