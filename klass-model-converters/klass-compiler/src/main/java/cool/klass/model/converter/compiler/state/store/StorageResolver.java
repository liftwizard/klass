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

package cool.klass.model.converter.compiler.state.store;

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import cool.klass.model.converter.compiler.annotation.AnnotationSeverity;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.AntlrAssociation;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrDomainModel;
import cool.klass.model.converter.compiler.state.AntlrElement;
import cool.klass.model.converter.compiler.state.AntlrNamedElement;
import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.validation.AbstractAntlrNumericPropertyValidation;
import cool.klass.model.meta.domain.api.DataType.DataTypeGetter;
import cool.klass.model.meta.domain.store.StorageBuilder;
import cool.klass.model.meta.domain.store.StorageBuilder.AssociationMappingDefinition;
import cool.klass.model.meta.domain.store.StorageBuilder.ClassMappingDefinition;
import cool.klass.model.meta.domain.store.StorageBuilder.ColumnDefinition;
import cool.klass.model.meta.domain.store.StorageBuilder.JoinDefinition;
import cool.klass.model.meta.domain.store.StorageBuilder.PropertyMappingDefinition;
import cool.klass.model.meta.domain.store.StorageBuilder.TableDefinition;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableMap;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;
import org.eclipse.collections.impl.tuple.Tuples;

public class StorageResolver
{
	private static final ImmutableList<String> SYSTEM_COLUMN_NAMES = Lists.immutable.with("SYSTEM_FROM", "SYSTEM_TO");

	@Nonnull
	private final AntlrDomainModel domainModel;

	@Nonnull
	private final CompilerAnnotationHolder compilerAnnotationHolder;

	private final MutableOrderedMap<String, StoredTable> tablesByName = OrderedMapAdapter.adapt(new LinkedHashMap<>());
	private final MutableOrderedMap<AntlrClass, StoredClass> storedClasses = OrderedMapAdapter.adapt(
		new LinkedHashMap<>()
	);
	private final MutableMap<StoredTable, AntlrClass> classesByTable = Maps.mutable.empty();
	private final MutableMap<String, AntlrClassMap> classMapsByName = Maps.mutable.empty();
	private final MutableMap<String, AntlrAssociationMap> associationMapsByName = Maps.mutable.empty();
	private final MutableOrderedMap<AntlrAssociation, ImmutableList<StoredJoin>> joinsByAssociation =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());
	private final MutableSet<StoredColumn> filledColumns = Sets.mutable.empty();
	private final MutableSet<StoredTable> tablesWithMissingColumns = Sets.mutable.empty();
	private final MutableSet<AntlrAssociation> associationsInProgress = Sets.mutable.empty();
	private final MutableSet<AntlrClass> classesWithResolvedKeys = Sets.mutable.empty();
	private final MutableSet<AntlrClass> classesWithKeysInProgress = Sets.mutable.empty();

	public StorageResolver(
		@Nonnull AntlrDomainModel domainModel,
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder
	)
	{
		this.domainModel = Objects.requireNonNull(domainModel);
		this.compilerAnnotationHolder = Objects.requireNonNull(compilerAnnotationHolder);
	}

	public void resolve()
	{
		this.declareTables();
		this.declareClassMaps();
		this.declareAssociationMaps();

		this.domainModel
			.getClasses()
			.select((klass) -> this.domainModel.getClassByName(klass.getName()) == klass)
			.each(this::mapClass);

		// Associations with explicit joins come first, so inference can't add a column that one of them would have reused
		ImmutableList<AntlrAssociation> associations = this.domainModel
			.getAssociations()
			.select(this::canBeStored)
			.toImmutable();
		associations.each((association) ->
			this.findExplicitJoins(association).ifPresent((joins) -> this.putJoins(association, joins))
		);
		associations.each(this::resolveJoins);
		this.storedClasses.keysView().each(this::resolveKey);
		associations.select(AntlrElement::hasMacro).each(this::completeVersionJoin);

		this.storedClasses
			.valuesView()
			.each((storedClass) -> storedClass.klass().setKeyColumns(this.getOrderedKeyColumns(storedClass.table())));

		this.domainModel.getReferenceComparisons().each((path) ->
			path
				.getComparedReference()
				.filter((associationEnd) -> associationEnd.getOwningClassifier() == path.getReferencedClass())
				.flatMap(this::findReferencePath)
				.ifPresent(path::setComparedKeyPath)
		);

		this.reportUnusedTables();
		this.reportUnfilledColumns();
		this.joinsByAssociation.forEachKeyValue(this::reportSingleChild);
	}

	// <editor-fold desc="Queries">
	@Nonnull
	private ImmutableList<StoredColumn> getReferenceColumns(@Nonnull AntlrAssociationEnd associationEnd)
	{
		ImmutableList<StoredJoin> joins = this.joinsByAssociation.get(associationEnd.getOwningAssociation());
		if (joins == null || joins.size() != 1)
		{
			return Lists.immutable.empty();
		}
		StoredJoin join = joins.getOnly();
		return join.isReferenceHeldBySource() == associationEnd.isTargetEnd() ?
			join.getReferenceColumns() :
			Lists.immutable.empty();
	}

	private ImmutableList<StoredColumn> getOrderedKeyColumns(StoredTable table)
	{
		return table.getKeyColumns().toSortedList(ColumnOrder.comparator(this)).toImmutable();
	}

	private void putJoins(AntlrAssociation association, ImmutableList<StoredJoin> joins)
	{
		this.joinsByAssociation.put(association, joins);
		association.setJoins(joins);
	}

	@Nonnull
	private Optional<StoredKeyPath> findReferencePath(@Nonnull AntlrAssociationEnd associationEnd)
	{
		// An optional reference can share a required column with another reference, which says nothing about whether it exists
		ImmutableList<StoredColumn> columns = this.getReferenceColumns(associationEnd);
		return columns
			.detectOptional(StoredColumn::isOptional)
			.or(columns::getFirstOptional)
			.flatMap((column) -> this.findPathThrough(associationEnd, column));
	}

	private Optional<StoredKeyPath> findPathThrough(AntlrAssociationEnd associationEnd, StoredColumn referenceColumn)
	{
		return this.joinsByAssociation
			.get(associationEnd.getOwningAssociation())
			.getOnly()
			.findReferencedColumn(referenceColumn)
			.flatMap(this::findKeyPath)
			.map((keyPath) -> keyPath.through(associationEnd));
	}

	private Optional<StoredKeyPath> findKeyPath(StoredColumn column)
	{
		return this.findProperty(column)
			.map((property) -> new StoredKeyPath(Lists.immutable.empty(), property))
			.or(() ->
				this.getReferences(column)
					.asLazy()
					.collect(StoredReference::associationEnd)
					.select((associationEnd) -> this.getReferenceColumns(associationEnd).contains(column))
					.collect((associationEnd) -> this.findPathThrough(associationEnd, column))
					.detectOptional(Optional::isPresent)
					.flatMap(Function.identity())
			);
	}

	// </editor-fold>

	// <editor-fold desc="Declarations">
	private void declareTables()
	{
		ImmutableList<AntlrTable> declarations = this.domainModel.getTables().toImmutable();
		StorageResolver.getDuplicates(declarations).each((duplicates) ->
			this.compilerAnnotationHolder.add(
				"ERR_TBL_DUP",
				"Duplicate table '%s'.".formatted(duplicates.getFirst()),
				duplicates
			)
		);
		declarations.each((declaration) -> declaration.reportNameErrors(this.compilerAnnotationHolder));
		declarations.each((declaration) -> declaration.reportModifierErrors(this.compilerAnnotationHolder));
		declarations.distinctBy(AntlrNamedElement::getName).each(this::declareTable);
	}

	private void declareTable(AntlrTable declaration)
	{
		var table = new StoredTable(declaration.getName(), declaration.getPackageName(), Optional.of(declaration));
		this.tablesByName.put(declaration.getName(), table);

		ImmutableList<AntlrColumn> columns = declaration.getColumns().toImmutable();
		StorageResolver.getDuplicates(columns).each((duplicates) ->
			this.compilerAnnotationHolder.add(
				"ERR_COL_DUP",
				"Duplicate column '%s'.".formatted(duplicates.getFirst()),
				duplicates,
				Lists.immutable.with(declaration)
			)
		);
		columns.each((column) ->
		{
			column.reportNameErrors(this.compilerAnnotationHolder);
			column.reportTypeNotFound(this.compilerAnnotationHolder);
			column.reportModifierErrors(this.compilerAnnotationHolder);
		});
		columns
			.distinctBy(AntlrNamedElement::getName)
			.each((column) -> table.addColumn(StoredColumn.declared(table, column)));
	}

	private void declareClassMaps()
	{
		ImmutableList<AntlrClassMap> declarations = this.domainModel.getClassMaps().toImmutable();
		ImmutableList<AntlrClassMap> notFound = declarations.select((classMap) ->
			classMap.getReferencedDeclaration().isNotFound()
		);
		notFound.each((classMap) ->
			this.compilerAnnotationHolder.add("ERR_MAP_CLS", "Cannot find class '%s'.".formatted(classMap), classMap)
		);
		ImmutableList<AntlrClassMap> classMaps = declarations.newWithoutAll(notFound);
		StorageResolver.getDuplicates(classMaps).each((duplicates) ->
			this.compilerAnnotationHolder.add(
				"ERR_MAP_DUP",
				"Duplicate mapping of class '%s'.".formatted(duplicates.getFirst()),
				duplicates
			)
		);
		classMaps.each((classMap) -> this.classMapsByName.putIfAbsent(classMap.getName(), classMap));
	}

	private void declareAssociationMaps()
	{
		ImmutableList<AntlrAssociationMap> declarations = this.domainModel.getAssociationMaps().toImmutable();
		ImmutableList<AntlrAssociationMap> notFound = declarations.select((associationMap) ->
			associationMap.getReferencedDeclaration().isNotFound()
		);
		notFound.each((associationMap) ->
			this.compilerAnnotationHolder.add(
				"ERR_MAP_ASO",
				"Cannot find association '%s'.".formatted(associationMap),
				associationMap
			)
		);
		ImmutableList<AntlrAssociationMap> associationMaps = declarations.newWithoutAll(notFound);
		StorageResolver.getDuplicates(associationMaps).each((duplicates) ->
			this.compilerAnnotationHolder.add(
				"ERR_MAP_DUP",
				"Duplicate mapping of association '%s'.".formatted(duplicates.getFirst()),
				duplicates
			)
		);
		associationMaps.each((associationMap) ->
		{
			associationMap.getReferencedDeclaration().setHasMapping();
			this.associationMapsByName.putIfAbsent(associationMap.getName(), associationMap);
		});
	}

	private static <ElementType extends AntlrNamedElement> ImmutableList<ImmutableList<ElementType>> getDuplicates(
		ImmutableList<ElementType> elements
	)
	{
		return elements
			.distinctBy(AntlrNamedElement::getName)
			.collect((first) -> elements.select((element) -> element.getName().equals(first.getName())))
			.select((elementsWithName) -> elementsWithName.size() > 1);
	}

	// </editor-fold>

	// <editor-fold desc="Classes">
	private void mapClass(AntlrClass klass)
	{
		Optional<AntlrClassMap> classMap = Optional.ofNullable(this.classMapsByName.get(klass.getName()));
		String defaultTableName = StorageResolver.toStorageName(klass.getName());
		String tableName = classMap
			.map((declaration) -> declaration.getTableReference().getName())
			.orElse(defaultTableName);

		StoredTable table = this.tablesByName.get(tableName);
		if (table == null)
		{
			if (!tableName.equals(defaultTableName))
			{
				this.reportMissingTable(classMap.orElseThrow().getTableReference());
			}
			table = new StoredTable(tableName, klass.getPackageName(), Optional.empty());
			this.tablesByName.put(tableName, table);
		}

		AntlrClass otherClass = this.classesByTable.putIfAbsent(table, klass);
		if (otherClass != null)
		{
			String message = "Table '%s' stores class '%s', so it can't also store class '%s'.".formatted(
				tableName,
				otherClass.getName(),
				klass.getName()
			);
			this.compilerAnnotationHolder.add(
				"ERR_MAP_SHR",
				message,
				Lists.immutable.with(classMap.<IAntlrElement>map(AntlrClassMap::getTableReference).orElse(klass)),
				Lists.immutable
					.<IAntlrElement>with(otherClass)
					.newWithAll(
						Optional.ofNullable(this.classMapsByName.get(otherClass.getName()))
							.map(AntlrClassMap::getTableReference)
							.stream()
							.toList()
					)
					.newWithAll(classMap.stream().toList())
			);
			return;
		}
		table.setUsed();
		if (klass.isSystemTemporal())
		{
			table.setSystemTemporal(true);
		}
		else if (table.isSystemTemporal())
		{
			AntlrTable declaration = table.getDeclaration().orElseThrow();
			this.compilerAnnotationHolder.add(
				"ERR_TBL_TMP",
				"Table '%s' is systemTemporal but class '%s' is not.".formatted(table, klass),
				declaration.getModifiers("systemTemporal"),
				Lists.immutable.<IAntlrElement>with(declaration, klass)
			);
		}

		var storedClass = new StoredClass(
			klass,
			table,
			classMap,
			OrderedMapAdapter.adapt(new LinkedHashMap<>()),
			Lists.mutable.empty()
		);
		this.storedClasses.put(klass, storedClass);

		MutableMap<String, AntlrPropertyMap> propertyMaps = this.getPropertyMaps(klass, classMap);
		boolean hasDeclaredKey = table.hasDeclaredKey();
		for (AntlrDataTypeProperty<?> property : this.getStoredProperties(klass))
		{
			this.mapProperty(
				storedClass,
				property,
				Optional.ofNullable(propertyMaps.get(property.getName())),
				hasDeclaredKey
			);
		}
		classMap.ifPresent((declaration) -> this.reportInferredClassMap(storedClass, declaration));
	}

	private MutableMap<String, AntlrPropertyMap> getPropertyMaps(AntlrClass klass, Optional<AntlrClassMap> classMap)
	{
		MutableMap<String, AntlrPropertyMap> result = Maps.mutable.empty();
		ImmutableList<String> storedPropertyNames = this.getStoredProperties(klass).collect(AntlrNamedElement::getName);
		ImmutableList<AntlrPropertyMap> declarations = classMap
			.map((declaration) -> declaration.getPropertyMaps().toImmutable())
			.orElseGet(Lists.immutable::empty);
		ImmutableList<AntlrPropertyMap> notStored = declarations.reject((propertyMap) ->
			storedPropertyNames.contains(propertyMap.getName())
		);
		notStored.each((propertyMap) ->
		{
			AntlrDataTypeProperty<?> property = propertyMap.getReferencedDeclaration();
			this.compilerAnnotationHolder.add(
				"ERR_MAP_PRP",
				property.isNotFound() ?
					"Cannot find member '%s.%s'.".formatted(klass, propertyMap) :
					"Property '%s' is not stored in table '%s'.".formatted(
						property,
						classMap.orElseThrow().getTableReference()
					),
				Lists.immutable.with(propertyMap),
				Lists.immutable
					.<IAntlrElement>withAll(classMap.stream().toList())
					.newWithAll(
						property.isNotFound() ?
							Lists.immutable.empty() :
							Lists.immutable.with(
								property,
								property.getOwningClassifier(),
								classMap.orElseThrow().getTableReference()
							)
					)
			);
		});
		ImmutableList<AntlrPropertyMap> propertyMaps = declarations.newWithoutAll(notStored);
		StorageResolver.getDuplicates(propertyMaps).each((duplicates) ->
			this.compilerAnnotationHolder.add(
				"ERR_MAP_DUP",
				"Duplicate mapping of property '%s.%s'.".formatted(klass, duplicates.getFirst()),
				duplicates,
				Lists.immutable.withAll(classMap.stream().toList())
			)
		);
		propertyMaps.each((propertyMap) -> result.putIfAbsent(propertyMap.getName(), propertyMap));
		return result;
	}

	private ImmutableList<AntlrDataTypeProperty<?>> getStoredProperties(AntlrClass klass)
	{
		ImmutableList<String> superClassPropertyNames = klass
			.getSuperClass()
			.map(AntlrClass::getInheritedFirstDataTypeProperties)
			.orElseGet(Lists.immutable::empty)
			.collect(AntlrNamedElement::getName);
		return klass
			.getInheritedFirstDataTypeProperties()
			.reject((property) -> property.isDerived() || property.getAggregation().isPresent())
			.reject((property) -> property.getType() == AntlrPrimitiveType.TEMPORAL_RANGE)
			.select(
				(property) ->
					property.isKey() ||
					property.getType() == AntlrPrimitiveType.TEMPORAL_INSTANT ||
					!superClassPropertyNames.contains(property.getName())
			);
	}

	private void mapProperty(
		StoredClass storedClass,
		AntlrDataTypeProperty<?> property,
		Optional<AntlrPropertyMap> propertyMap,
		boolean hasDeclaredKey
	)
	{
		StoredTable table = storedClass.table();
		String columnName = propertyMap
			.map((declaration) -> declaration.getColumnReference().getName())
			.orElseGet(() -> StorageResolver.toStorageName(property.getName()));
		Optional<StoredColumn> declaredColumn = table.findColumn(columnName);

		Optional<AntlrPropertyMap> brokenPropertyMap = propertyMap.filter(
			(declaration) -> declaredColumn.isEmpty() && !StorageResolver.isDefault(property, columnName)
		);
		brokenPropertyMap.ifPresent((declaration) ->
			this.reportMissingColumn(
				table,
				storedClass.classMap().orElseThrow().getTableReference(),
				declaration.getColumnReference()
			)
		);
		if (brokenPropertyMap.isEmpty() && declaredColumn.isEmpty() && table.isExternal())
		{
			this.reportExternal(
				table,
				columnName,
				"property '%s'".formatted(property),
				Lists.immutable.with(property, property.getOwningClassifier())
			);
		}

		StoredColumn column = declaredColumn.orElseGet(() ->
		{
			var added = new StoredColumn(
				table,
				columnName,
				property.getType(),
				property.isOptional() && property.getType() != AntlrPrimitiveType.TEMPORAL_INSTANT,
				property.isKey() && !hasDeclaredKey,
				property.isTo(),
				Optional.empty(),
				Optional.ofNullable(property.getMaxLengthValidations().getFirst()).map(
					AbstractAntlrNumericPropertyValidation::getNumber
				)
			);
			table.addColumn(added);
			return added;
		});

		if (column.isMapped())
		{
			ImmutableList<AntlrDataTypeProperty<?>> properties = storedClass
				.columnsByProperty()
				.keyValuesView()
				.select((pair) -> pair.getTwo() == column)
				.collect(Pair::getOne)
				.toImmutableList()
				.newWith(property);
			this.compilerAnnotationHolder.add(
				"ERR_MAP_COL",
				"Properties %s are stored in the same column '%s'.".formatted(properties, column),
				properties.collect((mappedProperty) ->
					storedClass
						.classMap()
						.flatMap((classMap) ->
							classMap
								.getPropertyMaps()
								.detectOptional((declaration) -> declaration.getName().equals(mappedProperty.getName()))
						)
						.<IAntlrElement>map(AntlrPropertyMap::getColumnReference)
						.orElse(mappedProperty)
				),
				Lists.immutable
					.<IAntlrElement>withAll(properties)
					.newWithAll(properties.collect(AntlrDataTypeProperty::getOwningClassifier))
					.newWithAll(storedClass.classMap().map(AntlrClassMap::getTableReference).stream().toList())
					.newWithAll(StorageResolver.getDeclarationElements(column))
			);
			return;
		}
		column.setMapped();
		if (hasDeclaredKey && brokenPropertyMap.isEmpty())
		{
			this.reportPropertyKeyMismatch(property, column);
		}
		if (declaredColumn.isPresent())
		{
			column.setTemporalTo(property.isTo());
			this.reportPropertyTypeMismatch(storedClass, property, column, propertyMap);
			this.reportPropertyOptionalMismatch(property, column);
			if (property.isKey() && !hasDeclaredKey)
			{
				column.setKey(true);
			}
		}
		storedClass.columnsByProperty().put(property, column);
	}

	private void reportPropertyTypeMismatch(
		StoredClass storedClass,
		AntlrDataTypeProperty<?> property,
		StoredColumn column,
		Optional<AntlrPropertyMap> propertyMap
	)
	{
		if (column.getType() == property.getType() || column.getType().isError() || property.getType().isError())
		{
			return;
		}
		this.compilerAnnotationHolder.add(
			"ERR_MAP_TYP",
			"Property '%s' has type '%s' but column '%s' has type '%s'.".formatted(
				property,
				property.getType().getName(),
				column,
				column.getType().getName()
			),
			Lists.immutable
				.<IAntlrElement>with(property.getDataTypeReference())
				.newWithAll(this.getTypeElements(column)),
			Lists.immutable
				.<IAntlrElement>with(property, property.getOwningClassifier())
				.newWithAll(this.getNameElements(column))
				.newWithAll(
					propertyMap
						.map((declaration) ->
							Lists.immutable.<IAntlrElement>with(declaration, declaration.getColumnReference())
						)
						.orElseGet(Lists.immutable::empty)
				)
		);
	}

	private void reportPropertyOptionalMismatch(AntlrDataTypeProperty<?> property, StoredColumn column)
	{
		if (property.isOptional() || !column.isOptional())
		{
			return;
		}
		this.compilerAnnotationHolder.add(
			"ERR_MAP_OPT",
			"Property '%s' is required but '%s' is optional.".formatted(property, column),
			Lists.immutable
				.<IAntlrElement>with(property.getDataTypeReference())
				.newWithAll(this.getOptionalElements(column)),
			Lists.immutable
				.<IAntlrElement>with(property, property.getOwningClassifier())
				.newWithAll(StorageResolver.getDeclarationElements(column))
		);
	}

	private void reportPropertyKeyMismatch(AntlrDataTypeProperty<?> property, StoredColumn column)
	{
		if (!property.isKey() || column.isKey())
		{
			return;
		}
		ImmutableList<AntlrColumn> keyColumns = column
			.getTable()
			.getDeclaration()
			.orElseThrow()
			.getColumns()
			.select(AntlrColumn::isKey)
			.toImmutable();
		this.compilerAnnotationHolder.add(
			"ERR_MAP_KEY",
			"Property '%s' is a key but column '%s' is not part of the key of its table: %s.".formatted(
				property,
				column,
				keyColumns
			),
			Lists.immutable.<IAntlrElement>with(property).newWithAll(keyColumns),
			Lists.immutable
				.<IAntlrElement>with(property.getOwningClassifier())
				.newWithAll(StorageResolver.getDeclarationElements(column))
		);
	}

	private void reportInferredClassMap(StoredClass storedClass, AntlrClassMap classMap)
	{
		AntlrClass klass = storedClass.klass();
		boolean isInferred =
			storedClass.table().getName().equals(StorageResolver.toStorageName(klass.getName())) &&
			classMap.getJoin().isEmpty() &&
			classMap
				.getPropertyMaps()
				.allSatisfy((propertyMap) ->
					propertyMap
						.getColumnReference()
						.getName()
						.equals(StorageResolver.toStorageName(propertyMap.getName()))
				);
		if (isInferred)
		{
			this.compilerAnnotationHolder.add(
				"ERR_MAP_INF",
				"The mapping of class '%s' is inferred and can be removed.".formatted(klass),
				classMap,
				AnnotationSeverity.WARNING
			);
		}
	}

	// </editor-fold>

	// <editor-fold desc="Keys">
	private boolean inheritsKey(AntlrClass klass)
	{
		Optional<StoredTable> superClassTable = klass
			.getSuperClass()
			.map(this.storedClasses::get)
			.map(StoredClass::table);
		klass.getSuperClass().ifPresent(this::resolveKey);
		return superClassTable.map(StoredTable::getKeyColumns).filter(ImmutableList::notEmpty).isPresent();
	}

	private void resolveKey(AntlrClass klass)
	{
		StoredClass storedClass = this.storedClasses.get(klass);
		if (storedClass == null || this.classesWithResolvedKeys.contains(klass))
		{
			return;
		}
		if (!this.classesWithKeysInProgress.add(klass))
		{
			return;
		}

		if (!this.inheritsKey(klass) && !storedClass.table().hasDeclaredKey())
		{
			this.getKeyEnds(klass)
				.reject((associationEnd) -> this.associationsInProgress.contains(associationEnd.getOwningAssociation()))
				.each((associationEnd) ->
				{
					this.resolveJoins(associationEnd.getOwningAssociation());
					this.getReferenceColumns(associationEnd).each((column) -> column.setKey(true));
				});
		}
		this.resolveSuperClassJoin(storedClass);
		this.classesWithResolvedKeys.add(klass);
	}

	private ImmutableList<AntlrAssociationEnd> getKeyEnds(AntlrClass klass)
	{
		ImmutableList<AntlrAssociationEnd> requiredEnds = klass
			.getDeclaredAssociationEnds()
			.select((end) -> end.isToOneRequired() && this.isReferenceHolder(end))
			.reject(AntlrAssociationEnd::hasForeignKeys)
			.toImmutable();
		if (klass.getAllDataTypeProperties().anySatisfy(AntlrDataTypeProperty::isId))
		{
			return Lists.immutable.empty();
		}
		ImmutableList<AntlrAssociationEnd> versionedEnds = requiredEnds.select(AntlrAssociationEnd::isVersioned);
		if (versionedEnds.notEmpty())
		{
			return versionedEnds;
		}
		if (klass.getAllKeyProperties().notEmpty())
		{
			return requiredEnds.select((end) -> end.getOpposite().isOwned());
		}
		ImmutableList<AntlrAssociationEnd> identifyingEnds = requiredEnds
			.reject(AntlrAssociationEnd::isLastUpdatedBy)
			.reject((end) -> end.getOwningAssociation().hasFilteredRelationship());
		ImmutableList<AntlrAssociationEnd> onlyChildEnds = identifyingEnds.select(
			(end) -> end.getOpposite().isOwned() && end.getOpposite().isToOne()
		);
		return onlyChildEnds.isEmpty() ? identifyingEnds : onlyChildEnds;
	}

	private boolean isReferenceHolder(AntlrAssociationEnd associationEnd)
	{
		if (this.joinsByAssociation.containsKey(associationEnd.getOwningAssociation()))
		{
			return this.getReferenceColumns(associationEnd).notEmpty();
		}
		return associationEnd
			.getOwningAssociation()
			.getInferredForeignKeyEnd()
			.filter((foreignKeyEnd) -> foreignKeyEnd == associationEnd.getOpposite())
			.isPresent();
	}

	private void resolveSuperClassJoin(StoredClass storedClass)
	{
		Optional<AntlrJoin> declaredJoin = storedClass.classMap().flatMap(AntlrClassMap::getJoin);
		storedClass
			.klass()
			.getSuperClass()
			.map(this.storedClasses::get)
			.ifPresentOrElse(
				(superClass) ->
				{
					this.resolveKey(superClass.klass());
					declaredJoin.ifPresentOrElse(
						(join) -> this.resolveDeclaredSuperClassJoin(storedClass, superClass, join),
						() -> this.inferSuperClassJoin(storedClass, superClass)
					);
				},
				() ->
					declaredJoin.ifPresent((join) ->
						this.compilerAnnotationHolder.add(
							"ERR_MAP_JON",
							"Class '%s' has no superclass to join.".formatted(storedClass.klass()),
							Lists.immutable.with(join),
							Lists.immutable.with(join.getSurroundingElement().orElseThrow())
						)
					)
			);
	}

	private void resolveDeclaredSuperClassJoin(StoredClass storedClass, StoredClass superClass, AntlrJoin declaredJoin)
	{
		this.findJoin(declaredJoin).ifPresent((join) ->
		{
			if (join.source() != storedClass.table() || join.target() != superClass.table())
			{
				this.reportJoinPath(
					declaredJoin,
					"The join of class '%s'".formatted(storedClass.klass()),
					storedClass.table(),
					superClass.table(),
					join
				);
				return;
			}
			this.reportSuperClassJoinKey(storedClass, superClass, declaredJoin, join);
			storedClass.superClassJoins().add(join);
		});
	}

	private void reportSuperClassJoinKey(
		StoredClass storedClass,
		StoredClass superClass,
		AntlrJoin declaredJoin,
		StoredJoin join
	)
	{
		if (StorageResolver.isKey(superClass.table(), join.columnPairs().collect(Pair::getTwo)))
		{
			return;
		}
		ImmutableList<StoredColumn> keyColumns = this.getOrderedKeyColumns(superClass.table());
		this.compilerAnnotationHolder.add(
			"ERR_MAP_KEY",
			"The join of class '%s' must match the key of superclass '%s': %s.".formatted(
				storedClass.klass(),
				superClass.klass(),
				keyColumns
			),
			declaredJoin.getColumnEqualities().collect((equality) -> equality.target().getColumnReference()),
			Lists.immutable
				.<IAntlrElement>with(declaredJoin.getSurroundingElement().orElseThrow(), superClass.klass())
				.newWithAll(keyColumns.flatCollect(this::getNameElements))
				.distinct()
		);
	}

	private void inferSuperClassJoin(StoredClass storedClass, StoredClass superClass)
	{
		ImmutableList<StoredColumn> keyColumns = this.getOrderedKeyColumns(superClass.table());
		ImmutableList<Pair<StoredColumn, StoredColumn>> columnPairs = keyColumns.collect((keyColumn) ->
			Tuples.pair(
				storedClass
					.table()
					.findColumn(keyColumn.getName())
					.filter(StoredColumn::isMapped)
					.orElseGet(() ->
						this.getOrAddColumn(
							storedClass.table(),
							keyColumn.getName(),
							keyColumn,
							false,
							true,
							"the key of superclass '%s'".formatted(superClass.klass()),
							Lists.immutable.with(superClass.klass())
						)
					),
				keyColumn
			)
		);
		if (columnPairs.notEmpty())
		{
			storedClass
				.superClassJoins()
				.add(new StoredJoin(storedClass.table(), superClass.table(), columnPairs, true));
		}
	}

	// </editor-fold>

	// <editor-fold desc="Associations">
	private boolean canBeStored(AntlrAssociation association)
	{
		return (
			association.getNumAssociationEnds() == 2 &&
			this.storedClasses.containsKey(association.getSourceEnd().getType()) &&
			this.storedClasses.containsKey(association.getTargetEnd().getType())
		);
	}

	private Optional<ImmutableList<StoredJoin>> findExplicitJoins(AntlrAssociation association)
	{
		ImmutableList<Pair<AntlrDataTypeProperty<?>, AntlrDataTypeProperty<?>>> joinedProperties =
			this.getJoinedProperties(association);
		AntlrAssociationMap associationMap = this.associationMapsByName.get(association.getName());
		if (associationMap != null)
		{
			if (joinedProperties.notEmpty() && !association.getRelationship().hasMacro())
			{
				this.compilerAnnotationHolder.add(
					"ERR_MAP_REL",
					"Association '%s' is joined by both its relationship and its mapping.".formatted(association),
					Lists.immutable
						.<IAntlrElement>withAll(associationMap.getJoins())
						.newWithAll(association.getRelationship().getCriteria().getJoinCriteria()),
					Lists.immutable.with(association, associationMap)
				);
			}
			return this.findDeclaredJoins(association, associationMap);
		}

		if (joinedProperties.isEmpty() || association.isManyToMany())
		{
			return Optional.empty();
		}
		return this.findPropertyJoin(association, joinedProperties).map(Lists.immutable::with);
	}

	private ImmutableList<Pair<AntlrDataTypeProperty<?>, AntlrDataTypeProperty<?>>> getJoinedProperties(
		AntlrAssociation association
	)
	{
		return association.getRelationship() == null ?
			Lists.immutable.empty() :
			association.getRelationship().getCriteria().getJoinedProperties();
	}

	private Optional<StoredJoin> findPropertyJoin(
		AntlrAssociation association,
		ImmutableList<Pair<AntlrDataTypeProperty<?>, AntlrDataTypeProperty<?>>> joinedProperties
	)
	{
		MutableList<Pair<StoredColumn, StoredColumn>> columnPairs = Lists.mutable.empty();
		for (Pair<AntlrDataTypeProperty<?>, AntlrDataTypeProperty<?>> pair : joinedProperties)
		{
			Optional<StoredColumn> source = this.findColumn(association.getSourceEnd().getType(), pair.getOne());
			Optional<StoredColumn> target = this.findColumn(association.getTargetEnd().getType(), pair.getTwo());
			if (source.isEmpty())
			{
				this.reportPropertyNotStored(association, association.getSourceEnd().getType(), pair.getOne());
			}
			if (target.isEmpty())
			{
				this.reportPropertyNotStored(association, association.getTargetEnd().getType(), pair.getTwo());
			}
			source.ifPresent((sourceColumn) ->
				target.ifPresent((targetColumn) -> columnPairs.add(Tuples.pair(sourceColumn, targetColumn)))
			);
		}
		if (columnPairs.size() < joinedProperties.size())
		{
			return Optional.empty();
		}
		boolean isHeldBySource = association.getTargetEnd().hasForeignKeys();
		return this.createJoin(association, columnPairs.toImmutable(), isHeldBySource);
	}

	private Optional<StoredJoin> createJoin(
		AntlrAssociation association,
		ImmutableList<Pair<StoredColumn, StoredColumn>> columnPairs,
		boolean isHeldBySource
	)
	{
		ImmutableList<StoredTable> sources = columnPairs.collect((pair) -> pair.getOne().getTable()).distinct();
		ImmutableList<StoredTable> targets = columnPairs.collect((pair) -> pair.getTwo().getTable()).distinct();
		if (sources.size() == 1 && targets.size() == 1)
		{
			return Optional.of(new StoredJoin(sources.getOnly(), targets.getOnly(), columnPairs, isHeldBySource));
		}
		ImmutableList<StoredColumn> columns = columnPairs.collect(sources.size() == 1 ? Pair::getTwo : Pair::getOne);
		this.compilerAnnotationHolder.add(
			"ERR_MAP_JON",
			"Relationship in association '%s' joins on properties stored in several tables: %s.".formatted(
				association,
				columns.collect((column) -> this.findProperty(column).orElseThrow())
			),
			columns.collect((column) -> this.findProperty(column).orElseThrow()),
			Lists.immutable
				.<IAntlrElement>with(association)
				.newWithAll(
					columns
						.collect((column) -> this.findProperty(column).orElseThrow().getOwningClassifier())
						.distinct()
				)
		);
		return Optional.empty();
	}

	private Optional<StoredColumn> findColumn(AntlrClass klass, AntlrDataTypeProperty<?> property)
	{
		StoredClass storedClass = this.storedClasses.get(klass);
		if (storedClass == null || property.isError())
		{
			return Optional.empty();
		}
		return klass
			.getHierarchy()
			.asLazy()
			.selectInstancesOf(AntlrClass.class)
			.collect(this.storedClasses::get)
			.select(Objects::nonNull)
			.flatCollect((hierarchyClass) -> hierarchyClass.columnsByProperty().keyValuesView())
			.detectOptional((pair) -> pair.getOne().getName().equals(property.getName()))
			.map(Pair::getTwo);
	}

	private void resolveJoins(AntlrAssociation association)
	{
		if (
			this.joinsByAssociation.containsKey(association) ||
			this.associationMapsByName.containsKey(association.getName()) ||
			!this.canBeStored(association) ||
			!this.associationsInProgress.add(association)
		)
		{
			return;
		}

		boolean isJoinedByRelationship =
			!association.isManyToMany() &&
			association.getRelationship() != null &&
			!association.getRelationship().getCriteria().isMissingJoin();
		if (!isJoinedByRelationship)
		{
			Optional<ImmutableList<StoredJoin>> joins = association.isManyToMany() ?
				this.inferLinkTable(association) :
				association.getInferredForeignKeyEnd().flatMap(this::inferReference);
			joins.ifPresent((storedJoins) -> this.putJoins(association, storedJoins));
		}
		this.associationsInProgress.remove(association);
	}

	private Optional<ImmutableList<StoredJoin>> inferReference(AntlrAssociationEnd foreignKeyEnd)
	{
		AntlrAssociationEnd referenceEnd = foreignKeyEnd.getOpposite();
		StoredTable holder = this.storedClasses.get(foreignKeyEnd.getType()).table();
		StoredTable referenced = this.storedClasses.get(referenceEnd.getType()).table();
		this.resolveKey(referenceEnd.getType());

		ImmutableList<Pair<StoredColumn, StoredColumn>> columnPairs = this.getOrderedKeyColumns(referenced).collect(
			(keyColumn) ->
				Tuples.pair(
					this.getOrAddColumn(
						holder,
						StorageResolver.getReferenceColumnName(referenceEnd, keyColumn),
						keyColumn,
						!referenceEnd.isToOneRequired(),
						false,
						"association end '%s'".formatted(referenceEnd),
						referenceEnd.getQualifiedNameElements()
					),
					keyColumn
				)
		);
		if (columnPairs.isEmpty())
		{
			return Optional.empty();
		}
		return Optional.of(
			Lists.immutable.with(
				foreignKeyEnd.isSourceEnd() ?
					new StoredJoin(holder, referenced, columnPairs, true) :
					new StoredJoin(referenced, holder, columnPairs.collect(Pair::swap), false)
			)
		);
	}

	private static String getReferenceColumnName(AntlrAssociationEnd referenceEnd, StoredColumn keyColumn)
	{
		if (referenceEnd.isVersioned())
		{
			return keyColumn.getName();
		}
		String endName = StorageResolver.toStorageName(referenceEnd.getName());
		// These are the columns of the properties that audited classes had, so that existing tables stay valid
		boolean isNamedAfterAuditModifier =
			(referenceEnd.isCreatedBy() && "CREATED_BY".equals(endName)) ||
			(referenceEnd.isLastUpdatedBy() && "LAST_UPDATED_BY".equals(endName));
		return endName + "_" + (isNamedAfterAuditModifier ? "ID" : keyColumn.getName());
	}

	private void completeVersionJoin(AntlrAssociation association)
	{
		ImmutableList<StoredJoin> joins = this.joinsByAssociation.get(association);
		if (joins == null || !association.getTargetEnd().isVersion())
		{
			return;
		}
		StoredJoin join = joins.getOnly();
		ImmutableList<Pair<StoredColumn, StoredColumn>> missingPairs = this.getOrderedKeyColumns(join.source())
			.reject((keyColumn) -> join.columnPairs().anySatisfy((pair) -> pair.getOne() == keyColumn))
			.collect((keyColumn) ->
				Tuples.pair(
					keyColumn,
					this.getOrAddColumn(
						join.target(),
						keyColumn.getName(),
						keyColumn,
						false,
						true,
						"association end '%s'".formatted(association.getSourceEnd()),
						association.getSourceEnd().getQualifiedNameElements()
					)
				)
			);
		if (missingPairs.notEmpty())
		{
			var completeJoin = new StoredJoin(
				join.source(),
				join.target(),
				join.columnPairs().newWithAll(missingPairs),
				join.isReferenceHeldBySource()
			);
			this.putJoins(association, Lists.immutable.with(completeJoin));
		}
	}

	private Optional<ImmutableList<StoredJoin>> inferLinkTable(AntlrAssociation association)
	{
		AntlrAssociationEnd sourceEnd = association.getSourceEnd();
		AntlrAssociationEnd targetEnd = association.getTargetEnd();
		this.resolveKey(sourceEnd.getType());
		this.resolveKey(targetEnd.getType());
		StoredTable source = this.storedClasses.get(sourceEnd.getType()).table();
		StoredTable target = this.storedClasses.get(targetEnd.getType()).table();
		if (source.getKeyColumns().isEmpty() || target.getKeyColumns().isEmpty())
		{
			return Optional.empty();
		}

		String tableName = StorageResolver.toStorageName(association.getName());
		StoredTable existingTable = this.tablesByName.get(tableName);
		if (existingTable != null && existingTable.isUsed())
		{
			this.reportSharedLinkTable(association, existingTable, association);
			return Optional.empty();
		}
		StoredTable linkTable = this.tablesByName.getIfAbsentPut(tableName, () ->
			new StoredTable(tableName, association.getPackageName(), Optional.empty())
		);
		linkTable.setUsed();
		this.inferLinkTemporality(linkTable, source, target);

		ImmutableList<Pair<StoredColumn, StoredColumn>> sourcePairs = this.inferLinkColumns(
			linkTable,
			sourceEnd,
			source
		);
		ImmutableList<Pair<StoredColumn, StoredColumn>> targetPairs = this.inferLinkColumns(
			linkTable,
			targetEnd,
			target
		);
		if (linkTable.isSystemTemporal())
		{
			this.reportSystemColumnConflict(association, sourceEnd, sourcePairs);
			this.reportSystemColumnConflict(association, targetEnd, targetPairs);
		}
		if (
			this.reportSharedLinkColumns(
				association,
				sourcePairs.collect(Pair::getOne),
				targetPairs.collect(Pair::getOne)
			)
		)
		{
			return Optional.empty();
		}
		this.inferSystemColumns(linkTable);
		return Optional.of(
			Lists.immutable.with(
				new StoredJoin(source, linkTable, sourcePairs.collect(Pair::swap), false),
				new StoredJoin(linkTable, target, targetPairs, true)
			)
		);
	}

	private boolean reportSharedLinkColumns(
		AntlrAssociation association,
		ImmutableList<StoredColumn> sourceColumns,
		ImmutableList<StoredColumn> targetColumns
	)
	{
		ImmutableList<StoredColumn> sharedColumns = sourceColumns.select(targetColumns::contains);
		if (sharedColumns.isEmpty())
		{
			return false;
		}
		this.compilerAnnotationHolder.add(
			"ERR_MTM_COL",
			"Ends '%s' and '%s' of many-to-many association '%s' both store a value in %s.".formatted(
				association.getSourceEnd().getName(),
				association.getTargetEnd().getName(),
				association,
				sharedColumns
			),
			Lists.immutable.with(association.getSourceEnd(), association.getTargetEnd()),
			Lists.immutable
				.<IAntlrElement>with(association)
				.newWithAll(sharedColumns.flatCollect((column) -> column.getDeclaration().stream().toList()))
		);
		return true;
	}

	private ImmutableList<Pair<StoredColumn, StoredColumn>> inferLinkColumns(
		StoredTable linkTable,
		AntlrAssociationEnd associationEnd,
		StoredTable table
	)
	{
		String prefix = StorageResolver.toStorageName(
			AssociationEndSingularizer.singularize(associationEnd.getName(), associationEnd.getType().getName())
		);
		return this.getOrderedKeyColumns(table).collect((keyColumn) ->
			Tuples.pair(
				this.getOrAddColumn(
					linkTable,
					prefix + "_" + keyColumn.getName(),
					keyColumn,
					false,
					true,
					"association end '%s'".formatted(associationEnd),
					associationEnd.getQualifiedNameElements()
				),
				keyColumn
			)
		);
	}

	private void reportSystemColumnConflict(
		AntlrAssociation association,
		AntlrAssociationEnd associationEnd,
		ImmutableList<Pair<StoredColumn, StoredColumn>> columnPairs
	)
	{
		ImmutableList<StoredColumn> systemColumns = columnPairs
			.collect(Pair::getOne)
			.select((column) -> SYSTEM_COLUMN_NAMES.contains(column.getName()));
		if (systemColumns.isEmpty())
		{
			return;
		}
		this.compilerAnnotationHolder.add(
			"ERR_MTM_COL",
			"End '%s' of many-to-many association '%s' stores a value in %s, which holds the system time range.".formatted(
				associationEnd,
				association,
				systemColumns
			),
			Lists.immutable.with(associationEnd),
			associationEnd
				.getOwnerReferences()
				.newWith(association)
				.newWithAll(systemColumns.flatCollect((column) -> column.getDeclaration().stream().toList()))
		);
	}

	// Links are versioned whenever one of the classes they connect is, or their history would be lost
	private void inferLinkTemporality(StoredTable linkTable, StoredTable source, StoredTable target)
	{
		if (source.isSystemTemporal() || target.isSystemTemporal())
		{
			linkTable.setSystemTemporal(true);
		}
	}

	private void inferSystemColumns(StoredTable linkTable)
	{
		if (!linkTable.isSystemTemporal())
		{
			return;
		}
		for (String name : SYSTEM_COLUMN_NAMES)
		{
			Optional<StoredColumn> existingColumn = linkTable.findColumn(name);
			if (existingColumn.isPresent())
			{
				existingColumn.orElseThrow().setTemporalTo("SYSTEM_TO".equals(name));
				continue;
			}
			if (linkTable.isExternal())
			{
				this.compilerAnnotationHolder.add(
					"ERR_TBL_EXT",
					"External table '%s' has no column '%s' for its system time range.".formatted(linkTable, name),
					linkTable.getDeclaration().orElseThrow()
				);
			}
			linkTable.addColumn(
				new StoredColumn(
					linkTable,
					name,
					AntlrPrimitiveType.TEMPORAL_INSTANT,
					false,
					false,
					"SYSTEM_TO".equals(name),
					Optional.empty(),
					Optional.empty()
				)
			);
		}
	}

	private StoredColumn getOrAddColumn(
		StoredTable table,
		String name,
		StoredColumn keyColumn,
		boolean isOptional,
		boolean isKey,
		String purpose,
		ImmutableList<IAntlrElement> purposeElements
	)
	{
		Optional<StoredColumn> existingColumn = table.findColumn(name);
		existingColumn
			.filter((column) -> column.getType() != keyColumn.getType() && !column.getType().isError())
			.ifPresent((column) -> this.reportReferenceTypeMismatch(column, keyColumn, purpose, purposeElements));
		return existingColumn.orElseGet(() ->
			this.addColumn(table, name, keyColumn, isOptional, isKey, purpose, purposeElements)
		);
	}

	private void reportReferenceTypeMismatch(
		StoredColumn column,
		StoredColumn keyColumn,
		String purpose,
		ImmutableList<IAntlrElement> purposeElements
	)
	{
		this.compilerAnnotationHolder.add(
			"ERR_MAP_TYP",
			"Column '%s' has type '%s' but holds %s, whose key '%s' has type '%s'.".formatted(
				column,
				column.getType().getName(),
				purpose,
				keyColumn,
				keyColumn.getType().getName()
			),
			this.getTypeElements(column).newWithAll(this.getTypeElements(keyColumn)),
			this.getNameElements(column).newWithAll(this.getNameElements(keyColumn)).newWithAll(purposeElements)
		);
	}

	private StoredColumn addColumn(
		StoredTable table,
		String name,
		StoredColumn keyColumn,
		boolean isOptional,
		boolean isKey,
		String purpose,
		ImmutableList<IAntlrElement> purposeElements
	)
	{
		if (table.isExternal())
		{
			this.reportExternal(table, name, purpose, purposeElements);
		}
		var column = new StoredColumn(
			table,
			name,
			keyColumn.getType(),
			isOptional,
			isKey && !table.hasDeclaredKey(),
			false,
			Optional.empty(),
			keyColumn.getMaxLength()
		);
		table.addColumn(column);
		return column;
	}

	// </editor-fold>

	// <editor-fold desc="Declared joins">
	private Optional<ImmutableList<StoredJoin>> findDeclaredJoins(
		AntlrAssociation association,
		AntlrAssociationMap associationMap
	)
	{
		ImmutableList<AntlrJoin> declaredJoins = associationMap.getJoins().toImmutable();
		int expectedJoins = association.isManyToMany() ? 2 : 1;
		if (declaredJoins.size() != expectedJoins)
		{
			this.compilerAnnotationHolder.add(
				"ERR_MAP_JON",
				"Association '%s' is %s, so its mapping must have %s but has %d.".formatted(
					association,
					association.isManyToMany() ? "many-to-many" : "not many-to-many",
					expectedJoins == 1 ? "one join" : "two joins",
					declaredJoins.size()
				),
				declaredJoins.isEmpty() ? Lists.immutable.with(associationMap) : declaredJoins,
				Lists.immutable.with(
					association,
					association.getSourceEnd().getMultiplicity(),
					association.getTargetEnd().getMultiplicity()
				)
			);
			return Optional.empty();
		}

		ImmutableList<StoredJoin> joins = declaredJoins
			.collect(this::findJoin)
			.select(Optional::isPresent)
			.collect(Optional::get);
		if (joins.size() != expectedJoins)
		{
			return Optional.empty();
		}

		StoredTable source = this.storedClasses.get(association.getSourceEnd().getType()).table();
		StoredTable target = this.storedClasses.get(association.getTargetEnd().getType()).table();
		StoredTable middle = association.isManyToMany() ? StorageResolver.getLinkTable(joins, source, target) : target;
		for (var index = 0; index < joins.size(); index++)
		{
			StoredJoin join = joins.get(index);
			StoredTable expectedSource = index == 0 ? source : middle;
			StoredTable expectedTarget = index == 0 ? middle : target;
			if (join.source() != expectedSource || join.target() != expectedTarget)
			{
				this.reportJoinPath(
					declaredJoins.get(index),
					"The mapping of association '%s'".formatted(association),
					expectedSource,
					expectedTarget,
					join
				);
				middle.setUsed();
				return Optional.empty();
			}
		}

		if (!association.isManyToMany())
		{
			StoredJoin join = joins.getOnly();
			boolean isHeldBySource = this.isDeclaredReferenceHeldBySource(association, join);
			var directed = new StoredJoin(join.source(), join.target(), join.columnPairs(), isHeldBySource);
			this.reportOptionalReference(association, directed, declaredJoins.getOnly());
			this.reportInferredAssociationMap(association, associationMap, directed);
			return Optional.of(Lists.immutable.with(directed));
		}

		if (this.classesByTable.containsKey(middle) || middle.isUsed())
		{
			this.reportSharedLinkTable(
				association,
				middle,
				declaredJoins.getFirst().getColumnEqualities().getFirst().target().getTableReference()
			);
			return Optional.empty();
		}
		middle.setUsed();
		if (
			this.reportSharedLinkColumns(
				association,
				joins.getFirst().columnPairs().collect(Pair::getTwo),
				joins.getLast().columnPairs().collect(Pair::getOne)
			)
		)
		{
			return Optional.empty();
		}
		this.inferLinkTemporality(middle, source, target);
		this.inferSystemColumns(middle);
		if (!middle.hasDeclaredKey())
		{
			joins
				.getFirst()
				.columnPairs()
				.each((pair) -> pair.getTwo().setKey(true));
			joins
				.getLast()
				.columnPairs()
				.each((pair) -> pair.getOne().setKey(true));
		}
		return Optional.of(
			Lists.immutable.with(
				new StoredJoin(source, middle, joins.getFirst().columnPairs(), false),
				new StoredJoin(middle, target, joins.getLast().columnPairs(), true)
			)
		);
	}

	private static StoredTable getLinkTable(ImmutableList<StoredJoin> joins, StoredTable source, StoredTable target)
	{
		return joins
			.flatCollect((join) -> Lists.immutable.with(join.target(), join.source()))
			.detectIfNone((table) -> table != source && table != target, joins.getFirst()::target);
	}

	private boolean isDeclaredReferenceHeldBySource(AntlrAssociation association, StoredJoin join)
	{
		if (association.getTargetEnd().isToMany())
		{
			return false;
		}
		if (association.getSourceEnd().isToMany())
		{
			return true;
		}
		boolean isSourceKey = StorageResolver.isKey(join.source(), join.columnPairs().collect(Pair::getOne));
		boolean isTargetKey = StorageResolver.isKey(join.target(), join.columnPairs().collect(Pair::getTwo));
		if (isSourceKey != isTargetKey)
		{
			return isTargetKey;
		}
		return association.getInferredForeignKeyEnd().filter(AntlrAssociationEnd::isSourceEnd).isPresent();
	}

	private static boolean isKey(StoredTable table, ImmutableList<StoredColumn> columns)
	{
		return table.getKeyColumns().notEmpty() && table.getKeyColumns().toSet().equals(columns.toSet());
	}

	private void reportOptionalReference(AntlrAssociation association, StoredJoin join, AntlrJoin declaredJoin)
	{
		AntlrAssociationEnd referenceEnd = join.isReferenceHeldBySource() ?
			association.getTargetEnd() :
			association.getSourceEnd();
		ImmutableList<StoredColumn> optionalColumns = join.getReferenceColumns().select(StoredColumn::isOptional);
		if (!referenceEnd.isToOneRequired() || optionalColumns.isEmpty())
		{
			return;
		}
		this.compilerAnnotationHolder.add(
			"ERR_MAP_OPT",
			"Association end '%s' is required but is held by optional columns %s.".formatted(
				referenceEnd,
				optionalColumns
			),
			Lists.immutable
				.<IAntlrElement>with(referenceEnd.getMultiplicity())
				.newWithAll(optionalColumns.flatCollect(this::getOptionalElements)),
			Lists.immutable
				.<IAntlrElement>withAll(referenceEnd.getQualifiedNameElements())
				.newWithAll(optionalColumns.flatCollect(this::getNameElements))
				.newWithAll(
					declaredJoin
						.getColumnEqualities()
						.collect(
							join.isReferenceHeldBySource() ? AntlrColumnEquality::source : AntlrColumnEquality::target
						)
						.collect(AntlrTableColumnReference::getColumnReference)
						.select((reference) ->
							optionalColumns.anySatisfy((column) -> column.getName().equals(reference.getName()))
						)
				)
		);
	}

	private void reportInferredAssociationMap(
		AntlrAssociation association,
		AntlrAssociationMap associationMap,
		StoredJoin join
	)
	{
		String prefix =
			StorageResolver.toStorageName(
				(join.isReferenceHeldBySource() ? association.getTargetEnd() : association.getSourceEnd()).getName()
			) + "_";
		ImmutableList<Pair<StoredColumn, StoredColumn>> referencePairs = join.isReferenceHeldBySource() ?
			join.columnPairs() :
			join.columnPairs().collect(Pair::swap);
		StoredTable referenced = join.isReferenceHeldBySource() ? join.target() : join.source();
		boolean isHeldByInferredEnd = association
			.getInferredForeignKeyEnd()
			.filter((end) -> end.isSourceEnd() == join.isReferenceHeldBySource())
			.isPresent();
		if (
			isHeldByInferredEnd &&
			StorageResolver.isKey(referenced, referencePairs.collect(Pair::getTwo)) &&
			referencePairs.allSatisfy((pair) ->
				pair
					.getOne()
					.getName()
					.equals(prefix + pair.getTwo().getName())
			)
		)
		{
			this.compilerAnnotationHolder.add(
				"ERR_MAP_INF",
				"The mapping of association '%s' is inferred and can be removed.".formatted(association),
				associationMap,
				AnnotationSeverity.WARNING
			);
		}
	}

	private Optional<StoredJoin> findJoin(AntlrJoin declaredJoin)
	{
		ImmutableList<AntlrColumnEquality> equalities = declaredJoin.getColumnEqualities();
		ImmutableList<Pair<StoredColumn, StoredColumn>> columnPairs = equalities.flatCollect((equality) ->
			this.findColumnPair(equality).stream().toList()
		);
		if (columnPairs.size() != equalities.size())
		{
			return Optional.empty();
		}

		StoredTable source = columnPairs.getFirst().getOne().getTable();
		StoredTable target = columnPairs.getFirst().getTwo().getTable();
		ImmutableList<AntlrTableReference> otherTables = equalities.flatCollect((equality) ->
			Lists.immutable
				.with(equality.source().getTableReference())
				.reject((reference) -> reference.getName().equals(source.getName()))
				.newWithAll(
					Lists.immutable
						.with(equality.target().getTableReference())
						.reject((reference) -> reference.getName().equals(target.getName()))
				)
		);
		if (otherTables.notEmpty())
		{
			AntlrColumnEquality first = equalities.getFirst();
			this.compilerAnnotationHolder.add(
				"ERR_MAP_JON",
				"Every part of a join must lead from the same table to the same table, but the first part leads from '%s' to '%s'.".formatted(
					source,
					target
				),
				otherTables,
				Lists.immutable.with(first.source().getTableReference(), first.target().getTableReference())
			);
			return Optional.empty();
		}
		return Optional.of(new StoredJoin(source, target, columnPairs, true));
	}

	private Optional<Pair<StoredColumn, StoredColumn>> findColumnPair(AntlrColumnEquality equality)
	{
		Optional<StoredColumn> maybeSource = this.resolveColumn(equality.source());
		Optional<StoredColumn> maybeTarget = this.resolveColumn(equality.target());
		return maybeSource.flatMap((source) ->
			maybeTarget.map((target) ->
			{
				if (source.getType() != target.getType())
				{
					this.reportJoinTypeMismatch(equality, source, target);
				}
				return Tuples.pair(source, target);
			})
		);
	}

	private Optional<StoredColumn> resolveColumn(AntlrTableColumnReference reference)
	{
		StoredTable table = this.tablesByName.get(reference.getTableReference().getName());
		if (table == null)
		{
			this.reportMissingTable(reference.getTableReference());
			return Optional.empty();
		}
		Optional<StoredColumn> column = table.findColumn(reference.getColumnReference().getName());
		if (column.isEmpty())
		{
			this.reportMissingColumn(table, reference.getTableReference(), reference.getColumnReference());
		}
		column.ifPresent(this.filledColumns::add);
		return column;
	}

	// </editor-fold>

	// <editor-fold desc="Report Compiler Errors">
	private void reportMissingTable(AntlrTableReference reference)
	{
		this.compilerAnnotationHolder.add("ERR_MAP_TBL", "Cannot find table '%s'.".formatted(reference), reference);
	}

	private void reportMissingColumn(
		StoredTable table,
		AntlrTableReference tableReference,
		AntlrColumnReference reference
	)
	{
		this.tablesWithMissingColumns.add(table);
		this.compilerAnnotationHolder.add(
			"ERR_MAP_COL",
			"Cannot find column '%s.%s'.".formatted(table, reference),
			Lists.immutable.with(reference),
			Lists.immutable.with(tableReference)
		);
	}

	private void reportExternal(
		StoredTable table,
		String columnName,
		String purpose,
		ImmutableList<IAntlrElement> purposeElements
	)
	{
		this.compilerAnnotationHolder.add(
			"ERR_TBL_EXT",
			"External table '%s' has no column '%s' for %s.".formatted(table, columnName, purpose),
			Lists.immutable.with(table.getDeclaration().orElseThrow()),
			purposeElements
		);
	}

	private void reportSharedLinkTable(AntlrAssociation association, StoredTable table, IAntlrElement offendingElement)
	{
		Optional<AntlrClass> storedClass = Optional.ofNullable(this.classesByTable.get(table));
		String storedElement = storedClass.map("class '%s'"::formatted).orElse("the links of another association");
		this.compilerAnnotationHolder.add(
			"ERR_MAP_SHR",
			"Table '%s' stores %s, so it can't also store the links of association '%s'.".formatted(
				table,
				storedElement,
				association
			),
			Lists.immutable.with(offendingElement),
			Lists.immutable
				.<IAntlrElement>withAll(storedClass.stream().toList())
				.newWithAll(table.getDeclaration().stream().toList())
				.newWith(association)
				.reject((element) -> element == offendingElement)
		);
	}

	private void reportJoinPath(
		AntlrJoin declaredJoin,
		String subject,
		StoredTable expectedSource,
		StoredTable expectedTarget,
		StoredJoin join
	)
	{
		AntlrColumnEquality first = declaredJoin.getColumnEqualities().getFirst();
		MutableList<IAntlrElement> wrongTables = Lists.mutable.empty();
		MutableList<IAntlrElement> relatedElements = Lists.mutable.with(
			declaredJoin.getSurroundingElement().orElseThrow()
		);
		(join.source() == expectedSource ? relatedElements : wrongTables).add(first.source().getTableReference());
		(join.target() == expectedTarget ? relatedElements : wrongTables).add(first.target().getTableReference());
		Lists.immutable
			.with(expectedSource, expectedTarget)
			.reject((table) -> table == join.source() || table == join.target())
			.each((table) -> table.getDeclaration().ifPresent(relatedElements::add));
		this.compilerAnnotationHolder.add(
			"ERR_MAP_JON",
			"%s must lead from table '%s' to table '%s', but this join leads from '%s' to '%s'.".formatted(
				subject,
				expectedSource,
				expectedTarget,
				join.source(),
				join.target()
			),
			wrongTables,
			relatedElements
		);
	}

	private void reportJoinTypeMismatch(AntlrColumnEquality equality, StoredColumn source, StoredColumn target)
	{
		ImmutableList<IAntlrElement> references = Lists.immutable.with(
			equality.source().getTableReference(),
			equality.source().getColumnReference(),
			equality.target().getTableReference(),
			equality.target().getColumnReference()
		);
		ImmutableList<IAntlrElement> types = this.getTypeElements(source).newWithAll(this.getTypeElements(target));
		this.compilerAnnotationHolder.add(
			"ERR_MAP_TYP",
			"Column '%s' has type '%s' but column '%s' has type '%s'.".formatted(
				source,
				source.getType().getName(),
				target,
				target.getType().getName()
			),
			equality.source().getColumnReference(),
			types.isEmpty() ? references : types,
			references
				.newWithAll(StorageResolver.getDeclarationElements(source))
				.newWithAll(StorageResolver.getDeclarationElements(target)),
			AnnotationSeverity.ERROR
		);
	}

	private void reportPropertyNotStored(
		AntlrAssociation association,
		AntlrClass klass,
		AntlrDataTypeProperty<?> property
	)
	{
		if (property.isError() || !this.storedClasses.containsKey(klass))
		{
			return;
		}
		this.compilerAnnotationHolder.add(
			"ERR_MAP_PRP",
			"Relationship in association '%s' joins on property '%s', which is not stored.".formatted(
				association,
				property
			),
			Lists.immutable.with(property),
			Lists.immutable.with(association, property.getOwningClassifier())
		);
	}

	private void reportSingleChild(AntlrAssociation association, ImmutableList<StoredJoin> joins)
	{
		if (joins.size() != 1)
		{
			return;
		}
		StoredJoin join = joins.getOnly();
		AntlrAssociationEnd childrenEnd = join.isReferenceHeldBySource() ?
			association.getSourceEnd() :
			association.getTargetEnd();
		StoredTable holder = join.isReferenceHeldBySource() ? join.source() : join.target();
		if (
			!childrenEnd.isToMany() ||
			!StorageResolver.isKey(holder, join.getReferenceColumns()) ||
			join.getReferenceColumns().anySatisfy(StoredColumn::isMapped)
		)
		{
			return;
		}
		AntlrAssociationEnd referenceEnd = childrenEnd.getOpposite();
		this.compilerAnnotationHolder.add(
			"ERR_KEY_MNY",
			"Association end '%s' is to-many, but the whole key of '%s' is the reference '%s'.".formatted(
				childrenEnd,
				childrenEnd.getType().getName(),
				referenceEnd.getName()
			),
			Lists.immutable.with(childrenEnd.getMultiplicity()),
			Lists.immutable
				.<IAntlrElement>withAll(childrenEnd.getQualifiedNameElements())
				.newWith(childrenEnd.getType())
				.newWith(referenceEnd)
				.newWithAll(join.getReferenceColumns().flatCollect(StorageResolver::getDeclarationElements))
				.distinct()
		);
	}

	private void reportUnfilledColumns()
	{
		this.joinsByAssociation
			.valuesView()
			.each((joins) -> this.filledColumns.addAllIterable(joins.flatCollect(StoredJoin::getReferenceColumns)));
		this.storedClasses
			.valuesView()
			.each((storedClass) ->
				this.filledColumns.addAllIterable(
					storedClass.superClassJoins().flatCollect(StoredJoin::getReferenceColumns)
				)
			);
		this.tablesByName
			.valuesView()
			.select(StoredTable::isUsed)
			.reject(StoredTable::isExternal)
			.reject(this.tablesWithMissingColumns::contains)
			.flatCollect(StoredTable::getColumns)
			.select(StoredColumn::isDeclared)
			.reject((column) -> column.isOptional() || column.isMapped() || this.filledColumns.contains(column))
			.reject((column) -> column.getTable().isSystemTemporal() && SYSTEM_COLUMN_NAMES.contains(column.getName()))
			.each((column) ->
				this.compilerAnnotationHolder.add(
					"ERR_COL_USE",
					"Column '%s' is required but stores no property or association.".formatted(column),
					column.getDeclaration().orElseThrow()
				)
			);
	}

	private void reportUnusedTables()
	{
		this.tablesByName
			.valuesView()
			.reject(StoredTable::isUsed)
			.each((table) ->
				this.compilerAnnotationHolder.add(
					"ERR_TBL_USE",
					"Table '%s' stores no class or association.".formatted(table),
					table.getDeclaration().orElseThrow(),
					AnnotationSeverity.WARNING
				)
			);
	}

	private ImmutableList<IAntlrElement> getNameElements(StoredColumn column)
	{
		return this.getColumnElements(column, (declaration) -> declaration, (property) -> property).newWithAll(
			column.getTable().getDeclaration().stream().toList()
		);
	}

	private static ImmutableList<IAntlrElement> getDeclarationElements(StoredColumn column)
	{
		return Lists.immutable
			.<IAntlrElement>withAll(column.getDeclaration().stream().toList())
			.newWithAll(column.getTable().getDeclaration().stream().toList());
	}

	private ImmutableList<IAntlrElement> getTypeElements(StoredColumn column)
	{
		return this.getColumnElements(
			column,
			AntlrColumn::getDataTypeReference,
			AntlrDataTypeProperty::getDataTypeReference
		);
	}

	private ImmutableList<IAntlrElement> getOptionalElements(StoredColumn column)
	{
		return this.getColumnElements(
			column,
			(declaration) -> declaration.getOptionalMarker().orElseThrow(),
			AntlrDataTypeProperty::getOptionalMarker
		);
	}

	// A column that only holds a reference and is not declared has nothing to underline
	private ImmutableList<IAntlrElement> getColumnElements(
		StoredColumn column,
		Function<? super AntlrColumn, ? extends IAntlrElement> fromDeclaration,
		Function<? super AntlrDataTypeProperty<?>, ? extends IAntlrElement> fromProperty
	)
	{
		return column
			.getDeclaration()
			.<IAntlrElement>map(fromDeclaration)
			.or(() -> this.findProperty(column).map(fromProperty))
			.map(Lists.immutable::with)
			.orElseGet(Lists.immutable::empty);
	}

	// </editor-fold>

	@Nonnull
	public StorageBuilder build()
	{
		ImmutableList<StoredTable> classTables = this.storedClasses
			.valuesView()
			.collect(StoredClass::table)
			.toImmutableList();
		ImmutableList<StoredTable> linkTables = this.domainModel
			.getAssociations()
			.select(AntlrAssociation::isManyToMany)
			.collect((association) -> association.getJoins().getFirst().target())
			.distinct()
			.toImmutable();
		ImmutableList<TableDefinition> tableDefinitions = classTables.newWithAll(linkTables).collect(this::buildTable);
		ImmutableList<ClassMappingDefinition> classMappingDefinitions = this.storedClasses
			.valuesView()
			.collect(StoredClass::build)
			.toImmutableList();
		ImmutableList<AssociationMappingDefinition> associationMappingDefinitions = this.domainModel
			.getAssociations()
			.collect((association) ->
				new AssociationMappingDefinition(
					association.getElementBuilder(),
					association.getJoins().collect(StorageResolver::buildJoin)
				)
			)
			.toImmutable();
		return new StorageBuilder(tableDefinitions, classMappingDefinitions, associationMappingDefinitions);
	}

	@Nonnull
	Optional<AntlrDataTypeProperty<?>> findProperty(@Nonnull StoredColumn column)
	{
		return Optional.ofNullable(this.classesByTable.get(column.getTable()))
			.map(this.storedClasses::get)
			.flatMap((storedClass) ->
				storedClass
					.columnsByProperty()
					.keyValuesView()
					.detectOptional((pair) -> pair.getTwo() == column)
					.map(Pair::getOne)
			);
	}

	@Nonnull
	ImmutableList<StoredReference> getReferences(@Nonnull StoredColumn column)
	{
		return this.domainModel
			.getAssociations()
			.flatCollect(StorageResolver::getReferences)
			.select((reference) -> reference.join().getReferenceColumns().contains(column))
			.toImmutable()
			.newWithAll(this.getInheritedReferences(column));
	}

	private static ImmutableList<StoredReference> getReferences(AntlrAssociation association)
	{
		ImmutableList<StoredJoin> joins = association.getJoins();
		return joins.collect((join) ->
		{
			boolean leadsToTarget = joins.size() == 1 ? join.isReferenceHeldBySource() : join != joins.getFirst();
			return new StoredReference(leadsToTarget ? association.getTargetEnd() : association.getSourceEnd(), join);
		});
	}

	private ImmutableList<StoredReference> getInheritedReferences(StoredColumn column)
	{
		return this.findProperty(column)
			.flatMap((property) ->
				this.classesByTable
					.get(column.getTable())
					.getSuperClass()
					.map(this.storedClasses::get)
					.map((superClass) -> superClass.columnsByProperty().get(property))
			)
			.map(this::getReferences)
			.orElseGet(Lists.immutable::empty);
	}

	private TableDefinition buildTable(StoredTable table)
	{
		return new TableDefinition(
			table.getName(),
			table.getPackageName(),
			table.isSystemTemporal(),
			table.isExternal(),
			table
				.getColumns()
				.toSortedList(ColumnOrder.comparator(this))
				.toImmutable()
				.collect((column) ->
					new ColumnDefinition(
						column.getName(),
						(DataTypeGetter) column.getType().getTypeGetter(),
						column.isOptional(),
						column.isKey(),
						column.isTemporalTo(),
						column.getMaxLength()
					)
				)
		);
	}

	private static JoinDefinition buildJoin(StoredJoin join)
	{
		return new JoinDefinition(
			join.source().getName(),
			join.target().getName(),
			join.columnPairs().collect((pair) -> Tuples.pair(pair.getOne().getName(), pair.getTwo().getName())),
			join.isReferenceHeldBySource()
		);
	}

	@Nonnull
	public static String toStorageName(@Nonnull String name)
	{
		CaseFormat caseFormat = Character.isUpperCase(name.charAt(0)) ? CaseFormat.UPPER_CAMEL : CaseFormat.LOWER_CAMEL;
		return caseFormat.to(CaseFormat.UPPER_UNDERSCORE, name);
	}

	private static boolean isDefault(AntlrDataTypeProperty<?> property, String columnName)
	{
		return columnName.equals(StorageResolver.toStorageName(property.getName()));
	}

	private record StoredClass(
		@Nonnull AntlrClass klass,
		@Nonnull StoredTable table,
		@Nonnull Optional<AntlrClassMap> classMap,
		@Nonnull MutableOrderedMap<AntlrDataTypeProperty<?>, StoredColumn> columnsByProperty,
		@Nonnull MutableList<StoredJoin> superClassJoins
	)
	{
		ClassMappingDefinition build()
		{
			return new ClassMappingDefinition(
				this.klass.getElementBuilder(),
				this.table.getName(),
				this.columnsByProperty
					.keyValuesView()
					.collect((pair) ->
						new PropertyMappingDefinition(pair.getOne().getElementBuilder(), pair.getTwo().getName())
					)
					.toImmutableList(),
				this.superClassJoins.getFirstOptional().map(StorageResolver::buildJoin)
			);
		}
	}
}
