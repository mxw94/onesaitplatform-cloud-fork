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
package com.minsait.onesait.platform.config.services.digitaltwin.type;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.ui.Model;

import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.User;

public interface DigitalTwinTemplateService {

	void createDigitalTwinType(DigitalTwinTemplate digitalTwinType, HttpServletRequest httpServletRequest, String idOld);

	List<DigitalTwinTemplate> getAll();

	List<String> getAllIdentifications();

	DigitalTwinTemplate getDigitalTwinTypeById(String id);
	
	DigitalTwinTemplate getDigitalTwinTypeByIdentification(String id);

	List<PropertyDigitalTwinTemplateDTO> getPropertiesByDigitalId(String id);

	List<ActionsDigitalTwinTemplateDTO> getActionsByDigitalId(String typeId);

	List<EventsDigitalTwinTemplateDTO> getEventsByDigitalId(String typeId);

	String getLogicByDigitalId(String typeId);

	void getDigitalTwinToUpdate(Model model, String id, String sessionUserId);

	void updateDigitalTwinType(DigitalTwinTemplate digitalTwinType, HttpServletRequest httpServletRequest);

	void deleteDigitalTwinType(DigitalTwinTemplate digitalTwinType);

	List<DigitalTwinTemplate> getDigitalTwinTypesByUserId(String sessionUserId);
	
	List<DigitalTwinTemplate> getDigitalTwinTypesByUserIdAndIdentification(String sessionUserId, String identification);

	void createOntologyForShadow(DigitalTwinTemplate type, HttpServletRequest httpServletRequest);
	
	void createOntologyForShadow(DigitalTwinTemplate type);

	boolean isIdValid(String identification);

	void populateCreateNewType(Model model, String sessionUserId);

	List<DigitalTwinTemplate> getDigitalTwinTypesByUserIdAndId(String sessionUserId, String identification);

	void createDigitalTwinType(DigitalTwinTemplate digitalTwinType);

	void updateDigitalTwinType(DigitalTwinTemplate digitalTwinType);

	void editDeleteDigitalTwinType(DigitalTwinTemplate digitalTwinType);

	List<DigitalTwinTemplate> getDigitalTwinTypesByUserIdAndIdentificationAndDescr(User sessionUserId, String identification,
			String description);



}
