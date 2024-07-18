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
package com.minsait.onesait.platform.controlpanel.helper.bpm;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.rest.management.bpm.BpmService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BpmHelper {

	private static final String BPMN_DEFINITIONS = "bpmn2:definitions";
	private static final String BPMN_MESSAGE = "bpmn2:message";
	private static final String BPMN_NAME = "name";
	private static final String BPMN_ID = "id";

	@Autowired
	private BpmService bpmService;
	@Autowired
	private AppWebUtils utils;
	@Autowired
	private UserService userService;

	private ObjectMapper jsonMapper = new ObjectMapper();

	public List<BpmProcessInstanceDto> getProcessInstance() {

		Object values = bpmService.getAllProcessDef(userService.getUserToken(getUser()).get(0).getToken());
		if (values != null) {
			try {
				return jsonMapper.readValue(jsonMapper.writeValueAsString(values),
						new TypeReference<List<BpmProcessInstanceDto>>() {
						});
			} catch (JsonProcessingException e) {
				log.error("Error mapping BPM process instances for user. {}", e);
			}
		}
		return new ArrayList<BpmProcessInstanceDto>();
	}

	public List<BpmEventMessageDto> getEventMessages(String processInstance) {
		List<BpmEventMessageDto> messagesList = new ArrayList<>();
		String xmlString = bpmService.getProcessDefXmlById(processInstance,
				userService.getUserToken(getUser()).get(0).getToken());
		final JSONObject xml = XML.toJSONObject(xmlString);
		if (xml.has(BPMN_DEFINITIONS)) {
			if (xml.getJSONObject(BPMN_DEFINITIONS).has(BPMN_MESSAGE)) {
				Object messages = xml.getJSONObject(BPMN_DEFINITIONS).get(BPMN_MESSAGE);
				if (messages instanceof JSONArray) {
					JSONArray messagesArray = (JSONArray) messages;
					messagesArray.forEach(m -> {
						messagesList.add(new BpmEventMessageDto(((JSONObject) m).getString(BPMN_ID),
								((JSONObject) m).getString(BPMN_NAME)));
					});
				} else if (messages instanceof JSONObject) {
					messagesList.add(new BpmEventMessageDto(((JSONObject) messages).getString(BPMN_ID),
							((JSONObject) messages).getString(BPMN_NAME)));
				}
			}
		}
		return messagesList;
	}

	private User getUser() {
		return userService.getUser(utils.getUserId());
	}

}
