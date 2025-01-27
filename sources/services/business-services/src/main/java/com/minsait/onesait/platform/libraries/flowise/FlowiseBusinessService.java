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
package com.minsait.onesait.platform.libraries.flowise;

import java.util.List;

import com.minsait.onesait.platform.commons.flowise.FlowiseInstanceDTO;
import com.minsait.onesait.platform.config.model.User;

public interface FlowiseBusinessService {

	public void stopFlowiseInstnace(String instanceName);

	public void startFlowiseInstnace(String instanceName);

	public void createFlowiseInstnace(String instanceName, User user);

	public void deleteFlowiseInstnace(String instanceName);

	public List<FlowiseInstanceDTO> getAllFlowiseInstnaces();
}
