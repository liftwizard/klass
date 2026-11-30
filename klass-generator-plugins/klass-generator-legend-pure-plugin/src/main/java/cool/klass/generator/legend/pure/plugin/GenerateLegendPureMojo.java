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

package cool.klass.generator.legend.pure.plugin;

import java.io.File;
import java.util.Optional;

import cool.klass.generator.legend.pure.LegendPureGenerator;
import cool.klass.generator.plugin.AbstractGenerateMojo;
import cool.klass.model.meta.domain.api.DomainModel;
import org.apache.maven.model.Resource;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;

@Mojo(
	name = "generate-legend-pure",
	defaultPhase = LifecyclePhase.GENERATE_RESOURCES,
	threadSafe = true,
	requiresDependencyResolution = ResolutionScope.RUNTIME
)
public class GenerateLegendPureMojo
	extends AbstractGenerateMojo
{
	@Parameter(
		property = "outputDirectory",
		defaultValue = "${project.build.directory}/generated-resources/legend-pure"
	)
	private File outputDirectory;

	@Parameter(property = "applicationName", required = true)
	private String applicationName;

	@Parameter(property = "rootPackageName", required = true)
	private String rootPackageName;

	@Override
	protected InputSource getInputSource()
	{
		return InputSource.CLASSPATH;
	}

	@Override
	public void execute()
		throws MojoExecutionException
	{
		boolean wasGenerated = this.executeWithCaching(this.outputDirectory, () ->
		{
			DomainModel domainModel = this.getDomainModel();
			var generator = new LegendPureGenerator(domainModel, this.rootPackageName, this.applicationName);
			Optional<String> unsupportedAssociationsMessage = generator.findUnsupportedAssociationsMessage();
			if (unsupportedAssociationsMessage.isPresent())
			{
				throw new MojoExecutionException(unsupportedAssociationsMessage.get());
			}
			generator.writeLegendPureFile(this.outputDirectory.toPath());
			return null;
		});

		if (wasGenerated)
		{
			this.getLog().info("Generated Legend Pure in: " + this.outputDirectory.getPath());
		}

		var resource = new Resource();
		resource.setDirectory(this.outputDirectory.getAbsolutePath());
		this.mavenProject.addResource(resource);
	}
}
