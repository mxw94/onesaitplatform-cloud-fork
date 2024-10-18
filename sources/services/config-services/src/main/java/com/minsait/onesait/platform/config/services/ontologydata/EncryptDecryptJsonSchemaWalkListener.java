/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2023 SPAIN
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

import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.commons.exception.GenericRuntimeOPException;
import com.minsait.onesait.platform.commons.security.BasicEncryption;
import com.minsait.onesait.platform.config.services.ontologydata.OntologyDataServiceImpl.EncryptionOperations;
import com.minsait.onesait.platform.router.service.app.model.OperationModel;
import com.networknt.schema.JsonNodePath;
import com.networknt.schema.JsonType;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.utils.JsonNodes;
import com.networknt.schema.walk.JsonSchemaWalkListener;
import com.networknt.schema.walk.WalkEvent;
import com.networknt.schema.walk.WalkFlow;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EncryptDecryptJsonSchemaWalkListener implements JsonSchemaWalkListener {
	
	private OperationModel operationModel;
	private EncryptionOperations operation;
	private ObjectMapper objectMapper;
	// This is a basic functionality, it has to be improved. For instance,
	// initVector should be random. Review AES best practices to improve this class.
	static final String KEY = "Bar12345Bar12345"; // 128 bit key
	static final String INIT_VECTOR = "RandomInitVector"; // 16 bytes IV

	public EncryptDecryptJsonSchemaWalkListener(OperationModel operationModel, EncryptionOperations operation, ObjectMapper objectMapper) {
		this.operationModel = operationModel;
		this.operation = operation;
		this.objectMapper = objectMapper;
	}
	
	@Override
    public WalkFlow onWalkStart(WalkEvent walkEvent) {              
        switch (operationModel.getOperationType()) {
        case QUERY:
        case UPDATE:
		case INSERT: {
            	encriptOperation(operation, walkEvent);                	
			break;
		}
		default:
			throw new IllegalArgumentException("Unexpected value: " + operationModel.getOperationType());
		}
        
        return WalkFlow.CONTINUE;
    }			

    @Override
    public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> validationMessages) {
    }
    
    private void encriptOperation(EncryptionOperations operation, WalkEvent walkEvent) {
		
		JsonNodePath instanceLocation = walkEvent.getInstanceLocation();
		String nameOfField = instanceLocation.getName(instanceLocation.getNameCount()-1);                	
		JsonNode parentNode = JsonNodes.get(walkEvent.getRootNode(), instanceLocation.getParent());
		if (parentNode.isObject()) {
			JsonType schemaType = walkEvent.getSchema().getTypeValidator().getSchemaType();
			processEncryptDecryptProperty(parentNode, nameOfField, operation, schemaType);
		}
	}
    
    private void processEncryptDecryptProperty(JsonNode parent, String elementKey,
			EncryptionOperations operation, JsonType type) {
		
		final String dataToProcess;
		JsonNode data = parent.get(elementKey);
		if (data.isValueNode()) {
			dataToProcess = data.asText();
		} else {
			dataToProcess = data.toString();
		}
		String dataProcessed = null;
		
		try {
			switch (operation) {
			case ENCRYPT:
				dataProcessed = BasicEncryption.encrypt(KEY, INIT_VECTOR, dataToProcess);
				((ObjectNode) parent).put(elementKey, dataProcessed);
				break;
			case DECRYPT:
				dataProcessed = BasicEncryption.decrypt(KEY, INIT_VECTOR, dataToProcess);
				if ((type.equals(JsonType.OBJECT) || type.equals(JsonType.ARRAY))
						&& !dataProcessed.equalsIgnoreCase("")) {
					JsonNode obj = objectMapper.readTree(dataProcessed);
					((ObjectNode) parent).set(elementKey, obj);
				} else {
					((ObjectNode) parent).put(elementKey, dataProcessed);
				}
				break;

			default:
				throw new IllegalArgumentException("Operation not soported");
			}

		} catch (final Exception e) {
			log.error("Error in encrypting data: " + e.getMessage());
			throw new GenericRuntimeOPException(e);
		}
	}

}
