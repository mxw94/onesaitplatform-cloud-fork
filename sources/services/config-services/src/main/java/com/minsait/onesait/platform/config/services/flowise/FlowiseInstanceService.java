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
package com.minsait.onesait.platform.config.services.flowise;

import java.util.List;

import com.minsait.onesait.platform.config.model.FlowiseInstance;
import com.minsait.onesait.platform.config.model.User;

public interface FlowiseInstanceService {
	
	public List<FlowiseInstance> getFlowiseInstanceByUser(User user);

	public FlowiseInstance getFlowiseInstanceByIdentification(String identification);

	public void deleteFlowiseInstancesForUser(String domainIdentification, User user);

	public void deleteFlowiseInstance(String domainIdentification);

	public FlowiseInstance createFlowiseInstance(String identification, User user);

	public boolean flowiseInstanceExists(FlowiseInstance instance);

	public void updateFlowiseInstance(FlowiseInstance instance);

	public boolean flowiseInstanceIdentificationExists(String instanceIdentification);

	public FlowiseInstance getFlowiseInstanceById(String id);

	public boolean hasUserManageAccess(String id, String userId);

	public boolean hasUserViewAccess(String id, String userId);

}
