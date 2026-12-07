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

package cool.klass.data.store.reladomo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import com.gs.fw.common.mithra.MithraDatedTransactionalObject;
import com.gs.fw.common.mithra.MithraList;
import com.gs.fw.common.mithra.MithraManagerProvider;
import com.gs.fw.common.mithra.MithraObject;
import com.gs.fw.common.mithra.MithraTransaction;
import com.gs.fw.common.mithra.MithraTransactionalObject;
import com.gs.fw.common.mithra.attribute.AsOfAttribute;
import com.gs.fw.common.mithra.attribute.Attribute;
import com.gs.fw.common.mithra.attribute.TimestampAttribute;
import com.gs.fw.common.mithra.finder.AbstractRelatedFinder;
import com.gs.fw.common.mithra.finder.Operation;
import com.gs.fw.common.mithra.finder.RelatedFinder;
import com.gs.fw.finder.TransactionalDomainList;
import cool.klass.data.store.DataStore;
import cool.klass.data.store.Transaction;
import cool.klass.data.store.TransactionalCommand;
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.Enumeration;
import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.MappingColumn;
import cool.klass.model.meta.domain.api.MappingTable;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.EnumerationProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import cool.klass.model.meta.domain.api.property.Property;
import cool.klass.model.meta.domain.api.property.ReferenceProperty;
import cool.klass.model.meta.domain.api.visitor.AssertObjectMatchesDataTypePropertyVisitor;
import cool.klass.reladomo.utc.infinity.timestamp.UtcInfinityTimestamp;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.map.ConcurrentMutableMap;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.impl.map.mutable.ConcurrentHashMap;
import org.eclipse.collections.impl.tuple.Tuples;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

// TODO: Refactor this whole thing to use generated getters/setters instead of Reladomo Attribute
public class ReladomoDataStore
	implements DataStore
{
	private static final Marker MARKER = MarkerFactory.getMarker("reladomo transaction stats");
	private static final Logger LOGGER = LoggerFactory.getLogger(ReladomoDataStore.class);

	private static final Converter<String, String> LOWER_TO_UPPER_CAMEL = CaseFormat.LOWER_CAMEL.converterTo(
		CaseFormat.UPPER_CAMEL
	);

	private static final Converter<String, String> UPPER_TO_LOWER_CAMEL = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.LOWER_CAMEL
	);

	private final Supplier<UUID> uuidSupplier;
	private final int retryCount;

	// The data store is a shared singleton, so these caches are read and written by concurrent request threads.
	private final ConcurrentMutableMap<String, AbstractRelatedFinder> memoizedRelatedFinders =
		ConcurrentHashMap.newMap();
	private final ConcurrentMutableMap<Pair<Class<?>, PrimitiveProperty>, Method> memoizedGenerateAndSetIdMethods =
		ConcurrentHashMap.newMap();
	private final ConcurrentMutableMap<Property, Method> memoizedGetters = ConcurrentHashMap.newMap();

	public ReladomoDataStore(@Nonnull Supplier<UUID> uuidSupplier, int retryCount)
	{
		this.uuidSupplier = Objects.requireNonNull(uuidSupplier);
		this.retryCount = retryCount;
	}

	@Override
	public <Result> Result runInTransaction(@Nonnull TransactionalCommand<Result> transactionalCommand)
	{
		return MithraManagerProvider.getMithraManager().executeTransactionalCommand((transaction) ->
		{
			try
			{
				Transaction transactionAdapter = new TransactionAdapter(transaction);
				return transactionalCommand.run(transactionAdapter);
			}
			finally
			{
				ReladomoDataStore.logTransactionalStats(transaction);
			}
		}, this.retryCount);
	}

	@Override
	public void runInTransaction(@Nonnull Runnable runnable)
	{
		MithraManagerProvider.getMithraManager().executeTransactionalCommand((tx) ->
		{
			runnable.run();
			return null;
		}, this.retryCount);
	}

	@Override
	public List<Object> findAll(Klass klass)
	{
		RelatedFinder finder = this.getRelatedFinder(klass);
		return finder.findMany(finder.all());
	}

	private static void logTransactionalStats(MithraTransaction reladomoTransaction)
	{
		if (MithraManagerProvider.getMithraManager().getCurrentTransaction() != reladomoTransaction)
		{
			throw new AssertionError();
		}

		MDC.put(
			"total database retrievals",
			String.valueOf(MithraManagerProvider.getMithraManager().getDatabaseRetrieveCount())
		);
		MDC.put("database retrievals", String.valueOf(reladomoTransaction.getDatabaseRetrieveCount()));

		LOGGER.debug(
			MARKER,
			"total database retrievals: {} database retrievals: {}",
			MithraManagerProvider.getMithraManager().getDatabaseRetrieveCount(),
			reladomoTransaction.getDatabaseRetrieveCount()
		);

		MDC.remove("total database retrievals");
		MDC.remove("database retrievals");
	}

	@Override
	public Object findByKey(@Nonnull Klass klass, @Nonnull MapIterable<DataTypeProperty, Object> keys)
	{
		Operation operation = this.getFindByKeyOperation(klass, keys);
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		return finder.findOne(operation);
	}

	@Override
	public List<Object> findByKeyReturningList(Klass klass, MapIterable<DataTypeProperty, Object> keys)
	{
		Operation operation = this.getFindByKeyOperation(klass, keys);
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		return (List<Object>) finder.findMany(operation);
	}

	@Nonnull
	private Operation getFindByKeyOperation(@Nonnull Klass klass, @Nonnull MapIterable<DataTypeProperty, Object> keys)
	{
		keys.forEachKeyValue((keyProperty, keyValue) ->
		{
			if (keyProperty.getOwningClassifier() != klass)
			{
				String message =
					"Expected key property '%s' to be owned by the given class: '%s' but got '%s'.".formatted(
						keyProperty,
						klass,
						keyProperty.getOwningClassifier()
					);
				throw new AssertionError(message);
			}
		});
		ImmutableList<DataTypeProperty> keyProperties = klass.getKeyProperties();
		if (keyProperties.size() != keys.size())
		{
			String error = String.format(
				"Expected keys for properties %s but got the wrong number of keys %s",
				keyProperties,
				keys
			);
			throw new IllegalArgumentException(error);
		}

		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		ImmutableList<Operation> operations = keyProperties.collect((keyProperty) ->
		{
			Object key = keys.get(keyProperty);
			if (!keys.containsKey(keyProperty))
			{
				String detailMessage = "Expected key for property: " + keyProperty;
				throw new AssertionError(detailMessage);
			}
			if (key == null)
			{
				String detailMessage = "Expected non-null key for property: " + keyProperty;
				throw new AssertionError(detailMessage);
			}
			return this.getOperation(finder, keyProperty, key);
		});

		Operation operation = operations.reduce(Operation::and).get();
		return operation;
	}

	private Operation getOperation(@Nonnull RelatedFinder<?> finder, @Nonnull DataTypeProperty keyProperty, Object key)
	{
		this.assertObjectMatchesType(keyProperty, key);

		Attribute attribute = finder.getAttributeByName(keyProperty.getName());
		var visitor = new OperationVisitor(attribute, key);
		keyProperty.visit(visitor);
		return visitor.getResult();
	}

	private void assertObjectMatchesType(DataTypeProperty property, Object object)
	{
		property.visit(new AssertObjectMatchesDataTypePropertyVisitor(object));
	}

	@Nonnull
	@Override
	public Object instantiate(@Nonnull Klass klass, @Nonnull MapIterable<DataTypeProperty, Object> keys)
	{
		keys.each(Objects::requireNonNull);

		Object newInstance = this.instantiateNewInstance(klass);
		this.setKeys(klass, newInstance, keys);
		return newInstance;
	}

	@Nonnull
	private Object instantiateNewInstance(@Nonnull Klass klass)
	{
		try
		{
			Class<?> aClass = Class.forName(klass.getFullyQualifiedName());
			Class<?>[] parameterTypes = klass.isSystemTemporal() ?
				new Class<?>[]
				{
					Timestamp.class,
				} :
				new Class<?>[] {};
			Constructor<?> constructor = aClass.getConstructor(parameterTypes);
			Object[] constructorArgs = klass.isSystemTemporal() ?
				new Object[]
				{
					UtcInfinityTimestamp.getDefaultInfinity(),
				} :
				new Object[] {};
			return constructor.newInstance(constructorArgs);
		}
		catch (ReflectiveOperationException e)
		{
			throw new RuntimeException(e);
		}
	}

	@Nonnull
	private Object instantiateNewInstance(@Nonnull Klass klass, @Nonnull Instant validTime)
	{
		try
		{
			Class<?> aClass = Class.forName(klass.getFullyQualifiedName());
			Constructor<?> constructor = aClass.getConstructor(Timestamp.class, Timestamp.class);
			Timestamp timestamp = Timestamp.valueOf(LocalDateTime.ofInstant(validTime, ZoneOffset.UTC));
			// TODO: One of these would be infinity, forgot which one
			return constructor.newInstance(timestamp, timestamp);
		}
		catch (ReflectiveOperationException e)
		{
			throw new RuntimeException(e);
		}
	}

	private void setKeys(
		@Nonnull Klass klass,
		@Nonnull Object newInstance,
		@Nonnull MapIterable<DataTypeProperty, Object> keys
	)
	{
		this.generateAndSetId(newInstance, klass);

		ImmutableList<DataTypeProperty> keyProperties = klass
			.getKeyProperties()
			.reject(DataTypeProperty::isID)
			.reject(DataTypeProperty::isAudit);
		if (keyProperties.size() != keys.size())
		{
			String error = String.format(
				"Expected one key for each key property in %s but got %s",
				keyProperties,
				keys
			);
			throw new IllegalArgumentException(error);
		}
		for (DataTypeProperty keyProperty : keyProperties)
		{
			Object key = keys.get(keyProperty);
			Objects.requireNonNull(key, () -> "Expected non-null key for property: " + keyProperty);
			this.setDataTypeProperty(newInstance, keyProperty, key);
		}
	}

	private void generateAndSetId(@Nonnull Object persistentInstance, @Nonnull Klass klass)
	{
		ImmutableList<DataTypeProperty> idProperties = klass.getDataTypeProperties().select(DataTypeProperty::isID);
		if (idProperties.isEmpty())
		{
			return;
		}

		var idProperty = (PrimitiveProperty) idProperties.getOnly();

		if (idProperty.getType().isNumeric())
		{
			try
			{
				Method generateAndSetIdMethod = this.getGenerateAndSetIdMethod(
					persistentInstance.getClass(),
					idProperty
				);
				generateAndSetIdMethod.invoke(persistentInstance);
			}
			catch (ReflectiveOperationException e)
			{
				throw new RuntimeException(e);
			}
		}
		else if (idProperty.getType() == PrimitiveType.STRING)
		{
			Objects.requireNonNull(this.uuidSupplier);
			UUID uuid = this.uuidSupplier.get();
			String uuidString = uuid.toString();
			this.setDataTypeProperty(persistentInstance, idProperty, uuidString);
		}
		else
		{
			throw new AssertionError(idProperty);
		}
	}

	@Nonnull
	private Method getGenerateAndSetIdMethod(Class<?> klass, PrimitiveProperty idProperty)
		throws NoSuchMethodException
	{
		Pair<Class<?>, PrimitiveProperty> key = Tuples.pair(klass, idProperty);
		if (this.memoizedGenerateAndSetIdMethods.containsKey(key))
		{
			return this.memoizedGenerateAndSetIdMethods.get(key);
		}
		String methodName = "generateAndSet" + LOWER_TO_UPPER_CAMEL.convert(idProperty.getName());
		Method generateAndSetIdMethod = klass.getMethod(methodName);
		this.memoizedGenerateAndSetIdMethods.put(key, generateAndSetIdMethod);
		return generateAndSetIdMethod;
	}

	@Nullable
	@Override
	public Object getDataTypeProperty(@Nonnull Object persistentInstance, @Nonnull DataTypeProperty dataTypeProperty)
	{
		Objects.requireNonNull(persistentInstance);

		if (!(persistentInstance instanceof MithraObject))
		{
			String detailMessage = "Expected MithraObject but got " + persistentInstance.getClass().getCanonicalName();
			throw new AssertionError(detailMessage);
		}

		// TODO: Code generate accessors to avoid reflection
		if (dataTypeProperty.isDerived())
		{
			return this.getPropertyReflectively(persistentInstance, dataTypeProperty);
		}

		Classifier owningClassifier = dataTypeProperty.getOwningClassifier();
		if (
			owningClassifier instanceof Klass &&
			!Objects.equals(owningClassifier.getName(), persistentInstance.getClass().getSimpleName())
		)
		{
			String detailMessage = "Expected %s but got %s".formatted(
				owningClassifier.getName(),
				persistentInstance.getClass().getSimpleName()
			);
			throw new AssertionError(detailMessage);
		}

		RelatedFinder<?> finder = this.getRelatedFinder((MithraObject) persistentInstance);
		String attributeName = dataTypeProperty.getName();
		Attribute attribute = finder.getAttributeByName(attributeName);
		if (attribute == null)
		{
			String detailMessage =
				"Domain model and generated code are out of sync. Try rerunning a full clean build. Could not find attribute: " +
				attributeName;
			throw new AssertionError(detailMessage);
		}

		if (attribute.isAttributeNull(persistentInstance))
		{
			if (dataTypeProperty.isOptional())
			{
				return null;
			}

			String message = String.format("Found null for required property: '%s'", dataTypeProperty);
			throw new IllegalStateException(message);
		}

		return ReladomoDataStore.convertAttributeValue(
			dataTypeProperty,
			attribute,
			attribute.valueOf(persistentInstance)
		);
	}

	@Nullable
	private static Object convertAttributeValue(
		@Nonnull DataTypeProperty dataTypeProperty,
		@Nonnull Attribute attribute,
		@Nonnull Object result
	)
	{
		if (dataTypeProperty.getType() == PrimitiveType.LOCAL_DATE)
		{
			return ((Date) result).toLocalDate();
		}

		if (dataTypeProperty.getType() == PrimitiveType.INSTANT)
		{
			return ((Timestamp) result).toInstant();
		}

		if (dataTypeProperty.isTemporalRange())
		{
			Timestamp infinity = ((AsOfAttribute<?>) attribute).getInfinityDate();
			if (infinity.equals(result))
			{
				return null;
			}
			// TODO: Consider handling here the case where validTo == systemTo + 1 day, but really means infinity
			// TODO: Alternately, just enable future dated rows to turn off this optimization
			return ((Timestamp) result).toInstant();
		}

		if (dataTypeProperty.isTemporalInstant())
		{
			Timestamp infinity = ((TimestampAttribute<?>) attribute).getAsOfAttributeInfinity();
			if (infinity.equals(result))
			{
				return null;
			}
			// TODO: Consider handling here the case where validTo == systemTo + 1 day, but really means infinity
			// TODO: Alternately, just enable future dated rows to turn off this optimization
			return ((Timestamp) result).toInstant();
		}

		if (dataTypeProperty instanceof EnumerationProperty enumerationProperty)
		{
			var prettyName = (String) result;
			Enumeration enumeration = enumerationProperty.getType();

			Optional<EnumerationLiteral> enumerationLiteral = enumeration
				.getEnumerationLiterals()
				.detectOptional((each) -> each.getPrettyName().equals(prettyName));

			return enumerationLiteral.orElseThrow(() ->
				new AssertionError("No enumeration literal found for " + prettyName + " in " + enumeration.getName())
			);
		}

		return result;
	}

	@Nullable
	private Object getDataTypePropertyLenient(
		@Nonnull Object persistentInstance,
		@Nonnull DataTypeProperty dataTypeProperty
	)
	{
		if (dataTypeProperty.isDerived())
		{
			return this.getPropertyReflectively(persistentInstance, dataTypeProperty);
		}

		RelatedFinder<?> finder = this.getRelatedFinder((MithraObject) persistentInstance);
		Attribute attribute = finder.getAttributeByName(dataTypeProperty.getName());
		if (attribute == null)
		{
			String detailMessage =
				"Domain model and generated code are out of sync. Try rerunning a full clean build. Could not find: " +
				dataTypeProperty;
			throw new AssertionError(detailMessage);
		}

		if (attribute.isAttributeNull(persistentInstance))
		{
			return null;
		}

		return ReladomoDataStore.convertAttributeValue(
			dataTypeProperty,
			attribute,
			attribute.valueOf(persistentInstance)
		);
	}

	private Object getPropertyReflectively(@Nonnull Object persistentInstance, @Nonnull Property property)
	{
		try
		{
			Method method = this.getMethod(property);
			return method.invoke(persistentInstance);
		}
		catch (ReflectiveOperationException e)
		{
			throw new RuntimeException(e);
		}
	}

	@Nonnull
	private Method getMethod(@Nonnull Property property)
		throws ClassNotFoundException, NoSuchMethodException
	{
		if (this.memoizedGetters.containsKey(property))
		{
			return this.memoizedGetters.get(property);
		}
		Classifier owningClassifier = property.getOwningClassifier();
		String fullyQualifiedName = owningClassifier.getFullyQualifiedName();
		Class<?> aClass = Class.forName(fullyQualifiedName);
		String methodName = this.getMethodName(property);
		Method method = aClass.getMethod(methodName);
		this.memoizedGetters.put(property, method);
		return method;
	}

	@Nonnull
	private String getMethodName(Property property)
	{
		String prefix = property.getType() == PrimitiveType.BOOLEAN ? "is" : "get";
		String suffix = LOWER_TO_UPPER_CAMEL.convert(property.getName());
		return prefix + suffix;
	}

	@Override
	public boolean setDataTypeProperty(
		@Nonnull Object persistentInstance,
		@Nonnull DataTypeProperty dataTypeProperty,
		@Nullable Object newValue
	)
	{
		if (dataTypeProperty.isDerived())
		{
			String detailMessage = "May not set derived property: " + dataTypeProperty;
			throw new AssertionError(detailMessage);
		}

		Object oldValue = this.getDataTypePropertyLenient(persistentInstance, dataTypeProperty);
		if (Objects.equals(oldValue, newValue))
		{
			return false;
		}

		RelatedFinder<?> finder = this.getRelatedFinder((MithraObject) persistentInstance);
		Attribute attribute = finder.getAttributeByName(dataTypeProperty.getName());

		if (newValue == null)
		{
			if (dataTypeProperty.isRequired())
			{
				String message = String.format(
					"May not set required property to null: '%s.%s'",
					dataTypeProperty.getOwningClassifier().getName(),
					dataTypeProperty
				);
				throw new IllegalStateException(message);
			}
			attribute.setValueNull(persistentInstance);
		}
		else
		{
			ReladomoDataStore.setAttributeValue(persistentInstance, attribute, dataTypeProperty, newValue);
		}

		return true;
	}

	private static void setAttributeValue(
		@Nonnull Object persistentInstance,
		@Nonnull Attribute attribute,
		@Nonnull DataTypeProperty dataTypeProperty,
		@Nonnull Object newValue
	)
	{
		if (dataTypeProperty instanceof EnumerationProperty)
		{
			attribute.setValue(persistentInstance, ((EnumerationLiteral) newValue).getPrettyName());
		}
		else if (dataTypeProperty.getType() == PrimitiveType.LOCAL_DATE)
		{
			Timestamp timestamp = Timestamp.valueOf(((LocalDate) newValue).atStartOfDay());
			attribute.setValue(persistentInstance, timestamp);
		}
		else if (dataTypeProperty.getType() == PrimitiveType.INSTANT)
		{
			Timestamp timestamp = Timestamp.from((Instant) newValue);
			attribute.setValue(persistentInstance, timestamp);
		}
		else
		{
			attribute.setValue(persistentInstance, newValue);
		}
	}

	@Override
	public Object getToOne(Object persistentSourceInstance, @Nonnull ReferenceProperty referenceProperty)
	{
		if (!referenceProperty.getMultiplicity().isToOne())
		{
			String detailMessage = "Expected to-one property but got " + referenceProperty;
			throw new AssertionError(detailMessage);
		}

		Object result = this.get(persistentSourceInstance, referenceProperty);
		if (result instanceof List<?> list)
		{
			String detailMessage = "Expected single object but got " + list.size();
			throw new AssertionError(detailMessage);
		}
		return result;
	}

	public Object get(Object persistentSourceInstance, @Nonnull ReferenceProperty referenceProperty)
	{
		RelatedFinder<?> finder = this.getRelatedFinder(referenceProperty.getOwningClassifier());
		String referencePropertyName = referenceProperty.getName();
		var relationshipFinder = (AbstractRelatedFinder) finder.getRelationshipFinderByName(referencePropertyName);

		if (relationshipFinder == null)
		{
			String detailMessage =
				"Domain model and generated code are out of sync. Try rerunning a full clean build. Could not find relationship for property " +
				referenceProperty;
			throw new AssertionError(detailMessage);
		}

		return relationshipFinder.valueOf(persistentSourceInstance);
	}

	@Nonnull
	@Override
	public List<Object> getToMany(Object persistentSourceInstance, @Nonnull ReferenceProperty referenceProperty)
	{
		if (!referenceProperty.getMultiplicity().isToMany())
		{
			String detailMessage = "Expected to-many property but got " + referenceProperty;
			throw new AssertionError(detailMessage);
		}

		Object result = this.get(persistentSourceInstance, referenceProperty);
		if (!(result instanceof List))
		{
			String detailMessage = "Expected list but got " + result.getClass().getCanonicalName();
			throw new AssertionError(detailMessage);
		}

		return (List<Object>) result;
	}

	@Override
	public boolean setToOne(
		@Nonnull Object persistentSourceInstance,
		@Nonnull AssociationEnd associationEnd,
		@Nullable Object persistentTargetInstance
	)
	{
		var mutationOccurred = false;

		// A Reladomo bug prevents just calling a method like setQuestion here. Instead we have to call foreign key setters like setQuestionId

		ImmutableList<DataTypeProperty> targetDataTypeProperties = associationEnd
			.getOwningClassifier()
			.getDataTypeProperties();
		for (DataTypeProperty targetDataTypeProperty : targetDataTypeProperties)
		{
			OrderedMap<AssociationEnd, DataTypeProperty> keysMatchingThisForeignKey =
				targetDataTypeProperty.getKeysMatchingThisForeignKey();

			DataTypeProperty keyInRelatedObject = keysMatchingThisForeignKey.getIfAbsentValue(associationEnd, null);
			if (keyInRelatedObject == null)
			{
				continue;
			}

			DataTypeProperty foreignKey = targetDataTypeProperty;

			// A null target clears the foreign key, which setDataTypeProperty rejects for required properties.
			Object keyValue =
				persistentTargetInstance == null ?
					null :
					this.getDataTypeProperty(persistentTargetInstance, keyInRelatedObject);

			mutationOccurred |= this.setDataTypeProperty(persistentSourceInstance, foreignKey, keyValue);
		}

		// The foreign key may instead live on the target side, like an owned child's non-key ownerId.
		AssociationEnd oppositeAssociationEnd = associationEnd.getOpposite();
		ImmutableList<DataTypeProperty> targetForeignKeys = associationEnd
			.getType()
			.getDataTypeProperties()
			.selectWith(DataTypeProperty::isForeignKeyThrough, oppositeAssociationEnd);
		if (targetForeignKeys.isEmpty())
		{
			return mutationOccurred;
		}

		// Read the old target before writing the new one, so a one-to-one never resolves to two targets.
		Object oldPersistentTargetInstance = this.getToOne(persistentSourceInstance, associationEnd);
		if (oldPersistentTargetInstance != null && oldPersistentTargetInstance != persistentTargetInstance)
		{
			// Detach the old target. A required foreign key makes setDataTypeProperty reject the orphan.
			for (DataTypeProperty foreignKey : targetForeignKeys)
			{
				mutationOccurred |= this.setDataTypeProperty(oldPersistentTargetInstance, foreignKey, null);
			}
		}

		if (persistentTargetInstance == null)
		{
			return mutationOccurred;
		}

		for (DataTypeProperty foreignKey : targetForeignKeys)
		{
			DataTypeProperty keyInSourceObject = foreignKey.getKeysMatchingThisForeignKey().get(oppositeAssociationEnd);
			Object keyValue = this.getDataTypeProperty(persistentSourceInstance, keyInSourceObject);
			mutationOccurred |= this.setDataTypeProperty(persistentTargetInstance, foreignKey, keyValue);
		}

		return mutationOccurred;
	}

	@Override
	public void link(
		@Nonnull Object persistentSourceInstance,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentTargetInstance
	)
	{
		MappingTable mappingTable = associationEnd.getOwningAssociation().getMappingTable().orElseThrow();
		Object link = ReladomoDataStore.instantiateNewMappingLink(mappingTable);
		AbstractRelatedFinder mappingFinder = this.getRelatedFinder(mappingTable.getFullyQualifiedName());

		ImmutableList<MappingColumn> sourceColumns = mappingTable
			.getForeignKey(associationEnd.getOpposite())
			.getColumns();
		ImmutableList<MappingColumn> targetColumns = mappingTable.getForeignKey(associationEnd).getColumns();
		this.setMappingColumns(link, mappingFinder, sourceColumns, persistentSourceInstance);
		this.setMappingColumns(link, mappingFinder, targetColumns, persistentTargetInstance);

		// Reladomo batches inserts by class and does not know that a link depends on the rows it references, so write those rows first.
		MithraManagerProvider.getMithraManager().getCurrentTransaction().executeBufferedOperations();
		this.insert(link);
	}

	@Override
	public void unlink(
		@Nonnull Object persistentSourceInstance,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentTargetInstance
	)
	{
		MappingTable mappingTable = associationEnd.getOwningAssociation().getMappingTable().orElseThrow();
		AbstractRelatedFinder mappingFinder = this.getRelatedFinder(mappingTable.getFullyQualifiedName());

		ImmutableList<Operation> operations = Lists.immutable
			.withAll(this.getLinkOperations(mappingFinder, associationEnd.getOpposite(), persistentSourceInstance))
			.newWithAll(this.getLinkOperations(mappingFinder, associationEnd, persistentTargetInstance));
		Operation operation = operations.reduce(Operation::and).orElseThrow();

		Object link = Objects.requireNonNull(
			mappingFinder.findOne(operation),
			() -> "Expected a link in " + mappingTable.getName() + " matching " + operation
		);
		this.deleteOrTerminate(link);
	}

	@Override
	public void unlinkAll(@Nonnull Object persistentInstance, @Nonnull AssociationEnd associationEnd)
	{
		MappingTable mappingTable = associationEnd.getOwningAssociation().getMappingTable().orElseThrow();
		AbstractRelatedFinder mappingFinder = this.getRelatedFinder(mappingTable.getFullyQualifiedName());

		Operation operation = this.getLinkOperations(mappingFinder, associationEnd.getOpposite(), persistentInstance)
			.reduce(Operation::and)
			.orElseThrow();

		MithraList<?> links = mappingFinder.findMany(operation);
		for (Object link : links)
		{
			this.deleteOrTerminate(link);
		}

		// Reladomo batches deletes by class and does not know that the instance's own delete depends on these, so write them first.
		MithraManagerProvider.getMithraManager().getCurrentTransaction().executeBufferedOperations();
	}

	/**
	 * Matches the mapping columns that reference {@code associationEnd.getType()} against the keys of the instance.
	 */
	@Nonnull
	private ImmutableList<Operation> getLinkOperations(
		@Nonnull AbstractRelatedFinder mappingFinder,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentInstance
	)
	{
		MappingTable mappingTable = associationEnd.getOwningAssociation().getMappingTable().orElseThrow();
		ImmutableList<MappingColumn> columns = mappingTable.getForeignKey(associationEnd).getColumns();
		return this.getMappingColumnOperations(mappingFinder, columns, persistentInstance);
	}

	@Nonnull
	private ImmutableList<Operation> getMappingColumnOperations(
		@Nonnull RelatedFinder<?> mappingFinder,
		@Nonnull ImmutableList<MappingColumn> columns,
		@Nonnull Object persistentInstance
	)
	{
		return columns.collect((column) ->
		{
			DataTypeProperty keyProperty = column.getKeyProperty();
			Object keyValue = Objects.requireNonNull(
				this.getDataTypeProperty(persistentInstance, keyProperty),
				() -> "Expected non-null key for property: " + keyProperty
			);
			Attribute attribute = mappingFinder.getAttributeByName(column.getName());
			var visitor = new OperationVisitor(attribute, keyValue);
			keyProperty.visit(visitor);
			return visitor.getResult();
		});
	}

	@Nonnull
	private static Object instantiateNewMappingLink(@Nonnull MappingTable mappingTable)
	{
		try
		{
			Class<?> aClass = Class.forName(mappingTable.getFullyQualifiedName());
			if (mappingTable.isSystemTemporal())
			{
				Constructor<?> constructor = aClass.getConstructor(Timestamp.class);
				return constructor.newInstance(UtcInfinityTimestamp.getDefaultInfinity());
			}
			return aClass.getConstructor().newInstance();
		}
		catch (ReflectiveOperationException e)
		{
			throw new RuntimeException(e);
		}
	}

	private void setMappingColumns(
		@Nonnull Object link,
		@Nonnull RelatedFinder<?> mappingFinder,
		@Nonnull ImmutableList<MappingColumn> columns,
		@Nonnull Object persistentInstance
	)
	{
		for (MappingColumn column : columns)
		{
			DataTypeProperty keyProperty = column.getKeyProperty();
			Object keyValue = Objects.requireNonNull(
				this.getDataTypeProperty(persistentInstance, keyProperty),
				() -> "Expected non-null key for property: " + keyProperty
			);
			Attribute attribute = mappingFinder.getAttributeByName(column.getName());
			ReladomoDataStore.setAttributeValue(link, attribute, keyProperty, keyValue);
		}
	}

	@Override
	public void insert(Object persistentInstance)
	{
		if (!(persistentInstance instanceof MithraTransactionalObject))
		{
			String detailMessage =
				"Expected MithraTransactionalObject but got " + persistentInstance.getClass().getCanonicalName();
			throw new AssertionError(detailMessage);
		}

		((MithraTransactionalObject) persistentInstance).insert();
	}

	@Override
	public void deleteOrTerminate(@Nonnull Object persistentInstance)
	{
		if (persistentInstance instanceof MithraDatedTransactionalObject transactionalObject)
		{
			transactionalObject.terminate();
		}
		else if (persistentInstance instanceof MithraTransactionalObject transactionalObject)
		{
			transactionalObject.cascadeDelete();
		}
		else
		{
			String detailMessage =
				"Unexpected persistent instance type: " + persistentInstance.getClass().getCanonicalName();
			throw new AssertionError(detailMessage);
		}
	}

	@Override
	public void purgeAll(@Nonnull Klass klass)
	{
		if (klass.isAbstract())
		{
			return;
		}

		RelatedFinder<?> relatedFinder = this.getRelatedFinder(klass);
		if (klass.isSystemTemporal())
		{
			this.purgeAll(relatedFinder);
		}
		else
		{
			this.deleteAll(relatedFinder);
		}
	}

	private void purgeAll(RelatedFinder<?> relatedFinder)
	{
		throw new UnsupportedOperationException(this.getClass().getSimpleName() + ".purgeAll() not implemented yet");
	}

	private void deleteAll(@Nonnull RelatedFinder<?> finder)
	{
		Operation operation = finder.all();
		MithraList<?> mithraList = finder.findMany(operation);
		var transactionalDomainList = (TransactionalDomainList<?>) mithraList;
		transactionalDomainList.deleteAll();
	}

	@Override
	public boolean isInstanceOf(@Nonnull Object persistentInstance, @Nonnull Classifier classifier)
	{
		try
		{
			Class<?> persistentInstanceClass = persistentInstance.getClass();
			Class<?> domainModelClass = Class.forName(classifier.getPackageName() + "." + classifier.getName());
			return domainModelClass.isAssignableFrom(persistentInstanceClass);
		}
		catch (ClassNotFoundException e)
		{
			throw new RuntimeException(e);
		}
	}

	@Override
	public Klass getMostSpecificSubclass(Object persistentInstance, Klass klass)
	{
		if (!(persistentInstance instanceof MithraObject))
		{
			String detailMessage = "Expected MithraObject but got " + persistentInstance.getClass().getCanonicalName();
			throw new AssertionError(detailMessage);
		}

		ImmutableList<Pair<Klass, MithraObject>> potentialSubClasses = klass
			.getSubClasses()
			.collect((subClass) ->
				Tuples.pair(
					subClass,
					this.getSubClassPersistentInstance(klass, subClass, (MithraObject) persistentInstance)
				)
			)
			.reject((pair) -> pair.getTwo() == null);

		if (potentialSubClasses.isEmpty())
		{
			return klass;
		}

		if (potentialSubClasses.size() == 1)
		{
			Pair<Klass, MithraObject> onlySubClass = potentialSubClasses.getOnly();
			return this.getMostSpecificSubclass(onlySubClass.getTwo(), onlySubClass.getOne());
		}

		String detailMessage = "Expected one subclass but got " + potentialSubClasses.collect(Pair::getOne);
		throw new AssertionError(detailMessage);
	}

	public MithraObject getSubClassPersistentInstance(Klass klass, Klass subClass, MithraObject persistentInstance)
	{
		RelatedFinder<?> finder = this.getRelatedFinder(klass);

		String relationshipName = UPPER_TO_LOWER_CAMEL.convert(subClass.getName()) + "SubClass";

		var relationshipFinder = (AbstractRelatedFinder) finder.getRelationshipFinderByName(relationshipName);

		if (relationshipFinder == null)
		{
			String detailMessage =
				"Domain model and generated code are out of sync. Try rerunning a full clean build. Could not find relationship for property " +
				relationshipName;
			throw new AssertionError(detailMessage);
		}

		Object result = relationshipFinder.valueOf(persistentInstance);
		return (MithraObject) result;
	}

	@Override
	public Object getSuperClass(Object persistentInstance, Klass klass)
	{
		RelatedFinder<?> finder = this.getRelatedFinder(klass);

		String relationshipName = UPPER_TO_LOWER_CAMEL.convert(klass.getSuperClass().get().getName()) + "SuperClass";

		var relationshipFinder = (AbstractRelatedFinder) finder.getRelationshipFinderByName(relationshipName);

		if (relationshipFinder == null)
		{
			String detailMessage =
				"Domain model and generated code are out of sync. Try rerunning a full clean build. Could not find relationship for property " +
				relationshipName;
			throw new AssertionError(detailMessage);
		}

		Object result = relationshipFinder.valueOf(persistentInstance);
		Objects.requireNonNull(result, () ->
			"Expected result to not be null for superClass: %s, persistentInstance: %s".formatted(
				klass,
				persistentInstance
			)
		);
		return result;
	}

	@Override
	public Object getSubClass(Object persistentInstance, Klass superClass, Klass subClass)
	{
		if (!subClass.isStrictSubTypeOf(superClass))
		{
			throw new AssertionError("Expected " + subClass + " to be a strict subtype of " + superClass);
		}

		RelatedFinder<?> finder = this.getRelatedFinder(superClass);

		String relationshipName = UPPER_TO_LOWER_CAMEL.convert(subClass.getName()) + "SubClass";

		var relationshipFinder = (AbstractRelatedFinder) finder.getRelationshipFinderByName(relationshipName);

		if (relationshipFinder == null)
		{
			String detailMessage =
				"Domain model and generated code are out of sync. Try rerunning a full clean build. Could not find relationship for property " +
				relationshipName;
			throw new AssertionError(detailMessage);
		}

		Object result = relationshipFinder.valueOf(persistentInstance);
		/*
        Objects.requireNonNull(
                result,
                () -> "Expected result to not be null for superClass: %s, subClass: %s, persistentInstance: %s".formatted(
                        superClass,
                        subClass,
                        persistentInstance));
        */
		return result;
	}

	private RelatedFinder<?> getRelatedFinder(@Nonnull MithraObject mithraObject)
	{
		return mithraObject.zGetPortal().getFinder();
	}

	@Nonnull
	public AbstractRelatedFinder getRelatedFinder(@Nonnull Classifier classifier)
	{
		return this.getRelatedFinder(classifier.getFullyQualifiedName());
	}

	@Nonnull
	private AbstractRelatedFinder getRelatedFinder(@Nonnull String fullyQualifiedName)
	{
		if (this.memoizedRelatedFinders.containsKey(fullyQualifiedName))
		{
			return this.memoizedRelatedFinders.get(fullyQualifiedName);
		}

		try
		{
			String finderName = fullyQualifiedName + "Finder";
			Class<?> finderClass = Class.forName(finderName);
			Method getFinderMethod = finderClass.getMethod("getFinderInstance");
			var result = (AbstractRelatedFinder) getFinderMethod.invoke(null);
			this.memoizedRelatedFinders.put(fullyQualifiedName, result);
			return result;
		}
		catch (@Nonnull ReflectiveOperationException | IllegalArgumentException | SecurityException e)
		{
			throw new RuntimeException(e);
		}
	}
}
