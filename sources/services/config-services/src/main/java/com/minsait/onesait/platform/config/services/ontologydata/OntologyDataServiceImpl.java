/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2024 SPAIN
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *      http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.minsait.onesait.platform.config.services.ontologydata;

import static com.minsait.onesait.platform.config.services.ontologydata.EncryptDecryptJsonSchemaWalkListener.INIT_VECTOR;
import static com.minsait.onesait.platform.config.services.ontologydata.EncryptDecryptJsonSchemaWalkListener.KEY;
import static com.minsait.onesait.platform.config.services.ontologydata.OnesaitPlatformJsonSchemaKeywords.ENCRYPT_PROPERTY;
import static com.minsait.onesait.platform.config.services.ontologydata.OnesaitPlatformJsonSchemaKeywords.ENTITY_D_CLASS_PROPERTY;
import static com.minsait.onesait.platform.config.services.ontologydata.OnesaitPlatformJsonSchemaKeywords.PROPERTY_D_CLASS_PROPERTY;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.google.common.annotations.VisibleForTesting;
import com.minsait.onesait.platform.commons.audit.producer.EventProducer;
import com.minsait.onesait.platform.commons.exception.GenericOPException;
import com.minsait.onesait.platform.commons.exception.GenericRuntimeOPException;
import com.minsait.onesait.platform.commons.model.ContextData;
import com.minsait.onesait.platform.commons.security.BasicEncryption;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.model.OntologyVirtual;
import com.minsait.onesait.platform.config.repository.ConfigurationRepository;
import com.minsait.onesait.platform.config.repository.OntologyRepository;
import com.minsait.onesait.platform.config.repository.OntologyVirtualRepository;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.config.services.ontology.dto.OntologyRelation;
import com.minsait.onesait.platform.config.services.ontology.dto.OntologyRelation.RelationType;
import com.minsait.onesait.platform.router.service.app.model.OperationModel;
import com.networknt.schema.ExecutionContext;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.PathType;
import com.networknt.schema.SchemaId;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.ValidationResult;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OntologyDataServiceImpl implements OntologyDataService {

	public enum EncryptionOperations {
		ENCRYPT, DECRYPT, NONE
	}

	@Autowired
	private OntologyRepository ontologyRepository;

	@Autowired
	private ConfigurationRepository configurationRepository;

	@Autowired
	private ConfigurationService configurationService;

	@Autowired
	private OntologyVirtualRepository ontologyVirtualRepository;

	@Autowired
	EventProducer auditableAscpect;

	private ObjectMapper objectMapper;

	@Autowired
	void setObjectMapper(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	private OnesaitPlatformJsonSchemaFactory jsonSchemaFactory;

	@Autowired
	void setJsonSchemaFactory(OnesaitPlatformJsonSchemaFactory jsonSchemaFactory) {
		this.jsonSchemaFactory = jsonSchemaFactory;
	}

	private static final String ENCRYPT_WORD = "$ENCRYPT(";
	private static final String DELIMITER = ")";
	private static final String ESCAPE_CHAR = "\\";
	private static final String REGEX = "(?<!" + Pattern.quote(ESCAPE_CHAR) + ")" + Pattern.quote(DELIMITER);
	private static final String OBJECT_TYPE = "object";
	private static final String ARRAY_TYPE = "array";
	private static final String TYPE_WORD = "type";
	private static final String SLASH = "/";

	private static final String PROP_STR = "properties";
	private static final String JSON_ERROR = "Error working with JSON data";
	private static final String REQ_STR = "required";
	private static final String REQ_PROP_STR = "Required properties of new schema do not match old schema";
	private static final String REQ_SAME_SCH = "Schema can't be modified in this type of ontology, please delete all data and then change it";

	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
			.withZone(ZoneId.of("UTC"));

	@Override
	public void checkOntologySchemaCompliance(final JsonNode data, final Ontology ontology) {
		checkOntologySchemaComplianceBulk(data, ontology, EncryptionOperations.NONE, null);
	}

	@VisibleForTesting
	void checkOntologySchemaComplianceBulk(final JsonNode data, final Ontology ontology, EncryptionOperations operation,
			OperationModel operationModel) {
		if (data.isArray()) {
			for (final JsonNode arrayElement : data) {
				checkOntologySchemaCompliance(arrayElement, ontology, operation, operationModel);
			}
		} else {
			checkOntologySchemaCompliance(data, ontology, operation, operationModel);
		}
	}

	private void checkOntologySchemaCompliance(final JsonNode data, final Ontology ontology,
			EncryptionOperations operation, OperationModel operationModel) {
		try {
			final String ontologySchema = ontologyRepository.getSchemaAsJsonNode(ontology);
			JsonSchema jsonSchema = jsonSchemaFactory.getJsonSchema(ontologySchema);

			checkJsonCompliantWithSchema(data, jsonSchema, ontology, operation, operationModel);
		} catch (final IOException e) {
			throw new DataSchemaValidationException("Error reading data for checking schema compliance", e);
		}
	}

	private void checkJsonCompliantWithSchema(final JsonNode data, final JsonSchema schema, final Ontology ontology,
			EncryptionOperations operation, OperationModel operationModel) {

		ExecutionContext executionContext = new ExecutionContext();
		executionContext.getExecutionConfig().setFormatAssertionsEnabled(true);

		ValidationResult result;
		SchemaValidatorsConfig schemaValidatorsConfig = null;
		boolean validationRequired = true;

		if (ontology.isEnableDataClass()) {
			schemaValidatorsConfig = jsonSchemaFactory.createGenericSchemaValidatorConfig();
			schemaValidatorsConfig.addKeywordWalkListener(ENTITY_D_CLASS_PROPERTY,
					new EntityDClassJsonSchemaWalkListener(operationModel, configurationRepository,
							configurationService, auditableAscpect));

			schemaValidatorsConfig.addKeywordWalkListener(PROPERTY_D_CLASS_PROPERTY,
					new PropertyDClassJsonSchemaWalkListener(operationModel, configurationRepository,
							configurationService, auditableAscpect));
		}

		if (ontology.isAllowsCypherFields()) {
			if (schemaValidatorsConfig == null) {
				schemaValidatorsConfig = jsonSchemaFactory.createGenericSchemaValidatorConfig();
			}
			schemaValidatorsConfig.addKeywordWalkListener(ENCRYPT_PROPERTY,
					new EncryptDecryptJsonSchemaWalkListener(operationModel, operation, objectMapper));

			if (operation == EncryptionOperations.DECRYPT) {
				validationRequired = false;
			}
		}

		if (schemaValidatorsConfig != null) {
			result = schema.withConfig(schemaValidatorsConfig).walk(executionContext, data, validationRequired);
		} else {
			result = schema.walk(executionContext, data, validationRequired);
		}

		Set<ValidationMessage> validationMessages = result.getValidationMessages();

		if (validationMessages != null && validationMessages.size() > 0) {
			final StringBuilder msgError = new StringBuilder();
			for (final ValidationMessage msg : validationMessages) {
				msgError.append(System.lineSeparator());
				msgError.append('\t');
				msgError.append(msg.toString());
			}

			throw new DataSchemaValidationException(
					"Error processing data:" + data.toString() + " Cause:" + msgError.toString());
		}
	}

	@VisibleForTesting
	JsonNode addContextData(final OperationModel operationModel, JsonNode data) throws IOException {

		final String body = operationModel.getBody();
		final String user = operationModel.getUser();
		final String clientConnection = operationModel.getClientConnection();
		final String deviceTemplate = operationModel.getDeviceTemplate();
		final String device = operationModel.getDevice();
		final String clientSession = operationModel.getClientSession();
		final String source = operationModel.getSource().name();

		final String timezoneId = ZoneId.of("UTC").toString();
		final LocalDateTime now = LocalDateTime.now(ZoneId.of("UTC"));
		final String timestamp = now.format(formatter);

		final long timestampMillis = System.currentTimeMillis();
		final ContextData contextData = ContextData.builder(user, timezoneId, timestamp, timestampMillis, source)
				.clientConnection(clientConnection).deviceTemplate(deviceTemplate).device(device)
				.clientSession(clientSession).build();

		final JsonNode jsonBody;
		if (data == null) {
			jsonBody = objectMapper.readTree(body);
		} else {
			jsonBody = data;
		}
		if (jsonBody.isObject()) {
			final ObjectNode nodeBody = (ObjectNode) jsonBody;
			nodeBody.set("contextData", objectMapper.valueToTree(contextData));
			return nodeBody;
		} else {
			throw new IllegalStateException("Body should have a valid json object");
		}

	}

	private String preprocessInsertInstance(JsonNode data, OperationModel operationModel, final boolean addContext,
			final Ontology ontology) {
		// insertDefaultValues(ontology.getJsonSchema(), data,
		// ontology.isEnableDataClass(), operationModel);

		checkOntologySchemaCompliance(data, ontology, EncryptionOperations.ENCRYPT, operationModel);
		try {

			final JsonNode preProcessedDataWithConext = addContext ? addContextData(operationModel, data) : data;

			// final JsonNode processedData =
			// preProcessAllowingArrays(preProcessedDataWithConext, ontology,
			// EncryptionOperations.ENCRYPT, operationModel.getOperationType());
			return preProcessedDataWithConext.toString();

		} catch (final IOException e) {
			throw new GenericRuntimeOPException(JSON_ERROR, e);
		}
	}

	@Override
	public List<String> preProcessInsertData(OperationModel operationModel, final boolean addContext,
			final Ontology ontology) throws IOException {

		final List<String> preProcessedData = new ArrayList<>();
		try {
			final JsonNode dataNode = objectMapper.readTree(operationModel.getBody());
			if (dataNode.isArray()) {
				for (final JsonNode instance : (ArrayNode) dataNode) {
					preProcessedData.add(preprocessInsertInstance(instance, operationModel, addContext, ontology));
				}
			} else {
				preProcessedData.add(preprocessInsertInstance(dataNode, operationModel, addContext, ontology));

			}
			return preProcessedData;

		} catch (JsonParseException e) {
			String jsonBody = transformQueryToJson(operationModel.getBody(), operationModel);
			final JsonNode dataNode = objectMapper.readTree(jsonBody);
			preProcessedData.add(preprocessInsertInstance(dataNode, operationModel, addContext, ontology));
			return preProcessedData;
		}

	}

	private String transformQueryToJson(String body, OperationModel operationModel) throws JsonProcessingException {

		String rawQuery = body;

		if (StringUtils.countOccurrencesOf(body, "}") > 1) {

			String cleanedQuery = rawQuery.replaceFirst("^db\\.[a-zA-Z]+\\.insert\\(", "").replaceAll("\\);$", "");
			cleanedQuery = cleanedQuery.replaceAll("\\r\\n", "").trim().replace("'", "").replace("\\", "");
			cleanedQuery = cleanedQuery.replaceAll("([\\s{,])([a-zA-Z0-9_]+)\\s*:", "$1\"$2\":");
			JsonNode outerNode = objectMapper.readTree(cleanedQuery);

			ObjectNode rootNode = objectMapper.createObjectNode();
			ObjectNode entityNode = objectMapper.createObjectNode();

			Iterator<Map.Entry<String, JsonNode>> fields = outerNode.fields();

			while (fields.hasNext()) {
				Map.Entry<String, JsonNode> entry = fields.next();
				String externalKey = entry.getKey();
				JsonNode valueNode = entry.getValue();

				if (valueNode.isObject()) {

					Iterator<Map.Entry<String, JsonNode>> internalFields = valueNode.fields();
					while (internalFields.hasNext()) {
						Map.Entry<String, JsonNode> internalEntry = internalFields.next();
						String internalKey = internalEntry.getKey();
						JsonNode internalValue = internalEntry.getValue();

						if (internalKey.equals(externalKey)) {
							entityNode.put(internalKey, internalValue.asText());
						} else if (entityNode.get(externalKey) == null) {
							entityNode.put(externalKey, "");
						}
					}

				} else {
					entityNode.put(externalKey, valueNode.asText());
				}
			}
			rootNode.set(operationModel.getOntologyName(), entityNode);
			return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);

		} else {

			String cleanedQuery = rawQuery.replaceFirst("^db\\.[a-zA-Z]+\\.insert\\(", "").replaceAll("\\);$", "");
			cleanedQuery = cleanedQuery.replaceAll("\\r\\n", "").trim();

			ObjectMapper objectMapper = new ObjectMapper();
			ObjectNode objectNode = objectMapper.createObjectNode();

			String[] keyValuePairs = cleanedQuery.split(",");
			for (String pair : keyValuePairs) {
				String[] keyValue = pair.split(":");
				if (keyValue.length == 2) {
					String key = keyValue[0].trim().replaceAll("[^\\w]", "");
					String value = keyValue[1].trim().replaceAll("[^\\w]", "");
					objectNode.put(key, value);
				}
			}

			ObjectNode rootNode = objectMapper.createObjectNode();
			rootNode.set(operationModel.getOntologyName(), objectNode);

			String jsonString = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);

			return jsonString;
		}

	}

	@Override
	public String preProcessUpdateData(final OperationModel operationModel) throws IOException {
		final String ontologyName = operationModel.getOntologyName();
		final Ontology ontology = ontologyRepository.findByIdentification(ontologyName);
		final JsonNode dataNode = objectMapper.readTree(operationModel.getBody());

		checkOntologySchemaComplianceBulk(dataNode, ontology, EncryptionOperations.ENCRYPT, operationModel);

		return dataNode.toString();
	}

	@Override
	public String decrypt(String data, String ontologyName, String user) throws OntologyDataUnauthorizedException {
		final Ontology ontology = ontologyRepository.findByIdentification(ontologyName);
		if (ontology.getUser().getUserId().equals(user)) {
			try {
				final JsonNode dataNode = objectMapper.readTree(data);
				OperationModel operationModel = new OperationModel();
				operationModel.setOperationType(OperationModel.OperationType.QUERY);
				checkOntologySchemaComplianceBulk(dataNode, ontology, EncryptionOperations.DECRYPT, operationModel);
				return dataNode.toString();
			} catch (final IOException e) {
				throw new OntologyDataJsonProblemException(JSON_ERROR, e);
			}
		} else {
			throw new OntologyDataUnauthorizedException("Only the owner can decrypt data");
		}
	}

	@Override
	public void checkTitleCaseSchema(String schemaString) {
		ExecutionContext executionContext = new ExecutionContext();
		SchemaValidatorsConfig schemaValidatorsConfig = new SchemaValidatorsConfig();
		schemaValidatorsConfig.addPropertyWalkListener(new CheckPropertyNameCaseJsonSchemaWalkListener());

		JsonNode jsonSchema = null;
		try {
			jsonSchema = objectMapper.readTree(schemaString);
		} catch (JsonProcessingException e) {
			log.error("Error parsing schema to JsonObject", e);
			throw new OntologyDataJsonProblemException("Invalid Schema");
		}

		JsonSchema schema = jsonSchemaFactory.getJsonSchemaFactory().getSchema(jsonSchema, schemaValidatorsConfig);

		schema.walk(executionContext, null, false);

	}

	private void processPropertiesForTitleCase(String field, JsonNode value, JsonNode root, String pointer) {
		if (!value.path("$ref").isMissingNode()) {
			final String ref = value.path("$ref").asText();
			final String newPointer = ref.substring(ref.lastIndexOf("#/")).substring(1);
			root.at(newPointer + "/" + PROP_STR).fields()
					.forEachRemaining(e -> processPropertiesForTitleCase(e.getKey(), e.getValue(), root, newPointer));
		} else {
			// if all field is UPPER is not a exception
			if (!field.equalsIgnoreCase(field) && Character.isUpperCase(field.charAt(0))) {
				throw new OntologyDataJsonProblemException("Properties can not start with Upper case : " + field);
			}
			if (!value.path(TYPE_WORD).isMissingNode()) {
				processSubPropertiesForTilteCase(field, value, root, pointer);
			}
		}
	}

	private void processSubPropertiesForTilteCase(String field, JsonNode value, JsonNode root, String pointer) {
		final String type = value.path(TYPE_WORD).asText();
		if (type.equalsIgnoreCase(OBJECT_TYPE)) {
			final String newPointer = pointer + "/" + field + "/" + PROP_STR;
			root.at(newPointer).fields()
					.forEachRemaining(e -> processPropertiesForTitleCase(e.getKey(), e.getValue(), root, newPointer));

		} else if (type.equalsIgnoreCase(ARRAY_TYPE)) {
			final String newPointer = pointer + "/" + field + "/items";
			root.at(newPointer).elements().forEachRemaining(n -> {
				if (!n.path(PROP_STR).isMissingNode()) {
					n.path(PROP_STR).fields().forEachRemaining(
							e -> processPropertiesForTitleCase(e.getKey(), e.getValue(), root, newPointer));
				}
			});
		}
	}

	@Override
	public void checkRequiredFields(String dbJsonSchema, String newJsonSchema) {
		try {
			final JsonNode rootNew = objectMapper.readTree(newJsonSchema);
			final JsonNode rootDb = objectMapper.readTree(dbJsonSchema);
			iteratePropertiesRequired(rootDb, rootNew);
		} catch (final IOException e) {
			log.error("checkRequiredFields", e);
			throw new OntologyDataJsonProblemException("Not valid json schema");
		}

	}

	private void proccessRequiredProperties(JsonNode oldSchema, JsonNode newSchema) {
		if (!oldSchema.path(REQ_STR).isMissingNode()) {
			JsonNode required = oldSchema.path(REQ_STR);
			final ArrayList<String> properties = new ArrayList<>();
			required.elements().forEachRemaining(n -> properties.add(n.asText()));
			required = newSchema.path(REQ_STR);
			final ArrayList<String> propertiesNew = new ArrayList<>();
			required.elements().forEachRemaining(n -> propertiesNew.add(n.asText()));
			if (!properties.containsAll(propertiesNew)) {
				throw new OntologyDataJsonProblemException(REQ_PROP_STR);
			}
		} else if (!newSchema.path(REQ_STR).isMissingNode()) {
			throw new OntologyDataJsonProblemException(REQ_PROP_STR);
		}
	}

	private void iteratePropertiesRequired(JsonNode oldSchema, JsonNode newSchema) {
		if (StringUtils.isEmpty(oldSchema) || oldSchema.asText().equals("{}")) {
			return;
		}
		final String ref = refJsonSchema(oldSchema);
		String pointer = "/" + PROP_STR;
		if (StringUtils.hasText(ref)) {
			pointer = ref + pointer;
		}
		if (!oldSchema.at(ref + "/required").isMissingNode()) {
			proccessRequiredProperties(oldSchema.at(ref), newSchema.at(ref));
		} else if (!newSchema.at(ref + "/required").isMissingNode()) {
			throw new OntologyDataJsonProblemException(REQ_PROP_STR);
		}

		if (!oldSchema.at(pointer).isMissingNode()) {
			final JsonNode properties = oldSchema.at(pointer);
			final JsonNode propertiesNew = newSchema.at(pointer);
			final Iterator<Entry<String, JsonNode>> elements = properties.fields();
			while (elements.hasNext()) {
				final Entry<String, JsonNode> e = elements.next();
				if (!e.getValue().path(REQ_STR).isMissingNode()) {
					final String path = e.getKey();
					processSingleProperty4Required(e.getValue(), propertiesNew.path(path));

				}
			}
		}
	}

	private void processSingleProperty4Required(JsonNode oldSchema, JsonNode newSchema) {
		proccessRequiredProperties(oldSchema, newSchema);
		if (!oldSchema.path(TYPE_WORD).isMissingNode() && oldSchema.path(TYPE_WORD).asText().equals(OBJECT_TYPE)) {
			final JsonNode properties = oldSchema.path(PROP_STR);
			final JsonNode propertiesNew = newSchema.path(PROP_STR);
			final Iterator<Entry<String, JsonNode>> elements = properties.fields();
			while (elements.hasNext()) {
				final Entry<String, JsonNode> e = elements.next();
				if (!e.getValue().path(REQ_STR).isMissingNode()) {
					final String path = e.getKey();
					processSingleProperty4Required(e.getValue(), propertiesNew.path(path));

				}
			}
		}
	}

	@Override
	public String refJsonSchema(JsonNode schema) {
		final Iterator<Entry<String, JsonNode>> elements = schema.path(PROP_STR).fields();
		String reference = "";
		while (elements.hasNext()) {
			final Entry<String, JsonNode> entry = elements.next();
			if (!entry.getValue().path("$ref").isMissingNode()) {
				final String ref = entry.getValue().path("$ref").asText();
				reference = ref.substring(ref.lastIndexOf("#/")).substring(1);
			}
		}
		return reference;
	}

	@Override
	public Set<ValidationMessage> reportJsonSchemaValid(String jsonSchema) throws IOException {

		JsonNode schema = objectMapper.readTree(jsonSchema);
		JsonSchema schemaMetadata = getMetaSchema(schema);
		return schemaMetadata.validate(schema);
	}

	private JsonSchema getMetaSchema(JsonNode schema) {
		SchemaValidatorsConfig config = new SchemaValidatorsConfig();
		config.setPathType(PathType.JSON_POINTER);
		JsonSchema metaSchema = null;
		if (schema.has("$schema")) {
			String schemaIRI = schema.get("$schema").asText();
			metaSchema = switch (schemaIRI) {
			// this is for dealing with the schemas created in Virtual Ontologies. They are
			// Draft-3 version and have some issues with "id".
			// why have an ad hoc definition of draft-03 and a MetaSchema definition in
			// OnesaitPlatformJsonSchemaKeywords.
			case "http://json-schema.org/draft-03/schema": {
				yield jsonSchemaFactory.getJsonSchemaFactory()
						.getSchema(OnesaitPlatformJsonSchemaKeywords.jsonSchemav3_adapted_for_VirtualOntology);
			}
			default: {
				yield jsonSchemaFactory.getJsonSchemaFactory().getSchema(SchemaLocation.of(schemaIRI), config);
			}
			};
		} else {
			metaSchema = jsonSchemaFactory.getJsonSchemaFactory().getSchema(SchemaLocation.of(SchemaId.V202012),
					config);
		}
		return metaSchema;
	}

	// TO-DO optimizar llamadas al repository
	@Override
	public Set<OntologyRelation> getOntologyReferences(String ontologyIdentification) throws IOException {
		final Ontology ontology = ontologyRepository.findByIdentification(ontologyIdentification);
		final Set<OntologyRelation> relations = new TreeSet<>();
		final ObjectMapper mapperI = new ObjectMapper();
		final JsonNode schemaOrigin = mapperI.readTree(ontology.getJsonSchema());
		if (!schemaOrigin.path("_references").isMissingNode()) {
			schemaOrigin.path("_references").forEach(r -> {
				final RelationType relationType = r.path("relationType").isMissingNode() ? RelationType.ONE_TO_ONE
						: RelationType.valueOf(r.path("relationType").asText());
				String srcAtt = r.path("self").asText();
				String targetAtt = r.path("target").asText().split("#")[1];
				final String targetOntology = r.path("target").asText().split("#")[0].replace("ontologies/schema/", "");
				final Ontology target = ontologyRepository.findByIdentification(targetOntology);
				final String refOrigin = refJsonSchema(schemaOrigin);
				if (!"".equals(refOrigin)) {
					srcAtt = srcAtt.replaceAll(refOrigin.replace("/", ""), schemaOrigin.at("/required/0").asText());
				}
				if (target == null) {
					log.error("Target ontology of " + ontology.getIdentification() + " not found on platform");
				}

				try {
					final JsonNode schemaTarget = mapperI.readTree(target.getJsonSchema());
					final String refTarget = refJsonSchema(schemaTarget);
					if (!"".equals(refTarget)) {
						targetAtt = targetAtt.replaceAll(refTarget.replace("/", ""),
								schemaTarget.at("/required/0").asText());
					}
				} catch (final IOException e) {
					log.debug("No $ref");
				}
				targetAtt = targetAtt.replaceAll(PROP_STR + ".", "").replaceAll("items.", "").replaceAll(".items", "");
				srcAtt = srcAtt.replaceAll(PROP_STR + ".", "").replaceAll("items.", "").replaceAll(".items", "");
				relations.add(new OntologyRelation(ontology.getIdentification(), target.getIdentification(), srcAtt,
						targetAtt, relationType));

			});

		}
		return relations;
	}

	@Override
	public Map<String, String> getOntologyPropertiesWithPath4Type(String ontologyIdentification, String type) {
		final Map<String, String> map = new HashMap<>();
		final Ontology ontology = ontologyRepository.findByIdentification(ontologyIdentification);
		if (ontology != null) {
			final ObjectMapper mapperI = new ObjectMapper();
			try {
				final JsonNode schema = mapperI.readTree(ontology.getJsonSchema());
				final String reference = refJsonSchema(schema);
				final String parentNode = reference.equals("") ? PROP_STR + "."
						: reference.replace(SLASH, "") + ".properties.";
				final String path = reference.equals("") ? SLASH + PROP_STR : reference + SLASH + PROP_STR;
				final JsonNode properties = schema.at(path);

				properties.fields().forEachRemaining(e -> {
					if (e.getValue().path(TYPE_WORD) instanceof TextNode
							&& e.getValue().path(TYPE_WORD).asText().equals(type)) {
						map.put(e.getKey(), parentNode + e.getKey());
					} else if (e.getValue().path(TYPE_WORD) instanceof ArrayNode) {
						e.getValue().path(TYPE_WORD).forEach(n -> {
							if (n.asText().equals(type)) {
								map.put(e.getKey(), parentNode + e.getKey());
							}
						});
					}

				});
			} catch (final IOException e) {
				log.error("Could not read json schema for properties");
			}
		}
		return map;
	}

	@Override
	public void checkSameSchema(String dbJsonSchema, String newJsonSchema) {
		if (!dbJsonSchema.equals(newJsonSchema)) {
			throw new OntologyDataJsonProblemException(REQ_SAME_SCH);
		}
	}

	@Override
	public String decryptAllUsers(String data, String ontologyName) throws OntologyDataUnauthorizedException {
		final Ontology ontology = ontologyRepository.findByIdentification(ontologyName);
		if (ontology != null) {
			if (ontology.isAllowsCypherFields()) {
				try {
					final JsonNode dataNode = objectMapper.readTree(data);
					OperationModel operationModel = new OperationModel();
					operationModel.setOperationType(OperationModel.OperationType.QUERY);
					checkOntologySchemaComplianceBulk(dataNode, ontology, EncryptionOperations.DECRYPT, operationModel);
					return dataNode.toString();
				} catch (final IOException e) {
					throw new OntologyDataJsonProblemException(JSON_ERROR, e);
				}
			} else {
				return data;
			}
		} else {
			log.error("Target ontology of " + ontologyName + " not found on platform");
			return "Target ontology of " + ontologyName + " not found on platform";
		}
	}

	@Override
	public String encryptQuery(String query, boolean mongo) {
		try {
			int firstInd;
			String firstPart;
			String dataToEncryptEscaped;
			String dataToEncrypt;
			String datosEnc;
			while (query.contains(ENCRYPT_WORD)) {
				firstInd = query.indexOf(ENCRYPT_WORD);
				firstPart = query.substring(firstInd + ENCRYPT_WORD.length());
				dataToEncryptEscaped = firstPart.split(REGEX)[0];
				dataToEncrypt = dataToEncryptEscaped.replace(ESCAPE_CHAR + DELIMITER, DELIMITER);
				datosEnc = BasicEncryption.encrypt(KEY, INIT_VECTOR, dataToEncrypt);
				query = query.replace(ENCRYPT_WORD + dataToEncryptEscaped + ')', datosEnc);
			}
			return query;
		} catch (final GenericOPException e) {
			log.error("Cannot encrypt query", e);
			return query;
		}
	}

//	private JsonNode insertDefaultValues(String schema, JsonNode inst, boolean dclasspreprocessing,
//			OperationModel operationModel) {
//		try {
//			final JsonNode jsonSchmema = mapper.readTree(schema);
//			final HashMap<String, JsonNode> hash = new HashMap<String, JsonNode>();
//			findDefault(jsonSchmema, "", hash, dclasspreprocessing, inst, operationModel);
//			for (final String i : hash.keySet()) {
//				updateInstance(inst, i, hash.get(i));
//			}
//		} catch (final JsonProcessingException e) {
//			log.error("Cannot insert default values for schema", e);
//		}
//		return inst;
//	}

//	private void findDefault(JsonNode schema, String path, HashMap<String, JsonNode> hash, boolean dclasspreprocessing,
//			JsonNode inst, OperationModel operationModel) {
//		// find properties
//		if (schema.has("properties")) {
//			final JsonNode properties = schema.path("properties");
//			for (final Iterator<Map.Entry<String, JsonNode>> jsonFields = properties.fields(); jsonFields.hasNext();) {
//				final Map.Entry<String, JsonNode> jsonField = jsonFields.next();
//				final String name = jsonField.getKey();
//				JsonNode jsonValue = jsonField.getValue();
//
//				// check if has $ref else check default
//				if (jsonValue.has("$ref")) {
//					String definition = jsonValue.path("$ref").asText();
//					definition = definition.substring(2);
//					jsonValue = schema.path(definition);
//					if (path.length() == 0) {
//						path = name;
//					} else {
//						path = path + "." + name;
//					}
//					findDefault(jsonValue, path, hash, dclasspreprocessing, inst, operationModel);
//
//				} else if (jsonValue.has("default")) {
//					// if has default save node and path
//					if (path.length() == 0) {
//						hash.put(name, jsonValue);
//					} else {
//						hash.put(path + "." + name, jsonValue);
//					}
//
//				} else if (jsonValue.has("properties")) {
//					if (path.length() == 0) {
//						findDefault(jsonValue, name, hash, dclasspreprocessing, inst, operationModel);
//					} else {
//						findDefault(jsonValue, path + "." + name, hash, dclasspreprocessing, inst, operationModel);
//					}
//
//				} else if (jsonValue.has("propdclass") && dclasspreprocessing) {
//					final JsonNode dclassNames = jsonValue.get("propdclass");
//					for (final JsonNode dclassName : dclassNames) {
//						final String[] dclassParts = dclassName.textValue().split("\\.");
//						final Configuration config = configurationRepository
//								.findByTypeAndIdentificationIgnoreCase(Type.DATACLASS, dclassParts[0]);
//
//						final String propToChange = name;
//						if (config != null && properties.has(propToChange)) {
//							final Map<String, Object> dclassyml = (Map<String, Object>) configurationService
//									.fromYaml(config.getYmlConfig()).get("dataclass");
//
//							final ArrayList<Map<String, Object>> rules = (ArrayList<Map<String, Object>>) dclassyml
//									.get("dataclassrules");
//							for (final Map<String, Object> rule : rules) {
//								if (rule.get("rulename").toString().equalsIgnoreCase(dclassParts[1])
//										&& rule.get("ruletype").toString().equalsIgnoreCase("property")) {
//									final ArrayList<Map<String, Object>> changes = (ArrayList<Map<String, Object>>) rule
//											.get("changes");
//									if (changes != null) {
//										changes.sort(Comparator.comparing(m -> (Integer) m.get("order")));
////										executeScripts(changes, propToChange, inst, path, operationModel);
//									}
//
//									final ArrayList<Map<String, Object>> validations = (ArrayList<Map<String, Object>>) rule
//											.get("validations");
//									if (validations != null) {
//										validations.sort(Comparator.comparing(m -> (Integer) m.get("order")));
////										executeScripts(validations, propToChange, inst, path, operationModel);
//									}
//								}
//								// ELSE NO SE ENCUENTRA LA REGLA ESPECÍFICA DEL DATACLASS
//							}
//						}
//					}
//				}
//			}
//		}
//
//		if (schema.has("entitydclass") && dclasspreprocessing) {
//			final JsonNode entitydclassname = schema.get("entitydclass");
//			for (final JsonNode edclassName : entitydclassname) {
//				final String[] dclassParts = edclassName.textValue().split("\\.");
//				final Configuration config = configurationRepository
//						.findByTypeAndIdentificationIgnoreCase(Type.DATACLASS, dclassParts[0]);
//				final Map<String, Object> dclassyml = (Map<String, Object>) configurationService
//						.fromYaml(config.getYmlConfig()).get("dataclass");
//
//				final ArrayList<Map<String, Object>> rules = (ArrayList<Map<String, Object>>) dclassyml
//						.get("dataclassrules");
//				for (final Map<String, Object> rule : rules) {
//					if (rule.get("rulename").toString().equalsIgnoreCase(dclassParts[1])
//							&& rule.get("ruletype").toString().equalsIgnoreCase("entity")) {
//						final ArrayList<Map<String, Object>> changes = (ArrayList<Map<String, Object>>) rule
//								.get("changes");
//						if (changes != null) {
//							changes.sort(Comparator.comparing(m -> (Integer) m.get("order")));
//							entityDClassCondition(changes, inst, schema.get("title"), operationModel);
//						}
//
//						final ArrayList<Map<String, Object>> validations = (ArrayList<Map<String, Object>>) rule
//								.get("validations");
//						if (validations != null) {
//							validations.sort(Comparator.comparing(m -> (Integer) m.get("order")));
//							entityDClassCondition(validations, inst, schema.get("title"), operationModel);
//						}
//					}
//				}
//			}
//		}
//	}

//	private void updateInstance(JsonNode inst, String path, JsonNode defau) {
//		final String[] parts = path.split("\\.");
//		final List<String> partsList = new ArrayList<String>();
//		partsList.addAll(Arrays.asList(parts));
//		completInstance(inst, partsList, defau);
//	}

//	private void completInstance(JsonNode inst, List<String> parts, JsonNode defau) {
//		final ObjectMapper mapper = new ObjectMapper();
//		final String index = parts.remove(0);
//		if (parts.size() == 0) {
//			if (inst.path(index).isMissingNode()) {
//				// check if there are array of types
//				String type = "string";
//				if (defau.path("type").isArray()) {
//					for (final JsonNode arrayItem : defau.path("type")) {
//						if (!arrayItem.asText().equals("null")) {
//							type = arrayItem.asText().toLowerCase();
//						}
//					}
//				} else {
//					type = defau.path("type").asText().toLowerCase();
//				}
//				if (type.equals("string")) {
//					((ObjectNode) inst).put(index, defau.path("default").textValue());
//				} else if (type.equals("number")) {
//					((ObjectNode) inst).put(index, defau.path("default").asDouble());
//				} else if (type.equals("integer")) {
//					((ObjectNode) inst).put(index, defau.path("default").asInt());
//				} else if (type.equals("boolean")) {
//					((ObjectNode) inst).put(index, defau.path("default").asBoolean());
//				}
//			}
//		} else {
//			if (inst.path(index).isMissingNode()) {
//				((ObjectNode) inst).put(index, mapper.createObjectNode());
//				completInstance(inst.path(index), parts, defau);
//			} else {
//				completInstance(inst.path(index), parts, defau);
//			}
//		}
//
//	}

	@Override
	public String getTableForEntity(String entityIdentification) {
		final Ontology o = ontologyRepository.findByIdentification(entityIdentification);
		if (o != null) {
			final OntologyVirtual ov = ontologyVirtualRepository.findByOntologyId(o);
			if (ov != null) {
				return ov.getDatasourceTableName();
			}
		}
		return null;
	}

}
