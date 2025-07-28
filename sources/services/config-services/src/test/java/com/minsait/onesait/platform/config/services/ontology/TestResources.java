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
package com.minsait.onesait.platform.config.services.ontology;

public class TestResources {

	static final String oldJsonSchema = 
			"""
				{
				    "$schema": "http://json-schema.org/draft-04/schema#", 
				    "title": "TMS-Commands", 
				    "type": "object", 
				    "required": [ 
				        "Command" 
				    ], 
				    "properties": { 
				        "Command": { 
				            "type": "string", 
				            "$ref": "#/datos" 
				        } 
				    }, 
				    "datos": { 
				        "description": "Info EmptyBase", 
				        "type": "object", 
				        "required": [ 
				            "id" 
				        ], 
				        "properties": { 
				            "id": { 
				                "type": "string" 
				            } 
				        } 
				    },
				    "description": "Ontologia para comandos de TMS",
				    "additionalProperties": true
				}
			""";
	
	static final String mongoDate = 
			"""
				{
				    "$schema": "http://json-schema.org/draft-07/schema#",
				    "title": "testIndex1",
				    "type": "object",
				    "required": [
				        "testIndex1"
				    ],
				    "properties": {
				        "testIndex1": {
				            "type": "string",
				            "$ref": "#/datos"
				        }
				    },
				    "datos": {
				        "description": "Properties for DataModel testIndex1",
				        "type": "object",
				        "required": [
				            "timestamp1",
				            "text"
				        ],
				        "properties": {
				            "timestamp1": {
				                "type": "object",
				                "required": [
				                    "$date"
				                ],
				                "properties": {
				                    "$date": {
				                        "type": "string",
				                        "format": "date-time"
				                    }
				                }
				            },
				            "text": {
				                "type": "string"
				            }
				        }
				    },
				    "description": "this is a test",
				    "entitydclass": [],
				    "additionalProperties": true
				}
			""";
}

