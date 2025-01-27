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
package com.minsait.onesait.platform.controlpanel.controller.bpmdiagram;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("bpm-editor")
@Slf4j
@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
public class BpmDiagramController {

	public static final String ROOT_NODE_REALMS = "realms";


	@GetMapping("list")
	public String list(Model model) {
		return "bpmeditor/list";
	}
	
	@GetMapping("create")
    public String create(Model model) {
        return "bpm/bpm-diagram/create";
    }
	
	@GetMapping("update/{id}")
    public String edit(@PathVariable("id") String id, Model model) {
        
    	model.addAttribute("bpmId", id);
        return "bpm/bpm-diagram/show";
    }
	
	@GetMapping("show/{id}")
    public String show(@PathVariable("id") String id, Model model) {
        model.addAttribute("bpmId", id);
        return "bpm/bpm-diagram/show";
    }
	
	
}
