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
package com.minsait.onesait.platform.business.services.documentation.service.ontology.dto;

import java.util.Date;
import java.util.List;

import com.minsait.onesait.platform.business.services.documentation.service.dto.AuthorizationDTO;

import lombok.Data;

@Data
public class Entities {

	private String identification;
	private String description;
	private Date createAt;
	private Date updatedAt;
	public String supportDatabase;
	private String owner;
	private boolean active;
	private boolean isPublic;
	private int registryCount;
	private List<String> newRegistry;
	private List<String> newConsult;
	private List<AuthorizationDTO> userAuthorization;
	private List<String> applicationAuthorization;
	private List<String> dependentsApi;
	private List<String> dependentsDashboards;
	private List<String> dependentsFlows;
	private List<String> dependentsDataflows;
	private List<String> dependentsNotebooks;
	
}