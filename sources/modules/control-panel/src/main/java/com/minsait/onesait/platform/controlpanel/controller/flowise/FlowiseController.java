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
package com.minsait.onesait.platform.controlpanel.controller.flowise;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.minsait.onesait.platform.commons.exception.GenericOPException;
import com.minsait.onesait.platform.commons.flow.engine.dto.FlowEngineDomainStatus;
import com.minsait.onesait.platform.commons.flowise.FlowiseInstanceDTO;
import com.minsait.onesait.platform.config.model.FlowDomain.State;
import com.minsait.onesait.platform.config.model.FlowDomain;
import com.minsait.onesait.platform.config.model.FlowiseInstance;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.services.flowise.FlowiseInstanceService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.libraries.flowise.FlowiseBusinessService;
import com.minsait.onesait.platform.libraries.flowise.FlowiseInstanceEngineService;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.Module;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.ServiceUrl;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/flowise")
@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DATASCIENTIST')")
@Slf4j
public class FlowiseController {
	// TODO validate properties!!
	@Value("${onesaitplatform.flowise.services.request.timeout.ms:5000}")
	private int restRequestTimeout;

	@Value("${onesaitplatform.controlpanel.avoidsslverification:false}")
	private boolean avoidSSLVerification;

	@Autowired
	private UserService userService;

	@Autowired
	private IntegrationResourcesService resourcesService;

	@Autowired
	private FlowiseInstanceService flowiseInstanceService;

	@Autowired
	private FlowiseInstanceEngineService flowiseEngineService;
	@Autowired
	private FlowiseBusinessService flowiseBusinessService;

	@Autowired
	private AppWebUtils utils;

	@Autowired
	private HttpSession httpSession;

	private static final String APP_ID = "appId";
	private static final String APP_WIZARD_ID = "appWizardId";
	private static final String MESSAGE_STR = "message";
	private static final String MESSAGE_ALERT_TYPE_STR = "messageAlertType";
	private static final String FLOWISE_INSTANCES = "flowiseInstances";
	private static final String FLOWISE_ENGINE_ACTIVE_STR = "flowiseEngineActive";
	private static final String FLOWISE_CREATE = "flowise/create";
	private static final String REDIRECT_PROJECT_WIZARD = "redirect:/projects/createwizard/";
	private static final String REDIRECT_PROJECT_SHOW = "redirect:/projects/update/";
	private static final String REDIRECT_FLOWISE_CREATE = "redirect:/flowise/create";
	private static final String REDIRECT_FLOWISE_LIST = "redirect:/flowise/list";
	private static final String ERROR_403 = "error/403";

	private String getFlowiseEngineProxyUrl() {
		return resourcesService.getUrl(Module.FLOWISE, ServiceUrl.PROXYURL);
	}

	@GetMapping(value = "/list", produces = "text/html")
	public String list(Model model) {
		// CLEANING APP_ID FROM SESSION
		httpSession.removeAttribute(APP_ID);
		httpSession.removeAttribute(APP_WIZARD_ID);

		final List<FlowiseInstanceDTO> flowiseInstances = getUserInstances(model);
		model.addAttribute(FLOWISE_INSTANCES, flowiseInstances);
		model.addAttribute("userRole", utils.getRole());
		return "flowise/list";
	}

	@GetMapping(value = "/create", produces = "text/html")
	public String createForm(Model model) {
		final FlowiseInstance instance = new FlowiseInstance();
		model.addAttribute("flowiseInstance", instance);
		final Object projectId = httpSession.getAttribute(APP_ID);
		if (projectId != null) {
			model.addAttribute(APP_ID, projectId.toString());
		}
		final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
		if (projectWizardId != null) {
			model.addAttribute(APP_WIZARD_ID, projectWizardId.toString());
		}
		return FLOWISE_CREATE;
	}

	@PostMapping(value = "/create")
	public String create(@Valid FlowiseInstance instance, BindingResult bindingResult, RedirectAttributes redirect) {
		String redirectReturn = rediretToApplication(instance);
		final User user = userService.getUser(utils.getUserId());
		if (checkFlowiseInstancesOwnedByUser(user) > 0) {
			log.error("User already has one Flowise instance created.");
			utils.addRedirectMessage("flowise.create.error.already.owns.domains", redirect);
			if (redirectReturn != null) {
				return redirectReturn;
			} else {
				return REDIRECT_FLOWISE_CREATE;
			}
		}
		if (instance.getIdentification() == null || instance.getIdentification().isEmpty()) {
			log.error("Flowise identifier is missing");
			utils.addRedirectMessage("flowise.create.error", redirect);
			if (redirectReturn != null) {
				return redirectReturn;
			} else {
				return REDIRECT_FLOWISE_CREATE;
			}
		}
		try {
			// flowiseInstanceService.createFlowiseInstance(instance.getIdentification(),
			// userService.getUser(utils.getUserId()));
			flowiseBusinessService.createFlowiseInstnace(instance.getIdentification(),
					userService.getUser(utils.getUserId()));
		} catch (final Exception e) {
			log.error("Cannot create flowise instance.");
			utils.addRedirectException(e, redirect);
			if (redirectReturn != null) {
				return redirectReturn;
			} else {
				return REDIRECT_FLOWISE_CREATE;
			}
		}

		if (redirectReturn != null) {
			return redirectReturn;
		} else {
			return REDIRECT_FLOWISE_LIST;
		}
	}
	
	@GetMapping(value = "/show/{instanceName}", produces = "text/html")
	public String showFlowisePanelForm(Model model, @PathVariable(value = "instanceName") String instanceName,
			 RedirectAttributes ra) {
		final FlowiseInstance instance = flowiseInstanceService.getFlowiseInstanceByIdentification(instanceName);
		if (flowiseInstanceService.hasUserViewAccess(instance.getId(), utils.getUserId())) {
			try {
			
				String proxyUrlAndDomain = getFlowiseEngineProxyUrl() + instanceName + '/';

				model.addAttribute("proxy", proxyUrlAndDomain);
				model.addAttribute("localStorageUser", instance.getUser().getUserId());
				model.addAttribute("localStorageCode", instance.getToken());
				return "flowise/show";
			} catch (final Exception e) {
				utils.addRedirectException(e, ra);
				return REDIRECT_FLOWISE_LIST;
			}
		} else {
			return ERROR_403;
		}

	}
	
	@DeleteMapping("/{id}")
	public String delete(Model model, @PathVariable("id") String instanceName, RedirectAttributes redirect) {
		try {
			final FlowiseInstance instance = flowiseInstanceService.getFlowiseInstanceByIdentification(instanceName);
			if (!flowiseInstanceService.hasUserManageAccess(instance.getId(), utils.getUserId())) {
				log.debug("Cannot delete flowise instance.");
				utils.addRedirectMessage("domain.delete.error", redirect);
				return REDIRECT_FLOWISE_LIST;
			}
			flowiseInstanceService.deleteFlowiseInstance(instanceName);
		} catch (final Exception e) {
			log.error("Cannot delete flowise instance.");
			utils.addRedirectException(e, redirect);
			return REDIRECT_FLOWISE_LIST;
		}
		return REDIRECT_FLOWISE_LIST;
	}

	@PostMapping(value = "/startstop/{id}")
	public ResponseEntity<String> startStop(@PathVariable("id") String id) {
		try {
			final FlowiseInstance instance = flowiseInstanceService.getFlowiseInstanceById(id);
			if (!flowiseInstanceService.hasUserManageAccess(instance.getId(), utils.getUserId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}

			if (State.STOP.name().equals(instance.getState())) {
				flowiseEngineService.startFlowiseInstance(instance.getIdentification());
				// flowEngineService.startFlowEngineDomain(engineDom);
				instance.setState(State.START.name());
			} else if (State.START.name().equals(instance.getState())) {
				flowiseEngineService.stopFlowiseInstance(instance.getIdentification());
				// flowEngineService.stopFlowEngineDomain(domain.getIdentification());
				instance.setState(State.STOP.name());
			}
			flowiseInstanceService.updateFlowiseInstance(instance);

		} catch (final Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}

		return new ResponseEntity<>(HttpStatus.OK);
	}

	@PostMapping(value = "/start")
	public ResponseEntity<String> startDomain(Model model, @Valid @RequestBody FlowiseInstanceDTO instanceDTO,
			BindingResult bindingResult, RedirectAttributes redirectAttributes) {
		try {
			final FlowiseInstance instance = flowiseInstanceService
					.getFlowiseInstanceByIdentification(instanceDTO.getName());
			final ResponseEntity<?> re = startStop(instance.getId());
			if (!re.getStatusCode().equals(HttpStatus.OK)) {
				if (re.getStatusCode().equals(HttpStatus.FORBIDDEN)) {
					return new ResponseEntity<>(HttpStatus.FORBIDDEN);
				} else {
					throw new GenericOPException();
				}
			}
			instanceDTO.setStatus(State.START.name());
			model.addAttribute(FLOWISE_ENGINE_ACTIVE_STR, true);
		} catch (final GenericOPException e) {
			log.error("Unable to start Flowise Instance = {}.", instanceDTO.getName());
			return new ResponseEntity<>(
					utils.getMessage("flowise.error.notstarted", "Unable to start the Flowise Instance."),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return new ResponseEntity<>(HttpStatus.OK);

	}

	@PostMapping(value = "/stop", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE)
	public ResponseEntity<String> stopDomain(Model model, @Valid @RequestBody FlowiseInstanceDTO instanceDTO,
			BindingResult bindingResult, RedirectAttributes redirectAttributes) {
		try {
			final FlowiseInstance instance = flowiseInstanceService
					.getFlowiseInstanceByIdentification(instanceDTO.getName());
			final ResponseEntity<?> re = startStop(instance.getId());
			if (!re.getStatusCode().equals(HttpStatus.OK)) {
				if (re.getStatusCode().equals(HttpStatus.FORBIDDEN)) {
					return new ResponseEntity<>(HttpStatus.FORBIDDEN);
				} else {
					throw new GenericOPException();
				}
			}
			// Clean status not executing
			instanceDTO.setStatus(State.STOP.name());
			instanceDTO.setCpu("--");
			instanceDTO.setMemory("--");
		} catch (final GenericOPException e) {
			log.error("Unable to stop Flowise Instance = {}.", instanceDTO.getName());
			return new ResponseEntity<>(
					utils.getMessage("flowise.error.notstopped", "Unable to stop the Flowise Instance."),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return new ResponseEntity<>(HttpStatus.OK);

	}

	@GetMapping(value = "/data")
	public @ResponseBody List<FlowiseInstanceDTO> data(Model model) {
		return getUserInstances(model);
	}
	
	private List<FlowiseInstanceDTO> getUserInstances(Model model) {
		List<FlowiseInstanceDTO> instanceStatusList = null;
		List<FlowiseInstanceDTO> filteredInstancesStatusList = new ArrayList<>();
		final List<FlowiseInstance> flowiseInstancesList = flowiseInstanceService
				.getFlowiseInstanceByUser(userService.getUser(utils.getUserId()));
		if (flowiseInstancesList != null && !flowiseInstancesList.isEmpty()) {
			final List<String> instanscesListIds = new ArrayList<>();
			for (final FlowiseInstance instance : flowiseInstancesList) {
				instanscesListIds.add(instance.getIdentification());
			}
			// Get status info from FlowiseEngineService
			try {
				instanceStatusList = flowiseEngineService.getAllFlowiseInstances();
				model.addAttribute(FLOWISE_ENGINE_ACTIVE_STR, true);
			} catch (final Exception e) {
				// Flowise Engine is either unavailable or not synchronized
				log.error("Unable to retrieve Flowise Instances info. Cause = {}, Message = {}", e.getCause(),
						e.getMessage());
				model.addAttribute(FLOWISE_ENGINE_ACTIVE_STR, false);
				model.addAttribute(MESSAGE_STR,
						utils.getMessage("flowise.Engine.notstarted", "Flowise Engine is temporarily unreachable."));
				model.addAttribute(MESSAGE_ALERT_TYPE_STR, "WARNING");
			}
			if (instanceStatusList == null) {
				instanceStatusList = new ArrayList<>();
			}
			filteredInstancesStatusList = getFilteredInstancesStatuses(flowiseInstancesList, instanceStatusList);
		}
		return filteredInstancesStatusList;
	}

	private List<FlowiseInstanceDTO> getFilteredInstancesStatuses(List<FlowiseInstance> flowiseInstancesList,
			List<FlowiseInstanceDTO> instanceStatusList) {
		final List<FlowiseInstanceDTO> filteredInstancesStatusList = new ArrayList<>();
		for (final FlowiseInstance instance : flowiseInstancesList) {

			final FlowiseInstanceDTO instanceStatus = new FlowiseInstanceDTO();
			instanceStatus.setName(instance.getIdentification());
			instanceStatus.setPort(instance.getPort());
			instanceStatus.setCpu("--");
			instanceStatus.setMemory("--");
			instanceStatus.setUser(instance.getUser().getUserId());
			instanceStatus.setCreatedAt(instance.getCreatedAt());
			instanceStatus.setUpdatedAt(instance.getUpdatedAt());
			instanceStatus.setId(instance.getId());
			final Optional<FlowiseInstanceDTO> status = instanceStatusList.stream()
					.filter(instStatus -> instStatus.getName().equals(instance.getIdentification())).findAny();
			if (status.isPresent()) {
				instanceStatus.setStatus(status.get().getStatus());
				if (status.get().getStatus().equals("STOP") && !status.get().getStatus().equals(instance.getState())) {
					instance.setState(status.get().getStatus());
					flowiseInstanceService.updateFlowiseInstance(instance);
				}
				if (status.get().getMemory() != null && !status.get().getMemory().isEmpty()) {
					final Double mem = new Double(status.get().getMemory()) / (1024d * 1024d);
					instanceStatus.setMemory(String.format("%.2f", mem));
				}
				if (status.get().getCpu() != null && !status.get().getCpu().isEmpty()) {
					final Double cpu = new Double(status.get().getCpu());
					instanceStatus.setCpu(String.format("%.2f", cpu));
				}
			}

			filteredInstancesStatusList.add(instanceStatus);
		}
		return filteredInstancesStatusList;
	}

	private String rediretToApplication(FlowiseInstance instance) {
		final Object projectId = httpSession.getAttribute(APP_ID);
		if (projectId != null) {
			httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.API.toString());
			httpSession.setAttribute("resourceIdentificationAdded", instance.getIdentification());
			httpSession.removeAttribute(APP_ID);
			return REDIRECT_PROJECT_SHOW + projectId.toString();
		}

		final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
		if (projectWizardId != null) {
			httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.API.toString());
			httpSession.setAttribute("resourceIdentificationAdded", instance.getIdentification());
			httpSession.setAttribute("resourceAppWizardId", projectWizardId.toString());
			httpSession.removeAttribute(APP_WIZARD_ID);
			return REDIRECT_PROJECT_WIZARD;
		}
		return null;
	}

	private int checkFlowiseInstancesOwnedByUser(User user) {
		final List<FlowiseInstance> instancesFromUser = flowiseInstanceService.getFlowiseInstanceByUser(user);
		int numOwnedDomains = 0;
		for (final FlowiseInstance inst : instancesFromUser) {
			if (inst.getUser().getUserId().equals(user.getUserId())) {
				numOwnedDomains++;
			}
		}
		return numOwnedDomains;
	}

}
