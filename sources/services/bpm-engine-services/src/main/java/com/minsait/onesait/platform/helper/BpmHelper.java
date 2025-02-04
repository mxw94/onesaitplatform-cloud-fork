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
package com.minsait.onesait.platform.helper;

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
import com.minsait.onesait.platform.dto.BpmEventMessageDto;
import com.minsait.onesait.platform.dto.BpmProcessInstanceDto;
import com.minsait.onesait.platform.service.BpmService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BpmHelper {

	private static final String BPMN_DEFINITIONS = "bpmn2:definitions";
	private static final String BPMN_DEFINITIONS_MODELER = "bpmn:definitions";
	private static final String BPMN_MESSAGEEVENTDEFINITION = "bpmn2:messageEventDefinition";
	private static final String BPMN_STARTEVENT = "bpmn2:startEvent";
	private static final String BPMN_MESSAGE = "bpmn2:message";
	private static final String BPMN_MESSAGE_MODELER = "bpmn:message";
	private static final String BPMN_NAME = "name";
	private static final String BPMN_ID = "id";

	@Autowired
	private BpmService bpmService;

	private ObjectMapper jsonMapper = new ObjectMapper();

	public List<BpmProcessInstanceDto> getProcessInstance(String token) {

		Object values = bpmService.getAllProcessDef(token);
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

	public List<BpmEventMessageDto> getEventMessages(String processInstance, String token) {
		List<BpmEventMessageDto> messagesList = new ArrayList<>();
		String xmlString = bpmService.getProcessDefXmlById(processInstance, token);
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
		} else if (xml.has(BPMN_DEFINITIONS_MODELER)) {
			if (xml.getJSONObject(BPMN_DEFINITIONS_MODELER).has(BPMN_MESSAGE_MODELER)) {
				Object messages = xml.getJSONObject(BPMN_DEFINITIONS_MODELER).get(BPMN_MESSAGE_MODELER);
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
	
	public List<BpmEventMessageDto> getStartEvents(String processInstance, String token) {
	    List<BpmEventMessageDto> startEventsList = new ArrayList<>();
	    String xmlString = bpmService.getProcessDefXmlById(processInstance, token);
	    final JSONObject xml = XML.toJSONObject(xmlString);

	    if (xml.has(BPMN_DEFINITIONS)) {
	        JSONObject definitions = xml.getJSONObject(BPMN_DEFINITIONS);
	        if (definitions.has("bpmn2:process")) {
	            JSONObject process = definitions.getJSONObject("bpmn2:process");
	            if (process.has(BPMN_STARTEVENT)) {
	                Object startEvents = process.get(BPMN_STARTEVENT);
	                if (startEvents instanceof JSONArray) {
	                    JSONArray startEventsArray = (JSONArray) startEvents;
	                    startEventsArray.forEach(se -> {
	                        JSONObject startEvent = (JSONObject) se;
	                        String id = startEvent.getString(BPMN_ID);
	                        if (startEvent.has(BPMN_MESSAGEEVENTDEFINITION)) {
	                            String messageRef = startEvent.getJSONObject(BPMN_MESSAGEEVENTDEFINITION).getString("messageRef");
	                            String messageName = getMessageNameById(definitions, messageRef);
	                            startEventsList.add(new BpmEventMessageDto(id, messageName));
	                        } else {
	                            startEventsList.add(new BpmEventMessageDto(id, null));
	                        }
	                    });
	                } else if (startEvents instanceof JSONObject) {
	                    JSONObject startEvent = (JSONObject) startEvents;
	                    String id = startEvent.getString(BPMN_ID);
	                    if (startEvent.has(BPMN_MESSAGEEVENTDEFINITION)) {
	                        String messageRef = startEvent.getJSONObject(BPMN_MESSAGEEVENTDEFINITION).getString("messageRef");
	                        String messageName = getMessageNameById(definitions, messageRef);
	                        startEventsList.add(new BpmEventMessageDto(id, messageName));
	                    } else {
	                        startEventsList.add(new BpmEventMessageDto(id, null));
	                    }
	                }
	            }
	        }
	    }
	    return startEventsList;
	}

	private String getMessageNameById(JSONObject definitions, String messageId) {
	    if (definitions.has(BPMN_MESSAGE)) {
	        Object messages = definitions.get(BPMN_MESSAGE);
	        if (messages instanceof JSONArray) {
	            JSONArray messagesArray = (JSONArray) messages;
	            for (int i = 0; i < messagesArray.length(); i++) {
	                JSONObject message = messagesArray.getJSONObject(i);
	                if (message.getString(BPMN_ID).equals(messageId)) {
	                    return message.getString(BPMN_NAME);
	                }
	            }
	        } else if (messages instanceof JSONObject) {
	            JSONObject message = (JSONObject) messages;
	            if (message.getString(BPMN_ID).equals(messageId)) {
	                return message.getString(BPMN_NAME);
	            }
	        }
	    }
	    return null;
	}

}
