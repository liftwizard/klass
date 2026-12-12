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

import java.util.Optional;

import javax.annotation.Nonnull;

import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.set.ImmutableSet;

/**
 * An immutable value describing what a relationship's criteria means, so two criteria that join the same rows have equal keys.
 * The compiler state classes keep identity equality because they are used as keys in maps of parse tree contexts, so the comparison lives in this separate value instead of in {@code equals()}.
 * Operands compare by the end of the association they start from, the association ends they navigate, and the property they resolve to, not by how they are spelled.
 * The operands of {@code ==} and {@code !=} are unordered, and the terms of {@code &&} and {@code ||} are flattened and unordered.
 */
public sealed interface CriteriaEquivalenceKey
{
	/**
	 * The key for a relationship's criteria, or empty when the criteria refers to something that did not resolve, which is already reported as its own error.
	 */
	static Optional<CriteriaEquivalenceKey> of(
		@Nonnull AntlrCriteria criteria,
		@Nonnull AntlrClass sourceType,
		@Nonnull AntlrClass targetType
	)
	{
		return EquivalenceKeyCriteriaVisitor.getKey(criteria, sourceType, targetType);
	}

	record Conjunction(ImmutableSet<CriteriaEquivalenceKey> terms)
		implements CriteriaEquivalenceKey
	{
	}

	record Disjunction(ImmutableSet<CriteriaEquivalenceKey> terms)
		implements CriteriaEquivalenceKey
	{
	}

	record SymmetricOperator(String operator, ImmutableSet<Operand> operands)
		implements CriteriaEquivalenceKey
	{
	}

	record OrderedOperator(String operator, Operand source, Operand target)
		implements CriteriaEquivalenceKey
	{
	}

	record EdgePoint(Operand operand)
		implements CriteriaEquivalenceKey
	{
	}

	record Text(String text)
		implements CriteriaEquivalenceKey
	{
	}

	sealed interface Operand
	{
	}

	enum AssociationSide
	{
		SOURCE,
		TARGET,
	}

	record MemberOperand(
		AssociationSide side,
		ImmutableList<AntlrAssociationEnd> associationEnds,
		AntlrDataTypeProperty<?> property
	)
		implements Operand
	{
	}

	record TextOperand(String text)
		implements Operand
	{
	}
}
