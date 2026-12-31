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

package cool.klass.model.converter.compiler.phase;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.projection.AntlrProjection;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionReference;
import cool.klass.model.converter.compiler.state.projection.AntlrProjectionReferenceOwner;
import cool.klass.model.meta.grammar.KlassParser.ProjectionReferenceContext;

public class ProjectionReferencePhase
	extends AbstractCompilerPhase
{
	public ProjectionReferencePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterProjectionReference(@Nonnull ProjectionReferenceContext ctx)
	{
		super.enterProjectionReference(ctx);

		AntlrProjectionReferenceOwner owner = this.compilerState.getCompilerWalk().getProjectionReferenceOwner();
		if (owner == null)
		{
			return;
		}

		AntlrProjection projection = this.compilerState
			.getDomainModel()
			.getProjectionByName(ctx.identifier().getText());
		owner.enterProjectionReference(new AntlrProjectionReference(ctx, owner, projection));
	}
}
