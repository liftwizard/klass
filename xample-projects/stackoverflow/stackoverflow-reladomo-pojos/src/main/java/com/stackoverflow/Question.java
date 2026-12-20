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

package com.stackoverflow;

import java.sql.Timestamp;
import java.time.Instant;

import cool.klass.reladomo.utc.infinity.timestamp.UtcInfinityTimestamp;

public class Question
	extends QuestionAbstract
{
	public Question(Timestamp system)
	{
		super(system);
		// You must not modify this constructor. Mithra calls this internally.
		// You can call this constructor. You can also add new constructors.
	}

	public Question()
	{
		this(UtcInfinityTimestamp.getDefaultInfinity());
	}

	public long getNumberOfVotes()
	{
		// The database computes this property in a view, where an object that is not in the database yet has no row.
		QuestionAggregates aggregates = this.getAggregates();
		return aggregates == null ? 0 : aggregates.getNumberOfVotes();
	}

	public boolean isHasVotes()
	{
		// The database computes this property in a view, where an object that is not in the database yet has no row.
		QuestionAggregates aggregates = this.getAggregates();
		return aggregates == null ? false : aggregates.isHasVotes();
	}

	public Instant getFirstVotedOn()
	{
		// The database computes this property in a view, where min of no rows is null.
		QuestionAggregates aggregates = this.getAggregates();
		if (aggregates == null || aggregates.isFirstVotedOnNull())
		{
			return null;
		}
		return aggregates.getFirstVotedOn().toInstant();
	}

	public Instant getLastVotedOn()
	{
		// The database computes this property in a view, where max of no rows is null.
		QuestionAggregates aggregates = this.getAggregates();
		if (aggregates == null || aggregates.isLastVotedOnNull())
		{
			return null;
		}
		return aggregates.getLastVotedOn().toInstant();
	}

	public boolean isHasNoAnswers()
	{
		// The database computes this property in a view, where an object that is not in the database yet has no row.
		QuestionAggregates aggregates = this.getAggregates();
		return aggregates == null ? true : aggregates.isHasNoAnswers();
	}

	public long getTotalAnswerScore()
	{
		// The database computes this property in a view, where an object that is not in the database yet has no row.
		QuestionAggregates aggregates = this.getAggregates();
		return aggregates == null ? 0 : aggregates.getTotalAnswerScore();
	}

	public Double getAverageAnswerScore()
	{
		// The database computes this property in a view, where average of no rows is null.
		QuestionAggregates aggregates = this.getAggregates();
		if (aggregates == null || aggregates.isAverageAnswerScoreNull())
		{
			return null;
		}
		return aggregates.getAverageAnswerScore();
	}
}
