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
package com.minsait.onesait.platform.business.services.documentation.service;

import java.util.List;
import com.minsait.onesait.platform.business.services.documentation.service.dto.ApplicationsDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSaveDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSearch;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSelectionDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.KeyValuesDTO;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.User;


public interface DocumentationService {

	public List<DocumentationSelectionDTO> getResources(String projectId, String userId);
	public List<Project> getAllProject();
	public String projectCount(List<Project> allProject);
	public List<ApplicationsDTO> getApplicationDto(List<Project> projects, User sessionUser, String appId);
	public KeyValuesDTO getResources(ProjectResourceAccess resource);
	List<DocumentationSelectionDTO> getSpecificResources(String projectId, String userId);
	public List<DocumentationSelectionDTO> getConceptItems(User sessionUser);
	public void createDocumentationOntology();
	public List<DocumentationSearch> findDocumentationbyId(String applicationId, User sessionUser);
	public DocumentationSaveDTO getInfoDocumentationById(String ontologyId, User user, String projectId);
	public DocumentationSaveDTO getInfoDocumentationByIdentification(String ontologyId, User user, String identification);
	public String compareTree(List<DocumentationSelectionDTO> dataSelectedTotalTree,
				List<DocumentationSelectionDTO> totalTree);
	public Boolean existIdentification(String identification, User user);
	public Boolean existId(String id, User user);
	public String getDocumentJsonById(User user, String id);
	public String getDocumentJsonByIdentification(User user, String identification);
	public String validateInsertDocumentation(DocumentationSaveDTO documentationSave);
	public String validateUpdateDocumentation(DocumentationSaveDTO documentationSave);
	public Boolean validateApplication(String projectId);
	public String processQueryDelete(String oid, String user);
	public String processQueryCreate(String Data, User sessionUser);
	String processQueryUpdate(String data, User sessionUser, String id);
	String getAllDocumentJson(User user);
}
