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
package com.minsait.onesait.platform.controlpanel.controller.digitaltwin;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.config.services.digitaltwin.device.DigitalTwinService;
import com.minsait.onesait.platform.config.services.digitaltwin.device.dto.DigitalTwinDTO;
import com.minsait.onesait.platform.config.services.digitaltwin.device.dto.DigitalTwinTablePaginationDTO;
import com.minsait.onesait.platform.config.services.exceptions.DigitalTwinServiceException;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.helper.digitaltwin.DigitalTwinHelper;
import com.minsait.onesait.platform.controlpanel.services.resourcesinuse.ResourcesInUseService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
@RequestMapping("/digitaltwins")
public class DigitalTwinController {

	@Autowired
	private AppWebUtils utils;

	@Autowired
	private UserService userService;

	@Autowired
	private DigitalTwinService digitalTwinService;

	@Autowired
	private DigitalTwinHelper digitalTwinHelper;

	@Autowired
	private ConfigurationService configurationService;

	@Autowired
	private ResourcesInUseService resourcesInUseService;

	@Autowired
	private OPResourceService resourceService;

	@Autowired
	private HttpSession httpSession;

	private static final String REDIRECT_DIGITAL_TWIN_DEV_CREATE = "redirect:/digitaltwins/create";
	private static final String DIGITAL_TWIN_DEV_CREATE = "digitaltwins/create";
	private static final String REDIRECT_DIGITAL_TWIN_DEV_LIST = "redirect:/digitaltwins/list";
	private static final String REDIRECT_DIGITAL_TWIN_DEV_UPDATE = "redirect:/digitaltwins/update";
	private static final String DIGITAL_TWIN_DEV_LIST = "digitaltwins/list";
	private static final String ERROR_403 = "error/403";
	private static final String APP_ID = "appId";
	private static final String REDIRECT_PROJECT_SHOW = "redirect:/projects/update/";
	private static final String APP_WIZARD_ID = "appWizardId";
	private static final String REDIRECT_PROJECT_WIZARD = "redirect:/projects/createwizard/";
	private static final String APP_USER_ACCESS = "app_user_access";
	private static final String DIGITAL_TWIN_DEV_SHOW = "digitaltwins/show";

	@PostMapping("/getNamesForAutocomplete")
	public @ResponseBody List<String> getNamesForAutocomplete() {
		return digitalTwinService.getAllIdentifications();
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/create")
	public String create(Model model) {
		model.addAttribute("digitaltwindevice", new DigitalTwin());
		model.addAttribute("logic", "");
		model.addAttribute("typesDigitalTwin", digitalTwinService.getAllDigitalTwinTemplateNames(utils.getUserId()));
		model.addAttribute("location", false);

		final Object projectId = httpSession.getAttribute(APP_ID);
		if (projectId != null) {
			model.addAttribute(APP_ID, projectId.toString());
		}
		final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
		if (projectWizardId != null) {
			model.addAttribute(APP_WIZARD_ID, projectWizardId.toString());
		}

		return DIGITAL_TWIN_DEV_CREATE;
	}
	
	
	
	@PostMapping(value = "/listdigitaltwinspageable")
	public @ResponseBody DigitalTwinTablePaginationDTO listDigitalTwinsPageable(Model model, HttpServletRequest request) {
		log.info("Get paginated list");
		User user = userService.getUser(utils.getUserId());
		final Integer page = Integer.valueOf(request.getParameter("start"));
		final Integer limit = Integer.valueOf(request.getParameter("length"));
		final Integer draw = Integer.valueOf(request.getParameter("draw"));
		final String filter = request.getParameter("search[value]");

		final String columnIndex = request.getParameter("order[0][column]");
		String columName = request.getParameter("columns[" + columnIndex + "][name]");
		String order = request.getParameter("order[0][dir]");
		String identification = request.getParameter("identificationFilter");

		if (columName == null) {
			columName = "identification";
		}
		if (order == null) {
			order = "ASC";
		}
		
		List<DigitalTwinDTO> digitaltwindevices = new ArrayList<>();
		Integer countDigitaltwindevices=0;
		
		digitaltwindevices = digitalTwinService.getAllByUserIdPageable(user, identification, filter,
				columName, order, page, limit);
		countDigitaltwindevices = digitalTwinService.countAllByUserId(utils.getUserId(), filter);
		

		
		final DigitalTwinTablePaginationDTO digitalTwinTable = new DigitalTwinTablePaginationDTO();
		
		digitalTwinTable.setITotalRecords(countDigitaltwindevices);
		digitalTwinTable.setITotalDisplayRecords(countDigitaltwindevices);
		digitalTwinTable.setDraw(draw);
		digitalTwinTable.setAaData(digitaltwindevices);
		
		return digitalTwinTable;
		
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/list")
	public String list(Model model, HttpServletRequest request,
			@RequestParam(required = false, name = "identification") String identification,
			@RequestParam(required = false, name = "type") String type) {

		// CLEANING APP_ID FROM SESSION
		httpSession.removeAttribute(APP_ID);
		httpSession.removeAttribute(APP_WIZARD_ID);

		// Scaping "" string values for parameters
		if (identification != null && identification.equals("")) {
			identification = null;
		}
		if (type != null && type.equals("")) {
			type = null;
		}

		List<DigitalTwin> digitaltwindevices = new ArrayList<>();

		if (identification == null && type == null) {
			digitaltwindevices = digitalTwinService.getAllByUserId(utils.getUserId());
		}

		if (identification != null && type == null) {
			digitaltwindevices = digitalTwinService.getAllByUserIdAndIdentification(utils.getUserId(), identification);
		}

		if (identification == null && type != null) {
			digitaltwindevices = digitalTwinService.getAllByUserId(utils.getUserId());
		}

		if (identification != null && type != null) {
			digitaltwindevices = digitalTwinService.getAllByUserIdAndIdentification(utils.getUserId(), identification);
		}

		model.addAttribute("digitalTwinDevices", digitaltwindevices);
		model.addAttribute("userRole", utils.getRole());
	    model.addAttribute("userId", utils.getUserId());
		return DIGITAL_TWIN_DEV_LIST;
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/generateToken")
	public @ResponseBody String generateToken() {
		return digitalTwinService.generateToken();
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/getLogicFromTemplate/{template}")
	public @ResponseBody String getLogicFromType(@PathVariable("template") String template) {
		return digitalTwinService.getLogicFromTemplate(template);
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@PostMapping(value = "/create")
	@Transactional
	public String createDigitalTwinDevice(Model model, DigitalTwin digitalTwinDevice, BindingResult bindingResult,
			RedirectAttributes redirect, HttpServletRequest httpServletRequest) {
		if (bindingResult.hasErrors()) {
			log.error("Some digital twin device properties missing");
			utils.addRedirectMessage("digitaltwindevice.create.error", redirect);
			return REDIRECT_DIGITAL_TWIN_DEV_CREATE;
		}
		try {
			final User user = userService.getUser(utils.getUserId());
			digitalTwinDevice.setUser(user);
			digitalTwinService.createDigitalTwin(digitalTwinDevice, httpServletRequest);

			final Object projectId = httpSession.getAttribute(APP_ID);
			if (projectId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.DIGITALTWIN.toString());
				httpSession.setAttribute("resourceIdentificationAdded", digitalTwinDevice.getIdentification());
				httpSession.removeAttribute(APP_ID);
				return REDIRECT_PROJECT_SHOW + projectId.toString();
			}
			final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
			if (projectWizardId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.DIGITALTWIN.toString());
				httpSession.setAttribute("resourceIdentificationAdded", digitalTwinDevice.getIdentification());
				httpSession.setAttribute("resourceAppWizardId", projectWizardId.toString());
				httpSession.removeAttribute(APP_WIZARD_ID);
				return REDIRECT_PROJECT_WIZARD;
			}

		} catch (final DigitalTwinServiceException e) {
			log.error("Cannot create digital twin device because of:" + e.getMessage());
			utils.addRedirectException(e, redirect);

			final Object projectId = httpSession.getAttribute(APP_ID);
			if (projectId != null) {
				httpSession.removeAttribute(APP_ID);
				return REDIRECT_PROJECT_SHOW + projectId.toString();
			}
			final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
			if (projectWizardId != null) {
				httpSession.removeAttribute(APP_WIZARD_ID);
				httpSession.setAttribute("resourceAppWizardId", projectWizardId.toString());
				return REDIRECT_PROJECT_WIZARD;
			}

			return REDIRECT_DIGITAL_TWIN_DEV_CREATE;
		}
		return REDIRECT_DIGITAL_TWIN_DEV_LIST;
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/show/{id}")
	public String show(Model model, @PathVariable("id") String id, RedirectAttributes redirect) {
		final DigitalTwin device = digitalTwinService.getDigitalTwinById(id);
		boolean location = false;
		if (device != null) {
			if (device.isPublic() || digitalTwinService.hasUserAccess(id, utils.getUserId())) {
				
				ResourceAccessType resourceAccess = resourceService.getResourceAccess(utils.getUserId(), device.getId());
				if(!device.getLongitude().isEmpty() && !device.getLatitude().isEmpty()) {
					location = true;
				}
				model.addAttribute("location", location);
				model.addAttribute("digitaltwindevice", device);
				model.addAttribute("logic", device.getTemplateId().getLogic());
				model.addAttribute("defaultGitlab", configurationService.getDefautlGitlabConfiguration() != null);
				model.addAttribute(APP_USER_ACCESS, resourceAccess);

				return DIGITAL_TWIN_DEV_SHOW;
			}else {
				return ERROR_403;
			}
		} else {
			utils.addRedirectMessage("digitaltwindevice.notfound.error", redirect);
			return REDIRECT_DIGITAL_TWIN_DEV_LIST;
		}
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/update/{id}", produces = "text/html")
	public String update(Model model, @PathVariable("id") String id) {
		
		final DigitalTwin device = digitalTwinService.getDigitalTwinById(id);
		
		if (device.isPublic() || digitalTwinService.hasUserEditAccess(id, utils.getUserId())) {
			
			digitalTwinService.getDigitalTwinToUpdate(model, id);
			model.addAttribute(ResourcesInUseService.RESOURCEINUSE, resourcesInUseService.isInUse(id, utils.getUserId()));
			resourcesInUseService.put(id, utils.getUserId());
			String twinTemplate = device.getTemplateId().getIdentification();
			List<String> templates = digitalTwinService.getAllDigitalTwinTemplateNames(utils.getUserId());
			if (templates.contains(twinTemplate)) {
				model.addAttribute("typesDigitalTwin", templates);
			} else {
				model.addAttribute("typesDigitalTwin", twinTemplate);
			}
			
			return DIGITAL_TWIN_DEV_CREATE;
		}
		return ERROR_403;
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER,ROLE_ANALYTICS')")
	@PutMapping(value = "/update/{id}", produces = "text/html")
	public String updateDigitalTwinDevice(Model model, @PathVariable("id") String id, DigitalTwin digitalTwinDevice,
			BindingResult bindingResult, RedirectAttributes redirect, HttpServletRequest httpServletRequest) {

		if (bindingResult.hasErrors()) {
			log.debug("Some digital twin device properties missing");
			utils.addRedirectMessage("digitaltwindevice.validation.error", redirect);
			return REDIRECT_DIGITAL_TWIN_DEV_UPDATE + id;
		}

		try {
			if (!digitalTwinService.hasUserEditAccess(id, utils.getUserId()))
				return ERROR_403;

			digitalTwinService.updateDigitalTwin(digitalTwinDevice, httpServletRequest);
		} catch (final DigitalTwinServiceException e) {
			log.debug("Cannot update Digital Twin Device");
			utils.addRedirectMessage("digitaltwindevice.update.error", redirect);
			return REDIRECT_DIGITAL_TWIN_DEV_CREATE;
		}
		resourcesInUseService.removeByUser(id, utils.getUserId());
		return REDIRECT_DIGITAL_TWIN_DEV_LIST;

	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@DeleteMapping("/{id}")
	@Transactional
	public String delete(Model model, @PathVariable("id") String id, RedirectAttributes redirect) {

		final DigitalTwin digitalTwinDevice = digitalTwinService.getDigitalTwinById(id);
		if (digitalTwinDevice != null) {
			try {
				digitalTwinService.deleteDigitalTwin(digitalTwinDevice);
			} catch (final RuntimeException e) {
				utils.addRedirectException(e, redirect);
			} catch (final Exception e) {
				utils.addRedirectMessage("digitaltwindevice.delete.error", redirect);
				return REDIRECT_DIGITAL_TWIN_DEV_LIST;
			}
			return REDIRECT_DIGITAL_TWIN_DEV_LIST;
		} else {
			return REDIRECT_DIGITAL_TWIN_DEV_LIST;
		}
	}

	@GetMapping(value = "/generateProject/{identification}/{compile}/{sensehat}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
	public ResponseEntity<InputStreamResource> generateProject(@PathVariable("identification") String identification,
			@PathVariable("compile") Boolean compile, @PathVariable("sensehat") Boolean sensehat)
			throws FileNotFoundException {

		identification = identification.replace("_", "-");
		final File zipFile = digitalTwinHelper.generateProject(identification, compile, sensehat);

		final HttpHeaders respHeaders = new HttpHeaders();
		respHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		respHeaders.setContentDispositionFormData("attachment", zipFile.getName());
		respHeaders.setContentLength(zipFile.length());
		final InputStreamResource isr = new InputStreamResource(new FileInputStream(zipFile));
		return new ResponseEntity<>(isr, respHeaders, HttpStatus.OK);
	}

	@GetMapping(value = "/createMicroservice/{identification}/{sensehat}", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	public String createMicroservice(@PathVariable("identification") String identification,
			@PathVariable("sensehat") Boolean sensehat,
			@RequestParam(value = "gitlabUrl", required = false) String gitlabUrl,
			@RequestParam(value = "gitlabToken", required = false) String gitlabToken, RedirectAttributes ra) {
		try {
			identification = identification.replace("_", "-");
			digitalTwinHelper.createMicroservice(identification, sensehat, gitlabUrl, gitlabToken);
		} catch (final Exception e) {
			utils.addRedirectException(e, ra);
		}
		return "redirect:/microservices/list";

	}

	@GetMapping(value = "/freeResource/{id}")
	public @ResponseBody void freeResource(@PathVariable("id") String id) {
		resourcesInUseService.removeByUser(id, utils.getUserId());
		log.info("free dashboard resource ", id);
	}

}
