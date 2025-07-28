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
package com.minsait.onesait.platform.controlpanel.controller.main;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.minsait.onesait.platform.business.services.bundles.BundleBusinessService;
import com.minsait.onesait.platform.business.services.prometheus.PrometheusService;
import com.minsait.onesait.platform.config.dto.DeploymentDTO;
import com.minsait.onesait.platform.config.dto.NodeDTO;
import com.minsait.onesait.platform.config.model.CategorizationUser;
import com.minsait.onesait.platform.config.model.MenuFavorites;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.Role;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.ApiRepository;
import com.minsait.onesait.platform.config.repository.CategorizationUserRepository;
import com.minsait.onesait.platform.config.repository.ClientPlatformRepository;
import com.minsait.onesait.platform.config.repository.DashboardRepository;
import com.minsait.onesait.platform.config.repository.MenuFavoritesRepository;
import com.minsait.onesait.platform.config.services.main.MainService;
import com.minsait.onesait.platform.config.services.main.dto.KpisDTO;
import com.minsait.onesait.platform.config.services.menu.MenuService;
import com.minsait.onesait.platform.config.services.ontology.OntologyService;
import com.minsait.onesait.platform.config.services.project.MainPageResourceDTO;
import com.minsait.onesait.platform.config.services.project.ProjectService;
import com.minsait.onesait.platform.config.services.project.ProjectTableDTO;
import com.minsait.onesait.platform.config.services.project.ProjectTablePaginationDTO;
import com.minsait.onesait.platform.config.services.simulation.DeviceSimulationService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.controller.environments.dto.EnvironmentDTO;
import com.minsait.onesait.platform.controlpanel.helper.environment.EnvironmentHelper;
import com.minsait.onesait.platform.controlpanel.service.kubernetes.KubernetesManagerService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class MainPageController {

	private static final String MESSAGE = "message";
	private static final String APP_ID = "appId";
	@Autowired
	private AppWebUtils utils;
	@Autowired
	private MenuService menuService;
	@Autowired
	private UserService userService;
	@Autowired
	private IntegrationResourcesService integrationResourcesService;
	@Autowired
	private CategorizationUserRepository categorizationUserRepository;
	// TEMPORAL
	@Autowired
	private DashboardRepository dashboardRepository;
	@Autowired
	private DeviceSimulationService deviceSimulationService;
	@Autowired
	private OntologyService ontologyService;
	@Autowired
	private ProjectService projectService;
	@Autowired
	private ClientPlatformRepository clientPlatformRepository;
	@Autowired
	private ApiRepository apiRepository;
	@Autowired
	private MainService mainService;
	@Autowired
	private PrometheusService prometheusService;
	@Autowired
	private EnvironmentHelper environmentHelper;
	@Autowired
	KubernetesManagerService kubernetesClient;
	@Autowired
	private MenuFavoritesRepository favRepository;
	@Autowired
	private BundleBusinessService bundleBusinessService;

	@GetMapping("/main")
	public String main(Model model, HttpServletRequest request) {
		final User user = userService.getUser(utils.getUserId());
		final MenuFavorites fav = favRepository.findByUser(user);
		final String viewModel = mainService.getviewPanelUser(user);
		final String userRole = utils.getRoleOrParent();
		model.addAttribute("userRole", userRole);
		final String userlogin = utils.getUserId();
		model.addAttribute("userlogin", userlogin);
		model.addAttribute("viewModel", viewModel);
		if (model.asMap().containsKey(MESSAGE)) {
			model.addAttribute(MESSAGE, model.asMap().get(MESSAGE));
		}
		model.addAttribute("urlsMap", mainService.getUrlsMap());
		// Load menu by role in session
		final String jsonMenu = menuService.loadMenuByRole(userService.getUser(utils.getUserId()));
		// Add favorites

		// Remove PrettyPrinted
		List<String> favorites = null;
		if (fav != null) {
			favorites = Arrays.asList(fav.getFavorites().split(","));
		}
		final String menu = utils.validateAndReturnJson(jsonMenu, favorites);
		utils.setSessionAttribute(request, "menu", menu);

		if (request.getSession().getAttribute("apis") == null) {
			utils.setSessionAttribute(request, "apis", integrationResourcesService.getSwaggerUrls());
		}

		final Boolean prometheusEnabled = prometheusEnabled();

		if (utils.isAdministrator()) {

			model.addAttribute("projects", projectService.getProjectsForUser(utils.getUserId()));

			final List<CategorizationUser> activeCategorizations = categorizationUserRepository
					.findByUserAndActive(user);
			model.addAttribute("hasCategorizationTreeActive", !activeCategorizations.isEmpty());

			if (prometheusEnabled) {
				model.addAttribute("kpis", mainService.createKPIsNew());
			} else {
				final List<KpisDTO> kpis = mainService.createKPIs();
				kpis.forEach(kpi -> {
					try {
						if (kpi.getIdentification().equals("Bundles")) {
							kpi.setValue(bundleBusinessService.getBundles().size());
						}
					} catch (final Exception e) {
						log.warn("Could not load bundles, review your configuration");
					}
				});
				model.addAttribute("kpis", kpis);

				try {
					final List<NodeDTO> nodeMetrics = kubernetesClient.getNodeMetrics();
					final List<DeploymentDTO> deploymentList = kubernetesClient.getModulesByNamespace();

					EnvironmentDTO environmentDTO = environmentHelper.setConfiguration();
					environmentDTO = environmentHelper.setGlobalMetrics(nodeMetrics, environmentDTO);
					environmentDTO = environmentHelper.setEnvironmentData(deploymentList, environmentDTO);

					model.addAttribute("environment", environmentDTO);
				} catch (final IOException e) {
					e.printStackTrace();
					model.addAttribute("environment", new EnvironmentDTO());
				} catch (final RuntimeException e) {
					e.printStackTrace();
					model.addAttribute("environment", new EnvironmentDTO());
				}
			}

			model.addAttribute("groupModules", mainService.getGroupModules());
			model.addAttribute("groupServices", mainService.getGroupServices());
			model.addAttribute("prometheusEnabled", prometheusEnabled);

			return "main";
		} else if (utils.isDeveloper()) {
			model.addAttribute("projects", projectService.getProjectsForUser(utils.getUserId()));
			// FLOW
			model.addAttribute("hasOntology",
					ontologyService.getOntologiesByUserId(utils.getUserId()).isEmpty() ? false : true);
			model.addAttribute("hasDevice", clientPlatformRepository.findByUser(user).isEmpty() ? false : true);
			model.addAttribute("hasDashboard", dashboardRepository.findByUser(user).isEmpty() ? false : true);
			model.addAttribute("hasSimulation",
					deviceSimulationService.getSimulationsForUser(user.getUserId()).isEmpty() ? false : true);
			model.addAttribute("hasApi", apiRepository.findByUser(user).isEmpty() ? false : true);

			return "main";
		} else if (userService.isUserUser(user)) {
			return "redirect:/dashboards/viewerlist";
		} else if (utils.getRole().equals(Role.Type.ROLE_PLATFORM_ADMIN.name())) {
			return "redirect:/multitenancy/verticals";
		}

		// FLOW
		model.addAttribute("hasOntology",
				ontologyService.getOntologiesByUserId(utils.getUserId()).isEmpty() ? false : true);
		model.addAttribute("hasDevice",
				clientPlatformRepository.findByUser(userService.getUser(utils.getUserId())).isEmpty() ? false : true);
		model.addAttribute("hasDashboard",
				dashboardRepository.findByUser(userService.getUser(utils.getUserId())).isEmpty() ? false : true);
		model.addAttribute("hasSimulation",
				deviceSimulationService.getSimulationsForUser(utils.getUserId()).isEmpty() ? false : true);
		model.addAttribute("hasApi",
				apiRepository.findByUser(userService.getUser(utils.getUserId())).isEmpty() ? false : true);

		return "main";
	}

	private Boolean prometheusEnabled() {
		try {
			prometheusService.getMemStats("onesait-platform");
			prometheusService.getCpuStats("onesait-platform");
			return true;
		} catch (final RuntimeException e) {
			if (log.isDebugEnabled()) {
				log.debug("Error getting prometheus metrics: {}", e);
			}
			return false;
		}
	}

	@GetMapping(value = "/main/memstats", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	public @ResponseBody ResponseEntity<String> getMemStats() {
		try {
			final String memStats = prometheusService.getMemStats("onesait-platform");
			return new ResponseEntity<>(memStats, HttpStatus.OK);
		} catch (final RuntimeException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@GetMapping(value = "/main/cpustats", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	public @ResponseBody ResponseEntity<String> getCpuStats(Model model) {
		try {
			final String cpuStats = prometheusService.getCpuStats("onesait-platform");
			return new ResponseEntity<>(cpuStats, HttpStatus.OK);
		} catch (final RuntimeException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping(value = "/main/listprojectspageable")
	public @ResponseBody ProjectTablePaginationDTO listprojectspageable(HttpServletRequest request,
			@RequestParam(required = false, name = "name") String identification) {

		final Integer page = Integer.valueOf(request.getParameter("start"));
		final Integer limit = Integer.valueOf(request.getParameter("length"));
		final Integer draw = Integer.valueOf(request.getParameter("draw"));
		final String filter = request.getParameter("search[value]");

		final String columnIndex = request.getParameter("order[0][column]");
		String columName = request.getParameter("columns[" + columnIndex + "][name]");
		String order = request.getParameter("order[0][dir]");

		if (columName == null) {
			columName = "identification";
		}
		if (order == null) {
			order = "ASC";
		}

		final List<ProjectTableDTO> projectsList = projectService.findProjectIdentification(filter, columName, order,
				utils.getUserId(), page, limit);

		final Integer countProjects = projectService.countProjectIdentification(filter, utils.getUserId());

		final ProjectTablePaginationDTO projectTable = new ProjectTablePaginationDTO();
		projectTable.setITotalRecords(countProjects);
		projectTable.setITotalDisplayRecords(countProjects);
		projectTable.setDraw(draw);

		final List<ProjectTableDTO> projectsWithResources = new ArrayList<>();

		for (final ProjectTableDTO projectDTO : projectsList) {

			final String userId = projectDTO.getUser().getUserId();
			final Set<ProjectResourceAccess> setProject = projectService.getAllResourcesAccesses(projectDTO.getId());

			final Collection<List<ProjectResourceAccess>> prfil = setProject.stream()
					.collect(Collectors.groupingBy(ProjectResourceAccess::getResource)).values();
			final List<ProjectResourceAccess> pra = new ArrayList<>();
			for (final List<ProjectResourceAccess> elem : prfil) {
				Boolean found = false;
				if (elem.size() > 1) {
					for (final ProjectResourceAccess praelem : elem) {
						if (praelem.getUser() != null && praelem.getUser().getUserId().equals(userId)) {
							pra.add(praelem);
							found = true;
						}
					}
				}
				if (!found) {
					pra.add(elem.get(0));
				}
			}

			final List<MainPageResourceDTO> resources = new ArrayList<>();
			for (int i = 0; i < pra.size(); i++) {
				final ProjectResourceAccess access = pra.get(i);
				final MainPageResourceDTO resource = mainService.createResourceFromProjectAccess(access);
				resources.add(resource);

			}
			projectDTO.setResources(resources);

			projectsWithResources.add(projectDTO);
		}
		log.info("Proyectos con recursos: " + projectsWithResources);
		projectTable.setAaData(projectsWithResources);

		return projectTable;
	}

	@PostMapping(value = "/main/updateview")
	public @ResponseBody ResponseEntity<String> updateview(HttpServletRequest request) {
		try {
			final String view = request.getParameter("view");
			final User user = userService.getUser(utils.getUserId());
			mainService.updateviewPanelUser(user, view);
			final String viewModel = mainService.getviewPanelUser(user);
			return new ResponseEntity<>(viewModel, HttpStatus.OK);
		} catch (final Exception e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}

	}

}