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

import cool.klass.model.converter.compiler.CompilerState;
import cool.klass.model.converter.compiler.state.AntlrClass;
import cool.klass.model.converter.compiler.state.AntlrClassifier;
import cool.klass.model.converter.compiler.state.property.AntlrDataTypeProperty;
import cool.klass.model.converter.compiler.state.property.AntlrModifier;
import org.antlr.v4.runtime.ParserRuleContext;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;

// TODO: Only put audit properties onto version types
public class AuditPropertyInferencePhase
	extends AbstractClassifierPropertyMacroPhase
{
	public AuditPropertyInferencePhase(@Nonnull CompilerState compilerState)
	{
		super(compilerState);
	}

	@Nonnull
	@Override
	public String getName()
	{
		return "Audit modifier";
	}

	@Override
	protected void runCompilerMacro(ParserRuleContext inPlaceContext)
	{
		AntlrClassifier classifier = this.compilerState.getCompilerWalk().getClassifier();
		MutableList<AntlrModifier> declaredModifiers = classifier.getDeclaredModifiers();
		ImmutableList<AntlrDataTypeProperty<?>> allDataTypeProperties = classifier.getAllDataTypeProperties();

		MutableList<AntlrModifier> auditedModifiers = declaredModifiers.selectWith(AntlrModifier::is, "audited");
		if (auditedModifiers.size() != 1)
		{
			return;
		}
		AntlrModifier auditedModifier = auditedModifiers.getOnly();

		Optional<AntlrClass> maybeUserClass = this.compilerState.getDomainModel().getUserClass();
		if (maybeUserClass.isEmpty())
		{
			return;
		}
		int numUserIdProperties = maybeUserClass
			.get()
			.getAllDataTypeProperties()
			.count(AntlrDataTypeProperty::isUserId);
		if (numUserIdProperties != 1 || allDataTypeProperties.anySatisfy(AntlrDataTypeProperty::isCreatedOn))
		{
			return;
		}

		this.runCompilerMacro(inPlaceContext, "    createdOn: Instant createdOn final;\n", auditedModifier);
	}
}
