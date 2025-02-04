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
package com.minsait.onesait.platform.controlpanel.rest.management.documentation;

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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.minsait.onesait.platform.business.services.crud.CrudService;
import com.minsait.onesait.platform.business.services.documentation.service.DocumentationService;
import com.minsait.onesait.platform.business.services.documentation.service.apimanager.DocumentationApiService;
import com.minsait.onesait.platform.business.services.documentation.service.apimanager.dto.ApiDTO;
import com.minsait.onesait.platform.business.services.documentation.service.bpm.DocumentationBpmsService;
import com.minsait.onesait.platform.business.services.documentation.service.bpm.dto.BPMsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.client.DocumentationDigitalClientService;
import com.minsait.onesait.platform.business.services.documentation.service.client.dto.DigitalClientsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dashboard.DocumentationDashboardService;
import com.minsait.onesait.platform.business.services.documentation.service.dashboard.dto.DashboardsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dataflow.DocumentationDataFlowService;
import com.minsait.onesait.platform.business.services.documentation.service.dataflow.dto.DataFlowsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.diagram.DocumentationDiagramService;
import com.minsait.onesait.platform.business.services.documentation.service.digitaltwin.DocumentationDigitalTwinService;
import com.minsait.onesait.platform.business.services.documentation.service.digitaltwin.dto.DigitalTwinDevicesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSaveDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSearch;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSelectionDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.ElementsToDocumentRequestDTO;
import com.minsait.onesait.platform.business.services.documentation.service.flow.DocumentationFlowsService;
import com.minsait.onesait.platform.business.services.documentation.service.flow.dto.FlowDomainsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.gadget.DocumentationGadgetService;
import com.minsait.onesait.platform.business.services.documentation.service.gadget.dto.GadgetsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.gadgettemplate.DocumentationGadgetTemplateService;
import com.minsait.onesait.platform.business.services.documentation.service.gadgettemplate.dto.GadgetTemplatesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.gis.viewer.DocumentationViewerService;
import com.minsait.onesait.platform.business.services.documentation.service.gis.viewer.dto.GISInfo;
import com.minsait.onesait.platform.business.services.documentation.service.notebook.DocumentationNotebookService;
import com.minsait.onesait.platform.business.services.documentation.service.notebook.dto.NotebooksInfo;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.DocumentationEntityService;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.dto.EntitiesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.report.DocumentationReportService;
import com.minsait.onesait.platform.business.services.documentation.service.report.dto.ReportsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.rules.DocumentationRulesService;
import com.minsait.onesait.platform.business.services.documentation.service.rules.dto.RulesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.DocumentationServerlessService;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.dto.ServerlessInfo;
import com.minsait.onesait.platform.business.services.documentation.service.webproject.DocumentationWebProjectService;
import com.minsait.onesait.platform.business.services.documentation.service.webproject.dto.WebProjectsInfo;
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

import io.swagger.annotations.ApiParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@Tag(name = "Documentation Management")
@RestController
@ApiResponses({ @ApiResponse(responseCode = "400", description = "Bad request"),
		@ApiResponse(responseCode = "500", description = "Internal server error"),
		@ApiResponse(responseCode = "403", description = "Forbidden") })
@RequestMapping("/api/documentation")
public class DocumenationRestService {
	
	@Value("${onesaitplatform.document.generate.files.path}")
	private String path;
	
	private static final String PLATFORM_DOCUMENTATION = "PlatformDocumentation";
	private static final String APP_ID = "appId";
	private static final String DOC_ID = "docId";
	@Autowired
	private OntologyService ontologyService;
	@Autowired
	private TemplateDocumentation templateDocumentation;
	@Autowired
	private DocumentationService documentationService;
	@Autowired
	private ProjectService projectService;
	
	@Autowired
	private DocumentationReportService documentationReportService;
	@Autowired
	private UserService userService;
	@Autowired
	private HttpSession httpSession;
	@Autowired
	private CrudService crudService;
	@Autowired
	private WebProjectService webProjectService;
	@Autowired
	private DocumentationDigitalTwinService documentationDigitalTwinService;

	@Autowired
	private DocumentationDashboardService documentationDashboardService;

	@Autowired
	private DocumentationFlowsService documentationFlowsService;

	@Autowired
	private DocumentationDigitalClientService documentationDigitalClientService;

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
	private DocumentationApiService documentationApiService;

	@Autowired
	private DocumentationNotebookService documentationNotebookService;
	@Autowired
	private DocumentationEntityService documentationEntityService;

	@Autowired
	private DocumentationDataFlowService documentationDataFlowService;

	@Autowired
	private DocumentationServerlessService documentationServerlessService;

	
	@Autowired
	private AppWebUtils utils;


	@Autowired
	private DocumentationDiagramService documentationDiagramService;


	
	@Operation(summary="Get all Documentations List")
	@GetMapping
	public ResponseEntity<?> getAll() {
		final User sessionUser = userService.getUser(utils.getUserId());
		Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,	sessionUser.getUserId());
		
		if (ontology == null) {
			documentationService.createDocumentationOntology();
		}
		
		List<DocumentationSearch> documentationSearchList = documentationService.findDocumentationbyId("" , sessionUser);
		return new ResponseEntity<>(documentationSearchList, HttpStatus.OK);

	}
	
	
	@Operation(summary="Get Documentation jtree by Id")
	@GetMapping("InfoById/{id}")
	public ResponseEntity<?> getDocumentationJtreeById(@Parameter(description = "DocumentationId", required = true) @PathVariable("id") String id) {
		List<Project> allProject = new ArrayList<Project>();
		final User sessionUser = userService.getUser(utils.getUserId());
		Boolean idExist = documentationService.existId(id, sessionUser);
		
		if(!idExist) {
			return new ResponseEntity<>("The id entered does not exist ", HttpStatus.NOT_FOUND);
		}
		
		final Object projectId = httpSession.getAttribute(APP_ID);
		if (projectId != null) {
			httpSession.setAttribute(DOC_ID, DOC_ID);
			allProject.add(projectService.getById(projectId.toString()));
		} else {
			allProject = documentationService.getAllProject();
		}
		String documentationString = documentationService.getDocumentJsonById(sessionUser, id);
		JSONArray documentationArray = new JSONArray(documentationString);
		JSONObject jsonObject = documentationArray.getJSONObject(0);
		JSONObject documentationObject = new JSONObject(jsonObject.getJSONObject("PlatformDocumentation").toString());
			
		User user = userService.getUserByIdentification(utils.getUserId());
		if (!user.isAdmin() && !user.getUserId().equals(documentationObject.getString("user")) ) {
			return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
		}
		Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,	sessionUser.getUserId());
		
		DocumentationSaveDTO documentation = documentationService.getInfoDocumentationById(ontology.getId(), sessionUser , id);
		documentation.setEntityId(id);
		return new ResponseEntity<>(documentation, HttpStatus.OK);
	}
	
	
	@Operation(summary="Get Documentation jtree by Identification")
	@GetMapping("InfoByIdentification/{identification}")
	public ResponseEntity<?> getDocumentationJtreeByIdentification(@Parameter(description = "Documentation Identification", required = true) @PathVariable("identification") String identification) {
		List<Project> allProject = new ArrayList<Project>();
		
		final User sessionUser = userService.getUser(utils.getUserId());
		Boolean identificationExist = documentationService.existIdentification(identification, sessionUser);
		  
		if(!identificationExist) {
			return new ResponseEntity<>("The identification entered does not exist ", HttpStatus.NOT_FOUND);
		}
		
		final Object projectId = httpSession.getAttribute(APP_ID);
		if (projectId != null) {
			httpSession.setAttribute(DOC_ID, DOC_ID);
			allProject.add(projectService.getById(projectId.toString()));
		} else {
			allProject = documentationService.getAllProject();
		}
	
		
		String documentationString = documentationService.getDocumentJsonByIdentification(sessionUser, identification);
		JSONArray documentationArray = new JSONArray(documentationString);
		JSONObject jsonObject = documentationArray.getJSONObject(0);
		JSONObject documentationJson = new JSONObject(jsonObject.getJSONObject("PlatformDocumentation").toString());
			
		User user = userService.getUserByIdentification(utils.getUserId());
		if (!user.isAdmin() && !user.getUserId().equals(documentationJson.getString("user")) ) {
			return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
		}
		Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,	sessionUser.getUserId());
		DocumentationSaveDTO documentation = documentationService.getInfoDocumentationByIdentification(ontology.getId(), sessionUser , identification);
		return new ResponseEntity<>(documentation, HttpStatus.OK);
	}
	
	public String generateJSONStringDocument (Model model,@Valid DocumentationSaveDTO documentationSave) {
		
		String jsonString = null;
		try {
			ObjectMapper mapper = new ObjectMapper();

			ElementsToDocumentRequestDTO elementsToDocumentRequest;

			elementsToDocumentRequest = mapper.readValue(documentationSave.getDocumentationData(), ElementsToDocumentRequestDTO.class);

			final User sessionUser = userService.getUser(utils.getUserId());
			String userId = sessionUser.getId().toString();

			List<String> apisIdentification = elementsToDocumentRequest.getApis();
			ApiDTO apis = documentationApiService.getApiData(apisIdentification, sessionUser);

			List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<DocumentationSelectionDTO>();
			if (documentationSave.getIsApplicationChecked()) {
				documentationSelectionList = documentationService.getSpecificResources(documentationSave.getProjectId(), userId);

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
			if (!documentationSave.getIsApplicationChecked()) {

				List<String> serverlessId = elementsToDocumentRequest.getServerless();
				if(serverlessId!=null) {
					serverless = documentationServerlessService.getServerlessInfo(serverlessId);
				}
			}

			WebProjectsInfo webProjects = new WebProjectsInfo();

			List<String> webProjectIdList = elementsToDocumentRequest.getWebProject();
			if (documentationSave.getIsApplicationChecked()) {
				WebProject webProject = projectService.getById(documentationSave.getProjectId()).getWebProject();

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
			if (!documentationSave.getIsApplicationChecked()) {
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
			if (!documentationSave.getIsApplicationChecked()) {
				model.addAttribute("idproject", sessionUser.getUserId());
			} else {
				model.addAttribute("idproject", documentationSave.getProjectId());
			}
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
			if (!documentationSave.getIsApplicationChecked()) {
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
			jsonString = documentationJson.toString();
		} catch (JsonMappingException e) {
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		} 
		return jsonString;
	}
	
	@Operation(
	        summary = "Create documentation without application",
	        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
	            content = @Content(
	                mediaType = "application/json",
	                schema = @Schema(implementation = DocumentationSaveDTO.class),
	                examples = @ExampleObject(value = """
	                           {	
	                             "identification": "Identification",
	                             "documentationData": "{\\"apis\\":[\\"apiId1\\",\\"apiId2\\"],\\"bpms\\":[],\\"dashboards\\":[],\\"dataflows\\":[],\\"digitalClients\\":[],\\"digitalTwins\\":[],\\"entities\\":[],\\"flows\\":[],\\"serverless\\":[],\\"gadgets\\":[],\\"gadgetTemplates\\":[],\\"notebook\\":[],\\"reports\\":[],\\"rules\\":[],\\"visoresGIS\\":[],\\"webProject\\":[]}",
	                             "title": "Example Title",
	                             "dateDocument": "07/16/2024",
	                             "shortDescription": "Example short description",
	                             "subtitle": "Example subtitle",
	                             "introduction": "Example introduction"          
	                           }
	                           """)
	            )
	        )
	    )
	@PostMapping("/create/DocumentwithoutApp")
	public ResponseEntity<String> createDocumentWithoutApplication(Model model, @ApiParam(value = "DocumentationSaveDTO", required = true) @Valid @RequestBody DocumentationSaveDTO documentationSave, Errors errors) {
		
		final User sessionUser = userService.getUser(utils.getUserId());
		
		Boolean identificationExist = documentationService.existIdentification(documentationSave.getIdentification(), sessionUser);
		  
		if(identificationExist) {
			return new ResponseEntity<String>("Identification already exists", HttpStatus.CONFLICT);
		}
		String validation = documentationService.validateInsertDocumentation(documentationSave);
		if(validation != null) {
			return new ResponseEntity<String>(validation, HttpStatus.CONFLICT);
		}
		documentationSave.setIsApplicationChecked(false);
		String jsonString =  this.generateJSONStringDocument(model,documentationSave);

		JSONObject objectBody = new JSONObject();
		JSONObject objectDocumentation = new JSONObject(jsonString);
		objectBody.put("documentation", objectDocumentation);

		objectBody.put("user", sessionUser.getUserId());
		SimpleDateFormat formatDay = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		objectBody.put("isApplicationChecked", false);
		objectBody.put("date", documentationSave.getDateDocument());
		objectBody.put("project", "");
		objectBody.put("identification", documentationSave.getIdentification());
		objectBody.put("shortDescription", documentationSave.getShortDescription());	
		objectBody.put("title", documentationSave.getTitle());
		objectBody.put("subtitle", documentationSave.getSubtitle());
		objectBody.put("introduction", documentationSave.getIntroduction());
		objectBody.put("createdAt", formatDay.format(date));
		objectBody.put("updatedAt", formatDay.format(date));

		JSONObject platformDocumentation = new JSONObject();
		platformDocumentation.put("PlatformDocumentation", objectBody);
		String createDocument = documentationService.processQueryCreate(platformDocumentation.toString(2), sessionUser);
		return new ResponseEntity<String>(createDocument.toString(), HttpStatus.OK);
	}
	
	@Operation(
	        summary = "Create documentation with application",
	        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
	            content = @Content(
	                mediaType = "application/json",
	                schema = @Schema(implementation = DocumentationSaveDTO.class),
	                examples = @ExampleObject(value = """
	                           {	
	                             "identification": "Identification",
	                             "projectId": "ApplicationId",
	                             "documentationData": "{\\"apis\\":[\\"apiId1\\",\\"apiId2\\"],\\"bpms\\":[],\\"dashboards\\":[],\\"dataflows\\":[],\\"digitalClients\\":[],\\"digitalTwins\\":[],\\"entities\\":[],\\"flows\\":[],\\"serverless\\":[],\\"gadgets\\":[],\\"gadgetTemplates\\":[],\\"notebook\\":[],\\"reports\\":[],\\"rules\\":[],\\"visoresGIS\\":[],\\"webProject\\":[]}", "title": "Example Title",
	                             "dateDocument": "07/16/2024",
	                             "shortDescription": "Example short description",
	                             "subtitle": "Example subtitle",
	                             "introduction": "Example introduction"          
	                           }
	                           """)
	            )
	        )
	    )
	@PostMapping("/create/DocumentwithApp")
	public ResponseEntity<String> createDocumentWithApplication(Model model, @ApiParam(value = "DocumentationSaveDTO", required = true) @Valid @RequestBody DocumentationSaveDTO documentationSave, Errors errors) {
		
		final User sessionUser = userService.getUser(utils.getUserId());
		
		Boolean identificationExist = documentationService.existIdentification(documentationSave.getIdentification(), sessionUser);
		  
		if(identificationExist) {
			return new ResponseEntity<String>("Identification already exists", HttpStatus.CONFLICT);
		}
		
		String validation = documentationService.validateInsertDocumentation(documentationSave);
		if(validation != null) {
			return new ResponseEntity<String>(validation, HttpStatus.CONFLICT);
		}
		
		documentationSave.setIsApplicationChecked(true);
		
		Boolean validationApplication = documentationService.validateApplication(documentationSave.getProjectId());
		if(!validationApplication) {
			return new ResponseEntity<String>("The id of the added application does not exist", HttpStatus.CONFLICT);
		}
		
		String jsonString =  this.generateJSONStringDocument(model,documentationSave);

		JSONObject objectBody = new JSONObject();
		JSONObject objectDocumentation = new JSONObject(jsonString);
		objectBody.put("documentation", objectDocumentation);

		objectBody.put("user", sessionUser.getUserId());
		SimpleDateFormat formatDay = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		
		objectBody.put("isApplicationChecked", true);
		objectBody.put("date", documentationSave.getDateDocument());
		objectBody.put("project", documentationSave.getProjectId());
		objectBody.put("identification", documentationSave.getIdentification());
		objectBody.put("shortDescription", documentationSave.getShortDescription());	
		objectBody.put("title", documentationSave.getTitle());
		objectBody.put("subtitle", documentationSave.getSubtitle());
		objectBody.put("introduction", documentationSave.getIntroduction());
		objectBody.put("createdAt", formatDay.format(date));
		objectBody.put("updatedAt", formatDay.format(date));

		JSONObject platformDocumentation = new JSONObject();
		platformDocumentation.put("PlatformDocumentation", objectBody);
		String createDocument = documentationService.processQueryCreate(platformDocumentation.toString(2), sessionUser);
		return new ResponseEntity<String>(createDocument.toString(), HttpStatus.OK);
	}
	
	
	
	@Operation(
	        summary = "Update documentation by ID",
	        description = "Updates the documentation specified by ID",
	        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
	            content = @Content(
	                mediaType = "application/json",
	                schema = @Schema(implementation = DocumentationSaveDTO.class),
	                examples = @ExampleObject(value = """
	                           {
	                             "documentationData": "{\\"apis\\":[\\"apiId1\\",\\"apiId2\\"],\\"bpms\\":[],\\"dashboards\\":[],\\"dataflows\\":[],\\"digitalClients\\":[],\\"digitalTwins\\":[],\\"entities\\":[],\\"flows\\":[],\\"serverless\\":[],\\"gadgets\\":[],\\"gadgetTemplates\\":[],\\"notebook\\":[],\\"reports\\":[],\\"rules\\":[],\\"visoresGIS\\":[],\\"webProject\\":[]}",
	                             "title": "Example Title",
	                             "dateDocument": "07/16/2024",
	                             "shortDescription": "Example short description",
	                             "subtitle": "Example subtitle",
	                             "introduction": "Example introduction"
	                           }
	                           """)
	            )
	        )
	    )
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation =  DocumentationSaveDTO.class))))
	@PutMapping("updateDocument/{id}")
	public ResponseEntity<?> updateDocumentById(Model model, @Parameter(description = "DocumentationId", required = true) @PathVariable("id") String id,
	@ApiParam(value = "DocumentationSaveDTO", required = true)
    @Valid @RequestBody DocumentationSaveDTO documentationSave,
			Errors errors) {

		final User sessionUser = userService.getUser(utils.getUserId());
		Boolean idExist = documentationService.existId(id, sessionUser);
		  
		if(!idExist) {
			return new ResponseEntity<>("The id entered does not exist ", HttpStatus.NOT_FOUND);
		}
		String validation = documentationService.validateUpdateDocumentation(documentationSave);
		if(validation != null) {
			return new ResponseEntity<String>(validation, HttpStatus.CONFLICT);
		}
		
		String documentationString = documentationService.getDocumentJsonById(sessionUser, id);
		JSONArray documentationArray = new JSONArray(documentationString);
		JSONObject documentationObject = documentationArray.getJSONObject(0);
			JSONObject documentationJson = new JSONObject(documentationObject.getJSONObject("PlatformDocumentation").toString());
			
		User user = userService.getUserByIdentification(utils.getUserId());
		if (!user.isAdmin() && !user.getUserId().equals(documentationJson.getString("user")) ) {
			return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
		}

		documentationSave.setIsApplicationChecked(documentationJson.getBoolean("isApplicationChecked"));
		documentationSave.setProjectId(documentationJson.getString("project"));
		
		String jsonString =  this.generateJSONStringDocument(model,documentationSave);
		
		JSONObject objectBody = new JSONObject();
		JSONObject objectDocumentation = new JSONObject(jsonString);
		objectBody.put("documentation", objectDocumentation);


		objectBody.put("user", sessionUser.getUserId());
		SimpleDateFormat formatDay = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		objectBody.put("isApplicationChecked", documentationJson.getBoolean("isApplicationChecked"));
		objectBody.put("date", documentationSave.getDateDocument());
		objectBody.put("project", documentationJson.getString("project"));
		objectBody.put("identification", documentationJson.getString("identification"));
		objectBody.put("shortDescription", documentationSave.getShortDescription());	
		objectBody.put("title", documentationSave.getTitle());
		objectBody.put("subtitle", documentationSave.getSubtitle());
		objectBody.put("introduction", documentationSave.getIntroduction());
		objectBody.put("createdAt", documentationJson.getString("createdAt"));
		objectBody.put("updatedAt", formatDay.format(date));
		
		JSONObject platformDocumentation = new JSONObject();
		platformDocumentation.put("PlatformDocumentation", objectBody);
		try {
			documentationService.processQueryUpdate(platformDocumentation.toString(2), sessionUser, documentationSave.getEntityId());
			return new ResponseEntity<>("Documentation updated successfully", HttpStatus.OK);
			
		} catch (Exception e) {
			return new ResponseEntity<>("Internal Error", HttpStatus.INTERNAL_SERVER_ERROR);
		}	
	}
	
	
	
	@Operation(summary="Get JSON Document")
	@GetMapping("JSONDocumentById/{id}")
	public ResponseEntity<?> getJsonDocumentById(@Parameter(description = "DocumentId", required = true) @PathVariable("id") String id)  {

		final Object projectId = httpSession.getAttribute(APP_ID);
		if (projectId != null) {
			httpSession.setAttribute(DOC_ID, id);
		}
		
		final User sessionUser = userService.getUser(utils.getUserId());
		Boolean idExist = documentationService.existId(id, sessionUser);
		  
		if(!idExist) {
			return new ResponseEntity<>("The id entered does not exist ", HttpStatus.NOT_FOUND);
		}
		String documentationString = documentationService.getDocumentJsonById(sessionUser, id);
		JSONArray documentationArray = new JSONArray(documentationString);
		JSONObject jsonObject = documentationArray.getJSONObject(0);
		JSONObject documentationObject = new JSONObject(jsonObject.getJSONObject("PlatformDocumentation").toString());
			
		User user = userService.getUserByIdentification(utils.getUserId());
		if (!user.isAdmin() && !user.getUserId().equals(documentationObject.getString("user")) ) {
			return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
		}
		
		String documentationJson =jsonObject.getJSONObject("PlatformDocumentation").toString();
		Gson gson = new Gson();
	    Object jsonDocument = gson.fromJson(documentationJson, Object.class);
		return new ResponseEntity<>(jsonDocument, HttpStatus.OK);
		

	}
	
	
	
	@Operation(summary="Get JSON Document")
	@GetMapping("JSONDocumentByIdentification/{identification}")
	public ResponseEntity<?> getJsonDocumentByIdentification(@Parameter(description = "Identification", required = true) @PathVariable("identification") String identification)  {

		final User sessionUser = userService.getUser(utils.getUserId());
		Boolean identificationExist = documentationService.existIdentification(identification, sessionUser);
		  
		if(!identificationExist) {
			return new ResponseEntity<>("The identification entered does not exist ", HttpStatus.NOT_FOUND);
		}
		
		String documentationString = documentationService.getDocumentJsonByIdentification(sessionUser, identification);
		JSONArray documentationArray = new JSONArray(documentationString);
		JSONObject jsonObject = documentationArray.getJSONObject(0);
		JSONObject documentationObject = new JSONObject(jsonObject.getJSONObject("PlatformDocumentation").toString());
			
		User user = userService.getUserByIdentification(utils.getUserId());
		if (!user.isAdmin() && !user.getUserId().equals(documentationObject.getString("user")) ) {
			return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
		}
		
		String documentationJson =jsonObject.getJSONObject("PlatformDocumentation").toString();
		Gson gson = new Gson();
	    Object jsonDocument = gson.fromJson(documentationJson, Object.class);
		return new ResponseEntity<>(jsonDocument, HttpStatus.OK);
		

	}
	
	
	
	@Operation(summary = "New Version Document")
	@PostMapping("newVersionId/{id}/{newIdentification}")
	public ResponseEntity<String> newVersionId(Model model, @Parameter(description = "DocumentationId", required = true) @PathVariable("id") String id, 
			 @Parameter(description = "New Identification ", required = true) @PathVariable("newIdentification") String newIdentification) {
		final User sessionUser = userService.getUser(utils.getUserId());

		Boolean identificationExist = documentationService.existIdentification(newIdentification, sessionUser);
		
		if(identificationExist) {
			return new ResponseEntity<String>("New identification already exists", HttpStatus.CONFLICT);
		}
		
		Boolean idExist = documentationService.existId(id, sessionUser);
		  
		if(!idExist) {
			return new ResponseEntity<>("The id entered does not exist ", HttpStatus.NOT_FOUND);
		}
		String documentationString = documentationService.getDocumentJsonById(sessionUser, id);
		JSONArray documentationArray = new JSONArray(documentationString);
		JSONObject jsonObject = documentationArray.getJSONObject(0);
		JSONObject documentationJson = new JSONObject(jsonObject.getJSONObject("PlatformDocumentation").toString());
			
		User user = userService.getUserByIdentification(utils.getUserId());
		if (!user.isAdmin() && !user.getUserId().equals(documentationJson.getString("user")) ) {
			return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
		}
		
		Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,
				sessionUser.getUserId());
		DocumentationSaveDTO documentation = documentationService.getInfoDocumentationById(ontology.getId(), sessionUser , id);
		
		String compareDoc = documentationService.compareTree(documentation.getDataSelectedTotalTree(), documentation.getTotalTree());
		documentation.setDocumentationData(compareDoc);
		String jsonString =  this.generateJSONStringDocument(model,documentation);
		JSONObject objectBody = new JSONObject();
		JSONObject objectDocumentation = new JSONObject(jsonString);
		objectBody.put("documentation", objectDocumentation);

		objectBody.put("user", sessionUser.getUserId());
		SimpleDateFormat formatDay = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		objectBody.put("isApplicationChecked", documentation.getIsApplicationChecked());
		if(documentation.getDateDocument() == null) {
			objectBody.put("date", "");
		}else {
			objectBody.put("date", documentation.getDateDocument());
		}
		objectBody.put("project", documentation.getProjectId());
		objectBody.put("identification", newIdentification);
		objectBody.put("shortDescription", documentation.getShortDescription());	
		objectBody.put("title", documentation.getTitle());
		objectBody.put("subtitle", documentation.getSubtitle());
		objectBody.put("introduction", documentation.getIntroduction());
		objectBody.put("createdAt", documentation.getCreatedAt());
		objectBody.put("updatedAt", formatDay.format(date));

		JSONObject platformDocumentation = new JSONObject();
		platformDocumentation.put("PlatformDocumentation", objectBody);
		String createDocument = documentationService.processQueryCreate(platformDocumentation.toString(2), sessionUser);

		return new ResponseEntity<String>(createDocument.toString(), HttpStatus.OK);

	}
	
	
	
	@Operation(summary = "New Version Document")
	@PostMapping("newVersionIdentification/{identification}/{newIdentification}")
	public ResponseEntity<String> newVersionIdentification(Model model, @Parameter(description = "Identification", required = true) @PathVariable("identification") String identification, 
			 @Parameter(description = "New Identification ", required = true) @PathVariable("newIdentification") String newIdentification) {
		final User sessionUser = userService.getUser(utils.getUserId());

		Boolean identificationNewExist = documentationService.existIdentification(newIdentification, sessionUser);
		
		if(identificationNewExist) {
			return new ResponseEntity<String>("New identification already exists", HttpStatus.CONFLICT);
		}
		
		Boolean identificationExist = documentationService.existIdentification(identification, sessionUser);
		  
		if(!identificationExist) {
			return new ResponseEntity<>("The identification entered does not exist ", HttpStatus.NOT_FOUND);
		}
		
		String documentationString = documentationService.getDocumentJsonByIdentification(sessionUser, identification);
		JSONArray documentationArray = new JSONArray(documentationString);
		JSONObject jsonObject = documentationArray.getJSONObject(0);
		JSONObject documentationJson = new JSONObject(jsonObject.getJSONObject("PlatformDocumentation").toString());
			
		User user = userService.getUserByIdentification(utils.getUserId());
		if (!user.isAdmin() && !user.getUserId().equals(documentationJson.getString("user")) ) {
			return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
		}
		
		Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,
				sessionUser.getUserId());
		DocumentationSaveDTO documentation = documentationService.getInfoDocumentationByIdentification(ontology.getId(), sessionUser , identification);
		
		String compareDoc = documentationService.compareTree(documentation.getDataSelectedTotalTree(), documentation.getTotalTree());
		documentation.setDocumentationData(compareDoc);
		String jsonString =  this.generateJSONStringDocument(model,documentation);
		JSONObject objectBody = new JSONObject();
		JSONObject objectDocumentation = new JSONObject(jsonString);
		objectBody.put("documentation", objectDocumentation);

		objectBody.put("user", sessionUser.getUserId());
		SimpleDateFormat formatDay = new SimpleDateFormat("dd/MM/yyyy");
		Date date = new Date();
		objectBody.put("isApplicationChecked", documentation.getIsApplicationChecked());
		if(documentation.getDateDocument() == null) {
			objectBody.put("date", "");
		}else {
			objectBody.put("date", documentation.getDateDocument());
		}
		objectBody.put("project", documentation.getProjectId());
		objectBody.put("identification", newIdentification);
		objectBody.put("shortDescription", documentation.getShortDescription());	
		objectBody.put("title", documentation.getTitle());
		objectBody.put("subtitle", documentation.getSubtitle());
		objectBody.put("introduction", documentation.getIntroduction());
		objectBody.put("createdAt", documentation.getCreatedAt());
		objectBody.put("updatedAt", formatDay.format(date));

		JSONObject platformDocumentation = new JSONObject();
		platformDocumentation.put("PlatformDocumentation", objectBody);
		String createDocument = documentationService.processQueryCreate(platformDocumentation.toString(2), sessionUser);
		
		return new ResponseEntity<String>(createDocument.toString(), HttpStatus.OK);

	}
	
	
	
	@Operation(summary = "Download Documentation by id")
	@PostMapping("downloadById/{id}")
	public ResponseEntity<?> DownloadDocument(
			@Parameter(description = "DocumentationId", required = true) @PathVariable("id") String id) {
	final User sessionUser = userService.getUser(utils.getUserId());
	Boolean idExist = documentationService.existId(id, sessionUser);
	  
	if(!idExist) {
		return new ResponseEntity<>("The id entered does not exist ",HttpStatus.NOT_FOUND);
	}
	String documentationString = documentationService.getDocumentJsonById(sessionUser, id);

	if (documentationString.equals("") || documentationString.equals(null)) {
		return new ResponseEntity<>("Error: Empty documentation", HttpStatus.BAD_REQUEST);

	} else {
		JSONArray documentationArray = new JSONArray(documentationString);
			try {
				JSONObject jsonObject = documentationArray.getJSONObject(0);
				
					JSONObject documentationJson = new JSONObject(jsonObject.getJSONObject("PlatformDocumentation").toString());
					String identification = documentationJson.getString("identification");

					User user = userService.getUserByIdentification(utils.getUserId());
					if (!user.isAdmin() && !user.getUserId().equals(documentationJson.getString("user")) ) {
						return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
					}
					String wordPath = templateDocumentation.getDocumentationTemplate(documentationJson);
							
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
			} catch (Exception e) {
				return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);	
			}
		
	}
	
}
	
	
	@Operation(summary = "Download Documentation by identification")
	@PostMapping("downloadByIdentification/{identification}")
	public ResponseEntity<?> DownloadDocumentByIdentification(@Parameter(description = "Identification", required = true) @PathVariable("identification") String identification) {
		
		final User sessionUser = userService.getUser(utils.getUserId());
		Boolean identificationExist = documentationService.existIdentification(identification, sessionUser);
		  
		if(!identificationExist) {
			return new ResponseEntity<>("The identification entered does not exist ",HttpStatus.NOT_FOUND);
		}
		String documentationString = documentationService.getDocumentJsonByIdentification(sessionUser, identification);
	
		if (documentationString.equals("") || documentationString.equals(null)) {
			return new ResponseEntity<>("Error: Empty documentation", HttpStatus.BAD_REQUEST);
	
		} else {
			JSONArray documentationArray = new JSONArray(documentationString);
			try {
				JSONObject jsonObject = documentationArray.getJSONObject(0);
	
				JSONObject documentationJson = new JSONObject(jsonObject.getJSONObject("PlatformDocumentation").toString());
				String identificationDoc = documentationJson.getString("identification");
				
				User user = userService.getUserByIdentification(utils.getUserId());
				if (!user.isAdmin() && !user.getUserId().equals(documentationJson.getString("user")) ) {
					return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
				}
				
				String wordPath = templateDocumentation.getDocumentationTemplate(documentationJson);
					
				ResponseEntity<InputStreamResource> response = templateDocumentation.dowloadFile(wordPath, identificationDoc);
					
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
				
			} catch (Exception e) {
				return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);	
			}	
		}
		
	}
	
	
	
	@Operation(summary = "Delete Documentation by id")
	@DeleteMapping("deleteDocument/{id}")
	public ResponseEntity<?> delete(@Parameter(description = "DocumentationId", required = true) @PathVariable("id") String id) {
		
		final User sessionUser = userService.getUser(utils.getUserId());
		Boolean idExist = documentationService.existId(id, sessionUser);
		if(!idExist) {
			return new ResponseEntity<>("The id entered does not exist ", HttpStatus.NOT_FOUND);
		}
		String documentationString = documentationService.getDocumentJsonById(sessionUser, id);
		JSONArray documentationArray = new JSONArray(documentationString);
		JSONObject jsonObject = documentationArray.getJSONObject(0);
		JSONObject documentationJson = new JSONObject(jsonObject.getJSONObject("PlatformDocumentation").toString());
			
		User user = userService.getUserByIdentification(utils.getUserId());
		if (!user.isAdmin() && !user.getUserId().equals(documentationJson.getString("user")) ) {
			return new ResponseEntity<>("Error: user not authorized", HttpStatus.UNAUTHORIZED);	
		}
			
		try {
			final Object appId = httpSession.getAttribute(APP_ID);
			if (appId != null) {
				httpSession.setAttribute(DOC_ID, DOC_ID);
			}
			documentationService.processQueryDelete(id, sessionUser.getUserId());			 
			return new ResponseEntity<>("\"Documentation deleted successfully\"", HttpStatus.OK);
		} catch (final Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
