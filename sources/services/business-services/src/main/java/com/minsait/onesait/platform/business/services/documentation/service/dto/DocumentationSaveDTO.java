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
package com.minsait.onesait.platform.business.services.documentation.service.dto;

import java.util.List;

import lombok.Data;

@Data
public class DocumentationSaveDTO {

	private String documentationData;
	private List<DocumentationSelectionDTO> TotalTree;
	private String projectId;
	private String entityId;
	private String projectIdentification;
	private String identification;
    private Boolean isApplicationChecked;
    private String title;
    private String updatedAt;
    private String createdAt;
    private String dateDocument;
    private String shortDescription;
    private String subtitle;
    private String introduction;
	public List<DocumentationSelectionDTO> dataSelectedTotalTree;
		
		
	
}