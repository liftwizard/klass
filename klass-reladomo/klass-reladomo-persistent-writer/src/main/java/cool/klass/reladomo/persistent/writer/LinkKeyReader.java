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

package cool.klass.reladomo.persistent.writer;

import java.util.LinkedHashMap;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.databind.JsonNode;
import cool.klass.deserializer.json.JsonKeyReader;
import cool.klass.deserializer.json.RequiredPropertiesValidator;
import cool.klass.model.meta.domain.api.KeyPart;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import org.eclipse.collections.api.map.MapIterable;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

final class LinkKeyReader
{
	private LinkKeyReader()
	{
		throw new AssertionError("Suppress default constructor for noninstantiability");
	}

	@Nonnull
	static MapIterable<KeyPart, Object> readKeys(@Nonnull AssociationEnd associationEnd, @Nonnull JsonNode incomingLink)
	{
		MutableOrderedMap<KeyPart, Object> result = OrderedMapAdapter.adapt(new LinkedHashMap<>());
		for (KeyPart keyPart : associationEnd.getType().getKey())
		{
			Object key = JsonKeyReader.readKey(keyPart, incomingLink).orElseThrow(() ->
			{
				String error = String.format(
					"Expected value for key property '%s' of association end '%s' but value was null. %s must run first, and its errors must stop the request.",
					keyPart,
					associationEnd,
					RequiredPropertiesValidator.class.getCanonicalName()
				);
				return new AssertionError(error);
			});
			result.put(keyPart, key);
		}
		return result.asUnmodifiable();
	}
}
