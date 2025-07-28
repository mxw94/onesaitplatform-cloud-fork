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
package com.minsait.onesait.platform.controlpanel.controller.project;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.minsait.onesait.platform.business.services.documentation.service.DocumentationService;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSearch;
import com.minsait.onesait.platform.business.services.versioning.RestoreRequestDTO;
import com.minsait.onesait.platform.business.services.versioning.VersioningBusinessService;
import com.minsait.onesait.platform.commons.git.CommitWrapper;
import com.minsait.onesait.platform.commons.git.GitlabConfiguration;
import com.minsait.onesait.platform.config.dto.report.ReportType;
import com.minsait.onesait.platform.config.model.Api;
import com.minsait.onesait.platform.config.model.Configuration;
import com.minsait.onesait.platform.config.model.Configuration.Type;
import com.minsait.onesait.platform.config.model.DataModel;
import com.minsait.onesait.platform.config.model.Microservice;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.AuditableEntity;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.base.OPResource.Resources;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.services.apimanager.ApiManagerService;
import com.minsait.onesait.platform.config.services.app.AppService;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.config.services.dashboard.DashboardService;
import com.minsait.onesait.platform.config.services.datamodel.DataModelService;
import com.minsait.onesait.platform.config.services.exceptions.AppServiceException;
import com.minsait.onesait.platform.config.services.exceptions.ProjectServiceException;
import com.minsait.onesait.platform.config.services.gadget.GadgetDatasourceService;
import com.minsait.onesait.platform.config.services.gadget.GadgetService;
import com.minsait.onesait.platform.config.services.ontology.OntologyService;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.project.ProjectDTO;
import com.minsait.onesait.platform.config.services.project.ProjectResourceAccessDTO;
import com.minsait.onesait.platform.config.services.project.ProjectResourceDTO;
import com.minsait.onesait.platform.config.services.project.ProjectService;
import com.minsait.onesait.platform.config.services.project.ProjectUserDTO;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.config.services.webproject.WebProjectService;
import com.minsait.onesait.platform.config.versioning.RestorePlatformDTO;
import com.minsait.onesait.platform.config.versioning.RestoreReport;
import com.minsait.onesait.platform.config.versioning.VersioningException;
import com.minsait.onesait.platform.controlpanel.services.gateway.CloudGatewayService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.config.services.MultitenancyService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/projects")
@Slf4j
public class ProjectController {

	private static final String EXECUTION_ID = "executionId";
	private static final String INFO = "info";
	private static final String MESSAGE = "message";
	@Autowired
	private UserService userService;
	@Autowired
	private AppWebUtils utils;
	@Autowired
	private ProjectService projectService;
	@Autowired
	private OPResourceService resourceService;
	@Autowired
	private WebProjectService webprojectService;
	@Autowired
	private AppService appService;
	@Autowired
	private GadgetService gadgetService;
	@Autowired
	private DashboardService dashboardService;
	@Autowired
	private GadgetDatasourceService datasourceService;
	@Autowired
	private OntologyService ontologyService;
	@Autowired
	private ApiManagerService apiService;
	@Autowired
	private CloudGatewayService cloudGatewayService;
	@Autowired
	private DocumentationService documentationService;
	@Autowired
	private MultitenancyService multitenancyService;
	@Autowired
	private ConfigurationService configurationService;
	@Autowired
	private VersioningBusinessService versioningBusinessService;
	@Autowired
	private DataModelService dataModelService;

	/*
	 * @Autowired private ResourcesInUseService resourcesInUseService;
	 */
	@Autowired
	private HttpSession httpSession;

	private static final String ALL_USERS = "ALL";
	private static final String PROJECT_OBJ_STR = "projectObj";
	private static final String ERROR_403 = "error/403";
	private static final String REDIRECT_PROJ_LIST = "redirect:/projects/list";
	private static final String REDIRECT_PROJ_EDIT = "redirect:/projects/update/";
	private static final String PROJ_FRAG_USERTAB = "project/fragments/users-tab";
	private static final String PROJ_FRAG_USERAPPDEVELOPER = "project/fragments/users-app-developer";
	private static final String PROJ_FRAG_RESTAB = "project/fragments/resources-tab";
	private static final String ACCESSES = "accesses";
	private static final String APP_ID = "appId";
	private static final String DOC_ID = "docId";
	private static final String APP_WIZARD_ID = "appWizardId";
	private static final String DEFAULT_VERTICAL = "onesaitplatform";

	@Value("${onesaitplatform.webproject.baseurl:https://localhost:18000/web/}")
	private String rootWWW;
	@Value("${onesaitplatform.controlpanel.authorizations.max.users.combo:50}")
	private int MAX_USERS_COMBO_BOX;

	@GetMapping("list")
	public String list(Model model) {
		model.addAttribute("projects", projectService.getProjectsForUser(utils.getUserId()));
		httpSession.removeAttribute("resourceAppWizardId");
		httpSession.removeAttribute(APP_WIZARD_ID);
		httpSession.removeAttribute(APP_ID);
		httpSession.removeAttribute(DOC_ID);
		httpSession.removeAttribute("resourceTypeAdded");
		httpSession.removeAttribute("resourceIdentificationAdded");
		return "project/list";
	}

	@GetMapping("isUserAppDeveloper")
	public ResponseEntity<Boolean> userAppDeveloper(@RequestParam String userId, @RequestParam String projectId) {
		final Boolean userAppDeveloper = projectService.isUserDeveloperInProject(userId, projectId);
		if (userAppDeveloper) {
		}
		return ResponseEntity.ok(userAppDeveloper);
	}

	@GetMapping("selectcreate")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_DEVELOPER')")
	public String selectcreate(Model model) {
		return "project/select-create";
	}

	@GetMapping("create")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_DEVELOPER')")
	public String create(Model model) {
		model.addAttribute(PROJECT_OBJ_STR, new Project());
		model.addAttribute("projectTypes", Project.ProjectType.values());
		model.addAttribute("gitConfig", new GitlabConfiguration());
		model.addAttribute("users", new ArrayList<>());
		return "project/create";
	}

	@GetMapping("createwizard")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_DEVELOPER')")
	public String createwizard(Model model) {
		model.addAttribute(PROJECT_OBJ_STR, new Project());
		model.addAttribute("projectTypes", Project.ProjectType.values());
		model.addAttribute("users", userService.getAllActiveUsers());
		// se ha cancelado la creación de un recurso
		if (httpSession.getAttribute(APP_WIZARD_ID) != null) {
			final Project project = projectService.getById(httpSession.getAttribute(APP_WIZARD_ID).toString());
			final List<JSONObject> authorizations = getProjectAuthorizations(project);
			model.addAttribute("appWizardCreated", project);
			model.addAttribute("appWizardResources", authorizations.toString());
		}

		// se ha creado un recurso
		final Object appWizardId = httpSession.getAttribute("resourceAppWizardId");
		if (appWizardId != null) {
			httpSession.setAttribute(APP_WIZARD_ID, appWizardId.toString());
			final Project project = projectService.getById(appWizardId.toString());
			final List<JSONObject> authorizations = getProjectAuthorizations(project);
			if (httpSession.getAttribute("resourceTypeAdded") != null) {
				String newResourcetype = httpSession.getAttribute("resourceTypeAdded").toString();
				if (newResourcetype.equals("ONTOLOGY")) {
					newResourcetype = "ENTITY";
				} else if (newResourcetype.equals("DATAFLOWINSTANCE")) {
					newResourcetype = "DATAFLOW";
				} else if (newResourcetype.equals("ONTOLOGYVIRTUALDATASOURCE")) {
					newResourcetype = "EXTERNAL DATABASE CONNECTION";
				}

				model.addAttribute("resourceTypeAdded", newResourcetype);
			}
			model.addAttribute("appWizardCreated", project);
			model.addAttribute("appWizardResources", authorizations.toString());
			model.addAttribute("resourceIdentificationAdded", httpSession.getAttribute("resourceIdentificationAdded"));
			model.addAttribute("resourceIdAdded", httpSession.getAttribute("resourceIdAdded"));
		}
		httpSession.removeAttribute("resourceTypeAdded");
		httpSession.removeAttribute("resourceIdentificationAdded");
		httpSession.removeAttribute("resourceIdAdded");
		httpSession.removeAttribute("resourceAppWizardId");

		return "project/createwizard";
	}

	private List<JSONObject> getProjectAuthorizations(Project project) {
		final List<JSONObject> authorizations = new ArrayList<JSONObject>();
		for (final ProjectResourceAccess resource : project.getProjectResourceAccesses()) {
			String resourceType = resource.getResource().getClass().getName()
					.substring(resource.getResource().getClass().getName().lastIndexOf('.') + 1).toUpperCase();
			if (resourceType.equals("ONTOLOGY")) {
				resourceType = "ENTITY";
			} else if (resourceType.equals("DATAFLOWINSTANCE")) {
				resourceType = "DATAFLOW";
			} else if (resourceType.equals("ONTOLOGYVIRTUALDATASOURCE")) {
				resourceType = "EXTERNAL DATABASE CONNECTION";
			}
			final JSONObject authorization = new JSONObject();
			if (resource.getAppRole() == null && resource.getAccess_all()) {
				authorization.put("role", "ALL");
			} else {
				authorization.put("role", resource.getAppRole().getName());
			}
			authorization.put("accessType", resource.getAccess());
			authorization.put("resourceType", resourceType);
			authorization.put("realm", resource.getProject().getApp().getIdentification());
			authorization.put("resource", resource.getResource().getIdentification());
			authorization.put("id", resource.getResource().getId());
			if (resourceType.equals("API")) {
				final Api api = apiService.getById(resource.getResource().getId());
				authorization.put("version", api.getNumversion());
			} else if (resourceType.equals("DATAMODEL")) {
				final DataModel dt = dataModelService.getDataModelById(resource.getResource().getId());
				authorization.put("version", dt.getVersion());
			}
			authorizations.add(authorization);
		}
		return authorizations;
	}

	@GetMapping("show/{id}")
	public String show(Model model, @PathVariable("id") String projectId) {
		if (!projectService.isUserInProject(utils.getUserId(), projectId) && !utils.isAdministrator()) {
			return ERROR_403;
		}

		httpSession.setAttribute(APP_ID, projectId);
		final Object docId = httpSession.getAttribute(DOC_ID);
		if (docId != null) {
			model.addAttribute(DOC_ID, docId);
		}
		final Project p = projectService.getById(projectId);
		final String creator = p.getUser().getUserId().toString();
		final boolean isCreator = creator.equals(utils.getUserId());
		List<DocumentationSearch> documentations = new ArrayList<DocumentationSearch>();
		final User user = userService.getUser(utils.getUserId());

		model.addAttribute("resourceTypes", projectService.sortResources(Resources.values()));
		model.addAttribute("urlsMap", getUrlsMap());
		model.addAttribute(PROJECT_OBJ_STR, p);
		model.addAttribute("userRole", utils.getRole());
		model.addAttribute("rootWWW", getWebProjectRootURL());
		model.addAttribute("gatewayUrl", cloudGatewayService.getGatewayUrl());

		model.addAttribute("reportTypes", Arrays.asList(ReportType.values()).stream()
				.filter(t -> !t.equals(ReportType.JRXML)).collect(Collectors.toList()));

		if (utils.getRole().equals("ROLE_ADMINISTRATOR") || isCreator || p.getUsersAppDeveloper().contains(user)) {

			documentations = documentationService.findDocumentationbyId(projectId, user);

			final Set<ProjectResourceAccess> pr = p.getProjectResourceAccesses();
			final Collection<List<ProjectResourceAccess>> prfil = pr.stream()
					.collect(Collectors.groupingBy(ProjectResourceAccess::getResource)).values();
			final List<ProjectResourceAccess> pra = new ArrayList<>();
			for (final List<ProjectResourceAccess> elem : prfil) {
				Boolean found = false;
				if (elem.size() > 1) {
					for (final ProjectResourceAccess praelem : elem) {
						if (praelem.getUser() != null && praelem.getUser().getUserId().equals(utils.getUserId())) {
							pra.add(praelem);
							found = true;
						}
					}
				}
				if (!found) {
					pra.add(elem.get(0));
				}
			}
			model.addAttribute("objResources", pra);
			model.addAttribute("objResources",
					projectService.getResourcesAccessesForUserAdminOrOwner(projectId, utils.getUserId()));

		} else {
			model.addAttribute("objResources", projectService.getResourcesAccessesForUser(p, utils.getUserId()));
		}

		model.addAttribute("documentations", documentations);

		return "project/show";
	}

	private String getWebProjectRootURL() {
		final String vertical_name = multitenancyService
				.getVerticalFromSchema(MultitenancyContextHolder.getVerticalSchema()).getName();
		if (vertical_name.equals(DEFAULT_VERTICAL)) {
			return rootWWW;

		} else {
			return rootWWW + vertical_name + "/";

		}
	}

	@PostMapping(value = { "/create", "/createwizard" })
	@PreAuthorize("@securityService.hasAnyRole('ROLE_DEVELOPER')")
	public String createProject(Model model, @Valid @ModelAttribute ProjectDTO projectObj,
			RedirectAttributes redirect) {
		projectObj.setUser(utils.getUserId());
		Project projectDb;
		try {
			projectService.createProject(projectObj);
			projectDb = projectService.getByName(projectObj.getIdentification());
			projectService.addUserToProject(projectDb.getUser().getUserId(), projectDb.getId());
			projectService.addUserAppDeveloperToProject(projectDb.getUser().getUserId(), projectDb.getId());
			populateUsertabData(model, projectDb.getId());
		} catch (final ProjectServiceException e) {
			log.debug("Cannot create project");
			utils.addRedirectException(e, redirect);
			return "redirect:/projects/selectcreate";
		}
		return REDIRECT_PROJ_EDIT + projectDb.getId();
	}

	@RequestMapping(value = "/{id}/getImage")
	public void showImg(@PathVariable("id") String id, HttpServletResponse response) {
		final byte[] buffer = projectService.getImgBytes(id);
		if (buffer.length > 0) {
			try (OutputStream output = response.getOutputStream();) {
				response.setContentLength(buffer.length);
				output.write(buffer);
			} catch (final Exception e) {
				log.error("showImg", e);
			}
		}
	}

	@GetMapping("update/{id}")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	public String update(Model model, @PathVariable("id") String id) throws Exception {
		if (!projectService.isUserAuthorized(id, utils.getUserId())) {
			return ERROR_403;
		}
		populateUsertabData(model, id);
		httpSession.setAttribute(APP_ID, id);
		model.addAttribute("projectTypes", Project.ProjectType.values());
		model.addAttribute("resourceTypes", projectService.sortResources(Resources.values()));
		model.addAttribute("urlsMap", getUrlsMap());

		if (httpSession.getAttribute("resourceTypeAdded") != null) {
			model.addAttribute("resourceTypeAdded", httpSession.getAttribute("resourceTypeAdded"));
			model.addAttribute("resourceIdentificationAdded", httpSession.getAttribute("resourceIdentificationAdded"));
		}
		httpSession.removeAttribute("resourceTypeAdded");
		httpSession.removeAttribute("resourceIdentificationAdded");
		model.addAttribute("reportTypes", Arrays.asList(ReportType.values()).stream()
				.filter(t -> !t.equals(ReportType.JRXML)).collect(Collectors.toList()));
		/*
		 * model.addAttribute(ResourcesInUseService.RESOURCEINUSE,
		 * resourcesInUseService.isInUse(id, utils.getUserId()));
		 * resourcesInUseService.put(id, utils.getUserId());
		 */
		httpSession.setAttribute(APP_ID, id);
		final Object docId = httpSession.getAttribute(DOC_ID);
		if (docId != null) {
			model.addAttribute(DOC_ID, docId);
		}
		List<DocumentationSearch> documentations = new ArrayList<DocumentationSearch>();
		final String creator = projectService.getById(id).getUser().getUserId().toString();
		final boolean isCreator = creator.equals(utils.getUserId());
		final Project project = projectService.getById(id);
		final User user = userService.getUser(utils.getUserId());
		if (utils.getRole().equals("ROLE_ADMINISTRATOR") || isCreator
				|| project.getUsersAppDeveloper().contains(user)) {

			final User sessionUser = userService.getUser(utils.getUserId());
			documentations = documentationService.findDocumentationbyId(id, sessionUser);

			final Set<ProjectResourceAccess> pr = project.getProjectResourceAccesses();
			final Collection<List<ProjectResourceAccess>> prfil = pr.stream()
					.collect(Collectors.groupingBy(ProjectResourceAccess::getResource)).values();
			final List<ProjectResourceAccess> pra = new ArrayList<>();
			for (final List<ProjectResourceAccess> elem : prfil) {
				Boolean found = false;
				if (elem.size() > 1) {
					for (final ProjectResourceAccess praelem : elem) {
						if (praelem.getUser() != null && praelem.getUser().getUserId().equals(utils.getUserId())) {
							pra.add(praelem);
							found = true;
						}
					}
				}
				if (!found) {
					pra.add(elem.get(0));
				}
			}
			model.addAttribute("objResources", pra);
			model.addAttribute("objResources",
					projectService.getResourcesAccessesForUserAdminOrOwner(id, utils.getUserId()));

		} else {
			Set<ProjectResourceAccess> resources = projectService.getResourcesAccessesForUser(id, utils.getUserId());
			model.addAttribute("objResources", resources);
		}
		final Configuration c = configurationService.getConfiguration(Type.VERSIONING, project.getIdentification(),
				null);
		if (c != null) {
			model.addAttribute("gitConfig", new YAMLMapper().readValue(c.getYmlConfig(), GitlabConfiguration.class));
			model.addAttribute("restoreTypes", RestorePlatformDTO.Restore.values());
		} else {
			model.addAttribute("gitConfig", new GitlabConfiguration());
		}
		model.addAttribute("isAllowedGitConfig", isCreator || utils.isAdministrator());
		model.addAttribute("documentations", documentations);
		model.addAttribute("classes", versioningBusinessService.getVersionableClases());

		if (model.asMap().containsKey(MESSAGE)) {
			model.addAttribute(MESSAGE, model.asMap().get(MESSAGE));
		}
		if (model.asMap().containsKey(INFO)) {
			model.addAttribute(INFO, model.asMap().get(INFO));
		}
		if (model.asMap().containsKey(EXECUTION_ID)) {
			model.addAttribute(EXECUTION_ID, model.asMap().get(EXECUTION_ID));
		}

		return "project/create";
	}

	@RequestMapping(value = "update/{id}", method = { RequestMethod.POST, RequestMethod.PUT })
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	public String updateProject(Model model, @Valid ProjectDTO project, @PathVariable("id") String id) {
		if (!projectService.isUserAuthorized(id, utils.getUserId())) {
			return ERROR_403;
		}
		/* resourcesInUseService.removeByUser(id, utils.getUserId()); */
		projectService.updateWithParameters(project);
		return REDIRECT_PROJ_LIST;
	}

	@PostMapping("setrealm")
	public String setRealm(Model model, @RequestParam("realm") String realmId,
			@RequestParam("project") String projectId, RedirectAttributes ra) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
			return ERROR_403;
		}
		try {
			projectService.setRealm(realmId, projectId);
		} catch (final AppServiceException e) {
			log.error("Can not set realm {} to project {}", realmId, projectId, e);
			utils.addRedirectException(e, ra);
		}
		populateUsertabData(model, projectId);
		return PROJ_FRAG_USERTAB;
	}

	@PostMapping("unsetrealm")
	public String unsetRealm(Model model, @RequestParam("realm") String realmId,
			@RequestParam("project") String projectId) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
			return ERROR_403;
		}
		projectService.unsetRealm(realmId, projectId);
		populateUsertabData(model, projectId);

		return PROJ_FRAG_USERTAB;
	}

	@PostMapping("adduser")
	public String addUser(Model model, @RequestParam("project") String projectId, @RequestParam("user") String userId) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
			return ERROR_403;
		}
		projectService.addUserToProject(userId, projectId);
		populateUsertabData(model, projectId);
		return PROJ_FRAG_USERTAB;
	}

	@PostMapping("removeuser")
	public String removeUser(Model model, @RequestParam("project") String projectId,
			@RequestParam("user") String userId) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
			return ERROR_403;
		}
		projectService.removeUserFromProject(userId, projectId);
		populateUsertabData(model, projectId);
		return PROJ_FRAG_USERTAB;
	}

	@PostMapping("addwebproject")
	public String addWebProject(Model model, @RequestParam("webProject") String webProjectId,
			@RequestParam("project") String projectId) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
			return ERROR_403;
		}
		projectService.addWebProject(webProjectId, projectId, utils.getUserId());
		populateWebProjectTabData(model, projectId);
		return "project/fragments/webprojects-tab";
	}

	@PostMapping("removewebproject")
	public String removeWebProject(Model model, @RequestParam("project") String projectId) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
			return ERROR_403;
		}
		projectService.removeWebProject(projectId);
		populateWebProjectTabData(model, projectId);
		return "project/fragments/webprojects-tab";
	}

	@GetMapping("resources")
	public String getResources(Model model, @RequestParam("identification") String identification,
			@RequestParam("type") Resources resource, @RequestParam("project") String projectId,
			@RequestParam("state") String state) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())
				&& !projectService.isUserInProject(utils.getUserId(), projectId)) {
			return ERROR_403;
		}

		model.addAttribute("resourcesMatch", getAllResourcesDTO3(identification, resource, projectId, state));

		populateResourcesModal(model, projectId, resource);
		return "project/fragments/resources-modal";
	}

	@GetMapping("associated")
	public String getAssociated(Model model, @RequestParam("resourceId") String resourceId,
			@RequestParam("type") String resource, @RequestParam("project") String projectId) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())
				&& !projectService.isUserInProject(utils.getUserId(), projectId)) {
			return ERROR_403;
		}

		JSONArray elementsJson = new JSONArray();
		switch (resource) {
		case "GADGETDATASOURCE":
			elementsJson = new JSONArray(datasourceService.getElementsAssociated(resourceId));
			break;
		case "GADGET":
			elementsJson = new JSONArray(gadgetService.getElementsAssociated(resourceId));
			break;
		case "DASHBOARD":
			elementsJson = new JSONArray(dashboardService.getElementsAssociated(resourceId));
			break;
		case "ONTOLOGY":
			elementsJson = new JSONArray(ontologyService.getElementsAssociated(resourceId));
			break;
		default:
			break;
		}

		final List<ProjectResourceDTO> elements = new ArrayList<>();

		for (int i = 0; i < elementsJson.length(); i++) {
			final ProjectResourceDTO element = new ProjectResourceDTO();
			final JSONObject elementJson = elementsJson.getJSONObject(i);
			element.setId(elementJson.get("id").toString());
			element.setIdentification(elementJson.get("identification").toString());
			element.setType(elementJson.get("type").toString());
			elements.add(element);
		}

		model.addAttribute(ACCESSES, ResourceAccessType.values());
		model.addAttribute("elements", elements);
		return "project/fragments/elements-associated-modal";
	}

	@GetMapping("authorizations")
	public String authorizationsTab(Model model, @RequestParam("project") String projectId) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())
				&& !projectService.isUserInProject(utils.getUserId(), projectId)) {
			return ERROR_403;
		}
		model.addAttribute(PROJECT_OBJ_STR, projectService.getById(projectId));
		model.addAttribute("urlsMap", getUrlsMap());
		return PROJ_FRAG_RESTAB;
	}

	@PostMapping("authorizations/ALL")
	public ResponseEntity<?> getAutorizationALL(Model model,
			@RequestBody @Valid ProjectResourceAccessDTO authorization) {
		return new ResponseEntity<>(
				resourceService.getAutorizationALL(authorization.getResource(), authorization.getProject()),
				HttpStatus.OK);

	}

	@PostMapping("authorizations")
	@Transactional
	public String insertAuthorization(Model model, @RequestBody @Valid ProjectResourceAccessDTO authorization) {
		if (!projectService.isUserAuthorized(authorization.getProject(), utils.getUserId())
				&& !resourceService.isUserAuthorized(utils.getUserId(), authorization.getResource())) {
			return ERROR_403;
		}
		if (log.isDebugEnabled()) {
			log.debug("New request for access for user {} with permission {} to resource {} in project {}",
					authorization.getAuthorizing(), authorization.getAccess().name(), authorization.getResource(),
					authorization.getProject());
		}
		Project project = projectService.getById(authorization.getProject());
		project = resourceService.insertAuthorization(project, authorization);
		model.addAttribute("urlsMap", getUrlsMap());
		model.addAttribute(PROJECT_OBJ_STR, project);
		return PROJ_FRAG_RESTAB;
	}

	@PostMapping("authorizationsAssociated")
	@Transactional
	public String insertAuthorizationAssociated(Model model,
			@RequestBody @Valid List<ProjectResourceAccessDTO> authorizations) {
		if (authorizations.size() > 0) {
			Project project = projectService.getById(authorizations.iterator().next().getProject());
			for (final ProjectResourceAccessDTO authorization : authorizations) {
				if (projectService.isUserAuthorized(authorization.getProject(), utils.getUserId())
						|| resourceService.isUserAuthorized(utils.getUserId(), authorization.getResource())) {
					project = resourceService.insertAuthorization(project, authorization);
				}
			}
			model.addAttribute(PROJECT_OBJ_STR, project);
			model.addAttribute("urlsMap", getUrlsMap());
		}
		return PROJ_FRAG_RESTAB;
	}

	@DeleteMapping("authorizations")
	public String deleteAuthorization(Model model, @RequestParam("id") String id,
			@RequestParam("project") String projectId) {

		try {
			resourceService.removeAuthorization(id, projectId, utils.getUserId());
		} catch (final Exception e) {
			return ERROR_403;
		}
		model.addAttribute(PROJECT_OBJ_STR, projectService.getById(projectId));
		model.addAttribute("urlsMap", getUrlsMap());
		return PROJ_FRAG_RESTAB;
	}

	@DeleteMapping("authorizations/all")
	public String deleteAllAuthorization(Model model, @RequestParam("id") String id,
			@RequestParam("idsArray") String idsStringArray) {

		try {
			final List<String> idsArray = new ArrayList<String>(Arrays.asList(idsStringArray.split(",")));
			for (final String idAuth : idsArray) {
				resourceService.removeAuthorization(idAuth, id, utils.getUserId());
			}
		} catch (final Exception e) {
			return ERROR_403;
		}
		model.addAttribute(PROJECT_OBJ_STR, projectService.getById(id));
		model.addAttribute("urlsMap", getUrlsMap());
		return PROJ_FRAG_RESTAB;
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@DeleteMapping("{id}")
	public String delete(Model model, @PathVariable("id") String projectId, RedirectAttributes ra) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
			return ERROR_403;
		}
		try {
			projectService.deleteProject(projectId);
		} catch (final Exception e) {
			utils.addRedirectException(e, ra);
		}
		return list(model);
	}

	private void populateUsertabData(Model model, String projectId) {
		final Project project = projectService.getById(projectId);
		final List<ProjectUserDTO> membersAppDeveloper = projectService.getProjectMembersAppDeveloper(project.getId());
		final List<ProjectUserDTO> members = projectService.getProjectMembers(project.getId());
		model.addAttribute("members_appDeveloper", membersAppDeveloper);
		model.addAttribute("members", members);
		model.addAttribute("realms", projectService.getAvailableRealmsForUser(utils.getUserId()));
		model.addAttribute(ACCESSES, ResourceAccessType.values());
		List<User> users;
		if (userService.getAllActiveUsers().stream().filter(u -> !u.isAdmin()).collect(Collectors.toList())
				.size() < MAX_USERS_COMBO_BOX || MAX_USERS_COMBO_BOX == 0) {
			users = userService.getAllActiveUsers().stream().filter(u -> !u.isAdmin()).collect(Collectors.toList());
		} else {
			users = new ArrayList<>();
		}
		model.addAttribute("users", users);
		model.addAttribute("webprojects",
				webprojectService.getWebProjectsWithDescriptionAndIdentification(utils.getUserId(), "", ""));
		model.addAttribute(PROJECT_OBJ_STR, project);
	}

	private void populateResourcesModal(Model model, String projectId, Resources type) {
		final Project project = projectService.getById(projectId);
		List<ProjectUserDTO> members = projectService.getProjectMembers(project.getId());
		final List<ProjectUserDTO> membersAppDeveloper = projectService.getProjectMembersAppDeveloper(project.getId());
		if (type.name().equals(Resources.DATAFLOW.name()) || type.name().equals(Resources.NOTEBOOK.name())) {
			members = members.stream().filter(m -> userService.isUserAnalytics(userService.getUser(m.getUserId())))
					.collect(Collectors.toList());
		}
		model.addAttribute("resourceTypes", projectService.sortResources(Resources.values()));
		model.addAttribute("resourceTypes", Resources.values());
		model.addAttribute(ACCESSES, ResourceAccessType.values());
		model.addAttribute(PROJECT_OBJ_STR, project);
		model.addAttribute("members", members);
		model.addAttribute("members_appDeveloper", membersAppDeveloper);
		if (project.getApp() != null) {
			model.addAttribute("roles", projectService.getProjectRoles(projectId));
		}
	}

	private void populateWebProjectTabData(Model model, String projectId) {
		final Project project = projectService.getById(projectId);
		model.addAttribute("webprojects",
				webprojectService.getWebProjectsWithDescriptionAndIdentification(utils.getUserId(), "", ""));
		model.addAttribute(PROJECT_OBJ_STR, project);

	}

	private List<ProjectResourceDTO> getAllResourcesDTO2(String identification, Resources type) {

		String type_resource;
		if (type.name().equals("DATAFLOW")) {
			type_resource = "PIPELINE";
		} else {
			type_resource = type.name();
		}
		final Collection<OPResource> resources2 = resourceService.getResourcesByType(utils.getUserId(), type_resource);

		if (type_resource.equals("API")) {
			return resources2.stream()
					.filter(r -> r.getIdentification().toLowerCase().contains(identification.toLowerCase()))
					.sorted(Comparator.comparing(r -> r.getIdentification().toLowerCase()))
					.map(r -> ProjectResourceDTO.builder().id(r.getId())
							.identification(r.getIdentification() + " - V" + ((Api) r).getNumversion())
							.type(r.getClass().getSimpleName()).build())
					.collect(Collectors.toList());
		} else if (type_resource.equals("CONFIGURATION")) {
			return resources2.stream()
					.filter(r -> (r.getIdentification().toLowerCase().contains(identification.toLowerCase())
							&& ((Configuration) r).getType().equals(Configuration.Type.EXTERNAL_CONFIG)))
					.sorted(Comparator.comparing(r -> r.getIdentification().toLowerCase()))
					.map(r -> ProjectResourceDTO.builder().id(r.getId()).identification(r.getIdentification())
							.type(r.getClass().getSimpleName()).build())
					.collect(Collectors.toList());
		} else if (type_resource.equals("DATAMODEL")) {
			return resources2.stream()
					.filter(r -> r.getIdentification().toLowerCase().contains(identification.toLowerCase()))
					.map(r -> ProjectResourceDTO.builder().id(r.getId())
							.identification(r.getIdentification() + " - V" + ((DataModel) r).getVersion())
							.type(r.getClass().getSimpleName()).build())
					.collect(Collectors.toList());
		} else {
			return resources2.stream()
					.filter(r -> r.getIdentification().toLowerCase().contains(identification.toLowerCase()))
					.filter(r -> !(r instanceof Microservice)
							|| (r instanceof Microservice && ((Microservice) r).isActive()))
					.sorted(Comparator.comparing(r -> r.getIdentification().toLowerCase()))
					.map(r -> ProjectResourceDTO.builder().id(r.getId()).identification(r.getIdentification())
							.type(r.getClass().getSimpleName()).build())
					.collect(Collectors.toList());
		}
	}

	private List<ProjectResourceDTO> getAllResourcesDTO3(String identification, Resources type, String ProjectId,
			String state) {

		String type_resource;
		if (type.name().equals("DATAFLOW")) {
			type_resource = "PIPELINE";
		} else {
			type_resource = type.name();
		}
		final Collection<OPResource> resources3 = resourceService.getResourcesByType(utils.getUserId(), type_resource);
		final List<String> resourcesIdAssigned = resourceService.getResourcesByProjectId(ProjectId);
		List<ProjectResourceDTO> resourcesfinal;
		if (type_resource.equals("API")) {
			resourcesfinal = resources3.stream()
					.filter(r -> r.getIdentification().toLowerCase().contains(identification.toLowerCase()))
					.sorted(Comparator.comparing(r -> r.getIdentification().toLowerCase()))
					.map(r -> ProjectResourceDTO.builder().id(r.getId())
							.identification(r.getIdentification() + " - V" + ((Api) r).getNumversion())
							.type(r.getClass().getSimpleName()).isAssigned(resourcesIdAssigned.contains(r.getId()))
							.build())
					.collect(Collectors.toList());
		}else if(type_resource.equals("DATAMODEL")) {
				resourcesfinal = resources3.stream()
						.filter(r -> r.getIdentification().toLowerCase().contains(identification.toLowerCase()))
						.sorted(Comparator.comparing(r -> r.getIdentification().toLowerCase()))
						.map(r -> ProjectResourceDTO.builder().id(r.getId())
								.identification(r.getIdentification() + " - V" + ((DataModel) r).getVersion())
								.type(r.getClass().getSimpleName()).isAssigned(resourcesIdAssigned.contains(r.getId()))
								.build())
						.collect(Collectors.toList());
		} else if (type_resource.equals("CONFIGURATION")) {
			resourcesfinal = resources3.stream()
					.filter(r -> (r.getIdentification().toLowerCase().contains(identification.toLowerCase())
							&& ((Configuration) r).getType().equals(Configuration.Type.EXTERNAL_CONFIG)))
					.sorted(Comparator.comparing(r -> r.getIdentification().toLowerCase()))
					.map(r -> ProjectResourceDTO.builder().id(r.getId()).identification(r.getIdentification())
							.type(r.getClass().getSimpleName()).isAssigned(resourcesIdAssigned.contains(r.getId()))
							.build())
					.collect(Collectors.toList());
		} else {
			resourcesfinal = resources3.stream()
					.filter(r -> r.getIdentification().toLowerCase().contains(identification.toLowerCase()))
					.filter(r -> !(r instanceof Microservice)
							|| (r instanceof Microservice && ((Microservice) r).isActive()))
					.sorted(Comparator.comparing(r -> r.getIdentification().toLowerCase()))
					.map(r -> ProjectResourceDTO.builder().id(r.getId()).identification(r.getIdentification())
							.type(r.getClass().getSimpleName()).isAssigned(resourcesIdAssigned.contains(r.getId()))
							.build())
					.collect(Collectors.toList());
		}

		if (state.equals("assigned")) {
			resourcesfinal = resourcesfinal.stream().filter(r -> r.getIsAssigned()).collect(Collectors.toList());
		} else if (state.equals("noAssigned")) {
			resourcesfinal = resourcesfinal.stream().filter(r -> !r.getIsAssigned()).collect(Collectors.toList());
		}
		return resourcesfinal;

	}

	private Map<String, String> getUrlsMap() {
		final Map<String, String> urls = new HashMap<>();
		urls.put(Resources.API.name(), "apimanager");
		urls.put(Resources.CLIENTPLATFORM.name(), "devices");
		urls.put(Resources.BINARYFILE.name(), "files");
		urls.put(Resources.DASHBOARD.name(), "dashboards");
		urls.put(Resources.GADGET.name(), "gadgets");
		urls.put(Resources.DIGITALTWIN.name(), "digitaltwins");
		urls.put(Resources.DIGITALTWINTEMPLATE.name(), "digitaltwintemplates");
		urls.put(Resources.FLOWDOMAIN.name(), "flows");
		urls.put(Resources.NOTEBOOK.name(), "notebooks");
		urls.put(Resources.ONTOLOGY.name(), "ontologies");
		urls.put(Resources.DATAFLOW.name(), "dataflow");
		urls.put(Resources.GADGETDATASOURCE.name(), "datasources");
		urls.put(Resources.ONTOLOGYVIRTUALDATASOURCE.name(), "virtualdatasources");
		urls.put(Resources.CONFIGURATION.name(), "configurations");
		urls.put(Resources.GADGETTEMPLATE.name(), "gadgettemplates");
		urls.put(Resources.REPORT.name(), "reports");
		urls.put(Resources.FORM.name(), "forms");
		urls.put(Resources.VIRTUALBUCKET.name(), "virtualbuckets");
		urls.put(Resources.MICROSERVICE.name(), "microservices");
		urls.put(Resources.BPMDIAGRAM.name(), "bpm/bpm-diagram");
		urls.put(Resources.MAILBOX.name(), "mailbox");
		urls.put(Resources.INTERNATIONALIZATION.name(), "internationalizations");
		urls.put(Resources.DATAMODEL.name(), "datamodels");
		return urls;
	}

	@PostMapping("adduserAppDeveloper")
	public String adduserAppDeveloper(Model model, @RequestParam("project") String projectId,
			@RequestParam("user") String userId) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
			return ERROR_403;
		}
		projectService.addUserAppDeveloperToProject(userId, projectId);
		populateUsertabData(model, projectId);
		return PROJ_FRAG_USERAPPDEVELOPER;
	}

	@PostMapping("removeuserAppDeveloper")
	public String removeuserAppDeveloper(Model model, @RequestParam("project") String projectId,
			@RequestParam("user") String userId) {
		if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
			return ERROR_403;
		}
		projectService.removeUserAppDeveloperFromProject(userId, projectId);
		populateUsertabData(model, projectId);
		return PROJ_FRAG_USERAPPDEVELOPER;
	}

	@PostMapping("git-config")
	public String gitConfigPost(@ModelAttribute GitlabConfiguration gitConfig,
			@RequestParam(name = "createGit", required = false, defaultValue = "false") Boolean createGit,
			@RequestParam String projectId, RedirectAttributes ra, HttpServletRequest req) {
		try {
			if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
				return ERROR_403;
			}
			final String projectName = projectService.getProjectName(projectId);
			RestoreReport report = new RestoreReport();
			report.setExecutionId(UUID.randomUUID().toString());
			report.setVerticalSchema(MultitenancyContextHolder.getVerticalSchema());
			report.setTenantName(MultitenancyContextHolder.getTenantName());
			versioningBusinessService.createGitConfiguration(gitConfig, createGit, projectName);
			report = projectService.setProjectVersioningResources(report, gitConfig, projectId);
			versioningBusinessService.createProjectVersion(gitConfig, report, projectName,
					Project.VERSIONING_DIR_PREFIX + projectName, null);
			ra.addFlashAttribute(EXECUTION_ID, report.getExecutionId());
		} catch (final Exception e) {
			log.error("Could not create git project ", e);
			ra.addFlashAttribute(MESSAGE, "Could not create git project " + e.getMessage());
		}
		return REDIRECT_PROJ_EDIT + projectId;
	}

	@PostMapping("generate-version")
	public String generateVersion(@RequestParam(name = "tagName", required = true) String tagName,
			@RequestParam String projectId, RedirectAttributes ra, HttpServletRequest req) {
		try {
			if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
				return ERROR_403;
			}
			final String projectName = projectService.getProjectName(projectId);
			final Configuration c = configurationService.getConfiguration(Type.VERSIONING, projectName, null);
			if (c != null) {
				RestoreReport report = new RestoreReport();
				report.setExecutionId(UUID.randomUUID().toString());
				report.setVerticalSchema(MultitenancyContextHolder.getVerticalSchema());
				report.setTenantName(MultitenancyContextHolder.getTenantName());
				final GitlabConfiguration gitConfig = new YAMLMapper().readValue(c.getYmlConfig(),
						GitlabConfiguration.class);
				report = projectService.setProjectVersioningResources(report, gitConfig, projectId);

				versioningBusinessService.createProjectVersion(gitConfig, report, projectName,
						Project.VERSIONING_DIR_PREFIX + projectName, tagName);
				ra.addFlashAttribute(EXECUTION_ID, report.getExecutionId());
			} else {
				log.warn("No git configuration found on project");
				ra.addFlashAttribute(MESSAGE, "No git configuration found on project");
			}
		} catch (final Exception e) {
			log.error("Could not create git project ", e);
			ra.addFlashAttribute(MESSAGE, "Could not create git project " + e.getMessage());
		}
		return REDIRECT_PROJ_EDIT + projectId;
	}

	@PostMapping("restore-version")
	public String restoreVersion(@RequestParam(name = "tagBranchName", required = true) String tagBranchName,
			@RequestParam(name = "restoreType", required = true) RestorePlatformDTO.Restore restoreType,
			@RequestParam String projectId, RedirectAttributes ra, HttpServletRequest req) {
		try {
			if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
				return ERROR_403;
			}
			final String projectName = projectService.getProjectName(projectId);
			final Configuration c = configurationService.getConfiguration(Type.VERSIONING, projectName, null);
			if (c != null) {
				final RestoreReport report = new RestoreReport();
				report.setExecutionId(UUID.randomUUID().toString());
				report.setVerticalSchema(MultitenancyContextHolder.getVerticalSchema());
				report.setTenantName(MultitenancyContextHolder.getTenantName());
				final GitlabConfiguration gitConfig = new YAMLMapper().readValue(c.getYmlConfig(),
						GitlabConfiguration.class);
				versioningBusinessService.restoreProjectVersion(report, gitConfig,
						Project.VERSIONING_DIR_PREFIX + projectName, restoreType, tagBranchName);
				ra.addFlashAttribute(EXECUTION_ID, report.getExecutionId());
			} else {
				log.warn("No git configuration found on project");
				ra.addFlashAttribute(MESSAGE, "No git configuration found on project");
			}

		} catch (final Exception e) {
			log.error("Could not create git project ", e);
			ra.addFlashAttribute(MESSAGE, "Could not create git project " + e.getMessage());
		}
		return REDIRECT_PROJ_EDIT + projectId;
	}

	@DeleteMapping("git-config")
	public ResponseEntity<?> deleteGitConfig(@RequestParam String projectId, RedirectAttributes ra,
			HttpServletRequest req) {
		try {
			if (!projectService.isUserAuthorized(projectId, utils.getUserId())) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
			}
			versioningBusinessService.removeGitConfiguration(projectService.getProjectName(projectId));
		} catch (final Exception e) {
			log.error("Could not create git project ", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
		}
		return ResponseEntity.status(HttpStatus.OK).build();
	}

	@GetMapping("restore/resource/{class}")
	public String restoreResourceGetEntites(@PathVariable("class") String clazz,
			@RequestParam("projectId") String projectId, Model model) {
		final Collection<Versionable<AuditableEntity>> versionables = projectService.getVersionablesInProject(projectId,
				clazz);
		model.addAttribute("versionables", versionables);
		return "project/fragments/git-versioning-restore-resource :: #versionables";
	}

	@GetMapping("restore/resource/{id}/commits")
	public String commitsForEntity(@PathVariable("id") String id, @RequestParam("class") String clazz,
			@RequestParam("projectId") String projectId, Model model) {
		final Versionable<?> versionable = versioningBusinessService.findById(id, clazz);
		try {
			final String projectName = projectService.getProjectName(projectId);
			final Configuration c = configurationService.getConfiguration(Type.VERSIONING, projectName, null);
			if (c != null) {
				final GitlabConfiguration gitConfig = new YAMLMapper().readValue(c.getYmlConfig(),
						GitlabConfiguration.class);
				final List<CommitWrapper> commits = versioningBusinessService.getCommitsForVersionable(gitConfig,
						versionable, Project.VERSIONING_DIR_PREFIX + projectName);
				model.addAttribute("commits", commits);
			}
		} catch (final Exception e) {
			model.addAttribute("commits", new ArrayList<>());
		}

		return "project/fragments/git-versioning-restore-resource :: #commits";
	}

	@GetMapping("restore/resource/{id}/commit/{commitId}/file-content")
	public ResponseEntity<String> fileContent(@PathVariable("id") Object id, @PathVariable("commitId") String commitId,
			@RequestParam("class") String clazz,
			@RequestParam(required = false, defaultValue = "false", value = "isFilePath") Boolean isFilePath,
			@RequestParam(required = false, value = "filePath") String filePath,
			@RequestParam("projectId") String projectId) {
		String fileContent;
		final String projectName = projectService.getProjectName(projectId);
		final Configuration c = configurationService.getConfiguration(Type.VERSIONING, projectName, null);
		if (c != null) {
			try {
				final GitlabConfiguration gitConfig = new YAMLMapper().readValue(c.getYmlConfig(),
						GitlabConfiguration.class);
				versioningBusinessService.initializeGitDirForProject(gitConfig,
						Project.VERSIONING_DIR_PREFIX + projectName, true, false);
				if (!isFilePath) {
					fileContent = versioningBusinessService.getFileContent(Project.VERSIONING_DIR_PREFIX + projectName,
							versioningBusinessService.findById(id, clazz), commitId);
					return ResponseEntity.ok().body(fileContent);
				}
			} catch (final Exception e) {
				log.error("Error while getting file content", e);
				return ResponseEntity.internalServerError().build();
			}
		}
		return ResponseEntity.ok().build();
	}

	@PostMapping("restore/resource")
	public ResponseEntity<RestoreReport> restoreFile(@RequestBody RestoreRequestDTO restoreRequest,
			@RequestParam("projectId") String projectId) {
		restoreRequest.setUserId(utils.getUserId());
		RestoreReport report = new RestoreReport();
		final String projectName = projectService.getProjectName(projectId);
		final Configuration c = configurationService.getConfiguration(Type.VERSIONING, projectName, null);
		if (c != null) {
			try {
				final GitlabConfiguration gitConfig = new YAMLMapper().readValue(c.getYmlConfig(),
						GitlabConfiguration.class);
				report = versioningBusinessService.restoreFile(restoreRequest, report,
						Project.VERSIONING_DIR_PREFIX + projectName, gitConfig);
				if (report.getErrors().isEmpty()) {
					report.setResultMessage(
							"Restored resource with id " + restoreRequest.getEntityId() + " from commit "
									+ restoreRequest.getCommitId() + " file name " + restoreRequest.getFileName());
					return ResponseEntity.ok(report);
				} else {
					report.setResultMessage("Error restoring resource with id " + restoreRequest.getEntityId()
							+ " from commit " + restoreRequest.getCommitId() + " file name "
							+ restoreRequest.getFileName() + "\nErrors are: " + String.join(";", report.getErrors()));
					return new ResponseEntity<>(report, HttpStatus.INTERNAL_SERVER_ERROR);
				}
			} catch (final Exception e) {
				log.error("Error while restoring resource", e);
				if (report.getErrors().isEmpty()) {
					report.setResultMessage("Error restoring resource with id " + restoreRequest.getEntityId()
							+ " from commit " + restoreRequest.getCommitId() + " file name "
							+ restoreRequest.getFileName() + "\n" + VersioningException.processErrorMessageToFront(e));
					return new ResponseEntity<>(report, HttpStatus.INTERNAL_SERVER_ERROR);
				} else {
					report.setResultMessage("Error restoring resource with id " + restoreRequest.getEntityId()
							+ " from commit " + restoreRequest.getCommitId() + " file name "
							+ restoreRequest.getFileName() + "\nErrors are: " + String.join(";", report.getErrors())
							+ "\n" + VersioningException.processErrorMessageToFront(e));
					return new ResponseEntity<>(report, HttpStatus.INTERNAL_SERVER_ERROR);
				}
			}
		}
		return ResponseEntity.ok().build();

	}

}
