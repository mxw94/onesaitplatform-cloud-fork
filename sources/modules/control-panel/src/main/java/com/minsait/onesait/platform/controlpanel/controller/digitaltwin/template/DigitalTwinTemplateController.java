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
package com.minsait.onesait.platform.controlpanel.controller.digitaltwin.template;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.services.digitaltwin.device.DigitalTwinService;
import com.minsait.onesait.platform.config.services.digitaltwin.type.DigitalTwinTemplateService;
import com.minsait.onesait.platform.config.services.exceptions.DigitalTwinServiceException;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.persistence.interfaces.ManageDBRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/digitaltwintemplates")
@Slf4j
public class DigitalTwinTemplateController {

	@Autowired
	private AppWebUtils utils;

	@Autowired
	private UserService userService;

	@Autowired
	private DigitalTwinTemplateService digitalTwinTypeService;

	@Autowired
	private DigitalTwinService digitalTwinService;

	@Autowired
	private HttpSession httpSession;

	private static final String DIG_TWIN_TYPE_VAL_ERROR = "digitaltwintype.validation.error";
	private static final String REDIRECT_DIG_TWIN_TYPE_CREATE = "redirect:/digitaltwintemplates/create";
	private static final String DIG_TWIN_TYPE_CREATE = "digitaltwintemplates/create";
	private static final String REDIRECT_DIG_TWIN_TYPE_LIST = "redirect:/digitaltwintemplates/list";
	private static final String REDIRECT_DIG_TWIN_TYPE_UPDATE = "redirect:/digitaltwintemplates/update";
	private static final String DIG_TWIN_TYPE_LIST = "digitaltwintemplates/list";
	private static final String DIG_TWIN_TYPE_SHOW = "digitaltwintemplates/show";
	private static final String REDIRECT_PROJECT_SHOW = "redirect:/projects/update/";
	private static final String ERROR_403 = "error/403";
	private static final String APP_ID = "appId";
	private static final String APP_WIZARD_ID = "appWizardId";
	private static final String REDIRECT_PROJECT_WIZARD = "redirect:/projects/createwizard/";

	@Autowired
	@Qualifier("MongoManageDBRepository")
	private ManageDBRepository mongoManageRepo;

	@PostMapping("/getNamesForAutocomplete")
	public @ResponseBody List<String> getNamesForAutocomplete() {
		return this.digitalTwinTypeService.getAllIdentifications();
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/create")
	public String create(Model model) {
		digitalTwinTypeService.populateCreateNewType(model, utils.getUserId());

		final Object projectId = httpSession.getAttribute(APP_ID);
		if (projectId != null) {
			model.addAttribute(APP_ID, projectId.toString());
		}
		final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
		if (projectWizardId != null) {
			model.addAttribute(APP_WIZARD_ID, projectWizardId.toString());
		}
		return DIG_TWIN_TYPE_CREATE;
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/update/{id}", produces = "text/html")
	public String update(Model model, @PathVariable("id") String id) {
		DigitalTwinTemplate type = digitalTwinTypeService.getDigitalTwinTypeById(id);

		if (type.isPublic() || digitalTwinService.hasUserEditAccess(id, utils.getUserId())) {

			digitalTwinTypeService.getDigitalTwinToUpdate(model, id, utils.getUserId());
			return DIG_TWIN_TYPE_CREATE;
			
		}
			return ERROR_403;
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@PostMapping(value = "/create")
	@Transactional
	public String createDigitalTwinType(Model model, @Valid DigitalTwinTemplate digitalTwinType,
			BindingResult bindingResult, RedirectAttributes redirect, HttpServletRequest httpServletRequest) {
		if (bindingResult.hasErrors()) {
			log.debug("Some digital twin type properties missing");
			utils.addRedirectMessage(DIG_TWIN_TYPE_VAL_ERROR, redirect);
			return REDIRECT_DIG_TWIN_TYPE_CREATE;
		}

		if (!digitalTwinTypeService.isIdValid(digitalTwinType.getIdentification())) {
			log.debug("The digital twin type name is not valid");
			utils.addRedirectMessage(DIG_TWIN_TYPE_VAL_ERROR, redirect);
			return REDIRECT_DIG_TWIN_TYPE_CREATE;
		}
		
		if(digitalTwinType.getDescription().equals("") || digitalTwinType.getDescription().equals(null) || digitalTwinType.getDescription().length() < 5) {
			log.debug("The digital twin type description is not valid");
			utils.addRedirectMessage(DIG_TWIN_TYPE_VAL_ERROR, redirect);
			return REDIRECT_DIG_TWIN_TYPE_CREATE;
		}
		try {
			User user = userService.getUser(utils.getUserId());
			digitalTwinType.setUser(user);
			log.info("DigitalTwin is going to be created.");
			digitalTwinTypeService.createDigitalTwinType(digitalTwinType, httpServletRequest, null);

			// Create ontology for shadow

			digitalTwinTypeService.createOntologyForShadow(digitalTwinType, httpServletRequest);

			// Create collections on mongo for actions

			List<String> tables = mongoManageRepo.getListOfTables();
			tables.replaceAll(String::toUpperCase);

			if (!tables.contains(("TwinActions" + digitalTwinType.getIdentification().substring(0, 1).toUpperCase()
					+ digitalTwinType.getIdentification().substring(1)).toUpperCase())) {
				mongoManageRepo.createTable4Ontology(
						"TwinActions" + digitalTwinType.getIdentification().substring(0, 1).toUpperCase()
								+ digitalTwinType.getIdentification().substring(1),
						"{}", null);
			}
			final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
			if (projectWizardId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.DIGITALTWINTEMPLATE.toString());
				httpSession.setAttribute("resourceIdentificationAdded", digitalTwinType.getIdentification());
				httpSession.setAttribute("resourceAppWizardId", projectWizardId.toString());
				httpSession.removeAttribute(APP_WIZARD_ID);
				return REDIRECT_PROJECT_WIZARD;
			}
			
			final Object projectId = httpSession.getAttribute(APP_ID);
			if (projectId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.DIGITALTWINTEMPLATE.toString());
				httpSession.setAttribute("resourceIdentificationAdded", digitalTwinType.getIdentification());
				httpSession.removeAttribute(APP_ID);
				return REDIRECT_PROJECT_SHOW + projectId.toString();
			}
		} catch (DigitalTwinServiceException e) {
			log.error("Cannot create digital twin type because of: {}", e);

			final Object projectId = httpSession.getAttribute(APP_ID);
			if (projectId != null) {
				httpSession.removeAttribute(APP_ID);
				return REDIRECT_PROJECT_SHOW + projectId.toString();
			}

			utils.addRedirectException(e, redirect);
			return REDIRECT_DIG_TWIN_TYPE_CREATE;
		}
		return REDIRECT_DIG_TWIN_TYPE_LIST;
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/list")
	public String list(Model model, HttpServletRequest request,
			@RequestParam(required = false, name = "identification") String identification, 
			@RequestParam(required = false, name = "description") String description) {
		// CLEANING APP_ID FROM SESSION
		httpSession.removeAttribute(APP_ID);

		// Scaping "" string values for parameters
		if (identification != null && identification.equals("")) {
			identification = null;
		}
		
		if (description != null && description.equals("")) {
			description = null;
		}

		List<DigitalTwinTemplate> digitaltwinstypes = new ArrayList<>();
		
		if (identification == null && description == null) {
			digitaltwinstypes = digitalTwinTypeService.getDigitalTwinTypesByUserId(utils.getUserId());
		} else {
			digitaltwinstypes = digitalTwinTypeService.getDigitalTwinTypesByUserIdAndIdentificationAndDescr(userService.getUser(utils.getUserId()),
					identification, description);
		}
		model.addAttribute("digitalTwinTypes", digitaltwinstypes);
		return DIG_TWIN_TYPE_LIST;
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/show/{id}", produces = "text/html")
	public String show(Model model, @PathVariable("id") String id, RedirectAttributes redirect) {
		DigitalTwinTemplate type = digitalTwinTypeService.getDigitalTwinTypeById(id);

		if (type != null) {
			log.info(String.valueOf(type.isPublic()));
			if (type.isPublic() || digitalTwinService.hasUserAccess(id, utils.getUserId())) {

				model.addAttribute("digitaltwintype", type);
				model.addAttribute("dproperties", digitalTwinTypeService.getPropertiesByDigitalId(id));
				model.addAttribute("actions", digitalTwinTypeService.getActionsByDigitalId(id));
				model.addAttribute("events", digitalTwinTypeService.getEventsByDigitalId(id));
				model.addAttribute("logic", digitalTwinTypeService.getLogicByDigitalId(id));
	
				return DIG_TWIN_TYPE_SHOW;
			}else {
				return ERROR_403;
			}
		} else {
			utils.addRedirectMessage("digitaltwintype.notfound.error", redirect);
			return REDIRECT_DIG_TWIN_TYPE_LIST;
		}
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@PutMapping(value = "/update/{id}", produces = "text/html")
	public String updateDigitalTwinType(Model model, @PathVariable("id") String id,
			@Valid DigitalTwinTemplate digitalTwinType, BindingResult bindingResult, RedirectAttributes redirect,
			HttpServletRequest httpServletRequest) {
		DigitalTwinTemplate type = digitalTwinTypeService.getDigitalTwinTypeById(id);
		if (bindingResult.hasErrors()) {
			log.debug("Some digital twin type properties missing");
			utils.addRedirectMessage(DIG_TWIN_TYPE_VAL_ERROR, redirect);
			return REDIRECT_DIG_TWIN_TYPE_UPDATE + id;
		}
		if (type != null) {
			if (type.isPublic() || digitalTwinService.hasUserAccess(id, utils.getUserId())) {
	
				try {
	//				User user = userService.getUser(utils.getUserId());
					digitalTwinType.setUser(type.getUser());
					this.digitalTwinTypeService.updateDigitalTwinType(digitalTwinType, httpServletRequest);
				} catch (DigitalTwinServiceException e) {
					log.debug("Cannot update Digital Twin Type");
					utils.addRedirectMessage("digitaltwintype.update.error", redirect);
					return REDIRECT_DIG_TWIN_TYPE_CREATE;
				}
					
				return REDIRECT_DIG_TWIN_TYPE_LIST;	
				
			}else {
				return ERROR_403;
			}
		} else {
			utils.addRedirectMessage("digitaltwintype.notfound.error", redirect);
			return REDIRECT_DIG_TWIN_TYPE_LIST;
		}
		
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@DeleteMapping("/{id}")
	public String delete(Model model, @PathVariable("id") String id, RedirectAttributes redirect) {

		DigitalTwinTemplate digitalTwinType = digitalTwinTypeService.getDigitalTwinTypeById(id);

		if (!utils.isAdministrator() && !digitalTwinType.getUser().getUserId().equals(utils.getUserId())) {
			return ERROR_403;
		}

		if (digitalTwinType != null) {
			try {
				this.digitalTwinTypeService.deleteDigitalTwinType(digitalTwinType);
			} catch (DigitalTwinServiceException e) {
				utils.addRedirectMessage("digitaltwintype.delete.error", redirect);
				return REDIRECT_DIG_TWIN_TYPE_LIST;
			} catch (final Exception e) {
				utils.addRedirectMessage(e.getMessage(), redirect);
				return REDIRECT_DIG_TWIN_TYPE_LIST;
			}
			return REDIRECT_DIG_TWIN_TYPE_LIST;
		} else {
			return REDIRECT_DIG_TWIN_TYPE_LIST;
		}
	}

	@GetMapping("/getNumOfDevices/{template}")
	public @ResponseBody Integer getNumOfDevices(@PathVariable("template") String template) {
		return this.digitalTwinService.getNumOfByTemplateId(template);
	}

}
