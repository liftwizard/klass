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
import cool.klass.model.converter.compiler.AssociationEndSingularizer;
import cool.klass.model.converter.compiler.annotation.CompilerAnnotationHolder;
import cool.klass.model.converter.compiler.state.criteria.AntlrCriteriaVisitor;
import cool.klass.model.converter.compiler.state.property.AntlrAssociationEnd;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import cool.klass.model.meta.domain.AssociationImpl.AssociationBuilder;
import cool.klass.model.meta.domain.MappingColumnImpl.MappingColumnBuilder;
import cool.klass.model.meta.domain.MappingForeignKeyImpl.MappingForeignKeyBuilder;
import cool.klass.model.meta.domain.MappingTableImpl.MappingTableBuilder;
import cool.klass.model.meta.domain.criteria.AbstractCriteria.AbstractCriteriaBuilder;
import cool.klass.model.meta.domain.property.AssociationEndImpl.AssociationEndBuilder;
import cool.klass.model.meta.grammar.KlassParser.AssociationBlockContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationDeclarationContext;
import cool.klass.model.meta.grammar.KlassParser.AssociationEndContext;
import cool.klass.model.meta.grammar.KlassParser.IdentifierContext;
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

		if (sourceType != AntlrClass.NOT_FOUND && sourceType != AntlrClass.AMBIGUOUS)
		{
			sourceType.enterAssociationEnd(this.getTargetEnd());
		}

		if (targetType != AntlrClass.NOT_FOUND && targetType != AntlrClass.AMBIGUOUS)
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

		if (this.isManyToMany())
		{
			var mappingTableBuilder = new MappingTableBuilder(
				Lists.immutable.with(
					this.buildMappingForeignKey(this.getSourceEnd(), associationEndBuilders.get(0)),
					this.buildMappingForeignKey(this.getTargetEnd(), associationEndBuilders.get(1))
				)
			);
			this.associationBuilder.setMappingTableBuilder(mappingTableBuilder);
		}
		else
		{
			AbstractCriteriaBuilder<?> criteriaBuilder = this.relationship.getCriteria().build();
			this.associationBuilder.setCriteriaBuilder(criteriaBuilder);
		}

		return this.associationBuilder;
	}

	private MappingForeignKeyBuilder buildMappingForeignKey(
		@Nonnull AntlrAssociationEnd associationEnd,
		@Nonnull AssociationEndBuilder associationEndBuilder
	)
	{
		MappingForeignKeyNames names = this.getMappingForeignKeyNames(associationEnd).orElseThrow();
		ImmutableList<MappingColumnBuilder> columnBuilders = names
			.columnNames()
			.zip(associationEnd.getType().getAllKeyProperties())
			.collect((pair) -> new MappingColumnBuilder(pair.getOne(), pair.getTwo().getElementBuilder()));
		return new MappingForeignKeyBuilder(associationEndBuilder, names.stem(), columnBuilders);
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

		if (this.isManyToMany())
		{
			this.reportManyToManyErrors(compilerAnnotationHolder);
			return;
		}

		if (this.getSourceEnd().isOwned() && this.getTargetEnd().isOwned())
		{
			this.reportBothEndsOwned(compilerAnnotationHolder);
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

		if (this.reportEndTypeErrors(compilerAnnotationHolder))
		{
			return;
		}

		if (this.relationship == null)
		{
			this.reportMissingRelationship(compilerAnnotationHolder);
		}
		else
		{
			this.relationship.reportErrors(compilerAnnotationHolder);
		}
	}

	private void reportManyToManyErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		boolean hasOwnershipErrors = this.reportManyToManyOwnershipErrors(compilerAnnotationHolder);
		boolean hasMultiplicityErrors = this.reportManyToManyMultiplicityErrors(compilerAnnotationHolder);
		boolean hasSourceModifierErrors = this.reportManyToManyModifierErrors(
			compilerAnnotationHolder,
			this.getSourceEnd()
		);
		boolean hasTargetModifierErrors = this.reportManyToManyModifierErrors(
			compilerAnnotationHolder,
			this.getTargetEnd()
		);

		if (this.reportEndTypeErrors(compilerAnnotationHolder))
		{
			return;
		}

		boolean hasTemporalityErrors = this.reportManyToManyTemporalityErrors(compilerAnnotationHolder);
		boolean hasTransientErrors = this.reportManyToManyTransientErrors(compilerAnnotationHolder);

		if (this.relationship != null)
		{
			String message = String.format(
				"Association '%s' has two to-many ends, so it is a many-to-many association and must not declare a relationship. Its mapping table and foreign keys are inferred from the association name and the association end names.",
				this.getName()
			);
			compilerAnnotationHolder.add("ERR_MTM_REL", message, this.relationship);
			return;
		}

		if (
			hasOwnershipErrors ||
			hasMultiplicityErrors ||
			hasSourceModifierErrors ||
			hasTargetModifierErrors ||
			hasTemporalityErrors ||
			hasTransientErrors
		)
		{
			return;
		}

		this.reportManyToManyColumnNameErrors(compilerAnnotationHolder);
	}

	/**
	 * Reports end names whose singular cannot be inferred, then duplicate column names in the mapping table.
	 */
	private void reportManyToManyColumnNameErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		Optional<MappingForeignKeyNames> sourceNames = this.getMappingForeignKeyNames(this.getSourceEnd());
		Optional<MappingForeignKeyNames> targetNames = this.getMappingForeignKeyNames(this.getTargetEnd());

		if (sourceNames.isEmpty())
		{
			this.reportUnknownSingular(compilerAnnotationHolder, this.getSourceEnd());
		}
		if (targetNames.isEmpty())
		{
			this.reportUnknownSingular(compilerAnnotationHolder, this.getTargetEnd());
		}

		sourceNames
			.flatMap((source) -> targetNames.map((target) -> source.columnNames().newWithAll(target.columnNames())))
			.ifPresent((columnNames) -> this.reportDuplicateColumnNames(compilerAnnotationHolder, columnNames));
	}

	private void reportUnknownSingular(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrAssociationEnd associationEnd
	)
	{
		// ERR_ASS_PLU already reports an end name that looks singular
		if (associationEnd.hasTypeNameSuffix())
		{
			return;
		}

		String message = String.format(
			"Could not infer the singular of association end name '%s.%s' in many-to-many association '%s'. The singular names the mapping table's foreign key columns, so the name must be the plural of its type's name, like 'tags' for 'Tag', or an English plural ending in 's'.",
			associationEnd.getOwningClassifier().getName(),
			associationEnd.getName(),
			this.getName()
		);
		compilerAnnotationHolder.add("ERR_MTM_SNG", message, associationEnd, associationEnd.getNameContext());
	}

	/**
	 * Reports column names that appear more than once among both ends' foreign key columns and the temporal columns.
	 * Both end types have the same temporality, so the source end type's system properties name the temporal columns.
	 */
	private void reportDuplicateColumnNames(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull ImmutableList<String> foreignKeyColumnNames
	)
	{
		ImmutableList<String> temporalColumnNames = this.getSourceEnd()
			.getType()
			.getAllDataTypeProperties()
			.select(AntlrDataTypeProperty::isSystem)
			.collect(AntlrDataTypeProperty::getName);
		MutableList<String> duplicateColumnNames = foreignKeyColumnNames
			.newWithAll(temporalColumnNames)
			.toBag()
			.selectDuplicates()
			.toSet()
			.toSortedList();
		if (duplicateColumnNames.isEmpty())
		{
			return;
		}

		String message = String.format(
			"Many-to-many association '%s' would give its mapping table the duplicate column names %s. Rename an association end.",
			this.getName(),
			duplicateColumnNames
		);
		compilerAnnotationHolder.add("ERR_MTM_COL", message, this);
	}

	/**
	 * The foreign key stem and column names that an association end contributes to the mapping table, like {@code question} and {@code [questionId]} for {@code questions: Question[0..*]}.
	 */
	private Optional<MappingForeignKeyNames> getMappingForeignKeyNames(@Nonnull AntlrAssociationEnd associationEnd)
	{
		AntlrClass type = associationEnd.getType();
		return AssociationEndSingularizer.singularize(associationEnd.getName(), type.getName()).map((stem) ->
			new MappingForeignKeyNames(
				stem,
				type
					.getAllKeyProperties()
					.collect((keyProperty) -> stem + LOWER_CAMEL_TO_UPPER_CAMEL.convert(keyProperty.getName()))
			)
		);
	}

	private boolean reportManyToManyOwnershipErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		boolean sourceOwnsLinks = this.getSourceEnd().ownsLinks();
		boolean targetOwnsLinks = this.getTargetEnd().ownsLinks();
		if (sourceOwnsLinks && targetOwnsLinks)
		{
			String message = String.format(
				"Both ends of many-to-many association '%s' are owned. Exactly one end may be owned, because only the owned end adds and removes links.",
				this.getName()
			);
			this.reportBothEndsOwned(compilerAnnotationHolder, "ERR_MTM_OWN", message);
			return true;
		}
		if (!sourceOwnsLinks && !targetOwnsLinks)
		{
			String message = String.format(
				"Many-to-many association '%s' must have exactly one owned end, the end whose JSON adds and removes links. Neither '%s.%s' nor '%s.%s' is owned.",
				this.getName(),
				this.getSourceEnd().getOwningClassifier().getName(),
				this.getSourceEnd().getName(),
				this.getTargetEnd().getOwningClassifier().getName(),
				this.getTargetEnd().getName()
			);
			compilerAnnotationHolder.add("ERR_MTM_OWN", message, this);
			return true;
		}
		return false;
	}

	/**
	 * Reports a required multiplicity on the unowned end, because links are written only through the owned end.
	 */
	private boolean reportManyToManyMultiplicityErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		AntlrAssociationEnd sourceEnd = this.getSourceEnd();
		AntlrAssociationEnd targetEnd = this.getTargetEnd();
		if (sourceEnd.ownsLinks() == targetEnd.ownsLinks())
		{
			return false;
		}

		AntlrAssociationEnd ownedEnd = sourceEnd.ownsLinks() ? sourceEnd : targetEnd;
		AntlrAssociationEnd unownedEnd = sourceEnd.ownsLinks() ? targetEnd : sourceEnd;
		if (!unownedEnd.getMultiplicity().getMultiplicity().isRequired())
		{
			return false;
		}

		String message = String.format(
			"Association end '%s.%s' has multiplicity [1..*], but it is the unowned end of many-to-many association '%s'. Links are written only through the owned end '%s.%s', so a lower bound on this end cannot be enforced. Use [0..*].",
			unownedEnd.getOwningClassifier().getName(),
			unownedEnd.getName(),
			this.getName(),
			ownedEnd.getOwningClassifier().getName(),
			ownedEnd.getName()
		);
		compilerAnnotationHolder.add("ERR_MTM_MUL", message, unownedEnd.getMultiplicity());
		return true;
	}

	/**
	 * Reports every modifier but 'owned' on a many-to-many association end, because links have no audit, version, final or private behavior.
	 */
	private boolean reportManyToManyModifierErrors(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull AntlrAssociationEnd associationEnd
	)
	{
		ImmutableList<AntlrModifier> invalidModifiers = associationEnd
			.getModifiers()
			.reject(AntlrModifier::isOwned)
			.toImmutable();
		for (AntlrModifier modifier : invalidModifiers)
		{
			String message = String.format(
				"Modifier '%s' is not allowed on association end '%s.%s' of many-to-many association '%s'. Only 'owned' is allowed.",
				modifier.getKeyword(),
				associationEnd.getOwningClassifier().getName(),
				associationEnd.getName(),
				this.getName()
			);
			compilerAnnotationHolder.add("ERR_MTM_MOD", message, modifier);
		}
		return invalidModifiers.notEmpty();
	}

	/**
	 * Reports end classes whose temporality the mapping table cannot share.
	 * Both classes must be systemTemporal or both must be non-temporal, and valid time is not supported yet.
	 */
	private boolean reportManyToManyTemporalityErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<AntlrAssociationEnd> validTemporalEnds = this.getEndsWithDistinctTypes().select(
			(associationEnd) -> associationEnd.getType().isValidTemporal()
		);
		for (AntlrAssociationEnd associationEnd : validTemporalEnds)
		{
			AntlrClass type = associationEnd.getType();
			String message = String.format(
				"Many-to-many association '%s' does not support class '%s' because it is %s.",
				this.getName(),
				type.getName(),
				type.isSystemTemporal() ? "bitemporal" : "validTemporal"
			);
			compilerAnnotationHolder.add(
				"ERR_MTM_TMP",
				message,
				associationEnd,
				associationEnd.getElementContext().classReference()
			);
		}

		if (validTemporalEnds.notEmpty())
		{
			return true;
		}

		AntlrClass sourceType = this.getSourceEnd().getType();
		AntlrClass targetType = this.getTargetEnd().getType();
		if (sourceType.isSystemTemporal() == targetType.isSystemTemporal())
		{
			return false;
		}

		String message = String.format(
			"Many-to-many association '%s' relates '%s', which is %s, to '%s', which is %s. Both classes must be systemTemporal or both must be non-temporal, because the mapping table gets their temporality.",
			this.getName(),
			sourceType.getName(),
			AntlrAssociation.getTemporalityDescription(sourceType),
			targetType.getName(),
			AntlrAssociation.getTemporalityDescription(targetType)
		);
		compilerAnnotationHolder.add("ERR_MTM_TMP", message, this);
		return true;
	}

	private static String getTemporalityDescription(@Nonnull AntlrClass type)
	{
		return type.isSystemTemporal() ? "systemTemporal" : "not temporal";
	}

	/**
	 * Reports transient end classes, because links are stored in a mapping table.
	 */
	private boolean reportManyToManyTransientErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		ImmutableList<AntlrAssociationEnd> transientEnds = this.getEndsWithDistinctTypes().select((associationEnd) ->
			associationEnd.getType().isTransient()
		);
		for (AntlrAssociationEnd associationEnd : transientEnds)
		{
			String message = String.format(
				"Many-to-many association '%s' relates transient class '%s'. Its links are stored in a mapping table, so both classes must be persistent.",
				this.getName(),
				associationEnd.getType().getName()
			);
			compilerAnnotationHolder.add(
				"ERR_MTM_TRN",
				message,
				associationEnd,
				associationEnd.getElementContext().classReference()
			);
		}
		return transientEnds.notEmpty();
	}

	/**
	 * Returns both ends, or only the source end of a self association, so an error about a class is reported once.
	 */
	private ImmutableList<AntlrAssociationEnd> getEndsWithDistinctTypes()
	{
		return Lists.immutable.with(this.getSourceEnd(), this.getTargetEnd()).distinctBy(AntlrAssociationEnd::getType);
	}

	private void reportBothEndsOwned(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format(
			"Both association ends are owned in '%s'. At most one end may be owned.",
			this.getName()
		);
		this.reportBothEndsOwned(compilerAnnotationHolder, "ERR_ASO_OWN", message);
	}

	private void reportBothEndsOwned(
		@Nonnull CompilerAnnotationHolder compilerAnnotationHolder,
		@Nonnull String annotationCode,
		@Nonnull String message
	)
	{
		AntlrModifier sourceOwnedModifier = this.getSourceEnd().getModifiers().detect(AntlrModifier::isOwned);
		AntlrModifier targetOwnedModifier = this.getTargetEnd().getModifiers().detect(AntlrModifier::isOwned);

		compilerAnnotationHolder.add(
			annotationCode,
			message,
			this,
			Lists.immutable
				.<IAntlrElement>with(this.getTargetEnd())
				.newWithAll(this.getSourceEnd().getSurroundingElements())
				.distinct(),
			Lists.immutable.with(sourceOwnedModifier.getElementContext(), targetOwnedModifier.getElementContext())
		);
	}

	/**
	 * Reports end types that are not found, and returns whether either end type is not found or ambiguous.
	 */
	private boolean reportEndTypeErrors(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		if (
			this.getSourceEnd().getType() == AntlrClass.NOT_FOUND ||
			this.getTargetEnd().getType() == AntlrClass.NOT_FOUND
		)
		{
			this.getSourceEnd().reportTypeNotFound(compilerAnnotationHolder);
			this.getTargetEnd().reportTypeNotFound(compilerAnnotationHolder);
			return true;
		}

		return (
			this.getSourceEnd().getType() == AntlrClass.AMBIGUOUS ||
			this.getTargetEnd().getType() == AntlrClass.AMBIGUOUS
		);
	}

	private void reportMissingRelationship(@Nonnull CompilerAnnotationHolder compilerAnnotationHolder)
	{
		String message = String.format("Association '%s' has no relationship", this.getName());
		compilerAnnotationHolder.add("ERR_ASO_REL", message, this);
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
		return this.associationEnds.size() == 2 && this.getSourceEnd().isToMany() && this.getTargetEnd().isToMany();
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

	private record MappingForeignKeyNames(@Nonnull String stem, @Nonnull ImmutableList<String> columnNames)
	{
	}
}
