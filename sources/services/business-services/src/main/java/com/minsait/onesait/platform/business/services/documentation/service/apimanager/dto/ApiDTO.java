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
package com.minsait.onesait.platform.business.services.documentation.service.apimanager.dto;

import java.util.List;

import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;

import lombok.Data;

@Data
public class ApiDTO {

	private int count;
	private int newAPIs;
	private int inDevelop;
	private int created;
	private int published;
	private int deprecated;
	private List<IdentificatorCountDTO> newApiIdentification;
	private List<ApiDataDTO> apiDataDTO;
//
//	o   En desarrollo
//
//	o   Creadas
//
//	o   Publicadas
//
//	o   Deprecadas
//
//	o   Tabla con número de APIs por usuario
	
//	private int count;
//	private List<String> newOntologyIdentification;
//	private List<String> activeOntology;
//	private List<String> inactiveOntology;
//	private List<String> publicOntology;
//	private List<String> privateOntology;
//	private List<identificatorCountDTO> userDatabases;
//	private List<identificatorCountDTO> userEntities;
//	
	
}