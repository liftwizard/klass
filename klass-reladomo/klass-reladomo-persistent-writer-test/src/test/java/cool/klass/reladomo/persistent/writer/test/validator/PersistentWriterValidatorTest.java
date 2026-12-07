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
import java.util.function.Function;

import javax.annotation.Nonnull;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gs.fw.common.mithra.MithraObject;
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
import cool.klass.reladomo.persistent.writer.PersistentDeleter;
import cool.klass.reladomo.persistent.writer.PersistentReplacer;
import cool.klass.serialization.jackson.response.KlassResponseMetadata;
import cool.klass.serialization.jackson.response.reladomo.ReladomoContextJsonSerializer;
import cool.klass.xample.coverage.ManagersHaveReports;
import cool.klass.xample.coverage.ManagersHaveReportsFinder;
import cool.klass.xample.coverage.ManagersHaveReportsList;
import cool.klass.xample.coverage.NaturalManyToMany;
import cool.klass.xample.coverage.NaturalManyToManyFinder;
import cool.klass.xample.coverage.NaturalManyToManyList;
import cool.klass.xample.coverage.SyntheticManyToMany;
import cool.klass.xample.coverage.SyntheticManyToManyFinder;
import cool.klass.xample.coverage.SyntheticManyToManyList;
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
import org.eclipse.collections.api.map.MutableMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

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
		"test-data/cool.klass.xample.coverage.UnownedNaturalOneToManySource.csv",
		"test-data/cool.klass.xample.coverage.UnownedNaturalOneToManyTarget.csv",
		"test-data/cool.klass.xample.coverage.FinalReferenceKeySource.csv",
		"test-data/cool.klass.xample.coverage.FinalReferenceKeyCategory.csv",
		"test-data/cool.klass.xample.coverage.FinalReferenceKeyTarget.csv",
		"test-data/cool.klass.xample.coverage.OwnedNaturalOneToManySource.csv",
		"test-data/cool.klass.xample.coverage.NaturalManyToManySource.csv",
		"test-data/cool.klass.xample.coverage.NaturalManyToManyTargetParent.csv",
		"test-data/cool.klass.xample.coverage.NaturalManyToManyTarget.csv",
		"test-data/cool.klass.xample.coverage.NaturalManyToMany.csv",
		"test-data/cool.klass.xample.coverage.SyntheticManyToManySource.csv",
		"test-data/cool.klass.xample.coverage.SyntheticManyToManySourceVersion.csv",
		"test-data/cool.klass.xample.coverage.SyntheticManyToManyTarget.csv",
		"test-data/cool.klass.xample.coverage.SyntheticManyToMany.csv",
		"test-data/cool.klass.xample.coverage.ManyToManySelf.csv",
		"test-data/cool.klass.xample.coverage.ManagersHaveReports.csv"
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
		this.validate(createPropertiesOptional, "validate_good");
		this.validate(createPropertiesOptional, "validate_mutation_context");
		this.validate(createPropertiesOptional, "validate_extra_properties");
		this.validate(createPropertiesOptional, "validate_expected_primitive_actual_missing");
		this.validate(createPropertiesOptional, "validate_expected_primitive_actual_array");
		this.validate(createPropertiesOptional, "validate_expected_primitive_actual_object");
		this.validate(createPropertiesOptional, "validate_expected_primitive_actual_null");
		this.validate(createPropertiesOptional, "validate_expected_primitive_actual_string");
		this.validate(createPropertiesOptional, "validate_version_expected_primitive_actual_object");

		ValidationCase createPropertiesRequired = this.createCase(
			"Create_PropertiesRequired",
			"PropertiesRequired",
			"propertiesRequiredId"
		);
		this.validate(createPropertiesRequired, "validate_good");
		this.validate(createPropertiesRequired, "validate_extra_properties");
		this.validate(createPropertiesRequired, "validate_mutation_context");
		this.validate(createPropertiesRequired, "validate_expected_primitive_actual_missing");
		this.validate(createPropertiesRequired, "validate_expected_primitive_actual_array");
		this.validate(createPropertiesRequired, "validate_expected_primitive_actual_object");
		this.validate(createPropertiesRequired, "validate_expected_primitive_actual_null");
		this.validate(createPropertiesRequired, "validate_expected_primitive_actual_string");
		this.validate(createPropertiesRequired, "validate_version_expected_primitive_actual_object");

		var createOwnedNaturalOneToMany = new ValidationCase(
			"Create_OwnedNaturalOneToMany",
			this.domainModel.getClassByName("OwnedNaturalOneToManySource"),
			OperationMode.CREATE,
			Maps.immutable.empty(),
			null
		);
		this.validate(createOwnedNaturalOneToMany, "validate_good");
		this.validate(createOwnedNaturalOneToMany, "validate_backwards_association_end");
		this.validate(createOwnedNaturalOneToMany, "validate_duplicate_keys");
		this.validate(createOwnedNaturalOneToMany, "validate_extra_properties");
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_missing");
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_array");
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_object");
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_null");
		this.validate(createOwnedNaturalOneToMany, "validate_expected_actual_boolean");

		var createVersionedOwnedSource = new ValidationCase(
			"Create_VersionedOwnedSource",
			this.domainModel.getClassByName("VersionedOwnedSource"),
			OperationMode.CREATE,
			Maps.immutable.empty(),
			null
		);
		this.validate(createVersionedOwnedSource, "validate_optional_owned_to_one_missing");

		var createCompositeKeyReferenceSource = new ValidationCase(
			"Create_CompositeKeyReferenceSource",
			this.domainModel.getClassByName("CompositeKeyReferenceSource"),
			OperationMode.CREATE,
			Maps.immutable.empty(),
			null
		);
		this.validate(createCompositeKeyReferenceSource, "validate_existing_target");
		this.validate(createCompositeKeyReferenceSource, "validate_missing_target");
		this.validate(createCompositeKeyReferenceSource, "validate_target_without_parent");
		this.validate(createCompositeKeyReferenceSource, "validate_duplicate_mappings");

		ValidationCase updateCompositeKeyReferenceSource = this.updateCase(
			"Update_CompositeKeyReferenceSource",
			"CompositeKeyReferenceSource",
			"key",
			"source 1"
		);
		this.validate(updateCompositeKeyReferenceSource, "validate_existing_mapping");

		ValidationCase updatePropertiesOptional = this.updateCase(
			"Update_PropertiesOptional",
			"PropertiesOptional",
			"propertiesOptionalId"
		);
		this.validate(updatePropertiesOptional, "validate_good");
		this.validate(updatePropertiesOptional, "validate_mutation_context");
		this.validate(updatePropertiesOptional, "validate_wrong_version");
		this.validate(updatePropertiesOptional, "validate_extra_properties");
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_missing");
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_array");
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_object");
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_null");
		this.validate(updatePropertiesOptional, "validate_expected_primitive_actual_string");
		this.validate(updatePropertiesOptional, "validate_version_expected_primitive_actual_object");
		this.validate(updatePropertiesOptional, "validate_infinite_floating_point");

		ValidationCase updatePropertiesRequired = this.updateCase(
			"Update_PropertiesRequired",
			"PropertiesRequired",
			"propertiesRequiredId"
		);
		this.validate(updatePropertiesRequired, "validate_good");
		this.validate(updatePropertiesRequired, "validate_mutation_context");
		this.validate(updatePropertiesRequired, "validate_extra_properties");
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_missing");
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_array");
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_object");
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_null");
		this.validate(updatePropertiesRequired, "validate_expected_primitive_actual_string");
		this.validate(updatePropertiesRequired, "validate_version_expected_primitive_actual_object");

		ValidationCase updateFinalProperties = this.updateCase("Update_FinalProperties", "FinalProperties", "id");
		this.validate(updateFinalProperties, "validate_mutate_final");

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
		this.validate(updateUnownedNaturalOneToMany, "validate_existing_target");
		this.validate(updateUnownedNaturalOneToMany, "validate_new_target_with_key");
		this.validate(updateUnownedNaturalOneToMany, "validate_new_target_without_key");

		ValidationCase updateUnownedNaturalOneToManyWithTwoTargets = this.updateCase(
			"Update_UnownedNaturalOneToManySource",
			"UnownedNaturalOneToManySource",
			"key",
			"source 2"
		);
		this.validate(updateUnownedNaturalOneToManyWithTwoTargets, "validate_omitted_target");

		// The json validation requires a generated id only on a one-to-one reference, so these reach the validators that query the database
		ValidationCase updateUnownedSyntheticOneToMany = this.updateCase(
			"Update_UnownedSyntheticOneToManySource",
			"UnownedSyntheticOneToManySource",
			"id"
		);
		this.validate(updateUnownedSyntheticOneToMany, "validate_new_target_without_id");

		ValidationCase createUnownedSyntheticOneToOne = this.createCase(
			"Create_UnownedSyntheticOneToOneSource",
			"UnownedSyntheticOneToOneSource",
			"id"
		);
		this.validate(createUnownedSyntheticOneToOne, "validate_target_without_id");

		ValidationCase createUnownedSyntheticOneToMany = this.createCase(
			"Create_UnownedSyntheticOneToManySource",
			"UnownedSyntheticOneToManySource",
			"id"
		);
		this.validate(createUnownedSyntheticOneToMany, "validate_target_without_id");

		ValidationCase updateUnownedSyntheticOneToOne = this.updateCase(
			"Update_UnownedSyntheticOneToOneSource",
			"UnownedSyntheticOneToOneSource",
			"id"
		);
		this.validate(updateUnownedSyntheticOneToOne, "validate_target_without_id");

		ValidationCase updateFinalReferenceKeySource = this.updateCase(
			"Update_FinalReferenceKeySource",
			"FinalReferenceKeySource",
			"key",
			"source 1"
		);
		this.validate(updateFinalReferenceKeySource, "validate_target_with_category");
		this.validate(updateFinalReferenceKeySource, "validate_target_with_category_key");
		this.validate(updateFinalReferenceKeySource, "validate_target_without_category");

		ValidationCase updateOwnedNaturalOneToManySource = this.updateCase(
			"Update_OwnedNaturalOneToManySource",
			"OwnedNaturalOneToManySource",
			"key",
			"source 1"
		);
		this.validate(updateOwnedNaturalOneToManySource, "validate_duplicate_keys");

		ValidationCase patchFinalReferenceKeySource = this.patchCase(
			"Patch_FinalReferenceKeySource",
			"FinalReferenceKeySource",
			"key",
			"source 1"
		);
		this.validate(patchFinalReferenceKeySource, "validate_target_without_category");

		ValidationCase patchOwnedNaturalOneToManySource = this.patchCase(
			"Patch_OwnedNaturalOneToManySource",
			"OwnedNaturalOneToManySource",
			"key",
			"source 1"
		);
		// TODO: A patched child without its key is skipped silently instead of being reported
		this.validate(patchOwnedNaturalOneToManySource, "validate_target_without_key");

		ValidationCase updateUnownedNaturalOptionalManyToOneSource = this.updateCase(
			"Update_UnownedNaturalOptionalManyToOneSource",
			"UnownedNaturalOptionalManyToOneSource",
			"key",
			"source 1"
		);
		this.validate(updateUnownedNaturalOptionalManyToOneSource, "validate_missing_target");

		ValidationCase createNaturalManyToManySource = this.ownedCreateCase(
			"Create_NaturalManyToManySource",
			"NaturalManyToManySource"
		);
		this.validate(createNaturalManyToManySource, "create_with_links");
		this.validate(createNaturalManyToManySource, "create_with_no_links");
		this.validate(createNaturalManyToManySource, "create_without_links");
		this.validate(createNaturalManyToManySource, "create_with_null_links");
		this.validate(createNaturalManyToManySource, "create_with_duplicate_links");
		this.validate(createNaturalManyToManySource, "create_with_keyless_link");
		this.validate(createNaturalManyToManySource, "create_with_unknown_link");
		this.validate(createNaturalManyToManySource, "create_with_link_extra_fields");

		ValidationCase updateNaturalManyToManySource = this.updateCase(
			"Update_NaturalManyToManySource",
			"NaturalManyToManySource",
			"key",
			"source 1"
		);
		this.validate(updateNaturalManyToManySource, "replace_adding_link");
		this.validate(updateNaturalManyToManySource, "replace_removing_link");
		this.validate(updateNaturalManyToManySource, "replace_with_no_links");
		this.validate(updateNaturalManyToManySource, "replace_without_links");
		this.validate(updateNaturalManyToManySource, "replace_with_null_links");
		this.validate(updateNaturalManyToManySource, "replace_duplicate_links");
		this.validate(updateNaturalManyToManySource, "replace_unknown_link");

		ValidationCase patchNaturalManyToManySource = this.patchCase(
			"Patch_NaturalManyToManySource",
			"NaturalManyToManySource",
			"key",
			"source 1"
		);
		this.validate(patchNaturalManyToManySource, "patch_without_links");
		this.validate(patchNaturalManyToManySource, "patch_with_null_links");
		this.validate(patchNaturalManyToManySource, "patch_with_no_links");

		ValidationCase createSyntheticManyToManySource = this.createCase(
			"Create_SyntheticManyToManySource",
			"SyntheticManyToManySource",
			"id"
		);
		this.validate(createSyntheticManyToManySource, "create_with_links");
		this.validate(createSyntheticManyToManySource, "create_with_no_links");
		this.validate(createSyntheticManyToManySource, "create_without_links");
		this.validate(createSyntheticManyToManySource, "create_with_keyless_link");

		ValidationCase updateSyntheticManyToManySource = this.updateCase(
			"Update_SyntheticManyToManySource",
			"SyntheticManyToManySource",
			"id"
		);
		this.validate(updateSyntheticManyToManySource, "replace_adding_link");
		this.validate(updateSyntheticManyToManySource, "replace_removing_link");
		this.validate(updateSyntheticManyToManySource, "replace_keyless_link");
		this.validate(updateSyntheticManyToManySource, "replace_with_no_links");
		this.validate(updateSyntheticManyToManySource, "replace_without_links");

		ValidationCase patchSyntheticManyToManySource = this.patchCase(
			"Patch_SyntheticManyToManySource",
			"SyntheticManyToManySource",
			"id",
			1L
		);
		this.validate(patchSyntheticManyToManySource, "patch_without_links");
		this.validate(patchSyntheticManyToManySource, "patch_with_null_links");
		this.validate(patchSyntheticManyToManySource, "patch_with_no_links");

		this.validate(
			this.ownedCreateCase("Create_NaturalManyToManyTarget", "NaturalManyToManyTarget"),
			"with_sources"
		);

		Klass naturalManyToManyTarget = this.domainModel.getClassByName("NaturalManyToManyTarget");
		ImmutableMap<DataTypeProperty, Object> naturalManyToManyTargetKeys = Maps.immutable.with(
			naturalManyToManyTarget.getDataTypePropertyByName("parentKey"),
			"parent 1",
			naturalManyToManyTarget.getDataTypePropertyByName("name"),
			"target 1"
		);
		var updateNaturalManyToManyTarget = new ValidationCase(
			"Update_NaturalManyToManyTarget",
			naturalManyToManyTarget,
			OperationMode.REPLACE,
			naturalManyToManyTargetKeys,
			this.reladomoDataStore.findByKey(naturalManyToManyTarget, naturalManyToManyTargetKeys)
		);
		this.validate(updateNaturalManyToManyTarget, "with_sources");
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
			false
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
			false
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
			true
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
			true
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
			true
		);

		ValidationCase updateUnownedSyntheticOptionalOneToOneSourceToClear = this.updateCase(
			"Update_UnownedSyntheticOptionalOneToOneSource",
			"UnownedSyntheticOptionalOneToOneSource",
			"id",
			3L
		);
		this.synchronize(
			updateUnownedSyntheticOptionalOneToOneSourceToClear,
			"synchronize_clear_optional_target_foreign_key",
			"UnownedSyntheticOptionalOneToOneSourceWriterProjection",
			true
		);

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
			true
		);

		// Each case starts from the links the previous case left behind, so the cases that change nothing come first.
		ValidationCase updateNaturalManyToManySource = this.updateCase(
			"Update_NaturalManyToManySource",
			"NaturalManyToManySource",
			"key",
			"source 1"
		);
		this.synchronize(
			updateNaturalManyToManySource,
			"synchronize_unchanged_links",
			"NaturalManyToManySourceProjection",
			false
		);
		this.synchronize(
			updateNaturalManyToManySource,
			"synchronize_without_links",
			"NaturalManyToManySourceProjection",
			false
		);
		this.synchronize(
			updateNaturalManyToManySource,
			"synchronize_null_links",
			"NaturalManyToManySourceProjection",
			false
		);
		this.synchronize(
			updateNaturalManyToManySource,
			"synchronize_adding_and_removing_links",
			"NaturalManyToManySourceProjection",
			true
		);
		this.synchronize(
			updateNaturalManyToManySource,
			"synchronize_no_links",
			"NaturalManyToManySourceProjection",
			true
		);

		ValidationCase updateSyntheticManyToManySource = this.updateCase(
			"Update_SyntheticManyToManySource",
			"SyntheticManyToManySource",
			"id"
		);
		this.synchronize(
			updateSyntheticManyToManySource,
			"synchronize_adding_and_removing_links",
			"SyntheticManyToManySourceProjection",
			true
		);
	}

	@Test
	void createAllCases()
		throws IOException
	{
		this.create(
			this.ownedCreateCase("Create_CompositeKeyReferenceSource", "CompositeKeyReferenceSource"),
			"create_with_mapping",
			"CompositeKeyReferenceSourceWriterProjection"
		);

		this.create(
			this.ownedCreateCase("Create_OwnedNaturalOneToOne", "OwnedNaturalOneToOneSource"),
			"create_with_owned_child",
			"OwnedNaturalOneToOneSourceWriterProjection"
		);
		this.create(
			this.ownedCreateCase("Create_OwnedSyntheticOneToOne", "OwnedSyntheticOneToOneSource"),
			"create_with_owned_child",
			"OwnedSyntheticOneToOneSourceProjection"
		);
		this.create(
			this.ownedCreateCase("Create_OwnedNaturalOneToMany", "OwnedNaturalOneToManySource"),
			"create_with_owned_children",
			"OwnedNaturalOneToManySourceProjection"
		);
		this.create(
			this.ownedCreateCase("Create_OwnedSyntheticOneToMany", "OwnedSyntheticOneToManySource"),
			"create_with_owned_children",
			"OwnedSyntheticOneToManySourceWriterProjection"
		);
		this.create(
			this.ownedCreateCase("Create_VersionedOwnedSource", "VersionedOwnedSource"),
			"create_with_owned_descendants",
			"VersionedOwnedSourceProjection"
		);
		this.create(
			this.ownedCreateCase("Create_NaturalManyToManySource", "NaturalManyToManySource"),
			"create_with_key_and_links",
			"NaturalManyToManySourceProjection"
		);
		this.create(
			this.ownedCreateCase("Create_SyntheticManyToManySource", "SyntheticManyToManySource"),
			"create_with_links",
			"SyntheticManyToManySourceProjection"
		);
	}

	@Test
	void deleteAllCases()
		throws JsonProcessingException
	{
		// Each case starts from the links the previous case on the same association left, so the unowned side goes first.
		// Deleting an object deletes or terminates its links, which the foreign keys on non-temporal mapping tables require.
		this.delete(
			"Delete_NaturalManyToManyTarget",
			"NaturalManyToManyTarget",
			Maps.immutable.with("parentKey", "parent 1", "name", "target 2"),
			PersistentWriterValidatorTest::getNaturalManyToManyLinks
		);
		this.delete(
			"Delete_NaturalManyToManySource",
			"NaturalManyToManySource",
			Maps.immutable.with("key", "source 1"),
			PersistentWriterValidatorTest::getNaturalManyToManyLinks
		);
		this.delete(
			"Delete_SyntheticManyToManyTarget",
			"SyntheticManyToManyTarget",
			Maps.immutable.with("id", 2L),
			PersistentWriterValidatorTest::getSyntheticManyToManyLinks
		);
		this.delete(
			"Delete_SyntheticManyToManySource",
			"SyntheticManyToManySource",
			Maps.immutable.with("id", 1L),
			PersistentWriterValidatorTest::getSyntheticManyToManyLinks
		);
		this.delete(
			"Delete_ManyToManySelf",
			"ManyToManySelf",
			Maps.immutable.with("key", "self 1"),
			PersistentWriterValidatorTest::getManagersHaveReportsLinks
		);
	}

	private void delete(
		String caseName,
		String className,
		ImmutableMap<String, Object> keyValuesByName,
		Function<ObjectMapper, ArrayNode> linksFunction
	)
		throws JsonProcessingException
	{
		Klass klass = this.domainModel.getClassByName(className);
		MutableMap<DataTypeProperty, Object> keys = Maps.mutable.empty();
		keyValuesByName.forEachKeyValue((name, value) -> keys.put(klass.getDataTypePropertyByName(name), value));
		Object persistentInstance = this.reladomoDataStore.findByKey(klass, keys);
		assertThat(persistentInstance).as(caseName).isNotNull();

		var mutationContext = new MutationContext(
			Optional.of("test user 1"),
			Instant.parse("1999-12-31T23:59:59.999Z"),
			keys.toImmutable()
		);
		var persistentDeleter = new PersistentDeleter(mutationContext, this.reladomoDataStore);
		Throwable throwable = catchThrowable(() ->
			this.reladomoDataStore.runInTransaction(() ->
				persistentDeleter.deleteOrTerminate(klass, persistentInstance)
			)
		);

		ObjectNode result = this.objectMapper.createObjectNode();
		result.put("error", throwable == null ? null : PersistentWriterValidatorTest.getRootCauseMessage(throwable));
		result.set("links", linksFunction.apply(this.objectMapper));

		String prefix = this.getClass().getSimpleName() + '.' + caseName;
		this.jsonMatchExtension.assertFileContents(prefix + ".json", this.objectMapper.writeValueAsString(result));
	}

	private static String getRootCauseMessage(Throwable throwable)
	{
		Throwable rootCause = throwable;
		while (rootCause.getCause() != null)
		{
			rootCause = rootCause.getCause();
		}
		return rootCause.getClass().getSimpleName() + ": " + rootCause.getMessage();
	}

	private static ArrayNode getNaturalManyToManyLinks(ObjectMapper objectMapper)
	{
		NaturalManyToManyList links = NaturalManyToManyFinder.findMany(NaturalManyToManyFinder.all());
		links.setBypassCache(true);
		links.setOrderBy(
			NaturalManyToManyFinder.sourceKey()
				.ascendingOrderBy()
				.and(NaturalManyToManyFinder.targetParentKey().ascendingOrderBy())
				.and(NaturalManyToManyFinder.targetName().ascendingOrderBy())
		);
		ArrayNode result = objectMapper.createArrayNode();
		for (NaturalManyToMany link : links)
		{
			result
				.addObject()
				.put("sourceKey", link.getSourceKey())
				.put("targetParentKey", link.getTargetParentKey())
				.put("targetName", link.getTargetName());
		}
		return result;
	}

	private static ArrayNode getSyntheticManyToManyLinks(ObjectMapper objectMapper)
	{
		SyntheticManyToManyList links = SyntheticManyToManyFinder.findMany(SyntheticManyToManyFinder.all());
		links.setBypassCache(true);
		links.setOrderBy(
			SyntheticManyToManyFinder.sourceId()
				.ascendingOrderBy()
				.and(SyntheticManyToManyFinder.targetId().ascendingOrderBy())
		);
		ArrayNode result = objectMapper.createArrayNode();
		for (SyntheticManyToMany link : links)
		{
			result.addObject().put("sourceId", link.getSourceId()).put("targetId", link.getTargetId());
		}
		return result;
	}

	private static ArrayNode getManagersHaveReportsLinks(ObjectMapper objectMapper)
	{
		ManagersHaveReportsList links = ManagersHaveReportsFinder.findMany(ManagersHaveReportsFinder.all());
		links.setBypassCache(true);
		links.setOrderBy(
			ManagersHaveReportsFinder.managerKey()
				.ascendingOrderBy()
				.and(ManagersHaveReportsFinder.reportKey().ascendingOrderBy())
		);
		ArrayNode result = objectMapper.createArrayNode();
		for (ManagersHaveReports link : links)
		{
			result.addObject().put("managerKey", link.getManagerKey()).put("reportKey", link.getReportKey());
		}
		return result;
	}

	@Nonnull
	private ValidationCase ownedCreateCase(String caseName, String className)
	{
		Klass klass = this.domainModel.getClassByName(className);
		return new ValidationCase(caseName, klass, OperationMode.CREATE, Maps.immutable.empty(), null);
	}

	private void create(ValidationCase validationCase, String testName, String projectionName)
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
		Object persistentInstance = persistentCreator.create(klass, keys, incomingInstance);

		Projection projection = this.domainModel.getProjectionByName(projectionName);
		this.jsonMatchExtension.assertFileContents(prefix + ".json", this.serialize(persistentInstance, projection));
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

	private void validate(ValidationCase validationCase, String testName)
		throws JsonProcessingException
	{
		String prefix = this.getClass().getSimpleName() + '.' + validationCase.name() + '.' + testName;
		String incomingJson = FileSlurper.slurp(prefix + ".json5", this.getClass());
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
		boolean expectedMutationOccurred
	)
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
		var persistentReplacer = new PersistentReplacer(mutationContext, this.reladomoDataStore);
		Klass klass = validationCase.klass();
		Object persistentInstance = validationCase.persistentInstance();
		boolean mutationOccurred = this.reladomoDataStore.runInTransaction((transaction) ->
			persistentReplacer.synchronize(klass, persistentInstance, incomingInstance)
		);
		assertThat(mutationOccurred).as(prefix).isEqualTo(expectedMutationOccurred);

		Projection projection = this.domainModel.getProjectionByName(projectionName);
		this.jsonMatchExtension.assertFileContents(prefix + ".json", this.serialize(persistentInstance, projection));
	}

	private String serialize(Object persistentInstance, Projection projection)
		throws IOException
	{
		var metadata = new KlassResponseMetadata(
			Optional.empty(),
			Optional.empty(),
			Multiplicity.ONE_TO_ONE,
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

		Klass userClass = this.domainModel.getUserClass().get();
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
