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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minsait.onesait.platform.commons.flowise.FlowiseInstanceDTO;
import com.minsait.onesait.platform.config.model.FlowiseInstance;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.flowise.FlowiseInstanceService;
import com.minsait.onesait.platform.config.services.usertoken.UserTokenService;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;

@Service
public class FlowiseBusinessServiceImp implements FlowiseBusinessService{

	
	@Autowired
	private FlowiseInstanceService flowiseInstanceService;
	@Autowired
	private FlowiseInstanceEngineService flowiseEngineService;
	@Autowired
	private UserTokenService userTokenService;
	
	
	@Override
	public void stopFlowiseInstnace(String instanceName) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void startFlowiseInstnace(String instanceName) {
		// TODO Auto-generated method stub
		
	}

	@Override
	@Transactional
	public void createFlowiseInstnace(String instanceName, User user) {
		//create entry on ConfigDB as OPResource
		FlowiseInstance instance = flowiseInstanceService.createFlowiseInstance(instanceName, user);
		if (instance != null) {
			//then create instnace on Engine - Flowise Manager
			FlowiseInstanceDTO dto = flowiseInstanceDTOfromInstnace(instance);
			//add token and vertical
			dto.setCode(userTokenService.getToken(user).getToken());
			dto.setVertical(MultitenancyContextHolder.getVerticalSchema());
			flowiseEngineService.createFlowiseInstance(dto);
		}
	}

	@Override
	public void deleteFlowiseInstnace(String instanceName) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<FlowiseInstanceDTO> getAllFlowiseInstnaces() {
		// TODO Auto-generated method stub
		return null;
	}
	

	private FlowiseInstanceDTO flowiseInstanceDTOfromInstnace(FlowiseInstance instance) {
		FlowiseInstanceDTO dto = new FlowiseInstanceDTO();
		dto.setName(instance.getIdentification());
		dto.setPort(instance.getPort());
		dto.setStatus(instance.getState());
		dto.setUser(instance.getUser().getUserId());
		
		return dto;
	}
}
