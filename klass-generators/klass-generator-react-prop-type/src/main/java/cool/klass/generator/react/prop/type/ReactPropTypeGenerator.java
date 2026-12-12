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

package cool.klass.generator.react.prop.type;

import java.nio.file.Path;

import javax.annotation.Nonnull;

import cool.klass.generator.file.AbstractFileGenerator;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.projection.Projection;

public class ReactPropTypeGenerator
	extends AbstractFileGenerator
{
	public ReactPropTypeGenerator(@Nonnull DomainModel domainModel)
	{
		super(domainModel);
	}

	public void writePropTypes(@Nonnull Path outputPath)
	{
		for (Projection projection : this.domainModel.getProjections())
		{
			this.writeFile(
				outputPath,
				projection.getPackageName() + ".react.proptype",
				projection.getName() + ".js",
				this.getPropTypeSourceCode(projection)
			);
		}
	}

	private String getPropTypeSourceCode(@Nonnull Projection projection)
	{
		var visitor = new PropTypeSourceCodeProjectionVisitor(projection, 0);
		projection.visit(visitor);
		return visitor.getResult();
	}
}
