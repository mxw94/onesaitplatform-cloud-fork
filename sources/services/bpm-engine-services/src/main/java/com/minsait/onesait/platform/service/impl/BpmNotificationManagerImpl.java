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
package com.minsait.onesait.platform.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.camunda.community.rest.client.api.MessageApi;
import org.camunda.community.rest.client.api.ProcessDefinitionApi;
import org.camunda.community.rest.client.dto.CorrelationMessageDto;
import org.camunda.community.rest.client.dto.StartProcessInstanceDto;
import org.camunda.community.rest.client.dto.VariableValueDto;
import org.camunda.community.rest.client.invoker.ApiClient;
import org.camunda.community.rest.client.invoker.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.usertoken.UserTokenService;
import com.minsait.onesait.platform.helper.Utf8CamundaApiClient;
import com.minsait.onesait.platform.service.BpmNotificationManager;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BpmNotificationManagerImpl implements BpmNotificationManager {

	private static final String X_OP_APIKEY = "X-OP-APIKey";
	private static final String PLATFORM_ENTITY = "platformEntity";
	private static final String OPERATION = "operation";

	@Autowired
	private UserTokenService userTokenService;

	@Autowired
	private Utf8CamundaApiClient apiClient;

	@Autowired
	private ObjectMapper mapper;

	@Override
	public void notifyBpmWithMessage(String messageName, JsonNode instance, User user, String bpmServer,
			String operationType) throws ApiException, JsonProcessingException {
		sendNotificationMessage(messageName, mapper.writeValueAsString(instance), user, bpmServer, operationType);
	}

	@Override
	public void notifyBpmWithMessage(String messageName, String data, User user, String bpmServer)
			throws ApiException, JsonProcessingException {
		sendNotificationMessage(messageName, data, user, bpmServer, null);
	}

	@Override
	public void notifyBpmBlankEvent(String processId, User user, String bpmServer) throws ApiException {
		sendBlankNotification(processId, user, bpmServer);
	}

	private void sendBlankNotification(String processId, User user, String bpmServer) throws ApiException {
		final ApiClient client = createApiClient(user, bpmServer);
		final ProcessDefinitionApi processApi = new ProcessDefinitionApi(client);
		final StartProcessInstanceDto startProcessDto = new StartProcessInstanceDto();
		processApi.startProcessInstance(processId, startProcessDto, new HashMap<String, String>());
	}

	private void sendNotificationMessage(String messageName, String data, User user, String bpmServer,
			String operationType) throws ApiException, JsonProcessingException {
		final ApiClient client = createApiClient(user, bpmServer);
		final MessageApi messageApi = new MessageApi(client);
		final CorrelationMessageDto correlationMsgDto = createCorrelationMessage(messageName, data, operationType);
		messageApi.deliverMessage(correlationMsgDto);
	}

	private ApiClient createApiClient(User user, String bpmServer) {
		apiClient.setBasePath(bpmServer + "/engine-rest");
		log.info("BPMSERVER: {}", bpmServer + "/engine-rest");
		apiClient.addDefaultHeader(X_OP_APIKEY, userTokenService.getToken(user).getToken());
		return apiClient;
	}

	private CorrelationMessageDto createCorrelationMessage(String messageName, String data, String operationType) {
		final CorrelationMessageDto correlationMsgDto = new CorrelationMessageDto();
		correlationMsgDto.messageName(messageName);

		final Map<String, VariableValueDto> colVariables = new HashMap<>();
		final VariableValueDto variableValue = new VariableValueDto();
		variableValue.setValue(data);
		colVariables.put(PLATFORM_ENTITY, variableValue);
		if (operationType != null) {
			final VariableValueDto operation = new VariableValueDto();
			operation.setValue(operationType);
			colVariables.put(OPERATION, operation);
		}
		correlationMsgDto.setProcessVariables(colVariables);
		return correlationMsgDto;
	}
}
