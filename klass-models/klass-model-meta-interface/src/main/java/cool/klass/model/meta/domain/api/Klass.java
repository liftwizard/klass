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

package cool.klass.model.meta.domain.api;

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.mapping.ClassMapping;
import cool.klass.model.meta.domain.api.mapping.PropertyMapping;
import cool.klass.model.meta.domain.api.modifier.Modifier;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.EnumerationProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import cool.klass.model.meta.domain.api.property.Property;
import cool.klass.model.meta.domain.api.property.ReferenceProperty;
import cool.klass.model.meta.domain.api.store.Column;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public interface Klass
	extends Classifier
{
	@Override
	default void visit(TopLevelElementVisitor visitor)
	{
		visitor.visitKlass(this);
	}

	@Override
	default ImmutableList<Modifier> getInheritedModifiers()
	{
		ImmutableList<Modifier> superClassModifiers = this.getSuperClass()
			.map(Classifier::getModifiers)
			.orElseGet(Lists.immutable::empty);

		ImmutableList<Modifier> interfaceModifiers = Classifier.super.getInheritedModifiers();

		ImmutableList<Modifier> allModifiers = superClassModifiers.newWithAll(interfaceModifiers);
		return allModifiers.distinctBy(Modifier::getKeyword);
	}

	ImmutableList<AssociationEnd> getDeclaredAssociationEnds();

	@Nonnull
	Optional<AssociationEnd> findDeclaredAssociationEndByName(String name);

	@Nonnull
	default AssociationEnd getDeclaredAssociationEndByName(String name)
	{
		return this.findDeclaredAssociationEndByName(name).orElseThrow(() ->
			new IllegalStateException("No declared AssociationEnd named '" + name + "' on " + this.getName())
		);
	}

	ImmutableList<AssociationEnd> getAssociationEnds();

	@Nonnull
	Optional<AssociationEnd> findAssociationEndByName(String name);

	@Nonnull
	default AssociationEnd getAssociationEndByName(String name)
	{
		return this.findAssociationEndByName(name).orElseThrow(() ->
			new IllegalStateException("No AssociationEnd named '" + name + "' on " + this.getName())
		);
	}

	// TODO: Replace with an implementation that preserves order
	@Nonnull
	@Override
	default ImmutableList<Property> getProperties()
	{
		return Lists.immutable
			.<Property>empty()
			.newWithAll(this.getDataTypeProperties())
			.newWithAll(this.getAssociationEnds());
	}

	@Override
	default ImmutableList<Property> getDeclaredProperties()
	{
		return Lists.immutable
			.<Property>empty()
			.newWithAll(this.getDeclaredDataTypeProperties())
			.newWithAll(this.getDeclaredAssociationEnds());
	}

	@Override
	default boolean isUniquelyOwned()
	{
		return (
			this.getAssociationEnds()
				.asLazy()
				.reject(ReferenceProperty::isToSelf)
				.collect(AssociationEnd::getOpposite)
				.count(ReferenceProperty::isOwned) == 1
		);
	}

	@Nonnull
	default Optional<Property> findPropertyByName(String name)
	{
		Optional<DataTypeProperty> dataTypeProperty = this.findDataTypePropertyByName(name);
		Optional<AssociationEnd> associationEnd = this.findAssociationEndByName(name);

		if (dataTypeProperty.isPresent() && associationEnd.isPresent())
		{
			throw new IllegalStateException(
				"Property " + name + " is both a data type property and an association end on " + this.getName()
			);
		}

		if (dataTypeProperty.isPresent())
		{
			return dataTypeProperty.map(Property.class::cast);
		}

		return associationEnd.map(Property.class::cast);
	}

	@Nonnull
	default Property getPropertyByName(String name)
	{
		return this.findPropertyByName(name).orElseThrow(() ->
			new IllegalStateException("No Property named '" + name + "' on " + this.getName())
		);
	}

	@Nonnull
	default Optional<PrimitiveProperty> findPrimitivePropertyByName(String name)
	{
		return this.findDataTypePropertyByName(name)
			.filter(PrimitiveProperty.class::isInstance)
			.map(PrimitiveProperty.class::cast);
	}

	@Nonnull
	default PrimitiveProperty getPrimitivePropertyByName(String name)
	{
		return this.findPrimitivePropertyByName(name).orElseThrow(() ->
			new IllegalStateException("No PrimitiveProperty named '" + name + "' on " + this.getName())
		);
	}

	@Nonnull
	default Optional<EnumerationProperty> findEnumerationPropertyByName(String name)
	{
		return this.findDataTypePropertyByName(name)
			.filter(EnumerationProperty.class::isInstance)
			.map(EnumerationProperty.class::cast);
	}

	@Nonnull
	default EnumerationProperty getEnumerationPropertyByName(String name)
	{
		return this.findEnumerationPropertyByName(name).orElseThrow(() ->
			new IllegalStateException("No EnumerationProperty named '" + name + "' on " + this.getName())
		);
	}

	@Nonnull
	Optional<AssociationEnd> getVersionProperty();

	@Nonnull
	Optional<AssociationEnd> getVersionedProperty();

	default Optional<DataTypeProperty> getVersionNumberProperty()
	{
		ImmutableList<DataTypeProperty> versionProperties = this.getDataTypeProperties().select(
			DataTypeProperty::isVersion
		);
		if (versionProperties.size() > 1)
		{
			throw new IllegalStateException();
		}
		if (versionProperties.isEmpty())
		{
			return Optional.empty();
		}
		return Optional.of(versionProperties.getOnly());
	}

	@Nonnull
	Optional<Klass> getSuperClass();

	ImmutableList<Klass> getSubClasses();

	@Nonnull
	ClassMapping getMapping();

	@Nonnull
	default ImmutableList<KeyPart> getKey()
	{
		ImmutableList<KeyPart> properties = this.getKeyProperties().collect(KeyPart::of);
		ImmutableList<Column> propertyColumns = properties.collectWith(KeyPart::getColumn, this);
		ImmutableList<KeyPart> references = this.getMapping()
			.getTable()
			.getKeyColumns()
			.reject(propertyColumns::contains)
			.collect(this::getReferenceKeyPart);
		return properties.newWithAll(references);
	}

	@Override
	default ImmutableList<AssociationEnd> getKeyReferences()
	{
		return this.getKey().flatCollect(KeyPart::getReferences).distinct();
	}

	private KeyPart getReferenceKeyPart(@Nonnull Column column)
	{
		return this.getDeclaredAssociationEnds()
			.select(AssociationEnd::holdsForeignKey)
			.reject((associationEnd) -> associationEnd.getOwningAssociation().filtersRows())
			.asLazy()
			.flatCollect((associationEnd) ->
				associationEnd
					.getMapping()
					.getJoins()
					.getOnly()
					.getColumnPairs()
					.select((columnPair) -> columnPair.source() == column)
					.flatCollect((columnPair) ->
						associationEnd
							.getType()
							.getKey()
							.select((keyPart) -> keyPart.getColumn(associationEnd.getType()) == columnPair.target())
					)
					.collectWith(KeyPart::through, associationEnd)
			)
			.detectOptional((keyPart) -> true)
			.or(() -> column.getPropertyMapping().map(PropertyMapping::getProperty).map(KeyPart::of))
			.orElseGet(() -> this.getSuperClassKeyPart(column));
	}

	private KeyPart getSuperClassKeyPart(@Nonnull Column column)
	{
		Klass superClass = this.getSuperClass().orElseThrow(() ->
			new IllegalStateException("No property or association end of " + this + " has the key column " + column)
		);
		Column superClassColumn = this.getMapping()
			.getSuperClassJoin()
			.orElseThrow()
			.getColumnPairs()
			.detect((columnPair) -> columnPair.source() == column)
			.target();
		return superClass.getKey().detect((keyPart) -> keyPart.getColumn(superClass) == superClassColumn);
	}

	boolean isUser();

	boolean isTransient();

	default boolean isVersioned()
	{
		return this.getVersionProperty().isPresent();
	}

	default boolean isAudited()
	{
		return this.getDataTypeProperties().anySatisfy(DataTypeProperty::isAudit);
	}

	@Override
	default boolean isStrictSuperTypeOf(@Nonnull Classifier classifier)
	{
		if (Classifier.super.isStrictSuperTypeOf(classifier))
		{
			return true;
		}

		if (this == classifier)
		{
			return false;
		}

		if (classifier instanceof Interface)
		{
			return false;
		}

		var klass = (Klass) classifier;
		Optional<Klass> optionalSuperClass = klass.getSuperClass();
		if (optionalSuperClass.isEmpty())
		{
			return false;
		}

		Klass superClass = optionalSuperClass.get();
		if (this == superClass)
		{
			return true;
		}

		return this.isStrictSuperTypeOf(superClass);
	}

	@Override
	default boolean isStrictSubTypeOf(Classifier classifier)
	{
		if (Classifier.super.isStrictSubTypeOf(classifier))
		{
			return true;
		}

		if (this == classifier)
		{
			return false;
		}

		Optional<Klass> optionalSuperClass = this.getSuperClass();
		if (optionalSuperClass.isEmpty())
		{
			return false;
		}

		Klass superClass = optionalSuperClass.get();
		if (superClass == classifier)
		{
			return true;
		}

		return superClass.isStrictSubTypeOf(classifier);
	}

	default ImmutableList<Klass> getSubClassesInLineWith(Klass klass)
	{
		return this.getSubClasses().select((subClass) -> subClass.isSubTypeOf(klass) || klass.isSubTypeOf(subClass));
	}

	// TODO: Consider changing this to BFS to get them ordered by depth
	default ImmutableList<Klass> getSubClassChain()
	{
		return this.getSubClasses().flatCollect(Klass::getSubClassChainWithThis).toImmutable();
	}

	default ImmutableList<Klass> getSubClassChainWithThis()
	{
		return Lists.immutable.with(this).newWithAll(this.getSubClassChain());
	}

	// A subclass row is joined to its superclass row by the key, so a class holds its keys and the properties its superclass does not have
	@Nonnull
	default ImmutableList<DataTypeProperty> getStoredDataTypeProperties()
	{
		ImmutableList<String> superClassPropertyNames = this.getSuperClass()
			.map(Classifier::getDataTypeProperties)
			.orElseGet(Lists.immutable::empty)
			.collect(NamedElement::getName);

		return this.getDataTypeProperties()
			.reject(DataTypeProperty::isComputed)
			.reject(DataTypeProperty::isTemporalRange)
			.select((each) -> each.isKey() || each.isTemporal() || !superClassPropertyNames.contains(each.getName()));
	}

	default ImmutableList<Klass> getSuperClassChain()
	{
		return this.getSuperClass().map(Klass::getSuperClassChainWithThis).orElseGet(Lists.immutable::empty);
	}

	default ImmutableList<Klass> getSuperClassChainWithThis()
	{
		return Lists.immutable.with(this).newWithAll(this.getSuperClassChain());
	}
}
