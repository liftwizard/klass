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
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEndSignature;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.converter.compiler.state.property.AntlrParameterizedProperty;
import cool.klass.model.converter.compiler.state.property.AntlrProperty;
import cool.klass.model.converter.compiler.state.property.AntlrReferenceProperty;
import cool.klass.model.converter.compiler.state.store.StoredColumn;
import cool.klass.model.converter.compiler.state.value.AntlrThisMemberReferencePath;
import cool.klass.model.meta.domain.InterfaceImpl.InterfaceBuilder;
import cool.klass.model.meta.domain.KlassImpl.KlassBuilder;
import cool.klass.model.meta.domain.property.AbstractDataTypeProperty.DataTypePropertyBuilder;
import cool.klass.model.meta.domain.property.AbstractProperty.PropertyBuilder;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.domain.property.AssociationEndSignatureImpl.AssociationEndSignatureBuilder;
import cool.klass.model.meta.domain.property.ModifierImpl.ModifierBuilder;
import cool.klass.model.meta.domain.property.ReferencePropertyImpl.ReferencePropertyBuilder;
import cool.klass.model.meta.grammar.KlassParser.ClassBlockContext;
import cool.klass.model.meta.grammar.KlassParser.ClassDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.ClassReferenceContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import cool.klass.model.meta.grammar.KlassParser.ParameterizedPropertyContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.ListIterable;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.impl.utility.Iterate;

public class AntlrClass
	extends AntlrClassifier
	implements AntlrClassReferenceOwner
{
	// <editor-fold desc="AMBIGUOUS">
	public static final AntlrClass AMBIGUOUS = new AntlrClass(
		new ClassDeclarationContext(AMBIGUOUS_PARENT, -1),
		AntlrCompilationUnit.AMBIGUOUS,
		-1,
		AMBIGUOUS_IDENTIFIER_CONTEXT,
		false
	)
	{
		@Override
		public String toString()
		{
			return AntlrClass.class.getSimpleName() + ".AMBIGUOUS";
		}

		@Override
		public void enterDataTypeProperty(@Nonnull AntlrDataTypeProperty<?> antlrDataTypeProperty)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".enterDataTypeProperty() not implemented yet"
			);
		}

		@Override
		public void enterAssociationEnd(@Nonnull AntlrAssociationEnd antlrAssociationEnd)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".enterAssociationEnd() not implemented yet"
			);
		}

		@Override
		public void enterParameterizedProperty(@Nonnull AntlrParameterizedProperty parameterizedProperty)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".enterParameterizedProperty() not implemented yet"
			);
		}
	};
	// </editor-fold>

	// <editor-fold desc="NOT_FOUND">
	public static final AntlrClass NOT_FOUND = new AntlrClass(
		new ClassDeclarationContext(NOT_FOUND_PARENT, -1),
		AntlrCompilationUnit.NOT_FOUND,
		-1,
		NOT_FOUND_IDENTIFIER_CONTEXT,
		false
	)
	{
		@Override
		public String toString()
		{
			return AntlrClass.class.getSimpleName() + ".NOT_FOUND";
		}

		@Override
		public void enterDataTypeProperty(@Nonnull AntlrDataTypeProperty<?> antlrDataTypeProperty)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".enterDataTypeProperty() not implemented yet"
			);
		}

		@Override
		public void enterAssociationEnd(@Nonnull AntlrAssociationEnd antlrAssociationEnd)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".enterAssociationEnd() not implemented yet"
			);
		}

		@Override
		public void enterParameterizedProperty(@Nonnull AntlrParameterizedProperty parameterizedProperty)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".enterParameterizedProperty() not implemented yet"
			);
		}
	};
	// </editor-fold>

	// TODO: Unified list of dataType and parameterized properties

	private final MutableList<AntlrAssociationEnd> declaredAssociationEnds = Lists.mutable.empty();
	private final MutableOrderedMap<String, AntlrAssociationEnd> declaredAssociationEndsByName =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());

	private final MutableList<AntlrParameterizedProperty> declaredParameterizedProperties = Lists.mutable.empty();

	private final MutableOrderedMap<String, AntlrParameterizedProperty> declaredParameterizedPropertiesByName =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());

	private final MutableOrderedMap<
		ParameterizedPropertyContext,
		AntlrParameterizedProperty
	> declaredParameterizedPropertiesByContext = OrderedMapAdapter.adapt(new LinkedHashMap<>());

	private final boolean isUser;

	private boolean isAbstract;

	@Nonnull
	private ImmutableList<StoredColumn> keyColumns = Lists.immutable.empty();

	private KlassBuilder klassBuilder;

	@Nullable
	private AntlrClassReference superClassReference;

	@Nonnull
	private final MutableList<AntlrClass> subClasses = Lists.mutable.empty();

	public AntlrClass(
		@Nonnull ClassDeclarationContext elementContext,
		@Nonnull AntlrCompilationUnit compilationUnitState,
		int ordinal,
		@Nonnull IdentifierContext nameContext,
		boolean isUser
	)
	{
		super(elementContext, compilationUnitState, ordinal, nameContext);
		this.isUser = isUser;
	}

	@Override
	public boolean isUser()
	{
		return this.isUser;
	}

	public ListIterable<AntlrAssociationEnd> getDeclaredAssociationEnds()
	{
		return this.declaredAssociationEnds.asUnmodifiable();
	}

	@Override
	protected ImmutableList<AntlrProperty> getInheritedProperties()
	{
		if (this.inheritsFromCycle)
		{
			return Lists.immutable.empty();
		}

		ImmutableList<AntlrProperty> superClassProperties = this.getSuperClass()
			.map(AntlrClass::getAllProperties)
			.orElseGet(Lists.immutable::empty);

		ImmutableList<AntlrProperty> interfaceProperties = this.getDeclaredInterfaces()
			.flatCollect(AntlrClassifier::getAllProperties)
			.toImmutableList();

		return superClassProperties.newWithAll(interfaceProperties).distinctBy(AntlrNamedElement::getName);
	}

	@Override
	protected ImmutableList<AntlrDataTypeProperty<?>> getInheritedDataTypeProperties()
	{
		if (this.inheritsFromCycle)
		{
			return Lists.immutable.empty();
		}

		ImmutableList<AntlrDataTypeProperty<?>> superClassProperties = this.getSuperClass()
			.map(AntlrClass::getAllDataTypeProperties)
			.orElseGet(Lists.immutable::empty);

		ImmutableList<AntlrDataTypeProperty<?>> interfaceProperties = this.getDeclaredInterfaces()
			.flatCollect(AntlrClassifier::getAllDataTypeProperties)
			.toImmutableList();

		return superClassProperties.newWithAll(interfaceProperties).distinctBy(AntlrNamedElement::getName);
	}

	public boolean hasVersionedSuperClass()
	{
		if (this.inheritsFromCycle)
		{
			return false;
		}
		return this.getSuperClass()
			.map((klass) -> klass.declaredModifiersByName.containsKey("versioned") || klass.hasVersionedSuperClass())
			.orElse(false);
	}

	@Override
	protected ImmutableList<AntlrModifier> getInheritedModifiers()
	{
		if (this.inheritsFromCycle)
		{
			return Lists.immutable.empty();
		}

		ImmutableList<AntlrModifier> superClassModifiers = this.getSuperClass()
			.map(AntlrClass::getAllModifiers)
			.orElseGet(Lists.immutable::empty);

		ImmutableList<AntlrModifier> interfaceModifiers = this.getDeclaredInterfaces()
			.flatCollect(AntlrClassifier::getAllModifiers)
			.toImmutableList();

		return superClassModifiers.newWithAll(interfaceModifiers).distinctBy(AntlrModifier::getKeyword);
	}

	@Override
	public AntlrReferenceProperty<?> getReferencePropertyByName(@Nonnull String name)
	{
		AntlrReferenceProperty<?> declaredProperty = this.declaredReferencePropertiesByName.get(name);
		if (declaredProperty != null)
		{
			return declaredProperty;
		}

		// TODO: Require a class that implements an interface to declare an association end for each of its association end signatures.
		return this.getSuperClass()
			.<AntlrReferenceProperty<?>>map((superClass) -> superClass.getReferencePropertyByName(name))
			.orElse(AntlrReferenceProperty.NOT_FOUND);
	}

	public void enterAssociationEnd(@Nonnull AntlrAssociationEnd antlrAssociationEnd)
	{
		this.declaredProperties.add(antlrAssociationEnd);
		this.declaredPropertiesByName.put(antlrAssociationEnd.getName(), antlrAssociationEnd);
		this.declaredAssociationEnds.add(antlrAssociationEnd);
		this.declaredAssociationEndsByName.compute(antlrAssociationEnd.getName(), (name, builder) ->
			builder == null ? antlrAssociationEnd : AntlrAssociationEnd.AMBIGUOUS
		);

		this.declaredReferenceProperties.add(antlrAssociationEnd);
		this.declaredReferencePropertiesByName.compute(antlrAssociationEnd.getName(), (name, builder) ->
			builder == null ? antlrAssociationEnd : AntlrAssociationEnd.AMBIGUOUS
		);
		AntlrReferenceProperty<?> duplicate2 = this.declaredReferencePropertiesByContext.put(
			antlrAssociationEnd.getElementContext(),
			antlrAssociationEnd
		);
		if (duplicate2 != null)
		{
			throw new AssertionError();
		}
	}

	public void enterParameterizedProperty(@Nonnull AntlrParameterizedProperty parameterizedProperty)
	{
		this.declaredProperties.add(parameterizedProperty);
		this.declaredPropertiesByName.put(parameterizedProperty.getName(), parameterizedProperty);
		this.declaredParameterizedProperties.add(parameterizedProperty);
		this.declaredParameterizedPropertiesByName.compute(parameterizedProperty.getName(), (name, builder) ->
			builder == null ? parameterizedProperty : AntlrParameterizedProperty.AMBIGUOUS
		);

		AntlrParameterizedProperty duplicate1 = this.declaredParameterizedPropertiesByContext.put(
			parameterizedProperty.getElementContext(),
			parameterizedProperty
		);
		if (duplicate1 != null)
		{
			throw new AssertionError();
		}
		/*
        this.referenceProperties.add(parameterizedProperty);
        this.referencePropertiesByName.compute(
                parameterizedProperty.getName(),
                (name, builder) -> builder == null
                        ? parameterizedProperty
                        : AntlrParameterizedProperty.AMBIGUOUS);
        AntlrReferenceProperty<?> duplicate2 = this.referencePropertiesByContext.put(
                parameterizedProperty.getElementContext(),
                parameterizedProperty);
        if (duplicate2 != null)
        {
            throw new AssertionError();
        }
        */
	}

	public AntlrParameterizedProperty getParameterizedPropertyByName(@Nonnull String name)
	{
		AntlrParameterizedProperty declaredProperty = this.declaredParameterizedPropertiesByName.get(name);
		return declaredProperty == null ?
			this.getSuperClass()
				.map((superClass) -> superClass.getParameterizedPropertyByName(name))
				.orElse(AntlrParameterizedProperty.NOT_FOUND) :
			declaredProperty;
	}

	public AntlrParameterizedProperty getParameterizedPropertyByContext(ParameterizedPropertyContext ctx)
	{
		return this.declaredParameterizedPropertiesByContext.get(ctx);
	}

	public boolean isAbstract()
	{
		return this.isAbstract;
	}

	public void setAbstract(boolean isAbstract)
	{
		this.isAbstract = isAbstract;
	}

	@Override
	public void enterClassReference(@Nonnull AntlrClassReference classReference)
	{
		if (this.superClassReference != null)
		{
			throw new AssertionError();
		}
		this.superClassReference = Objects.requireNonNull(classReference);
		classReference.getReferencedDeclaration().subClasses.add(this);
	}

	@Nonnull
	@Override
	public KlassBuilder getElementBuilder()
	{
		return Objects.requireNonNull(this.klassBuilder);
	}

	@Override
	public boolean implementsInterface(AntlrInterface iface)
	{
		if (super.implementsInterface(iface))
		{
			return true;
		}

		return this.getSuperClass()
			.map((klass) -> klass.implementsInterface(iface))
			.orElse(false);
	}

	public KlassBuilder build1()
	{
		if (this.klassBuilder != null)
		{
			throw new IllegalStateException();
		}

		this.klassBuilder = new KlassBuilder(
			(ClassDeclarationContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getNameContext(),
			this.getPackageName(),
			this.isAbstract,
			this.isUser,
			this.isTransient()
		);

		ImmutableList<ModifierBuilder> declaredModifiers = this.declaredModifiers
			.collect(AntlrModifier::build)
			.toImmutable();
		this.klassBuilder.setDeclaredModifiers(declaredModifiers);

		ImmutableList<DataTypePropertyBuilder<?, ?, ?>> declaredDataTypeProperties = this.declaredDataTypeProperties
			.<DataTypePropertyBuilder<?, ?, ?>>collect(AntlrDataTypeProperty::build)
			.toImmutable();

		this.klassBuilder.setDeclaredDataTypeProperties(declaredDataTypeProperties);
		return this.klassBuilder;
	}

	public void build2()
	{
		if (this.klassBuilder == null)
		{
			throw new IllegalStateException();
		}

		ImmutableList<AssociationEndBuilder> declaredAssociationEnds = this.declaredAssociationEnds
			.collect(AntlrAssociationEnd::getElementBuilder)
			.toImmutable();
		this.klassBuilder.setDeclaredAssociationEnds(declaredAssociationEnds);

		ImmutableList<AssociationEndSignatureBuilder> declaredAssociationEndSignatures =
			this.declaredAssociationEndSignatures.collect(AntlrAssociationEndSignature::build).toImmutable();
		this.klassBuilder.setDeclaredAssociationEndSignatures(declaredAssociationEndSignatures);

		ImmutableList<ReferencePropertyBuilder<?, ?, ?>> declaredReferenceProperties = this.declaredReferenceProperties
			.<ReferencePropertyBuilder<?, ?, ?>>collect(AntlrReferenceProperty::getElementBuilder)
			.toImmutable();
		this.klassBuilder.setDeclaredReferenceProperties(declaredReferenceProperties);

		// TODO: Include parameterized properties in a class's declared properties in the meta model.
		ImmutableList<PropertyBuilder<?, ?, ?>> declaredProperties = this.declaredProperties
			.reject(AntlrParameterizedProperty.class::isInstance)
			.<PropertyBuilder<?, ?, ?>>collect(AntlrProperty::getElementBuilder)
			.toImmutable();
		this.klassBuilder.setDeclaredProperties(declaredProperties);

		this.declaredDataTypeProperties.each(AntlrDataTypeProperty::build2);

		ImmutableList<InterfaceBuilder> declaredInterfaces = this.getDeclaredInterfaces()
			.collect(AntlrInterface::getElementBuilder)
			.toImmutableList();
		this.klassBuilder.setDeclaredInterfaces(declaredInterfaces);

		Optional<KlassBuilder> superClass = this.getSuperClass().map(AntlrClass::getElementBuilder);
		this.klassBuilder.setSuperClass(superClass);

		ImmutableList<KlassBuilder> subClasses = this.subClasses.collect(AntlrClass::getElementBuilder).toImmutable();
		this.klassBuilder.setSubClassBuilders(subClasses);
	}

	// <editor-fold desc="Report Compiler Errors">
	@Override
	public void reportNameErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		super.reportNameErrors(compilerAnnotationHolder);
		this.reportKeywordCollision(compilerAnnotationHolder);

		if (RELADOMO_TYPES.contains(this.getName()))
		{
			String message = String.format("'%s' is a Reladomo type.", this);
			compilerAnnotationHolder.add("ERR_REL_NME", message, this);
		}

		this.declaredDataTypeProperties.forEachWith(AntlrNamedElement::reportNameErrors, compilerAnnotationHolder);
		this.declaredParameterizedProperties.forEachWith(AntlrNamedElement::reportNameErrors, compilerAnnotationHolder);
		this.declaredAssociationEnds.forEachWith(AntlrNamedElement::reportNameErrors, compilerAnnotationHolder);
		this.declaredAssociationEndSignatures.forEachWith(
			AntlrNamedElement::reportNameErrors,
			compilerAnnotationHolder
		);
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		super.reportErrors(compilerAnnotationHolder);

		if (this.isUser)
		{
			this.reportMultiplePropertiesWithModifiers(
				compilerAnnotationHolder,
				this.declaredDataTypeProperties,
				Lists.immutable.with("key", "userId")
			);
		}
		this.declaredParameterizedProperties.forEachWith(
			AntlrParameterizedProperty::reportErrors,
			compilerAnnotationHolder
		);
		this.reportMissingKeyProperty(compilerAnnotationHolder);
		this.reportSuperClassNotFound(compilerAnnotationHolder);
		this.reportExtendsConcrete(compilerAnnotationHolder);
		this.reportMultipleOppositesWithModifier(compilerAnnotationHolder, "version", AnnotationSeverity.ERROR);
		this.reportMultipleOppositesWithModifier(compilerAnnotationHolder, "owned", AnnotationSeverity.WARNING);
		this.reportVersionErrors(compilerAnnotationHolder);
		this.reportTransientInheritance(compilerAnnotationHolder);
		this.reportTransientIdProperties(compilerAnnotationHolder);
		this.reportDuplicateObjectStorageDigests(compilerAnnotationHolder);
		// TODO: parameterized properties
	}

	private void reportDuplicateObjectStorageDigests(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		this.getAllDataTypeProperties()
			.collect(AntlrDataTypeProperty::getObjectStorages)
			.select((objectStorages) -> objectStorages.size() == 1)
			.collect((objectStorages) -> objectStorages.getOnly().getThisMemberReferencePath())
			.reject((digestPath) -> digestPath.getAssociationEnds().notEmpty())
			.reject((digestPath) -> digestPath.getDataTypePropertyReference().getReferencedDeclaration().isNotFound())
			.groupBy((digestPath) -> digestPath.getDataTypePropertyReference().getReferencedDeclaration())
			.forEachKeyMultiValues((digest, digestPaths) ->
			{
				if (Iterate.sizeOf(digestPaths) <= 1)
				{
					return;
				}
				String message = String.format(
					"Expected property '%s' to be the digest of one 'objectStorage' property, but several name it.",
					digest
				);
				compilerAnnotationHolder.add(
					"ERR_OBS_DUP",
					message,
					Lists.mutable
						.withAll(digestPaths)
						.collect(AntlrThisMemberReferencePath::getDataTypePropertyReference),
					Lists.immutable.with(digest)
				);
			});
	}

	private void reportMultipleOppositesWithModifier(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String modifier,
		@Nonnull AnnotationSeverity severity
	)
	{
		MutableList<AntlrModifier> modifiers = this.declaredAssociationEnds
			.reject((associationEnd) -> associationEnd.getOwningAssociation().isManyToMany())
			.collectWith(
				(associationEnd, keyword) ->
					associationEnd.getOpposite().getModifiers().detectWith(AntlrModifier::is, keyword),
				modifier
			)
			.reject(Objects::isNull);
		if (modifiers.size() <= 1)
		{
			return;
		}

		String message = String.format("Multiple %s association ends point at '%s'.", modifier, this);
		compilerAnnotationHolder.add("ERR_DUP_END", message, modifiers, severity);
	}

	private void reportVersionErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (
			this.declaredReferenceProperties.anySatisfy(AntlrReferenceProperty::isVersion) &&
			this.declaredAssociationEnds.anySatisfy(AntlrAssociationEnd::isVersioned)
		)
		{
			String message = String.format("Class '%s' is a version and has a version.", this);
			compilerAnnotationHolder.add("ERR_VER_VER", message, this);
		}
	}

	public boolean hasKey()
	{
		return this.hasKeyProperty() || this.hasIDProperty() || this.keyColumns.notEmpty();
	}

	@Nonnull
	public ImmutableList<StoredColumn> getKeyColumns()
	{
		return this.keyColumns;
	}

	public void setKeyColumns(@Nonnull ImmutableList<StoredColumn> keyColumns)
	{
		this.keyColumns = Objects.requireNonNull(keyColumns);
	}

	private void reportMissingKeyProperty(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		// The version of a class without a key would only repeat its error
		if (!this.hasKey() && !this.hasMacro())
		{
			String message = String.format("Class '%s' must have at least one key property.", this);
			compilerAnnotationHolder.add("ERR_CLS_KEY", message, this);
		}
	}

	private void reportSuperClassNotFound(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.getSuperClass().map(AntlrClass::isNotFound).orElse(false))
		{
			ClassReferenceContext offendingToken = this.getElementContext()
				.classHeader()
				.extendsDeclaration()
				.classReference();
			String message = String.format("Cannot find class '%s'.", offendingToken.getText());
			compilerAnnotationHolder.add("ERR_EXT_CLS", message, this, offendingToken);
		}
	}

	private void reportExtendsConcrete(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.inheritsFromCycle || this.getSuperClass().map(AntlrClass::isError).orElse(true))
		{
			return;
		}

		if (!this.getSuperClass().get().isAbstract)
		{
			ClassReferenceContext offendingToken = this.getElementContext()
				.classHeader()
				.extendsDeclaration()
				.classReference();
			String message = String.format("Superclass must be abstract '%s'.", offendingToken.getText());
			compilerAnnotationHolder.add("ERR_EXT_CCT", message, this, offendingToken);
		}
	}

	private void reportTransientInheritance(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (
			this.inheritsFromCycle ||
			this.isTransient() ||
			this.getSuperClass().isEmpty() ||
			!this.getSuperClass().get().isTransient()
		)
		{
			return;
		}

		ClassReferenceContext offendingToken = this.getElementContext()
			.classHeader()
			.extendsDeclaration()
			.classReference();
		String message = String.format(
			"Must be transient to inherit from transient superclass '%s'.",
			offendingToken.getText()
		);
		compilerAnnotationHolder.add("ERR_EXT_TNS", message, this, offendingToken);
	}

	private void reportTransientIdProperties(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (!this.isTransient())
		{
			return;
		}

		this.declaredDataTypeProperties
			.select(AntlrDataTypeProperty::isId)
			.forEachWith(AntlrDataTypeProperty::reportTransientIdProperties, compilerAnnotationHolder);
	}

	@Override
	protected void reportCircularInheritance(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (this.inheritsFromItself)
		{
			ClassReferenceContext offendingToken = this.getElementContext()
				.classHeader()
				.extendsDeclaration()
				.classReference();
			String message = String.format("Circular inheritance '%s'.", offendingToken.getText());
			compilerAnnotationHolder.add("ERR_EXT_SLF", message, this, offendingToken);
		}
	}

	@Override
	protected void reportForwardReference(CompilerAnnotationHolder compilerAnnotationHolder)
	{
		super.reportForwardReference(compilerAnnotationHolder);
		if (this.getSuperClass().isEmpty())
		{
			return;
		}

		AntlrClass klass = this.getSuperClass().get();
		if (this.isForwardReference(klass))
		{
			String message = String.format(
				"Class '%s' has a forward reference to super class '%s' on line %d, which is declared later in the source file '%s' on line %d.",
				this,
				klass,
				this.superClassReference.getElementContext().getStart().getLine(),
				this.getCompilationUnit().get(),
				klass.getElementContext().getStart().getLine()
			);
			compilerAnnotationHolder.add(
				"ERR_FWD_REF",
				message,
				Lists.immutable.with(this.superClassReference),
				Lists.immutable.with(klass)
			);
		}
	}

	// </editor-fold>

	private boolean hasIDProperty()
	{
		return this.getAllDataTypeProperties().anySatisfy(AntlrDataTypeProperty::isId);
	}

	private boolean hasKeyProperty()
	{
		return this.getAllDataTypeProperties().anySatisfy(AntlrDataTypeProperty::isKey);
	}

	@Override
	protected String getClassifierKind()
	{
		return "Class";
	}

	@Override
	protected boolean isInterfaceRedundant(@Nonnull AntlrInterfaceReference interfaceReference)
	{
		return (
			(this.getSuperClass().isPresent() &&
				this.getSuperClass().get().implementsInterface(interfaceReference.getReferencedDeclaration())) ||
			this.anotherInterfaceImplements(interfaceReference)
		);
	}

	@Override
	protected ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> getSuperClassifierReferences()
	{
		ImmutableList<AbstractAntlrClassifierReference<?, ?, ?>> interfaceReferences =
			super.getSuperClassifierReferences();
		if (this.superClassReference == null)
		{
			return interfaceReferences;
		}
		return Lists.immutable
			.<AbstractAntlrClassifierReference<?, ?, ?>>with(this.superClassReference)
			.newWithAll(interfaceReferences);
	}

	public boolean isSubClassOf(AntlrClass klass)
	{
		if (this == klass)
		{
			return false;
		}

		if (this.getSuperClass().isEmpty())
		{
			return false;
		}

		AntlrClass superClass = this.getSuperClass().get();
		if (superClass == klass)
		{
			return true;
		}

		return superClass.isSubClassOf(klass);
	}

	public boolean canShareObjectsWith(@Nonnull AntlrClass other)
	{
		return this.getHierarchy().contains(other) || other.getHierarchy().contains(this);
	}

	public boolean hasCommonSuperClassWith(@Nonnull AntlrClass other)
	{
		return this.getHierarchy().selectInstancesOf(AntlrClass.class).anySatisfy(other.getHierarchy()::contains);
	}

	@Override
	public Optional<AntlrClass> getSuperClass()
	{
		return Optional.ofNullable(this.superClassReference).map(AntlrClassReference::getReferencedDeclaration);
	}

	@Nonnull
	@Override
	public ClassDeclarationContext getElementContext()
	{
		return (ClassDeclarationContext) super.getElementContext();
	}

	@Override
	public ClassBlockContext getBlockContext()
	{
		return this.getElementContext().classBlock();
	}

	public AntlrAssociationEnd getAssociationEndByName(String name)
	{
		return this.getHierarchy()
			.selectInstancesOf(AntlrClass.class)
			.collect((each) -> each.declaredAssociationEndsByName.get(name))
			.detectIfNone(Objects::nonNull, () -> AntlrAssociationEnd.NOT_FOUND);
	}

	@Nonnull
	@Override
	public KlassBuilder getTypeGetter()
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".getTypeBuilder() not implemented yet"
		);
	}

	public boolean isVersion()
	{
		return this.declaredDataTypeProperties.anySatisfy(AntlrDataTypeProperty::isVersion);
	}

	public ImmutableList<AntlrModifier> getVersionModifiers()
	{
		return this.declaredDataTypeProperties
			.flatCollect((property) -> property.getModifiersByName("version"))
			.toImmutable();
	}
}
