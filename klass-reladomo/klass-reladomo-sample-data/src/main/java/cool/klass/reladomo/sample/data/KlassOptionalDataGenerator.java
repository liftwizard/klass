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

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.data.store.DataStore;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;

public class KlassOptionalDataGenerator
	extends AbstractKlassDataGenerator
{
	private final OptionalDataTypePropertyVisitor visitor = new OptionalDataTypePropertyVisitor();

	protected KlassOptionalDataGenerator(@Nonnull DataStore dataStore)
	{
		super(dataStore);
	}

	@Override
	protected Object getNonNullValue(@Nonnull DataTypeProperty dataTypeProperty)
	{
		dataTypeProperty.visit(this.visitor);
		return this.visitor.getResult();
	}

	@Override
	protected void generateIfRequired(
		Object persistentInstance,
		@Nonnull Klass klass,
		@Nonnull DataTypeProperty dataTypeProperty
	)
	{
		// A foreign key to the property's own class is optional, and is the only link from this record to the first one
		if (
			!dataTypeProperty.isRequired() &&
			!AbstractDataTypePropertyVisitor.isSelfReferentialForeignKey(dataTypeProperty)
		)
		{
			return;
		}

		this.generate(persistentInstance, klass, dataTypeProperty);
	}

	@Override
	protected boolean generatesOptional()
	{
		return false;
	}

	@Nonnull
	@Override
	protected Optional<Object> findReferencedInstance(@Nonnull AssociationEnd associationEnd)
	{
		ImmutableList<Object> instances = Lists.immutable.withAll(this.dataStore.findAll(associationEnd.getType()));
		return associationEnd.isToSelf() ? instances.getFirstOptional() : instances.getLastOptional();
	}
}
