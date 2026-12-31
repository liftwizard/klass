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

import java.util.Comparator;
import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrPrimitiveType;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import org.eclipse.collections.api.list.ImmutableList;

enum ColumnOrder
{
	DECLARED,
	KEY_REFERENCE,
	KEY_REFERENCE_TO_SELF,
	KEY,
	REFERENCE,
	SYSTEM_TIME,
	VALID_TIME,
	CREATED_BY,
	CREATED_ON,
	LAST_UPDATED_BY,
	OTHER;

	@Nonnull
	static Comparator<StoredColumn> comparator(@Nonnull StorageResolver storageResolver)
	{
		return Comparator.comparing((column) ->
			ColumnOrder.of(column, storageResolver.findProperty(column), storageResolver.getReferences(column))
		);
	}

	@Nonnull
	private static ColumnOrder of(
		@Nonnull StoredColumn column,
		@Nonnull Optional<AntlrDataTypeProperty<?>> property,
		@Nonnull ImmutableList<StoredReference> references
	)
	{
		if (column.isDeclared())
		{
			return DECLARED;
		}
		if (column.isKey())
		{
			if (references.isEmpty())
			{
				return KEY;
			}
			return references.allSatisfy(StoredReference::isToSelf) ? KEY_REFERENCE_TO_SELF : KEY_REFERENCE;
		}
		if (
			property.map(AntlrDataTypeProperty::isCreatedBy).orElse(false) ||
			references.anySatisfy((reference) -> reference.associationEnd().isCreatedBy())
		)
		{
			return CREATED_BY;
		}
		if (
			property.map(AntlrDataTypeProperty::isLastUpdatedBy).orElse(false) ||
			references.anySatisfy((reference) -> reference.associationEnd().isLastUpdatedBy())
		)
		{
			return LAST_UPDATED_BY;
		}
		if (references.notEmpty())
		{
			return REFERENCE;
		}
		if (column.getType() == AntlrPrimitiveType.TEMPORAL_INSTANT)
		{
			return property.map(AntlrDataTypeProperty::isValid).orElse(false) ? VALID_TIME : SYSTEM_TIME;
		}
		return property.map(AntlrDataTypeProperty::isCreatedOn).orElse(false) ? CREATED_ON : OTHER;
	}
}
