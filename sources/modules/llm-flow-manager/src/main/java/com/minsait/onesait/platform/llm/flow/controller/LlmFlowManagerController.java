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
package com.minsait.onesait.platform.llm.flow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.minsait.onesait.platform.commons.flowise.FlowiseInstanceDTO;
import com.minsait.onesait.platform.llm.flow.service.LlmFlowManagerAdminService;

@RestController
@RequestMapping(value = "/admin")
public class LlmFlowManagerController {
	
	@Autowired
	private LlmFlowManagerAdminService flowiseManagerService;

	@PostMapping(value = "/instance/stop/", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	public @ResponseBody String stopFlowiseInstance(@RequestBody FlowiseInstanceDTO instance) {
		return flowiseManagerService.stopFlowiseInstance(instance);
	}
	
	@PostMapping(value = "/instance/start/", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	public @ResponseBody String startFlowiseInstance(@RequestBody FlowiseInstanceDTO instance) {
		return flowiseManagerService.startFlowiseInstance(instance);
	}
	
	@PostMapping(value = "/instance/create/", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	public @ResponseBody String createFlowiseInstance(@RequestBody FlowiseInstanceDTO instance) {
		return flowiseManagerService.createFlowiseInstance(instance);
	}
	
	@DeleteMapping(value = "/instance/delete/", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	public @ResponseBody String deleteFlowiseInstance(@RequestBody FlowiseInstanceDTO instance) {
		return flowiseManagerService.deleteFlowiseInstance(instance);
	}
	
	@GetMapping(value = "/instance/getAll/", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	public @ResponseBody List<FlowiseInstanceDTO> getAllFlowiseInstance() {
		return flowiseManagerService.getAllFlowiseInstances();
	}
}
