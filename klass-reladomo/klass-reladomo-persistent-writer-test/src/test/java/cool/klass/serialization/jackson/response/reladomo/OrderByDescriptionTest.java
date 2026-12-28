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

package cool.klass.serialization.jackson.response.reladomo;

import java.util.List;

import com.gs.fw.common.mithra.finder.orderby.OrderBy;
import cool.klass.xample.coverage.PropertiesRequiredFinder;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderByDescriptionTest
{
	@Test
	void describesTheAttributeAndDirection()
	{
		List<String> descriptions = List.of(
			OrderByDescription.describe(PropertiesRequiredFinder.requiredString().descendingOrderBy()),
			OrderByDescription.describe(PropertiesRequiredFinder.requiredString().ascendingOrderBy()),
			OrderByDescription.describe(PropertiesRequiredFinder.systemFrom().descendingOrderBy()),
			OrderByDescription.describe(PropertiesRequiredFinder.requiredInteger().ascendingOrderBy())
		);

		assertThat(descriptions).isEqualTo(
			List.of(
				"cool/klass/xample/coverage/PropertiesRequired.requiredString descending",
				"cool/klass/xample/coverage/PropertiesRequired.requiredString ascending",
				"cool/klass/xample/coverage/PropertiesRequired.systemFrom descending",
				"cool/klass/xample/coverage/PropertiesRequired.requiredInteger ascending"
			)
		);
	}

	@Test
	void rejectsAnOrderByOverSeveralAttributes()
	{
		OrderBy chained = PropertiesRequiredFinder.requiredString()
			.ascendingOrderBy()
			.and(PropertiesRequiredFinder.requiredInteger().descendingOrderBy());

		assertThatThrownBy(() -> OrderByDescription.describe(chained))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage(
				"Expected an order by of a single attribute but got com.gs.fw.common.mithra.finder.orderby.ChainedOrderBy"
			);
	}
}
