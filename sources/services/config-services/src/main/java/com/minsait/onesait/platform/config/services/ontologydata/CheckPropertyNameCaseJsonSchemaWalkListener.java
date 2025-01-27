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

import java.util.Set;

import com.networknt.schema.JsonNodePath;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.walk.JsonSchemaWalkListener;
import com.networknt.schema.walk.WalkEvent;
import com.networknt.schema.walk.WalkFlow;

public class CheckPropertyNameCaseJsonSchemaWalkListener implements JsonSchemaWalkListener{
	@Override
	public WalkFlow onWalkStart(WalkEvent walkEvent) {
		JsonNodePath instanceLocation = walkEvent.getInstanceLocation();
		SchemaLocation schemaLocation = walkEvent.getSchema().getSchemaLocation();
		String nameOfField = instanceLocation.getName(instanceLocation.getNameCount()-1);
		if (!nameOfField.equalsIgnoreCase(nameOfField) && Character.isUpperCase(nameOfField.charAt(0))) {
			throw new OntologyDataJsonProblemException("Properties can not start with Upper case : " + schemaLocation);
		} else {
			return WalkFlow.CONTINUE;
		}
	}

	@Override
	public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> validationMessages) {
	}
}
