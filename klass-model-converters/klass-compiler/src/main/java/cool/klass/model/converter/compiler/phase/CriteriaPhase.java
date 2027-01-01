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

import java.util.function.Function;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.IAntlrElement;
import cool.klass.model.converter.compiler.state.criteria.AllAntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrAndCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrBinaryCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteriaOwner;
import cool.klass.model.converter.compiler.state.criteria.AntlrOrCriteria;
import cool.klass.model.converter.compiler.state.criteria.EdgePointAntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.NativeAntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.OperatorAntlrCriteria;
import cool.klass.model.converter.compiler.state.operator.AntlrEqualityOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrInOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrInequalityOperator;
import cool.klass.model.converter.compiler.state.operator.AntlrStringOperator;
import cool.klass.model.meta.grammar.KlassParser.CriteriaAllContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaEdgePointContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionAndContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaExpressionOrContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaNativeContext;
import cool.klass.model.meta.grammar.KlassParser.CriteriaOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.EqualityOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.InOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.InequalityOperatorContext;
import cool.klass.model.meta.grammar.KlassParser.StringOperatorContext;
import org.eclipse.collections.api.factory.Stacks;
import org.eclipse.collections.api.stack.MutableStack;

public class CriteriaPhase
	extends AbstractCompilerPhase
{
	private final MutableStack<IAntlrElement> expressionValueOwners = Stacks.mutable.empty();

	public CriteriaPhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Override
	public void enterCriteriaExpressionAnd(@Nonnull CriteriaExpressionAndContext ctx)
	{
		super.enterCriteriaExpressionAnd(ctx);
		this.enterCriteriaElement((owner) -> new AntlrAndCriteria(ctx, owner), true);
	}

	@Override
	public void exitCriteriaExpressionAnd(@Nonnull CriteriaExpressionAndContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitCriteriaExpressionAnd(ctx);
	}

	@Override
	public void enterCriteriaExpressionOr(@Nonnull CriteriaExpressionOrContext ctx)
	{
		super.enterCriteriaExpressionOr(ctx);
		this.enterCriteriaElement((owner) -> new AntlrOrCriteria(ctx, owner), true);
	}

	@Override
	public void exitCriteriaExpressionOr(@Nonnull CriteriaExpressionOrContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitCriteriaExpressionOr(ctx);
	}

	@Override
	public void enterCriteriaAll(@Nonnull CriteriaAllContext ctx)
	{
		super.enterCriteriaAll(ctx);
		this.enterCriteriaElement((owner) -> new AllAntlrCriteria(ctx, owner), false);
	}

	@Override
	public void enterCriteriaNative(@Nonnull CriteriaNativeContext ctx)
	{
		super.enterCriteriaNative(ctx);
		this.enterCriteriaElement((owner) -> new NativeAntlrCriteria(ctx, owner), false);
	}

	@Override
	public void enterCriteriaEdgePoint(@Nonnull CriteriaEdgePointContext ctx)
	{
		super.enterCriteriaEdgePoint(ctx);
		this.enterCriteriaElement((owner) -> new EdgePointAntlrCriteria(ctx, owner), true);
	}

	@Override
	public void exitCriteriaEdgePoint(@Nonnull CriteriaEdgePointContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitCriteriaEdgePoint(ctx);
	}

	@Override
	public void enterCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
	{
		super.enterCriteriaOperator(ctx);
		this.enterCriteriaElement((owner) -> new OperatorAntlrCriteria(ctx, owner), true);
	}

	@Override
	public void exitCriteriaOperator(@Nonnull CriteriaOperatorContext ctx)
	{
		this.expressionValueOwners.pop();
		super.exitCriteriaOperator(ctx);
	}

	@Override
	public void enterEqualityOperator(@Nonnull EqualityOperatorContext ctx)
	{
		super.enterEqualityOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrEqualityOperator(ctx, ctx.getText(), criteria));
	}

	@Override
	public void enterInequalityOperator(@Nonnull InequalityOperatorContext ctx)
	{
		super.enterInequalityOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrInequalityOperator(ctx, ctx.getText(), criteria));
	}

	@Override
	public void enterInOperator(@Nonnull InOperatorContext ctx)
	{
		super.enterInOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrInOperator(ctx, ctx.getText(), criteria));
	}

	@Override
	public void enterStringOperator(@Nonnull StringOperatorContext ctx)
	{
		super.enterStringOperator(ctx);
		OperatorAntlrCriteria criteria = this.getOperatorCriteria();
		criteria.enterOperator(new AntlrStringOperator(ctx, ctx.getText(), criteria));
	}

	private void enterCriteriaElement(
		@Nonnull Function<IAntlrElement, AntlrCriteria> criteriaFactory,
		boolean ownsChildren
	)
	{
		IAntlrElement owner = this.getOwner();
		AntlrCriteria criteria = criteriaFactory.apply(owner);
		this.compilerState.getDomainModel().enterCriteria(criteria);
		if (owner instanceof AntlrBinaryCriteria binaryCriteria)
		{
			if (binaryCriteria.getLeft() == null)
			{
				binaryCriteria.setLeft(criteria);
			}
			else
			{
				binaryCriteria.setRight(criteria);
			}
		}
		else
		{
			((AntlrCriteriaOwner) owner).setCriteria(criteria);
		}

		if (ownsChildren)
		{
			this.expressionValueOwners.push(criteria);
		}
	}

	@Nullable
	private IAntlrElement getOwner()
	{
		return this.expressionValueOwners.isEmpty() ?
			this.compilerState.getCompilerWalk().getCriteriaOwner() :
			this.expressionValueOwners.peek();
	}

	@Nonnull
	private OperatorAntlrCriteria getOperatorCriteria()
	{
		return (OperatorAntlrCriteria) this.getOwner();
	}
}
