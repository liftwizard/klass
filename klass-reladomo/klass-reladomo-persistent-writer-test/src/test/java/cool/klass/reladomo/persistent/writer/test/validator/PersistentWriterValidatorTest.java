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

package cool.klass.reladomo.persistent.writer.test.validator;

import java.io.IOException;
import java.io.StringWriter;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gs.fw.common.mithra.MithraBusinessException;
import com.gs.fw.common.mithra.MithraObject;
import com.gs.fw.common.mithra.MithraUniqueIndexViolationException;
import cool.klass.data.store.reladomo.ReladomoDataStore;
import cool.klass.deserializer.json.OperationMode;
import cool.klass.deserializer.json.RequiredPropertiesValidator;
import cool.klass.deserializer.json.type.ObjectNodeTypeCheckingValidator;
import cool.klass.dropwizard.configuration.domain.model.loader.compiler.DomainModelCompilerFactory;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.projection.Projection;
import cool.klass.model.meta.domain.api.property.DataTypeProperty;
import cool.klass.reladomo.persistent.writer.IncomingCreateDataModelValidator;
import cool.klass.reladomo.persistent.writer.IncomingUpdateDataModelValidator;
import cool.klass.reladomo.persistent.writer.MutationContext;
import cool.klass.reladomo.persistent.writer.PersistentCreator;
import cool.klass.reladomo.persistent.writer.PersistentPatcher;
import cool.klass.reladomo.persistent.writer.PersistentReplacer;
import cool.klass.reladomo.persistent.writer.PersistentSynchronizer;
import cool.klass.reladomo.test.extension.ReladomoDatabaseCountExtension;
import cool.klass.serialization.jackson.response.KlassResponseMetadata;
import cool.klass.serialization.jackson.response.reladomo.ReladomoContextJsonSerializer;
import io.dropwizard.jackson.Jackson;
import io.liftwizard.dropwizard.configuration.uuid.seed.SeedUUIDSupplier;
import io.liftwizard.junit.extension.liquibase.migrations.LiquibaseTestExtension;
import io.liftwizard.junit.extension.log.marker.LogMarkerTestExtension;
import io.liftwizard.junit.extension.match.FileSlurper;
import io.liftwizard.junit.extension.match.file.FileMatchExtension;
import io.liftwizard.junit.extension.match.json.JsonMatchExtension;
import io.liftwizard.reladomo.csv.test.extension.CsvTestDataExtension;
import io.liftwizard.reladomo.test.extension.ReladomoExtensionBuilder;
import io.liftwizard.serialization.jackson.config.ObjectMapperConfig;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.factory.Maps;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.map.ImmutableMap;
import org.eclipse.collections.api.map.MapIterable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PersistentWriterValidatorTest
{
	@RegisterExtension
	final FileMatchExtension fileMatchExtension = new FileMatchExtension(this.getClass());

	@RegisterExtension
	final LogMarkerTestExtension logMarkerTestExtension = new LogMarkerTestExtension();

	@RegisterExtension
	final JsonMatchExtension jsonMatchExtension = new JsonMatchExtension(this.getClass());

	@RegisterExtension
	final LiquibaseTestExtension liquibaseTestExtension = new LiquibaseTestExtension(
		"cool/klass/reladomo/persistent/writer/test/migrations.xml"
	);

	@RegisterExtension
	final ReladomoExtensionBuilder reladomoTestExtension = new ReladomoExtensionBuilder().setRuntimeConfigurationPath(
		"reladomo-runtime-configuration/ReladomoRuntimeConfiguration.xml"
	);

	@RegisterExtension
	final CsvTestDataExtension csvTestDataExtension = new CsvTestDataExtension(
		"test-data/cool.klass.xample.coverage.User.csv",
		"test-data/cool.klass.xample.coverage.PropertiesOptional.csv",
		"test-data/cool.klass.xample.coverage.PropertiesOptionalVersion.csv",
		"test-data/cool.klass.xample.coverage.PropertiesRequired.csv",
		"test-data/cool.klass.xample.coverage.PropertiesRequiredVersion.csv",
		"test-data/cool.klass.xample.coverage.FinalProperties.csv",
		"test-data/cool.klass.xample.coverage.VersionedOwnedSource.csv",
		"test-data/cool.klass.xample.coverage.VersionedOwnedSourceVersion.csv",
		"test-data/cool.klass.xample.coverage.VersionedOwnedOneToOneTarget.csv",
		"test-data/cool.klass.xample.coverage.VersionedOwnedOneToManyTarget.csv",
		"test-data/cool.klass.xample.coverage.UnownedNaturalOptionalManyToOneTarget.csv",
		"test-data/cool.klass.xample.coverage.UnownedNaturalOptionalManyToOneSource.csv",
		"test-data/cool.klass.xample.coverage.UnownedSyntheticOneToOneSource.csv",
		"test-data/cool.klass.xample.coverage.UnownedSyntheticOneToOneTarget.csv",
		"test-data/cool.klass.xample.coverage.UnownedSyntheticOneToManySource.csv",
		"test-data/cool.klass.xample.coverage.UnownedSyntheticOneToManyTarget.csv",
		"test-data/cool.klass.xample.coverage.UnownedSyntheticOptionalOneToOneSource.csv",
		"test-data/cool.klass.xample.coverage.UnownedSyntheticOptionalOneToOneTarget.csv",
		"test-data/cool.klass.xample.coverage.CompositeKeyReferenceTargetParent.csv",
		"test-data/cool.klass.xample.coverage.CompositeKeyReferenceTarget.csv",
		"test-data/cool.klass.xample.coverage.CompositeKeyReferenceSource.csv",
		"test-data/cool.klass.xample.coverage.CompositeKeyReferenceMapping.csv",
		"test-data/cool.klass.xample.coverage.PrivatePropertyOwner.csv",
		"test-data/cool.klass.xample.coverage.UnownedNaturalOneToManySource.csv",
		"test-data/cool.klass.xample.coverage.UnownedNaturalOneToManyTarget.csv",
		"test-data/cool.klass.xample.coverage.FinalReferenceKeySource.csv",
		"test-data/cool.klass.xample.coverage.FinalReferenceKeyCategory.csv",
		"test-data/cool.klass.xample.coverage.FinalReferenceKeyTarget.csv",
		"test-data/cool.klass.xample.coverage.PrivateReferenceTarget.csv",
		"test-data/cool.klass.xample.coverage.PrivateReferenceSource.csv",
		"test-data/cool.klass.xample.coverage.OwnedNaturalOneToManySource.csv",
		"test-data/cool.klass.xample.coverage.OwnedNaturalOneToOneSource.csv",
		"test-data/cool.klass.xample.coverage.OwnedNaturalOneToOneTarget.csv",
		"test-data/cool.klass.xample.coverage.OwnedSyntheticOneToManySource.csv",
		"test-data/cool.klass.xample.coverage.SharedKeySource.csv",
		"test-data/cool.klass.xample.coverage.SharedKeySourceDetail.csv",
		"test-data/cool.klass.xample.coverage.SharedKeySourceMoreDetail.csv",
		"test-data/cool.klass.xample.coverage.SharedNaturalForeignKeyTarget.csv",
		"test-data/cool.klass.xample.coverage.SharedNaturalForeignKeySameClassSource.csv",
		"test-data/cool.klass.xample.coverage.SharedKeyForeignKeyParent.csv"
	);

	private final ReladomoDataStore reladomoDataStore = PersistentWriterValidatorTest.getReladomoDataStore();
	private final ObjectMapper objectMapper = PersistentWriterValidatorTest.getObjectMapper();
	private final DomainModel domainModel = PersistentWriterValidatorTest.getDomainModel(this.objectMapper);

	@Test
	void validateAllCases()
		throws JsonProcessingException
	{
		ValidationCase createPropertiesOptional = this.createCase(
			"Create_PropertiesOptional",
			"PropertiesOptional",
			"propertiesOptionalId"
		);
		this.validate(createPropertiesOptional, "validate_good", 0);
		this.validate(createPropertiesOptional, "validate_mutation_context", "Update_PropertiesOptional", 1);
		this.validate(createPropertiesOptional, "validate_extra_properties", "Update_PropertiesOptional", 0);
		this.validate(
			createPropertiesOptional,
			"validate_expected_primitive_actual_missing",
			"Update_PropertiesOptional",
			0
		);
		this.validate(
			createPropertiesOptional,
			"validate_expected_primitive_actual_array",
			"Update_PropertiesOptional",
			0
		);
		this.validate(
			createPropertiesOptional,
			"validate_expected_primitive_actual_object",
			"Update_PropertiesOptional",
			0
		);
		this.validate(
			createPropertiesOptional,
			"validate_expected_primitive_actual_null",
			"Update_PropertiesOptional",
			0
		);
		this.validate(
			createPropertiesOptional,
			"validate_expected_primitive_actual_string",
			"Update_PropertiesOptional",
			0
		);
		this.validate(
			createPropertiesOptional,
			"validate_version_expected_primitive_actual_object",
			"Update_PropertiesOptional",
			0
		);

		ValidationCase createPropertiesRequired = this.createCase(
			"Create_PropertiesRequired",
			"PropertiesRequired",
			"propertiesRequiredId"
		);
		this.validate(createPropertiesRequired, "validate_good", "Update_PropertiesRequired", 0);
		this.validate(createPropertiesRequired, "validate_extra_properties", "Update_PropertiesRequired", 0);
		this.validate(createPropertiesRequired, "validate_mutation_context", "Update_PropertiesRequired", 1);
		this.validate(
			createPropertiesRequired,
			"validate_expected_primitive_actual_missing",
			"Update_PropertiesRequired",
			0
		);
		this.validate(
			createPropertiesRequired,
			"validate_expected_primitive_actual_array",
			"Update_PropertiesRequired",
			0
		);
		this.validate(
			createPropertiesRequired,
			"validate_expected_primitive_actual_object",
			"Update_PropertiesRequired",
			0
		);
		this.validate(
			createPropertiesRequired,
			"validate_expected_primitive_actual_null",
			"Update_PropertiesRequired",
			0
		);
		this.validate(
			createPropertiesRequired,
			"validate_expected_primitive_actual_string",
			"Update_PropertiesRequired",
			0
		);
		this.validate(
			createPropertiesRequired,
			"validate_version_expected_primitive_actual_object",
			"Update_PropertiesRequired",
			0
		);

		var createOwnedNaturalOneToMany = new ValidationCase(
			"Create_OwnedNaturalOneToMany",
			this.domainModel.getClassByName("OwnedNaturalOneToManySource"),
			OperationMode.CREATE,
			Maps.immutable.empty(),
			null
		);
		this.validate(createOwnedNaturalOneToMany, "validate_good", 0);
		this.validate(createOwnedNaturalOneToMany, "validate_backwards_association_end", 0);
		this.validate(createOwnedNaturalOneToMany, "validate_duplicate_keys", 0);
		this.validate(createOwnedNaturalOneToMany, "validate_extra_properties", 0);
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_missing", 0);
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_array", 0);
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_object", 0);
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_null", 0);
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_boolean", 0);
		// TODO: Report that the key already exists
		this.validate(createOwnedNaturalOneToMany, "validate_existing_key", 0);

		var createVersionedOwnedSource = new ValidationCase(
			"Create_VersionedOwnedSource",
			this.domainModel.getClassByName("VersionedOwnedSource"),
			OperationMode.CREATE,
			Maps.immutable.empty(),
			null
		);
		this.validate(createVersionedOwnedSource, "validate_optional_owned_to_one_missing", 0);

		var createCompositeKeyReferenceSource = new ValidationCase(
			"Create_CompositeKeyReferenceSource",
			this.domainModel.getClassByName("CompositeKeyReferenceSource"),
			OperationMode.CREATE,
			Maps.immutable.empty(),
			null
		);
		this.validate(createCompositeKeyReferenceSource, "validate_existing_target", 2);
		this.validate(createCompositeKeyReferenceSource, "validate_missing_target", 1);
		this.validate(createCompositeKeyReferenceSource, "validate_target_without_parent", 0);
		this.validate(createCompositeKeyReferenceSource, "validate_duplicate_mappings", 0);

		Klass compositeKeyReferenceTarget = this.domainModel.getClassByName("CompositeKeyReferenceTarget");
		var createCompositeKeyReferenceTarget = new ValidationCase(
			"Create_CompositeKeyReferenceTarget",
			compositeKeyReferenceTarget,
			OperationMode.CREATE,
			Maps.immutable.with(
				compositeKeyReferenceTarget.getDataTypePropertyByName("parentKey"),
				"parent 1",
				compositeKeyReferenceTarget.getDataTypePropertyByName("name"),
				"target 1"
			),
			null
		);
		this.validate(createCompositeKeyReferenceTarget, "validate_existing_mapping", 3);
		this.validate(createCompositeKeyReferenceTarget, "validate_missing_mapping", 2);

		var createSharedKeySourceDetail = new ValidationCase(
			"Create_SharedKeySourceDetail",
			this.domainModel.getClassByName("SharedKeySourceDetail"),
			OperationMode.CREATE,
			Maps.immutable.empty(),
			null
		);
		this.validate(createSharedKeySourceDetail, "validate_missing_source", 1);
		// TODO: Report that the key already exists, since the source already has a detail and the new one would have the same key
		this.validate(createSharedKeySourceDetail, "validate_source_with_detail", 1);

		ValidationCase updateSharedKeySource = this.updateCase("Update_SharedKeySource", "SharedKeySource", "id");
		this.validate(updateSharedKeySource, "validate_both_details", 0);

		ValidationCase updateCompositeKeyReferenceSource = this.updateCase(
			"Update_CompositeKeyReferenceSource",
			"CompositeKeyReferenceSource",
			"key",
			"source 1"
		);
		this.validate(updateCompositeKeyReferenceSource, "validate_existing_mapping", 3);

		Klass compositeKeyReferenceTargetKlass = this.domainModel.getClassByName("CompositeKeyReferenceTarget");
		var createCompositeKeyReferenceTargetByName = new ValidationCase(
			"Create_CompositeKeyReferenceTarget",
			compositeKeyReferenceTargetKlass,
			OperationMode.CREATE,
			Maps.immutable.with(compositeKeyReferenceTargetKlass.getDataTypePropertyByName("name"), "target 1"),
			null
		);
		this.validate(createCompositeKeyReferenceTargetByName, "validate_existing_mapping_with_parent_reference", 3);

		Klass privatePropertyOwner = this.domainModel.getClassByName("PrivatePropertyOwner");
		var createPrivatePropertyOwner = new ValidationCase(
			"Create_PrivatePropertyOwner",
			privatePropertyOwner,
			OperationMode.CREATE,
			Maps.immutable.with(privatePropertyOwner.getDataTypePropertyByName("key"), "owner 2"),
			null
		);
		this.validate(createPrivatePropertyOwner, "validate_with_private_value", 0);
		this.validate(createPrivatePropertyOwner, "validate_without_required_private_value", 0);

		ValidationCase updatePrivatePropertyOwner = this.updateCase(
			"Update_PrivatePropertyOwner",
			"PrivatePropertyOwner",
			"key",
			"owner 1"
		);
		this.validate(updatePrivatePropertyOwner, "validate_with_private_value", 0);
		this.validate(updatePrivatePropertyOwner, "validate_without_required_private_value", 0);
		this.validate(updatePrivatePropertyOwner, "validate_extra_property", 0);

		ValidationCase patchPrivatePropertyOwner = this.patchCase(
			"Patch_PrivatePropertyOwner",
			"PrivatePropertyOwner",
			"key",
			"owner 1"
		);
		this.validate(
			patchPrivatePropertyOwner,
			"validate_without_required_private_value",
			"Update_PrivatePropertyOwner",
			0
		);

		ValidationCase updatePropertiesOptional = this.updateCase(
			"Update_PropertiesOptional",
			"PropertiesOptional",
			"propertiesOptionalId"
		);
		this.validate(updatePropertiesOptional, "validate_good", 1);
		this.validate(updatePropertiesOptional, "validate_mutation_context", 2);
		this.validate(updatePropertiesOptional, "validate_wrong_version", 1);
		this.validate(updatePropertiesOptional, "validate_created_by_with_version", 2);
		this.validate(updatePropertiesOptional, "validate_extra_properties", 0);
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_missing", 0);
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_array", 0);
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_object", 0);
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_null", 0);
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_string", 0);
		this.validate(updatePropertiesOptional, "validate_version_expected_primitive_actual_object", 0);
		this.validate(updatePropertiesOptional, "validate_infinite_floating_point", 0);

		ValidationCase updatePropertiesRequired = this.updateCase(
			"Update_PropertiesRequired",
			"PropertiesRequired",
			"propertiesRequiredId"
		);
		this.validate(updatePropertiesRequired, "validate_good", 1);
		this.validate(updatePropertiesRequired, "validate_mutation_context", 2);
		this.validate(updatePropertiesRequired, "validate_extra_properties", 0);
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_missing", 0);
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_array", 0);
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_object", 0);
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_null", 0);
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_string", 0);
		this.validate(updatePropertiesRequired, "validate_version_expected_primitive_actual_object", 0);

		ValidationCase updateFinalProperties = this.updateCase("Update_FinalProperties", "FinalProperties", "id");
		this.validate(updateFinalProperties, "validate_mutate_final", 0);

		Klass unownedNaturalOneToManySource = this.domainModel.getClassByName("UnownedNaturalOneToManySource");
		ImmutableMap<DataTypeProperty, Object> unownedNaturalOneToManySourceKeys = Maps.immutable.with(
			unownedNaturalOneToManySource.getDataTypePropertyByName("key"),
			"source 1"
		);
		var updateUnownedNaturalOneToMany = new ValidationCase(
			"Update_UnownedNaturalOneToManySource",
			unownedNaturalOneToManySource,
			OperationMode.REPLACE,
			unownedNaturalOneToManySourceKeys,
			this.reladomoDataStore.findByKey(unownedNaturalOneToManySource, unownedNaturalOneToManySourceKeys)
		);
		this.validate(updateUnownedNaturalOneToMany, "validate_existing_target", 1);
		this.validate(updateUnownedNaturalOneToMany, "validate_new_target_with_key", 1);
		this.validate(updateUnownedNaturalOneToMany, "validate_new_target_without_key", 0);

		ValidationCase updateUnownedNaturalOneToManyWithTwoTargets = this.updateCase(
			"Update_UnownedNaturalOneToManySource",
			"UnownedNaturalOneToManySource",
			"key",
			"source 2"
		);
		this.validate(updateUnownedNaturalOneToManyWithTwoTargets, "validate_omitted_target", 1);

		// The json validation requires a generated id only on a one-to-one reference, so these reach the validators that query the database
		ValidationCase updateUnownedSyntheticOneToMany = this.updateCase(
			"Update_UnownedSyntheticOneToManySource",
			"UnownedSyntheticOneToManySource",
			"id"
		);
		this.validate(updateUnownedSyntheticOneToMany, "validate_new_target_without_id", 0);

		ValidationCase createUnownedSyntheticOneToOne = this.createCase(
			"Create_UnownedSyntheticOneToOneSource",
			"UnownedSyntheticOneToOneSource",
			"id"
		);
		this.validate(createUnownedSyntheticOneToOne, "validate_target_without_id", 0);

		ValidationCase createUnownedSyntheticOneToMany = this.createCase(
			"Create_UnownedSyntheticOneToManySource",
			"UnownedSyntheticOneToManySource",
			"id"
		);
		this.validate(createUnownedSyntheticOneToMany, "validate_target_without_id", 0);

		ValidationCase updateUnownedSyntheticOneToOne = this.updateCase(
			"Update_UnownedSyntheticOneToOneSource",
			"UnownedSyntheticOneToOneSource",
			"id"
		);
		this.validate(updateUnownedSyntheticOneToOne, "validate_target_without_id", 0);

		ValidationCase updateFinalReferenceKeySource = this.updateCase(
			"Update_FinalReferenceKeySource",
			"FinalReferenceKeySource",
			"key",
			"source 1"
		);
		this.validate(updateFinalReferenceKeySource, "validate_target_with_category", 2);
		this.validate(updateFinalReferenceKeySource, "validate_target_with_category_key", 1);
		this.validate(updateFinalReferenceKeySource, "validate_target_without_category", 1);

		ValidationCase updateFinalReferenceKeyTarget = this.finalReferenceKeyTargetCase(
			"Update_FinalReferenceKeyTarget",
			OperationMode.REPLACE
		);
		this.validate(updateFinalReferenceKeyTarget, "validate_without_category", 1);
		this.validate(updateFinalReferenceKeyTarget, "changed_category", 2);
		this.validate(updateFinalReferenceKeyTarget, "changed_source", 2);
		this.validate(updateFinalReferenceKeyTarget, "without_source", 1);
		this.validate(updateFinalReferenceKeyTarget, "null_source", 1);

		// TODO: Skip a private association end that is missing, since no request can send one, and report one that is sent as an error
		Klass privateReferenceSource = this.domainModel.getClassByName("PrivateReferenceSource");
		var createPrivateReferenceSource = new ValidationCase(
			"Create_PrivateReferenceSource",
			privateReferenceSource,
			OperationMode.CREATE,
			Maps.immutable.with(privateReferenceSource.getDataTypePropertyByName("key"), "source 2"),
			null
		);
		this.validate(createPrivateReferenceSource, "validate_without_target", 0);
		this.validate(createPrivateReferenceSource, "validate_with_target", 1);

		ValidationCase updatePrivateReferenceSource = this.updateCase(
			"Update_PrivateReferenceSource",
			"PrivateReferenceSource",
			"key",
			"source 1"
		);
		this.validate(updatePrivateReferenceSource, "validate_without_target", 0);
		this.validate(updatePrivateReferenceSource, "validate_with_target", 1);

		ValidationCase patchPrivateReferenceSource = this.patchCase(
			"Patch_PrivateReferenceSource",
			"PrivateReferenceSource",
			"key",
			"source 1"
		);
		this.validate(patchPrivateReferenceSource, "validate_with_target", "Update_PrivateReferenceSource", 1);

		ValidationCase updateOwnedNaturalOneToManySource = this.updateCase(
			"Update_OwnedNaturalOneToManySource",
			"OwnedNaturalOneToManySource",
			"key",
			"source 1"
		);
		this.validate(updateOwnedNaturalOneToManySource, "validate_duplicate_keys", 0);

		ValidationCase updateVersionedOwnedSource = this.updateCase(
			"Update_VersionedOwnedSource",
			"VersionedOwnedSource",
			"key",
			"source 1"
		);
		this.validate(updateVersionedOwnedSource, "validate_new_children_without_value", 5);

		ValidationCase updateUnownedNaturalOptionalManyToOneSource = this.updateCase(
			"Update_UnownedNaturalOptionalManyToOneSource",
			"UnownedNaturalOptionalManyToOneSource",
			"key",
			"source 1"
		);
		this.validate(updateUnownedNaturalOptionalManyToOneSource, "validate_missing_target", 1);

		// Every replace case is repeated as a patch that reads the input file of the replace case
		ValidationCase patchCompositeKeyReferenceSource = this.patchCase(
			"Patch_CompositeKeyReferenceSource",
			"CompositeKeyReferenceSource",
			"key",
			"source 1"
		);
		this.validate(
			patchCompositeKeyReferenceSource,
			"validate_existing_mapping",
			"Update_CompositeKeyReferenceSource",
			3
		);

		ValidationCase patchFinalProperties = this.patchCase("Patch_FinalProperties", "FinalProperties", "id", 1L);
		this.validate(patchFinalProperties, "validate_mutate_final", "Update_FinalProperties", 0);

		ValidationCase patchFinalReferenceKeySource = this.patchCase(
			"Patch_FinalReferenceKeySource",
			"FinalReferenceKeySource",
			"key",
			"source 1"
		);
		this.validate(
			patchFinalReferenceKeySource,
			"validate_target_with_category",
			"Update_FinalReferenceKeySource",
			2
		);
		this.validate(
			patchFinalReferenceKeySource,
			"validate_target_with_category_key",
			"Update_FinalReferenceKeySource",
			1
		);
		this.validate(patchFinalReferenceKeySource, "validate_target_without_category", 1);

		ValidationCase patchFinalReferenceKeyTarget = this.finalReferenceKeyTargetCase(
			"Patch_FinalReferenceKeyTarget",
			OperationMode.PATCH
		);
		this.validate(patchFinalReferenceKeyTarget, "changed_category", "Update_FinalReferenceKeyTarget", 2);
		this.validate(patchFinalReferenceKeyTarget, "changed_source", "Update_FinalReferenceKeyTarget", 2);
		this.validate(patchFinalReferenceKeyTarget, "without_source", "Update_FinalReferenceKeyTarget", 1);

		ValidationCase patchOwnedNaturalOneToManySource = this.patchCase(
			"Patch_OwnedNaturalOneToManySource",
			"OwnedNaturalOneToManySource",
			"key",
			"source 1"
		);
		this.validate(
			patchOwnedNaturalOneToManySource,
			"validate_duplicate_keys",
			"Update_OwnedNaturalOneToManySource",
			0
		);
		this.validate(patchOwnedNaturalOneToManySource, "validate_target_without_key", 0);
		this.validate(patchOwnedNaturalOneToManySource, "validate_new_target_with_source", 1);
		this.validate(patchOwnedNaturalOneToManySource, "validate_only_changed_property", 1);
		this.validate(patchOwnedNaturalOneToManySource, "validate_new_target_without_value", 1);

		ValidationCase patchOwnedNaturalOneToOneSource = this.patchCase(
			"Patch_OwnedNaturalOneToOneSource",
			"OwnedNaturalOneToOneSource",
			"key",
			"source 1"
		);
		this.validate(patchOwnedNaturalOneToOneSource, "validate_target_without_key", 1);

		ValidationCase patchOwnedNaturalOneToOneSourceWithoutTarget = this.patchCase(
			"Patch_OwnedNaturalOneToOneSource",
			"OwnedNaturalOneToOneSource",
			"key",
			"source 2"
		);
		this.validate(patchOwnedNaturalOneToOneSourceWithoutTarget, "validate_new_target_without_key", 1);
		this.validate(patchOwnedNaturalOneToOneSourceWithoutTarget, "validate_new_target_without_value", 1);

		ValidationCase patchOwnedSyntheticOneToManySource = this.patchCase(
			"Patch_OwnedSyntheticOneToManySource",
			"OwnedSyntheticOneToManySource",
			"id",
			1L
		);
		this.validate(patchOwnedSyntheticOneToManySource, "validate_new_target_without_value", 0);

		ValidationCase patchVersionedOwnedSource = this.patchCase(
			"Patch_VersionedOwnedSource",
			"VersionedOwnedSource",
			"key",
			"source 1"
		);
		this.validate(
			patchVersionedOwnedSource,
			"validate_new_children_without_value",
			"Update_VersionedOwnedSource",
			5
		);

		ValidationCase patchPropertiesOptional = this.patchCase(
			"Patch_PropertiesOptional",
			"PropertiesOptional",
			"propertiesOptionalId",
			1L
		);
		this.validate(
			patchPropertiesOptional,
			"validate_expected_primitive_actual_array",
			"Update_PropertiesOptional",
			0
		);
		this.validate(
			patchPropertiesOptional,
			"validate_expected_primitive_actual_missing",
			"Update_PropertiesOptional",
			0
		);
		this.validate(
			patchPropertiesOptional,
			"validate_expected_primitive_actual_null",
			"Update_PropertiesOptional",
			0
		);
		this.validate(
			patchPropertiesOptional,
			"validate_expected_primitive_actual_object",
			"Update_PropertiesOptional",
			0
		);
		this.validate(
			patchPropertiesOptional,
			"validate_expected_primitive_actual_string",
			"Update_PropertiesOptional",
			0
		);
		this.validate(patchPropertiesOptional, "validate_extra_properties", "Update_PropertiesOptional", 0);
		this.validate(patchPropertiesOptional, "validate_good", "Update_PropertiesOptional", 1);
		this.validate(patchPropertiesOptional, "validate_infinite_floating_point", "Update_PropertiesOptional", 0);
		this.validate(patchPropertiesOptional, "validate_mutation_context", "Update_PropertiesOptional", 2);
		this.validate(
			patchPropertiesOptional,
			"validate_version_expected_primitive_actual_object",
			"Update_PropertiesOptional",
			0
		);
		this.validate(patchPropertiesOptional, "validate_wrong_version", "Update_PropertiesOptional", 1);

		ValidationCase patchPropertiesRequired = this.patchCase(
			"Patch_PropertiesRequired",
			"PropertiesRequired",
			"propertiesRequiredId",
			1L
		);
		this.validate(
			patchPropertiesRequired,
			"validate_expected_primitive_actual_array",
			"Update_PropertiesRequired",
			0
		);
		this.validate(
			patchPropertiesRequired,
			"validate_expected_primitive_actual_missing",
			"Update_PropertiesRequired",
			0
		);
		this.validate(
			patchPropertiesRequired,
			"validate_expected_primitive_actual_null",
			"Update_PropertiesRequired",
			0
		);
		this.validate(
			patchPropertiesRequired,
			"validate_expected_primitive_actual_object",
			"Update_PropertiesRequired",
			0
		);
		this.validate(
			patchPropertiesRequired,
			"validate_expected_primitive_actual_string",
			"Update_PropertiesRequired",
			0
		);
		this.validate(patchPropertiesRequired, "validate_extra_properties", "Update_PropertiesRequired", 0);
		this.validate(patchPropertiesRequired, "validate_good", "Update_PropertiesRequired", 1);
		this.validate(patchPropertiesRequired, "validate_mutation_context", "Update_PropertiesRequired", 2);
		this.validate(
			patchPropertiesRequired,
			"validate_version_expected_primitive_actual_object",
			"Update_PropertiesRequired",
			0
		);

		ValidationCase patchUnownedNaturalOneToManySource = this.patchCase(
			"Patch_UnownedNaturalOneToManySource",
			"UnownedNaturalOneToManySource",
			"key",
			"source 1"
		);
		this.validate(
			patchUnownedNaturalOneToManySource,
			"validate_existing_target",
			"Update_UnownedNaturalOneToManySource",
			1
		);
		this.validate(
			patchUnownedNaturalOneToManySource,
			"validate_new_target_with_key",
			"Update_UnownedNaturalOneToManySource",
			1
		);
		this.validate(
			patchUnownedNaturalOneToManySource,
			"validate_new_target_without_key",
			"Update_UnownedNaturalOneToManySource",
			0
		);

		ValidationCase patchUnownedNaturalOneToManySourceWithTwoTargets = this.patchCase(
			"Patch_UnownedNaturalOneToManySource",
			"UnownedNaturalOneToManySource",
			"key",
			"source 2"
		);
		this.validate(
			patchUnownedNaturalOneToManySourceWithTwoTargets,
			"validate_omitted_target",
			"Update_UnownedNaturalOneToManySource",
			1
		);

		ValidationCase patchUnownedNaturalOptionalManyToOneSource = this.patchCase(
			"Patch_UnownedNaturalOptionalManyToOneSource",
			"UnownedNaturalOptionalManyToOneSource",
			"key",
			"source 1"
		);
		this.validate(
			patchUnownedNaturalOptionalManyToOneSource,
			"validate_missing_target",
			"Update_UnownedNaturalOptionalManyToOneSource",
			1
		);

		ValidationCase patchUnownedSyntheticOneToManySource = this.patchCase(
			"Patch_UnownedSyntheticOneToManySource",
			"UnownedSyntheticOneToManySource",
			"id",
			1L
		);
		this.validate(
			patchUnownedSyntheticOneToManySource,
			"validate_new_target_without_id",
			"Update_UnownedSyntheticOneToManySource",
			0
		);

		ValidationCase patchUnownedSyntheticOneToOneSource = this.patchCase(
			"Patch_UnownedSyntheticOneToOneSource",
			"UnownedSyntheticOneToOneSource",
			"id",
			1L
		);
		this.validate(
			patchUnownedSyntheticOneToOneSource,
			"validate_target_without_id",
			"Update_UnownedSyntheticOneToOneSource",
			0
		);

		Klass sharedNaturalForeignKeySameClassSource = this.domainModel.getClassByName(
			"SharedNaturalForeignKeySameClassSource"
		);
		var createSharedNaturalForeignKeySameClassSource = new ValidationCase(
			"Create_SharedNaturalForeignKeySameClassSource",
			sharedNaturalForeignKeySameClassSource,
			OperationMode.CREATE,
			Maps.immutable.with(sharedNaturalForeignKeySameClassSource.getDataTypePropertyByName("key"), "new source"),
			null
		);
		this.validate(
			createSharedNaturalForeignKeySameClassSource,
			"validate_filtered_target",
			"Update_SharedNaturalForeignKeySameClassSource",
			0
		);
		this.validate(
			this.updateCase(
				"Update_SharedNaturalForeignKeySameClassSource",
				"SharedNaturalForeignKeySameClassSource",
				"key",
				"source 1"
			),
			"validate_filtered_target",
			0
		);
		this.validate(
			this.patchCase(
				"Patch_SharedNaturalForeignKeySameClassSource",
				"SharedNaturalForeignKeySameClassSource",
				"key",
				"source 1"
			),
			"validate_filtered_target",
			"Update_SharedNaturalForeignKeySameClassSource",
			0
		);

		this.validate(
			this.ownedCreateCase("Create_SharedKeyForeignKeyChild", "SharedKeyForeignKeyChild"),
			"validate_with_parents",
			2
		);
		this.validate(
			this.ownedCreateCase("Create_SharedKeyForeignKeyChild", "SharedKeyForeignKeyChild"),
			"validate_parents_that_disagree",
			0
		);
	}

	@Test
	void synchronizeAllCases()
		throws IOException
	{
		ValidationCase updateCompositeKeyReferenceSource = this.updateCase(
			"Update_CompositeKeyReferenceSource",
			"CompositeKeyReferenceSource",
			"key",
			"source 1"
		);
		this.synchronize(
			updateCompositeKeyReferenceSource,
			"synchronize_existing_mapping",
			"CompositeKeyReferenceSourceWriterProjection",
			false,
			3
		);

		ValidationCase updateVersionedOwnedSource = this.updateCase(
			"Update_VersionedOwnedSource",
			"VersionedOwnedSource",
			"key",
			"source 1"
		);
		this.synchronize(
			updateVersionedOwnedSource,
			"synchronize_unstored_optional_owned_to_one_null",
			"VersionedOwnedSourceProjection",
			false,
			5
		);

		ValidationCase updateUnownedNaturalOptionalManyToOneSource = this.updateCase(
			"Update_UnownedNaturalOptionalManyToOneSource",
			"UnownedNaturalOptionalManyToOneSource",
			"key",
			"source 1"
		);
		this.synchronize(
			updateUnownedNaturalOptionalManyToOneSource,
			"synchronize_optional_unowned_to_one_missing",
			"UnownedNaturalOptionalManyToOneSourceProjection",
			true,
			1
		);

		ValidationCase updateUnownedSyntheticOneToOneSource = this.updateCase(
			"Update_UnownedSyntheticOneToOneSource",
			"UnownedSyntheticOneToOneSource",
			"id",
			2L
		);
		this.synchronize(
			updateUnownedSyntheticOneToOneSource,
			"synchronize_unowned_to_one_target_foreign_key",
			"UnownedSyntheticOneToOneSourceWriterProjection",
			true,
			3
		);

		ValidationCase updateUnownedSyntheticOptionalOneToOneSource = this.updateCase(
			"Update_UnownedSyntheticOptionalOneToOneSource",
			"UnownedSyntheticOptionalOneToOneSource",
			"id",
			2L
		);
		this.synchronize(
			updateUnownedSyntheticOptionalOneToOneSource,
			"synchronize_reassign_optional_target_foreign_key",
			"UnownedSyntheticOptionalOneToOneSourceWriterProjection",
			true,
			3
		);

		ValidationCase updateUnownedSyntheticOptionalOneToOneSourceWithoutTarget = this.updateCase(
			"Update_UnownedSyntheticOptionalOneToOneSource",
			"UnownedSyntheticOptionalOneToOneSource",
			"id",
			3L
		);
		// The target is required, so a source cannot give up its target, and the writer is never asked to clear it
		this.validate(updateUnownedSyntheticOptionalOneToOneSourceWithoutTarget, "validate_without_target", 0);

		ValidationCase updateFinalReferenceKeySource = this.updateCase(
			"Update_FinalReferenceKeySource",
			"FinalReferenceKeySource",
			"key",
			"source 1"
		);
		this.synchronize(
			updateFinalReferenceKeySource,
			"synchronize_target_with_category",
			"FinalReferenceKeySourceProjection",
			true,
			3
		);

		for (OperationMode mode : List.of(OperationMode.REPLACE, OperationMode.PATCH))
		{
			ValidationCase changedReference = this.finalReferenceKeyTargetCase("Update_FinalReferenceKeyTarget", mode);
			assertThatThrownBy(() ->
				this.synchronize(changedReference, "changed_category", "FinalReferenceKeySourceProjection", true)
			)
				.isInstanceOf(MithraBusinessException.class)
				.hasRootCauseInstanceOf(AssertionError.class)
				.hasRootCauseMessage(
					"Expected no change to final association end 'FinalReferenceKeyTarget.category: FinalReferenceKeyCategory[1..1]'. cool.klass.reladomo.persistent.writer.IncomingUpdateDataModelValidator must run first, and its errors must stop the request."
				);
			assertThatThrownBy(() ->
				this.synchronize(changedReference, "changed_source", "FinalReferenceKeySourceProjection", true)
			)
				.isInstanceOf(MithraBusinessException.class)
				.hasRootCauseInstanceOf(AssertionError.class)
				.hasRootCauseMessage(
					"Expected no change to final association end 'FinalReferenceKeyTarget.source: FinalReferenceKeySource[0..1]'. cool.klass.reladomo.persistent.writer.IncomingUpdateDataModelValidator must run first, and its errors must stop the request."
				);
		}
		this.synchronize(
			this.finalReferenceKeyTargetCase("Update_FinalReferenceKeyTarget", OperationMode.REPLACE),
			"without_source",
			"FinalReferenceKeySourceProjection",
			true,
			updateFinalReferenceKeySource.persistentInstance(),
			2
		);

		assertThatThrownBy(() ->
			this.synchronize(
				this.finalReferenceKeyTargetCase("Update_FinalReferenceKeyTarget", OperationMode.REPLACE),
				"null_source",
				"FinalReferenceKeySourceProjection",
				true
			)
		)
			.isInstanceOf(MithraBusinessException.class)
			.hasRootCauseInstanceOf(AssertionError.class)
			.hasRootCauseMessage(
				"Expected no change to final association end 'FinalReferenceKeyTarget.source: FinalReferenceKeySource[0..1]'. cool.klass.reladomo.persistent.writer.IncomingUpdateDataModelValidator must run first, and its errors must stop the request."
			);

		ValidationCase updateSharedKeySource = this.updateCase("Update_SharedKeySource", "SharedKeySource", "id");
		this.synchronize(updateSharedKeySource, "synchronize_both_details", "SharedKeySourceProjection", true, 3);

		ValidationCase updatePrivateReferenceSource = this.updateCase(
			"Update_PrivateReferenceSource",
			"PrivateReferenceSource",
			"key",
			"source 1"
		);
		// TODO: Leave a private association end as it is, since no request can send one
		assertThatThrownBy(() ->
			this.synchronize(
				updatePrivateReferenceSource,
				"synchronize_without_target",
				"PrivateReferenceSourceProjection",
				true
			)
		)
			.isInstanceOf(MithraBusinessException.class)
			.hasRootCauseInstanceOf(AssertionError.class)
			.hasRootCauseMessage(
				"Expected value for required unowned association end 'PrivateReferenceSource.target: PrivateReferenceTarget[1..1]' but value was missing. cool.klass.deserializer.json.RequiredPropertiesValidator must run first, and its errors must stop the request."
			);

		ValidationCase updateSharedNaturalForeignKeySameClassSource = this.updateCase(
			"Update_SharedNaturalForeignKeySameClassSource",
			"SharedNaturalForeignKeySameClassSource",
			"key",
			"source 1"
		);
		this.synchronize(
			updateSharedNaturalForeignKeySameClassSource,
			"synchronize_unfiltered_target",
			"SharedNaturalForeignKeySameClassSourceProjection",
			true,
			3
		);

		ValidationCase updatePrivatePropertyOwner = this.updateCase(
			"Update_PrivatePropertyOwner",
			"PrivatePropertyOwner",
			"key",
			"owner 1"
		);
		assertThatThrownBy(() ->
			this.synchronize(
				updatePrivatePropertyOwner,
				"synchronize_without_private_values",
				"PrivatePropertyOwnerProjection",
				true
			)
		)
			.isInstanceOf(IllegalStateException.class)
			.hasMessage(
				"May not set required property to null: 'PrivatePropertyOwner.requiredPrivateValue: String private'"
			);

		this.synchronize(
			updatePrivatePropertyOwner,
			"synchronize_private_value",
			"PrivatePropertyOwnerProjection",
			true
		);
		Klass privatePropertyOwner = updatePrivatePropertyOwner.klass();
		assertThat(
			this.reladomoDataStore.getDataTypeProperty(
				updatePrivatePropertyOwner.persistentInstance(),
				privatePropertyOwner,
				privatePropertyOwner.getDataTypePropertyByName("privateValue")
			)
		).isEqualTo("private value 2");

		this.synchronize(
			updatePrivatePropertyOwner,
			"synchronize_without_private_value",
			"PrivatePropertyOwnerProjection",
			true
		);
		assertThat(
			this.reladomoDataStore.getDataTypeProperty(
				updatePrivatePropertyOwner.persistentInstance(),
				privatePropertyOwner,
				privatePropertyOwner.getDataTypePropertyByName("privateValue")
			)
		).isNull();
	}

	@Test
	void createAllCases()
		throws IOException
	{
		this.create(
			this.ownedCreateCase("Create_CompositeKeyReferenceSource", "CompositeKeyReferenceSource"),
			"create_with_mapping",
			"CompositeKeyReferenceSourceWriterProjection",
			2
		);

		this.create(
			this.ownedCreateCase("Create_OwnedNaturalOneToOne", "OwnedNaturalOneToOneSource"),
			"create_with_owned_child",
			"OwnedNaturalOneToOneSourceWriterProjection",
			1
		);
		this.create(
			this.ownedCreateCase("Create_OwnedSyntheticOneToOne", "OwnedSyntheticOneToOneSource"),
			"create_with_owned_child",
			"OwnedSyntheticOneToOneSourceProjection",
			3
		);
		this.create(
			this.ownedCreateCase("Create_OwnedNaturalOneToMany", "OwnedNaturalOneToManySource"),
			"create_with_owned_children",
			"OwnedNaturalOneToManySourceProjection",
			1
		);
		this.create(
			this.ownedCreateCase("Create_OwnedSyntheticOneToMany", "OwnedSyntheticOneToManySource"),
			"create_with_owned_children",
			"OwnedSyntheticOneToManySourceWriterProjection",
			3
		);
		this.create(
			this.ownedCreateCase("Create_VersionedOwnedSource", "VersionedOwnedSource"),
			"create_with_owned_descendants",
			"VersionedOwnedSourceProjection",
			5
		);

		this.create(
			this.ownedCreateCase("Create_SharedKeySourceDetail", "SharedKeySourceDetail"),
			"create_for_existing_source",
			"SharedKeySourceDetailWriterProjection",
			1
		);
		this.create(
			this.ownedCreateCase("Create_SharedKeySourceMoreDetail", "SharedKeySourceMoreDetail"),
			"create_for_existing_source",
			"SharedKeySourceMoreDetailWriterProjection",
			1
		);

		// TODO: Leave a private association end as it is, since no request can send one
		assertThatThrownBy(() ->
			this.create(
				this.ownedCreateCase("Create_PrivateReferenceSource", "PrivateReferenceSource"),
				"create_without_target",
				"PrivateReferenceSourceProjection"
			)
		)
			.isInstanceOf(MithraBusinessException.class)
			.hasRootCauseInstanceOf(AssertionError.class)
			.hasRootCauseMessage(
				"Expected value for required unowned association end 'PrivateReferenceSource.target: PrivateReferenceTarget[1..1]' but value was missing. cool.klass.deserializer.json.RequiredPropertiesValidator must run first, and its errors must stop the request."
			);

		// TODO: Report a key that already exists as a validation error, so that these creates are never attempted
		// The detail fails on insert, and the source with owned children fails earlier because its children exist
		assertThatThrownBy(() ->
			this.create(
				this.ownedCreateCase("Create_SharedKeySourceDetail", "SharedKeySourceDetail"),
				"create_for_existing_source",
				"SharedKeySourceDetailWriterProjection"
			)
		)
			.isInstanceOf(MithraUniqueIndexViolationException.class)
			.hasMessageStartingWith(
				"In object cool.klass.xample.coverage.SharedKeySourceDetailDatabaseObject insert failed Unique index or primary key violation"
			);
		assertThatThrownBy(() ->
			this.create(
				this.ownedCreateCase("Create_OwnedNaturalOneToMany", "OwnedNaturalOneToManySource"),
				"create_with_owned_children",
				"OwnedNaturalOneToManySourceProjection"
			)
		)
			.isInstanceOf(MithraBusinessException.class)
			.hasRootCauseInstanceOf(AssertionError.class)
			.hasRootCauseMessage("REPLACE");

		this.create(
			this.ownedCreateCase("Create_SharedKeyForeignKeyChild", "SharedKeyForeignKeyChild"),
			"create_with_parents",
			"SharedKeyForeignKeyChildWriterProjection",
			2
		);

		this.create(
			this.ownedCreateCase("Create_PrivatePropertyOwner", "PrivatePropertyOwner"),
			"create_with_private_value",
			"PrivatePropertyOwnerProjection"
		);
		Klass privatePropertyOwner = this.domainModel.getClassByName("PrivatePropertyOwner");
		Object createdPrivatePropertyOwner = this.reladomoDataStore.findByKey(
			privatePropertyOwner,
			Maps.immutable.with(privatePropertyOwner.getDataTypePropertyByName("key"), "owner 3")
		);
		assertThat(
			this.reladomoDataStore.getDataTypeProperty(
				createdPrivatePropertyOwner,
				privatePropertyOwner,
				privatePropertyOwner.getDataTypePropertyByName("privateValue")
			)
		).isEqualTo("private value 3");
	}

	@Nonnull
	private ValidationCase ownedCreateCase(String caseName, String className)
	{
		Klass klass = this.domainModel.getClassByName(className);
		return new ValidationCase(caseName, klass, OperationMode.CREATE, Maps.immutable.empty(), null);
	}

	private void create(
		ValidationCase validationCase,
		String testName,
		String projectionName,
		int expectedDatabaseCount
	)
		throws IOException
	{
		MutableList<Object> persistentInstances = Lists.mutable.empty();
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
			persistentInstances.add(this.create(validationCase, testName))
		);
		this.assertPersistentInstance(validationCase, testName, projectionName, persistentInstances.getOnly());
	}

	private void create(ValidationCase validationCase, String testName, String projectionName)
		throws IOException
	{
		Object persistentInstance = this.create(validationCase, testName);
		this.assertPersistentInstance(validationCase, testName, projectionName, persistentInstance);
	}

	private Object create(ValidationCase validationCase, String testName)
		throws IOException
	{
		String prefix = this.getClass().getSimpleName() + '.' + validationCase.name() + '.' + testName;
		String incomingJson = FileSlurper.slurp(prefix + ".json5", this.getClass());
		var incomingInstance = (ObjectNode) this.objectMapper.readTree(incomingJson);

		var mutationContext = new MutationContext(
			Optional.of("test user 1"),
			Instant.parse("1999-12-31T23:59:59.999Z"),
			validationCase.propertyDataFromUrl()
		);
		var persistentCreator = new PersistentCreator(mutationContext, this.reladomoDataStore);
		Klass klass = validationCase.klass();
		MapIterable<DataTypeProperty, Object> keys = persistentCreator.resolveKeysForCreate(klass, incomingInstance);
		return persistentCreator.create(klass, keys, incomingInstance);
	}

	private void assertPersistentInstance(
		ValidationCase validationCase,
		String testName,
		String projectionName,
		Object persistentInstance
	)
		throws IOException
	{
		String prefix = this.getClass().getSimpleName() + '.' + validationCase.name() + '.' + testName;
		Projection projection = this.domainModel.getProjectionByName(projectionName);
		this.jsonMatchExtension.assertFileContents(
			prefix + ".json",
			this.serialize(persistentInstance, (Klass) projection.getClassifier(), projection)
		);
	}

	@Nonnull
	private ValidationCase createCase(String caseName, String className, String keyPropertyName)
	{
		Klass klass = this.domainModel.getClassByName(className);
		DataTypeProperty keyProperty = klass.getDataTypePropertyByName(keyPropertyName);
		return new ValidationCase(caseName, klass, OperationMode.CREATE, Maps.immutable.with(keyProperty, 1L), null);
	}

	@Nonnull
	private ValidationCase updateCase(String caseName, String className, String keyPropertyName)
	{
		return this.updateCase(caseName, className, keyPropertyName, 1L);
	}

	@Nonnull
	private ValidationCase updateCase(String caseName, String className, String keyPropertyName, Object key)
	{
		return this.existingInstanceCase(caseName, className, keyPropertyName, key, OperationMode.REPLACE);
	}

	@Nonnull
	private ValidationCase patchCase(String caseName, String className, String keyPropertyName, Object key)
	{
		return this.existingInstanceCase(caseName, className, keyPropertyName, key, OperationMode.PATCH);
	}

	@Nonnull
	private ValidationCase existingInstanceCase(
		String caseName,
		String className,
		String keyPropertyName,
		Object key,
		OperationMode operationMode
	)
	{
		Klass klass = this.domainModel.getClassByName(className);
		DataTypeProperty keyProperty = klass.getDataTypePropertyByName(keyPropertyName);
		ImmutableMap<DataTypeProperty, Object> keys = Maps.immutable.with(keyProperty, key);
		Object persistentInstance = this.reladomoDataStore.findByKey(klass, keys);
		return new ValidationCase(caseName, klass, operationMode, keys, persistentInstance);
	}

	@Nonnull
	private ValidationCase finalReferenceKeyTargetCase(String caseName, OperationMode operationMode)
	{
		Klass klass = this.domainModel.getClassByName("FinalReferenceKeyTarget");
		ImmutableMap<DataTypeProperty, Object> keys = Maps.immutable.with(
			klass.getDataTypePropertyByName("sourceKey"),
			"source 1",
			klass.getDataTypePropertyByName("categoryKey"),
			"category 1"
		);
		Object persistentInstance = this.reladomoDataStore.findByKey(klass, keys);
		return new ValidationCase(caseName, klass, operationMode, keys, persistentInstance);
	}

	private void validate(ValidationCase validationCase, String testName, int expectedDatabaseCount)
		throws JsonProcessingException
	{
		this.validate(validationCase, testName, validationCase.name(), expectedDatabaseCount);
	}

	private void validate(
		ValidationCase validationCase,
		String testName,
		String inputCaseName,
		int expectedDatabaseCount
	)
		throws JsonProcessingException
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
			this.validate(validationCase, testName, inputCaseName)
		);
	}

	/**
	 * Validates the input file of another case, so that several operations share one request body.
	 * The expected errors and warnings are still recorded under the name of {@code validationCase}.
	 */
	private void validate(ValidationCase validationCase, String testName, String inputCaseName)
		throws JsonProcessingException
	{
		String prefix = this.getClass().getSimpleName() + '.' + validationCase.name() + '.' + testName;
		String inputPrefix = this.getClass().getSimpleName() + '.' + inputCaseName + '.' + testName;
		String incomingJson = FileSlurper.slurp(inputPrefix + ".json5", this.getClass());
		var incomingInstance = (ObjectNode) this.objectMapper.readTree(incomingJson);

		ValidationResult result = this.performValidation(validationCase, incomingInstance);

		this.jsonMatchExtension.assertFileContents(
			prefix + ".errors.json",
			this.objectMapper.writeValueAsString(result.errors())
		);

		this.jsonMatchExtension.assertFileContents(
			prefix + ".warnings.json",
			this.objectMapper.writeValueAsString(result.warnings())
		);
	}

	private void synchronize(
		ValidationCase validationCase,
		String testName,
		String projectionName,
		boolean expectedMutationOccurred,
		int expectedDatabaseCount
	)
		throws IOException
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
			this.synchronize(validationCase, testName, expectedMutationOccurred)
		);
		this.assertPersistentInstance(validationCase, testName, projectionName, validationCase.persistentInstance());
	}

	private void synchronize(
		ValidationCase validationCase,
		String testName,
		String projectionName,
		boolean expectedMutationOccurred
	)
		throws IOException
	{
		this.synchronize(validationCase, testName, expectedMutationOccurred);
		this.assertPersistentInstance(validationCase, testName, projectionName, validationCase.persistentInstance());
	}

	private void synchronize(
		ValidationCase validationCase,
		String testName,
		String projectionName,
		boolean expectedMutationOccurred,
		Object recordedInstance,
		int expectedDatabaseCount
	)
		throws IOException
	{
		ReladomoDatabaseCountExtension.assertDatabaseCount(expectedDatabaseCount, () ->
			this.synchronize(validationCase, testName, expectedMutationOccurred)
		);
		this.assertPersistentInstance(validationCase, testName, projectionName, recordedInstance);
	}

	private void synchronize(ValidationCase validationCase, String testName, boolean expectedMutationOccurred)
		throws IOException
	{
		String prefix = this.getClass().getSimpleName() + '.' + validationCase.name() + '.' + testName;
		String incomingJson = FileSlurper.slurp(prefix + ".json5", this.getClass());
		var incomingInstance = (ObjectNode) this.objectMapper.readTree(incomingJson);

		var mutationContext = new MutationContext(
			Optional.of("test user 1"),
			Instant.parse("1999-12-31T23:59:59.999Z"),
			validationCase.propertyDataFromUrl()
		);
		PersistentSynchronizer persistentSynchronizer =
			validationCase.mode() == OperationMode.PATCH ?
				new PersistentPatcher(mutationContext, this.reladomoDataStore) :
				new PersistentReplacer(mutationContext, this.reladomoDataStore);
		Klass klass = validationCase.klass();
		Object persistentInstance = validationCase.persistentInstance();
		boolean mutationOccurred = this.reladomoDataStore.runInTransaction((transaction) ->
			persistentSynchronizer.synchronize(klass, persistentInstance, incomingInstance)
		);
		assertThat(mutationOccurred).as(prefix).isEqualTo(expectedMutationOccurred);
	}

	private String serialize(Object persistentInstance, Klass klass, Projection projection)
		throws IOException
	{
		var metadata = new KlassResponseMetadata(
			Optional.empty(),
			Optional.empty(),
			Multiplicity.ONE_TO_ONE,
			klass,
			projection,
			Instant.parse("1999-12-31T23:59:59.999Z"),
			Optional.empty(),
			Optional.empty()
		);
		var serializer = new ReladomoContextJsonSerializer(this.domainModel, this.reladomoDataStore, metadata);

		var writer = new StringWriter();
		try (JsonGenerator jsonGenerator = this.objectMapper.createGenerator(writer))
		{
			serializer.serialize(
				(MithraObject) persistentInstance,
				jsonGenerator,
				this.objectMapper.getSerializerProviderInstance()
			);
		}
		return writer.toString();
	}

	@Nonnull
	private ValidationResult performValidation(ValidationCase validationCase, @Nonnull ObjectNode incomingInstance)
	{
		Klass klass = validationCase.klass();
		ImmutableMap<DataTypeProperty, Object> propertyDataFromUrl = validationCase.propertyDataFromUrl();
		propertyDataFromUrl.forEachKey((property) -> assertThat(property.getOwningClassifier()).isSameAs(klass));

		MutableList<String> errors = Lists.mutable.empty();
		MutableList<String> warnings = Lists.mutable.empty();

		ObjectNodeTypeCheckingValidator.validate(errors, incomingInstance, klass);

		RequiredPropertiesValidator.validate(errors, warnings, klass, incomingInstance, validationCase.mode());

		if (errors.notEmpty())
		{
			// Resources reject the request here, so the validators that query the database only see correctly typed json
			return new ValidationResult(errors.toImmutable(), warnings.toImmutable());
		}

		var mutationContext = new MutationContext(
			Optional.of("test user 1"),
			Instant.parse("1999-12-31T23:59:59.999Z"),
			propertyDataFromUrl
		);

		Optional<Klass> userClass = this.domainModel.getUserClass();
		if (validationCase.mode() == OperationMode.CREATE)
		{
			IncomingCreateDataModelValidator.validate(
				this.reladomoDataStore,
				userClass,
				klass,
				mutationContext,
				incomingInstance,
				errors,
				warnings
			);
		}
		else
		{
			IncomingUpdateDataModelValidator.validate(
				this.reladomoDataStore,
				userClass,
				klass,
				validationCase.mode(),
				mutationContext,
				validationCase.persistentInstance(),
				incomingInstance,
				errors,
				warnings
			);
		}

		return new ValidationResult(errors.toImmutable(), warnings.toImmutable());
	}

	@Nonnull
	private static ObjectMapper getObjectMapper()
	{
		ObjectMapper objectMapper = Jackson.newObjectMapper();
		ObjectMapperConfig.configure(objectMapper);
		return objectMapper;
	}

	@Nonnull
	private static ReladomoDataStore getReladomoDataStore()
	{
		String seed = IncomingCreateDataModelValidator.class.getSimpleName();
		var uuidSupplier = new SeedUUIDSupplier(seed);
		return new ReladomoDataStore(uuidSupplier, 1);
	}

	private static DomainModel getDomainModel(ObjectMapper objectMapper)
	{
		var domainModelCompilerFactory = new DomainModelCompilerFactory();
		domainModelCompilerFactory.setSourcePackages(
			List.of("cool.klass.xample.coverage", "cool.klass.reladomo.persistent.writer.test.projection")
		);
		domainModelCompilerFactory.setColorScheme("dark");
		return domainModelCompilerFactory.createDomainModel(objectMapper);
	}

	private record ValidationCase(
		String name,
		Klass klass,
		OperationMode mode,
		ImmutableMap<DataTypeProperty, Object> propertyDataFromUrl,
		Object persistentInstance
	)
	{
	}

	private record ValidationResult(ImmutableList<String> errors, ImmutableList<String> warnings)
	{
	}
}
