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

package cool.klass.model.converter.compiler.state.criteria;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.Conjunction;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.Disjunction;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.EdgePoint;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.Operand;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.OrderedOperator;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.SymmetricOperator;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey.Text;
import cool.klass.model.converter.compiler.state.value.AntlrExpressionValue;
import org.eclipse.collections.api.factory.Sets;
import org.eclipse.collections.api.set.ImmutableSet;

/**
 * Builds the {@link CriteriaEquivalenceKey} of one association's relationship.
 * Each visitor builds the key of the one criteria it visits, and visits the terms of {@code &&} and {@code ||} with new visitors.
 */
final class EquivalenceKeyCriteriaVisitor
	implements AntlrCriteriaVisitor
{
	@Nonnull
	private final AntlrClass sourceType;

	@Nonnull
	private final AntlrClass targetType;

	private Optional<CriteriaEquivalenceKey> key;

	private EquivalenceKeyCriteriaVisitor(@Nonnull AntlrClass sourceType, @Nonnull AntlrClass targetType)
	{
		this.sourceType = sourceType;
		this.targetType = targetType;
	}

	/**
	 * Empty when the criteria refers to a member that did not resolve, which is already reported as its own error.
	 */
	static Optional<CriteriaEquivalenceKey> getKey(
		@Nonnull AntlrCriteria criteria,
		@Nonnull AntlrClass sourceType,
		@Nonnull AntlrClass targetType
	)
	{
		var visitor = new EquivalenceKeyCriteriaVisitor(sourceType, targetType);
		criteria.visit(visitor);
		return Objects.requireNonNull(visitor.key);
	}

	@Override
	public void visitAll(@Nonnull AllAntlrCriteria allCriteria)
	{
		this.key = Optional.of(new Text(allCriteria.getElementContext().getText()));
	}

	@Override
	public void visitNative(@Nonnull NativeAntlrCriteria nativeCriteria)
	{
		this.key = Optional.of(new Text(nativeCriteria.getElementContext().getText()));
	}

	@Override
	public void visitAnd(@Nonnull AntlrAndCriteria andCriteria)
	{
		Optional<ImmutableSet<CriteriaEquivalenceKey>> termKeys = this.getTermKeys(andCriteria, (termKey) ->
			termKey instanceof Conjunction conjunction ? conjunction.terms() : Sets.immutable.with(termKey)
		);
		this.key = termKeys.map(Conjunction::new);
	}

	@Override
	public void visitOr(@Nonnull AntlrOrCriteria orCriteria)
	{
		Optional<ImmutableSet<CriteriaEquivalenceKey>> termKeys = this.getTermKeys(orCriteria, (termKey) ->
			termKey instanceof Disjunction disjunction ? disjunction.terms() : Sets.immutable.with(termKey)
		);
		this.key = termKeys.map(Disjunction::new);
	}

	/**
	 * {@code ==} and {@code !=} are symmetric, so their operands are unordered.
	 */
	@Override
	public void visitOperator(@Nonnull OperatorAntlrCriteria operatorCriteria)
	{
		String operator = operatorCriteria.getOperator().getOperatorText();
		boolean isSymmetric = "==".equals(operator) || "!=".equals(operator);
		this.key = this.getOperand(operatorCriteria.getSourceValue()).flatMap((source) ->
			this.getOperand(operatorCriteria.getTargetValue()).map((target) ->
				isSymmetric ?
					new SymmetricOperator(operator, Sets.immutable.with(source, target)) :
					new OrderedOperator(operator, source, target)
			)
		);
	}

	@Override
	public void visitEdgePoint(@Nonnull EdgePointAntlrCriteria edgePointCriteria)
	{
		this.key = this.getOperand(edgePointCriteria.getMemberExpressionValue()).map(EdgePoint::new);
	}

	/**
	 * Flattens nested criteria of the same kind, like {@code (A && B) && C}, into one unordered set of terms.
	 *
	 * @param getTerms the terms of a key of the same kind as the binary criteria, or the key itself as the only term
	 */
	private Optional<ImmutableSet<CriteriaEquivalenceKey>> getTermKeys(
		AntlrBinaryCriteria binaryCriteria,
		Function<CriteriaEquivalenceKey, ImmutableSet<CriteriaEquivalenceKey>> getTerms
	)
	{
		return this.getTermKey(binaryCriteria.getLeft()).flatMap((leftKey) ->
			this.getTermKey(binaryCriteria.getRight()).map((rightKey) ->
				getTerms.apply(leftKey).union(getTerms.apply(rightKey))
			)
		);
	}

	private Optional<CriteriaEquivalenceKey> getTermKey(AntlrCriteria criteria)
	{
		return EquivalenceKeyCriteriaVisitor.getKey(criteria, this.sourceType, this.targetType);
	}

	private Optional<Operand> getOperand(AntlrExpressionValue expressionValue)
	{
		var visitor = new EquivalenceKeyExpressionValueVisitor(this.sourceType, this.targetType);
		expressionValue.visit(visitor);
		return visitor.getOperand();
	}
}
