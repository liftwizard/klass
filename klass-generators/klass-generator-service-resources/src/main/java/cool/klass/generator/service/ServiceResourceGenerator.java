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

package cool.klass.generator.service;

import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Optional;

import javax.annotation.Nonnull;

import com.google.common.base.CaseFormat;
import com.google.common.base.Converter;
import cool.klass.generator.file.AbstractKlassApplicationGenerator;
import cool.klass.model.meta.domain.api.Classifier;
import cool.klass.model.meta.domain.api.DataType;
import cool.klass.model.meta.domain.api.DomainModel;
import cool.klass.model.meta.domain.api.Enumeration;
import cool.klass.model.meta.domain.api.Klass;
import cool.klass.model.meta.domain.api.Multiplicity;
import cool.klass.model.meta.domain.api.PrimitiveType;
import cool.klass.model.meta.domain.api.criteria.Criteria;
import cool.klass.model.meta.domain.api.order.OrderBy;
import cool.klass.model.meta.domain.api.order.OrderByDirection;
import cool.klass.model.meta.domain.api.order.OrderByDirectionDeclaration;
import cool.klass.model.meta.domain.api.order.OrderByMemberReferencePath;
import cool.klass.model.meta.domain.api.parameter.Parameter;
import cool.klass.model.meta.domain.api.projection.Projection;
import cool.klass.model.meta.domain.api.property.AssociationEnd;
import cool.klass.model.meta.domain.api.property.Property;
import cool.klass.model.meta.domain.api.service.Service;
import cool.klass.model.meta.domain.api.service.ServiceGroup;
import cool.klass.model.meta.domain.api.service.ServiceMultiplicity;
import cool.klass.model.meta.domain.api.service.ServiceProjectionDispatch;
import cool.klass.model.meta.domain.api.service.Verb;
import cool.klass.model.meta.domain.api.service.url.Url;
import cool.klass.model.meta.domain.api.value.ThisMemberReferencePath;
import cool.klass.model.reladomo.projection.ReladomoProjectionConverter;
import cool.klass.model.reladomo.projection.RootReladomoNode;
import org.eclipse.collections.api.factory.Lists;
import org.eclipse.collections.api.list.ImmutableList;
import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.tuple.primitive.ObjectBooleanPair;
import org.eclipse.collections.impl.tuple.primitive.PrimitiveTuples;

public class ServiceResourceGenerator
	extends AbstractKlassApplicationGenerator
{
	private static final Converter<String, String> UPPER_TO_LOWER_CAMEL = CaseFormat.UPPER_CAMEL.converterTo(
		CaseFormat.LOWER_CAMEL
	);

	public ServiceResourceGenerator(
		@Nonnull DomainModel domainModel,
		@Nonnull String applicationName,
		@Nonnull String rootPackageName
	)
	{
		super(domainModel, rootPackageName, applicationName);
	}

	public void writeServiceResourceFiles(@Nonnull Path outputPath)
	{
		for (ServiceGroup serviceGroup : this.domainModel.getServiceGroups())
		{
			// TODO: Instead of inferring a resource name, change the DSL to include it in the declaration, like this:
			// service QuestionResource on Question

			this.writeFile(
				outputPath,
				serviceGroup.getKlass().getPackageName() + ".service.resource",
				serviceGroup.getKlass().getName() + "Resource.java",
				this.getServiceGroupSourceCode(serviceGroup)
			);
		}
	}

	@Nonnull
	public String getServiceGroupSourceCode(@Nonnull ServiceGroup serviceGroup)
	{
		Klass klass = serviceGroup.getKlass();
		String packageName = serviceGroup.getPackageName() + ".service.resource";
		String serviceResourceName = serviceGroup.getName();

		String serviceMethodsSourceCode = serviceGroup
			.getUrls()
			.flatCollect(Url::getServices)
			.collectWithIndex(this::getServiceSourceCode)
			.makeString("\n");

		String jsr310Import = serviceGroup.getUrls().anySatisfy(this::hasDropwizardParamWrapper) ?
			"import io.dropwizard.jersey.jsr310.*;\n" :
			"";

		ImmutableList<Verb> verbs = serviceGroup
			.getUrls()
			.asLazy()
			.flatCollect(Url::getServices)
			.collect(Service::getVerb)
			.toImmutableList();
		boolean hasOwnedHierarchyDeepFetch =
			verbs.contains(Verb.PUT) || verbs.contains(Verb.PATCH) || verbs.contains(Verb.DELETE);
		boolean hasWriteServices = verbs.contains(Verb.POST) || hasOwnedHierarchyDeepFetch;

		ImmutableList<Service> allServices = serviceGroup
			.getUrls()
			.asLazy()
			.flatCollect(Url::getServices)
			.toImmutableList();

		ImmutableList<Service> postServices = allServices.select((service) -> service.getVerb() == Verb.POST);

		boolean hasWriteWithProjection = allServices.anySatisfy(
			(service) -> service.getVerb() != Verb.GET && service.getProjectionDispatch().isPresent()
		);

		boolean hasPostWithMany = postServices.anySatisfy(
			(service) -> service.getServiceMultiplicity() == ServiceMultiplicity.MANY
		);

		boolean hasServiceNeedingAuth = allServices.anySatisfy(
			(service) -> service.isAuthorizeClauseRequired() || klass.isAudited()
		);

		String authImport = hasServiceNeedingAuth ? "import io.dropwizard.auth.Auth;\n" : "";

		String arrayNodeImport = hasPostWithMany ? "import com.fasterxml.jackson.databind.node.ArrayNode;\n" : "";

		String writeImports = hasWriteServices ?
			"""
				import javax.validation.constraints.NotNull;
				import com.fasterxml.jackson.databind.node.ObjectNode;
				import cool.klass.deserializer.json.*;
				import cool.klass.deserializer.json.type.*;
				import cool.klass.reladomo.persistent.writer.*;
				""" :
			"";

		String deepFetcherImport = hasOwnedHierarchyDeepFetch ?
			"import cool.klass.reladomo.tree.deep.fetcher.ReladomoTreeNodeDeepFetcherListener;\n" :
			"";

		boolean hasGet = verbs.contains(Verb.GET);

		String projectionImports =
			hasWriteWithProjection || hasGet ?
				"""
					import cool.klass.model.meta.domain.api.projection.Projection;
					import cool.klass.serialization.jackson.response.KlassResponseBuilder;
					""" :
				"";

		String infinityImport = hasGet ?
			"import cool.klass.reladomo.utc.infinity.timestamp.UtcInfinityTimestamp;\n" :
			"";

		boolean hasGetManyWithOrderBy = allServices.anySatisfy(
			(service) ->
				service.getVerb() == Verb.GET &&
				service.getServiceMultiplicity() == ServiceMultiplicity.MANY &&
				service.getOrderBy().isPresent()
		);

		String orderByImports = hasGetManyWithOrderBy ?
			"""
				import cool.klass.model.meta.domain.api.order.OrderByDirection;
				import cool.klass.serialization.jackson.response.KlassResponseOrderBy;
				""" :
			"";

		String objectMapperImports = hasWriteWithProjection ?
			"""
				import com.fasterxml.jackson.databind.JsonNode;
				import com.fasterxml.jackson.databind.ObjectMapper;
				""" :
			"";

		String objectMapperField = hasWriteWithProjection ?
			"    @Nonnull\n    private final ObjectMapper objectMapper;\n" :
			"";
		String objectMapperParameter = hasWriteWithProjection ?
			",\n            @Nonnull ObjectMapper objectMapper" :
			"";
		String objectMapperAssignment = hasWriteWithProjection ?
			"        this.objectMapper = Objects.requireNonNull(objectMapper);\n" :
			"";

		// @formatter:off
		// language=JAVA
		return ""
				+ "package " + packageName + ";\n"
				+ "\n"
				+ "import java.security.Principal;\n"
				+ "import java.sql.Timestamp;\n"
				+ "import java.time.Clock;\n"
				+ "import java.time.Instant;\n"
				+ "import java.util.List;\n"
				+ "import java.util.Objects;\n"
				+ "import java.util.Optional;\n"
				+ "import java.util.Set;\n"
				+ "\n"
				+ "import javax.annotation.*;\n"
				+ "import javax.ws.rs.*;\n"
				+ "import javax.ws.rs.core.*;\n"
				+ "import javax.ws.rs.core.Response.Status;\n"
				+ "\n"
				+ "import " + klass.getPackageName() + ".*;\n"
				+ "import com.codahale.metrics.annotation.*;\n"
				+ authImport
				+ "import com.gs.fw.common.mithra.finder.*;\n"
				+ "import cool.klass.data.store.*;\n"
				+ "import cool.klass.model.meta.domain.api.DomainModel;\n"
				+ "import cool.klass.model.meta.domain.api.Klass;\n"
				+ "import cool.klass.model.meta.domain.api.Multiplicity;\n"
				+ "import cool.klass.model.meta.domain.api.property.DataTypeProperty;\n"
				+ jsr310Import
				+ writeImports
				+ deepFetcherImport
				+ arrayNodeImport
				+ projectionImports
				+ infinityImport
				+ orderByImports
				+ objectMapperImports
				+ "\n"
				+ "import org.eclipse.collections.api.factory.Maps;\n"
				+ "import org.eclipse.collections.api.factory.Sets;\n"
				+ "import org.eclipse.collections.api.list.MutableList;\n"
				+ "import org.eclipse.collections.api.map.MapIterable;\n"
				+ "import org.eclipse.collections.impl.factory.Lists;\n"
				+ "import org.eclipse.collections.impl.factory.primitive.*;\n"
				+ "import org.eclipse.collections.impl.set.mutable.*;\n"
				+ "import org.eclipse.collections.impl.utility.*;\n"
				+ "\n"
				+ "/**\n"
				+ " * Auto-generated by {@link " + this.getClass().getCanonicalName() + "}\n"
				+ " */\n"
				+ "@Path(\"/\")\n"
				+ "public class " + serviceResourceName + "\n"
				+ "{\n"
				+ "    @Nonnull\n"
				+ "    private final DomainModel domainModel;\n"
				+ "    @Nonnull\n"
				+ "    private final DataStore   dataStore;\n"
				+ "    @Nonnull\n"
				+ "    private final Clock       clock;\n"
				+ objectMapperField
				+ "\n"
				+ "    public " + serviceResourceName + "(\n"
				+ "            @Nonnull DomainModel domainModel,\n"
				+ "            @Nonnull DataStore dataStore,\n"
				+ "            @Nonnull Clock clock" + objectMapperParameter + ")\n"
				+ "    {\n"
				+ "        this.domainModel = Objects.requireNonNull(domainModel);\n"
				+ "        this.dataStore   = Objects.requireNonNull(dataStore);\n"
				+ "        this.clock       = Objects.requireNonNull(clock);\n"
				+ objectMapperAssignment
				+ "    }\n"
				+ "\n"
				+ ""
				+ serviceMethodsSourceCode
				+ "}\n";
		// @formatter:on
	}

	private boolean hasDropwizardParamWrapper(@Nonnull Url url)
	{
		return url.getParameters().anySatisfy(this::hasDropwizardParamWrapper);
	}

	private boolean hasDropwizardParamWrapper(@Nonnull Parameter parameter)
	{
		DataType dataType = parameter.getType();
		if (!(dataType instanceof PrimitiveType))
		{
			return false;
		}

		return (
			((PrimitiveType) dataType).isTemporal() ||
			dataType == PrimitiveType.LOCAL_DATE ||
			dataType == PrimitiveType.INSTANT
		);
	}

	@Nonnull
	private String getServiceSourceCode(@Nonnull Service service, int index)
	{
		if (service.getVerb() == Verb.GET)
		{
			return this.getGetSourceCode(service, index);
		}

		if (service.getVerb() == Verb.POST)
		{
			return this.getPostSourceCode(service, index);
		}

		if (service.getVerb() == Verb.PUT)
		{
			return this.getWriteSourceCode(service, index, "OperationMode.REPLACE", "PersistentReplacer");
		}

		if (service.getVerb() == Verb.PATCH)
		{
			return this.getWriteSourceCode(service, index, "OperationMode.PATCH", "PersistentPatcher");
		}

		if (service.getVerb() == Verb.DELETE)
		{
			return this.getDeleteSourceCode(service, index);
		}

		throw new AssertionError(service.getVerb().name());
	}

	@Nonnull
	private String getGetSourceCode(@Nonnull Service service, int index)
	{
		Url url = service.getUrl();

		ServiceGroup serviceGroup = url.getServiceGroup();

		ImmutableList<ObjectBooleanPair<Parameter>> pathParameters = url
			.getPathParameters()
			.collectWith(PrimitiveTuples::pair, true);
		ImmutableList<ObjectBooleanPair<Parameter>> queryParameters = url
			.getQueryParameters()
			.collectWith(PrimitiveTuples::pair, false);

		Klass klass = serviceGroup.getKlass();
		String klassName = this.getKlassName(klass);

		String queryParametersString = queryParameters.isEmpty() ?
			"" :
			queryParameters.collect(ObjectBooleanPair::getOne).makeString(" // ?", "&", "");

		boolean hasAuthorizeCriteria = service.isAuthorizeClauseRequired();

		int numParameters = service.getNumParameters();
		boolean lineWrapParameters = numParameters > 1;

		String parameterPrefix = lineWrapParameters ? "\n" : "";
		String parameterIndent = lineWrapParameters ? "            " : "";

		ImmutableList<String> parameterStrings1 = pathParameters
			.newWithAll(queryParameters)
			.collectWith(this::getParameterSourceCode, parameterIndent);
		ImmutableList<String> parameterStrings = hasAuthorizeCriteria ?
			parameterStrings1.newWith(parameterIndent + "@Nonnull @Auth Principal principal") :
			parameterStrings1;

		String userPrincipalNameLocalVariable = hasAuthorizeCriteria ?
			"        String    userPrincipalName  = principal.getName();\n" :
			"";

		String parametersSourceCode = parameterStrings.makeString(",\n");

		String finderName = klassName + "Finder";
		String queryOperationSourceCode = this.getOperation(finderName, service.getQueryCriteria(), "query");
		String authorizeOperationSourceCode = this.getOperation(
			finderName,
			service.getAuthorizeCriteria(),
			"authorize"
		);
		String validateOperationSourceCode = this.getOperation(finderName, service.getValidateCriteria(), "validate");
		String conflictOperationSourceCode = this.getOperation(finderName, service.getConflictCriteria(), "conflict");

		String authorizePredicateSourceCode = this.checkPredicate(
			service.getAuthorizeCriteria(),
			"authorize",
			"isAuthorized",
			"ForbiddenException()"
		);
		String validatePredicateSourceCode = this.checkPredicate(
			service.getValidateCriteria(),
			"validate",
			"isValidated",
			"BadRequestException()"
		);
		String conflictPredicateSourceCode = this.checkPredicate(
			service.getConflictCriteria(),
			"conflict",
			"hasConflict",
			"ClientErrorException(Status.CONFLICT)"
		);

		String executeOperationSourceCode = this.getExecuteOperationSourceCode(service.getQueryCriteria(), klassName);

		// Compiler validates GET services have projections in AntlrService.reportInvalidProjection() (ERR_GET_PRJ)
		ServiceProjectionDispatch serviceProjectionDispatch = service
			.getProjectionDispatch()
			.orElseThrow(() -> new AssertionError("GET service missing projection: " + url.getUrlString()));
		Projection projection = serviceProjectionDispatch.getProjection();

		// A projection on a superclass of the service's class is serialized from the superclass's object, so each result is adapted to it
		Classifier projectionClassifier = projection.getClassifier();
		String superClassGetters = getSuperClassGetters(klass, projectionClassifier);
		String returnStatement =
			service.getServiceMultiplicity() == ServiceMultiplicity.MANY ?
				ServiceResourceGenerator.getManyReturnStatement(service, klass, projection, superClassGetters) :
				ServiceResourceGenerator.getReturnStatement(klass, projection, superClassGetters);

		ReladomoProjectionConverter reladomoProjectionConverter = ReladomoProjectionConverter.withTypeNames();
		RootReladomoNode projectionReladomoNode = reladomoProjectionConverter.getRootReladomoNode(klass, projection);
		ImmutableList<String> deepFetchStrings = projectionReladomoNode.getDeepFetchStrings();
		String deepFetchSourceCode = deepFetchStrings
			.collect((each) -> "        result.deepFetch(" + each + ");\n")
			.makeString("");

		String orderBySourceCode = this.getOrderBysSourceCode(service, klass);

		// @formatter:off
		// language=JAVA
		return ""
				+ "    @Timed\n"
				+ "    @ExceptionMetered\n"
				+ "    @" + service.getVerb().name() + "\n"
				+ "    @Path(\"" + url.getUrlString() + "\")" + queryParametersString + "\n"
				+ "    @Produces(MediaType.APPLICATION_JSON)\n"
				+ "    public Response method" + index + "(" + parameterPrefix + parametersSourceCode + ")\n"
				+ "    {\n"
				+ "        // " + klassName + "\n"
				+ "\n"
				+ userPrincipalNameLocalVariable
				+ queryOperationSourceCode
				+ authorizeOperationSourceCode
				+ validateOperationSourceCode
				+ conflictOperationSourceCode
				+ "\n"
				+ executeOperationSourceCode
				+ "        // Deep fetch using projection " + projection.getName() + "\n"
				+ deepFetchSourceCode
				+ orderBySourceCode
				+ "\n"
				+ authorizePredicateSourceCode
				+ validatePredicateSourceCode
				+ conflictPredicateSourceCode
				+ returnStatement
				+ "    }\n";
		// @formatter:on
	}

	private String getKlassName(Klass klass)
	{
		String klassName = klass.getName();
		if (klassName.equals("Klass"))
		{
			return klass.getFullyQualifiedName();
		}
		return klassName;
	}

	@Nonnull
	private String getPostSourceCode(Service service, int index)
	{
		Url url = service.getUrl();
		ServiceGroup serviceGroup = url.getServiceGroup();

		ImmutableList<ObjectBooleanPair<Parameter>> pathParameters = url
			.getPathParameters()
			.collectWith(PrimitiveTuples::pair, true);
		ImmutableList<ObjectBooleanPair<Parameter>> queryParameters = url
			.getQueryParameters()
			.collectWith(PrimitiveTuples::pair, false);

		String queryParametersString = queryParameters.isEmpty() ?
			"" :
			queryParameters.collect(ObjectBooleanPair::getOne).makeString(" // ?", "&", "");

		boolean hasAuthorizeCriteria = service.isAuthorizeClauseRequired();
		Klass klass = serviceGroup.getKlass();
		boolean isAudited = klass.isAudited();
		boolean needsSecurityContext = hasAuthorizeCriteria || isAudited;

		ServiceMultiplicity serviceMultiplicity = service.getServiceMultiplicity();

		String incomingInstanceParameterType =
			serviceMultiplicity == ServiceMultiplicity.ONE ? "ObjectNode" : "ArrayNode";
		String incomingInstanceParameterName =
			serviceMultiplicity == ServiceMultiplicity.ONE ? "incomingInstance" : "incomingInstances";

		int numParameters = service.getNumParameters() + 2; // +1 for ObjectNode/ArrayNode, +1 for UriInfo
		if (needsSecurityContext)
		{
			numParameters++;
		}

		boolean lineWrapParameters = numParameters > 1;
		String parameterPrefix = lineWrapParameters ? "\n" : "";
		String parameterIndent = lineWrapParameters ? "            " : "";

		ImmutableList<String> urlParameterStrings = pathParameters
			.newWithAll(queryParameters)
			.collectWith(this::getParameterSourceCode, parameterIndent);

		MutableList<String> parameterStrings = urlParameterStrings.toList();
		String incomingInstanceSourceCode = "%s@Nonnull @NotNull %s %s".formatted(
			parameterIndent,
			incomingInstanceParameterType,
			incomingInstanceParameterName
		);
		parameterStrings.add(incomingInstanceSourceCode);
		parameterStrings.add(parameterIndent + "@Nonnull @Context UriInfo uriInfo");

		if (needsSecurityContext)
		{
			parameterStrings.add(parameterIndent + "@Nonnull @Auth Principal principal");
		}

		String userPrincipalNameLocalVariable = needsSecurityContext ?
			"        String    userPrincipalName  = principal.getName();\n" :
			"";

		String parametersSourceCode = parameterStrings.makeString(",\n");

		String klassName = klass.getName();
		String finderName = klassName + "Finder";

		String authorizeOperationSourceCode = this.getOperation(
			finderName,
			service.getAuthorizeCriteria(),
			"authorize"
		);
		String validateOperationSourceCode = this.getOperation(finderName, service.getValidateCriteria(), "validate");
		String conflictOperationSourceCode = this.getOperation(finderName, service.getConflictCriteria(), "conflict");

		String authorizePredicateSourceCode = this.checkPredicate(
			service.getAuthorizeCriteria(),
			"authorize",
			"isAuthorized",
			"ForbiddenException()"
		);
		String validatePredicateSourceCode = this.checkPredicate(
			service.getValidateCriteria(),
			"validate",
			"isValidated",
			"BadRequestException()"
		);
		String conflictPredicateSourceCode = this.checkPredicate(
			service.getConflictCriteria(),
			"conflict",
			"hasConflict",
			"ClientErrorException(Status.CONFLICT)"
		);

		Optional<ServiceProjectionDispatch> projectionDispatch = service.getProjectionDispatch();
		String producesAnnotation = projectionDispatch.isPresent() ? "    @Produces(MediaType.APPLICATION_JSON)\n" : "";

		String createSourceCode =
			"Object persistentInstance = creator.create(klass, resolvedKeys, " + incomingInstanceParameterName + ");\n";
		String responseCode = getResponseCode(projectionDispatch, serviceGroup, klassName, createSourceCode);

		String validationAndCreationCode = getValidationAndCreationCode(
			serviceMultiplicity,
			incomingInstanceParameterName,
			userPrincipalNameLocalVariable,
			authorizeOperationSourceCode,
			validateOperationSourceCode,
			conflictOperationSourceCode,
			authorizePredicateSourceCode,
			validatePredicateSourceCode,
			conflictPredicateSourceCode,
			needsSecurityContext,
			projectionDispatch
		);

		String manyResponseCode = getManyResponseCode(projectionDispatch);

		String effectiveResponseCode =
			serviceMultiplicity == ServiceMultiplicity.MANY ? manyResponseCode : responseCode;
		String createWithoutResponseSourceCode =
			serviceMultiplicity == ServiceMultiplicity.ONE && projectionDispatch.isEmpty() ?
				"        " + createSourceCode :
				"";

		// @formatter:off
		// language=JAVA
		return ""
				+ "    @Timed\n"
				+ "    @ExceptionMetered\n"
				+ "    @" + service.getVerb().name() + "\n"
				+ "    @Path(\"" + url.getUrlString() + "\")" + queryParametersString + "\n"
				+ producesAnnotation
				+ "    public Response method" + index + "(" + parameterPrefix + parametersSourceCode + ")\n"
				+ "    {\n"
				+ "        Klass klass = this.domainModel.getClassByName(\"" + klassName + "\");\n"
				+ "\n"
				+ validationAndCreationCode
				+ createWithoutResponseSourceCode
				+ "\n"
				+ effectiveResponseCode
				+ "    }\n";
		// @formatter:on
	}

	private static String getResponseCode(
		Optional<ServiceProjectionDispatch> projectionDispatch,
		ServiceGroup serviceGroup,
		String klassName,
		String createSourceCode
	)
	{
		if (projectionDispatch.isEmpty())
		{
			return "        return Response.noContent().build();\n";
		}

		Projection projection = projectionDispatch.get().getProjection();
		String projectionName = projection.getName();

		var reladomoProjectionConverter = new ReladomoProjectionConverter();
		RootReladomoNode projectionReladomoNode = reladomoProjectionConverter.getRootReladomoNode(
			serviceGroup.getKlass(),
			projection
		);
		ImmutableList<String> deepFetchStrings = projectionReladomoNode.getDeepFetchStrings();
		String deepFetchSourceCode = deepFetchStrings
			.collect((each) -> "            result.deepFetch(" + each + ");\n")
			.makeString("");

		// @formatter:off
		return (
			""
			+ "        Projection projection = this.domainModel.getProjectionByName(\"" + projectionName + "\");\n"
			+ "\n"
			+ "        JsonNode responseJson = this.dataStore.runInTransaction((transaction) ->\n"
			+ "        {\n"
			+ "            " + createSourceCode
			+ "            MapIterable<DataTypeProperty, Object> allKeys = creator.resolveAllKeysAfterCreate(klass, resolvedKeys, persistentInstance);\n"
			+ "            " + klassName + "List result = (" + klassName + "List) (List) this.dataStore.findByKeyReturningList(klass, allKeys);\n"
			+ deepFetchSourceCode
			+ "\n"
			+ "            var responseBuilder = new KlassResponseBuilder(\n"
			+ "                    Iterate.getOnly(result),\n"
			+ "                    klass,\n"
			+ "                    projection,\n"
			+ "                    Multiplicity.ONE_TO_ONE,\n"
			+ "                    transactionInstant);\n"
			+ "            return this.objectMapper.valueToTree(responseBuilder.build());\n"
			+ "        });\n"
			+ "\n"
			+ "        UriBuilder uriBuilder = uriInfo.getAbsolutePathBuilder();\n"
			+ "        return Response.created(uriBuilder.build()).entity(responseJson).build();\n"
		);
		// @formatter:on
	}

	private static String getErrorListInitialization()
	{
		return (
			"" +
			"        MutableList<String> errors = Lists.mutable.empty();\n" +
			"        MutableList<String> warnings = Lists.mutable.empty();\n"
		);
	}

	private static String getErrorCheckAndThrow()
	{
		return (
			"" +
			getErrorCheck() +
			"\n" +
			"        // Note: warnings are logged but do not cause request failure\n" +
			"        // TODO: Consider returning warnings in response headers\n"
		);
	}

	private static String getErrorCheck()
	{
		return (
			"" +
			"        if (errors.notEmpty())\n" +
			"        {\n" +
			"            Response response = Response\n" +
			"                    .status(Status.BAD_REQUEST)\n" +
			"                    .entity(errors)\n" +
			"                    .build();\n" +
			"            throw new BadRequestException(\"Incoming data failed validation.\", response);\n" +
			"        }\n"
		);
	}

	private static String getMutationContextSetup(boolean needsSecurityContext)
	{
		return (
			"" +
			"        Instant transactionInstant = Instant.now(this.clock);\n" +
			(needsSecurityContext ?
				"        MutationContext mutationContext = new MutationContext(Optional.of(userPrincipalName), transactionInstant, Maps.immutable.empty());\n" :
				"        MutationContext mutationContext = new MutationContext(Optional.empty(), transactionInstant, Maps.immutable.empty());\n") +
			"        PersistentCreator creator = new PersistentCreator(mutationContext, this.dataStore);\n"
		);
	}

	private static String getCreateValidation(String indentation, String incomingInstanceExpression)
	{
		return (
			"" +
			indentation +
			"IncomingCreateDataModelValidator.validate(\n" +
			indentation +
			"        this.dataStore,\n" +
			indentation +
			"        userKlass,\n" +
			indentation +
			"        klass,\n" +
			indentation +
			"        mutationContext,\n" +
			indentation +
			"        " +
			incomingInstanceExpression +
			",\n" +
			indentation +
			"        errors,\n" +
			indentation +
			"        warnings);\n"
		);
	}

	private static String getOperationsAndPredicates(
		String userPrincipalNameLocalVariable,
		String authorizeOperationSourceCode,
		String validateOperationSourceCode,
		String conflictOperationSourceCode,
		String authorizePredicateSourceCode,
		String validatePredicateSourceCode,
		String conflictPredicateSourceCode
	)
	{
		return (
			"" +
			userPrincipalNameLocalVariable +
			authorizeOperationSourceCode +
			validateOperationSourceCode +
			conflictOperationSourceCode +
			"\n" +
			authorizePredicateSourceCode +
			validatePredicateSourceCode +
			conflictPredicateSourceCode
		);
	}

	private static String getValidationAndCreationCode(
		ServiceMultiplicity serviceMultiplicity,
		String incomingInstanceParameterName,
		String userPrincipalNameLocalVariable,
		String authorizeOperationSourceCode,
		String validateOperationSourceCode,
		String conflictOperationSourceCode,
		String authorizePredicateSourceCode,
		String validatePredicateSourceCode,
		String conflictPredicateSourceCode,
		boolean needsSecurityContext,
		Optional<ServiceProjectionDispatch> projectionDispatch
	)
	{
		String operationsAndPredicates = getOperationsAndPredicates(
			userPrincipalNameLocalVariable,
			authorizeOperationSourceCode,
			validateOperationSourceCode,
			conflictOperationSourceCode,
			authorizePredicateSourceCode,
			validatePredicateSourceCode,
			conflictPredicateSourceCode
		);

		if (serviceMultiplicity == ServiceMultiplicity.ONE)
		{
			return (
				"" +
				getErrorListInitialization() +
				"        ObjectNodeTypeCheckingValidator.validate(errors, " +
				incomingInstanceParameterName +
				", klass);\n" +
				"        RequiredPropertiesValidator.validate(\n" +
				"                errors,\n" +
				"                warnings,\n" +
				"                klass,\n" +
				"                " +
				incomingInstanceParameterName +
				",\n" +
				"                OperationMode.CREATE);\n" +
				"\n" +
				getErrorCheckAndThrow() +
				"\n" +
				operationsAndPredicates +
				"\n" +
				"        // Create the instance inside a transaction\n" +
				getMutationContextSetup(needsSecurityContext) +
				"        Optional<Klass> userKlass = this.domainModel.getUserClass();\n" +
				getCreateValidation("        ", incomingInstanceParameterName) +
				"\n" +
				getErrorCheck() +
				"\n" +
				"        MapIterable<DataTypeProperty, Object> resolvedKeys = creator.resolveKeysForCreate(klass, " +
				incomingInstanceParameterName +
				");\n"
			);
		}

		String singularName = incomingInstanceParameterName.replaceAll("s$", "");
		String transactionResultName = projectionDispatch
			.map((dispatch) -> "JsonNode responseJson")
			.orElse("MutableList<Object> persistentInstances");
		String transactionResultSourceCode = projectionDispatch
			.map(ServiceProjectionDispatch::getProjection)
			.map(ServiceResourceGenerator::getManyResponseSourceCode)
			.orElse("            return instances;\n");
		return (
			"" +
			getErrorListInitialization() +
			"\n" +
			"        // Validate all instances\n" +
			"        for (int i = 0; i < " +
			incomingInstanceParameterName +
			".size(); i++)\n" +
			"        {\n" +
			"            ObjectNode " +
			singularName +
			" = (ObjectNode) " +
			incomingInstanceParameterName +
			".get(i);\n" +
			"            ObjectNodeTypeCheckingValidator.validate(errors, " +
			singularName +
			", klass);\n" +
			"            RequiredPropertiesValidator.validate(\n" +
			"                    errors,\n" +
			"                    warnings,\n" +
			"                    klass,\n" +
			"                    " +
			singularName +
			",\n" +
			"                    OperationMode.CREATE);\n" +
			"        }\n" +
			"\n" +
			getErrorCheckAndThrow() +
			"\n" +
			operationsAndPredicates +
			"\n" +
			"        // Create all instances inside a transaction\n" +
			getMutationContextSetup(needsSecurityContext) +
			"        Optional<Klass> userKlass = this.domainModel.getUserClass();\n" +
			"        for (int i = 0; i < " +
			incomingInstanceParameterName +
			".size(); i++)\n" +
			"        {\n" +
			getCreateValidation("            ", "(ObjectNode) " + incomingInstanceParameterName + ".get(i)") +
			"        }\n" +
			"\n" +
			getErrorCheck() +
			"\n" +
			"        ArrayNode finalIncomingInstances = " +
			incomingInstanceParameterName +
			";\n" +
			"        " +
			transactionResultName +
			" = this.dataStore.runInTransaction(transaction -> {\n" +
			"            MutableList<Object> instances = Lists.mutable.empty();\n" +
			"            for (int i = 0; i < finalIncomingInstances.size(); i++)\n" +
			"            {\n" +
			"                ObjectNode " +
			singularName +
			" = (ObjectNode) finalIncomingInstances.get(i);\n" +
			"\n" +
			"                MapIterable<DataTypeProperty, Object> keys = creator.resolveKeysForCreate(klass, " +
			singularName +
			");\n" +
			"                instances.add(creator.create(klass, keys, " +
			singularName +
			"));\n" +
			"            }\n" +
			transactionResultSourceCode +
			"        });\n"
		);
	}

	private static String getManyResponseSourceCode(Projection projection)
	{
		return (
			"" +
			"\n" +
			"            Projection projection = this.domainModel.getProjectionByName(\"" +
			projection.getName() +
			"\");\n" +
			"\n" +
			"            var responseBuilder = new KlassResponseBuilder(\n" +
			"                    instances,\n" +
			"                    klass,\n" +
			"                    projection,\n" +
			"                    Multiplicity.ONE_TO_MANY,\n" +
			"                    transactionInstant);\n" +
			"            return this.objectMapper.valueToTree(responseBuilder.build());\n"
		);
	}

	private static String getManyResponseCode(Optional<ServiceProjectionDispatch> projectionDispatch)
	{
		if (projectionDispatch.isEmpty())
		{
			return "        return Response.noContent().build();\n";
		}

		return (
			"" +
			"        UriBuilder uriBuilder = uriInfo.getAbsolutePathBuilder();\n" +
			"        return Response.created(uriBuilder.build()).entity(responseJson).build();\n"
		);
	}

	@Nonnull
	private String getDeleteSourceCode(@Nonnull Service service, int index)
	{
		Url url = service.getUrl();

		ServiceGroup serviceGroup = url.getServiceGroup();

		ImmutableList<ObjectBooleanPair<Parameter>> pathParameters = url
			.getPathParameters()
			.collectWith(PrimitiveTuples::pair, true);
		ImmutableList<ObjectBooleanPair<Parameter>> queryParameters = url
			.getQueryParameters()
			.collectWith(PrimitiveTuples::pair, false);

		String queryParametersString = queryParameters.isEmpty() ?
			"" :
			queryParameters.collect(ObjectBooleanPair::getOne).makeString(" // ?", "&", "");

		boolean hasAuthorizeCriteria = service.isAuthorizeClauseRequired();
		Klass klass = serviceGroup.getKlass();
		boolean needsSecurityContext = hasAuthorizeCriteria || klass.isAudited();

		int numParameters = service.getNumParameters();
		if (needsSecurityContext)
		{
			numParameters++;
		}
		boolean lineWrapParameters = numParameters > 1;

		String parameterPrefix = lineWrapParameters ? "\n" : "";
		String parameterIndent = lineWrapParameters ? "            " : "";

		ImmutableList<String> urlParameterStrings = pathParameters
			.newWithAll(queryParameters)
			.collectWith(this::getParameterSourceCode, parameterIndent);

		MutableList<String> parameterStrings = urlParameterStrings.toList();

		if (needsSecurityContext)
		{
			parameterStrings.add(parameterIndent + "@Nonnull @Auth Principal principal");
		}

		String userPrincipalNameLocalVariable = needsSecurityContext ?
			"        String    userPrincipalName  = principal.getName();\n" :
			"";

		String parametersSourceCode = parameterStrings.makeString(",\n");

		String klassName = klass.getName();
		String finderName = klassName + "Finder";
		String queryOperationSourceCode = this.getOperation(finderName, service.getQueryCriteria(), "query");
		String authorizeOperationSourceCode = this.getOperation(
			finderName,
			service.getAuthorizeCriteria(),
			"authorize"
		);
		String validateOperationSourceCode = this.getOperation(finderName, service.getValidateCriteria(), "validate");
		String conflictOperationSourceCode = this.getOperation(finderName, service.getConflictCriteria(), "conflict");

		String authorizePredicateSourceCode = this.checkPredicate(
			service.getAuthorizeCriteria(),
			"authorize",
			"isAuthorized",
			"ForbiddenException()"
		);
		String validatePredicateSourceCode = this.checkPredicate(
			service.getValidateCriteria(),
			"validate",
			"isValidated",
			"BadRequestException()"
		);
		String conflictPredicateSourceCode = this.checkPredicate(
			service.getConflictCriteria(),
			"conflict",
			"hasConflict",
			"ClientErrorException(Status.CONFLICT)"
		);
		String predicatesSourceCode = Lists.immutable
			.with(authorizePredicateSourceCode, validatePredicateSourceCode, conflictPredicateSourceCode)
			.reject(String::isEmpty)
			.collect((each) -> indent(each) + "\n")
			.makeString("");

		String executeOperationSourceCode = this.getExecuteOperationSourceCode(service.getQueryCriteria(), klassName);

		String orderBySourceCode = this.getOrderBysSourceCode(service, klass);

		// A delete with a projection responds with the deleted objects, and a delete without one responds with no content
		// A system temporal class keeps the phased-out rows, so the resource reads them back after the delete
		// Any other class has no row left to read, so the resource serializes the response before the delete
		Optional<Projection> responseProjection = service
			.getProjectionDispatch()
			.map(ServiceProjectionDispatch::getProjection);
		String returnType = responseProjection.map((projection) -> "Response").orElse("void");
		boolean isOne = service.getServiceMultiplicity() == ServiceMultiplicity.ONE;
		boolean isSystemTemporal = klass.isSystemTemporal();
		String serializeResponseSourceCode = responseProjection
			.filter((projection) -> !isSystemTemporal)
			.map((projection) -> getDeleteResponseSourceCode(projection, isOne))
			.orElse("");
		Optional<Projection> phasedOutProjection = responseProjection.filter((projection) -> isSystemTemporal);
		String transactionSourceCode = responseProjection
			.map((projection) -> "JsonNode responseJson = this.dataStore.runInTransaction((transaction) ->")
			.orElse("this.dataStore.runInTransaction(() ->");
		String phasedOutResponseSourceCode = phasedOutProjection
			.map((projection) -> this.getPhasedOutResponseSourceCode(klass, projection, isOne))
			.orElse("");
		String deletedResponseSourceCode = responseProjection
			.filter((projection) -> !isSystemTemporal)
			.map((projection) -> "            return deletedJson;\n")
			.orElse("");
		String responseSourceCode = responseProjection
			.map((projection) -> "\n        return Response.ok(responseJson).build();\n")
			.orElse("");

		// @formatter:off
		// language=JAVA
		return ""
				+ "    @Timed\n"
				+ "    @ExceptionMetered\n"
				+ "    @" + service.getVerb().name() + "\n"
				+ "    @Path(\"" + url.getUrlString() + "\")" + queryParametersString + "\n"
				+ "    @Produces(MediaType.APPLICATION_JSON)\n"
				+ "    public " + returnType + " method" + index + "(" + parameterPrefix + parametersSourceCode + ")\n"
				+ "    {\n"
				+ "        Klass klass = this.domainModel.getClassByName(\"" + klassName + "\");\n"
				+ userPrincipalNameLocalVariable
				+ queryOperationSourceCode
				+ authorizeOperationSourceCode
				+ validateOperationSourceCode
				+ conflictOperationSourceCode
				+ "\n"
				+ "        Instant           transactionInstant = Instant.now(this.clock);\n"
				+ "        MutationContext   mutationContext    = new MutationContext(" + (needsSecurityContext ? "Optional.of(userPrincipalName)" : "Optional.empty()") + ", transactionInstant, Maps.immutable.empty());\n"
				+ "        PersistentDeleter deleter            = new PersistentDeleter(mutationContext, this.dataStore);\n"
				+ "\n"
				+ "        " + transactionSourceCode + "\n"
				+ "        {\n"
				+ indent(executeOperationSourceCode)
				+ "            ReladomoTreeNodeDeepFetcherListener.deepFetchOwnedHierarchy(" + klassName + "Finder.getFinderInstance(), result, klass);\n"
				+ indent(orderBySourceCode)
				+ "\n"
				+ "            if (result.isEmpty())\n"
				+ "            {\n"
				+ "                throw new ClientErrorException(\"Url valid, data not found.\", Status.GONE);\n"
				+ "            }\n"
				+ "\n"
				+ predicatesSourceCode
				+ indent(serializeResponseSourceCode)
				+ "            for (int i = result.size() - 1; i >= 0; i--)\n"
				+ "            {\n"
				+ "                Object persistentInstance = result.get(i);\n"
				+ "                deleter.deleteOrTerminate(klass, persistentInstance);\n"
				+ "            }\n"
				+ deletedResponseSourceCode
				+ phasedOutResponseSourceCode
				+ "        });\n"
				+ responseSourceCode
				+ "    }\n";
		// @formatter:on
	}

	private static String indent(String sourceCode)
	{
		return sourceCode.replaceAll("(?m)^(?=.)", "    ");
	}

	private static String getDeleteResponseSourceCode(@Nonnull Projection projection, boolean isOne)
	{
		// TODO: Report the order-by of a DELETE with multiplicity many in its response metadata
		// @formatter:off
		return (
			""
			+ "        Projection projection = this.domainModel.getProjectionByName(\"" + projection.getName() + "\");\n"
			+ "\n"
			+ "        var responseBuilder = new KlassResponseBuilder(\n"
			+ "                " + (isOne ? "Iterate.getOnly(result)" : "result") + ",\n"
			+ "                klass,\n"
			+ "                projection,\n"
			+ "                Multiplicity." + (isOne ? "ONE_TO_ONE" : "ONE_TO_MANY") + ",\n"
			+ "                transactionInstant);\n"
			+ "        JsonNode deletedJson = this.objectMapper.valueToTree(responseBuilder.build());\n"
			+ "\n"
		);
		// @formatter:on
	}

	private String getPhasedOutResponseSourceCode(@Nonnull Klass klass, @Nonnull Projection projection, boolean isOne)
	{
		String klassName = klass.getName();
		String finderName = klassName + "Finder";
		String systemName = klass
			.getSystemProperty()
			.orElseThrow(() -> new AssertionError("Expected a system property on " + klassName))
			.getName();
		String systemToName = klass
			.getSystemToProperty()
			.orElseThrow(() -> new AssertionError("Expected a system-to property on " + klassName))
			.getName();

		var reladomoProjectionConverter = new ReladomoProjectionConverter();
		RootReladomoNode projectionReladomoNode = reladomoProjectionConverter.getRootReladomoNode(klass, projection);
		String deepFetchSourceCode = projectionReladomoNode
			.getDeepFetchStrings()
			.collect((each) -> "            deletedResult.deepFetch(" + each + ");\n")
			.makeString("");

		// @formatter:off
		return (
			""
			+ "\n"
			+ "            Operation deletedOperation = queryOperation\n"
			+ "                    .and(" + finderName + "." + systemName + "().equalsEdgePoint())\n"
			+ "                    .and(" + finderName + "." + systemToName + "().eq(Timestamp.from(transactionInstant)));\n"
			+ "            " + klassName + "List deletedResult = " + finderName + ".findMany(deletedOperation);\n"
			+ deepFetchSourceCode
			+ "\n"
			+ "            Projection projection = this.domainModel.getProjectionByName(\"" + projection.getName() + "\");\n"
			+ "\n"
			+ "            var responseBuilder = new KlassResponseBuilder(\n"
			+ "                    " + (isOne ? "Iterate.getOnly(deletedResult)" : "deletedResult") + ",\n"
			+ "                    klass,\n"
			+ "                    projection,\n"
			+ "                    Multiplicity." + (isOne ? "ONE_TO_ONE" : "ONE_TO_MANY") + ",\n"
			+ "                    transactionInstant);\n"
			+ "            return this.objectMapper.valueToTree(responseBuilder.build());\n"
		);
		// @formatter:on
	}

	@Nonnull
	private String getWriteSourceCode(
		@Nonnull Service service,
		int index,
		String operationMode,
		String synchronizerClassName
	)
	{
		Url url = service.getUrl();

		ServiceGroup serviceGroup = url.getServiceGroup();

		ImmutableList<ObjectBooleanPair<Parameter>> pathParameters = url
			.getPathParameters()
			.collectWith(PrimitiveTuples::pair, true);
		ImmutableList<ObjectBooleanPair<Parameter>> queryParameters = url
			.getQueryParameters()
			.collectWith(PrimitiveTuples::pair, false);

		String queryParametersString = queryParameters.isEmpty() ?
			"" :
			queryParameters.collect(ObjectBooleanPair::getOne).makeString(" // ?", "&", "");

		boolean hasAuthorizeCriteria = service.isAuthorizeClauseRequired();
		Klass klass = serviceGroup.getKlass();
		boolean needsSecurityContext = hasAuthorizeCriteria || klass.isAudited();

		int numParameters = service.getNumParameters() + 1;
		if (needsSecurityContext)
		{
			numParameters++;
		}

		boolean lineWrapParameters = numParameters > 1;
		String parameterPrefix = lineWrapParameters ? "\n" : "";
		String parameterIndent = lineWrapParameters ? "            " : "";
		ImmutableList<String> urlParameterStrings = pathParameters
			.newWithAll(queryParameters)
			.collectWith(this::getParameterSourceCode, parameterIndent);

		MutableList<String> parameterStrings = urlParameterStrings.toList();

		if (needsSecurityContext)
		{
			parameterStrings.add(parameterIndent + "@Nonnull @Auth Principal principal");
		}

		ServiceMultiplicity serviceMultiplicity = service.getServiceMultiplicity();
		String incomingInstanceParameterType =
			serviceMultiplicity == ServiceMultiplicity.ONE ? "ObjectNode" : "ArrayNode";
		String incomingInstanceParameterName =
			serviceMultiplicity == ServiceMultiplicity.ONE ? "incomingInstance" : "incomingInstances";
		String incomingInstanceSourceCode = "%s@Nonnull @NotNull %s %s".formatted(
			parameterIndent,
			incomingInstanceParameterType,
			incomingInstanceParameterName
		);
		parameterStrings.add(incomingInstanceSourceCode);

		String userPrincipalNameLocalVariable = needsSecurityContext ?
			"        String    userPrincipalName  = principal.getName();\n" :
			"";

		String parametersSourceCode = parameterStrings.makeString(",\n");

		String klassName = klass.getName();
		String finderName = klassName + "Finder";
		String queryOperationSourceCode = this.getOperation(finderName, service.getQueryCriteria(), "query");
		String authorizeOperationSourceCode = this.getOperation(
			finderName,
			service.getAuthorizeCriteria(),
			"authorize"
		);
		String validateOperationSourceCode = this.getOperation(finderName, service.getValidateCriteria(), "validate");
		String conflictOperationSourceCode = this.getOperation(finderName, service.getConflictCriteria(), "conflict");

		String authorizePredicateSourceCode = this.checkPredicate(
			service.getAuthorizeCriteria(),
			"authorize",
			"isAuthorized",
			"ForbiddenException()"
		);
		String validatePredicateSourceCode = this.checkPredicate(
			service.getValidateCriteria(),
			"validate",
			"isValidated",
			"BadRequestException()"
		);
		String conflictPredicateSourceCode = this.checkPredicate(
			service.getConflictCriteria(),
			"conflict",
			"hasConflict",
			"ClientErrorException(Status.CONFLICT)"
		);

		String executeOperationSourceCode = this.getExecuteOperationSourceCode(service.getQueryCriteria(), klassName);

		String orderBySourceCode = this.getOrderBysSourceCode(service, klass);

		// A write with a projection responds with the written object, and a write without one responds with no content
		Optional<Projection> responseProjection = service
			.getProjectionDispatch()
			.map(ServiceProjectionDispatch::getProjection);
		String returnType = responseProjection.map((projection) -> "Response").orElse("void");
		String transactionSourceCode = responseProjection
			.map((projection) -> "JsonNode responseJson = this.dataStore.runInTransaction((transaction) ->")
			.orElse("this.dataStore.runInTransaction(() ->");
		String synchronizeSourceCode =
			"synchronizer.synchronize(klass, persistentInstance, " + incomingInstanceParameterName + ");\n";
		String responseSourceCode = responseProjection
			.map((projection) -> getWriteResponseSourceCode(projection, synchronizeSourceCode))
			.orElse("        " + synchronizeSourceCode);
		String returnSourceCode = responseProjection
			.map((projection) -> "\n        return Response.ok(responseJson).build();\n")
			.orElse("");

		// @formatter:off
		// language=JAVA
		return ""
				+ "    @Timed\n"
				+ "    @ExceptionMetered\n"
				+ "    @" + service.getVerb().name() + "\n"
				+ "    @Path(\"" + url.getUrlString() + "\")" + queryParametersString + "\n"
				+ "    @Produces(MediaType.APPLICATION_JSON)\n"
				+ "    public " + returnType + " method" + index + "(" + parameterPrefix + parametersSourceCode + ")\n"
				+ "    {\n"
				+ "        Klass klass = this.domainModel.getClassByName(\"" + klassName + "\");\n"
				+ "\n"
				+ "        MutableList<String> errors = Lists.mutable.empty();\n"
				+ "        MutableList<String> warnings = Lists.mutable.empty();\n"
				+ "        " + incomingInstanceParameterType + "TypeCheckingValidator.validate(errors, " + incomingInstanceParameterName + ", klass);\n"
				+ "        RequiredPropertiesValidator.validate(\n"
				+ "                errors,\n"
				+ "                warnings,\n"
				+ "                klass,\n"
				+ "                " + incomingInstanceParameterName + ",\n"
				+ "                " + operationMode + ");\n"
				+ "\n"
				+ "        if (errors.notEmpty())\n"
				+ "        {\n"
				+ "            Response response = Response\n"
				+ "                    .status(Status.BAD_REQUEST)\n"
				+ "                    .entity(errors)\n"
				+ "                    .build();\n"
				+ "            throw new BadRequestException(\"Incoming data failed validation.\", response);\n"
				+ "        }\n"
				+ "\n"
				+ "        if (warnings.notEmpty())\n"
				+ "        {\n"
				+ "            Response response = Response\n"
				+ "                    .status(Status.BAD_REQUEST)\n"
				+ "                    .entity(warnings)\n"
				+ "                    .build();\n"
				+ "            throw new BadRequestException(\"Incoming data failed validation.\", response);\n"
				+ "        }\n"
				+ "\n"
				+ userPrincipalNameLocalVariable
				+ queryOperationSourceCode
				+ authorizeOperationSourceCode
				+ validateOperationSourceCode
				+ conflictOperationSourceCode
				+ "\n"
				+ "        " + transactionSourceCode + "\n"
				+ "        {\n"
				+ indent(""
				+ executeOperationSourceCode
				+ "        ReladomoTreeNodeDeepFetcherListener.deepFetchOwnedHierarchy(" + klassName + "Finder.getFinderInstance(), result, klass);\n"
				+ orderBySourceCode
				+ "\n"
				+ "        if (result.isEmpty())\n"
				+ "        {\n"
				+ "            throw new ClientErrorException(\"Url valid, data not found.\", Status.GONE);\n"
				+ "        }\n"
				+ "\n"
				+ authorizePredicateSourceCode
				+ validatePredicateSourceCode
				+ conflictPredicateSourceCode
				+ "\n"
				+ "        Object persistentInstance = Iterate.getOnly(result);\n"
				+ "\n"
				+ "        Instant            transactionInstant = Instant.now(this.clock);\n"
				+ "        MutationContext    mutationContext    = new MutationContext(" + (needsSecurityContext ? "Optional.of(userPrincipalName)" : "Optional.empty()") + ", transactionInstant, Maps.immutable.empty());\n"
				+ "        Optional<Klass>    userKlass          = this.domainModel.getUserClass();\n"
				+ "        IncomingUpdateDataModelValidator.validate(\n"
				+ "                this.dataStore,\n"
				+ "                userKlass,\n"
				+ "                klass,\n"
				+ "                " + operationMode + ",\n"
				+ "                mutationContext,\n"
				+ "                persistentInstance,\n"
				+ "                " + incomingInstanceParameterName + ",\n"
				+ "                errors,\n"
				+ "                warnings);\n"
				+ "        if (errors.notEmpty())\n"
				+ "        {\n"
				+ "            Response response = Response\n"
				+ "                    .status(Status.BAD_REQUEST)\n"
				+ "                    .entity(errors)\n"
				+ "                    .build();\n"
				+ "            throw new BadRequestException(\"Incoming data failed validation.\", response);\n"
				+ "        }\n"
				+ "        if (warnings.notEmpty())\n"
				+ "        {\n"
				+ "            Response response = Response\n"
				+ "                    .status(Status.BAD_REQUEST)\n"
				+ "                    .entity(warnings)\n"
				+ "                    .build();\n"
				+ "            throw new BadRequestException(\"Incoming data failed validation.\", response);\n"
				+ "        }\n"
				+ "\n"
				+ "        PersistentSynchronizer synchronizer   = new " + synchronizerClassName + "(mutationContext, this.dataStore);\n"
				+ responseSourceCode)
				+ "        });\n"
				+ returnSourceCode
				+ "    }\n";
		// @formatter:on
	}

	private static String getWriteResponseSourceCode(@Nonnull Projection projection, String synchronizeSourceCode)
	{
		// @formatter:off
		return (
			""
			+ "\n"
			+ "        Projection projection = this.domainModel.getProjectionByName(\"" + projection.getName() + "\");\n"
			+ "\n"
			+ "        " + synchronizeSourceCode
			+ "\n"
			+ "        var responseBuilder = new KlassResponseBuilder(\n"
			+ "                persistentInstance,\n"
			+ "                klass,\n"
			+ "                projection,\n"
			+ "                Multiplicity.ONE_TO_ONE,\n"
			+ "                transactionInstant);\n"
			+ "        return this.objectMapper.valueToTree(responseBuilder.build());\n"
		);
		// @formatter:on
	}

	@Nonnull
	private static String getSuperClassGetters(@Nonnull Klass klass, @Nonnull Classifier projectionClassifier)
	{
		ImmutableList<Klass> superClassChain = klass.getSuperClassChain();
		return superClassChain
			.take(superClassChain.indexOf(projectionClassifier) + 1)
			.collect((each) -> ".get" + each.getName() + "SuperClass()")
			.makeString("");
	}

	private static String getManyReturnStatement(
		@Nonnull Service service,
		@Nonnull Klass klass,
		@Nonnull Projection projection,
		String superClassGetters
	)
	{
		String dataSourceCode = superClassGetters.isEmpty() ?
			"result" :
			"result.asEcList().collect((each) -> each" + superClassGetters + ")";
		String setOrderBySourceCode = service
			.getOrderBy()
			.map(ServiceResourceGenerator::getSetOrderBySourceCode)
			.orElse("");
		return ServiceResourceGenerator.getResponseSourceCode(
			klass,
			projection,
			superClassGetters,
			dataSourceCode,
			Multiplicity.ZERO_TO_MANY,
			setOrderBySourceCode
		);
	}

	private static String getResponseSourceCode(
		@Nonnull Klass klass,
		@Nonnull Projection projection,
		String superClassGetters,
		String dataSourceCode,
		@Nonnull Multiplicity multiplicity,
		String setOrderBySourceCode
	)
	{
		String dataKlassName = superClassGetters.isEmpty() ? klass.getName() : projection.getClassifier().getName();

		// @formatter:off
		return ""
				+ "        Klass klass = this.domainModel.getClassByName(\"" + dataKlassName + "\");\n"
				+ "        Projection projection = this.domainModel.getProjectionByName(\"" + projection.getName() + "\");\n"
				+ "\n"
				+ "        var responseBuilder = new KlassResponseBuilder(\n"
				+ "                " + dataSourceCode + ",\n"
				+ "                klass,\n"
				+ "                projection,\n"
				+ "                Multiplicity." + multiplicity.name() + ",\n"
				+ "                UtcInfinityTimestamp.getDefaultInfinityInstant());\n"
				+ setOrderBySourceCode
				+ "        return Response.ok(responseBuilder.build()).build();\n";
		// @formatter:on
	}

	private static String getSetOrderBySourceCode(@Nonnull OrderBy orderBy)
	{
		String clauses = ServiceResourceGenerator.getStoredOrderByMemberReferencePaths(orderBy)
			.collect(ServiceResourceGenerator::getResponseOrderBySourceCode)
			.makeString(",\n");
		return clauses.isEmpty() ? "" : "        responseBuilder.setOrderBy(List.of(\n" + clauses + "));\n";
	}

	private static ImmutableList<OrderByMemberReferencePath> getStoredOrderByMemberReferencePaths(
		@Nonnull OrderBy orderBy
	)
	{
		return orderBy
			.getOrderByMemberReferencePaths()
			// TODO: Support ordering by a derived property, and report it in the response metadata
			.reject((each) -> each.getThisMemberReferencePath().getProperty().isDerived());
	}

	private static String getResponseOrderBySourceCode(@Nonnull OrderByMemberReferencePath orderByMemberReferencePath)
	{
		ThisMemberReferencePath thisMemberReferencePath = orderByMemberReferencePath.getThisMemberReferencePath();
		String path = thisMemberReferencePath
			.getAssociationEnds()
			.collect(AssociationEnd::getName)
			.newWith(thisMemberReferencePath.getProperty().getName())
			.makeString("this.", ".", "");
		OrderByDirection orderByDirection = orderByMemberReferencePath
			.getOrderByDirectionDeclaration()
			.getOrderByDirection();
		return "                new KlassResponseOrderBy(\"%s\", OrderByDirection.%s)".formatted(
			path,
			orderByDirection.name()
		);
	}

	@Nonnull
	private static String getReturnStatement(
		@Nonnull Klass klass,
		@Nonnull Projection projection,
		String superClassGetters
	)
	{
		// TODO: throw a better error than 500 for getOnly

		// @formatter:off
		return ""
				+ "        if (result.isEmpty())\n"
				+ "        {\n"
				+ "            throw new ClientErrorException(\"Url valid, data not found.\", Status.GONE);\n"
				+ "        }\n"
				+ ServiceResourceGenerator.getResponseSourceCode(
					klass,
					projection,
					superClassGetters,
					"Iterate.getOnly(result)" + superClassGetters,
					Multiplicity.ONE_TO_ONE,
					"");
		// @formatter:on
	}

	private String getParameterSourceCode(@Nonnull ObjectBooleanPair<Parameter> pair, String indent)
	{
		Parameter parameter = pair.getOne();
		boolean isPathParameter = pair.getTwo();

		// TODO: Hibernate validation annotations

		String nullableAnnotation = parameter.getMultiplicity() == Multiplicity.ZERO_TO_ONE ? "@Nullable " : "";

		DataType parameterType = parameter.getType();
		String typeString = parameter.getMultiplicity().isToMany() ?
			"Set<" + this.getParameterType(parameterType) + ">" :
			this.getParameterType(parameterType);

		return String.format(
			"%s%s@%s(\"%s\") %s %s",
			indent,
			nullableAnnotation,
			isPathParameter ? "PathParam" : "QueryParam",
			parameter.getName(),
			typeString,
			parameter.getName()
		);
	}

	@Nonnull
	private String getOperation(String finderName, @Nonnull Optional<Criteria> optionalCriteria, String criteriaName)
	{
		return optionalCriteria.map((criteria) -> this.getOperation(finderName, criteria, criteriaName)).orElse("");
	}

	@Nonnull
	private String getOperation(String finderName, @Nonnull Criteria criteria, String criteriaName)
	{
		String operation = this.getOperation(finderName, criteria);
		String paddedOperationName = String.format("%-18s", criteriaName + "Operation");
		return "        Operation " + paddedOperationName + " = " + operation + ";\n";
	}

	@Nonnull
	private String getOperation(String finderName, @Nonnull Criteria criteria)
	{
		var stringBuilder = new StringBuilder();
		criteria.visit(new OperationCriteriaVisitor(finderName, stringBuilder));
		return stringBuilder.toString();
	}

	@Nonnull
	private String getOptionalOperation(
		String finderName,
		@Nonnull Optional<Criteria> optionalCriteria,
		String criteriaName
	)
	{
		return optionalCriteria
			.map((criteria) -> this.getOptionalOperation(finderName, criteria, criteriaName))
			.orElse("");
	}

	@Nonnull
	private String getOptionalOperation(String finderName, @Nonnull Criteria criteria, String criteriaName)
	{
		String operation = this.getOperation(finderName, criteria);
		String paddedOperationName = String.format("%-18s", criteriaName + "Operation");

		return (
			"" +
			"        Operation " +
			paddedOperationName +
			" = " +
			criteriaName +
			" == null\n" +
			"                ? " +
			finderName +
			".all()\n" +
			"                : " +
			operation +
			";\n"
		);
	}

	private String checkPredicate(
		@Nonnull Optional<Criteria> optionalCriteria,
		String criteriaName,
		String flagName,
		String exceptionName
	)
	{
		return optionalCriteria
			.map((criteria) -> this.checkPredicate(criteriaName, flagName, exceptionName))
			.orElse("");
	}

	@Nonnull
	private String checkPredicate(String criteriaName, String flagName, String exceptionName)
	{
		// @formatter:off
		return ""
				+ "        boolean " + flagName + " = result.asEcList().allSatisfy(" + criteriaName + "Operation::matches);\n"
				+ "        if (!" + flagName + ")\n"
				+ "        {\n"
				+ "            throw new " + exceptionName + ";\n"
				+ "        }\n";
		// @formatter:on
	}

	@Nonnull
	private String getExecuteOperationSourceCode(@Nonnull Optional<Criteria> queryCriteria, String klassName)
	{
		if (queryCriteria.isEmpty())
		{
			return "";
		}

		return MessageFormat.format("        {0}List result = {0}Finder.findMany(queryOperation);\n", klassName);
	}

	@Nonnull
	private String getOrderBysSourceCode(@Nonnull Service service, @Nonnull Klass klass)
	{
		ImmutableList<String> orderBySourceCodeClauses = service
			.getOrderBy()
			.map(this::getOrderBySourceCodeClauses)
			.orElseGet(Lists.immutable::empty)
			.newWithAll(this.getKeyOrderBySourceCodeClauses(service, klass));

		if (orderBySourceCodeClauses.isEmpty())
		{
			return "";
		}

		var stringBuilder = new StringBuilder();
		for (var i = 0; i < orderBySourceCodeClauses.size(); i++)
		{
			String orderBySourceCodeClause = orderBySourceCodeClauses.get(i);
			if (i == 0)
			{
				stringBuilder.append(orderBySourceCodeClause);
			}
			else
			{
				stringBuilder.append(".and(");
				stringBuilder.append(orderBySourceCodeClause);
				stringBuilder.append(")");
			}
		}

		return "\n        result.setOrderBy(" + stringBuilder + ");\n";
	}

	private ImmutableList<String> getOrderBySourceCodeClauses(@Nonnull OrderBy orderBy)
	{
		return ServiceResourceGenerator.getStoredOrderByMemberReferencePaths(orderBy).collect(
			this::getOrderBySourceCode
		);
	}

	private ImmutableList<String> getKeyOrderBySourceCodeClauses(@Nonnull Service service, @Nonnull Klass klass)
	{
		if (service.getServiceMultiplicity() == ServiceMultiplicity.ONE)
		{
			return Lists.immutable.empty();
		}

		return klass
			.getKeyProperties()
			.collectWith(
				(keyProperty, klassName) -> klassName + "Finder." + keyProperty.getName() + "().ascendingOrderBy()",
				klass.getName()
			);
	}

	@Nonnull
	private String getOrderBySourceCode(@Nonnull OrderByMemberReferencePath orderByMemberReferencePath)
	{
		return (
			this.getThisMemberReferencePathSourceCode(orderByMemberReferencePath.getThisMemberReferencePath()) +
			this.getOrderByDirectionDeclarationSourceCode(orderByMemberReferencePath.getOrderByDirectionDeclaration())
		);
	}

	private String getThisMemberReferencePathSourceCode(@Nonnull ThisMemberReferencePath thisMemberReferencePath)
	{
		Klass klass = thisMemberReferencePath.getKlass();
		var result = new StringBuilder(klass.getName() + "Finder");
		for (AssociationEnd associationEnd : thisMemberReferencePath.getAssociationEnds())
		{
			result.append(this.getPropertySourceCode(klass, associationEnd));
			klass = associationEnd.getType();
		}
		result.append(this.getPropertySourceCode(klass, thisMemberReferencePath.getProperty()));
		return result.toString();
	}

	private String getPropertySourceCode(Klass klass, Property property)
	{
		String superClassPathSourceCode = this.getSuperClassPath(klass, property.getOwningClassifier())
			.collect((each) -> "." + UPPER_TO_LOWER_CAMEL.convert(each.getName()) + "SuperClass()")
			.makeString("");
		return "%s.%s()".formatted(superClassPathSourceCode, property.getName());
	}

	private ImmutableList<Klass> getSuperClassPath(Klass klass, Classifier owningClassifier)
	{
		MutableList<Klass> result = Lists.mutable.empty();
		Klass currentKlass = klass;
		while (currentKlass != owningClassifier && currentKlass != null)
		{
			Optional<Klass> superClass = currentKlass.getSuperClass();
			superClass.ifPresent(result::add);
			currentKlass = superClass.orElse(null);
		}
		return result.toImmutable();
	}

	@Nonnull
	private String getOrderByDirectionDeclarationSourceCode(
		@Nonnull OrderByDirectionDeclaration orderByDirectionDeclaration
	)
	{
		OrderByDirection orderByDirection = orderByDirectionDeclaration.getOrderByDirection();
		return switch (orderByDirection)
		{
			case ASCENDING -> ".ascendingOrderBy()";
			case DESCENDING -> ".descendingOrderBy()";
			default -> throw new AssertionError();
		};
	}

	private String getParameterType(DataType dataType)
	{
		if (dataType instanceof Enumeration)
		{
			return "String";
			// return ((Enumeration) dataType).getName();
		}
		if (dataType instanceof PrimitiveType primitiveType)
		{
			return PrimitiveToJavaParameterTypeVisitor.getJavaType(primitiveType);
		}
		throw new AssertionError();
	}
}
