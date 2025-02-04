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
package com.minsait.onesait.platform.flowengine.api.rest.service.impl.bpm;

import java.util.ArrayList;
import java.util.List;

import org.camunda.community.rest.client.invoker.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.config.model.FlowDomain;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.UserToken;
import com.minsait.onesait.platform.config.services.flowdomain.FlowDomainService;
import com.minsait.onesait.platform.config.services.usertoken.UserTokenService;
import com.minsait.onesait.platform.dto.BpmEventMessageDto;
import com.minsait.onesait.platform.dto.BpmProcessInstanceDto;
import com.minsait.onesait.platform.flowengine.api.rest.pojo.BPMInvocationResponse;
import com.minsait.onesait.platform.flowengine.api.rest.pojo.BPMStartRequest;
import com.minsait.onesait.platform.flowengine.api.rest.pojo.DecodedAuthentication;
import com.minsait.onesait.platform.flowengine.api.rest.service.FlowEngineValidationNodeService;
import com.minsait.onesait.platform.flowengine.exception.NodeRedAdminServiceException;
import com.minsait.onesait.platform.flowengine.exception.ResourceNotFoundException;
import com.minsait.onesait.platform.helper.BpmHelper;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.config.model.MasterUser;
import com.minsait.onesait.platform.multitenant.config.repository.MasterUserRepository;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.Module;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.ServiceUrl;
import com.minsait.onesait.platform.service.BpmNotificationManager;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class FlowEngineBPMService {

	private static final String TOKEN_NOT_FOUND = "Requested token does not found";

	@Autowired
	private FlowEngineValidationNodeService flowEngineValidationNodeService;
	@Autowired
	private IntegrationResourcesService resourcesService;
	@Autowired
	private BpmHelper bpmHelper;
	@Autowired
	private BpmNotificationManager bpmNotificationManager;
	@Autowired
	private UserTokenService userTokenService;
	@Autowired
	private FlowDomainService domainService;
	@Autowired
	private MasterUserRepository masterUserRepository;
	
	ObjectMapper mapper = new ObjectMapper();

	public List<BpmProcessInstanceDto> getBPMProcessesByUser(String authentication) {
		final DecodedAuthentication decodedAuth = flowEngineValidationNodeService.decodeAuth(authentication);
		final User sofia2User = flowEngineValidationNodeService.validateUser(decodedAuth.getUserId());
		UserToken token = userTokenService.getToken(sofia2User);
		if (token == null) {
			throw new ResourceNotFoundException(TOKEN_NOT_FOUND);
		}
		try {
			return bpmHelper.getProcessInstance(token.getToken());
		} catch (Exception e) {
			log.error("Error while retrieving BPM processes for user {}. Cause:{}, Message:{}",sofia2User.getUserId(), e.getCause(), e.getMessage());
			return new ArrayList<BpmProcessInstanceDto>();
		}
		
	}

	public List<BpmEventMessageDto> getBPMProcessInputsByUser(String bpmProcessName, String authentication) {
		final DecodedAuthentication decodedAuth = flowEngineValidationNodeService.decodeAuth(authentication);
		final User sofia2User = flowEngineValidationNodeService.validateUser(decodedAuth.getUserId());
		UserToken token = userTokenService.getToken(sofia2User);
		if (token == null) {
			throw new ResourceNotFoundException(TOKEN_NOT_FOUND);
		}
		List<BpmEventMessageDto> bpmProcessInputsResult = bpmHelper.getStartEvents(bpmProcessName, token.getToken());
		return bpmProcessInputsResult;
	}

	public ResponseEntity<String> startBPM(BPMStartRequest startBPMRequest) throws JsonProcessingException {
		ResponseEntity<String> result = null;
		
		BPMInvocationResponse invocationResponse = new BPMInvocationResponse();
		invocationResponse.setBpmProcessId(startBPMRequest.getBpmProcessId());
		invocationResponse.setBpmProcessInputName(startBPMRequest.getBpmProcessInputName());
		
		MultitenancyContextHolder.setVerticalSchema(startBPMRequest.getVerticalSchema());
		final FlowDomain domain = domainService.getFlowDomainByIdentification(startBPMRequest.getDomainName());
		if (domain == null || domain.getUser() == null) {
			log.error("Domain {} does not exist.", startBPMRequest.getDomainName());
			throw new NodeRedAdminServiceException("Domain " + startBPMRequest.getDomainName() + " does not exist.");
		}
		final User platformUser = domain.getUser();
		final MasterUser user = masterUserRepository.findByUserId(platformUser.getUserId());
		MultitenancyContextHolder.setTenantName(user.getTenant().getName());

		String bpmServer = resourcesService.getUrl(Module.BPM_ENGINE, ServiceUrl.BASE);
		try {
			if (startBPMRequest.getBpmProcessInputName() == null
					|| startBPMRequest.getBpmProcessInputName().isEmpty()) {
				bpmNotificationManager.notifyBpmBlankEvent(startBPMRequest.getBpmProcessId(), platformUser, bpmServer);
				
				invocationResponse.setError(false);
				invocationResponse.setMessage("BPM process succesfully started.");
				result = new ResponseEntity<String>(mapper.writeValueAsString(invocationResponse),HttpStatus.OK);
			} else {
				bpmNotificationManager.notifyBpmWithMessage(startBPMRequest.getBpmProcessInputName(),
						startBPMRequest.getData(), platformUser, bpmServer);
				invocationResponse.setError(false);
				invocationResponse.setMessage("BPM process succesfully started.");
				result = new ResponseEntity<String>(mapper.writeValueAsString(invocationResponse),HttpStatus.OK);
			}
		} catch (ApiException | JsonProcessingException e) {
			invocationResponse.setError(true);
			invocationResponse.setMessage("Error starting BPM Process.");
			result = new ResponseEntity<String>(mapper.writeValueAsString(invocationResponse), HttpStatus.NOT_FOUND);
			e.printStackTrace();
		} 
		return result;
	}
}
