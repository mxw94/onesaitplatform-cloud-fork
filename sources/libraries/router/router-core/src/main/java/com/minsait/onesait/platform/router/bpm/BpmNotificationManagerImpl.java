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
package com.minsait.onesait.platform.router.bpm;

import java.util.HashMap;
import java.util.Map;

import org.camunda.community.rest.client.api.MessageApi;
import org.camunda.community.rest.client.dto.CorrelationMessageDto;
import org.camunda.community.rest.client.dto.VariableValueDto;
import org.camunda.community.rest.client.invoker.ApiClient;
import org.camunda.community.rest.client.invoker.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.config.model.BpmNotification;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.usertoken.UserTokenService;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.Module;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.ServiceUrl;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BpmNotificationManagerImpl implements BpmNotificationManager {

	private static final String X_OP_APIKEY = "X-OP-APIKey";
	private static final String PLATFORM_ENTITY = "platformEntity";

	@Autowired
	private UserTokenService userTokenService;

	@Autowired
	ObjectMapper mapper;

	@Autowired
	private IntegrationResourcesService resourcesService;

	@Override
	public void notifyBpm(BpmNotification subscription, JsonNode instance, User user)
			throws ApiException, JsonProcessingException {

		final ApiClient client = new ApiClient();
		String bpmServer = resourcesService.getUrl(Module.BPM_ENGINE, ServiceUrl.BASE);
		client.setBasePath(bpmServer + "/engine-rest");
		log.info("BPMSERVER: {}", bpmServer + "/engine-rest");
		client.addDefaultHeader(X_OP_APIKEY, userTokenService.getToken(user).getToken());

		final MessageApi messageApi = new MessageApi(client);

		final CorrelationMessageDto correlationMsgDto = new CorrelationMessageDto();
		correlationMsgDto.messageName(subscription.getMessageName());

		final Map<String, VariableValueDto> colVariables = new HashMap<>();

		final VariableValueDto variableValue = new VariableValueDto();
		variableValue.setValue(mapper.writeValueAsString(instance));

		colVariables.put(PLATFORM_ENTITY, variableValue);

		correlationMsgDto.setProcessVariables(colVariables);

		messageApi.deliverMessage(correlationMsgDto);

	}

}
