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

package cool.klass.serialization.jackson.jsonview;

/**
 * A Jackson view class that names a Klass projection and class.
 * The json view generator writes one for each projection and one for each service whose class differs from its projection's, and generated resources pass it to {@code @JsonView}.
 * The serializer and the logging filter create the active view class through its public no-argument constructor, and look up the projection by the name it returns.
 */
public interface KlassJsonView
{
	/**
	 * Returns the name of the projection that this view stands for, without its package.
	 */
	String getProjectionName();

	String getClassName();
}
