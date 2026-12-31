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

import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.OverridingMethodsMustInvokeSuper;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.property.AntlrAggregation;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.value.AntlrAssociationEndReference;
import cool.klass.model.converter.compiler.state.value.AntlrDataTypePropertyReference;
import cool.klass.model.meta.domain.api.property.AggregateFunction;
import cool.klass.model.meta.grammar.KlassParser.AggregationContext;
import cool.klass.model.meta.grammar.KlassParser.DataTypePropertyReferenceContext;

public class AggregationPhase
	extends AbstractCompilerPhase
{
	public AggregationPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	@OverridingMethodsMustInvokeSuper
	public void enterAggregation(@Nonnull AggregationContext ctx)
	{
		super.enterAggregation(ctx);

		AntlrDataTypeProperty<?> dataTypeProperty = this.compilerState.getCompilerWalk().getDataTypeProperty();
		String associationEndName = ctx.associationEndReference().getText();
		AntlrAssociationEnd associationEnd =
			this.compilerState.getCompilerWalk().getClassifier() instanceof AntlrClass owningClass ?
				owningClass.getAssociationEndByName(associationEndName) :
				AntlrAssociationEnd.NOT_FOUND;
		Optional<DataTypePropertyReferenceContext> dataTypePropertyReference = Optional.ofNullable(
			ctx.dataTypePropertyReference()
		);
		Optional<AntlrDataTypePropertyReference> aggregatedPropertyReference = dataTypePropertyReference.map(
			(reference) ->
				new AntlrDataTypePropertyReference(
					reference,
					dataTypeProperty,
					associationEnd.getType().getDataTypePropertyByName(reference.getText())
				)
		);
		var aggregation = new AntlrAggregation(
			ctx,
			dataTypeProperty,
			AggregateFunction.byPrettyName(ctx.aggregateFunction().getText()),
			new AntlrAssociationEndReference(ctx.associationEndReference(), dataTypeProperty, associationEnd),
			aggregatedPropertyReference
		);
		dataTypeProperty.enterAggregation(aggregation);
	}
}
