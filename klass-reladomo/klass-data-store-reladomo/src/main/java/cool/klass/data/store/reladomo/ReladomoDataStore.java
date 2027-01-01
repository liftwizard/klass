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
import com.gs.fw.common.mithra.finder.orderby.OrderBy;
import com.gs.fw.finder.DomainList;
import com.gs.fw.finder.Navigation;
import com.gs.fw.finder.TransactionalDomainList;
import cool.klass.data.store.DataStore;
import cool.klass.data.store.Transaction;
import cool.klass.data.store.TransactionalCommand;
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.Enumeration;
import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.order.OrderByMemberReferencePath;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.EnumerationProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import cool.klass.model.meta.domain.api.property.Property;
import cool.klass.model.meta.domain.api.property.ReferenceProperty;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import cool.klass.model.meta.domain.api.visitor.AssertObjectMatchesDataTypePropertyVisitor;
import cool.klass.reladomo.utc.infinity.timestamp.UtcInfinityTimestamp;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ConcurrentMutableMap;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.OrderedMap;
import org.eclipse.collections.api.tuple.Pair;
import org.eclipse.collections.impl.map.mutable.ConcurrentHashMap;
import org.eclipse.collections.impl.tuple.Tuples;
import org.eclipse.collections.impl.utility.Iterate;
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
	private final ConcurrentMutableMap<Classifier, AbstractRelatedFinder> memoizedRelatedFinders =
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
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		MithraList<?> result = finder.findMany(finder.all());
		result.setOrderBy(this.getKeyOrderBy(klass));
		return (List<Object>) result;
	}

	/**
	 * Returns the order of the key properties of the given class, ascending, in the order the class declares them.
	 * A list with no other order takes this one, because Reladomo otherwise returns rows in the order its cache holds them, which depends on the reads that ran earlier.
	 */
	@Nonnull
	public OrderBy getKeyOrderBy(@Nonnull Klass klass)
	{
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		return klass
			.getKeyProperties()
			.collectWith(ReladomoDataStore::getAscendingOrderBy, finder)
			.reduce(OrderBy::and)
			.orElseThrow(() -> new AssertionError("Expected at least one key property in class: " + klass));
	}

	private static OrderBy getAscendingOrderBy(DataTypeProperty keyProperty, RelatedFinder<?> finder)
	{
		return finder.getAttributeByName(keyProperty.getName()).ascendingOrderBy();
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
		ImmutableList<DataTypeProperty> keyProperties = klass.getKeyProperties();
		keys.forEachKey((keyProperty) ->
		{
			// A subclass inherits its key properties, so the owner of a key property can be a superclass
			if (!keyProperties.contains(keyProperty))
			{
				String message =
					"Expected key property '%s' to be a key of the given class: '%s' but it is owned by '%s'.".formatted(
						keyProperty,
						klass,
						keyProperty.getOwningClassifier()
					);
				throw new AssertionError(message);
			}
		});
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

	private void setSuperClass(
		@Nonnull Object persistentInstance,
		@Nonnull Klass superClass,
		@Nonnull Object superClassInstance
	)
	{
		String methodName = "set" + superClass.getName() + "SuperClass";
		try
		{
			Method method = persistentInstance.getClass().getMethod(methodName, superClassInstance.getClass());
			method.invoke(persistentInstance, superClassInstance);
		}
		catch (ReflectiveOperationException e)
		{
			throw new RuntimeException(e);
		}
	}

	@Nonnull
	private Object instantiateWithoutSuperClasses(@Nonnull Klass klass)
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

	/**
	 * Instantiates the class and each of its superclasses, and links them in memory.
	 * Each class in the hierarchy is stored as its own Reladomo object, which holds the keys and the properties that the class declares.
	 */
	@Nonnull
	private Object instantiateNewInstance(@Nonnull Klass klass)
	{
		Object newInstance = this.instantiateWithoutSuperClasses(klass);
		klass
			.getSuperClass()
			.ifPresent((superClass) ->
				this.setSuperClass(newInstance, superClass, this.instantiateNewInstance(superClass))
			);
		return newInstance;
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
			this.setDataTypeProperty(newInstance, klass, keyProperty, key);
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
			Klass rootKlass = klass.getSuperClassChainWithThis().getLast();
			Object rootInstance = this.getRootInstance(persistentInstance, klass);
			try
			{
				Method generateAndSetIdMethod = this.getGenerateAndSetIdMethod(rootInstance.getClass(), idProperty);
				generateAndSetIdMethod.invoke(rootInstance);
			}
			catch (ReflectiveOperationException e)
			{
				throw new RuntimeException(e);
			}

			if (rootInstance != persistentInstance)
			{
				Object id = this.getDataTypeProperty(rootInstance, rootKlass, idProperty);
				this.setDataTypeProperty(persistentInstance, klass, idProperty, id);
			}
		}
		else if (idProperty.getType() == PrimitiveType.STRING)
		{
			Objects.requireNonNull(this.uuidSupplier);
			UUID uuid = this.uuidSupplier.get();
			String uuidString = uuid.toString();
			this.setDataTypeProperty(persistentInstance, klass, idProperty, uuidString);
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
	public Object getDataTypeProperty(
		@Nonnull Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull DataTypeProperty dataTypeProperty
	)
	{
		Objects.requireNonNull(persistentInstance);

		if (!(persistentInstance instanceof MithraObject))
		{
			String detailMessage = "Expected MithraObject but got " + persistentInstance.getClass().getCanonicalName();
			throw new AssertionError(detailMessage);
		}

		// TODO: Code generate accessors to avoid reflection
		if (dataTypeProperty.isComputed())
		{
			return this.getPropertyReflectively(persistentInstance, dataTypeProperty);
		}

		// An inherited property is stored on the object of the superclass that has it
		if (!ReladomoDataStore.isStoredWith(klass, dataTypeProperty))
		{
			Klass superClass = klass.getSuperClass().orElseThrow();
			Object superClassInstance = this.getSuperClass(persistentInstance, klass);
			return this.getDataTypeProperty(superClassInstance, superClass, dataTypeProperty);
		}

		RelatedFinder<?> finder = this.getRelatedFinder(klass);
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
		@Nonnull Klass klass,
		@Nonnull DataTypeProperty dataTypeProperty,
		@Nullable Object newValue
	)
	{
		if (dataTypeProperty.isDerived())
		{
			String detailMessage = "May not set derived property: " + dataTypeProperty;
			throw new AssertionError(detailMessage);
		}
		if (dataTypeProperty.isAggregate())
		{
			String detailMessage = "May not set aggregate property: " + dataTypeProperty;
			throw new AssertionError(detailMessage);
		}

		boolean mutationOccurred =
			ReladomoDataStore.isStoredWith(klass, dataTypeProperty) &&
			this.setAttribute(persistentInstance, klass, dataTypeProperty, newValue);

		// A key is also stored with the superclass, and so is any property the superclass has
		boolean superClassMutationOccurred = ReladomoDataStore.getSuperClassWith(klass, dataTypeProperty)
			.map((superClass) ->
				this.setDataTypeProperty(
					this.getSuperClass(persistentInstance, klass),
					superClass,
					dataTypeProperty,
					newValue
				)
			)
			.orElse(false);

		return mutationOccurred || superClassMutationOccurred;
	}

	/**
	 * Returns whether the Reladomo object of the class has the property, rather than the object of a superclass.
	 * A temporal range is not stored, and the object of every class in a hierarchy has it.
	 */
	private static boolean isStoredWith(@Nonnull Klass klass, @Nonnull DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty.isTemporalRange() || klass.getStoredDataTypeProperties().contains(dataTypeProperty);
	}

	/**
	 * Returns the superclass of the class, if the superclass has the property.
	 * The superclass has the property when it is the classifier that declares the property, or a subtype of that classifier.
	 */
	@Nonnull
	private static Optional<Klass> getSuperClassWith(@Nonnull Klass klass, @Nonnull Property property)
	{
		Classifier owningClassifier = property.getOwningClassifier();
		return klass.getSuperClass().filter((superClass) -> superClass.isSubTypeOf(owningClassifier));
	}

	private boolean setAttribute(
		@Nonnull Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull DataTypeProperty dataTypeProperty,
		@Nullable Object newValue
	)
	{
		Attribute attribute = this.getRelatedFinder(klass).getAttributeByName(dataTypeProperty.getName());
		if (attribute == null)
		{
			String detailMessage =
				"Domain model and generated code are out of sync. Try rerunning a full clean build. Could not find: " +
				dataTypeProperty;
			throw new AssertionError(detailMessage);
		}

		Object oldValue = attribute.isAttributeNull(persistentInstance) ?
			null :
			ReladomoDataStore.convertAttributeValue(dataTypeProperty, attribute, attribute.valueOf(persistentInstance));
		if (Objects.equals(oldValue, newValue))
		{
			return false;
		}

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
		else if (dataTypeProperty instanceof EnumerationProperty)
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

		return true;
	}

	@Nonnull
	private Object getRootInstance(@Nonnull Object persistentInstance, @Nonnull Klass klass)
	{
		return klass
			.getSuperClass()
			.map((superClass) -> this.getRootInstance(this.getSuperClass(persistentInstance, klass), superClass))
			.orElse(persistentInstance);
	}

	@Override
	public Object getToOne(
		Object persistentSourceInstance,
		@Nonnull Klass klass,
		@Nonnull ReferenceProperty referenceProperty
	)
	{
		if (!referenceProperty.getMultiplicity().isToOne())
		{
			String detailMessage = "Expected to-one property but got " + referenceProperty;
			throw new AssertionError(detailMessage);
		}

		Object result = this.get(persistentSourceInstance, klass, referenceProperty);
		if (result instanceof List<?> list)
		{
			String detailMessage = "Expected single object but got " + list.size();
			throw new AssertionError(detailMessage);
		}
		return result;
	}

	public Object get(
		@Nonnull Object persistentSourceInstance,
		@Nonnull Klass klass,
		@Nonnull ReferenceProperty referenceProperty
	)
	{
		if (klass.equals(referenceProperty.getOwningClassifier()))
		{
			return this.getRelationship(persistentSourceInstance, klass, referenceProperty);
		}

		Klass superClass = klass
			.getSuperClass()
			.orElseThrow(() ->
				new AssertionError(
					"Expected %s to be declared on %s or one of its superclasses".formatted(referenceProperty, klass)
				)
			);
		Object superClassInstance = this.getSuperClass(persistentSourceInstance, klass);
		return this.get(superClassInstance, superClass, referenceProperty);
	}

	private Object getRelationship(
		@Nonnull Object persistentSourceInstance,
		@Nonnull Klass klass,
		@Nonnull ReferenceProperty referenceProperty
	)
	{
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		var relationshipFinder = (AbstractRelatedFinder) finder.getRelationshipFinderByName(
			referenceProperty.getName()
		);
		if (relationshipFinder == null)
		{
			String detailMessage =
				"Domain model and generated code are out of sync. Try rerunning a full clean build. Could not find relationship for property " +
				referenceProperty;
			throw new AssertionError(detailMessage);
		}

		Object result = relationshipFinder.valueOf(persistentSourceInstance);
		if (result instanceof MithraList<?> mithraList)
		{
			mithraList.setOrderBy(this.getDeclaredThenKeyOrderBy(referenceProperty));
		}
		return result;
	}

	private OrderBy getDeclaredThenKeyOrderBy(@Nonnull ReferenceProperty referenceProperty)
	{
		var klass = (Klass) referenceProperty.getType();
		return referenceProperty
			.getOrderBy()
			.map((orderBy) -> orderBy.getOrderByMemberReferencePaths())
			.orElseGet(Lists.immutable::empty)
			.reject((each) -> each.getThisMemberReferencePath().getProperty().isDerived())
			.collectWith(this::getOrderBy, klass)
			.newWith(this.getKeyOrderBy(klass))
			.reduce(OrderBy::and)
			.orElseThrow();
	}

	private OrderBy getOrderBy(@Nonnull OrderByMemberReferencePath orderByMemberReferencePath, @Nonnull Klass klass)
	{
		ThisMemberReferencePath thisMemberReferencePath = orderByMemberReferencePath.getThisMemberReferencePath();
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		Klass eachKlass = klass;
		for (AssociationEnd associationEnd : thisMemberReferencePath.getAssociationEnds())
		{
			RelatedFinder<?> owningFinder = ReladomoDataStore.getSuperClassFinderWith(
				finder,
				eachKlass,
				associationEnd
			);
			finder = owningFinder.getRelationshipFinderByName(associationEnd.getName());
			eachKlass = associationEnd.getType();
		}
		DataTypeProperty property = thisMemberReferencePath.getProperty();
		RelatedFinder<?> owningFinder = property.isKey() ?
			finder :
			ReladomoDataStore.getSuperClassFinderWith(finder, eachKlass, property);
		Attribute<?, ?> attribute = owningFinder.getAttributeByName(property.getName());
		return switch (orderByMemberReferencePath.getOrderByDirectionDeclaration().getOrderByDirection())
		{
			case ASCENDING -> attribute.ascendingOrderBy();
			case DESCENDING -> attribute.descendingOrderBy();
		};
	}

	private static RelatedFinder<?> getSuperClassFinderWith(RelatedFinder<?> finder, Klass klass, Property property)
	{
		return ReladomoDataStore.getSuperClassWith(klass, property)
			.<RelatedFinder<?>>map((superClass) ->
				ReladomoDataStore.getSuperClassFinderWith(
					finder.getRelationshipFinderByName(
						UPPER_TO_LOWER_CAMEL.convert(superClass.getName()) + "SuperClass"
					),
					superClass,
					property
				)
			)
			.orElse(finder);
	}

	@Nonnull
	@Override
	public List<Object> getToMany(
		Object persistentSourceInstance,
		@Nonnull Klass klass,
		@Nonnull ReferenceProperty referenceProperty
	)
	{
		if (!referenceProperty.getMultiplicity().isToMany())
		{
			String detailMessage = "Expected to-many property but got " + referenceProperty;
			throw new AssertionError(detailMessage);
		}

		Object result = this.get(persistentSourceInstance, klass, referenceProperty);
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
		@Nonnull Klass klass,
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
					this.getDataTypeProperty(persistentTargetInstance, associationEnd.getType(), keyInRelatedObject);

			mutationOccurred |= this.setDataTypeProperty(persistentSourceInstance, klass, foreignKey, keyValue);
		}

		// The foreign key may instead live on the target side, like an owned child's non-key ownerId.
		AssociationEnd oppositeAssociationEnd = associationEnd.getOpposite();
		ImmutableList<DataTypeProperty> targetForeignKeys = associationEnd
			.getType()
			.getDataTypeProperties()
			.select(associationEnd::hasForeignKey);
		if (targetForeignKeys.isEmpty())
		{
			return mutationOccurred;
		}

		// Read the old target before writing the new one, so a one-to-one never resolves to two targets.
		Object oldPersistentTargetInstance = this.getToOne(persistentSourceInstance, klass, associationEnd);
		if (oldPersistentTargetInstance != null && oldPersistentTargetInstance != persistentTargetInstance)
		{
			// Detach the old target. A required foreign key makes setDataTypeProperty reject the orphan.
			for (DataTypeProperty foreignKey : targetForeignKeys)
			{
				mutationOccurred |= this.setDataTypeProperty(
					oldPersistentTargetInstance,
					associationEnd.getType(),
					foreignKey,
					null
				);
			}
		}

		if (persistentTargetInstance == null)
		{
			return mutationOccurred;
		}

		for (DataTypeProperty foreignKey : targetForeignKeys)
		{
			DataTypeProperty keyInSourceObject = foreignKey.getKeysMatchingThisForeignKey().get(oppositeAssociationEnd);
			Object keyValue = this.getDataTypeProperty(persistentSourceInstance, klass, keyInSourceObject);
			mutationOccurred |= this.setDataTypeProperty(
				persistentTargetInstance,
				associationEnd.getType(),
				foreignKey,
				keyValue
			);
		}

		return mutationOccurred;
	}

	@Override
	public void insert(Object persistentInstance, @Nonnull Klass klass)
	{
		if (!(persistentInstance instanceof MithraTransactionalObject))
		{
			String detailMessage =
				"Expected MithraTransactionalObject but got " + persistentInstance.getClass().getCanonicalName();
			throw new AssertionError(detailMessage);
		}

		if (klass.getSuperClass().isEmpty())
		{
			((MithraTransactionalObject) persistentInstance).insert();
			return;
		}

		// The object of a subclass is a dependent of the object of its superclass, so inserting the root inserts the hierarchy
		((MithraTransactionalObject) this.getRootInstance(persistentInstance, klass)).cascadeInsert();
	}

	@Override
	public void deleteOrTerminate(@Nonnull Object persistentInstance, @Nonnull Klass klass)
	{
		MutableList<Object> ownedRootInstances = Lists.mutable.empty();
		this.addOwnedRootInstances(
			this.getRootInstance(persistentInstance, klass),
			klass.getSuperClassChainWithThis().getLast(),
			ownedRootInstances
		);
		ownedRootInstances.each(this::deleteOrTerminateHierarchy);

		if (klass.getSuperClass().isPresent())
		{
			// The object of a subclass is a dependent of the object of its superclass, so the hierarchy goes with the root
			this.deleteOrTerminateHierarchy(this.getRootInstance(persistentInstance, klass));
			return;
		}

		if (persistentInstance instanceof MithraDatedTransactionalObject transactionalObject)
		{
			// Terminating the rows it owns too, as cascadeDelete does for a class that is not system temporal
			transactionalObject.cascadeTerminate();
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

	private void addOwnedRootInstances(
		@Nonnull Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull MutableList<Object> result
	)
	{
		for (AssociationEnd associationEnd : klass.getDeclaredAssociationEnds().select(AssociationEnd::isOwned))
		{
			Klass type = associationEnd.getType();
			List<Object> children = associationEnd.getMultiplicity().isToMany() ?
				this.getToMany(persistentInstance, klass, associationEnd) :
				Lists.mutable.with(this.getToOne(persistentInstance, klass, associationEnd)).select(Objects::nonNull);
			for (Object child : children)
			{
				Object rootInstance = this.getRootInstance(child, type);
				this.addOwnedRootInstances(rootInstance, type.getSuperClassChainWithThis().getLast(), result);
				if (type.getSuperClass().isPresent())
				{
					result.add(rootInstance);
				}
			}
		}

		for (Klass subClass : klass.getSubClasses())
		{
			Object subClassInstance = this.getSubClass(persistentInstance, klass, subClass);
			if (subClassInstance != null)
			{
				this.addOwnedRootInstances(subClassInstance, subClass, result);
			}
		}
	}

	private void deleteOrTerminateHierarchy(@Nonnull Object rootInstance)
	{
		if (rootInstance instanceof MithraDatedTransactionalObject transactionalObject)
		{
			transactionalObject.cascadeTerminate();
		}
		else
		{
			((MithraTransactionalObject) rootInstance).cascadeDelete();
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
	public Klass getMostSpecificSubclass(Object persistentInstance, Klass klass)
	{
		if (!(persistentInstance instanceof MithraObject))
		{
			String detailMessage = "Expected MithraObject but got " + persistentInstance.getClass().getCanonicalName();
			throw new AssertionError(detailMessage);
		}

		var mithraObject = (MithraObject) persistentInstance;
		return klass
			.getSubClasses()
			.asLazy()
			.collect((subClass) -> Tuples.pair(subClass, this.getSubClassFromMemory(klass, subClass, mithraObject)))
			.detectOptional((pair) -> pair.getTwo() != null)
			.map((pair) -> this.getMostSpecificSubclass(pair.getTwo(), pair.getOne()))
			.orElseGet(() -> this.getMostSpecificSubclassByRelationship(mithraObject, klass));
	}

	private Object getSubClassFromMemory(Klass klass, Klass subClass, MithraObject persistentInstance)
	{
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		RelatedFinder<?> subClassFinder = this.getRelatedFinder(subClass);
		Operation operation = subClass
			.getDataTypeProperties()
			.select((property) -> property.isKey() || property.isTemporalRange())
			.collect(DataTypeProperty::getName)
			.injectInto(subClassFinder.all(), (eachOperation, name) ->
				eachOperation.and(
					subClassFinder
						.getAttributeByName(name)
						.nonPrimitiveEq(finder.getAttributeByName(name).valueOf(persistentInstance))
				)
			);
		List<?> inMemory = operation.applyOperationToPartialCache();
		return Iterate.isEmpty(inMemory) ? null : inMemory.getFirst();
	}

	private Klass getMostSpecificSubclassByRelationship(MithraObject persistentInstance, Klass klass)
	{
		ImmutableList<Pair<Klass, MithraObject>> potentialSubClasses = klass
			.getSubClasses()
			.collect((subClass) ->
				Tuples.pair(subClass, this.getSubClassPersistentInstance(klass, subClass, persistentInstance))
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

		Klass directSuperClass = subClass.getSuperClass().orElseThrow();
		if (directSuperClass != superClass)
		{
			Object directSuperClassInstance = this.getSubClass(persistentInstance, superClass, directSuperClass);
			return directSuperClassInstance == null ?
				null :
				this.getSubClass(directSuperClassInstance, directSuperClass, subClass);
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

		return relationshipFinder.valueOf(persistentInstance);
	}

	@Override
	public void deepFetchSubClass(List<Object> persistentInstances, Klass superClass, Klass subClass)
	{
		RelatedFinder<?> finder = this.getRelatedFinder(superClass);
		ImmutableList<Klass> subClassPath = subClass
			.getSuperClassChainWithThis()
			.takeWhile((each) -> each != superClass)
			.toReversed();
		for (Klass eachSubClass : subClassPath)
		{
			String relationshipName = UPPER_TO_LOWER_CAMEL.convert(eachSubClass.getName()) + "SubClass";
			finder = finder.getRelationshipFinderByName(relationshipName);
		}
		((DomainList) persistentInstances).deepFetch((Navigation<?>) finder);
	}

	private RelatedFinder<?> getRelatedFinder(@Nonnull MithraObject mithraObject)
	{
		return mithraObject.zGetPortal().getFinder();
	}

	@Nonnull
	public AbstractRelatedFinder getRelatedFinder(@Nonnull Classifier classifier)
	{
		if (this.memoizedRelatedFinders.containsKey(classifier))
		{
			return this.memoizedRelatedFinders.get(classifier);
		}

		try
		{
			String finderName = classifier.getFullyQualifiedName() + "Finder";
			Class<?> finderClass = Class.forName(finderName);
			Method getFinderMethod = finderClass.getMethod("getFinderInstance");
			var result = (AbstractRelatedFinder) getFinderMethod.invoke(null);
			this.memoizedRelatedFinders.put(classifier, result);
			return result;
		}
		catch (@Nonnull ReflectiveOperationException | IllegalArgumentException | SecurityException e)
		{
			throw new RuntimeException(e);
		}
	}
}
