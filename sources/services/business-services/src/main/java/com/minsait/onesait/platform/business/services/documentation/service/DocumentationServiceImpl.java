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
package com.minsait.onesait.platform.business.services.documentation.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.apache.commons.io.IOUtils;

import org.apache.commons.io.IOUtils;

import org.jline.utils.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.crud.CrudService;
import com.minsait.onesait.platform.business.services.documentation.service.dto.ApplicationsDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSaveDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSearch;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSelectionDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.KeyValuesDTO;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.DocumentationServerlessService;
import com.minsait.onesait.platform.config.model.Api;
import com.minsait.onesait.platform.config.model.ApiOperation;
import com.minsait.onesait.platform.config.model.BPMTenant;
import com.minsait.onesait.platform.config.model.BinaryFile;
import com.minsait.onesait.platform.config.model.ClientPlatform;
import com.minsait.onesait.platform.config.model.Dashboard;
import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.DroolsRule;
import com.minsait.onesait.platform.config.model.FlowDomain;
import com.minsait.onesait.platform.config.model.Gadget;
import com.minsait.onesait.platform.config.model.GadgetDatasource;
import com.minsait.onesait.platform.config.model.GadgetTemplate;
import com.minsait.onesait.platform.config.model.Notebook;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.model.OntologyVirtualDatasource;
import com.minsait.onesait.platform.config.model.Pipeline;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.Report;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.Viewer;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.services.apimanager.ApiManagerService;
import com.minsait.onesait.platform.config.services.bpm.BPMTenantService;
import com.minsait.onesait.platform.config.services.client.ClientPlatformService;
import com.minsait.onesait.platform.config.services.dashboard.DashboardService;
import com.minsait.onesait.platform.config.services.dataflow.DataflowService;
import com.minsait.onesait.platform.config.services.digitaltwin.device.DigitalTwinService;
import com.minsait.onesait.platform.config.services.drools.DroolsRuleService;
import com.minsait.onesait.platform.config.services.flowdomain.FlowDomainService;
import com.minsait.onesait.platform.config.services.gadget.GadgetService;
import com.minsait.onesait.platform.config.services.gadgettemplate.GadgetTemplateService;
import com.minsait.onesait.platform.config.services.gis.viewer.ViewerService;
import com.minsait.onesait.platform.config.services.notebook.NotebookService;
import com.minsait.onesait.platform.config.services.ontology.OntologyService;
import com.minsait.onesait.platform.config.services.project.ProjectService;
import com.minsait.onesait.platform.config.services.reports.ReportService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.config.services.webproject.WebProjectDTO;
import com.minsait.onesait.platform.config.services.webproject.WebProjectService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DocumentationServiceImpl implements DocumentationService {

	private static final String PLATFORM_DOCUMENTATION = "PlatformDocumentation";
	private static final String USER_ADMINISTRATOR = "administrator";
	@Autowired
	private CrudService crudService;

	@Autowired
	private ProjectService projectService;

	@Autowired
	private DashboardService dashboardService;

	@Autowired
	private FlowDomainService flowDomainService;

	@Autowired(required = false)
	private DocumentationServerlessService documentationServerlessService;

	@Autowired
	private ReportService reportService;

	@Autowired
	private WebProjectService webProjectService;

	@Autowired
	private ApiManagerService apiManagerService;

	@Autowired
	private GadgetService gadgetService;

	@Autowired
	private NotebookService notebookService;

	@Autowired
	private DigitalTwinService deviceService;

	@Autowired
	private DataflowService dataflowService;

	@Autowired
	private GadgetTemplateService gadgetTemplateService;

	@Autowired
	private ClientPlatformService clientPlatformService;

	@Autowired
	@Lazy
	private UserService userService;

	@Autowired
	private DroolsRuleService droolsRuleService;

	@Autowired
	private OntologyService ontologyService;

	@Autowired
	private BPMTenantService bPMTenantService;

	@Autowired
	private ViewerService viewerService;

	final String ONTOLOGY_PLATFORMDOCUMENTATION = "PlatformDocumentation";

	final String ADMIN_USER = "administrator";

	final String ONTOLOGY_JSON_SCHEMA = "documentationOntologySchema/OntologySchema_Documentation.json";

	@Override
	public List<DocumentationSelectionDTO> getResources(String projectId, String userId) {

		final DocumentationSelectionDTO api = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO dashboard = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO clientPlatform = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO dataFlow = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO digitalTwinDevice = new DocumentationSelectionDTO();
		// DocumentationSelectionDTO ontologyVirtualDatasource = new
		// DocumentationSelectionDTO();
		final DocumentationSelectionDTO ontology = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO gadgetTemplate = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO report = new DocumentationSelectionDTO();
		// DocumentationSelectionDTO gadgetDatasource = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO gadget = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO flowDomain = new DocumentationSelectionDTO();
		// DocumentationSelectionDTO binaryFile = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO notebook = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO bpmTenant = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO serverless = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO webProject = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO droolsRule = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO viewer = new DocumentationSelectionDTO();

		final List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<DocumentationSelectionDTO>();

		final List<KeyValuesDTO> apiList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> dashboardList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> clientPlatformList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> digitalTwinDeviceList = new ArrayList<KeyValuesDTO>();
		// List<KeyValuesDTO> ontologyVirtualDatasourceList = new
		// ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> ontologyList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> gadgetTemplateList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> reportList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> gadgetDatasourceList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> gadgetList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> flowDomainList = new ArrayList<KeyValuesDTO>();
		// List<KeyValuesDTO> binaryFileList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> notebookList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> bpmTenantList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> serverlessList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> webProjectList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> droolsRuleList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> viewerList = new ArrayList<KeyValuesDTO>();
		final List<KeyValuesDTO> dataflowList = new ArrayList<KeyValuesDTO>();

		final Set<ProjectResourceAccess> pr = projectService.getById(projectId).getProjectResourceAccesses();
		for (final ProjectResourceAccess resource : pr) {

			final OPResource targetResource = resource.getResource();

			if (targetResource instanceof Api) {
				apiList.add(getResources(resource));
			} else if (targetResource instanceof Dashboard) {
				dashboardList.add(getResources(resource));
			} else if (targetResource instanceof ClientPlatform) {
				clientPlatformList.add(getResources(resource));
			} else if (targetResource instanceof DigitalTwin) {
				digitalTwinDeviceList.add(getResources(resource));
			} else if (targetResource instanceof OntologyVirtualDatasource) {
				// ontologyVirtualDatasourceList.add(getResources(resource));
			} else if (targetResource instanceof Ontology) {
				ontologyList.add(getResources(resource));
			} else if (targetResource instanceof GadgetTemplate) {
				gadgetTemplateList.add(getResources(resource));
			} else if (targetResource instanceof Report) {
				reportList.add(getResources(resource));
			} else if (targetResource instanceof GadgetDatasource) {
				gadgetDatasourceList.add(getResources(resource));
			} else if (targetResource instanceof Gadget) {
				gadgetList.add(getResources(resource));
			} else if (targetResource instanceof FlowDomain) {
				flowDomainList.add(getResources(resource));
			} else if (targetResource instanceof BinaryFile) {
				// binaryFileList.add(getResources(resource));
			} else if (targetResource instanceof Notebook) {
				notebookList.add(getResources(resource));
			} else if (targetResource instanceof Pipeline) {
				dataflowList.add(getResources(resource));
			}
			// TODO --> Extraer serverless utilizando API REST del módulo serverless
			// TODO --> Extraer dataflows del API del Streamsets
		}

		final KeyValuesDTO webProjectKeyValue = new KeyValuesDTO();
		if (projectService.getById(projectId).getWebProject() != null) {
			webProjectKeyValue.setId(projectService.getById(projectId).getWebProject().getId());
			webProjectKeyValue.setIdentification(projectService.getById(projectId).getWebProject().getIdentification());
			webProjectList.add(webProjectKeyValue);
		}

		final List<Viewer> allViewer = viewerService.findAllViewers(userId);
		for (final Viewer viewerForLoop : allViewer) {
			final KeyValuesDTO keyValuesViewer = new KeyValuesDTO();
			keyValuesViewer.setIdentification(viewerForLoop.getIdentification());
			keyValuesViewer.setId(viewerForLoop.getId());
			viewerList.add(keyValuesViewer);
		}

		final List<DroolsRule> rules = droolsRuleService.getAllRules();
		for (final DroolsRule rule : rules) {
			final KeyValuesDTO keyValuesDTO = new KeyValuesDTO();
			keyValuesDTO.setId(rule.getId());
			keyValuesDTO.setIdentification(rule.getIdentification());
			droolsRuleList.add(keyValuesDTO);
		}

		final KeyValuesDTO keyValuesBpm = new KeyValuesDTO();
		final List<BPMTenant> bpm = bPMTenantService.getTenantsForUser(userId);

		for (final BPMTenant bpmId : bpm) {
			keyValuesBpm.setId(bpmId.getId());
			keyValuesBpm.setIdentification(bpmId.getIdentification());
			bpmTenantList.add(keyValuesBpm);
		}

//		List<Serverless> serverlessKeyValueList = serverlessService

		api.setKeyValues(apiList);
		api.setIdentification("apis");
		dataFlow.setKeyValues(dataflowList);
		dataFlow.setIdentification("dataflows");
		dashboard.setKeyValues(dashboardList);
		dashboard.setIdentification("dashboards");
		clientPlatform.setKeyValues(clientPlatformList);
		clientPlatform.setIdentification("digitalClients");
		digitalTwinDevice.setKeyValues(digitalTwinDeviceList);
		digitalTwinDevice.setIdentification("digitalTwins");
		// ontologyVirtualDatasource.setKeyValues(ontologyVirtualDatasourceList);
		// ontologyVirtualDatasource.setIdentification("ontologyVirtualDatasources");
		ontology.setKeyValues(ontologyList);
		ontology.setIdentification("entities");
		gadgetTemplate.setKeyValues(gadgetTemplateList);
		gadgetTemplate.setIdentification("gadgetTemplates");
		report.setKeyValues(reportList);
		report.setIdentification("reports");
		// gadgetDatasource.setKeyValues(gadgetDatasourceList);
		// gadgetDatasource.setIdentification("gadgetDatasources");
		gadget.setKeyValues(gadgetList);
		gadget.setIdentification("gadgets");
		flowDomain.setKeyValues(flowDomainList);
		flowDomain.setIdentification("flows");
		// binaryFile.setKeyValues(binaryFileList);
		// binaryFile.setIdentification("binaryFiles");
		notebook.setIdentification("notebook");
		notebook.setKeyValues(notebookList);
		bpmTenant.setIdentification("bpms");
		bpmTenant.setKeyValues(bpmTenantList);
		webProject.setIdentification("webProject");
		webProject.setKeyValues(webProjectList);

		serverless.setIdentification("serverless");
		serverless.setKeyValues(serverlessList);

		droolsRule.setIdentification("rules");
		droolsRule.setKeyValues(droolsRuleList);
		viewer.setIdentification("visoresGIS");
		viewer.setKeyValues(viewerList);

		documentationSelectionList.add(api);
		documentationSelectionList.add(dashboard);
		documentationSelectionList.add(clientPlatform);
		documentationSelectionList.add(dataFlow);
		documentationSelectionList.add(digitalTwinDevice);
		// documentationSelectionList.add(ontologyVirtualDatasource);
		documentationSelectionList.add(ontology);
		documentationSelectionList.add(gadgetTemplate);
		documentationSelectionList.add(report);
		// documentationSelectionList.add(gadgetDatasource);
		documentationSelectionList.add(gadget);
		documentationSelectionList.add(flowDomain);
		// documentationSelectionList.add(binaryFile);
		documentationSelectionList.add(notebook);
		documentationSelectionList.add(bpmTenant);
		documentationSelectionList.add(webProject);
		documentationSelectionList.add(droolsRule);
		documentationSelectionList.add(viewer);

		return documentationSelectionList;
	}

	@Override
	public List<DocumentationSelectionDTO> getSpecificResources(String projectId, String userId) {

		final DocumentationSelectionDTO flowDomain = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO dataflows = new DocumentationSelectionDTO();
		final DocumentationSelectionDTO clientPlatform = new DocumentationSelectionDTO();

		final List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<DocumentationSelectionDTO>();

		final List<KeyValuesDTO> flowDomainList = new ArrayList<KeyValuesDTO>();

		final List<KeyValuesDTO> clientPlatformList = new ArrayList<KeyValuesDTO>();

		final List<KeyValuesDTO> dataflowList = new ArrayList<KeyValuesDTO>();

		if (projectId.equals("administrator") || projectId.equals("developer") || projectId.equals("analytics")) {

		} else {
			final Set<ProjectResourceAccess> pr = projectService.getById(projectId).getProjectResourceAccesses();
			for (final ProjectResourceAccess resource : pr) {

				final OPResource targetResource = resource.getResource();

				if (targetResource instanceof FlowDomain) {
					flowDomainList.add(getResources(resource));
				} else if (targetResource instanceof Pipeline) {
					dataflowList.add(getResources(resource));
				} else if (targetResource instanceof ClientPlatform) {
					clientPlatformList.add(getResources(resource));
				}

			}
		}

		flowDomain.setKeyValues(flowDomainList);
		flowDomain.setIdentification("flows");

		dataflows.setKeyValues(dataflowList);
		dataflows.setIdentification("dataflow");
		clientPlatform.setIdentification("digitalClients");
		clientPlatform.setKeyValues(clientPlatformList);

		documentationSelectionList.add(flowDomain);

		documentationSelectionList.add(dataflows);
		documentationSelectionList.add(clientPlatform);

		return documentationSelectionList;
	}

	@Override
	public List<Project> getAllProject() {

		final List<Project> projectList = projectService.getAllProjects();
		return projectList;
	}

	@Override
	public String projectCount(List<Project> allProject) {

		final int num = allProject.size();
		final String numString = Integer.toString(num);

		return numString;
	}

	@Override
	public List<ApplicationsDTO> getApplicationDto(List<Project> projects, User sessionUser, String appId) {

		final List<ApplicationsDTO> applicationList = new ArrayList<ApplicationsDTO>();

		if (userService.isUserAdministrator(sessionUser) || (appId != null
				&& (projects.get(0).getUser().equals(sessionUser) || projects.get(0).getUsers().contains(sessionUser)
						|| projects.get(0).getUsersAppDeveloper().contains(sessionUser)))) {
			for (final Project project : projects) {

				final ApplicationsDTO application = new ApplicationsDTO();
				application.setIdentification(project.getIdentification());
				application.setUser(project.getUser().getUserId());
				application.setDescription(project.getDescription());
				application.setId(project.getId());

				applicationList.add(application);
			}
		} else {
			final List<Project> applicationListNoAdminUser = projectService
					.getProjectsForUser(sessionUser.getId().toString());

			for (final Project project : applicationListNoAdminUser) {
				final ApplicationsDTO application = new ApplicationsDTO();
				application.setIdentification(project.getIdentification());
				application.setUser(project.getUser().getUserId());
				application.setDescription(project.getDescription());
				application.setId(project.getId());

				applicationList.add(application);
			}
		}
		return applicationList;
	}

	@Override
	public KeyValuesDTO getResources(ProjectResourceAccess resource) {
		final KeyValuesDTO resourceValues = new KeyValuesDTO();
		resourceValues.setId(resource.getResource().getId());
		if (resource.getResource() instanceof Api) {
			resourceValues.setIdentification(((Api) resource.getResource()).getIdentification() + " - V"
					+ ((Api) resource.getResource()).getNumversion());
		} else {
			resourceValues.setIdentification(resource.getResource().getIdentification());
		}
		return resourceValues;
	}

	public JSONArray getAllOntology() {

		final JSONArray ontologyListArray = new JSONArray();

		final List<Ontology> ontologyList = ontologyService.getAllOntologies(null);

		for (final Ontology ontology : ontologyList) {
			final JSONObject ontologyObject = new JSONObject();
			final String ontologyIdentificator = ontology.getIdentification();

			ontologyObject.put("ontology", ontologyIdentificator);
			ontologyListArray.put(ontologyObject);

		}
		return ontologyListArray;
	}

	public JSONArray getNewProjects(JSONArray projectListArray) {

		final JSONArray newProjectArray = new JSONArray();
		final Date date = new Date();

		for (int i = 0; i < projectListArray.length(); i++) {

			final String projectIdentificator = projectListArray.getJSONObject(i).getString("project");
			final Project project = projectService.getById(projectIdentificator);

			final Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);

			final Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(project.getCreatedAt());

			if (calendar2.after(calendar)) {
				final JSONObject newProject = new JSONObject();
				newProject.put("projetc", projectListArray.get(i));
				newProjectArray.put(newProject);
			}
		}

		return newProjectArray;
	}

	public JSONArray getNewOntologies(JSONArray ontologyListArray) {

		final JSONArray newOntologyArray = new JSONArray();
		final Date date = new Date();

		for (int i = 0; i < ontologyListArray.length(); i++) {

			final String ontologyIdentificator = ontologyListArray.getJSONObject(i).getString("ontology");
			final Ontology ontology = ontologyService.getOntologyByIdentification(ontologyIdentificator);

			final Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);

			final Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(ontology.getCreatedAt());

			if (calendar2.after(calendar)) {
				final JSONObject newOntology = new JSONObject();
				newOntology.put("projetc", ontologyListArray.get(i));
				newOntologyArray.put(newOntology);
			}
		}

		return newOntologyArray;
	}

	@Override
	public List<DocumentationSelectionDTO> getConceptItems(User sessionUser) {

		final List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<DocumentationSelectionDTO>();

		DocumentationSelectionDTO documentationSelection = new DocumentationSelectionDTO();
		final List<Ontology> ontologyList = ontologyService.getAllOntologies(sessionUser.getUserId());
		List<KeyValuesDTO> keyValues = new ArrayList<KeyValuesDTO>();
		for (final Ontology ontology : ontologyList) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(ontology.getId());
			key.setIdentification(ontology.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("entities");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<Api> apiList = apiManagerService.getAllApis(sessionUser);
		for (final Api api : apiList) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(api.getId());
			key.setIdentification(api.getIdentification() + " - V" + api.getNumversion());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("apis");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<String> gadgetsIdentification = gadgetService.getAllIdentificationsByUser(sessionUser.getUserId());
		for (final String identification : gadgetsIdentification) {
			final KeyValuesDTO key = new KeyValuesDTO();
			final Gadget gadget = gadgetService.getGadgetByIdentification(sessionUser.getUserId(), identification);
			key.setId(gadget.getId());
			key.setIdentification(identification);
			keyValues.add(key);

		}
		documentationSelection.setIdentification("gadgets");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);
		List<ClientPlatform> digitalClients;
		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		if (sessionUser.getRole().getId().equals("ROLE_ADMINISTRATOR")) {
			digitalClients = clientPlatformService.getAllClientPlatforms();
		} else {
			digitalClients = clientPlatformService.getclientPlatformsByUser(sessionUser);
		}

		for (final ClientPlatform client : digitalClients) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(client.getId());
			key.setIdentification(client.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("digitalClients");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<String> dataFlows = dataflowService.getIdentificationByUser(sessionUser.getUserId());
		for (final String identification : dataFlows) {
			final KeyValuesDTO key = new KeyValuesDTO();
			final Pipeline dataflow = dataflowService.getPipelineByIdentification(identification);
			key.setIdentification(identification);
			key.setId(dataflow.getId());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("dataflows");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<DigitalTwin> digitalTwins = deviceService.getAllByUserId(sessionUser.getUserId());
		for (final DigitalTwin digitalTwinDevice : digitalTwins) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(digitalTwinDevice.getId());
			key.setIdentification(digitalTwinDevice.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("digitalTwins");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<Dashboard> dashboards;
		if (sessionUser.getRole().getId().equals("ROLE_ADMINISTRATOR")) {
			dashboards = dashboardService.getByUserId(sessionUser.getUserId());
		} else {
			dashboards = dashboardService.getByUserPermissionOrderByIdentificationAsc(sessionUser);
		}

		for (final Dashboard dashboard : dashboards) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(dashboard.getId());
			key.setIdentification(dashboard.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("dashboards");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<FlowDomain> flows = flowDomainService.getFlowDomainByUser(sessionUser);
		for (final FlowDomain flow : flows) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(flow.getId());
			key.setIdentification(flow.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("flows");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<Notebook> notebooks = notebookService.getNotebooks(sessionUser.getUserId());
		for (final Notebook notebook : notebooks) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(notebook.getId());
			key.setIdentification(notebook.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("notebook");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);
		List<Report> reports;
		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		if (sessionUser.getRole().getId().equals("ROLE_ADMINISTRATOR")) {
			reports = reportService.findAllActiveReports();
		} else {
			reports = reportService.findAllActiveReportsByUserId(sessionUser.getUserId());
		}

		for (final Report report : reports) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(report.getId());
			key.setIdentification(report.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("reports");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<DroolsRule> rules = droolsRuleService.getAllRules();
		final List<String> rulesId = new ArrayList<String>();
		for (final DroolsRule rule : rules) {
			if (sessionUser.getUserId().equals(rule.getUser().getUserId())) {
				rulesId.add(rule.getIdentification());
				final KeyValuesDTO key = new KeyValuesDTO();
				key.setId(rule.getId());
				key.setIdentification(rule.getIdentification());
				keyValues.add(key);
			}
		}

		documentationSelection.setIdentification("rules");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);
		List<GadgetTemplate> gadgetsTemplates;
		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		if (sessionUser.getRole().getId().equals("ROLE_ADMINISTRATOR")) {
			gadgetsTemplates = gadgetTemplateService.findAllGadgetTemplates();
		} else {
			gadgetsTemplates = gadgetTemplateService.getGadgetTemplateByUser(sessionUser.getUserId());
		}

		for (final GadgetTemplate gadgetTemplate : gadgetsTemplates) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(gadgetTemplate.getId());
			key.setIdentification(gadgetTemplate.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("gadgetTemplates");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<BPMTenant> bpms = bPMTenantService.getTenantsForUser(sessionUser.getUserId());
		for (final BPMTenant bpm : bpms) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(bpm.getId());
			key.setIdentification(bpm.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("bpms");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();

		keyValues = documentationServerlessService.getServerlessIdByUser(sessionUser.getUserId());
		if (keyValues != null) {
			documentationSelection.setIdentification("serverless");
			documentationSelection.setKeyValues(keyValues);
			documentationSelectionList.add(documentationSelection);

		} else {
			Log.warn("Bean not inyected");
		}

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<String> webProjects = webProjectService.getWebProjectsIdentifications(sessionUser.getUserId());
		for (final String wp : webProjects) {
			final KeyValuesDTO key = new KeyValuesDTO();
			final WebProjectDTO webProject = webProjectService.getWebProjectByName(wp, sessionUser.getUserId());
			key.setId(webProject.getId());
			key.setIdentification(wp);
			keyValues.add(key);
		}
		documentationSelection.setIdentification("webProject");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		final List<Viewer> viewers = viewerService.findAllViewers(sessionUser.getUserId());
		for (final Viewer viewer : viewers) {
			final KeyValuesDTO key = new KeyValuesDTO();
			key.setId(viewer.getId());
			key.setIdentification(viewer.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("visoresGIS");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		return documentationSelectionList;
	}

	@Override
	public void createDocumentationOntology() {
		final Ontology ontology = new Ontology();
		ontology.setId(ONTOLOGY_PLATFORMDOCUMENTATION);
		ontology.setIdentification(ONTOLOGY_PLATFORMDOCUMENTATION);
		ontology.setDescription("Ontology used to store the saved documentation results");
		ontology.setActive(true);
		ontology.setPublic(true);
		ontology.setUser(userService.getUser(ADMIN_USER));
		ontology.setJsonSchema(loadFromResources(ONTOLOGY_JSON_SCHEMA));
		ontologyService.createOntology(ontology, null);
		
	}

	@Override
	public List<DocumentationSearch> findDocumentationbyId(String applicationId, User sessionUser) {
		String query = "SELECT * FROM " + ONTOLOGY_PLATFORMDOCUMENTATION;
		if (applicationId != null && !applicationId.trim().equals("")) {
			query += " WHERE PlatformDocumentation.project = '" + applicationId + "'";
		} else {
			if (!sessionUser.getRole().getId().equals("ROLE_ADMINISTRATOR")) {
				query += " WHERE PlatformDocumentation.user = '" + sessionUser.getUserId() + "'";
			}

		}
		final List<DocumentationSearch> documentationSearchList = new ArrayList<DocumentationSearch>();

		try {
			final String documentationString = crudService.processQuery(query, ONTOLOGY_PLATFORMDOCUMENTATION,
					ApiOperation.Type.GET, "", "", USER_ADMINISTRATOR);

			final JSONArray documentationArray = new JSONArray(documentationString);

			final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

			for (int i = 0; i < documentationArray.length(); i++) {

				try {
					final JSONObject jsonObject = documentationArray.getJSONObject(i);

					if (jsonObject.has("PlatformDocumentation")) {

						final DocumentationSearch documentationSearch = new DocumentationSearch();

						final JSONObject documentationJson = new JSONObject(
								jsonObject.getJSONObject("PlatformDocumentation").toString());

						final Project project = projectService.getById(documentationJson.getString("project"));

						final JSONObject id = new JSONObject(jsonObject.get("_id").toString());

						if (project != null) {
							documentationSearch.setProjectId(documentationJson.getString("project"));
							documentationSearch.setProjectIdentification(project.getIdentification());
						} else {
							documentationSearch.setProjectId(documentationJson.getString("user"));
							documentationSearch.setProjectIdentification("-");
						}
						documentationSearch.setId(id.get("$oid").toString());
						documentationSearch.setIdentification(documentationJson.get("identification").toString());
						if (documentationJson.has("createdAt")) {
							documentationSearch
									.setCreatedAt(dateFormat.parse(documentationJson.get("createdAt").toString()));
						} else {
							final String dateString = documentationJson.get("date").toString();
							documentationSearch
									.setCreatedAt(dateFormat.parse(dateString.substring(0, dateString.length() - 5)));
						}
						if (documentationJson.has("updatedAt")) {
							documentationSearch
									.setUpdatedAt(dateFormat.parse(documentationJson.get("updatedAt").toString()));
						} else {
							final String dateString = documentationJson.get("date").toString();
							documentationSearch
									.setUpdatedAt(dateFormat.parse(dateString.substring(0, dateString.length() - 5)));
						}
						if (documentationJson.has("shortDescription")) {
							documentationSearch
									.setShortDescription(documentationJson.get("shortDescription").toString());
						} else {
							documentationSearch.setShortDescription("-");
						}
						documentationSearch.setOwner(documentationJson.get("user").toString());
						if (documentationJson.has("title")) {
							documentationSearch.setTitle(documentationJson.get("title").toString());
						} else {
							documentationSearch.setTitle("-");
						}
						documentationSearchList.add(documentationSearch);
					}

				} catch (final Exception e) {
					log.error("Error: " + e);
				}
			}
		} catch (final Exception e) {
			log.error("Error on get documentation", e);
		}
		return documentationSearchList;

	}

	@Override
	public DocumentationSaveDTO getInfoDocumentationById(String ontologyId, User user, String projectId) {

		final DocumentationSaveDTO documentationDTO = new DocumentationSaveDTO();

		final String documentationString = crudService.processQuery(
				"SELECT * FROM PlatformDocumentation WHERE _id=OID('" + projectId + "')", ontologyId,
				ApiOperation.Type.GET, "", "", USER_ADMINISTRATOR);

		final JSONArray documentationArray = new JSONArray(documentationString);
		final JSONObject documentationObject = documentationArray.getJSONObject(0);

		if (documentationObject.has("PlatformDocumentation")) {

			final JSONObject documentationJson = new JSONObject(
					documentationObject.getJSONObject("PlatformDocumentation").toString());
			final JSONObject idJSON = new JSONObject(documentationObject.get("_id").toString());

			if (idJSON.get("$oid").toString().equals(projectId)) {
				documentationDTO.setEntityId(documentationObject.get("_id").toString());
				List<DocumentationSelectionDTO> TotalTree;
				final Project project = projectService.getById(documentationJson.getString("project"));

				if (project != null) {
					documentationDTO.setProjectId(documentationJson.getString("project"));
					documentationDTO.setIdentification(project.getIdentification());
					documentationDTO.setIsApplicationChecked(true);
					documentationDTO.setProjectIdentification(project.getIdentification());
					TotalTree = this.getResources(project.getId(), user.getUserId());
				} else {
					documentationDTO.setProjectId(documentationJson.getString("user"));
					documentationDTO.setIdentification("-");
					documentationDTO.setIsApplicationChecked(false);
					documentationDTO.setProjectIdentification("");
					TotalTree = this.getConceptItems(user);
				}
				documentationDTO.setIdentification(documentationJson.get("identification").toString());
				if (documentationJson.has("createdAt")) {
					documentationDTO.setCreatedAt(documentationJson.get("createdAt").toString());
				} else {
					final String dateString = documentationJson.get("date").toString();
					documentationDTO.setCreatedAt(dateString.substring(0, dateString.length() - 5));
				}
				if (documentationJson.has("date")) {
					final String dateString = documentationJson.get("date").toString();
					if (dateString != "") {
						if (dateString.length() > 10) {
							documentationDTO.setDateDocument(dateString.substring(0, dateString.length() - 5));
						} else {
							documentationDTO.setDateDocument(dateString);
						}

					}

				}
				if (documentationJson.has("shortDescription")) {
					documentationDTO.setShortDescription(documentationJson.get("shortDescription").toString());
				} else {
					documentationDTO.setShortDescription("");
				}
				if (documentationJson.has("introduction")) {
					documentationDTO.setIntroduction(documentationJson.get("introduction").toString());
				} else {
					documentationDTO.setIntroduction("");
				}
				if (documentationJson.has("subtitle")) {
					documentationDTO.setSubtitle(documentationJson.get("subtitle").toString());
				} else {
					documentationDTO.setSubtitle("");
				}
				if (documentationJson.has("title")) {
					documentationDTO.setTitle(documentationJson.get("title").toString());
				} else {
					documentationDTO.setTitle("");
				}

				documentationDTO.setTotalTree(TotalTree);
				final JSONObject documentationValue = new JSONObject(documentationJson.get("documentation").toString());
				final JSONArray resourceValue = documentationValue.getJSONArray("resource");

				final List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<>();

				for (int i = 0; i < resourceValue.length(); i++) {
					final JSONObject jsonObject = resourceValue.getJSONObject(i);

					final DocumentationSelectionDTO entitiesDto = processJsonObject(jsonObject, "entities", "entities");
					final DocumentationSelectionDTO gadgetDto = processJsonObject(jsonObject, "gadget",
							"gadgetItemInfo");
					final DocumentationSelectionDTO digitalClientDto = processJsonObject(jsonObject, "digitalClient",
							"digitalClientItemInfo");
					final DocumentationSelectionDTO dataFlowDto = processJsonObject(jsonObject, "dataFlow",
							"dataFlowItemInfo");
					final DocumentationSelectionDTO digitalTwinDto = processJsonObject(jsonObject, "digitalTwin",
							"digitalTwinDeviceInfo");
					final DocumentationSelectionDTO dashboardDto = processJsonObject(jsonObject, "dashboard",
							"dashboardItemInfo");
					final DocumentationSelectionDTO flowsDto = processJsonObject(jsonObject, "flows",
							"flowDomainItemInfo");
					final DocumentationSelectionDTO notebooksDto = processJsonObject(jsonObject, "notebooks",
							"notebookItemInfo");
					final DocumentationSelectionDTO reportsDto = processJsonObject(jsonObject, "reports",
							"reportItemInfo");
					final DocumentationSelectionDTO rulesDto = processJsonObject(jsonObject, "rules", "rulesItemInfo");
					final DocumentationSelectionDTO gadgetTemplateDto = processJsonObject(jsonObject, "gadgetTemplate",
							"gadgetTemplateItemInfo");
					final DocumentationSelectionDTO gadgetDatasourcesDto = processJsonObject(jsonObject,
							"gadgetDatasources", "gadgetDatasourcesItemInfo");
					final DocumentationSelectionDTO bpmsDto = processJsonObject(jsonObject, "bpms", "bpmitemInfo");
					final DocumentationSelectionDTO serverlessDto = processJsonObject(jsonObject, "serverless",
							"serverlessItemInfo");
					final DocumentationSelectionDTO apisDto = processJsonObject(jsonObject, "apis", "apiDataDTO");
					final DocumentationSelectionDTO viewerDTO = processJsonObject(jsonObject, "viewer", "gisitemInfo");
					final DocumentationSelectionDTO webProjectDTO = processJsonObject(jsonObject, "webProject",
							"webProjectsItemInfo");
					// DocumentationSelectionDTO ontologyVirtualDatasourcesDTO =
					// processJsonObject(jsonObject, "ontologyVirtualDatasources",
					// "ontologyVirtualDatasourcesItemInfo");
					// DocumentationSelectionDTO diagramDTO = processJsonObject(jsonObject,
					// "diagram", null);

					if (entitiesDto != null) {
						documentationSelectionList.add(entitiesDto);
					}
					if (gadgetDto != null) {
						documentationSelectionList.add(gadgetDto);
					}
					if (digitalClientDto != null) {
						documentationSelectionList.add(digitalClientDto);
					}
					if (dataFlowDto != null) {
						documentationSelectionList.add(dataFlowDto);
					}
					if (digitalTwinDto != null) {
						documentationSelectionList.add(digitalTwinDto);
					}
					if (dashboardDto != null) {
						documentationSelectionList.add(dashboardDto);
					}
					if (flowsDto != null) {
						documentationSelectionList.add(flowsDto);
					}
					if (notebooksDto != null) {
						documentationSelectionList.add(notebooksDto);
					}
					if (reportsDto != null) {
						documentationSelectionList.add(reportsDto);
					}
					if (rulesDto != null) {
						documentationSelectionList.add(rulesDto);
					}
					if (gadgetTemplateDto != null) {
						documentationSelectionList.add(gadgetTemplateDto);
					}
					if (gadgetDatasourcesDto != null) {
						documentationSelectionList.add(gadgetDatasourcesDto);
					}
					if (bpmsDto != null) {
						documentationSelectionList.add(bpmsDto);
					}
					if (serverlessDto != null) {
						documentationSelectionList.add(serverlessDto);
					}
					if (apisDto != null) {
						documentationSelectionList.add(apisDto);
					}
					if (viewerDTO != null) {
						documentationSelectionList.add(viewerDTO);
					}
					if (webProjectDTO != null) {
						documentationSelectionList.add(webProjectDTO);
						// if (diagramDTO != null) documentationSelectionList.add(diagramDTO);
						// if (ontologyVirtualDatasourcesDTO != null)
						// documentationSelectionList.add(ontologyVirtualDatasourcesDTO);
					}
				}

				documentationDTO.setDataSelectedTotalTree(documentationSelectionList);
			}

		}
		return documentationDTO;
	}

	@Override
	public DocumentationSaveDTO getInfoDocumentationByIdentification(String ontologyId, User user,
			String identification) {

		final DocumentationSaveDTO documentationDTO = new DocumentationSaveDTO();

		final String documentationString = crudService
				.processQuery("SELECT * FROM PlatformDocumentation WHERE PlatformDocumentation.identification='"
						+ identification + "'", ontologyId, ApiOperation.Type.GET, "", "", USER_ADMINISTRATOR);

		final JSONArray documentationArray = new JSONArray(documentationString);

		final JSONObject documentationObject = documentationArray.getJSONObject(0);

		if (documentationObject.has("PlatformDocumentation")) {

			final JSONObject documentationJson = new JSONObject(
					documentationObject.getJSONObject("PlatformDocumentation").toString());
			final JSONObject idJSON = new JSONObject(documentationObject.get("_id").toString());
			if (documentationJson.get("identification").toString().equals(identification)) {
				documentationDTO.setEntityId(idJSON.getString("$oid"));
				List<DocumentationSelectionDTO> TotalTree;
				final Project project = projectService.getById(documentationJson.getString("project"));

				if (project != null) {
					documentationDTO.setProjectId(documentationJson.getString("project"));
					documentationDTO.setIdentification(project.getIdentification());
					documentationDTO.setIsApplicationChecked(true);
					documentationDTO.setProjectIdentification(project.getIdentification());
					TotalTree = this.getResources(project.getId(), user.getUserId());
				} else {
					documentationDTO.setProjectId(documentationJson.getString("user"));
					documentationDTO.setIdentification("-");
					documentationDTO.setIsApplicationChecked(false);
					documentationDTO.setProjectIdentification("");
					TotalTree = this.getConceptItems(user);
				}
				documentationDTO.setIdentification(documentationJson.get("identification").toString());
				if (documentationJson.has("createdAt")) {
					documentationDTO.setCreatedAt(documentationJson.get("createdAt").toString());
				} else {
					final String dateString = documentationJson.get("date").toString();
					documentationDTO.setCreatedAt(dateString.substring(0, dateString.length() - 5));
				}
				if (documentationJson.has("date")) {
					final String dateString = documentationJson.get("date").toString();
					if (dateString != "") {
						if (dateString.length() > 10) {
							documentationDTO.setDateDocument(dateString.substring(0, dateString.length() - 5));
						} else {
							documentationDTO.setDateDocument(dateString);
						}
					}
				}
				if (documentationJson.has("shortDescription")) {
					documentationDTO.setShortDescription(documentationJson.get("shortDescription").toString());
				} else {
					documentationDTO.setShortDescription("");
				}
				if (documentationJson.has("introduction")) {
					documentationDTO.setIntroduction(documentationJson.get("introduction").toString());
				} else {
					documentationDTO.setIntroduction("");
				}
				if (documentationJson.has("subtitle")) {
					documentationDTO.setSubtitle(documentationJson.get("subtitle").toString());
				} else {
					documentationDTO.setSubtitle("");
				}
				if (documentationJson.has("title")) {
					documentationDTO.setTitle(documentationJson.get("title").toString());
				} else {
					documentationDTO.setTitle("");
				}

				documentationDTO.setTotalTree(TotalTree);
				final JSONObject documentationValue = new JSONObject(documentationJson.get("documentation").toString());
				final JSONArray resourceValue = documentationValue.getJSONArray("resource");

				final List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<>();

				for (int i = 0; i < resourceValue.length(); i++) {
					final JSONObject jsonObject = resourceValue.getJSONObject(i);

					final DocumentationSelectionDTO entitiesDto = processJsonObject(jsonObject, "entities", "entities");
					final DocumentationSelectionDTO gadgetDto = processJsonObject(jsonObject, "gadget",
							"gadgetItemInfo");
					final DocumentationSelectionDTO digitalClientDto = processJsonObject(jsonObject, "digitalClient",
							"digitalClientItemInfo");
					final DocumentationSelectionDTO dataFlowDto = processJsonObject(jsonObject, "dataFlow",
							"dataFlowItemInfo");
					final DocumentationSelectionDTO digitalTwinDto = processJsonObject(jsonObject, "digitalTwin",
							"digitalTwinDeviceInfo");
					final DocumentationSelectionDTO dashboardDto = processJsonObject(jsonObject, "dashboard",
							"dashboardItemInfo");
					final DocumentationSelectionDTO flowsDto = processJsonObject(jsonObject, "flows",
							"flowDomainItemInfo");
					final DocumentationSelectionDTO notebooksDto = processJsonObject(jsonObject, "notebooks",
							"notebookItemInfo");
					final DocumentationSelectionDTO reportsDto = processJsonObject(jsonObject, "reports",
							"reportItemInfo");
					final DocumentationSelectionDTO rulesDto = processJsonObject(jsonObject, "rules", "rulesItemInfo");
					final DocumentationSelectionDTO gadgetTemplateDto = processJsonObject(jsonObject, "gadgetTemplate",
							"gadgetTemplateItemInfo");
					final DocumentationSelectionDTO gadgetDatasourcesDto = processJsonObject(jsonObject,
							"gadgetDatasources", "gadgetDatasourcesItemInfo");
					final DocumentationSelectionDTO bpmsDto = processJsonObject(jsonObject, "bpms", "bpmitemInfo");
					final DocumentationSelectionDTO serverlessDto = processJsonObject(jsonObject, "serverless",
							"serverlessItemInfo");
					final DocumentationSelectionDTO apisDto = processJsonObject(jsonObject, "apis", "apiDataDTO");
					final DocumentationSelectionDTO viewerDTO = processJsonObject(jsonObject, "viewer", "gisitemInfo");
					final DocumentationSelectionDTO webProjectDTO = processJsonObject(jsonObject, "webProject",
							"webProjectsItemInfo");
					// DocumentationSelectionDTO ontologyVirtualDatasourcesDTO =
					// processJsonObject(jsonObject, "ontologyVirtualDatasources",
					// "ontologyVirtualDatasourcesItemInfo");
					// DocumentationSelectionDTO diagramDTO = processJsonObject(jsonObject,
					// "diagram", null);

					if (entitiesDto != null) {
						documentationSelectionList.add(entitiesDto);
					}
					if (gadgetDto != null) {
						documentationSelectionList.add(gadgetDto);
					}
					if (digitalClientDto != null) {
						documentationSelectionList.add(digitalClientDto);
					}
					if (dataFlowDto != null) {
						documentationSelectionList.add(dataFlowDto);
					}
					if (digitalTwinDto != null) {
						documentationSelectionList.add(digitalTwinDto);
					}
					if (dashboardDto != null) {
						documentationSelectionList.add(dashboardDto);
					}
					if (flowsDto != null) {
						documentationSelectionList.add(flowsDto);
					}
					if (notebooksDto != null) {
						documentationSelectionList.add(notebooksDto);
					}
					if (reportsDto != null) {
						documentationSelectionList.add(reportsDto);
					}
					if (rulesDto != null) {
						documentationSelectionList.add(rulesDto);
					}
					if (gadgetTemplateDto != null) {
						documentationSelectionList.add(gadgetTemplateDto);
					}
					if (gadgetDatasourcesDto != null) {
						documentationSelectionList.add(gadgetDatasourcesDto);
					}
					if (bpmsDto != null) {
						documentationSelectionList.add(bpmsDto);
					}
					if (serverlessDto != null) {
						documentationSelectionList.add(serverlessDto);
					}
					if (apisDto != null) {
						documentationSelectionList.add(apisDto);
					}
					if (viewerDTO != null) {
						documentationSelectionList.add(viewerDTO);
					}
					if (webProjectDTO != null) {
						documentationSelectionList.add(webProjectDTO);
						// if (diagramDTO != null) documentationSelectionList.add(diagramDTO);
						// if (ontologyVirtualDatasourcesDTO != null)
						// documentationSelectionList.add(ontologyVirtualDatasourcesDTO);
					}
				}

				documentationDTO.setDataSelectedTotalTree(documentationSelectionList);
			}

		}
		return documentationDTO;
	}

	private DocumentationSelectionDTO processJsonObject(JSONObject jsonObject, String key, String itemInfoKey) {
		if (jsonObject.has(key) && !jsonObject.isNull(key)) {
			JSONArray itemArray;
			if (itemInfoKey == null) {
				itemArray = jsonObject.optJSONArray(key);
				if (itemArray == null) {
					final JSONObject itemObject = jsonObject.optJSONObject(key);
					if (itemObject != null) {
						itemArray = new JSONArray();
						itemArray.put(itemObject);
					}
				}
			} else {
				final JSONObject nestedObject = jsonObject.optJSONObject(key);
				if (nestedObject != null && nestedObject.has(itemInfoKey) && !nestedObject.isNull(itemInfoKey)) {
					itemArray = nestedObject.optJSONArray(itemInfoKey);
					if (itemArray == null) {
						final JSONObject itemObject = nestedObject.optJSONObject(itemInfoKey);
						if (itemObject != null) {
							itemArray = new JSONArray();
							itemArray.put(itemObject);
						}
					}
				} else {
					itemArray = null;
				}
			}
			if (itemArray != null) {
				final DocumentationSelectionDTO documentationSelectionDTO = new DocumentationSelectionDTO();
				if (key.equals("viewer")) {
					documentationSelectionDTO.setIdentification("visoresGIS");
				} else if (key.equals("gadget")) {
					documentationSelectionDTO.setIdentification("gadgets");
				} else if (key.equals("digitalClient")) {
					documentationSelectionDTO.setIdentification("digitalClients");
				} else if (key.equals("dataFlow")) {
					documentationSelectionDTO.setIdentification("dataflows");
				} else if (key.equals("digitalTwin")) {
					documentationSelectionDTO.setIdentification("digitalTwins");
				} else if (key.equals("dashboard")) {
					documentationSelectionDTO.setIdentification("dashboards");
				} else if (key.equals("notebooks")) {
					documentationSelectionDTO.setIdentification("notebook");
				} else if (key.equals("gadgetTemplate")) {
					documentationSelectionDTO.setIdentification("gadgetTemplates");
				} else {
					documentationSelectionDTO.setIdentification(key);
				}

				final List<KeyValuesDTO> keyValuesList = new ArrayList<>();
				for (int j = 0; j < itemArray.length(); j++) {
					final JSONObject itemObject = itemArray.getJSONObject(j);
					final String identification = itemObject.optString("identification", null);
					final String id = itemObject.optString("id", null);

					final KeyValuesDTO keyValueDTO = new KeyValuesDTO();
					keyValueDTO.setIdentification(identification);
					keyValueDTO.setId(id);
					keyValuesList.add(keyValueDTO);
				}
				documentationSelectionDTO.setKeyValues(keyValuesList);
				return documentationSelectionDTO;
			}
		}
		return null;
	}

	@Override
	public String compareTree(List<DocumentationSelectionDTO> dataSelectedTotalTree,
			List<DocumentationSelectionDTO> totalTree) {

		String jsonResult = null;

		// Construir identifications a partir de totalTree
		final List<String> identifications = new ArrayList<>();
		for (final DocumentationSelectionDTO dto : totalTree) {
			identifications.add(dto.getIdentification());
		}

		final Map<String, List<String>> resultMap = new HashMap<>();

		for (final DocumentationSelectionDTO dto : dataSelectedTotalTree) {
			final String identification = dto.getIdentification();

			if (resultMap.containsKey(identification)) {
				for (final KeyValuesDTO kv : dto.getKeyValues()) {
					resultMap.get(identification).add(kv.getId());
				}
			} else {
				final List<String> ids = new ArrayList<>();
				for (final KeyValuesDTO kv : dto.getKeyValues()) {
					ids.add(kv.getId());
				}
				resultMap.put(identification, ids);
			}
		}

		for (final String identification : identifications) {
			if (!resultMap.containsKey(identification)) {
				resultMap.put(identification, new ArrayList<>());
			}
		}

		final ObjectMapper objectMapper = new ObjectMapper();
		try {
			jsonResult = objectMapper.writeValueAsString(resultMap);
			System.out.println(jsonResult);
			return jsonResult;
		} catch (final Exception e) {
			e.printStackTrace();
		}
		return jsonResult;
	}

	@Override
	public Boolean existIdentification(String identification, User user) {
		final Ontology ontology = ontologyService.getOntologyByIdentification(ONTOLOGY_PLATFORMDOCUMENTATION,
				USER_ADMINISTRATOR);
		final String upperIdentification = identification.toUpperCase();
		final String documentationString = crudService.processQuery(
				"SELECT * FROM PlatformDocumentation where UPPER(PlatformDocumentation.identification) ='"
						+ upperIdentification + "'",
				ontology.getId(), ApiOperation.Type.GET, "", "", USER_ADMINISTRATOR);
		Boolean existIdnetification;
		if (documentationString.length() > 10) {
			existIdnetification = true;
		} else {
			existIdnetification = false;
		}
		return existIdnetification;
	}

	@Override
	public Boolean existId(String id, User user) {
		final Ontology ontology = ontologyService.getOntologyByIdentification(ONTOLOGY_PLATFORMDOCUMENTATION,
				USER_ADMINISTRATOR);
		final String documentationString = crudService.processQuery(
				"SELECT * FROM PlatformDocumentation WHERE _id=OID('" + id + "')", ontology.getId(),
				ApiOperation.Type.GET, "", "", USER_ADMINISTRATOR);

		Boolean existId;
		if (documentationString.length() > 35) {
			existId = true;
		} else {
			existId = false;
		}
		return existId;
	}

	@Override
	public String getDocumentJsonById(User user, String id) {
		final Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,
				USER_ADMINISTRATOR);
		final String documentationString = crudService.processQuery(
				"SELECT * FROM PlatformDocumentation WHERE _id=OID('" + id + "')", ontology.getId(),
				ApiOperation.Type.GET, "", "", USER_ADMINISTRATOR);
		return documentationString;
	}

	@Override
	public String getDocumentJsonByIdentification(User user, String identification) {
		final Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,
				USER_ADMINISTRATOR);
		final String documentationString = crudService
				.processQuery(
						"SELECT * FROM PlatformDocumentation WHERE PlatformDocumentation.identification='"
								+ identification + "'",
						ontology.getId(), ApiOperation.Type.GET, "", "", USER_ADMINISTRATOR);
		return documentationString;
	}

	@Override
	public String getAllDocumentJson(User user) {
		final Ontology ontology = ontologyService.getOntologyByIdentification(PLATFORM_DOCUMENTATION,
				USER_ADMINISTRATOR);
		final String documentationString = crudService.processQuery("SELECT * FROM PlatformDocumentation",
				ontology.getId(), ApiOperation.Type.GET, "", "", USER_ADMINISTRATOR);
		return documentationString;
	}

	@Override
	public String validateInsertDocumentation(DocumentationSaveDTO documentationSave) {
		if (documentationSave.getIdentification().length() < 5
				|| documentationSave.getIdentification().matches(".*[^a-zA-Z0-9].*")) {
			return "The identification must be at least 5 characters long and cannot contain spaces or special characters";
		} else if (documentationSave.getTitle().length() < 5) {
			return "The Title must be at least 5 characters long ";
		} else if (documentationSave.getShortDescription().length() < 5) {
			return "The Short Descripction must be at least 5 characters long ";
		}

		new SimpleDateFormat("MM/dd/yyyy").setLenient(false);
		try {
			new SimpleDateFormat("MM/dd/yyyy").parse(documentationSave.getDateDocument());
		} catch (final java.text.ParseException e) {
			return "The date entered is not correct. Here is an example: 06/15/2024";
		}

		return null;
	}

	@Override
	public String validateUpdateDocumentation(DocumentationSaveDTO documentationSave) {
		if (documentationSave.getTitle().length() < 5) {
			return "The Title must be at least 5 characters long ";
		} else if (documentationSave.getShortDescription().length() < 5) {
			return "The Short Descripction must be at least 5 characters long ";
		}
		new SimpleDateFormat("MM/dd/yyyy").setLenient(false);
		try {
			new SimpleDateFormat("MM/dd/yyyy").parse(documentationSave.getDateDocument());
		} catch (final java.text.ParseException e) {
			return "The date entered is not correct. Here is an example: 06/15/2024";
		}

		return null;
	}

	@Override
	public Boolean validateApplication(String projectId) {

		final Project pr = projectService.getById(projectId);
		if (pr == null) {
			return false;
		} else {
			return true;
		}

	}

	@Override
	public String processQueryDelete(String oid, String user) {
		return crudService.processQuery("", PLATFORM_DOCUMENTATION, ApiOperation.Type.DELETE, "", oid,
				USER_ADMINISTRATOR);
	}

	@Override
	public String processQueryCreate(String data, User sessionUser) {
		final String response = crudService.processQuery("", PLATFORM_DOCUMENTATION, ApiOperation.Type.POST, data, "",
				USER_ADMINISTRATOR);
		return response;
	}

	@Override
	public String processQueryUpdate(String data, User sessionUser, String id) {
		final String response = crudService.processQuery("", PLATFORM_DOCUMENTATION, ApiOperation.Type.PUT, data, id,
				USER_ADMINISTRATOR);
		return response;
	}
	
	private String loadFromResources(String name) {
		try {
			return new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource(name).toURI())),
					StandardCharsets.UTF_8);

		} catch (final Exception e) {
			try {
				return new String(IOUtils.toString(getClass().getClassLoader().getResourceAsStream(name)).getBytes(),
						StandardCharsets.UTF_8);
			} catch (final IOException e1) {
				log.error("**********************************************");
				log.error("Error loading resource: " + name + ".Please check if this error affect your database");
				log.error(e.getMessage());
				return null;
			}
		}
	}

}
