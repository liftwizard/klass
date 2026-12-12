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

package cool.klass.generator.file;

import java.util.Objects;

import javax.annotation.Nonnull;

import cool.klass.model.meta.domain.api.DomainModel;

/**
 * A generator that turns a domain model into the files of one application.
 * It holds the root package name and the application name, which the generated packages and classes are named after.
 */
public abstract class AbstractKlassApplicationGenerator
	extends AbstractFileGenerator
{
	@Nonnull
	protected final String rootPackageName;

	@Nonnull
	protected final String applicationName;

	protected AbstractKlassApplicationGenerator(
		@Nonnull DomainModel domainModel,
		@Nonnull String rootPackageName,
		@Nonnull String applicationName
	)
	{
		super(domainModel);
		this.rootPackageName = Objects.requireNonNull(rootPackageName);
		this.applicationName = Objects.requireNonNull(applicationName);
	}
}
