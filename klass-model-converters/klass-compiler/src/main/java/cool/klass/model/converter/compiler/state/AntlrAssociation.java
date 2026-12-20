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

package cool.klass.model.converter.compiler.state;

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteria;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteriaVisitor;
import cool.klass.model.converter.compiler.state.criteria.CriteriaEquivalenceKey;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.meta.domain.AssociationImpl.AssociationBuilder;
import cool.klass.model.meta.domain.criteria.AbstractCriteria.AbstractCriteriaBuilder;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.grammar.KlassParser.AssociationBlockContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.MutableOrderedMap;
import org.eclipse.collections.impl.map.ordered.mutable.OrderedMapAdapter;

public class AntlrAssociation
	extends AntlrPackageableElement
	implements AntlrTopLevelElement
{
	private static final Converter<String, String> LOWER_CAMEL_TO_UPPER_CAMEL = CaseFormat.LOWER_CAMEL.converterTo(
		CaseFormat.UPPER_CAMEL
	);

	private static final Converter<String, String> UPPER_TO_LOWER_CAMEL = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.LOWER_CAMEL
	);

	// <editor-fold desc="AMBIGUOUS">
	public static final AntlrAssociation AMBIGUOUS = new AntlrAssociation(
		new AssociationDeclarationContext(AMBIGUOUS_PARENT, -1),
		AntlrCompilationUnit.AMBIGUOUS,
		-1,
		AMBIGUOUS_IDENTIFIER_CONTEXT
	)
	{
		@Override
		public void enterAssociationEnd(@Nonnull AntlrAssociationEnd associationEnd)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".enterAssociationEnd() not implemented yet"
			);
		}
	};
	// </editor-fold>

	// <editor-fold desc="NOT_FOUND">
	public static final AntlrAssociation NOT_FOUND = new AntlrAssociation(
		new AssociationDeclarationContext(NOT_FOUND_PARENT, -1),
		AntlrCompilationUnit.NOT_FOUND,
		-1,
		NOT_FOUND_IDENTIFIER_CONTEXT
	)
	{
		@Override
		public void enterAssociationEnd(@Nonnull AntlrAssociationEnd associationEnd)
		{
			throw new UnsupportedOperationException(
				this.getClass().getSimpleName() + ".enterAssociationEnd() not implemented yet"
			);
		}
	};
	// </editor-fold>

	private final MutableList<AntlrAssociationEnd> associationEnds = Lists.mutable.empty();
	private final MutableOrderedMap<AssociationEndContext, AntlrAssociationEnd> associationEndsByContext =
		OrderedMapAdapter.adapt(new LinkedHashMap<>());

	private AntlrRelationship relationship;

	private AssociationBuilder associationBuilder;

	public AntlrAssociation(
		@Nonnull AssociationDeclarationContext elementContext,
		@Nonnull AntlrCompilationUnit compilationUnitState,
		int ordinal,
		@Nonnull IdentifierContext nameContext
	)
	{
		super(elementContext, compilationUnitState, ordinal, nameContext);
	}

	public void visitCriteria(AntlrCriteriaVisitor criteriaVisitor)
	{
		if (this.relationship == null)
		{
			return;
		}
		this.relationship.getCriteria().visit(criteriaVisitor);
	}

	@Nonnull
	@Override
	public AssociationDeclarationContext getElementContext()
	{
		return (AssociationDeclarationContext) this.elementContext;
	}

	@Override
	public AssociationBlockContext getBlockContext()
	{
		return this.getElementContext().associationBlock();
	}

	public MutableList<AntlrAssociationEnd> getAssociationEnds()
	{
		return this.associationEnds.asUnmodifiable();
	}

	public int getNumAssociationEnds()
	{
		return this.associationEnds.size();
	}

	public AntlrAssociationEnd getAssociationEndByContext(AssociationEndContext ctx)
	{
		return this.associationEndsByContext.get(ctx);
	}

	public void enterAssociationEnd(@Nonnull AntlrAssociationEnd associationEnd)
	{
		AntlrAssociationEnd duplicate = this.associationEndsByContext.put(
			associationEnd.getElementContext(),
			associationEnd
		);
		if (duplicate != null)
		{
			throw new AssertionError();
		}

		this.associationEnds.add(associationEnd);
	}

	public void exitAssociationDeclaration()
	{
		int numAssociationEnds = this.associationEnds.size();
		if (numAssociationEnds != 2)
		{
			throw new AssertionError(numAssociationEnds);
		}

		AntlrClass sourceType = this.getSourceEnd().getType();
		AntlrClass targetType = this.getTargetEnd().getType();

		this.getSourceEnd().setOpposite(this.getTargetEnd());
		this.getTargetEnd().setOpposite(this.getSourceEnd());

		this.getSourceEnd().setOwningClass(targetType);
		this.getTargetEnd().setOwningClass(sourceType);

		if (!sourceType.isError())
		{
			sourceType.enterAssociationEnd(this.getTargetEnd());
		}

		if (!targetType.isError())
		{
			targetType.enterAssociationEnd(this.getSourceEnd());
		}
	}

	public AssociationBuilder build()
	{
		if (this.associationBuilder != null)
		{
			throw new IllegalStateException();
		}

		int numAssociationEnds = this.associationEnds.size();
		if (numAssociationEnds != 2)
		{
			throw new AssertionError(numAssociationEnds);
		}

		this.associationBuilder = new AssociationBuilder(
			(AssociationDeclarationContext) this.elementContext,
			this.getMacroElementBuilder(),
			this.getSourceCodeBuilder(),
			this.ordinal,
			this.getNameContext(),
			this.getPackageName()
		);

		ImmutableList<AssociationEndBuilder> associationEndBuilders = this.associationEnds
			.collect(AntlrAssociationEnd::build)
			.toImmutable();

		this.associationBuilder.setAssociationEndBuilders(associationEndBuilders);

		AbstractCriteriaBuilder<?> criteriaBuilder = this.relationship.getCriteria().build();
		this.associationBuilder.setCriteriaBuilder(criteriaBuilder);

		return this.associationBuilder;
	}

	@Nonnull
	@Override
	public AssociationBuilder getElementBuilder()
	{
		return this.associationBuilder;
	}

	@Override
	public void reportErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		int numAssociationEnds = this.associationEnds.size();
		if (numAssociationEnds != 2)
		{
			String message = String.format(
				"Association '%s' should have 2 ends. Found %d",
				this.getName(),
				numAssociationEnds
			);
			compilerAnnotationHolder.add("ERR_ASO_END", message, this);
			return;
		}

		if (this.getSourceEnd().isOwned() && this.getTargetEnd().isOwned())
		{
			String message = String.format(
				"Both association ends are owned in '%s'. At most one end may be owned.",
				this.getName()
			);
			AntlrModifier sourceOwnedModifier = this.getSourceEnd().getModifiers().detect(AntlrModifier::isOwned);
			AntlrModifier targetOwnedModifier = this.getTargetEnd().getModifiers().detect(AntlrModifier::isOwned);

			compilerAnnotationHolder.add(
				"ERR_ASO_OWN",
				message,
				this,
				Lists.immutable
					.<IAntlrElement>with(this.getTargetEnd())
					.newWithAll(this.getSourceEnd().getSurroundingElements())
					.distinct(),
				Lists.immutable.with(sourceOwnedModifier.getElementContext(), targetOwnedModifier.getElementContext())
			);
		}
		else if (this.getSourceEnd().isToMany() && this.getTargetEnd().isToOne() && this.getTargetEnd().isOwned())
		{
			String message = String.format(
				"Association end '%s.%s' is owned, but is on the to-one end of a many-to-one association.",
				this.getTargetEnd().getOwningClassifier().getName(),
				this.getTargetEnd().getName()
			);
			AntlrModifier ownedModifier = this.getTargetEnd().getModifiers().detect(AntlrModifier::isOwned);
			compilerAnnotationHolder.add(
				"ERR_OWN_ONE",
				message,
				ownedModifier,
				Lists.immutable.with(
					ownedModifier.getElementContext(),
					this.getElementContext().associationBlock().associationBody().associationEnd(1).multiplicity()
				)
			);
		}
		else if (this.getSourceEnd().isToOne() && this.getTargetEnd().isToMany() && this.getSourceEnd().isOwned())
		{
			String message = String.format(
				"Association end '%s.%s' is owned, but is on the to-one end of a one-to-many association.",
				this.getSourceEnd().getOwningClassifier().getName(),
				this.getSourceEnd().getName()
			);
			AntlrModifier ownedModifier = this.getSourceEnd().getModifiers().detect(AntlrModifier::isOwned);
			compilerAnnotationHolder.add(
				"ERR_OWN_ONE",
				message,
				ownedModifier,
				Lists.immutable.with(
					ownedModifier.getElementContext(),
					this.getElementContext().associationBlock().associationBody().associationEnd(0).multiplicity()
				)
			);
		}
		else if (
			this.getSourceEnd().isToOne() &&
			this.getTargetEnd().isToOne() &&
			this.getSourceEnd().isToOneRequired() == this.getTargetEnd().isToOneRequired() &&
			!this.getSourceEnd().isOwned() &&
			!this.getTargetEnd().isOwned()
		)
		{
			String message = String.format(
				"Association '%s' is perfectly symmetrical, so foreign keys cannot be inferred. To break the symmetry, make one end owned, or make one end required and the other end optional.",
				this.getName()
			);
			compilerAnnotationHolder.add(
				"ERR_ASO_SYM",
				message,
				this,
				Lists.immutable
					.<IAntlrElement>with(this.getTargetEnd())
					.newWithAll(this.getSourceEnd().getSurroundingElements())
					.distinct(),
				Lists.immutable.with(
					this.getSourceEnd().getMultiplicity().getElementContext(),
					this.getTargetEnd().getMultiplicity().getElementContext()
				)
			);
		}

		if (this.getSourceEnd().getType().isNotFound() || this.getTargetEnd().getType().isNotFound())
		{
			this.getSourceEnd().reportTypeNotFound(compilerAnnotationHolder);
			this.getTargetEnd().reportTypeNotFound(compilerAnnotationHolder);

			return;
		}

		if (this.getSourceEnd().getType().isAmbiguous() || this.getTargetEnd().getType().isAmbiguous())
		{
			return;
		}

		if (this.relationship == null)
		{
			String message = String.format("Association '%s' has no relationship", this.getName());
			compilerAnnotationHolder.add("ERR_ASO_REL", message, this);
		}
		else
		{
			this.relationship.reportErrors(compilerAnnotationHolder);
			this.reportRequiredEndOfFilteredRelationship(compilerAnnotationHolder, this.getSourceEnd());
			this.reportRequiredEndOfFilteredRelationship(compilerAnnotationHolder, this.getTargetEnd());
		}
	}

	/**
	 * Reports once per file that the associations join the same classes with the same relationship, so their ends always hold the same objects.
	 * Each error names every duplicate association, and underlines the relationships of the ones in its file.
	 */
	public static void reportDuplicateRelationships(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<AntlrAssociation> duplicateAssociations
	)
	{
		AntlrClass sourceType = duplicateAssociations.getFirst().getSourceEnd().getType();
		AntlrClass targetType = duplicateAssociations.getFirst().getTargetEnd().getType();
		String joinedClasses =
			sourceType == targetType ?
				"'%s' to itself".formatted(sourceType.getName()) :
				"'%s' and '%s'".formatted(sourceType.getName(), targetType.getName());
		var associationNames = duplicateAssociations.collect((association) -> "'%s'".formatted(association.getName()));
		String message = String.format(
			"Associations %s and %s join %s with the same relationship.",
			associationNames.take(associationNames.size() - 1).makeString(),
			associationNames.getLast(),
			joinedClasses
		);
		duplicateAssociations
			.collect((association) -> association.relationship)
			.groupBy((relationship) -> relationship.getCompilationUnit().get())
			.forEachKeyMultiValues((compilationUnit, relationshipsInSameFile) ->
			{
				ImmutableList<AntlrRelationship> relationships = Lists.immutable.withAll(relationshipsInSameFile);
				compilerAnnotationHolder.add(
					"ERR_ASO_DUP",
					message,
					relationships.getFirst(),
					relationships.flatCollect(IAntlrElement::getSurroundingElements).distinct(),
					relationships.collect((relationship) -> relationship.getElementContext().criteriaExpression())
				);
			});
	}

	/**
	 * The classes this association joins and the structure of its relationship, or empty when the association is missing an end, a class, a relationship, or a property its relationship refers to.
	 */
	public Optional<DuplicateRelationshipKey> getDuplicateRelationshipKey()
	{
		if (this.associationEnds.size() != 2 || this.relationship == null)
		{
			return Optional.empty();
		}

		AntlrClass sourceType = this.getSourceEnd().getType();
		AntlrClass targetType = this.getTargetEnd().getType();
		if (sourceType.isError() || targetType.isError())
		{
			return Optional.empty();
		}

		return CriteriaEquivalenceKey.of(this.relationship.getCriteria(), sourceType, targetType).map((criteriaKey) ->
			new DuplicateRelationshipKey(sourceType, targetType, criteriaKey)
		);
	}

	/**
	 * Returns whether the relationship filters rows in addition to joining on keys.
	 * A to-one end of such an association can be empty even when its foreign key is required.
	 */
	public boolean hasFilteredRelationship()
	{
		return (
			this.relationship != null &&
			this.relationship.getCriteria() != null &&
			this.relationship.getCriteria().filtersRows()
		);
	}

	private void reportRequiredEndOfFilteredRelationship(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrAssociationEnd associationEnd
	)
	{
		if (!associationEnd.isToOneRequired() || !this.hasFilteredRelationship())
		{
			return;
		}

		String message = String.format(
			"Association end '%s.%s' has multiplicity [%s] but must be optional, since the relationship of association '%s' has criteria beyond matching keys, and an object they exclude has no '%s'.",
			associationEnd.getOwningClassifier().getName(),
			associationEnd.getName(),
			associationEnd.getMultiplicity().getMultiplicity().getPrettyName(),
			this.getName(),
			associationEnd.getName()
		);
		compilerAnnotationHolder.add(
			"ERR_FLT_MUL",
			message,
			this,
			Lists.immutable
				.<IAntlrElement>with(associationEnd, this.relationship)
				.newWithAll(this.getSurroundingElements())
				.distinct(),
			Lists.immutable
				.<ParserRuleContext>with(associationEnd.getMultiplicity().getElementContext())
				.newWithAll(
					this.relationship.getCriteria().getFilterCriteria().collect(AntlrCriteria::getElementContext)
				)
		);
	}

	public AntlrRelationship getRelationship()
	{
		return Objects.requireNonNull(this.relationship);
	}

	public void setRelationship(@Nonnull AntlrRelationship relationship)
	{
		if (this.relationship != null)
		{
			throw new IllegalStateException();
		}
		this.relationship = Objects.requireNonNull(relationship);
	}

	public AntlrAssociationEnd getSourceEnd()
	{
		return this.associationEnds.getFirst();
	}

	public AntlrAssociationEnd getTargetEnd()
	{
		return this.associationEnds.get(1);
	}

	public boolean isManyToMany()
	{
		return this.getSourceEnd().isToMany() && this.getTargetEnd().isToMany();
	}

	/**
	 * The criteria text of the relationship inferred from the association ends, like {@code this.id == Answer.questionId}, or empty when the ends don't determine a foreign key.
	 */
	public Optional<String> getInferredRelationshipText()
	{
		return this.getInferredForeignKeyEnd().flatMap(this::getRelationshipTextForForeignKeyEnd);
	}

	/**
	 * The association end whose type holds the foreign key.
	 * Multiplicity decides first: the to-many end, or else the end that requires its opposite.
	 * When both ends have the same to-one multiplicity, the owned end holds the foreign key to its owner.
	 * Many-to-many, symmetrical, doubly-owned, and invalid multiplicities infer nothing.
	 */
	private Optional<AntlrAssociationEnd> getInferredForeignKeyEnd()
	{
		var sourceEnd = this.getSourceEnd();
		var targetEnd = this.getTargetEnd();

		// [_..*] --> [_..1]
		if (sourceEnd.isToMany() && targetEnd.isToOne())
		{
			return Optional.of(sourceEnd);
		}
		// [_..1] --> [_..*]
		if (sourceEnd.isToOne() && targetEnd.isToMany())
		{
			return Optional.of(targetEnd);
		}
		// [0..1] --> [1..1]
		if (sourceEnd.isToOneOptional() && targetEnd.isToOneRequired())
		{
			return Optional.of(sourceEnd);
		}
		// [1..1] --> [0..1]
		if (sourceEnd.isToOneRequired() && targetEnd.isToOneOptional())
		{
			return Optional.of(targetEnd);
		}
		// [1..1] owned --> [1..1], [0..1] --> [0..1] owned, etc.
		if (sourceEnd.isToOne() && targetEnd.isToOne() && sourceEnd.isOwned() != targetEnd.isOwned())
		{
			return Optional.of(sourceEnd.isOwned() ? sourceEnd : targetEnd);
		}
		return Optional.empty();
	}

	// source: this.otherTypeKey == OtherType.key
	// target: this.key == OtherType.thisTypeKey
	private Optional<String> getRelationshipTextForForeignKeyEnd(AntlrAssociationEnd foreignKeyEnd)
	{
		var foreignKeyType = foreignKeyEnd.getType();
		var referencedType = foreignKeyEnd.getOpposite().getType();
		var keyProperties = referencedType.getAllKeyProperties();
		if (keyProperties.isEmpty())
		{
			return Optional.empty();
		}

		var isSourceEnd = foreignKeyEnd == this.getSourceEnd();
		var text = keyProperties
			.collect((each) ->
			{
				var foreignKeyName =
					UPPER_TO_LOWER_CAMEL.convert(referencedType.getName()) +
					LOWER_CAMEL_TO_UPPER_CAMEL.convert(each.getName());
				return isSourceEnd ?
					"this.%s == %s.%s".formatted(foreignKeyName, referencedType.getName(), each.getName()) :
					"this.%s == %s.%s".formatted(each.getName(), foreignKeyType.getName(), foreignKeyName);
			})
			.makeString(" && ");
		return Optional.of(text);
	}

	/**
	 * Associations with equal keys join the same classes with the same relationship.
	 */
	public record DuplicateRelationshipKey(
		AntlrClass sourceType,
		AntlrClass targetType,
		CriteriaEquivalenceKey criteriaKey
	)
	{
	}
}
