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

package cool.klass.deserializer.json;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import cool.klass.deserializer.json.context.ContextNode;
import cool.klass.deserializer.json.context.ContextStack;
import cool.klass.deserializer.json.type.IncomingTypeResolver;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.store.Column;
import org.eclipse.collections.api.bag.Bag;
import org.eclipse.collections.api.bag.MutableBag;
import org.eclipse.collections.api.factory.Bags;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

/**
 * Validates that the json of an incoming instance has the values that its class requires for the operation, and none that the operation forbids.
 * It reads only the json and the domain model, never the data store.
 * It recurses through the domain model: for each property of the class it asks whether a value belongs in the json, and it follows only the association ends that the operation validates.
 * It does not report values of the wrong type or properties the class does not have, which {@link cool.klass.deserializer.json.type.ObjectNodeTypeCheckingValidator} reports.
 * Neither validator needs the other to run first.
 * A caller runs both into the same list of errors, so that one response has the complete list.
 */
public class RequiredPropertiesValidator
{
	@Nonnull
	protected final ContextStack contextStack;

	@Nonnull
	protected final Klass klass;

	@Nonnull
	protected final ObjectNode objectNode;

	@Nonnull
	protected final OperationMode operationMode;

	@Nonnull
	protected final Optional<AssociationEnd> pathHere;

	protected final boolean isRoot;
	protected final boolean isInComposite;

	private final boolean hasInvalidTypeName;
	private boolean hasErrors;

	public RequiredPropertiesValidator(
		@Nonnull ContextStack contextStack,
		@Nonnull Klass klass,
		@Nonnull ObjectNode objectNode,
		@Nonnull OperationMode operationMode,
		@Nonnull Optional<AssociationEnd> pathHere,
		boolean isRoot,
		boolean isInComposite
	)
	{
		this.contextStack = Objects.requireNonNull(contextStack);
		Optional<Klass> typeNamed = IncomingTypeResolver.find(klass, objectNode);
		this.hasInvalidTypeName = typeNamed.isEmpty();
		this.klass = typeNamed.orElse(klass);
		this.objectNode = Objects.requireNonNull(objectNode);
		this.operationMode = Objects.requireNonNull(operationMode);
		this.pathHere = Objects.requireNonNull(pathHere);
		this.isRoot = isRoot;
		this.isInComposite = isInComposite;
	}

	public static void validate(
		@Nonnull MutableList<String> errors,
		@Nonnull MutableList<String> warnings,
		@Nonnull Klass klass,
		@Nonnull ObjectNode objectNode,
		@Nonnull OperationMode operationMode
	)
	{
		var validator = new RequiredPropertiesValidator(
			new ContextStack(errors, warnings),
			klass,
			objectNode,
			operationMode,
			Optional.empty(),
			true,
			true
		);
		validator.validate();
	}

	/**
	 * Reports the errors and the warnings of the json, and returns whether it reported no error.
	 */
	public boolean validate()
	{
		if (this.hasInvalidTypeName)
		{
			return false;
		}

		if (this.isRoot && this.operationMode != OperationMode.CREATE && this.isTypeNameMissing())
		{
			return true;
		}

		if (this.isRoot)
		{
			var contextNode = new ContextNode(this.klass);
			this.contextStack.runWithContext(contextNode, () ->
			{
				this.handleTypeName();
				this.handleDataTypeProperties();
				this.handleAssociationEnds();
			});
		}
		else
		{
			this.handleTypeName();
			this.handleDataTypeProperties();
			this.handleAssociationEnds();
		}

		return !this.hasErrors;
	}

	private boolean isTypeNameMissing()
	{
		return this.isInComposite && IncomingTypeResolver.isTypeNameMissing(this.klass, this.objectNode);
	}

	private void addError(@Nonnull String error)
	{
		this.hasErrors = true;
		this.contextStack.addError(error);
	}

	private void validateChild(@Nonnull RequiredPropertiesValidator validator)
	{
		if (!validator.validate())
		{
			this.hasErrors = true;
		}
	}

	private void handleTypeName()
	{
		if (!this.isTypeNameMissing())
		{
			return;
		}

		String error = String.format(
			"Expected value for '%s' because %s is abstract. Expected one of: %s.",
			IncomingTypeResolver.TYPE_NAME_FIELD,
			this.klass,
			this.klass.getSubClassChain().reject(Klass::isAbstract).collect(Klass::getFullyQualifiedName).makeString()
		);
		this.addError(error);
	}

	// region DataTypeProperties
	/**
	 * Reports a reference outside the projection that has no key.
	 * Such a reference always points at an existing instance, so without its key it identifies nothing.
	 */
	private void handleReferenceWithoutKey(@Nonnull DataTypeProperty keyProperty)
	{
		JsonNode jsonNode = this.objectNode.path(keyProperty.getName());
		if (!jsonNode.isMissingNode() && !jsonNode.isNull())
		{
			return;
		}

		String error = String.format(
			"Expected a reference to an existing '%s' for unowned association end '%s' but its key property '%s' was %s.",
			this.klass.getName(),
			this.pathHere.orElseThrow(),
			keyProperty.getName(),
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT)
		);
		this.addError(error);
	}

	protected void handleDataTypeProperties()
	{
		ImmutableList<DataTypeProperty> dataTypeProperties = this.klass.getDataTypeProperties();
		for (DataTypeProperty dataTypeProperty : dataTypeProperties)
		{
			var contextNode = new ContextNode(dataTypeProperty);
			this.contextStack.runWithContext(contextNode, () -> this.handleDataTypeProperty(dataTypeProperty));
		}
	}

	protected void handleDataTypeProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		this.handleReferencesThatDisagree(dataTypeProperty);

		if (dataTypeProperty.isID())
		{
			this.handleIdProperty(dataTypeProperty);
		}
		else if (dataTypeProperty.isKey())
		{
			this.handleKeyProperty(dataTypeProperty);
		}
		else if (dataTypeProperty.isCreatedBy() || dataTypeProperty.isLastUpdatedBy())
		{
			Severity severity = dataTypeProperty.isPrivate() ? Severity.ERROR : Severity.WARNING;
			this.handleIfPresent(dataTypeProperty, "audit", severity);
		}
		else if (dataTypeProperty.isCreatedOn())
		{
			this.handleCreatedOnProperty(dataTypeProperty);
		}
		else if (dataTypeProperty.isForeignKey())
		{
			Severity severity = dataTypeProperty.isPrivate() ? Severity.ERROR : Severity.WARNING;
			this.handleIfPresent(dataTypeProperty, "foreign key", severity);
		}
		else if (dataTypeProperty.isDerived())
		{
			this.handleIfPresent(dataTypeProperty, "derived", Severity.WARNING);
		}
		else if (dataTypeProperty.isAggregate())
		{
			this.handleIfPresent(dataTypeProperty, "aggregate", Severity.WARNING);
		}
		else if (dataTypeProperty.getType() == PrimitiveType.TEMPORAL_RANGE)
		{
			this.handleIfPresent(dataTypeProperty, "temporal range", Severity.ERROR);
		}
		else if (dataTypeProperty.getType() == PrimitiveType.TEMPORAL_INSTANT && this.isInComposite)
		{
			if (this.operationMode == OperationMode.CREATE && this.isInComposite)
			{
				this.handleIfPresent(dataTypeProperty, "temporal", Severity.WARNING);
			}
		}
		else if (dataTypeProperty.isPrivate())
		{
			this.handleIfPresent(dataTypeProperty, "private", Severity.ERROR);
		}
		else if (dataTypeProperty.isDerived())
		{
			this.handleIfPresent(dataTypeProperty, "derived", Severity.WARNING);
		}
		else if (dataTypeProperty.isAggregate())
		{
			this.handleIfPresent(dataTypeProperty, "aggregate", Severity.WARNING);
		}
		else if (dataTypeProperty.isVersion())
		{
			this.handleVersionProperty(dataTypeProperty);
		}
		else if (dataTypeProperty.isPrivate())
		{
			this.handleIfPresent(dataTypeProperty, "private", Severity.ERROR);
		}
		else
		{
			this.handlePlainProperty(dataTypeProperty);
		}
	}

	private void handleReferencesThatDisagree(@Nonnull DataTypeProperty dataTypeProperty)
	{
		if (!dataTypeProperty.isForeignKey())
		{
			return;
		}

		ImmutableList<Object> keys = JsonKeyReader.readTypeCheckedKeys(dataTypeProperty, this.objectNode);
		if (keys.size() <= 1)
		{
			return;
		}

		String error = String.format(
			"Expected association ends %s to agree on the foreign key they share, '%s.%s: %s%s', but their keys were %s.",
			dataTypeProperty
				.getKeysMatchingThisForeignKey()
				.keysView()
				.collect((associationEnd) -> "'" + associationEnd.getName() + "'")
				.makeString(),
			dataTypeProperty.getOwningClassifier().getName(),
			dataTypeProperty.getName(),
			dataTypeProperty.getType(),
			dataTypeProperty.isOptional() ? "?" : "",
			keys.collect((key) -> "'" + key + "'").makeString()
		);
		this.addError(error);
	}

	protected void handleIdProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		if (this.operationMode == OperationMode.CREATE)
		{
			return;
		}

		if (this.operationMode == OperationMode.REPLACE && this.isRoot)
		{
			return;
		}

		if (this.operationMode == OperationMode.REFERENCE_OUTSIDE_PROJECTION)
		{
			this.handleReferenceWithoutKey(dataTypeProperty);
			return;
		}

		if (this.pathHere.map((path) -> path.getMultiplicity() == Multiplicity.ONE_TO_ONE).orElse(false))
		{
			JsonNode jsonNode = this.objectNode.path(dataTypeProperty.getName());
			if (jsonNode.isMissingNode() || jsonNode.isNull())
			{
				String error = String.format(
					"Expected value for required id property '%s.%s: %s%s' but value was %s.",
					dataTypeProperty.getOwningClassifier().getName(),
					dataTypeProperty.getName(),
					dataTypeProperty.getType(),
					dataTypeProperty.isOptional() ? "?" : "",
					jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT)
				);
				this.addError(error);
			}
		}
	}

	protected void handleKeyProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		// TODO: Handle foreign key properties that are also key properties at the root
		if (this.isForeignKeyMatchingKeyOnPath(dataTypeProperty))
		{
			this.handleIfPresent(dataTypeProperty, "foreign key matching key on path", Severity.WARNING);
			return;
		}

		// TODO: Exclude path here
		if (this.isForeignKeyMatchingRequiredNested(dataTypeProperty))
		{
			this.handleIfPresent(
				dataTypeProperty,
				"foreign key matching key of required nested object",
				Severity.WARNING
			);
			return;
		}

		if (this.isRoot)
		{
			this.handleIfPresent(dataTypeProperty, "root key", Severity.WARNING);
			return;
		}

		if (this.operationMode == OperationMode.REFERENCE_OUTSIDE_PROJECTION)
		{
			this.handleReferenceWithoutKey(dataTypeProperty);
			return;
		}

		// A patch leaves out what it does not change, but a child of a to-many association end is only found by its key
		if (this.operationMode == OperationMode.PATCH && !this.isChildOfToMany())
		{
			return;
		}

		JsonNode jsonNode = this.objectNode.path(dataTypeProperty.getName());
		if (jsonNode.isMissingNode() || jsonNode.isNull())
		{
			String error = String.format(
				"Expected value for key property '%s.%s: %s%s' but value was %s.",
				dataTypeProperty.getOwningClassifier().getName(),
				dataTypeProperty.getName(),
				dataTypeProperty.getType(),
				dataTypeProperty.isOptional() ? "?" : "",
				jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT)
			);
			this.addError(error);
		}
	}

	protected boolean isForeignKeyMatchingRequiredNested(DataTypeProperty dataTypeProperty)
	{
		// TODO: Exclude path here
		return dataTypeProperty.getKeysMatchingThisForeignKey().keysView().anySatisfy(this::isToOneRequired);
	}

	private void handleCreatedOnProperty(@Nonnull DataTypeProperty dataTypeProperty)
	{
		if (this.isInComposite && this.operationMode == OperationMode.CREATE)
		{
			this.handleIfPresent(dataTypeProperty, "audit", Severity.WARNING);
		}
		else if (
			this.isInComposite &&
			(this.operationMode == OperationMode.REPLACE || this.operationMode == OperationMode.PATCH)
		)
		{
			// Validate in Incoming(Create|Update)DataModelValidator
		}
		else if (!this.isInComposite)
		{
			// Validate in Incoming(Create|Update)DataModelValidator
		}
		else
		{
			throw new AssertionError();
		}
	}

	protected boolean isToOneRequired(AssociationEnd associationEnd)
	{
		Multiplicity multiplicity = associationEnd.getMultiplicity();
		return multiplicity.isToOne() && multiplicity.isRequired();
	}

	protected boolean isForeignKeyMatchingKeyOnPath(DataTypeProperty dataTypeProperty)
	{
		return this.pathHere.map((associationEnd) -> associationEnd.hasForeignKey(dataTypeProperty)).orElse(false);
	}

	private enum Severity
	{
		ERROR,
		WARNING,
	}

	protected void handleIfPresent(@Nonnull DataTypeProperty property, String propertyKind, Severity severity)
	{
		JsonNode jsonNode = this.objectNode.path(property.getName());
		if (jsonNode.isMissingNode())
		{
			return;
		}

		String jsonNodeString = jsonNode.isNull() ? "" : ": " + jsonNode;
		String annotation = String.format(
			"Didn't expect to receive value for %s property '%s.%s: %s%s' but value was %s%s.",
			propertyKind,
			property.getOwningClassifier().getName(),
			property.getName(),
			property.getType(),
			property.isOptional() ? "?" : "",
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT),
			jsonNodeString
		);
		switch (severity)
		{
			case ERROR -> this.addError(annotation);
			case WARNING -> this.contextStack.addWarning(annotation);
			default -> throw new AssertionError("Unexpected value: " + severity);
		}
	}

	protected void handleIfPresent(@Nonnull AssociationEnd property, String propertyKind)
	{
		JsonNode jsonNode = this.objectNode.path(property.getName());
		if (jsonNode.isMissingNode())
		{
			return;
		}

		String jsonNodeString = jsonNode.isNull() ? "" : ": " + jsonNode;
		String warning = String.format(
			"Didn't expect to receive value for %s association end '%s.%s: %s[%s]' but value was %s%s.",
			propertyKind,
			property.getOwningClassifier().getName(),
			property.getName(),
			property.getType(),
			property.getMultiplicity().getPrettyName(),
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT),
			jsonNodeString
		);
		this.contextStack.addWarning(warning);
	}

	protected void handlePlainProperty(@Nonnull DataTypeProperty property)
	{
		if (!property.isRequired())
		{
			return;
		}

		if (!this.isInComposite)
		{
			this.handleIfPresent(property, "outside projection", Severity.WARNING);
			return;
		}

		JsonNode jsonNode = this.objectNode.path(property.getName());
		if (this.operationMode == OperationMode.PATCH && jsonNode.isMissingNode())
		{
			// A patch leaves out what it does not change
			return;
		}

		if (jsonNode.isMissingNode() || jsonNode.isNull())
		{
			String error = String.format(
				"Expected value for required property '%s.%s: %s%s' but value was %s.",
				property.getOwningClassifier().getName(),
				property.getName(),
				property.getType(),
				property.isOptional() ? "?" : "",
				jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT)
			);
			this.addError(error);
		}
	}

	private void handleVersionProperty(DataTypeProperty property)
	{
		JsonNode jsonNode = this.objectNode.path(property.getName());
		if (jsonNode.isMissingNode() || jsonNode.isNull())
		{
			return;
		}

		if (!jsonNode.isIntegralNumber())
		{
			return;
		}

		if (jsonNode.asInt() != 1)
		{
			String error = String.format(
				"Expected value for version property '%s.%s: %s%s' to be 1 during initial creation but value was %s.",
				property.getOwningClassifier().getName(),
				property.getName(),
				property.getType(),
				property.isOptional() ? "?" : "",
				jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT)
			);
			this.addError(error);
		}
	}

	// endregion

	// region AssociationEnds
	protected void handleAssociationEnds()
	{
		this.klass.getSuperClassChainWithThis().each(this::handleReferencesThatDisagree);

		for (AssociationEnd associationEnd : this.klass.getAssociationEnds())
		{
			var contextNode = new ContextNode(associationEnd);
			this.contextStack.runWithContext(contextNode, () -> this.handleAssociationEnd(associationEnd));
		}
	}

	private void handleReferencesThatDisagree(@Nonnull Klass owningClass)
	{
		owningClass
			.getMapping()
			.getTable()
			.getColumns()
			.select((column) -> column.getPropertyMapping().isEmpty())
			.each((column) -> this.handleReferencesThatDisagree(owningClass, column));
	}

	private void handleReferencesThatDisagree(@Nonnull Klass owningClass, @Nonnull Column column)
	{
		MutableOrderedMap<AssociationEnd, Object> keys = OrderedMapAdapter.adapt(new LinkedHashMap<>());
		for (AssociationEnd associationEnd : owningClass.getDeclaredAssociationEnds())
		{
			if (!associationEnd.holdsForeignKey() || associationEnd.getUnfilteredEndWithSameForeignKey().isPresent())
			{
				continue;
			}

			JsonNode reference = this.objectNode.path(associationEnd.getName());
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
				.each((keyPart) ->
					JsonKeyReader.readTypeCheckedKey(keyPart, reference).ifPresent((key) ->
						keys.put(associationEnd, key)
					)
				);
		}

		if (keys.valuesView().toSet().size() <= 1)
		{
			return;
		}

		String error = String.format(
			"Expected association ends %s to agree on the column they share, '%s: %s%s', but their keys were %s.",
			keys
				.keysView()
				.collect((associationEnd) -> "'" + associationEnd.getName() + "'")
				.makeString(),
			column,
			column.getType(),
			column.isOptional() ? "?" : "",
			keys
				.valuesView()
				.collect((key) -> "'" + key + "'")
				.makeString()
		);
		this.addError(error);
	}

	protected void handleAssociationEnd(AssociationEnd associationEnd)
	{
		this.handleFilteredAssociationEnd(associationEnd);

		if (this.isBackward(associationEnd))
		{
			this.handleIfPresent(associationEnd, "opposite");
		}
		else if (associationEnd.isManyToMany())
		{
			this.handleManyToManyAssociationEnd(associationEnd);
		}
		else if (associationEnd.isVersion())
		{
			this.handleVersionAssociationEnd(associationEnd);
		}
		else if (associationEnd.isCreatedBy() || associationEnd.isLastUpdatedBy())
		{
			this.handleAuditAssociationEnd(associationEnd);
		}
		else if (associationEnd.isOwned())
		{
			this.handleOwnedAssociationEnd(associationEnd);
		}
		else
		{
			this.handleAssociationEndOutsideComposite(associationEnd);
		}
	}

	private void handleManyToManyAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		if (!associationEnd.ownsLinks())
		{
			this.handleIfPresent(associationEnd, "opposite many-to-many");
			return;
		}

		if (this.operationMode == OperationMode.REFERENCE_OUTSIDE_PROJECTION)
		{
			this.handleIfPresent(associationEnd, "many-to-many");
			return;
		}

		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());
		boolean isPatchWithoutLinks = this.operationMode == OperationMode.PATCH && jsonNode.isMissingNode();
		if (isPatchWithoutLinks)
		{
			return;
		}

		if (jsonNode.isMissingNode() || jsonNode.isNull())
		{
			this.handleAbsent(associationEnd, jsonNode, "many-to-many", Severity.ERROR);
			return;
		}

		if (jsonNode instanceof ArrayNode && jsonNode.isEmpty() && associationEnd.isRequired())
		{
			String error = String.format(
				"Expected at least one link for many-to-many association end '%s.%s: %s[%s]' but value was an empty array.",
				associationEnd.getOwningClassifier().getName(),
				associationEnd.getName(),
				associationEnd.getType(),
				associationEnd.getMultiplicity().getPrettyName()
			);
			this.addError(error);
			return;
		}

		this.handleToManyOutsideComposite(associationEnd, jsonNode);
	}

	private void handleFilteredAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		if (this.operationMode == OperationMode.REFERENCE_OUTSIDE_PROJECTION || this.isBackward(associationEnd))
		{
			return;
		}

		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());
		if (jsonNode.isMissingNode() || jsonNode.isNull())
		{
			return;
		}

		associationEnd.getUnfilteredEndWithSameForeignKey().ifPresent((unfilteredEnd) ->
		{
			String error = String.format(
				"Didn't expect to receive value for association end '%s' because its relationship has criteria beyond matching keys. Set association end '%s' instead, which has the same foreign key.",
				associationEnd,
				unfilteredEnd.getName()
			);
			this.addError(error);
		});
	}

	public void handleToOne(@Nonnull AssociationEnd associationEnd, JsonNode jsonNode)
	{
		if (jsonNode instanceof ObjectNode objectNode)
		{
			this.handleOwnedAssociationEnd(associationEnd, objectNode);
		}
	}

	public void handleToMany(@Nonnull AssociationEnd associationEnd, JsonNode jsonNode)
	{
		if (!(jsonNode instanceof ArrayNode))
		{
			return;
		}

		// On create, every child with an id gets a new one on insert, so no two can collide
		boolean idsAreGenerated =
			this.operationMode == OperationMode.CREATE &&
			associationEnd.getType().getKeyProperties().anySatisfy(DataTypeProperty::isID);
		ImmutableList<Optional<ImmutableList<Object>>> siblingKeys = idsAreGenerated ?
			Lists.immutable.empty() :
			this.getSiblingKeys(associationEnd, jsonNode);
		Bag<ImmutableList<Object>> siblingKeyCounts = this.getSiblingKeyCounts(siblingKeys);

		for (var index = 0; index < jsonNode.size(); index++)
		{
			int finalIndex = index;
			this.contextStack.runWithIndex(finalIndex, () ->
			{
				if (!idsAreGenerated)
				{
					this.handleDuplicateSiblingKey(associationEnd, siblingKeys.get(finalIndex), siblingKeyCounts);
				}

				JsonNode childJsonNode = jsonNode.path(finalIndex);
				if (childJsonNode instanceof ObjectNode objectNode)
				{
					this.handleOwnedAssociationEnd(associationEnd, objectNode);
				}
			});
		}
	}

	@Nonnull
	private ImmutableList<Optional<ImmutableList<Object>>> getSiblingKeys(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode childrenJsonNode
	)
	{
		return Lists.immutable
			.withAll(childrenJsonNode)
			.collect((childJsonNode) -> SiblingKeyReader.readSiblingKey(associationEnd, childJsonNode));
	}

	@Nonnull
	private Bag<ImmutableList<Object>> getSiblingKeyCounts(
		@Nonnull ImmutableList<Optional<ImmutableList<Object>>> siblingKeys
	)
	{
		MutableBag<ImmutableList<Object>> result = Bags.mutable.empty();
		siblingKeys.each((siblingKey) -> siblingKey.ifPresent(result::add));
		return result;
	}

	private void handleDuplicateSiblingKey(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull Optional<ImmutableList<Object>> siblingKey,
		@Nonnull Bag<ImmutableList<Object>> siblingKeyCounts
	)
	{
		siblingKey
			.filter((keyValues) -> siblingKeyCounts.occurrencesOf(keyValues) > 1)
			.ifPresent((keyValues) ->
			{
				String error = String.format(
					"Expected unique keys for the children of association end '%s' but got duplicate key %s.",
					associationEnd,
					keyValues
				);
				this.addError(error);
			});
	}

	protected void handleAssociationEndOutsideComposite(AssociationEnd associationEnd)
	{
		Multiplicity multiplicity = associationEnd.getMultiplicity();

		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());

		if ((jsonNode.isMissingNode() || jsonNode.isNull()) && multiplicity.isRequired())
		{
			if (this.operationMode == OperationMode.CREATE && associationEnd.isVersion())
			{
				return;
			}

			// A child of a to-many association end is only found by its key, so the reference that carries a key is always needed
			boolean isKeyReference = this.isKeyReferenceOfToManyChild(associationEnd);

			if (this.operationMode == OperationMode.REPLACE && associationEnd.isFinal() && !isKeyReference)
			{
				this.handleAbsent(associationEnd, jsonNode, "required final", Severity.WARNING);
				return;
			}

			if (this.operationMode == OperationMode.REPLACE && associationEnd.isPrivate() && !isKeyReference)
			{
				this.handleAbsent(associationEnd, jsonNode, "required private", Severity.WARNING);
				return;
			}

			if (
				this.operationMode == OperationMode.CREATE ||
				this.operationMode == OperationMode.REPLACE ||
				(this.operationMode == OperationMode.PATCH && (jsonNode.isNull() || isKeyReference))
			)
			{
				this.handleAbsent(associationEnd, jsonNode, "required", Severity.ERROR);
				return;
			}
		}

		if (multiplicity.isToOne())
		{
			this.handleToOneOutsideComposite(associationEnd, jsonNode);
		}
		else
		{
			this.handleToManyOutsideComposite(associationEnd, jsonNode);
		}
	}

	private void handleAbsent(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull JsonNode jsonNode,
		String propertyKind,
		Severity severity
	)
	{
		String annotation = String.format(
			"Expected value for %s property '%s.%s: %s[%s]' but value was %s.",
			propertyKind,
			associationEnd.getOwningClassifier().getName(),
			associationEnd.getName(),
			associationEnd.getType(),
			associationEnd.getMultiplicity().getPrettyName(),
			jsonNode.getNodeType().toString().toLowerCase(Locale.ROOT)
		);
		switch (severity)
		{
			case ERROR -> this.addError(annotation);
			case WARNING -> this.contextStack.addWarning(annotation);
			default -> throw new AssertionError("Unexpected value: " + severity);
		}
	}

	private boolean isKeyReferenceOfToManyChild(@Nonnull AssociationEnd associationEnd)
	{
		return (
			this.isChildOfToMany() &&
			this.klass.getKey().anySatisfy((keyPart) -> keyPart.findReferencedPart(associationEnd).isPresent())
		);
	}

	private boolean isChildOfToMany()
	{
		return this.pathHere.map((associationEnd) -> associationEnd.getMultiplicity().isToMany()).orElse(false);
	}

	protected void handleToOneOutsideComposite(@Nonnull AssociationEnd associationEnd, @Nonnull JsonNode jsonNode)
	{
		if (associationEnd.isOwned())
		{
			throw new AssertionError(
				"Assumption is that all owned association ends are inside projection, all unowned are outside projection"
			);
		}

		if (jsonNode.isMissingNode() || jsonNode.isNull())
		{
			if (associationEnd.isRequired() && this.operationMode != OperationMode.PATCH)
			{
				this.handleAbsent(associationEnd, jsonNode, "required", Severity.ERROR);
			}
			return;
		}

		if (!associationEnd.hasRealKeys())
		{
			String warning = String.format(
				"Did not expect value for property '%s.%s: %s[%s]' because it's outside the owned projection and it has no keys other than foreign keys.",
				associationEnd.getOwningClassifier().getName(),
				associationEnd.getName(),
				associationEnd.getType(),
				associationEnd.getMultiplicity().getPrettyName()
			);
			this.contextStack.addWarning(warning);
		}

		if (jsonNode instanceof ObjectNode objectNode)
		{
			this.handlePlainAssociationEnd(associationEnd, objectNode);
		}
	}

	protected void handleToManyOutsideComposite(@Nonnull AssociationEnd associationEnd, @Nonnull JsonNode jsonNode)
	{
		if (associationEnd.isOwned())
		{
			throw new AssertionError(
				"Assumption is that all owned association ends are inside projection, all unowned are outside projection"
			);
		}

		if (jsonNode.isMissingNode() || jsonNode.isNull())
		{
			if (associationEnd.isRequired())
			{
				this.handleAbsent(associationEnd, jsonNode, "required", Severity.ERROR);
			}
			return;
		}

		if (!associationEnd.hasRealKeys())
		{
			String warning = String.format(
				"Did not expect value for property '%s.%s: %s[%s]' because it's outside the owned projection and it has no keys other than foreign keys.",
				associationEnd.getOwningClassifier().getName(),
				associationEnd.getName(),
				associationEnd.getType(),
				associationEnd.getMultiplicity().getPrettyName()
			);
			this.contextStack.addWarning(warning);
		}

		if (!(jsonNode instanceof ArrayNode))
		{
			return;
		}

		ImmutableList<Optional<ImmutableList<Object>>> siblingKeys = this.getSiblingKeys(associationEnd, jsonNode);
		Bag<ImmutableList<Object>> siblingKeyCounts = this.getSiblingKeyCounts(siblingKeys);

		for (var index = 0; index < jsonNode.size(); index++)
		{
			int finalIndex = index;
			this.contextStack.runWithIndex(finalIndex, () ->
			{
				this.handleDuplicateSiblingKey(associationEnd, siblingKeys.get(finalIndex), siblingKeyCounts);

				JsonNode childJsonNode = jsonNode.path(finalIndex);
				if (childJsonNode instanceof ObjectNode objectNode)
				{
					this.handlePlainAssociationEnd(associationEnd, objectNode);
				}
			});
		}
	}

	protected void handleErrorIfAbsent(@Nonnull AssociationEnd associationEnd, String propertyKind)
	{
		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());
		if (!jsonNode.isMissingNode() && !jsonNode.isNull())
		{
			return;
		}

		this.handleAbsent(associationEnd, jsonNode, propertyKind, Severity.ERROR);
	}

	protected void handleOwnedAssociationEnd(@Nonnull AssociationEnd associationEnd, @Nonnull ObjectNode objectNode)
	{
		if (associationEnd.isVersion())
		{
			this.handleVersionAssociationEnd(associationEnd);
			return;
		}

		this.handlePlainAssociationEnd(associationEnd, objectNode);
	}

	protected void handleOwnedAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		Multiplicity multiplicity = associationEnd.getMultiplicity();

		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());

		if ((jsonNode.isMissingNode() || jsonNode.isNull()) && multiplicity.isRequired())
		{
			if (this.operationMode == OperationMode.CREATE && associationEnd.isVersion())
			{
				return;
			}

			if (this.operationMode == OperationMode.REPLACE && associationEnd.isFinal())
			{
				this.handleAbsent(associationEnd, jsonNode, "required final", Severity.WARNING);
				return;
			}

			if (this.operationMode == OperationMode.REPLACE && associationEnd.isPrivate())
			{
				this.handleAbsent(associationEnd, jsonNode, "required private", Severity.WARNING);
				return;
			}

			if (
				this.operationMode == OperationMode.CREATE ||
				this.operationMode == OperationMode.REPLACE ||
				(this.operationMode == OperationMode.PATCH && jsonNode.isNull())
			)
			{
				this.handleAbsent(associationEnd, jsonNode, "required", Severity.ERROR);
				return;
			}
		}

		if (multiplicity.isToOne())
		{
			this.handleToOne(associationEnd, jsonNode);
		}
		else
		{
			this.handleToMany(associationEnd, jsonNode);
		}
	}

	protected void handleVersionAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());
		if (this.operationMode == OperationMode.CREATE)
		{
			if (jsonNode.isMissingNode())
			{
				return;
			}

			if (jsonNode instanceof ObjectNode objectNode)
			{
				this.handlePlainAssociationEnd(associationEnd, objectNode);
			}
		}
		else if (this.operationMode == OperationMode.REPLACE || this.operationMode == OperationMode.PATCH)
		{
			if (this.klass.getKeyProperties().anySatisfy(DataTypeProperty::isID))
			{
				// Classes with ID properties use separate endpoints for create and replace, so we know we're definitely replacing. Therefore the version must be present.
				this.handleErrorIfAbsent(associationEnd, "version");
			}
			// Classes without ID properties use a single endpoint for create and replace. We won't know if we're performing a replacement until querying from the data store. At this point, it's too early to validate anything.
		}
		else if (this.operationMode == OperationMode.REFERENCE_OUTSIDE_PROJECTION)
		{
			// TODO: Recurse and check that it matches if present
			this.handleIfPresent(associationEnd, "version");
		}
		else
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".handleVersionAssociationEnd() not implemented yet"
			);
		}
	}

	protected void handleAuditAssociationEnd(@Nonnull AssociationEnd associationEnd)
	{
		JsonNode jsonNode = this.objectNode.path(associationEnd.getName());
		if (jsonNode.isMissingNode())
		{
			return;
		}

		this.handleAssociationEndOutsideComposite(associationEnd);
	}

	protected void handlePlainAssociationEnd(@Nonnull AssociationEnd associationEnd, @Nonnull ObjectNode objectNode)
	{
		this.getNextMode(associationEnd, objectNode).ifPresent((nextMode) ->
		{
			var validator = new RequiredPropertiesValidator(
				this.contextStack,
				associationEnd.getType(),
				objectNode,
				nextMode,
				Optional.of(associationEnd),
				false,
				this.isInComposite && associationEnd.isOwned()
			);
			this.validateChild(validator);
		});
	}

	/**
	 * Returns the mode in which to validate the json of an object that an association end leads to, or empty if the mode is not known here.
	 * An object that is not owned is only referenced.
	 * A creation creates every owned child.
	 * A replace or a patch creates an owned to-many child whose json has none of its keys, because such a child cannot exist yet.
	 * Any other owned child of a replace or a patch is new only if the data store does not have it, so IncomingUpdateDataModelValidator validates it, in the mode that the data store shows.
	 */
	@Nonnull
	protected Optional<OperationMode> getNextMode(
		@Nonnull AssociationEnd associationEnd,
		@Nonnull ObjectNode objectNode
	)
	{
		if (this.operationMode == OperationMode.REFERENCE_OUTSIDE_PROJECTION)
		{
			return Optional.of(OperationMode.REFERENCE_OUTSIDE_PROJECTION);
		}

		if (
			this.operationMode != OperationMode.CREATE &&
			this.operationMode != OperationMode.REPLACE &&
			this.operationMode != OperationMode.PATCH
		)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".getNextMode() not implemented yet: " + this.operationMode
			);
		}

		if (!associationEnd.isOwned())
		{
			return Optional.of(OperationMode.REFERENCE_OUTSIDE_PROJECTION);
		}

		if (this.operationMode == OperationMode.CREATE)
		{
			return Optional.of(OperationMode.CREATE);
		}

		boolean hasNoKeys =
			associationEnd.getMultiplicity().isToMany() &&
			associationEnd
				.getType()
				.getKey()
				.allSatisfy(
					(keyPart) ->
						!keyPart.isReference() &&
						JsonDataTypeValueVisitor.dataTypePropertyIsNullInJson(keyPart.property(), objectNode)
				);
		return hasNoKeys ? Optional.of(OperationMode.CREATE) : Optional.empty();
	}

	protected boolean isBackward(@Nonnull AssociationEnd associationEnd)
	{
		return this.pathHere.equals(Optional.of(associationEnd.getOpposite()));
	}
	// endregion AssociationEnds
}
