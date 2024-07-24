/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2023 SPAIN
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
package com.minsait.onesait.platform.controlpanel.controller.documentation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.validation.Valid;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.business.services.crud.CrudService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationApiService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationBpmsService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationDashboardService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationDataFlowService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationDiagramService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationDigitalClientService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationDigitalTwinService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationEntityService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationFlowsService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationGadgetService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationGadgetTemplateService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationNotebookService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationReportService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationRulesService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationServerlessService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationViewerService;
import com.minsait.onesait.platform.business.services.documentation.DocumentationWebProjectService;
import com.minsait.onesait.platform.business.services.documentation.dto.ApiDTO;
import com.minsait.onesait.platform.business.services.documentation.dto.ApplicationsDTO;
import com.minsait.onesait.platform.business.services.documentation.dto.BPMsInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.DashboardsInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.DataFlowsInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.DigitalClientsInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.DigitalTwinDevicesInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.DocumentationSaveDTO;
import com.minsait.onesait.platform.business.services.documentation.dto.DocumentationSearch;
import com.minsait.onesait.platform.business.services.documentation.dto.DocumentationSelectionDTO;
import com.minsait.onesait.platform.business.services.documentation.dto.ElementsToDocumentRequestDTO;
import com.minsait.onesait.platform.business.services.documentation.dto.EntitiesInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.FlowDomainsInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.GISInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.GadgetTemplatesInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.GadgetsInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.NotebooksInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.ReportsInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.RulesInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.ServerlessInfo;
import com.minsait.onesait.platform.business.services.documentation.dto.WebProjectsInfo;
import com.minsait.onesait.platform.config.model.ApiOperation;
import com.minsait.onesait.platform.config.model.ApiOperation.Type;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.WebProject;
import com.minsait.onesait.platform.config.services.documentation.TemplateDocumentation;
import com.minsait.onesait.platform.config.services.ontology.OntologyService;
import com.minsait.onesait.platform.config.services.project.ProjectService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.config.services.webproject.WebProjectDTO;
import com.minsait.onesait.platform.config.services.webproject.WebProjectService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.router.service.app.service.RouterService;

import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/documentation")
public class DocumentationController {

	private final String PLATFORM_DOCUMENTATION = "PlatformDocumentation";

	@Value("${onesaitplatform.document.generate.files.path}")
	private String path;

	@Autowired
	private TemplateDocumentation templateDocumentation;

	@Autowired
	private DocumentationEntityService documentationEntityService;

	@Autowired
	private WebProjectService webProjectService;

	@Autowired
	private DocumentationApiService documentationApiService;

	@Autowired
	private DocumentationNotebookService documentationNotebookService;

	@Autowired
	private DocumentationService documentationService;

	@Autowired
	private DocumentationDiagramService documentationDiagramService;

	@Autowired
	private DocumentationDataFlowService documentationDataFlowService;

	@Autowired
	private DocumentationServerlessService documentationServerlessService;

	@Autowired
	private ProjectService projectService;

	@Autowired
	private AppWebUtils utils;

	@Autowired
	@Lazy
	private UserService userService;

	@Autowired
	private DocumentationDigitalTwinService documentationDigitalTwinService;

	@Autowired
	private DocumentationDashboardService documentationDashboardService;

	@Autowired
	private DocumentationFlowsService documentationFlowsService;

	@Autowired
	private DocumentationDigitalClientService documentationDigitalClientService;

	@Autowired
	private DocumentationReportService documentationReportService;

	@Autowired
	private DocumentationRulesService documentationRulesService;

	@Autowired
	private DocumentationBpmsService documentationBpmsService;

	@Autowired
	private DocumentationViewerService documentationViewerService;

	@Autowired
	private DocumentationWebProjectService documentationWebProjectService;

	@Autowired
	private DocumentationGadgetService documentationGadgetService;

	@Autowired
	private DocumentationGadgetTemplateService documentationGadgetTemplateService;

	@Autowired
	private OntologyService ontologyService;

	@Autowired
	private CrudService crudService;
	
	final String ONTOLOGY_PLATFORMDOCUMENTATION = "PlatformDocumentation";
	
	final String ADMIN_USER = "administrator";
	
	final String ONTOLOGY_JSON_SCHEMA = "documentationOntologySchema/OntologySchema_Documentation.json";

	@Autowired
	@Qualifier("routerServiceImpl")
	private RouterService routerService;

	class ModuleExample {

		public int id;
		public String identification;

		ModuleExample(int id, String name) {
			this.id = id;
			this.identification = name;
		}

	}

	@GetMapping("generate/document-list/{id}/resume-list")
	public String conceptResumeList(Model model, @PathVariable("id") String projectId) {
		final User sessionUser = userService.getUser(utils.getUserId());
		String userId = sessionUser.getUserId();

		List<DocumentationSelectionDTO> documentationSelectionList = documentationService.getResources(projectId,
				userId);
		model.addAttribute("modulesDocu", documentationSelectionList);
		model.addAttribute("idproject", projectId);
		ModuleExample[] arr;
		arr = new ModuleExample[15];
		model.addAttribute("modulesExample", arr);
		return "documentation/generate-documentation/documentationResume";
	}

	@DeleteMapping("/deleteById/{id}")
	public @ResponseBody String deleteDocumentationById(@PathVariable("id") String oid) {
		try {
			return crudService.processQuery("", PLATFORM_DOCUMENTATION, ApiOperation.Type.DELETE, "", oid,
					utils.getUserId());
		} catch (final Exception e) {
			return null;
		}
	}

	@GetMapping("generate/document-list/{modeType}/{id}")
	public String generateApplicationDocuments(Model model, @PathVariable("id") String projectId,
			@PathVariable("modeType") String modeType) {
		final User sessionUser = userService.getUser(utils.getUserId());
		String userId = sessionUser.getUserId();

		List<DocumentationSelectionDTO> documentationSelectionList = documentationService.getResources(projectId,
				userId);
		model.addAttribute("modulesDocu", documentationSelectionList);
		model.addAttribute("idproject", projectId);
		model.addAttribute("modeType", modeType);
		return "documentation/generate-documentation/appDocumentList";
	}

	@GetMapping("generate/application-list")
	public String generateApplicationList(Model model) {
		final User sessionUser = userService.getUser(utils.getUserId());

		List<Project> allProject = documentationService.getAllProject();
		List<ApplicationsDTO> applicationList = documentationService.getApplicationDto(allProject, sessionUser);
		String modeType = "application";
		model.addAttribute("modeType", modeType);
		model.addAttribute("applications", applicationList);
		return "documentation/generate-documentation/appList";
	}

	@GetMapping("generate/concept-list")
	public String generateConceptList(Model model) {

		final User sessionUser = userService.getUser(utils.getUserId());
		String modeType = "concept";
		List<DocumentationSelectionDTO> conceptItems = new ArrayList<DocumentationSelectionDTO>();

		if (sessionUser.getUserId().equals("administrator") || sessionUser.getUserId().equals("developer")
				|| sessionUser.getUserId().equals("analytics")) {
			conceptItems = documentationService.getConceptItems(sessionUser);
		}
		model.addAttribute("modeType", modeType);
		model.addAttribute("modulesDocu", conceptItems);
		model.addAttribute("idproject", utils.getUserId());

		return "documentation/generate-documentation/appDocumentList";
	}

	@GetMapping("generate")
	public String chooseMode(Model model) {

		return "documentation/generate-documentation/chooseMode";
	}
	
	@GetMapping("my-documents")
	public String getApplicationList(Model model) {
		
		final User sessionUser = userService.getUser(utils.getUserId());
		Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,
				sessionUser.getUserId());
		
		if (ontology == null) {
			
			User admin = userService.getUser(ADMIN_USER);
			
			ontology = new Ontology();
			ontology.setId(ONTOLOGY_PLATFORMDOCUMENTATION);
			ontology.setIdentification(ONTOLOGY_PLATFORMDOCUMENTATION);
			ontology.setJsonSchema(templateDocumentation.loadFromResources(ONTOLOGY_JSON_SCHEMA));
			ontology.setDescription("Ontology used to store the saved documentation results");
			ontology.setActive(true);
			ontology.setPublic(true);
			ontology.setUser(admin);
			ontologyService.createOntology(ontology, null);			
		}

		String documentationString = crudService.processQuery("SELECT * FROM PlatformDocumentation", ontology.getId(),
				ApiOperation.Type.GET, "", "", sessionUser.getUserId());

		JSONArray documentationArray = new JSONArray(documentationString);
		List<DocumentationSearch> documentationSearchList = new ArrayList<DocumentationSearch>();

		for (int i = 0; i < documentationArray.length(); i++) {

			try {
				JSONObject jsonObject = documentationArray.getJSONObject(i);

				if (jsonObject.has("PlatformDocumentation")) {

					DocumentationSearch documentationSearch = new DocumentationSearch();

					JSONObject documentationJson = new JSONObject(
							jsonObject.getJSONObject("PlatformDocumentation").toString());

					Project project = projectService.getById(documentationJson.getString("project"));

					JSONObject id = new JSONObject(jsonObject.get("_id").toString());

					if (project != null) {
						documentationSearch.setProjectId(documentationJson.getString("project"));
						documentationSearch.setProjectIdentification(project.getIdentification());
					} else {
						documentationSearch.setProjectId(documentationJson.getString("user"));
						documentationSearch.setProjectIdentification("-");
					}
					documentationSearch.setId(id.get("$oid").toString());
					documentationSearch.setIdentification(documentationJson.get("identification").toString());
					documentationSearch.setDate(documentationJson.get("date").toString());
					documentationSearch.setOwner(documentationJson.get("user").toString());
					documentationSearchList.add(documentationSearch);
				}

			} catch (Exception e) {
				log.error("Error: " + e);
			}
		}

		model.addAttribute("documentations", documentationSearchList);

		return "documentation/list";
	}

	@GetMapping("/project/{projectId}")
	public String getProjectResources(Model model, @PathVariable("projectId") String projectId) {

		final User sessionUser = userService.getUser(utils.getUserId());
		String userId = sessionUser.getUserId();
		List<DocumentationSelectionDTO> documentationSelectionList = documentationService.getResources(projectId,
				userId);
		model.addAttribute("resources", documentationSelectionList);

		return "documentation/prueba";
	}

	@PostMapping("/save")
	public ResponseEntity<String> downloadDocumentation(@Valid DocumentationSaveDTO documentationSave) {

		JSONObject objectBody = new JSONObject();
		JSONObject objectDocumentation = new JSONObject(documentationSave.getDocumentationData());
		objectBody.put("documentation", objectDocumentation);

		final User sessionUser = userService.getUser(utils.getUserId());
		objectBody.put("user", sessionUser.getUserId());

		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		Date date = new Date();
		objectBody.put("date", format.format(date));

		objectBody.put("project", documentationSave.getProjectId());

		objectBody.put("identification", documentationSave.getIdentification());

		final ApiOperation.Type method = Type.POST;

		JSONObject platformDocumentation = new JSONObject();
		platformDocumentation.put("PlatformDocumentation", objectBody);

		String response = crudService.processQuery("", PLATFORM_DOCUMENTATION, method, platformDocumentation.toString(2), "",
				sessionUser.getUserId());
		return new ResponseEntity<String>(response.toString(), HttpStatus.OK);
	}

	@GetMapping("generate/document-list/comparation/{id1}/{id2}")
	public String compareDocumentation(Model model, @PathVariable("id1") String id1, @PathVariable("id2") String id2) {

		final User sessionUser = userService.getUser(utils.getUserId());

		JSONObject documentation1 = new JSONObject();
		JSONObject documentation2 = new JSONObject();
		String projectId = null;
		String date1 = null;
		String date2 = null;

		Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,
				sessionUser.getUserId());
		String documentationString = crudService.processQuery("SELECT * FROM PlatformDocumentation", ontology.getId(),
				ApiOperation.Type.GET, "", "", sessionUser.getUserId());
		JSONArray documentationArray = new JSONArray(documentationString);

		for (int i = 0; i < documentationArray.length(); i++) {

			JSONObject jsonObject = documentationArray.getJSONObject(i);
			if (jsonObject.has("PlatformDocumentation")) {
				JSONObject documentationJson = new JSONObject(
						jsonObject.getJSONObject("PlatformDocumentation").toString());

				projectId = documentationJson.getString("project");
				JSONObject idJSON = new JSONObject(jsonObject.get("_id").toString());
				if (idJSON.get("$oid").toString().equals(id1)) {
					documentation1 = documentationJson;
					date1 = documentationJson.getString("date");

				} else if (idJSON.get("$oid").toString().equals(id2)) {
					documentation2 = documentationJson;
					date2 = documentationJson.getString("date");
				}

				if (date1 != null && date2 != null) {
					int result = date1.compareTo(date2);
					if (result > 0) {
						JSONObject documentationCopy = documentation1;
						documentation1 = documentation2;
						documentation2 = documentationCopy;

					}
				}
			}
		}

		if (documentation1 != null && documentation2 != null && projectId != null) {

			model.addAttribute("idproject", projectId);
			model.addAttribute("modeType", "compare");
			model.addAttribute("JSONMapper", null);
			model.addAttribute("Diagram", null);

			model.addAttribute("entities", documentationEntityService.getEntityComparation(documentation2,
					documentation1, sessionUser, projectId));
			model.addAttribute("APIs",
					documentationApiService.getApisComparations(documentation2, documentation1, sessionUser));
			model.addAttribute("digitalClients",
					documentationDigitalClientService.getDigitalClientsComparations(documentation2, documentation1));
			model.addAttribute("gadgets",
					documentationGadgetService.getGadgetComparation(documentation2, documentation1, sessionUser));
			model.addAttribute("gadgetTemplates", documentationGadgetTemplateService
					.getGadgetTemplateComparation(documentation2, documentation1, sessionUser));
			model.addAttribute("dashboards",
					documentationDashboardService.getDashboardComparation(documentation2, documentation1, sessionUser));
			model.addAttribute("serverless", null);
			model.addAttribute("dataFlows",
					documentationDataFlowService.getDataFlowComparation(documentation2, documentation1));
			model.addAttribute("digitalTwins", documentationDigitalTwinService.getDigitalTwinComparation(documentation2,
					documentation1, sessionUser));
			model.addAttribute("flows", documentationFlowsService.getFlowComparation(documentation2, documentation1));
			model.addAttribute("notebooks",
					documentationNotebookService.getNotebookComparation(documentation2, documentation1));
			model.addAttribute("reports",
					documentationReportService.getReportComparation(documentation2, documentation1));
			model.addAttribute("rules", documentationRulesService.getRulesComparation(documentation2, documentation1));
			model.addAttribute("bpms", documentationBpmsService.getBpmsComparation(documentation2, documentation1));
			if (projectId.equals("administrator") || projectId.equals("developer") || projectId.equals("analytics")) {
				model.addAttribute("serverless",
						documentationServerlessService.getServerlessComparation(documentation2, documentation1));
			}
			model.addAttribute("GISInfo",
					documentationViewerService.getViewerComparation(documentation2, documentation1, sessionUser));
			model.addAttribute("webProjects", documentationWebProjectService.getWebProjectComparation(documentation2,
					documentation1, sessionUser));
		}

		return "documentation/generate-documentation/documentationResume";
	}

	@GetMapping("my-documents/view/{documentationId}")
	private String getDocumentationById(Model model, @PathVariable("documentationId") String id) {

		final User sessionUser = userService.getUser(utils.getUserId());

		Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,
				sessionUser.getUserId());
		String documentationString = crudService.processQuery("SELECT * FROM PlatformDocumentation", ontology.getId(),
				ApiOperation.Type.GET, "", "", sessionUser.getUserId());

		JSONArray documentationArray = new JSONArray(documentationString);

		for (int i = 0; i < documentationArray.length(); i++) {

			try {
				JSONObject jsonObject = documentationArray.getJSONObject(i);

				if (jsonObject.has("PlatformDocumentation")) {

					JSONObject documentationJson = new JSONObject(
							jsonObject.getJSONObject("PlatformDocumentation").toString());
					JSONObject idJSON = new JSONObject(jsonObject.get("_id").toString());

					if (idJSON.get("$oid").toString().equals(id)) {

						JSONObject documentation = new JSONObject(documentationJson.get("documentation").toString());
						JSONArray resource = new JSONArray(documentation.getJSONArray("resource").toString());

						for (int i2 = 0; i2 < resource.length(); i2++) {
							JSONObject item = resource.getJSONObject(i2);
							String itemString = item.toString();
							ObjectMapper mapper = new ObjectMapper();

							if (itemString.startsWith("{\"entities\"")) {
								String jsonToDTO = item.getJSONObject("entities").toString();
								EntitiesInfo entities = mapper.readValue(jsonToDTO, EntitiesInfo.class);
								model.addAttribute("entities", entities);
							} else if (itemString.startsWith("{\"apis\"")) {
								String jsonToDTO = item.getJSONObject("apis").toString();
								ApiDTO apis = mapper.readValue(jsonToDTO, ApiDTO.class);
								model.addAttribute("APIs", apis);
							} else if (itemString.startsWith("{\"digitalClient\"")) {
								String jsonToDTO = item.getJSONObject("digitalClient").toString();
								DigitalClientsInfo digitalClients = mapper.readValue(jsonToDTO,
										DigitalClientsInfo.class);
								model.addAttribute("digitalClients", digitalClients);
							} else if (itemString.startsWith("{\"dataFlow\"")) {
								String jsonToDTO = item.getJSONObject("dataFlow").toString();
								DataFlowsInfo dataFlows = mapper.readValue(jsonToDTO, DataFlowsInfo.class);
								model.addAttribute("dataFlows", dataFlows);
							} else if (itemString.startsWith("{\"dashboard\"")) {
								String jsonToDTO = item.getJSONObject("dashboard").toString();
								DashboardsInfo dashboard = mapper.readValue(jsonToDTO, DashboardsInfo.class);
								model.addAttribute("dashboards", dashboard);
							} else if (itemString.startsWith("{\"digitalTwin\"")) {
								String jsonToDTO = item.getJSONObject("digitalTwin").toString();
								DigitalTwinDevicesInfo digitalTwin = mapper.readValue(jsonToDTO,
										DigitalTwinDevicesInfo.class);
								model.addAttribute("digitalTwins", digitalTwin);
							} else if (itemString.startsWith("{\"flows\"")) {
								String jsonToDTO = item.getJSONObject("flows").toString();
								FlowDomainsInfo flowDomain = mapper.readValue(jsonToDTO, FlowDomainsInfo.class);
								model.addAttribute("flows", flowDomain);
							} else if (itemString.startsWith("{\"notebooks\"")) {
								String jsonToDTO = item.getJSONObject("notebooks").toString();
								NotebooksInfo notebook = mapper.readValue(jsonToDTO, NotebooksInfo.class);
								model.addAttribute("notebooks", notebook);
							} else if (itemString.startsWith("{\"reports\"")) {
								String jsonToDTO = item.getJSONObject("reports").toString();
								ReportsInfo report = mapper.readValue(jsonToDTO, ReportsInfo.class);
								model.addAttribute("reports", report);
							} else if (itemString.startsWith("{\"rules\"")) {
								String jsonToDTO = item.getJSONObject("rules").toString();
								RulesInfo rules = mapper.readValue(jsonToDTO, RulesInfo.class);
								model.addAttribute("rules", rules);
							} else if (itemString.startsWith("{\"bpms\"")) {
								String jsonToDTO = item.getJSONObject("bpms").toString();
								BPMsInfo bpms = mapper.readValue(jsonToDTO, BPMsInfo.class);
								model.addAttribute("bpms", bpms);
							} else if (itemString.startsWith("{\"gadget\"")) {
								String jsonToDTO = item.getJSONObject("gadget").toString();
								GadgetsInfo gadget = mapper.readValue(jsonToDTO, GadgetsInfo.class);
								model.addAttribute("gadgets", gadget);
							} else if (itemString.startsWith("{\"gadgetTemplate\"")) {
								String jsonToDTO = item.getJSONObject("gadgetTemplate").toString();
								GadgetTemplatesInfo gadgetTemplate = mapper.readValue(jsonToDTO,
										GadgetTemplatesInfo.class);
								model.addAttribute("gadgetTemplates", gadgetTemplate);
							} else if (itemString.startsWith("{\"serverless\"")) {
								String jsonToDTO = item.getJSONObject("serverless").toString();
								ServerlessInfo serverless = mapper.readValue(jsonToDTO, ServerlessInfo.class);
								model.addAttribute("serverless", serverless);
							} else if (itemString.startsWith("{\"viewer\"")) {
								String jsonToDTO = item.getJSONObject("viewer").toString();
								GISInfo viewer = mapper.readValue(jsonToDTO, GISInfo.class);
								model.addAttribute("GISInfo", viewer);
							} else if (itemString.startsWith("{\"webProject\"")) {
								String jsonToDTO = item.getJSONObject("webProject").toString();
								WebProjectsInfo webProject = mapper.readValue(jsonToDTO, WebProjectsInfo.class);
								model.addAttribute("webProjects", webProject);
							} else if (itemString.startsWith("{\"diagram\"")) {
								JSONArray array = item.getJSONArray("diagram");
								model.addAttribute("Diagram", array.toString());
							}

						}
						model.addAttribute("JSONMapper", documentationArray);
						model.addAttribute("modeType", "documentationList");
						model.addAttribute("idproject", documentationJson.getString("project"));
						model.addAttribute("documentationName", documentationJson.getString("identification"));
					}
				}

			} catch (Exception e) {
				log.error("Error: " + e);
			}
		}

		return "documentation/generate-documentation/documentationResume";

	}

	@PostMapping("generate/document-resume/{modeType}/{id}")
	public String getResourcesList(Model model, @RequestParam String data, @PathVariable("id") String projectId,
			@PathVariable("modeType") String modeType) {

		try {
			ObjectMapper mapper = new ObjectMapper();

			ElementsToDocumentRequestDTO elementsToDocumentRequest;

			elementsToDocumentRequest = mapper.readValue(data, ElementsToDocumentRequestDTO.class);

			final User sessionUser = userService.getUser(utils.getUserId());
			String userId = sessionUser.getId().toString();

			List<String> apisIdentification = elementsToDocumentRequest.getApis();
			ApiDTO apis = documentationApiService.getApiData(apisIdentification, sessionUser);

			List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<DocumentationSelectionDTO>();
			if (modeType.equals("application")) {
				documentationSelectionList = documentationService.getSpecificResources(projectId, userId);

			}
			List<String> entitiesIdentification = elementsToDocumentRequest.getEntities();

			EntitiesInfo entities = documentationEntityService.getEntityData(entitiesIdentification, sessionUser,
					documentationSelectionList);
			// ------------------------- modulos y sus respectivos nombres------------------

			DigitalClientsInfo digitalClients = new DigitalClientsInfo();
			List<String> digitalClientsId = elementsToDocumentRequest.getDigitalClients();
			digitalClients = documentationDigitalClientService.getDigitalClients(digitalClientsId);

			DataFlowsInfo dataFlow = new DataFlowsInfo();
			List<String> dataFlowId = elementsToDocumentRequest.getDataflows();
			dataFlow = documentationDataFlowService.getDataFlow(dataFlowId);

			DashboardsInfo dashboard = new DashboardsInfo();
			List<String> dashboardId = elementsToDocumentRequest.getDashboards();
			dashboard = documentationDashboardService.getDashboardInfo(dashboardId, userId);

			GadgetsInfo gadgets = new GadgetsInfo();
			List<String> gadgetsId = elementsToDocumentRequest.getGadgets();
			gadgets = documentationGadgetService.getGadgetsInfo(gadgetsId, userId, sessionUser);

			DigitalTwinDevicesInfo digitalTwin = new DigitalTwinDevicesInfo();
			List<String> digitalTwinId = elementsToDocumentRequest.getDigitalTwins();
			digitalTwin = documentationDigitalTwinService.getDigitalTwinInfo(digitalTwinId, sessionUser);

			FlowDomainsInfo flows = new FlowDomainsInfo();
			List<String> flowsId = elementsToDocumentRequest.getFlows();
			flows = documentationFlowsService.getFlowInfo(flowsId);

			NotebooksInfo notebooks = new NotebooksInfo();
			List<String> notebookIds = elementsToDocumentRequest.getNotebook();
			notebooks = documentationNotebookService.getNotebooksInfo(notebookIds, userId);

			ReportsInfo reports = new ReportsInfo();
			List<String> reportId = elementsToDocumentRequest.getReports();
			reports = documentationReportService.getReportInfo(reportId);

			RulesInfo rules = new RulesInfo();
			List<String> rulesId = elementsToDocumentRequest.getRules();
			rules = documentationRulesService.getRulesInfo(rulesId);

			GISInfo viewer = new GISInfo();
			List<String> viewerId = elementsToDocumentRequest.getVisoresGIS();
			viewer = documentationViewerService.getViewerInfo(viewerId, userId);

			GadgetTemplatesInfo gadgetTemplates = new GadgetTemplatesInfo();
			List<String> gadgetsTemplatetId = elementsToDocumentRequest.getGadgetTemplates();
			gadgetTemplates = documentationGadgetTemplateService.getGadgetTemplateInfo(gadgetsTemplatetId, userId,
					sessionUser);

			BPMsInfo bpms = new BPMsInfo();
			List<String> bpmsId = elementsToDocumentRequest.getBpms();
			bpms = documentationBpmsService.getBpmInfo(bpmsId, userId);

			ServerlessInfo serverless = new ServerlessInfo();
			if (modeType.equals("concept")) {

				List<String> serverlessId = elementsToDocumentRequest.getServerless();
				if(serverlessId!=null) {
					serverless = documentationServerlessService.getServerlessInfo(serverlessId);
				}
			}

			WebProjectsInfo webProjects = new WebProjectsInfo();

			List<String> webProjectIdList = elementsToDocumentRequest.getWebProject();
			if (modeType.equals("application")) {
				WebProject webProject = projectService.getById(projectId).getWebProject();

				List<String> webProjectId = new ArrayList<String>();
				if (webProject != null) {
					if (webProjectIdList.contains(webProject.getId())) {
						webProjectId.add(webProject.getId());
					}
				}
				webProjects = documentationWebProjectService.getWebProject(webProjectId, userId);
			} else {
				List<String> webProjectId = new ArrayList<String>();
				for (String id : webProjectIdList) {
					WebProjectDTO webProject = webProjectService.getWebProjectById(id, userId);
					webProjectId.add(webProject.getId());
				}
				webProjects = documentationWebProjectService.getWebProject(webProjectId, userId);
			}

			ObjectMapper objectMapper = new ObjectMapper();
			JSONObject documentationJson = new JSONObject();
			JSONArray documentationJsonArray = new JSONArray();

			JSONObject object = new JSONObject();
			JSONObject objectMapperJson = new JSONObject(objectMapper.writeValueAsString(entities));
			object.put("entities", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(gadgets));
			object.put("gadget", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(digitalClients));
			object.put("digitalClient", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(dataFlow));
			object.put("dataFlow", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(digitalTwin));
			object.put("digitalTwin", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(dashboard));
			object.put("dashboard", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(flows));
			object.put("flows", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(notebooks));
			object.put("notebooks", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(reports));
			object.put("reports", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(rules));
			object.put("rules", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(gadgetTemplates));
			object.put("gadgetTemplate", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(bpms));
			object.put("bpms", objectMapperJson);
			documentationJsonArray.put(object);
			if (modeType.equals("concept")) {
				object = new JSONObject();
				objectMapperJson = new JSONObject(objectMapper.writeValueAsString(serverless));
				object.put("serverless", objectMapperJson);
				documentationJsonArray.put(object);
			}
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(apis));
			object.put("apis", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();
			objectMapperJson = new JSONObject(objectMapper.writeValueAsString(viewer));
			object.put("viewer", objectMapperJson);
			documentationJsonArray.put(object);
			object = new JSONObject();

			try {
				objectMapperJson = new JSONObject(objectMapper.writeValueAsString(webProjects));
				object.put("webProject", objectMapperJson);
				documentationJsonArray.put(object);
			} catch (Exception e) {
				log.info("Project without WebProject");
			}
			if (modeType.equals("concept")) {
				model.addAttribute("idproject", sessionUser.getUserId());
			} else {
				model.addAttribute("idproject", projectId);
			}

			model.addAttribute("modeType", modeType);
			model.addAttribute("entities", entities);
			model.addAttribute("gadgets", gadgets);
			model.addAttribute("digitalClients", digitalClients);
			model.addAttribute("dataFlows", dataFlow);
			model.addAttribute("digitalTwins", digitalTwin);
			model.addAttribute("dashboards", dashboard);
			model.addAttribute("flows", flows);
			model.addAttribute("notebooks", notebooks);
			model.addAttribute("reports", reports);
			model.addAttribute("rules", rules);
			model.addAttribute("gadgetTemplates", gadgetTemplates);
			model.addAttribute("bpms", bpms);
			if (modeType.equals("concept")) {
				model.addAttribute("serverless", serverless);
			}
			model.addAttribute("webProjects", webProjects);
			model.addAttribute("GISInfo", viewer);
			model.addAttribute("APIs", apis);
			JSONArray array = documentationDiagramService.createDiagrama(model);
			JSONObject diagramObject = new JSONObject();
			diagramObject.put("diagram", array);
			documentationJsonArray.put(diagramObject);

			documentationJson.put("resource", documentationJsonArray);
			String jsonString = documentationJson.toString();
			model.addAttribute("JSONMapper", jsonString);

			model.addAttribute("Diagram", array.toString());

		} catch (JsonMappingException e) {
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		} 
		return "documentation/generate-documentation/documentationResume";

	}

	@GetMapping("/my-documents/download/{documentationId}/{fileType}")
	@ApiResponses(@ApiResponse(response = String.class, code = 200, message = "OK"))
	public ResponseEntity<InputStreamResource> generateDocument(@PathVariable("documentationId") String Id,
			@PathVariable("fileType") String fileType) {

		final User sessionUser = userService.getUser(utils.getUserId());

		Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,
				sessionUser.getUserId());
		String documentationString = crudService.processQuery("SELECT * FROM PlatformDocumentation", ontology.getId(),
				ApiOperation.Type.GET, "", "", sessionUser.getUserId());

		if (documentationString.equals("") || documentationString.equals(null)) {
			log.error("Empty documentation");
		} else {
			JSONArray documentationArray = new JSONArray(documentationString);

			for (int i = 0; i < documentationArray.length(); i++) {
				try {
					JSONObject jsonObject = documentationArray.getJSONObject(i);

					if (jsonObject.has("PlatformDocumentation")) {

						JSONObject documentationJson = new JSONObject(
								jsonObject.getJSONObject("PlatformDocumentation").toString());
						JSONObject idJSON = new JSONObject(jsonObject.get("_id").toString());
						String identification = documentationJson.getString("identification");

						if (idJSON.get("$oid").toString().equals(Id)) {
							JSONObject resources = documentationJson.getJSONObject("documentation");

							String wordPath = templateDocumentation.getDocumentationTemplate(resources);

							if (fileType.equals("pdf")) {

								String pdfPath = templateDocumentation.convertToPdf(wordPath);
								ResponseEntity<InputStreamResource> response = templateDocumentation
										.dowloadFile(pdfPath, identification);
								
								
								String header = response.getHeaders().toString();
								//contenttype - pdf
								String[] parts = header.split("\"");
								String fileName;
								for (String part : parts) {
									if (part.startsWith("attachment;filename=")) {
										
										fileName = part.replace("attachment;filename=", "");
										Path filePath = Paths.get(path, fileName);
										Files.deleteIfExists(filePath);
									}
								}

								return response;

							} else {

								ResponseEntity<InputStreamResource> response = templateDocumentation
										.dowloadFile(wordPath, identification);
								
								String header = response.getHeaders().toString();
								String[] parts = header.split("\"");
								String fileName;
								for (String part : parts) {
									if (part.startsWith("attachment;filename=")) {
										fileName = part.replace("attachment;filename=", "");
										Path filePath = Paths.get(path, fileName);
										Files.deleteIfExists(filePath);
									}
								}
								return response;
							}
						}
					}

				} catch (Exception e) {
					log.error("Error: " + e);
				}
			}
		}
		return null;
	}
}
