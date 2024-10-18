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
package com.minsait.onesait.platform.business.services.documentation.service.ontology;

import java.util.List;

import org.json.JSONObject;

import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSelectionDTO;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.dto.EntitiesComparation;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.dto.EntitiesInfo;
import com.minsait.onesait.platform.config.model.User;

public interface DocumentationEntityService {

	EntitiesInfo getEntityData(List<String> entitiesId, User sessionUser, List<DocumentationSelectionDTO> resources);
	
	EntitiesComparation getEntityComparation(JSONObject documentation1, JSONObject documentation2, User sessionUser,
			String projectId);
}
