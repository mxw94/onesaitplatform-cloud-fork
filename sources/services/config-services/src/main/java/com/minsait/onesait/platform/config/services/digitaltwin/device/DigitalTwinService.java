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
package com.minsait.onesait.platform.config.services.digitaltwin.device;

import java.util.List;
import java.util.Optional;

import org.springframework.ui.Model;

import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.digitaltwin.device.dto.DigitalTwinDTO;

import jakarta.servlet.http.HttpServletRequest;

public interface DigitalTwinService {

	List<String> getAllIdentifications();

	List<DigitalTwin> getAll();

	List<DigitalTwin> getAllByUserId(String userId);

	List<DigitalTwin> getAllByUserIdAndIdentification(String userId, String identification);

	List<String> getAllDigitalTwinTemplateNames(String user);

	public String generateToken();

	public String getLogicFromTemplate(String template);

	public void createDigitalTwin(DigitalTwin digitalTwin, HttpServletRequest httpServletRequest);

	void getDigitalTwinToUpdate(Model model, String id);

	DigitalTwin getDigitalTwinById(String id);

	void updateDigitalTwin(DigitalTwin digitalTwin, HttpServletRequest httpServletRequest);

	void deleteDigitalTwin(DigitalTwin digitalTwin);

	List<String> getDigitalTwinByTemplateId(String templateId);

	List<DigitalTwin> getAllDigitalTwinByTemplateId(String templateId);

	List<String> getDigitalTwinIdsByUser(String user);

	List<String> getDigitalTwinIdsByUserAndTemplateId(String userId, String templateId);

	DigitalTwin getDigitalTwinbyName(String name);

	DigitalTwin getDigitalTwinbyName(String apiKey, String name);

	Integer getNumOfByTemplateId(String template);

	boolean hasUserEditAccess(String id, String userId);

	boolean hasUserAccess(String id, String userId);

	DigitalTwin save(DigitalTwin digitalTwin);

	List<DigitalTwin> getAllDigitalTwinByUserAndTemplateId(String userId, String templateId);

	List<DigitalTwin> getAllDigitalTwinByUserAndTemplateIdentificatoin(String userId, String templateIdentification);

	Optional<DigitalTwin> getByUserIdAndId(String userId, String id);

	void createDigitalTwin(DigitalTwin digitalTwin);

	void updateDigitalTwin(DigitalTwin digitalTwin);

	void deleteDigitalTwinById(String userId, String id);
	
	public List<DigitalTwinDTO> getAllByUserIdPageable(User user, String identification, String filter,
			String columName, String order, Integer page, Integer limit);
	
	public int countAllByUserId(String userId, String filter);
}
