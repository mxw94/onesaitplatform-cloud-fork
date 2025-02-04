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

import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.minsait.onesait.platform.config.services.ontology.dto.OntologyPropertiesIndexConfDTO;
import com.networknt.schema.JsonNodePath;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.walk.JsonSchemaWalkListener;
import com.networknt.schema.walk.WalkEvent;
import com.networknt.schema.walk.WalkFlow;

public class ListPropertiesJsonSchemaWalkListener implements JsonSchemaWalkListener{
	
	private List<OntologyPropertiesIndexConfDTO> properties;
	private List<String> indexList;

	public ListPropertiesJsonSchemaWalkListener(List<OntologyPropertiesIndexConfDTO> properties, List<String> indexList) {
		this.properties = properties;
		this.indexList = indexList;
	}
	
	@Override
	public WalkFlow onWalkStart(WalkEvent walkEvent) {
		String instanceLocation = walkEvent.getInstanceLocation().toString().substring(2);
		JsonNode schemaNode = walkEvent.getSchema().getSchemaNode();
		OntologyPropertiesIndexConfDTO property = new OntologyPropertiesIndexConfDTO();
		property.setProperty(instanceLocation);
		property.setState(false);
		property.setState(indexList.contains(instanceLocation));
		
		property.setType(getType(schemaNode));
		
		properties.add(property);
		return WalkFlow.CONTINUE;
	}

	@Override
	public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> validationMessages) {
	}
	
	private String getType(JsonNode schemaNode) {
		if (schemaNode.has("type")) {
			JsonNode jsonType = schemaNode.get("type");
			String type = null;
			if (jsonType.isTextual()) {
				type = jsonType.asText();
				if (schemaNode.has("format")) {
					type = schemaNode.get("format").asText();
					if (type.equals("date-time")) {
						type = "timestamp";
					}
				}
				if (schemaNode.has("properties")) {
					JsonNode propertiesJson = schemaNode.get("properties");
					if (propertiesJson.has("media")) {
						type = "file";
					}
					if (propertiesJson.has("coordinates")) {
						type = "geometry";
					}
					if (propertiesJson.has("$date")) {
						type = "timestamp-mongo";
					}
				}
			} else if (jsonType.isArray()){
				type = jsonType.toString();
			}
			return type;
		} else {
			return null;
		}
	}
}
