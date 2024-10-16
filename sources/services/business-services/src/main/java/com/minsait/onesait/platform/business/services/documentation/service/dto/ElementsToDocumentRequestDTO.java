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
package com.minsait.onesait.platform.business.services.documentation.service.dto;

import java.util.List;
import lombok.Data;

@Data
public class ElementsToDocumentRequestDTO {

	private List<String> apis;
	private List<String> dashboards;
	private List<String> digitalClients;
	private List<String> digitalTwins;
	private List<String> dataflows;
	private List<String> ontologyVirtualDatasources;
	private List<String> entities;
	private List<String> gadgetTemplates;
	private List<String> reports;
	private List<String> gadgetDatasources;
	private List<String> gadgets;
	private List<String> flows;
	private List<String> binaryFiles;
	private List<String> notebook;
	private List<String> bpms;
	private List<String> serverless;
	private List<String> webProject;
	private List<String> visoresGIS;
	private List<String> rules;
}