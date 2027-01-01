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
import cool.klass.model.meta.domain.api.Association;
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.DataType;
import cool.klass.model.meta.domain.api.Enumeration;
import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.KeyPart;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.PackageableElement;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.order.OrderByMemberReferencePath;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import cool.klass.model.meta.domain.api.property.Property;
import cool.klass.model.meta.domain.api.property.ReferenceProperty;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.store.ColumnPair;
import cool.klass.model.meta.domain.api.store.Join;
import cool.klass.model.meta.domain.api.store.Table;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import cool.klass.model.meta.domain.api.visitor.AssertObjectMatchesDataTypePropertyVisitor;
import cool.klass.reladomo.utc.infinity.timestamp.UtcInfinityTimestamp;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ConcurrentMutableMap;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MapIterable;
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
	private final ConcurrentMutableMap<PackageableElement, AbstractRelatedFinder> memoizedRelatedFinders =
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
	 * Returns the order of the key of the given class, ascending, in the order the class declares them.
	 * A list with no other order takes this one, because Reladomo otherwise returns rows in the order its cache holds them, which depends on the reads that ran earlier.
	 */
	@Nonnull
	public OrderBy getKeyOrderBy(@Nonnull Klass klass)
	{
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		return klass
			.getKey()
			.collectWith(KeyPart::getColumn, klass)
			.collect((column) -> ReladomoDataStore.getAttribute(finder, column).ascendingOrderBy())
			.reduce(OrderBy::and)
			.orElseThrow(() -> new AssertionError("Expected a key in class: " + klass));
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
	public Object findByKey(@Nonnull Klass klass, @Nonnull MapIterable<KeyPart, Object> keys)
	{
		Operation operation = this.getFindByKeyOperation(klass, keys);
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		return finder.findOne(operation);
	}

	@Override
	public List<Object> findByKeyReturningList(Klass klass, MapIterable<KeyPart, Object> keys)
	{
		Operation operation = this.getFindByKeyOperation(klass, keys);
		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		return (List<Object>) finder.findMany(operation);
	}

	@Nonnull
	private Operation getFindByKeyOperation(@Nonnull Klass klass, @Nonnull MapIterable<KeyPart, Object> keys)
	{
		ImmutableList<KeyPart> key = klass.getKey();
		keys.forEachKey((keyPart) ->
		{
			// A subclass inherits its key properties, so the owner of a key property can be a superclass
			if (!key.contains(keyPart))
			{
				String message =
					"Expected key property '%s' to be a key of the given class: '%s' but it is owned by '%s'.".formatted(
						keyPart,
						klass,
						keyPart.property().getOwningClassifier()
					);
				throw new AssertionError(message);
			}
		});
		if (key.size() != keys.size())
		{
			String error = String.format(
				"Expected keys for properties %s but got the wrong number of keys %s",
				key,
				keys
			);
			throw new IllegalArgumentException(error);
		}

		RelatedFinder<?> finder = this.getRelatedFinder(klass);
		ImmutableList<Operation> operations = key.collect((keyPart) ->
		{
			Object value = keys.get(keyPart);
			if (value == null)
			{
				String detailMessage = "Expected non-null key for property: " + keyPart;
				throw new AssertionError(detailMessage);
			}
			keyPart.property().visit(new AssertObjectMatchesDataTypePropertyVisitor(value));
			return this.getOperation(finder, keyPart.getColumn(klass), value);
		});

		Operation operation = operations.reduce(Operation::and).get();
		return operation;
	}

	@Nonnull
	private Operation getOperation(@Nonnull RelatedFinder<?> finder, @Nonnull Column column, @Nonnull Object value)
	{
		return ReladomoDataStore.getAttribute(finder, column).nonPrimitiveEq(
			ReladomoDataStore.toStoredValue(column.getType(), value)
		);
	}

	@Nonnull
	@Override
	public Object instantiate(@Nonnull Klass klass, @Nonnull MapIterable<KeyPart, Object> keys)
	{
		keys.each(Objects::requireNonNull);

		Object newInstance = this.instantiateNewInstance(klass);
		this.setKeys(klass, newInstance, keys);
		return newInstance;
	}

	@Nonnull
	private static Object instantiate(@Nonnull String fullyQualifiedName, boolean isSystemTemporal)
	{
		try
		{
			Class<?> aClass = Class.forName(fullyQualifiedName);
			return isSystemTemporal ?
				aClass.getConstructor(Timestamp.class).newInstance(UtcInfinityTimestamp.getDefaultInfinity()) :
				aClass.getConstructor().newInstance();
		}
		catch (ReflectiveOperationException e)
		{
			throw new RuntimeException(e);
		}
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
		return ReladomoDataStore.instantiate(klass.getFullyQualifiedName(), klass.isSystemTemporal());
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

	private void setKeys(@Nonnull Klass klass, @Nonnull Object newInstance, @Nonnull MapIterable<KeyPart, Object> keys)
	{
		this.generateAndSetId(newInstance, klass);

		ImmutableList<KeyPart> key = klass.getKey().reject(KeyPart::isID).reject(KeyPart::isAudit);
		if (key.size() != keys.size())
		{
			String error = String.format("Expected one key for each key property in %s but got %s", key, keys);
			throw new IllegalArgumentException(error);
		}
		for (KeyPart keyPart : key)
		{
			Object value = keys.get(keyPart);
			Objects.requireNonNull(value, () -> "Expected non-null key for property: " + keyPart);
			this.setColumn(newInstance, klass, keyPart.getColumn(klass), value);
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

		return ReladomoDataStore.convertStoredValue(dataTypeProperty.getType(), result);
	}

	@Nonnull
	private static Object convertStoredValue(@Nonnull DataType type, @Nonnull Object result)
	{
		if (type == PrimitiveType.LOCAL_DATE)
		{
			return ((Date) result).toLocalDate();
		}

		if (type == PrimitiveType.INSTANT)
		{
			return ((Timestamp) result).toInstant();
		}

		if (type instanceof Enumeration enumeration)
		{
			var prettyName = (String) result;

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
		else
		{
			ReladomoDataStore.setAttributeValue(persistentInstance, attribute, dataTypeProperty.getType(), newValue);
		}

		return true;
	}

	private static void setAttributeValue(
		@Nonnull Object persistentInstance,
		@Nonnull Attribute attribute,
		@Nonnull DataType type,
		@Nonnull Object newValue
	)
	{
		attribute.setValue(persistentInstance, ReladomoDataStore.toStoredValue(type, newValue));
	}

	@Nonnull
	private static Object toStoredValue(@Nonnull DataType type, @Nonnull Object value)
	{
		if (type instanceof Enumeration)
		{
			return ((EnumerationLiteral) value).getPrettyName();
		}
		if (type == PrimitiveType.LOCAL_DATE)
		{
			return Timestamp.valueOf(((LocalDate) value).atStartOfDay());
		}
		if (type == PrimitiveType.INSTANT)
		{
			return Timestamp.from((Instant) value);
		}
		return value;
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
		RelatedFinder<?> owningFinder = ReladomoDataStore.getSuperClassFinderWith(finder, eachKlass, property);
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
		// A Reladomo bug prevents just calling a method like setQuestion here. Instead we have to call foreign key setters like setQuestionId

		ImmutableList<Join> joins = associationEnd.getMapping().getJoins();
		if (joins.isEmpty())
		{
			return false;
		}

		ImmutableList<ColumnPair> columnPairs = joins.getOnly().getColumnPairs();
		if (associationEnd.holdsForeignKey())
		{
			return this.setReference(
				persistentSourceInstance,
				klass,
				columnPairs,
				persistentTargetInstance,
				associationEnd.getType()
			);
		}

		var mutationOccurred = false;

		// Read the old target before writing the new one, so a one-to-one never resolves to two targets.
		ImmutableList<ColumnPair> targetColumnPairs = columnPairs.collect(ColumnPair::reverse);
		Object oldPersistentTargetInstance = this.getToOne(persistentSourceInstance, klass, associationEnd);
		if (oldPersistentTargetInstance != null && oldPersistentTargetInstance != persistentTargetInstance)
		{
			// Detach the old target. A required foreign key makes setColumn reject the orphan.
			mutationOccurred |= this.setReference(
				oldPersistentTargetInstance,
				associationEnd.getType(),
				targetColumnPairs,
				null,
				klass
			);
		}

		if (persistentTargetInstance == null)
		{
			return mutationOccurred;
		}

		mutationOccurred |= this.setReference(
			persistentTargetInstance,
			associationEnd.getType(),
			targetColumnPairs,
			persistentSourceInstance,
			klass
		);
		return mutationOccurred;
	}

	private boolean setReference(
		@Nonnull Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull ImmutableList<ColumnPair> columnPairs,
		@Nullable Object referencedInstance,
		@Nonnull Klass referencedClass
	)
	{
		var mutationOccurred = false;
		for (ColumnPair columnPair : columnPairs)
		{
			Object keyValue =
				referencedInstance == null ?
					null :
					this.getColumn(referencedInstance, referencedClass, columnPair.target());
			mutationOccurred |= this.setColumn(persistentInstance, klass, columnPair.source(), keyValue);
		}
		return mutationOccurred;
	}

	@Nullable
	@Override
	public Object getColumn(@Nonnull Object persistentInstance, @Nonnull Klass klass, @Nonnull Column column)
	{
		if (column.getTable() != klass.getMapping().getTable())
		{
			Klass superClass = klass.getSuperClass().orElseThrow();
			return this.getColumn(this.getSuperClass(persistentInstance, klass), superClass, column);
		}

		if (column.getPropertyMapping().isPresent())
		{
			return this.getDataTypeProperty(
				persistentInstance,
				klass,
				column.getPropertyMapping().orElseThrow().getProperty()
			);
		}

		Attribute attribute = ReladomoDataStore.getAttribute(this.getRelatedFinder(klass), column);
		if (!attribute.isAttributeNull(persistentInstance))
		{
			return ReladomoDataStore.convertStoredValue(column.getType(), attribute.valueOf(persistentInstance));
		}
		if (column.isOptional())
		{
			return null;
		}
		throw new IllegalStateException("Found null for required column: '%s'".formatted(column));
	}

	@Override
	public boolean setColumn(
		@Nonnull Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull Column column,
		@Nullable Object newValue
	)
	{
		if (column.getTable() != klass.getMapping().getTable())
		{
			Klass superClass = klass.getSuperClass().orElseThrow();
			return this.setColumn(this.getSuperClass(persistentInstance, klass), superClass, column, newValue);
		}

		if (column.getPropertyMapping().isPresent())
		{
			return this.setDataTypeProperty(
				persistentInstance,
				klass,
				column.getPropertyMapping().orElseThrow().getProperty(),
				newValue
			);
		}

		boolean mutationOccurred = this.setStoreOnlyColumn(
			persistentInstance,
			this.getRelatedFinder(klass),
			column,
			newValue
		);

		boolean superClassMutationOccurred = klass
			.getMapping()
			.getSuperClassJoin()
			.flatMap((join) -> join.getColumnPairs().detectOptional((columnPair) -> columnPair.source() == column))
			.map((columnPair) ->
				this.setColumn(
					this.getSuperClass(persistentInstance, klass),
					klass.getSuperClass().orElseThrow(),
					columnPair.target(),
					newValue
				)
			)
			.orElse(false);

		return mutationOccurred || superClassMutationOccurred;
	}

	private boolean setStoreOnlyColumn(
		@Nonnull Object persistentInstance,
		@Nonnull RelatedFinder<?> finder,
		@Nonnull Column column,
		@Nullable Object newValue
	)
	{
		Attribute attribute = ReladomoDataStore.getAttribute(finder, column);
		Object oldValue = attribute.isAttributeNull(persistentInstance) ?
			null :
			ReladomoDataStore.convertStoredValue(column.getType(), attribute.valueOf(persistentInstance));
		if (Objects.equals(oldValue, newValue))
		{
			return false;
		}

		if (newValue != null)
		{
			ReladomoDataStore.setAttributeValue(persistentInstance, attribute, column.getType(), newValue);
			return true;
		}

		if (!column.isOptional())
		{
			throw new IllegalStateException("May not set required column to null: '%s'".formatted(column));
		}
		attribute.setValueNull(persistentInstance);
		return true;
	}

	@Nonnull
	private static Attribute getAttribute(@Nonnull RelatedFinder<?> finder, @Nonnull Column column)
	{
		Attribute attribute = finder.getAttributeByName(column.getAttributeName());
		if (attribute == null)
		{
			String detailMessage =
				"Domain model and generated code are out of sync. Try rerunning a full clean build. Could not find: " +
				column;
			throw new AssertionError(detailMessage);
		}
		return attribute;
	}

	@Override
	public void link(
		@Nonnull Object persistentSourceInstance,
		@Nonnull Klass klass,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentTargetInstance
	)
	{
		Table linkTable = ReladomoDataStore.getLinkTable(associationEnd);
		Object link = ReladomoDataStore.instantiateLink(linkTable, associationEnd.getOwningAssociation());
		RelatedFinder<?> finder = this.getRelatedFinder(associationEnd.getOwningAssociation());
		ImmutableMap<Column, Object> targetValues = this.getLinkValues(
			persistentTargetInstance,
			associationEnd.getType(),
			associationEnd.getOpposite()
		);
		this.getLinkValues(persistentSourceInstance, klass, associationEnd)
			.newWithAllKeyValues(targetValues.keyValuesView())
			.forEachKeyValue((column, value) -> this.setStoreOnlyColumn(link, finder, column, value));

		// Reladomo batches inserts by class and does not know that a link depends on the rows it references, so write those rows first
		ReladomoDataStore.executeBufferedOperations();
		((MithraTransactionalObject) link).insert();
	}

	@Override
	public void unlink(
		@Nonnull Object persistentSourceInstance,
		@Nonnull Klass klass,
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Object persistentTargetInstance
	)
	{
		ImmutableMap<Column, Object> targetValues = this.getLinkValues(
			persistentTargetInstance,
			associationEnd.getType(),
			associationEnd.getOpposite()
		);
		ImmutableMap<Column, Object> sourceValues = this.getLinkValues(persistentSourceInstance, klass, associationEnd);
		ImmutableMap<Column, Object> linkValues = sourceValues.newWithAllKeyValues(targetValues.keyValuesView());
		MithraList<?> links = this.findLinks(associationEnd, linkValues);
		if (links.size() != 1)
		{
			String error = String.format(
				"Expected one link of %s with %s but got %d.",
				associationEnd,
				linkValues,
				links.size()
			);
			throw new AssertionError(error);
		}
		this.deleteOrTerminateLinks(links);
	}

	private void unlinkAll(
		@Nonnull Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull AssociationEnd associationEnd
	)
	{
		this.deleteOrTerminateLinks(
			this.findLinks(associationEnd, this.getLinkValues(persistentInstance, klass, associationEnd))
		);
	}

	private void deleteOrTerminateLinks(@Nonnull MithraList<?> links)
	{
		if (links.isEmpty())
		{
			return;
		}
		Lists.immutable.withAll(links).each(this::deleteOrTerminateHierarchy);

		// Reladomo batches deletes by class and does not know that a link depends on the rows it references, so delete the links first
		ReladomoDataStore.executeBufferedOperations();
	}

	private static void executeBufferedOperations()
	{
		MithraManagerProvider.getMithraManager().getCurrentTransaction().executeBufferedOperations();
	}

	@Nonnull
	private MithraList<?> findLinks(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ImmutableMap<Column, Object> linkValues
	)
	{
		RelatedFinder<?> finder = this.getRelatedFinder(associationEnd.getOwningAssociation());
		Operation operation = linkValues
			.keyValuesView()
			.collect((pair) -> this.getOperation(finder, pair.getOne(), pair.getTwo()))
			.toList()
			.reduce(Operation::and)
			.orElseThrow();
		return finder.findMany(operation);
	}

	@Nonnull
	private ImmutableMap<Column, Object> getLinkValues(
		@Nonnull Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull AssociationEnd associationEnd
	)
	{
		return associationEnd
			.getMapping()
			.getJoins()
			.getFirst()
			.getColumnPairs()
			.toImmutableMap(ColumnPair::target, (columnPair) ->
				this.getColumn(persistentInstance, klass, columnPair.source())
			);
	}

	@Nonnull
	private static Table getLinkTable(@Nonnull AssociationEnd associationEnd)
	{
		return associationEnd
			.getMapping()
			.getAssociationMapping()
			.getLinkTable()
			.orElseThrow(() ->
				new AssertionError("Expected an end of a many-to-many association but got " + associationEnd)
			);
	}

	@Nonnull
	private static Object instantiateLink(@Nonnull Table linkTable, @Nonnull Association association)
	{
		return ReladomoDataStore.instantiate(association.getFullyQualifiedName(), linkTable.isSystemTemporal());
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
		this.unlinkAndAddOwnedRootInstances(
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

	private void unlinkAndAddOwnedRootInstances(
		@Nonnull Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull MutableList<Object> result
	)
	{
		klass
			.getDeclaredAssociationEnds()
			.select(AssociationEnd::isManyToMany)
			.each((associationEnd) -> this.unlinkAll(persistentInstance, klass, associationEnd));

		for (AssociationEnd associationEnd : klass.getDeclaredAssociationEnds().select(AssociationEnd::isOwned))
		{
			Klass type = associationEnd.getType();
			List<Object> children = associationEnd.getMultiplicity().isToMany() ?
				this.getToMany(persistentInstance, klass, associationEnd) :
				Lists.mutable.with(this.getToOne(persistentInstance, klass, associationEnd)).select(Objects::nonNull);
			for (Object child : children)
			{
				Object rootInstance = this.getRootInstance(child, type);
				this.unlinkAndAddOwnedRootInstances(rootInstance, type.getSuperClassChainWithThis().getLast(), result);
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
				this.unlinkAndAddOwnedRootInstances(subClassInstance, subClass, result);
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
		Operation keyOperation = subClass
			.getMapping()
			.getSuperClassJoin()
			.orElseThrow()
			.getColumnPairs()
			.injectInto(subClassFinder.all(), (eachOperation, columnPair) ->
				eachOperation.and(
					ReladomoDataStore.getAttribute(subClassFinder, columnPair.source()).nonPrimitiveEq(
						ReladomoDataStore.getAttribute(finder, columnPair.target()).valueOf(persistentInstance)
					)
				)
			);
		Operation operation = subClass
			.getDataTypeProperties()
			.select(DataTypeProperty::isTemporalRange)
			.collect(DataTypeProperty::getName)
			.injectInto(keyOperation, (eachOperation, name) ->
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
	public AbstractRelatedFinder getRelatedFinder(@Nonnull PackageableElement element)
	{
		if (this.memoizedRelatedFinders.containsKey(element))
		{
			return this.memoizedRelatedFinders.get(element);
		}

		try
		{
			String finderName = element.getFullyQualifiedName() + "Finder";
			Class<?> finderClass = Class.forName(finderName);
			Method getFinderMethod = finderClass.getMethod("getFinderInstance");
			var result = (AbstractRelatedFinder) getFinderMethod.invoke(null);
			this.memoizedRelatedFinders.put(element, result);
			return result;
		}
		catch (@Nonnull ReflectiveOperationException | IllegalArgumentException | SecurityException e)
		{
			throw new RuntimeException(e);
		}
	}
}
