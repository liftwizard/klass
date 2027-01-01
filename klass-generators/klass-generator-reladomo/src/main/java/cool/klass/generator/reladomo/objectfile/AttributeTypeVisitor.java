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

package cool.klass.generator.reladomo.objectfile;

import java.util.Objects;

import com.gs.fw.common.mithra.generator.metamodel.AttributePureType;
import com.gs.fw.common.mithra.generator.metamodel.PrimaryKeyGeneratorStrategyType;
import com.gs.fw.common.mithra.generator.metamodel.SimulatedSequenceType;
import com.gs.fw.common.mithra.generator.metamodel.TimezoneConversionType;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.mapping.PropertyMapping;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.model.meta.domain.api.store.Column;
import cool.klass.model.meta.domain.api.visitor.PrimitiveTypeVisitor;
import io.liftwizard.reladomo.simseq.ObjectSequenceObjectFactory;

// TODO: Create a DataTypeVisitor that factors in enumerations too
class AttributeTypeVisitor
	implements PrimitiveTypeVisitor
{
	private final Column column;
	private final AttributePureType attributeType;

	AttributeTypeVisitor(Column column, AttributePureType attributeType)
	{
		this.column = Objects.requireNonNull(column);
		this.attributeType = Objects.requireNonNull(attributeType);
	}

	@Override
	public void visitString()
	{
		this.attributeType.setJavaType("String");
		this.attributeType.setTrim(false);

		this.column.getMaxLength().ifPresent(this.attributeType::setMaxLength);
	}

	@Override
	public void visitInteger()
	{
		this.attributeType.setJavaType("int");
	}

	@Override
	public void visitLong()
	{
		this.attributeType.setJavaType("long");

		this.column.getPropertyMapping().filter(this::generatesId).ifPresent(this::setSimulatedSequence);
	}

	private boolean generatesId(PropertyMapping propertyMapping)
	{
		Klass klass = propertyMapping.getClassMapping().getKlass();
		DataTypeProperty property = propertyMapping.getProperty();
		return property.isID() && (klass == property.getOwningClassifier() || klass.getSuperClass().isEmpty());
	}

	private void setSimulatedSequence(PropertyMapping propertyMapping)
	{
		var primaryKeyGeneratorStrategyType = new PrimaryKeyGeneratorStrategyType();
		primaryKeyGeneratorStrategyType.with("SimulatedSequence", this.attributeType);
		this.attributeType.setPrimaryKeyGeneratorStrategy(primaryKeyGeneratorStrategyType);
		var simulatedSequence = new SimulatedSequenceType();
		simulatedSequence.setSequenceName(propertyMapping.getClassMapping().getKlass().getName());
		simulatedSequence.setSequenceObjectFactoryName(ObjectSequenceObjectFactory.class.getCanonicalName());
		simulatedSequence.setHasSourceAttribute(false);
		simulatedSequence.setBatchSize(10);
		simulatedSequence.setInitialValue(1);
		simulatedSequence.setIncrementSize(1);
		this.attributeType.setSimulatedSequence(simulatedSequence);
	}

	@Override
	public void visitDouble()
	{
		this.attributeType.setJavaType("double");
	}

	@Override
	public void visitFloat()
	{
		this.attributeType.setJavaType("float");
	}

	@Override
	public void visitBoolean()
	{
		this.attributeType.setJavaType("boolean");
	}

	@Override
	public void visitInstant()
	{
		this.attributeType.setJavaType("Timestamp");
		var timezoneConversion = new TimezoneConversionType();
		timezoneConversion.with("convert-to-utc", this.attributeType);
		this.attributeType.setTimezoneConversion(timezoneConversion);
	}

	@Override
	public void visitLocalDate()
	{
		this.attributeType.setJavaType("Date");
	}

	@Override
	public void visitTemporalInstant()
	{
		throw new AssertionError();
	}

	@Override
	public void visitTemporalRange()
	{
		throw new AssertionError();
	}
}
