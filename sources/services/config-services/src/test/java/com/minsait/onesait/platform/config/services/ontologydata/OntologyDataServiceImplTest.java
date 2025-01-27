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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yaml.snakeyaml.Yaml;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.commons.exception.GenericOPException;
import com.minsait.onesait.platform.config.model.Configuration;
import com.minsait.onesait.platform.config.model.Configuration.Type;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.repository.ConfigurationRepository;
import com.minsait.onesait.platform.config.repository.DataModelRepository;
import com.minsait.onesait.platform.config.repository.OntologyRepository;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.config.services.ontologydata.OntologyDataServiceImpl.EncryptionOperations;
import com.minsait.onesait.platform.router.service.app.model.OperationModel;
import com.minsait.onesait.platform.router.service.app.model.OperationModel.OperationType;
import com.minsait.onesait.platform.router.service.app.model.OperationModel.QueryType;
import com.minsait.onesait.platform.router.service.app.model.OperationModel.Source;
import com.networknt.schema.ValidationMessage;

@ExtendWith(MockitoExtension.class)
public class OntologyDataServiceImplTest {

	@InjectMocks
	OntologyDataServiceImpl service;

	@Mock
	private OntologyRepository ontologyRepository;
	
	@Mock
	private ConfigurationRepository configurationRepository;
	
	@Mock
	private ConfigurationService configurationService;
	@Mock
	private DataModelRepository dataModelRepository;

	private ObjectMapper objectMapper = new ObjectMapper();

	private OnesaitPlatformJsonSchemaFactory onesaitPlatformJsonSchemaFactory;
	
	
	private Ontology createOntology(String jsonSchema) {
		final Ontology ontology = new Ontology();
		final String ontologyName = "Commands";
		ontology.setId("1");
        ontology.setIdentification(ontologyName);
        ontology.setJsonSchema(jsonSchema);
        return ontology;
	}
	
	private OperationModel createOperationModel(Ontology ontology, String data, OperationType operationType) {
		final String user = "developer";
		final Source source = Source.INTERNAL_ROUTER;
		final String clientConnection = "connection1";
		final String deviceTemplate = "platform1";
		final String device = "instance1";
		final String clientSession = "session1";
		
		OperationModel om = OperationModel.builder(ontology.getIdentification(), operationType, user, source)
				.clientConnection(clientConnection).deviceTemplate(deviceTemplate).device(device)
				.clientSession(clientSession).body(data).cacheable(false)
				.queryType(QueryType.NATIVE).build();
		
		return om;
	}
	
	@BeforeEach
	private void initService() {
		service.setObjectMapper(objectMapper);
		onesaitPlatformJsonSchemaFactory = new OnesaitPlatformJsonSchemaFactory(
				configurationService, dataModelRepository, objectMapper);
		service.setJsonSchemaFactory(onesaitPlatformJsonSchemaFactory);
	}
	
	@Test
	@DisplayName("Should not throw an exception")
	public void given_OneValidJsonSchemaAndOneCompliantJson_When_TheJsonIsValidated_Then_ExceptionIsNotLauched()
			throws DataSchemaValidationException, IOException {
		Ontology ontology = createOntology(TestResources.GOOD_JSON_SCHEMA);
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());
		Assertions.assertDoesNotThrow(() -> {
			final JsonNode dataJson = objectMapper.readTree(TestResources.DATA_FOR_GOOD_JSON);
			service.checkOntologySchemaCompliance(dataJson, ontology);
		});		
	}

	@Test
	public void given_OneInvalidJsonSchemaAndOneCompliantJson_When_TheJsonIsValidated_Then_ExceptionIsLauched()
			throws DataSchemaValidationException, IOException {
		Ontology ontology = createOntology(TestResources.BAD_JSON_SCHEMA);
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());
		DataSchemaValidationException thrown = Assertions.assertThrows(DataSchemaValidationException.class, () -> {
			final JsonNode dataJson = objectMapper.readTree(TestResources.DATA_FOR_GOOD_JSON);
			service.checkOntologySchemaCompliance(dataJson, ontology);
		});
		
		Assertions.assertTrue(thrown.getMessage().contains("$.Command: required property 'ERROR_ID_NAME' not found"));
	}

	@Test
	public void given_OneValidJsonSchemaAndOneNotCompliantJson_When_TheJsonIsValidated_Then_ItReturnsFalse()
			throws DataSchemaValidationException, IOException {
		Ontology ontology = createOntology(TestResources.GOOD_JSON_SCHEMA);
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());
		DataSchemaValidationException thrown = Assertions.assertThrows(DataSchemaValidationException.class, () -> {
			final JsonNode dataJson = objectMapper.readTree(TestResources.DATA_FOR_NONVALID_JSON);
			service.checkOntologySchemaCompliance(dataJson, ontology);
		});
		
		Assertions.assertTrue(thrown.getMessage().contains("$: required property 'Command' not found"));
	}

	@Test
	public void given_OneValidOperationModel_When_TheDataContextHasToBeCreated_Then_TheCompleteDataWithTheDataContextIsGenerated()
			throws JsonProcessingException, IOException {
		final String ontologyName = "Commands";
		final OperationType operationType = OperationType.INSERT;
		final String user = "developer";
		final Source source = Source.INTERNAL_ROUTER;
		final String clientConnection = "connection1";
		final String deviceTemplate = "platform1";
		final String device = "instance1";
		final String clientSession = "session1";
		OperationModel om = OperationModel.builder(ontologyName, operationType, user, source)
				.clientConnection(clientConnection).deviceTemplate(deviceTemplate).device(device)
				.clientSession(clientSession).body(TestResources.DATA_FOR_GOOD_JSON).cacheable(false)
				.queryType(QueryType.NATIVE).build();

		JsonNode jsonBody = service.addContextData(om, null);
		assertTrue(jsonBody != null, "The body should be created");

		JsonNode contextData = jsonBody.findValue("contextData");
		assertTrue(contextData != null, "The contextData should be created");

		JsonNode timestampJSON = contextData.findValue("timestamp");
		String date = timestampJSON.asText();
		// format: "yyyy-MM-dd'T'HH:mm:ss'Z'"
		assertTrue(date.charAt(4) == '-', "The timestamp should be created with the correct format");
		assertTrue(date.charAt(7) == '-', "The timestamp should be created with the correct format");
		assertTrue(date.charAt(10) == 'T', "The timestamp should be created with the correct format");
		assertTrue(date.charAt(13) == ':', "The timestamp should be created with the correct format");
		assertTrue(date.charAt(16) == ':', "The timestamp should be created with the correct format");
		assertTrue(date.charAt(19) == 'Z', "The timestamp should be created with the correct format");

		JsonNode timezoneIdJSON = contextData.findValue("timezoneId");
		assertTrue(timezoneIdJSON != null, "The timezoneId should be created");

		JsonNode userJSON = contextData.findValue("user");
		assertTrue( userJSON.asText().equals(user), "The user should be created");

		JsonNode deviceTemplateJSON = contextData.findValue("deviceTemplate");
		assertTrue(deviceTemplateJSON.asText().equals(deviceTemplate), "The deviceTemplate should be created");

		JsonNode deviceJSON = contextData.findValue("device");
		assertTrue(deviceJSON.asText().equals(device), "The device should be created");

		JsonNode clientConnectionJSON = contextData.findValue("clientConnection");
		assertTrue(clientConnectionJSON.asText().equals(clientConnection), "The clientConnection should be created");

		JsonNode clientSessionJSON = contextData.findValue("clientSession");
		assertTrue(clientSessionJSON.asText().equals(clientSession), "The clientSession should be created");
	}

	@Test
	public void given_OneOntologyThatDoesNotAllowEncryption_When_AnInsertIsPerformed_Then_NothingIsDone()
			throws JsonProcessingException, IOException, GenericOPException {

		final Ontology ontology = createOntology(TestResources.GOOD_JSON_SCHEMA);
		OperationModel om = createOperationModel(ontology, TestResources.DATA_FOR_GOOD_JSON, OperationModel.OperationType.INSERT);	
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());

		JsonNode dataOrig = objectMapper.readTree(TestResources.DATA_FOR_GOOD_JSON);
		service.checkOntologySchemaComplianceBulk(dataOrig, ontology, EncryptionOperations.ENCRYPT, om);
		String encryptedData = dataOrig.toString();

		assertTrue(TestResources.DATA_FOR_GOOD_JSON.equals(encryptedData), "If ontology does not allow encryption, data should not be encrypted");
	}
	
	@Test
	public void given_OneOntologyThatAllowsEncryption_When_ArrayIsUsedToDecrypt_Then_TheHoleArrayIsDecrypt() throws IOException {
		final Ontology ontology = createOntology(TestResources.SMALL_SCHEMA_WITH_ENCRYPTION);
		OperationModel om = createOperationModel(ontology, TestResources.DATA_FOR_GOOD_ARRAY_JSON, OperationModel.OperationType.INSERT);	
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());	
		
		ontology.setAllowsCypherFields(true);
        
		JsonNode dataOrig = objectMapper.readTree(TestResources.DATA_FOR_GOOD_ARRAY_JSON);
		service.checkOntologySchemaComplianceBulk(dataOrig, ontology, EncryptionOperations.ENCRYPT, om);
		String encryptedData = dataOrig.toString();
 
		JsonNode jsonEndData = objectMapper.readTree(encryptedData);
		om = createOperationModel(ontology, encryptedData, OperationModel.OperationType.QUERY);	
		service.checkOntologySchemaComplianceBulk(jsonEndData, ontology, EncryptionOperations.DECRYPT, om);
        String decrypt = jsonEndData.toString();
        
        String origin = objectMapper.readTree(TestResources.DATA_FOR_GOOD_ARRAY_JSON).toString(); //just to avoid scape characters
        
        assertTrue(origin.equals(decrypt), "Decrypt should be inverse operation of Encrypt");
	}

	@Test
	public void given_OneOntologyThatDoesAllowEncryptionWithRefsInTheSchema_When_AnInsertIsPerformed_Then_CorrectDataIsEncripted()
			throws JsonProcessingException, IOException, GenericOPException {

		final Ontology ontology = createOntology(TestResources.SMALL_SCHEMA_WITH_ENCRYPTION);
		OperationModel om = createOperationModel(ontology, TestResources.DATA_FOR_GOOD_JSON, OperationModel.OperationType.INSERT);	
		ontology.setAllowsCypherFields(true);
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());

		JsonNode dataOrig = objectMapper.readTree(TestResources.DATA_FOR_GOOD_JSON);
		service.checkOntologySchemaComplianceBulk(dataOrig, ontology, EncryptionOperations.ENCRYPT, om);
		String encryptedData = dataOrig.toString();
		
		JsonNode jsonData = objectMapper.readTree(TestResources.DATA_FOR_GOOD_JSON);
		JsonNode id = jsonData.findPath("id");
		JsonNode jsonEncryptedData = objectMapper.readTree(encryptedData);
		JsonNode encryptedId = jsonEncryptedData.findPath("id");

		assertFalse(id.toString().equals(encryptedId.toString()), "Data should be encrypted");
	}

	@Test
	public void given_OneOntologyThatDoesAllowEncryptionWithSchemaWithArraysAndObjects_When_AnInsertIsPerformed_Then_CorrectDataIsEncripted()
			throws JsonProcessingException, IOException, GenericOPException {
		final Ontology ontology = createOntology(TestResources.LONG_SCHEMA_WITH_ENCRYPTED);
		OperationModel om = createOperationModel(ontology, TestResources.DATA_FOR_LONG_SCHEMA_TO_ENCRYPT, OperationModel.OperationType.INSERT);	
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());
		ontology.setAllowsCypherFields(true);

		JsonNode dataOrig = objectMapper.readTree(TestResources.DATA_FOR_LONG_SCHEMA_TO_ENCRYPT);
		service.checkOntologySchemaComplianceBulk(dataOrig, ontology, EncryptionOperations.ENCRYPT, om);
		String encryptedData = dataOrig.toString();

		JsonNode jsonData = objectMapper.readTree(TestResources.DATA_FOR_LONG_SCHEMA_TO_ENCRYPT);
		JsonNode name = jsonData.findPath("image").path("media").path("name");
		JsonNode mime = jsonData.findPath("image").path("media").path("mime");
		JsonNode coordinates = jsonData.findPath("geometry").path("coordinates");
		JsonNode measures = jsonData.findPath("measures");

		JsonNode jsonEncryptedData = objectMapper.readTree(encryptedData);
		JsonNode encryptedName = jsonEncryptedData.findPath("image").path("media").path("name");
		JsonNode encryptedMime = jsonEncryptedData.findPath("image").path("media").path("mime");
		JsonNode encryptedCoordinates = jsonEncryptedData.findPath("geometry").path("coordinates");
		JsonNode encryptedMeasures = jsonEncryptedData.findPath("measures");

		assertFalse(name.toString().equals(encryptedName.toString()), "Feed.image.media.name should be encrypted");
		assertFalse(measures.toString().equals(encryptedMeasures.toString()), "Feed.measures[0].name should be encrypted");
		assertFalse(coordinates.toString().equals(encryptedCoordinates.toString()), "Feed.geometry.coordinates should be encrypted");
		assertTrue(mime.toString().equals(encryptedMime.toString()), "Feed.image.media.mime should not be encrypted");

	}
	

	@Test
	public void given_OneOntologyThatAllowsEncryptedDataAndOneEncryptedEntity_When_DecryptionOfDataIsRequested_Then_TheClearEntityIsReturned()
			throws IOException, GenericOPException {
		final Ontology ontology = createOntology(TestResources.SMALL_SCHEMA_WITH_ENCRYPTION);
		OperationModel om = createOperationModel(ontology, TestResources.DATA_FOR_GOOD_JSON, OperationModel.OperationType.INSERT);	
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());
		ontology.setAllowsCypherFields(true);

		JsonNode dataOrig = objectMapper.readTree(TestResources.DATA_FOR_GOOD_JSON);
		service.checkOntologySchemaComplianceBulk(dataOrig, ontology, EncryptionOperations.ENCRYPT, om);
		String encryptedData = dataOrig.toString();

		JsonNode jsonData = objectMapper.readTree(TestResources.DATA_FOR_GOOD_JSON);
		JsonNode id = jsonData.findPath("id");
		JsonNode jsonEndData = objectMapper.readTree(encryptedData);
		JsonNode encryptedId = jsonEndData.findPath("id");

		assertFalse(id.toString().equals(encryptedId.toString()), "Data should be encrypted");

		om = createOperationModel(ontology, TestResources.DATA_FOR_GOOD_JSON, OperationModel.OperationType.QUERY);	
		service.checkOntologySchemaComplianceBulk(jsonEndData, ontology, EncryptionOperations.DECRYPT, om);
		String clearData = jsonEndData.toString();

		assertTrue(clearData.equals(jsonData.toString()), "Data should be equal after encrytion and decryption process");

	}
	
	@Test
	public void given_OneOntologyThatAllowsEncryptedDataAndOneEncryptedEntityWithObjectData_When_DecryptionOfDataIsRequested_Then_TheClearEntityIsReturned()
			throws IOException, GenericOPException {
		
		final Ontology ontology = createOntology(TestResources.LONG_SCHEMA_WITH_ENCRYPTED);
		OperationModel om = createOperationModel(ontology, TestResources.DATA_FOR_LONG_SCHEMA_TO_ENCRYPT, OperationModel.OperationType.INSERT);

		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());
	
		ontology.setAllowsCypherFields(true);
		JsonNode dataOrig = objectMapper.readTree(TestResources.DATA_FOR_LONG_SCHEMA_TO_ENCRYPT);
		service.checkOntologySchemaComplianceBulk(dataOrig, ontology, EncryptionOperations.ENCRYPT, om);
		String encryptedData = dataOrig.toString();

		JsonNode jsonData = objectMapper.readTree(TestResources.DATA_FOR_LONG_SCHEMA_TO_ENCRYPT);
		JsonNode measures = jsonData.findPath("measures");
		JsonNode jsonEndData = objectMapper.readTree(encryptedData);
		JsonNode encryptedMeasures = jsonEndData.findPath("measures");

		assertFalse(measures.toString().equals(encryptedMeasures.toString()), "Data should be encrypted");

		om = createOperationModel(ontology, TestResources.DATA_FOR_LONG_SCHEMA_TO_ENCRYPT, OperationModel.OperationType.QUERY);	
		service.checkOntologySchemaComplianceBulk(jsonEndData, ontology, EncryptionOperations.DECRYPT, om);
		String clearData = jsonEndData.toString();

		assertTrue(clearData.equals(jsonData.toString()), "Data should be equal after encrytion and decryption process");

	}
	
	@Test
	public void given_OneEntityWithContext_When_InsertIsDone_ContextIsAdded() throws IOException {

		final Ontology ontology = createOntology(TestResources.GOOD_JSON_SCHEMA);
		OperationModel om = createOperationModel(ontology, TestResources.DATA_FOR_GOOD_JSON, OperationModel.OperationType.INSERT);	
		
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());
		
		try {
			List<String> preProcessInsertData = service.preProcessInsertData(om, true, ontology);
			JsonNode jsonData = objectMapper.readTree(preProcessInsertData.get(0));
			JsonNode jsonNode = jsonData.get("contextData");
			JsonNode timestampNode = jsonNode.get("timestampMillis");
			long timestamp = timestampNode.asLong();
			assertTrue(timestamp > 0, "Context data must be created");
		} catch (IOException e) {
			assertTrue(false, "There should not be exceptions");
		}
	}
	
	@Test
	@DisplayName("Should not throw an exception")
	public void given_OneValidJsonSchemaWithDefaultValuesAndOneCompliantJson_When_TheJsonIsValidated_Then_DefaultValuesAreAdded()
			throws DataSchemaValidationException, IOException {
		Ontology ontology = createOntology(TestResources.SCHEMA_WITH_DEFAULT_VALUES);
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());
		Assertions.assertDoesNotThrow(() -> {
			final JsonNode dataJson = objectMapper.readTree(TestResources.DATA_FOR_DEFAULT_VALUES_JSON);
			service.checkOntologySchemaCompliance(dataJson, ontology);
		});		
	}
	
	private Map parseYaml(String yaml) {
		final Yaml yamlParser = new Yaml();
		return (Map) yamlParser.load(yaml);
	}
	
	@Test
	public void given_OneValisJsonSchemaWithDataClassAndPropertyClass_When_DataAccomplishesAllValidations_Then_ItSuccesses() throws IOException {
		Ontology ontology = createOntology(TestResources.SCHEMA_CLASSES);
		OperationModel om = createOperationModel(ontology, TestResources.DATA_FOR_ENTITY_WITH_CLASS, OperationModel.OperationType.INSERT);	
		Configuration configuration = new Configuration();
		configuration.setType(Type.DATACLASS);
		String yaml = IOUtils.toString(
			      this.getClass().getResourceAsStream("/dataClassConfigExample.yaml"),
			      "UTF-8"
			    );
		configuration.setYmlConfig(yaml);
		
		ontology.setEnableDataClass(true);
		
		when(ontologyRepository.getSchemaAsJsonNode(ontology)).thenReturn(ontology.getJsonSchema());
		when(configurationRepository.findByTypeAndIdentificationIgnoreCase(any(), any())).thenReturn(configuration);
		when(configurationService.fromYaml(any())).thenReturn(parseYaml(configuration.getYmlConfig()));
		
		Assertions.assertDoesNotThrow(() -> {
			final JsonNode dataJson = objectMapper.readTree(TestResources.DATA_FOR_ENTITY_WITH_CLASS);
			service.checkOntologySchemaComplianceBulk(dataJson, ontology, EncryptionOperations.NONE, om);
			Assertions.assertTrue(dataJson.get("TestingClasses").get("adult").asText().equals("yes"), "property adult should be created");
		});
		
	}
	
	@Test
	public void given_OneOldValidSchemaV3_When_ItIsValidated_Then_ItSuccesses() throws IOException {
		Set<ValidationMessage> reportJsonSchemaValid = service.reportJsonSchemaValid(TestResources.SCHEMA_V3_VIRTUAL_ONTOLOGY);
		assertTrue(reportJsonSchemaValid.size() == 0);	
	}
}
