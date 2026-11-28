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
import com.gs.fw.common.mithra.MithraDatabaseException;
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
import cool.klass.reladomo.persistent.writer.PersistentPatcher;
import cool.klass.reladomo.persistent.writer.PersistentReplacer;
import cool.klass.reladomo.persistent.writer.PersistentSynchronizer;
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
		"test-data/cool.klass.xample.coverage.UnownedNaturalManyToOneTarget.csv",
		"test-data/cool.klass.xample.coverage.UnownedNaturalManyToOneSource.csv",
		"test-data/cool.klass.xample.coverage.SharedSyntheticOneToOneSource.csv",
		"test-data/cool.klass.xample.coverage.SharedSyntheticOneToOneTarget.csv",
		"test-data/cool.klass.xample.coverage.UnownedSyntheticOneToOneSource.csv",
		"test-data/cool.klass.xample.coverage.UnownedSyntheticOneToOneTarget.csv",
		"test-data/cool.klass.xample.coverage.CompositeKeyReferenceTargetParent.csv",
		"test-data/cool.klass.xample.coverage.CompositeKeyReferenceTarget.csv",
		"test-data/cool.klass.xample.coverage.SharedNaturalOneToManySource.csv",
		"test-data/cool.klass.xample.coverage.SharedNaturalOneToManyTarget.csv",
		"test-data/cool.klass.xample.coverage.FinalReferenceKeySource.csv",
		"test-data/cool.klass.xample.coverage.FinalReferenceKeyCategory.csv",
		"test-data/cool.klass.xample.coverage.FinalReferenceKeyTarget.csv",
		"test-data/cool.klass.xample.coverage.OwnedNaturalOneToManySource.csv",
		"test-data/cool.klass.xample.coverage.ObjectStorageNonKeyDigest.csv",
		"test-data/cool.klass.xample.coverage.ObjectStorageKeyDigest.csv",
		"test-data/cool.klass.xample.coverage.ObjectStorageInheritedDigest.csv",
		"test-data/cool.klass.xample.coverage.ObjectStorageRedeclaredDigest.csv",
		"test-data/cool.klass.xample.coverage.ObjectStorageOneToOneHopDigest.csv",
		"test-data/cool.klass.xample.coverage.ObjectStorageOneToOneHopTarget.csv",
		"test-data/cool.klass.xample.coverage.ObjectStorageTwoHopOneToOneDigest.csv",
		"test-data/cool.klass.xample.coverage.ObjectStorageTwoHopOneToOneMiddle.csv",
		"test-data/cool.klass.xample.coverage.ObjectStorageTwoHopOneToOneTarget.csv"
	);

	private static final ImmutableList<String> INTERFACE_DIGEST_CLASS_NAMES = Lists.immutable.with(
		"ObjectStorageInheritedDigest",
		"ObjectStorageRedeclaredDigest"
	);

	private static final ImmutableList<String> HOP_CLASS_NAMES = Lists.immutable.with(
		"ObjectStorageOneToOneHopDigest",
		"ObjectStorageTwoHopOneToOneDigest"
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
		// TODO: This should fail, or there should be an additional validation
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

		// The writer computes the digest from the content, so it isn't required, and a supplied one must match
		ValidationCase createObjectStorageNonKeyDigest = this.createCase(
			"Create_ObjectStorageNonKeyDigest",
			"ObjectStorageNonKeyDigest",
			"id"
		);
		this.validate(createObjectStorageNonKeyDigest, "validate_good");
		this.validate(createObjectStorageNonKeyDigest, "validate_mismatched_digest");
		this.validate(createObjectStorageNonKeyDigest, "validate_digest_without_content");
		this.validate(createObjectStorageNonKeyDigest, "validate_content_not_string");

		Klass objectStorageKeyDigest = this.domainModel.getClassByName("ObjectStorageKeyDigest");
		var createObjectStorageKeyDigest = new ValidationCase(
			"Create_ObjectStorageKeyDigest",
			objectStorageKeyDigest,
			OperationMode.CREATE,
			Maps.immutable.empty(),
			null
		);
		this.validate(createObjectStorageKeyDigest, "validate_good");
		this.validate(createObjectStorageKeyDigest, "validate_mismatched_digest");
		this.validate(createObjectStorageKeyDigest, "validate_digest_without_content");
		this.validate(createObjectStorageKeyDigest, "validate_content_not_string");

		ValidationCase updateObjectStorageNonKeyDigest = this.updateCase(
			"Update_ObjectStorageNonKeyDigest",
			"ObjectStorageNonKeyDigest",
			"id"
		);
		this.validate(updateObjectStorageNonKeyDigest, "validate_good");
		this.validate(updateObjectStorageNonKeyDigest, "validate_mismatched_digest");

		ValidationCase patchObjectStorageNonKeyDigest = this.patchCase(
			"Patch_ObjectStorageNonKeyDigest",
			"ObjectStorageNonKeyDigest",
			"id"
		);
		this.validate(patchObjectStorageNonKeyDigest, "validate_digest_without_content");
		this.validate(patchObjectStorageNonKeyDigest, "validate_digest_with_null_content");

		// The same rules hold for a pair inherited from an interface, and for an inherited pair whose digest the class redeclares
		for (String className : INTERFACE_DIGEST_CLASS_NAMES)
		{
			ValidationCase createInterfaceDigest = this.createCase("Create_" + className, className, "id");
			this.validate(createInterfaceDigest, "validate_good");
			this.validate(createInterfaceDigest, "validate_mismatched_digest");
		}

		// And for a digest on the row at the end of a chain of owned one-to-one association ends, supplied in the nested json
		for (String className : HOP_CLASS_NAMES)
		{
			ValidationCase createHopDigest = this.createCase("Create_" + className, className, "id");
			this.validate(createHopDigest, "validate_good");
			this.validate(createHopDigest, "validate_mismatched_digest");
			ValidationCase updateHopDigest = this.updateCase("Update_" + className, className, "id");
			this.validate(updateHopDigest, "validate_good");
			this.validate(updateHopDigest, "validate_mismatched_digest");
			ValidationCase patchHopDigest = this.patchCase("Patch_" + className, className, "id");
			this.validate(patchHopDigest, "validate_digest_without_content");
		}

		Klass sharedNaturalOneToManySource = this.domainModel.getClassByName("SharedNaturalOneToManySource");
		ImmutableMap<DataTypeProperty, Object> sharedNaturalOneToManySourceKeys = Maps.immutable.with(
			sharedNaturalOneToManySource.getDataTypePropertyByName("key"),
			"source 1"
		);
		var updateSharedNaturalOneToMany = new ValidationCase(
			"Update_SharedNaturalOneToManySource",
			sharedNaturalOneToManySource,
			OperationMode.REPLACE,
			sharedNaturalOneToManySourceKeys,
			this.reladomoDataStore.findByKey(sharedNaturalOneToManySource, sharedNaturalOneToManySourceKeys)
		);
		this.validate(updateSharedNaturalOneToMany, "validate_existing_target");
		this.validate(updateSharedNaturalOneToMany, "validate_new_target_with_key");
		this.validate(updateSharedNaturalOneToMany, "validate_new_target_without_key");

		ValidationCase updateSharedNaturalOneToManyWithTwoTargets = this.updateCase(
			"Update_SharedNaturalOneToManySource",
			"SharedNaturalOneToManySource",
			"key",
			"source 2"
		);
		this.validate(updateSharedNaturalOneToManyWithTwoTargets, "validate_omitted_target");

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

		ValidationCase updateUnownedNaturalManyToOneSource = this.updateCase(
			"Update_UnownedNaturalManyToOneSource",
			"UnownedNaturalManyToOneSource",
			"key",
			"source 1"
		);
		this.validate(updateUnownedNaturalManyToOneSource, "validate_missing_target");
	}

	@Test
	void synchronizeAllCases()
		throws IOException
	{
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

		ValidationCase updateUnownedNaturalManyToOneSource = this.updateCase(
			"Update_UnownedNaturalManyToOneSource",
			"UnownedNaturalManyToOneSource",
			"key",
			"source 1"
		);
		this.synchronize(
			updateUnownedNaturalManyToOneSource,
			"synchronize_optional_unowned_to_one_missing",
			"UnownedNaturalManyToOneSourceProjection",
			true
		);

		ValidationCase updateSharedSyntheticOneToOneSource = this.updateCase(
			"Update_SharedSyntheticOneToOneSource",
			"SharedSyntheticOneToOneSource",
			"id",
			2L
		);
		this.synchronize(
			updateSharedSyntheticOneToOneSource,
			"synchronize_unowned_to_one_target_foreign_key",
			"SharedSyntheticOneToOneSourceWriterProjection",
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
			"synchronize_reassign_optional_target_foreign_key",
			"UnownedSyntheticOneToOneSourceWriterProjection",
			true
		);

		ValidationCase updateUnownedSyntheticOneToOneSourceToClear = this.updateCase(
			"Update_UnownedSyntheticOneToOneSource",
			"UnownedSyntheticOneToOneSource",
			"id",
			3L
		);
		this.synchronize(
			updateUnownedSyntheticOneToOneSourceToClear,
			"synchronize_clear_optional_target_foreign_key",
			"UnownedSyntheticOneToOneSourceWriterProjection",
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

		// Replace and patch recompute the digest from new content, and a patch without content keeps it
		ValidationCase updateObjectStorageNonKeyDigest = this.updateCase(
			"Update_ObjectStorageNonKeyDigest",
			"ObjectStorageNonKeyDigest",
			"id"
		);
		this.synchronize(
			updateObjectStorageNonKeyDigest,
			"synchronize_replace",
			"ObjectStorageNonKeyDigestWriterProjection",
			true
		);

		ValidationCase patchObjectStorageNonKeyDigest = this.patchCase(
			"Patch_ObjectStorageNonKeyDigest",
			"ObjectStorageNonKeyDigest",
			"id"
		);
		this.synchronize(
			patchObjectStorageNonKeyDigest,
			"synchronize_without_content",
			"ObjectStorageNonKeyDigestWriterProjection",
			false
		);
		this.synchronize(
			patchObjectStorageNonKeyDigest,
			"synchronize_with_content",
			"ObjectStorageNonKeyDigestWriterProjection",
			true
		);

		// And for a digest across owned one-to-one association ends, whether or not the request includes the chain
		for (String className : INTERFACE_DIGEST_CLASS_NAMES.newWithAll(HOP_CLASS_NAMES))
		{
			String projectionName = className + "WriterProjection";
			ValidationCase updateInterfaceDigest = this.updateCase("Update_" + className, className, "id");
			this.synchronize(updateInterfaceDigest, "synchronize_replace", projectionName, true);
			ValidationCase patchInterfaceDigest = this.patchCase("Patch_" + className, className, "id");
			this.synchronize(patchInterfaceDigest, "synchronize_without_content", projectionName, false);
			this.synchronize(patchInterfaceDigest, "synchronize_with_content", projectionName, true);
		}
	}

	@Test
	void createAllCases()
		throws IOException
	{
		// TODO: These should create the rows instead of failing on a foreign key
		this.assertCreateViolatesForeignKey(
			this.ownedCreateCase("Create_OwnedNaturalOneToOne", "OwnedNaturalOneToOneSource"),
			"create_with_owned_child",
			"OwnedNaturalOneToOneSourceWriterProjection"
		);
		this.assertCreateViolatesForeignKey(
			this.ownedCreateCase("Create_OwnedSyntheticOneToOne", "OwnedSyntheticOneToOneSource"),
			"create_with_owned_child",
			"OwnedSyntheticOneToOneSourceProjection"
		);
		this.assertCreateViolatesForeignKey(
			this.ownedCreateCase("Create_OwnedNaturalOneToMany", "OwnedNaturalOneToManySource"),
			"create_with_owned_children",
			"OwnedNaturalOneToManySourceProjection"
		);
		this.assertCreateViolatesForeignKey(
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
			this.ownedCreateCase("Create_ObjectStorageKeyDigest", "ObjectStorageKeyDigest"),
			"create_key_digest",
			"ObjectStorageKeyDigestWriterProjection"
		);
		// A reference to a stored row carries its digest and not its content
		this.create(
			this.ownedCreateCase("Create_ObjectStorageKeyDigestReference", "ObjectStorageKeyDigestReference"),
			"create_stored_key_digest",
			"ObjectStorageKeyDigestReferenceWriterProjection"
		);
		for (String className : INTERFACE_DIGEST_CLASS_NAMES)
		{
			this.create(
				this.ownedCreateCase("Create_" + className, className),
				"create_digest",
				className + "WriterProjection"
			);
		}
		// Inserted first, because inserting an owned row before the row it refers to violates a foreign key
		for (String className : HOP_CLASS_NAMES)
		{
			this.create(
				this.ownedCreateCase("Create_" + className, className),
				"create_digest",
				className + "WriterProjection",
				true
			);
		}
	}

	private void assertCreateViolatesForeignKey(ValidationCase validationCase, String testName, String projectionName)
	{
		assertThatThrownBy(() -> this.create(validationCase, testName, projectionName))
			.isInstanceOf(MithraDatabaseException.class)
			.hasMessageContaining("Referential integrity constraint violation");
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
		this.create(validationCase, testName, projectionName, false);
	}

	private void create(ValidationCase validationCase, String testName, String projectionName, boolean insertFirst)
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
		Object persistentInstance = this.reladomoDataStore.runInTransaction((transaction) ->
		{
			Object instance = this.reladomoDataStore.instantiate(klass, keys);
			if (insertFirst)
			{
				this.reladomoDataStore.insert(instance);
			}
			persistentCreator.synchronize(klass, instance, incomingInstance);
			if (!insertFirst)
			{
				this.reladomoDataStore.insert(instance);
			}
			return instance;
		});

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
		Klass klass = this.domainModel.getClassByName(className);
		DataTypeProperty keyProperty = klass.getDataTypePropertyByName(keyPropertyName);
		ImmutableMap<DataTypeProperty, Object> keys = Maps.immutable.with(keyProperty, key);
		Object persistentInstance = this.reladomoDataStore.findByKey(klass, keys);
		return new ValidationCase(caseName, klass, OperationMode.REPLACE, keys, persistentInstance);
	}

	@Nonnull
	private ValidationCase patchCase(String caseName, String className, String keyPropertyName)
	{
		ValidationCase updateCase = this.updateCase(caseName, className, keyPropertyName);
		return new ValidationCase(
			caseName,
			updateCase.klass(),
			OperationMode.PATCH,
			updateCase.propertyDataFromUrl(),
			updateCase.persistentInstance()
		);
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
		PersistentSynchronizer synchronizer = switch (validationCase.mode())
		{
			case REPLACE -> new PersistentReplacer(mutationContext, this.reladomoDataStore);
			case PATCH -> new PersistentPatcher(mutationContext, this.reladomoDataStore);
			default -> throw new AssertionError(validationCase.mode());
		};
		Klass klass = validationCase.klass();
		Object persistentInstance = validationCase.persistentInstance();
		boolean mutationOccurred = this.reladomoDataStore.runInTransaction((transaction) ->
			synchronizer.synchronize(klass, persistentInstance, incomingInstance)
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
