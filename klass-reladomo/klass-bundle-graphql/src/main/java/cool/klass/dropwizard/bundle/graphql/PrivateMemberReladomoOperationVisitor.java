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

package cool.klass.dropwizard.bundle.graphql;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.gs.fw.common.mithra.finder.RelatedFinder;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.Property;
import io.liftwizard.model.reladomo.operation.ReladomoOperationBaseVisitor;
import io.liftwizard.model.reladomo.operation.ReladomoOperationParser.OperationExistenceContext;
import io.liftwizard.model.reladomo.operation.ReladomoOperationParser.RelationshipNameContext;
import io.liftwizard.model.reladomo.operation.ReladomoOperationParser.SimpleAttributeContext;

public class PrivateMemberReladomoOperationVisitor
	extends ReladomoOperationBaseVisitor<Void>
{
	private final Klass klass;
	private final RelatedFinder<?> finder;

	public PrivateMemberReladomoOperationVisitor(Klass klass, RelatedFinder<?> finder)
	{
		this.klass = Objects.requireNonNull(klass);
		this.finder = Objects.requireNonNull(finder);
	}

	@Override
	public Void visitSimpleAttribute(SimpleAttributeContext ctx)
	{
		Klass owner = this.navigate(ctx.relationshipName()).klass;
		owner
			.findDataTypePropertyByName(ctx.attributeName().getText())
			.ifPresent((property) -> rejectPrivate(owner, property));
		return null;
	}

	@Override
	public Void visitOperationExistence(OperationExistenceContext ctx)
	{
		PrivateMemberReladomoOperationVisitor related = this.navigate(ctx.navigation().relationshipName());
		if (ctx.notExistsOperation != null)
		{
			ctx.notExistsOperation.accept(related);
		}
		return null;
	}

	private PrivateMemberReladomoOperationVisitor navigate(List<RelationshipNameContext> relationshipNames)
	{
		PrivateMemberReladomoOperationVisitor result = this;
		for (RelationshipNameContext relationshipName : relationshipNames)
		{
			result = result.navigate(relationshipName.getText());
		}
		return result;
	}

	private PrivateMemberReladomoOperationVisitor navigate(String relationshipName)
	{
		RelatedFinder<?> relatedFinder = this.finder.getRelationshipFinderByName(relationshipName);
		Optional<AssociationEnd> associationEnd = this.klass.findAssociationEndByName(relationshipName);
		associationEnd.ifPresent((end) -> rejectPrivate(this.klass, end));
		Klass related = associationEnd
			.map(AssociationEnd::getType)
			.orElseGet(() -> this.getInheritanceRelative(relatedFinder));
		return new PrivateMemberReladomoOperationVisitor(related, relatedFinder);
	}

	private Klass getInheritanceRelative(RelatedFinder<?> relatedFinder)
	{
		String className = relatedFinder
			.getMithraObjectPortal()
			.getClassMetaData()
			.getBusinessOrInterfaceClass()
			.getSimpleName();
		return this.klass
			.getSuperClass()
			.filter((superClass) -> superClass.getName().equals(className))
			.orElseGet(() -> this.klass.getSubClasses().detect((subClass) -> subClass.getName().equals(className)));
	}

	private static void rejectPrivate(Klass owner, Property property)
	{
		if (property.isPrivate())
		{
			throw new IllegalArgumentException(
				"Operation names private property '%s.%s'.".formatted(owner.getName(), property.getName())
			);
		}
	}
}
