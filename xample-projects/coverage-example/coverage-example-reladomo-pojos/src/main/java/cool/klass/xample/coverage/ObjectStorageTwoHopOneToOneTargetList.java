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

package cool.klass.xample.coverage;

import java.util.Collection;

import com.gs.fw.finder.Operation;

public class ObjectStorageTwoHopOneToOneTargetList
	extends ObjectStorageTwoHopOneToOneTargetListAbstract
{
	public ObjectStorageTwoHopOneToOneTargetList()
	{
	}

	public ObjectStorageTwoHopOneToOneTargetList(int initialSize)
	{
		super(initialSize);
	}

	public ObjectStorageTwoHopOneToOneTargetList(Collection c)
	{
		super(c);
	}

	public ObjectStorageTwoHopOneToOneTargetList(Operation operation)
	{
		super(operation);
	}
}
