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

package cool.klass.reladomo.sample.data;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.EnumerationLiteral;
import cool.klass.model.meta.domain.api.NamedElement;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.property.EnumerationProperty;
import cool.klass.model.meta.domain.api.property.PrimitiveProperty;
import cool.klass.model.meta.domain.api.visitor.DataTypePropertyVisitor;
import org.eclipse.collections.api.RichIterable;
import org.eclipse.collections.api.bag.sorted.MutableSortedBag;
import org.eclipse.collections.api.factory.SortedBags;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.tuple.Pair;

public abstract class AbstractDataTypePropertyVisitor
	implements DataTypePropertyVisitor
{
	private final MutableSortedBag<DataTypeProperty> propertyCounts = SortedBags.mutable.empty(
		AbstractDataTypePropertyVisitor.getDataTypePropertyComparator()
	);

	private Object result;

	private static Comparator<DataTypeProperty> getDataTypePropertyComparator()
	{
		Comparator<DataTypeProperty> byClassifierName = Comparator.comparing((dtp) ->
			dtp.getOwningClassifier().getName()
		);
		return byClassifierName.thenComparing(NamedElement::getName);
	}

	public Object getResult()
	{
		return this.result;
	}

	@Override
	public void visitEnumerationProperty(@Nonnull EnumerationProperty enumerationProperty)
	{
		ImmutableList<EnumerationLiteral> enumerationLiterals = enumerationProperty.getType().getEnumerationLiterals();
		// TODO: Compiler error for enumeration with <2 literals
		this.result = enumerationLiterals.get(this.getIndex() - 1);
	}

	@Override
	public void visitString(@Nonnull PrimitiveProperty primitiveProperty)
	{
		if (primitiveProperty.isForeignKey())
		{
			Pair<AssociationEnd, DataTypeProperty> pair = this.getForeignKeyToMatch(primitiveProperty);
			AssociationEnd associationEnd = pair.getOne();
			DataTypeProperty keyProperty = pair.getTwo();

			// Self-referential associations (like parent -> child in a tree)
			// First record should be null (root node), subsequent records can reference earlier records
			if (associationEnd.getType().equals(primitiveProperty.getOwningClassifier()))
			{
				Integer parentIndex = this.getSelfReferentialParentIndex();
				if (parentIndex == null)
				{
					this.result = null;
				}
				else
				{
					String emoji = keyProperty.isUserId() ? "" : " " + this.getSelfReferentialParentEmoji();
					this.result = String.format(
						"%s %s %d%s",
						associationEnd.getType().getName(),
						keyProperty.getName(),
						parentIndex,
						emoji
					);
				}
				return;
			}

			// The referenced key may itself be a foreign key, so follow the chain to the key whose value is generated from its own name
			while (keyProperty.getKeysMatchingThisForeignKey().size() == 1 && keyProperty.isForeignKeyToAnotherClass())
			{
				pair = keyProperty.getKeysMatchingThisForeignKey().keyValuesView().getOnly();
				associationEnd = pair.getOne();
				keyProperty = pair.getTwo();
			}

			// HTTP headers are ASCII-only per RFC 7230, so skip emoji for userId properties
			// that will be used in Authorization headers
			String emoji = keyProperty.isUserId() ? "" : " " + this.getEmoji();
			this.result = String.format(
				"%s %s %d%s",
				associationEnd.getType().getName(),
				keyProperty.getName(),
				this.getIndex(),
				emoji
			);
		}
		else
		{
			// HTTP headers are ASCII-only per RFC 7230, so skip emoji for userId properties
			String emoji = primitiveProperty.isUserId() ? "" : " " + this.getEmoji();
			this.result = String.format(
				"%s %s %d%s",
				primitiveProperty.getOwningClassifier().getName(),
				primitiveProperty.getName(),
				this.getNumber(primitiveProperty),
				emoji
			);
		}
	}

	/**
	 * Returns the association end and key whose value the foreign key copies.
	 * A String value starts with the name of one class, so a foreign key shared by associations to several classes cannot match them all.
	 */
	private Pair<AssociationEnd, DataTypeProperty> getForeignKeyToMatch(@Nonnull PrimitiveProperty primitiveProperty)
	{
		RichIterable<Pair<AssociationEnd, DataTypeProperty>> pairs = primitiveProperty
			.getKeysMatchingThisForeignKey()
			.keyValuesView();
		RichIterable<String> typeNames = pairs.collect((pair) -> pair.getOne().getType().getName()).toSet();
		if (typeNames.size() > 1)
		{
			// TODO: Generate the same key values for classes that are targets of one shared foreign key
			String message = String.format(
				"Cannot generate sample data for String foreign key '%s', because it is shared by associations to several classes: %s.",
				primitiveProperty,
				typeNames.toSortedList().makeString()
			);
			throw new UnsupportedOperationException(message);
		}
		return pairs.getFirst();
	}

	@Override
	public void visitInteger(@Nonnull PrimitiveProperty primitiveProperty)
	{
		if (primitiveProperty.isForeignKey())
		{
			// Self-referential associations: first record is root (null), subsequent records reference earlier records
			if (AbstractDataTypePropertyVisitor.isSelfReferentialForeignKey(primitiveProperty))
			{
				this.result = this.getSelfReferentialParentIndex();
				return;
			}
			this.result = this.getIndex();
		}
		else
		{
			this.result = this.getNumber(primitiveProperty);
		}
	}

	@Override
	public void visitLong(@Nonnull PrimitiveProperty primitiveProperty)
	{
		if (primitiveProperty.isForeignKey())
		{
			// Self-referential associations: first record is root (null), subsequent records reference earlier records
			if (AbstractDataTypePropertyVisitor.isSelfReferentialForeignKey(primitiveProperty))
			{
				Integer parentIndex = this.getSelfReferentialParentIndex();
				this.result = parentIndex == null ? null : (long) parentIndex;
				return;
			}
			this.result = (long) this.getIndex();
		}
		else if (primitiveProperty.isKey())
		{
			this.result = (long) this.getNumber(primitiveProperty);
		}
		else
		{
			this.result = 100_000_000_000L * this.getNumber(primitiveProperty);
		}
	}

	@Override
	public void visitDouble(@Nonnull PrimitiveProperty primitiveProperty)
	{
		if (primitiveProperty.isForeignKey())
		{
			// Self-referential associations: first record is root (null), subsequent records reference earlier records
			if (AbstractDataTypePropertyVisitor.isSelfReferentialForeignKey(primitiveProperty))
			{
				Integer parentIndex = this.getSelfReferentialParentIndex();
				this.result = parentIndex == null ? null : (double) parentIndex + 0.0123456789;
				return;
			}
			this.result = (double) this.getIndex() + 0.0123456789;
		}
		else
		{
			this.result = (double) this.getNumber(primitiveProperty) + 0.0123456789;
		}
	}

	@Override
	public void visitFloat(@Nonnull PrimitiveProperty primitiveProperty)
	{
		if (primitiveProperty.isForeignKey())
		{
			// Self-referential associations: first record is root (null), subsequent records reference earlier records
			if (AbstractDataTypePropertyVisitor.isSelfReferentialForeignKey(primitiveProperty))
			{
				Integer parentIndex = this.getSelfReferentialParentIndex();
				this.result = parentIndex == null ? null : (float) parentIndex + 0.01234567F;
				return;
			}
			this.result = (float) this.getIndex() + 0.01234567F;
		}
		else
		{
			this.result = (float) this.getNumber(primitiveProperty) + 0.01234567F;
		}
	}

	@Override
	public void visitBoolean(PrimitiveProperty primitiveProperty)
	{
		this.result = this.getBoolean();
	}

	@Override
	public void visitInstant(@Nonnull PrimitiveProperty primitiveProperty)
	{
		if (primitiveProperty.isForeignKey())
		{
			// Self-referential associations: first record is root (null), subsequent records reference earlier records
			if (AbstractDataTypePropertyVisitor.isSelfReferentialForeignKey(primitiveProperty))
			{
				LocalDateTime parentDateTime = this.getSelfReferentialParentLocalDateTime();
				this.result = parentDateTime == null ? null : parentDateTime.toInstant(ZoneOffset.UTC);
				return;
			}
		}
		this.result = this.getUniqueLocalDateTime(primitiveProperty).toInstant(ZoneOffset.UTC);
	}

	@Override
	public void visitLocalDate(@Nonnull PrimitiveProperty primitiveProperty)
	{
		if (primitiveProperty.isForeignKey())
		{
			// Self-referential associations: first record is root (null), subsequent records reference earlier records
			if (AbstractDataTypePropertyVisitor.isSelfReferentialForeignKey(primitiveProperty))
			{
				LocalDateTime parentDateTime = this.getSelfReferentialParentLocalDateTime();
				this.result = parentDateTime == null ? null : parentDateTime.toLocalDate();
				return;
			}
		}
		this.result = this.getUniqueLocalDateTime(primitiveProperty).toLocalDate();
	}

	@Override
	public void visitTemporalInstant(PrimitiveProperty primitiveProperty)
	{
		throw new UnsupportedOperationException(
			this.getClass().getSimpleName() + ".visitTemporalInstant() not implemented yet"
		);
	}

	@Override
	public void visitTemporalRange(@Nonnull PrimitiveProperty primitiveProperty)
	{
		if (!primitiveProperty.isSystem())
		{
			throw new AssertionError();
		}
	}

	protected abstract boolean getBoolean();

	@Nonnull
	protected abstract String getEmoji();

	protected abstract int getIndex();

	/**
	 * Returns the parent index for self-referential FK values.
	 * Return null to create a root node (no parent), or return
	 * an index to create a child node referencing that index's record.
	 *
	 * <p>This enables generating tree structures where the first record
	 * is a root (null parent) and subsequent records can reference
	 * earlier records as parents.
	 */
	protected abstract Integer getSelfReferentialParentIndex();

	/**
	 * Returns the LocalDateTime to use for self-referential FK Instant/LocalDate values.
	 * This should return the parent record's LocalDateTime when creating a child node.
	 * Return null if this visitor creates root nodes (no parent).
	 */
	protected abstract LocalDateTime getSelfReferentialParentLocalDateTime();

	/**
	 * Returns the emoji that ends the parent record's String key, so a self-referential String foreign key matches it.
	 */
	@Nonnull
	protected abstract String getSelfReferentialParentEmoji();

	@Nonnull
	protected abstract LocalDateTime getLocalDateTime();

	/**
	 * Returns whether any association that uses this foreign key points at the property's own class, like the parent id of a tree node.
	 * Such a key is left null in the first record and points at the first record in the second, so no record is its own parent.
	 */
	static boolean isSelfReferentialForeignKey(@Nonnull DataTypeProperty dataTypeProperty)
	{
		return dataTypeProperty
			.getKeysMatchingThisForeignKey()
			.keysView()
			.anySatisfy((associationEnd) -> associationEnd.getType().equals(dataTypeProperty.getOwningClassifier()));
	}

	private LocalDateTime getUniqueLocalDateTime(@Nonnull PrimitiveProperty primitiveProperty)
	{
		if (primitiveProperty.isForeignKey())
		{
			return this.getLocalDateTime();
		}

		int occurrences = this.propertyCounts.occurrencesOf(primitiveProperty);
		return this.getLocalDateTime().plus(occurrences, ChronoUnit.YEARS);
	}

	private int getNumber(DataTypeProperty dataTypeProperty)
	{
		int occurrences = this.propertyCounts.addOccurrences(dataTypeProperty, 1);
		int oldOccurrences = occurrences - 1;
		return oldOccurrences * 2 + this.getIndex();
	}
}
