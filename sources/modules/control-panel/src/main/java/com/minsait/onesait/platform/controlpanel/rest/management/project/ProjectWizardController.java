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
package com.minsait.onesait.platform.controlpanel.rest.management.project;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.minsait.onesait.platform.commons.ActiveProfileDetector;
import com.minsait.onesait.platform.commons.git.GitConfigDTO;
import com.minsait.onesait.platform.config.components.Urls;
import com.minsait.onesait.platform.config.model.Api;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.services.apimanager.ApiManagerService;
import com.minsait.onesait.platform.config.services.app.AppService;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.config.services.internationalization.InternationalizationService;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.project.ProjectResourceDTO;
import com.minsait.onesait.platform.config.services.project.ProjectService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.config.services.webproject.WebProjectDTO;
import com.minsait.onesait.platform.config.services.webproject.WebProjectService;
import com.minsait.onesait.platform.controlpanel.services.project.MicroservicesGitlabRestServiceImpl;
import com.minsait.onesait.platform.git.GitlabException;

import freemarker.cache.ClassTemplateLoader;
import freemarker.cache.TemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Hidden
@RestController
@RequestMapping("api/projects/wizard")
@Slf4j
public class ProjectWizardController {

	@Autowired
	private ProjectService projectService;
	@Autowired
	private AppService appService;
	@Autowired
	private UserService userService;
	@Autowired
	private WebProjectService webProjectService;
	@Autowired
	private OPResourceService resourceService;	
	@Autowired
	private InternationalizationService internationalizationS;
	@Autowired
	private ConfigurationService configurationService;
	@Autowired
	private ApiManagerService apiService;;
	@Autowired
	private ActiveProfileDetector profileDetector;
	@Autowired
	private MicroservicesGitlabRestServiceImpl msGitService;

	private static final String ERROR_REALM_NOT_FOUND = "Invalid input data: Realm not found";
	private static final String ERROR_REALM_IN_PROJECT = "Invalid input data: There is realm already asigned to project";
	private static final String ERROR_RESOURCES_IN_PROJECT = "There are resources still attached to users in the project";

	@Operation(summary = "Associate realm to a project")
	@PostMapping(value = "/{project}/realm/{realm}")
	public ResponseEntity<?> addRealmToProject(
			 @PathVariable("project") String projectId,
			@PathVariable("realm") String realmId) {

		try {

			if (projectService.getByName(projectId) == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}
			
			String created = "";

			if (appService.getAppByIdentification(realmId) == null) {
				created = ERROR_REALM_NOT_FOUND;
			} else if (projectService.getByName(projectId).getApp() != null) {
				created = ERROR_REALM_IN_PROJECT;
			} else if (!projectService.getByName(projectId).getProjectResourceAccesses().isEmpty()) {
				created = ERROR_RESOURCES_IN_PROJECT;
			} else {
				projectService.setRealm(realmId, projectService.getByName(projectId).getId());
				created = "OK";
			}

			JSONObject responseInfo = new JSONObject();
			responseInfo.put(realmId, created);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
	
	@Operation(summary = "Associate web project to a project")
	@PostMapping(value = "/{project}/webproject/{webproject}/user/{username}")
	public ResponseEntity<?> addWebProjectToProject(
			 @PathVariable("project") String projectId,
			@PathVariable("webproject") String webprojectId, @PathVariable("username") String username) {
		try {

			if (projectService.getByName(projectId) == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}
			if (userService.getUser(username) == null) {
				return new ResponseEntity<>(String.format("User not found with username %s", username),
						HttpStatus.BAD_REQUEST);
			}
			
			String created = "";
			
			if (webProjectService.getWebProjectById(webprojectId, username) == null) {
				created = ERROR_REALM_NOT_FOUND;
			} else if (projectService.getByName(projectId).getApp() != null) {
				created = ERROR_REALM_IN_PROJECT;
			} else if (!projectService.getByName(projectId).getProjectResourceAccesses().isEmpty()) {
				created = ERROR_RESOURCES_IN_PROJECT;
			} else {
				projectService.addWebProject(webprojectId, projectId, username);
				created = "OK";
			}

			JSONObject responseInfo = new JSONObject();
			responseInfo.put(webprojectId, created);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
	
	
	@Operation(summary = "Get all resources")
	@GetMapping(value = "/resources")
	public ResponseEntity<?> getAllResources(@RequestParam(name="username", required = false) String username) {
		/* APIS, 
		 * BINARY FILES
		 * CLIENT PLATFORM
		 * CONFIGURATION
		 * DATAFLOWS
		 * DASHBOARDS
		 * DIGITAL TWIN DEVICES
		 * ENTITY
		 * EXTERNAL DATABASE CONNECTIONS
		 * FLOW DOMAINS
		 * GADGETS
		 * GADGETS DATASOURCES
		 * GADGETS TEMPLATES
		 * NOTEBOOKS
		 * REPORTS
		 * FORMS
		 * MICROSERVICES
		 * BPMDIAGRAM
		*/
		List<ProjectResourceDTO> resources = new ArrayList<ProjectResourceDTO>();
		
		if(username != null) {
			resources = resourceService.getResourcesByUser(username);
		} else {
			resources = resourceService.getResourcesByUser(SecurityContextHolder.getContext().getAuthentication().getName());
		} 
		resources.sort(Comparator.comparing(ProjectResourceDTO::getType));
		return new ResponseEntity<>(resources, HttpStatus.OK);
	}

	@Operation(summary = "Create Web Project")
	@PostMapping(value = "/{project}/webproject/create")
	public ResponseEntity<?> addWebProjectToProject(@PathVariable("project") String projectId, 
			@Parameter(description= "Web App info", required = true) @RequestBody @Valid WebAppInfoDTO webAppInfo){
		try {
			
			if (projectService.getByName(projectId) == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}
			
			String username = SecurityContextHolder.getContext().getAuthentication().getName();
			createInternationalization(projectId, webAppInfo.getMenuInfo(), username);
			
			createCentralizedConfiguration(projectId, webAppInfo, username);
			
			createWebProyect(projectId, username, webAppInfo.getSelectedRealm(), webAppInfo.getGitConfig());
			
			JSONObject responseInfo = new JSONObject();
			responseInfo.put("webApp", "OK");
			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (Exception exception) {
			log.error("Error creating webproject", exception);
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}		
	}
	
	@Operation(summary = "Create Web Project")
	@GetMapping(value = "/{project}/authorizations")
	private ResponseEntity<?> getProjectAuthorizations(@PathVariable("project") String projectId) {
		List<JSONObject> authorizations = new ArrayList<JSONObject>();
		for(ProjectResourceAccess resource : projectService.getByName(projectId).getProjectResourceAccesses()) {
			String resourceType = resource.getResource().getClass().getName().substring(resource.getResource().getClass().getName().lastIndexOf('.') + 1).toUpperCase();
			if(resourceType.equals("ONTOLOGY")) {
				resourceType = "ENTITY";
			} else if(resourceType.equals("DATAFLOWINSTANCE")) {
				resourceType = "DATAFLOW";
			} else if(resourceType.equals("ONTOLOGYVIRTUALDATASOURCE")) {
				resourceType = "EXTERNAL DATABASE CONNECTION";
			}
			JSONObject authorization = new JSONObject();
			if(resource.getAppRole() == null && resource.getAccess_all()!= null && resource.getAccess_all()) {
				authorization.put("role", "ALL");
			} else {
				authorization.put("role", resource.getAppRole().getName());
			}	
			authorization.put("accessType", resource.getAccess());
			authorization.put("resourceType", resourceType);
			authorization.put("realm", resource.getProject().getApp().getIdentification());
			authorization.put("resource", resource.getResource().getIdentification());
			authorization.put("id", resource.getResource().getId());
			if(resourceType.equals("API")) {
				Api api = apiService.getById(resource.getResource().getId());
				authorization.put("version", api.getNumversion());
			} 
			authorizations.add(authorization);
		}
		return new ResponseEntity<>(authorizations.toString(), HttpStatus.OK);
	}
	
	private void createInternationalization(String projectId, MenuInfoDTO menuInfo, String username) {

		Map<String, Object> templateMap = new HashMap<>();
		Configuration configuration = prepareConfiguration();
		
		List<MenuElementDTO> listEntradaMenu = menuInfo.getMenuElements();

		HashMap<String, JSONObject> listEntraEn = new HashMap<String, JSONObject>();
		HashMap<String, JSONObject> listEntraEs = new HashMap<String, JSONObject>();
		for (MenuElementDTO entradaMenu : listEntradaMenu) {
			List<ResourceLanguageDTO> listIntEntradaMenu = entradaMenu.getLanguages();
			
			for (ResourceLanguageDTO intern : listIntEntradaMenu) {
				JSONObject obj = new JSONObject();
				obj.put("oname", entradaMenu.getIdResource());
				obj.put("ovalue", intern.getValue());
				
				if (intern.getLanguage().toLowerCase().equals("en")) {
					listEntraEn.put(entradaMenu.getIdResource(), obj);
				} else {
					listEntraEs.put(entradaMenu.getIdResource(), obj);
				}
			}
		}

		templateMap.put("listEntraEn", listEntraEn.values());
		templateMap.put("listEntraEs", listEntraEs.values());
		try {
			Template template = configuration.getTemplate("internationalization.ftlh");
			StringWriter stringWriter = new StringWriter();
			template.process(templateMap, stringWriter);
			
			//InstallHelper createInternationalization template.process jsoni18n
			JSONObject body = new JSONObject();
			body.put("identification", projectId + "_i18n");
			body.put("description", projectId + " internationalizations");
			body.put("jsoni18n", stringWriter.toString());
			body.put("public", true);
			
			//Primero borrar si existe?
			try {
				internationalizationS.deleteInternationalizationByIdentification(projectId+ "_i18n", username);
			} catch(Exception e) {
				//No existe o error al eliminar
			}
			internationalizationS.createNewInternationalization(body.toString(), username, true);

		} catch (IOException | TemplateException e) {
			throw new RuntimeException(e);
		}
	}
	
	private void createCentralizedConfiguration(String projectId, WebAppInfoDTO webAppInfo, String username) {
		Map<String, Object> templateMap = new HashMap<>();
		Configuration configuration = prepareConfiguration();
		
		templateMap.put("realmId", projectId + "_realm");
		templateMap.put("secret", projectId + "_secret");
		templateMap.put("title", projectId);
		templateMap.put("i18n", projectId + "_i18n");
		templateMap.put("project", projectId);
		templateMap.put("suite", "");
		templateMap.put("product", "");
		
		List<NavigationAllowed> listNavigationAllowed = generateNavigationAlloweds(webAppInfo.getMenuInfo());
		List<Navigation> listNavigation = generateNavigation(webAppInfo.getMenuInfo());

		if(listNavigation.size()>0) {
			templateMap.put("initialNavigationType", listNavigation.get(0).getType());
			templateMap.put("initialNavigationId", listNavigation.get(0).getIdentification());
		}
		
		templateMap.put("navigationAlloweds", listNavigationAllowed);
		templateMap.put("navigations", listNavigation);

		try {
			Template template = configuration.getTemplate("centralizedConf.ftlh");
			StringWriter stringWriter = new StringWriter();
			template.process(templateMap, stringWriter);
			//InstallHelper createCentralizedConfiguration template.process
			JSONObject body = new JSONObject();
			body.put("identification", projectId + "_configuration");
			body.put("username", username);
			body.put("type", "EXTERNAL_CONFIG");
			body.put("description", "oneops centralized configuration");
			body.put("environment", "default");
			body.put("ymlConfig", stringWriter.toString());
			
			try {
				configurationService.deleteConfigurationByIdentification(projectId+ "_configuration");
			} catch(Exception e) {
				//no existe o error al borrar
			}
			configurationService.createConfiguration(body);

		} catch (IOException | TemplateException e) {
			throw new RuntimeException(e);
		}
	}

	public void createWebProyect(String projectId, String username, String selectedRealm, GitConfigDTO gitConfig) {
		Map<String, Object> templateMap = new HashMap<>();
		Configuration configuration = prepareConfiguration();
		
        Urls urls = configurationService.getEndpointsUrls(profileDetector.getActiveProfile());
        String onesaitPlatformHost = urls.getDomain().getBase();
            
		try {
			Template template = configuration.getTemplate("env.ftlh");
			StringWriter stringWriter = new StringWriter();
			templateMap.put("application", projectId);
			templateMap.put("project", projectId + "_app");
			templateMap.put("platform", onesaitPlatformHost);
			templateMap.put("i18n", projectId + "_i18n");
			templateMap.put("configuration", projectId + "_configuration");
			templateMap.put("keycloakrealmid", selectedRealm);
			templateMap.put("keycloakclientid", username);
			templateMap.put("theme", projectId + "_theme");
			template.process(templateMap, stringWriter);
			
			String idGitProyect = createNewGitlabProject(gitConfig);

			uploadFilesToRepository(projectId, idGitProyect, stringWriter, gitConfig);
		} catch (Exception e) {
			log.error("Error", e);
			if(!e.getMessage().contains("{\"message\":{\"project_namespace.name\":[\"has already been taken\"],\"name\":[\"has already been taken\"],\"path\":[\"has already been taken\"]}}")) {
				throw new RuntimeException(e);
			}
		}
		
		//Crear op webproject
		String url = gitConfig.getGitUrl();
		String webUrl;
		if(url.endsWith("/")) {
			webUrl = url.concat(gitConfig.getGitUser()).concat("/").concat(gitConfig.getGitProject());
		} else {
			webUrl = url.concat("/").concat(gitConfig.getGitUser()).concat("/").concat(gitConfig.getGitProject());
		}
		try {
			WebProjectDTO wp = webProjectService.getWebProjectByName(gitConfig.getGitProject(), username);
			webProjectService.deleteWebProjectById(wp.getId(), username);
		} catch(Exception e) {
			//No existe o error al eliminar
		}
		WebProjectDTO webproject = new WebProjectDTO();
		webproject.setGitToken(gitConfig.getGitToken());
		webproject.setGitUrl(webUrl);
		webproject.setIdentification(gitConfig.getGitProject());
		webproject.setDescription("Web project associated with the " + projectId + " application");
		webproject.setMainFile("index.html");
		webproject.setNpm(true);
		webproject.setTargetDirectory("dist");
		webproject.setRunCommand("build");
		webProjectService.createWebProject(webproject, username);
		
		projectService.addWebProject(webProjectService.getWebProjectByName(gitConfig.getGitProject(), username).getId(), projectService.getByName(projectId).getId(), username);
		
	}
	
	// Genera un listado con los permisos del menu por rol
	private List<NavigationAllowed> generateNavigationAlloweds(MenuInfoDTO webApp) {
		List<NavigationAllowed> listNavAllowed = new ArrayList<NavigationAllowed>();
		HashMap<String, HashMap<String, String>> hash = new HashMap<String, HashMap<String, String>>();
		List<MenuElementDTO> listEntradaMenu = webApp.getMenuElements();
		for (MenuElementDTO entradaMenu : listEntradaMenu) {
			List<String> rolesMenu = entradaMenu.getRoles();
			for (String rol : rolesMenu) {
				if (hash.containsKey(rol)) {
					hash.get(rol).put(entradaMenu.getIdResource(), entradaMenu.getIdResource());
				} else {
					HashMap<String, String> hashComp = new HashMap<String, String>();
					hashComp.put(entradaMenu.getIdResource(), entradaMenu.getIdResource());
					hash.put(rol, hashComp);
				}
			}
		}

		for (Map.Entry<String, HashMap<String, String>> set : hash.entrySet()) {
			NavigationAllowed nav = new NavigationAllowed();
			nav.setRole(set.getKey());
			nav.setComponents("\"" + String.join("\",\"", set.getValue().keySet()) + "\"");
			listNavAllowed.add(nav);
		}
		return listNavAllowed;
	}
	
	// genera un listado con las entradas del menú definidas
	private List<Navigation> generateNavigation(MenuInfoDTO webApp) {
		List<Navigation> navList = new ArrayList<Navigation>();
		List<MenuElementDTO> listEntradaMenu = webApp.getMenuElements();
		List<MenuElementDTO> arr = new ArrayList<>(listEntradaMenu);
		Collections.sort(arr, (o1, o2) -> o1.getMenuPosition() - o2.getMenuPosition());
		for (MenuElementDTO entradaMenu : arr) {
			Navigation nav = new Navigation();
			if (entradaMenu.getType().equals("DASHBOARD")) {
				nav.setComponentIdOrdashboardId("dashboardId");
				nav.setPath("/dashboard/" + entradaMenu.getIdResource());
				nav.setType("dashboard");
				nav.setIcon(entradaMenu.getIcon());
				nav.setIdentification(entradaMenu.getIdResource());
				navList.add(nav);
			} else if(entradaMenu.getType().equals("FORM")) {
				nav.setComponentIdOrdashboardId("componentId");
				nav.setPath("/form/" + entradaMenu.getIdResource());
				nav.setType("component");
				nav.setIcon(entradaMenu.getIcon());
				nav.setIdentification(entradaMenu.getIdResource());
				navList.add(nav);
			}
			
		}
		return navList;
	}
		
	// Invoca al api de gitlab para generar un nuevo proyecto con el nombre del
		// servicio
	private String createNewGitlabProject(GitConfigDTO gitConfig) throws GitlabException {
				try {
			final JsonNode result = msGitService.createProject(gitConfig.getGitUrl(), gitConfig.getGitToken(),
					gitConfig.getGitProject(), -1, true);
			return result.get("id").toString();
		} catch (final Exception e) {
			log.error("Error creating project in Git", e);
			throw new GitlabException(e.getMessage());
		}
		
	}
		
	// Genera las invoca un commit al repositorio de gitlab para subir los ficheros
	private void uploadFilesToRepository(String identificador, String idGitProyect, StringWriter stringWriter,
			GitConfigDTO gitConfig) throws IOException, GitlabException {
		JSONObject body = new JSONObject();
		body.put("branch", "master");
		body.put("commit_message", "first files upload");
		body.put("actions", getWebAppZip(identificador, stringWriter));
		String url = gitConfig.getGitUrl();
		if (url.endsWith("/")) {
			url = url.substring(0, url.length() - 1);
		}
		msGitService.commitChanges(url, gitConfig.getGitToken(), idGitProyect, body.toString(), true);
					
	}
	
	// Este método genera las acciones de create por cada fichero, recuperando el
	// contenido del zip de recursos y añadiendo los ficheros del entorno
	private JSONArray getWebAppZip(String identificador, StringWriter stringWriter)
			throws IOException {

		JSONArray array = new JSONArray();
		String fileZip = "src/main/resources/app-wizard/webapp.zip";
		ZipInputStream zis = new ZipInputStream(new FileInputStream(fileZip));
		ZipEntry zipEntry = zis.getNextEntry();
		while (zipEntry != null) {
			if (!zipEntry.isDirectory()) {
				JSONObject obj = new JSONObject();
				obj.put("action", "create");
				obj.put("file_path", "webapp/" + zipEntry.getName());
				obj.put("content", Base64.getEncoder().encodeToString(zis.readAllBytes()));
				obj.put("encoding", "base64");
				array.put(obj);
			}
			zipEntry = zis.getNextEntry();
		}
		zis.closeEntry();
		zis.close();
		JSONObject local = new JSONObject();
		local.put("action", "create");
		local.put("file_path", "webapp/.env.development.local");
		local.put("content", stringWriter.toString());
		array.put(local);
		JSONObject prod = new JSONObject();
		prod.put("action", "create");
		prod.put("file_path", "webapp/.env.production");
		prod.put("content", stringWriter.toString());
		array.put(prod);
		return array;
	}
		
	private Configuration prepareConfiguration() {
		Configuration configuration = new Configuration(Configuration.VERSION_2_3_23);
		configuration.setDefaultEncoding("UTF-8");
		configuration.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
		configuration.setLogTemplateExceptions(false);
		
		TemplateLoader templateLoader = new ClassTemplateLoader(getClass(), "/app-wizard");
		configuration.setTemplateLoader(templateLoader);
		return configuration;
	}
}