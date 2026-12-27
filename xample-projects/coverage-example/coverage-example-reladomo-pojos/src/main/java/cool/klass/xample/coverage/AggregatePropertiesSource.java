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

import java.sql.Timestamp;
import java.time.Instant;

import com.gs.fw.common.mithra.AggregateData;
import com.gs.fw.common.mithra.AggregateList;
import cool.klass.reladomo.utc.infinity.timestamp.UtcInfinityTimestamp;

public class AggregatePropertiesSource
	extends AggregatePropertiesSourceAbstract
{
	public AggregatePropertiesSource(Timestamp system)
	{
		super(system);
		// You must not modify this constructor. Mithra calls this internally.
		// You can call this constructor. You can also add new constructors.
	}

	public AggregatePropertiesSource()
	{
		this(UtcInfinityTimestamp.getDefaultInfinity());
	}

	public long getAggregateCount()
	{
		return this.getTargets().count();
	}

	public boolean isAggregateExists()
	{
		return this.getTargets().count() > 0;
	}

	public boolean isAggregateNotExists()
	{
		return this.getTargets().count() == 0;
	}

	public Instant getAggregateMinimumAddedOn()
	{
		var aggregateList = new AggregateList(this.getTargets().getOperation());
		aggregateList.addAggregateAttribute("min", AggregatePropertiesTargetFinder.addedOn().min());
		AggregateData aggregateData = aggregateList.getAggregateDataAt(0);
		return aggregateData.isAttributeNull("min") ? null : aggregateData.getAttributeAsTimestamp("min").toInstant();
	}

	public Instant getAggregateMaximumAddedOn()
	{
		var aggregateList = new AggregateList(this.getTargets().getOperation());
		aggregateList.addAggregateAttribute("max", AggregatePropertiesTargetFinder.addedOn().max());
		AggregateData aggregateData = aggregateList.getAggregateDataAt(0);
		return aggregateData.isAttributeNull("max") ? null : aggregateData.getAttributeAsTimestamp("max").toInstant();
	}

	public long getAggregateSumOfQuantity()
	{
		var aggregateList = new AggregateList(this.getTargets().getOperation());
		aggregateList.addAggregateAttribute("sum", AggregatePropertiesTargetFinder.quantity().times(1.0).sum());
		AggregateData aggregateData = aggregateList.getAggregateDataAt(0);
		return aggregateData.isAttributeNull("sum") ? 0 : aggregateData.getAttributeAsLong("sum");
	}

	public Double getAggregateAverageQuantity()
	{
		var aggregateList = new AggregateList(this.getTargets().getOperation());
		aggregateList.addAggregateAttribute("average", AggregatePropertiesTargetFinder.quantity().times(1.0).avg());
		AggregateData aggregateData = aggregateList.getAggregateDataAt(0);
		return aggregateData.isAttributeNull("average") ? null : aggregateData.getAttributeAsDouble("average");
	}
}
