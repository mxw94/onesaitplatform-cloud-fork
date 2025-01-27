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
package com.minsait.onesait.platform.config.services.bpmdiagram;

import java.io.IOException;
import java.util.List;

import com.minsait.onesait.platform.config.model.BPMTenant;
import com.minsait.onesait.platform.config.model.BpmDiagram;
import com.minsait.onesait.platform.config.model.Form;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;

public interface BpmDiagramService {


	public BpmDiagram create(BpmDiagramCreateDTO bpmdiagram, String userId);

	public BpmDiagramDTO getBpmById(String id);
	
	public List<BpmDiagramDTO> getBpms(String userId);

	public void deleteBpm(String id, String userId);

	public BpmDiagram updateBpm(BpmDiagramCreateDTO bpmdiagram, String id, String userId);

	public List<BPMTenant> getTenantsForUser(String userId);
	
	public Boolean updateBpmProcessId( String diagramId, String processId, User user);
}
