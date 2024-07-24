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
package com.minsait.onesait.platform.business.services.documentation;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.jline.utils.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.documentation.dto.ApplicationsDTO;
import com.minsait.onesait.platform.business.services.documentation.dto.DocumentationSelectionDTO;
import com.minsait.onesait.platform.business.services.documentation.dto.KeyValuesDTO;
import com.minsait.onesait.platform.config.model.Api;
import com.minsait.onesait.platform.config.model.BPMTenant;
import com.minsait.onesait.platform.config.model.BinaryFile;
import com.minsait.onesait.platform.config.model.ClientPlatform;
import com.minsait.onesait.platform.config.model.Dashboard;
import com.minsait.onesait.platform.config.model.DigitalTwinDevice;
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
import com.minsait.onesait.platform.config.services.digitaltwin.device.DigitalTwinDeviceService;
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

@Service
public class DocumentationServiceImpl implements DocumentationService {

	@Autowired
	private ProjectService projectService;

	@Autowired
	private DashboardService dashboardService;

	@Autowired
	private FlowDomainService flowDomainService;

	@Autowired(required=false)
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
	private DigitalTwinDeviceService deviceService;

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

	@Override
	public List<DocumentationSelectionDTO> getResources(String projectId, String userId) {

		DocumentationSelectionDTO api = new DocumentationSelectionDTO();
		DocumentationSelectionDTO dashboard = new DocumentationSelectionDTO();
		DocumentationSelectionDTO clientPlatform = new DocumentationSelectionDTO();
		DocumentationSelectionDTO dataFlow = new DocumentationSelectionDTO();
		DocumentationSelectionDTO digitalTwinDevice = new DocumentationSelectionDTO();
		DocumentationSelectionDTO ontologyVirtualDatasource = new DocumentationSelectionDTO();
		DocumentationSelectionDTO ontology = new DocumentationSelectionDTO();
		DocumentationSelectionDTO gadgetTemplate = new DocumentationSelectionDTO();
		DocumentationSelectionDTO report = new DocumentationSelectionDTO();
		DocumentationSelectionDTO gadgetDatasource = new DocumentationSelectionDTO();
		DocumentationSelectionDTO gadget = new DocumentationSelectionDTO();
		DocumentationSelectionDTO flowDomain = new DocumentationSelectionDTO();
		DocumentationSelectionDTO binaryFile = new DocumentationSelectionDTO();
		DocumentationSelectionDTO notebook = new DocumentationSelectionDTO();
		DocumentationSelectionDTO bpmTenant = new DocumentationSelectionDTO();
		DocumentationSelectionDTO serverless = new DocumentationSelectionDTO();
		DocumentationSelectionDTO webProject = new DocumentationSelectionDTO();
		DocumentationSelectionDTO droolsRule = new DocumentationSelectionDTO();
		DocumentationSelectionDTO viewer = new DocumentationSelectionDTO();

		List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<DocumentationSelectionDTO>();

		List<KeyValuesDTO> apiList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> dashboardList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> clientPlatformList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> digitalTwinDeviceList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> ontologyVirtualDatasourceList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> ontologyList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> gadgetTemplateList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> reportList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> gadgetDatasourceList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> gadgetList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> flowDomainList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> binaryFileList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> notebookList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> bpmTenantList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> serverlessList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> webProjectList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> droolsRuleList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> viewerList = new ArrayList<KeyValuesDTO>();
		List<KeyValuesDTO> dataflowList = new ArrayList<KeyValuesDTO>();

		final Set<ProjectResourceAccess> pr = projectService.getById(projectId).getProjectResourceAccesses();
		for (ProjectResourceAccess resource : pr) {

			OPResource targetResource = resource.getResource();

			if (targetResource instanceof Api) {
				apiList.add(getResources(resource));
			} else if (targetResource instanceof Dashboard) {
				dashboardList.add(getResources(resource));
			} else if (targetResource instanceof ClientPlatform) {
				clientPlatformList.add(getResources(resource));
			} else if (targetResource instanceof DigitalTwinDevice) {
				digitalTwinDeviceList.add(getResources(resource));
			} else if (targetResource instanceof OntologyVirtualDatasource) {
				ontologyVirtualDatasourceList.add(getResources(resource));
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
				binaryFileList.add(getResources(resource));
			} else if (targetResource instanceof Notebook) {
				notebookList.add(getResources(resource));
			} else if (targetResource instanceof Pipeline) {
				dataflowList.add(getResources(resource));
			}
			// TODO --> Extraer serverless utilizando API REST del módulo serverless
			// TODO --> Extraer dataflows del API del Streamsets
		}

		KeyValuesDTO webProjectKeyValue = new KeyValuesDTO();
		if (projectService.getById(projectId).getWebProject() != null) {
			webProjectKeyValue.setId(projectService.getById(projectId).getWebProject().getId());
			webProjectKeyValue.setIdentification(projectService.getById(projectId).getWebProject().getIdentification());
			webProjectList.add(webProjectKeyValue);
		}

		List<Viewer> allViewer = viewerService.findAllViewers(userId);
		for (Viewer viewerForLoop : allViewer) {
			KeyValuesDTO keyValuesViewer = new KeyValuesDTO();
			keyValuesViewer.setIdentification(viewerForLoop.getIdentification());
			keyValuesViewer.setId(viewerForLoop.getId());
			viewerList.add(keyValuesViewer);
		}

		List<DroolsRule> rules = droolsRuleService.getAllRules();
		for (DroolsRule rule : rules) {
			KeyValuesDTO keyValuesDTO = new KeyValuesDTO();
			keyValuesDTO.setId(rule.getId());
			keyValuesDTO.setIdentification(rule.getIdentification());
			droolsRuleList.add(keyValuesDTO);
		}

		KeyValuesDTO keyValuesBpm = new KeyValuesDTO();
		List<BPMTenant> bpm = bPMTenantService.getTenantsForUser(userId);

		for (BPMTenant bpmId : bpm) {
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
		ontologyVirtualDatasource.setKeyValues(ontologyVirtualDatasourceList);
		ontologyVirtualDatasource.setIdentification("ontologyVirtualDatasources");
		ontology.setKeyValues(ontologyList);
		ontology.setIdentification("entities");
		gadgetTemplate.setKeyValues(gadgetTemplateList);
		gadgetTemplate.setIdentification("gadgetTemplates");
		report.setKeyValues(reportList);
		report.setIdentification("reports");
		gadgetDatasource.setKeyValues(gadgetDatasourceList);
		gadgetDatasource.setIdentification("gadgetDatasources");
		gadget.setKeyValues(gadgetList);
		gadget.setIdentification("gadgets");
		flowDomain.setKeyValues(flowDomainList);
		flowDomain.setIdentification("flows");
		binaryFile.setKeyValues(binaryFileList);
		binaryFile.setIdentification("binaryFiles");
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
		documentationSelectionList.add(ontologyVirtualDatasource);
		documentationSelectionList.add(ontology);
		documentationSelectionList.add(gadgetTemplate);
		documentationSelectionList.add(report);
		documentationSelectionList.add(gadgetDatasource);
		documentationSelectionList.add(gadget);
		documentationSelectionList.add(flowDomain);
		documentationSelectionList.add(binaryFile);
		documentationSelectionList.add(notebook);
		documentationSelectionList.add(bpmTenant);
		documentationSelectionList.add(webProject);
		documentationSelectionList.add(droolsRule);
		documentationSelectionList.add(viewer);

		return documentationSelectionList;
	}

	@Override
	public List<DocumentationSelectionDTO> getSpecificResources(String projectId, String userId) {

		DocumentationSelectionDTO flowDomain = new DocumentationSelectionDTO();
		DocumentationSelectionDTO dataflows = new DocumentationSelectionDTO();
		DocumentationSelectionDTO clientPlatform = new DocumentationSelectionDTO();

		List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<DocumentationSelectionDTO>();

		List<KeyValuesDTO> flowDomainList = new ArrayList<KeyValuesDTO>();

		List<KeyValuesDTO> clientPlatformList = new ArrayList<KeyValuesDTO>();

		List<KeyValuesDTO> dataflowList = new ArrayList<KeyValuesDTO>();

		if (projectId.equals("administrator") || projectId.equals("developer") || projectId.equals("analytics")) {
			
		}else {
			final Set<ProjectResourceAccess> pr = projectService.getById(projectId).getProjectResourceAccesses();
			for (ProjectResourceAccess resource : pr) {
	
				OPResource targetResource = resource.getResource();
	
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

		List<Project> projectList = projectService.getAllProjects();
		return projectList;
	}

	@Override
	public String projectCount(List<Project> allProject) {

		int num = allProject.size();
		String numString = Integer.toString(num);

		return numString;
	}

	@Override
	public List<ApplicationsDTO> getApplicationDto(List<Project> projects, User sessionUser) {

		List<ApplicationsDTO> applicationList = new ArrayList<ApplicationsDTO>();

		if (userService.isUserAdministrator(sessionUser)) {
			for (Project project : projects) {

				ApplicationsDTO application = new ApplicationsDTO();
				application.setIdentification(project.getIdentification());
				application.setUser(project.getUser().getUserId());
				application.setDescription(project.getDescription());
				application.setId(project.getId());

				applicationList.add(application);
			}
		} else {
			List<Project> applicationListNoAdminUser = projectService
					.getProjectsForUser(sessionUser.getId().toString());

			for (Project project : applicationListNoAdminUser) {
				ApplicationsDTO application = new ApplicationsDTO();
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
		KeyValuesDTO resourceValues = new KeyValuesDTO();
		resourceValues.setId(resource.getResource().getId());
		resourceValues.setIdentification(resource.getResource().getIdentification());
		return resourceValues;
	}

	public JSONArray getAllOntology() {

		JSONArray ontologyListArray = new JSONArray();

		List<Ontology> ontologyList = ontologyService.getAllOntologies(null);

		for (Ontology ontology : ontologyList) {
			JSONObject ontologyObject = new JSONObject();
			String ontologyIdentificator = ontology.getIdentification();

			ontologyObject.put("ontology", ontologyIdentificator);
			ontologyListArray.put(ontologyObject);

		}
		return ontologyListArray;
	}

	public JSONArray getNewProjects(JSONArray projectListArray) {

		JSONArray newProjectArray = new JSONArray();
		Date date = new Date();

		for (int i = 0; i < projectListArray.length(); i++) {

			String projectIdentificator = projectListArray.getJSONObject(i).getString("project");
			Project project = projectService.getById(projectIdentificator);

			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);

			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(project.getCreatedAt());

			if (calendar2.after(calendar)) {
				JSONObject newProject = new JSONObject();
				newProject.put("projetc", projectListArray.get(i));
				newProjectArray.put(newProject);
			}
		}

		return newProjectArray;
	}

	public JSONArray getNewOntologies(JSONArray ontologyListArray) {

		JSONArray newOntologyArray = new JSONArray();
		Date date = new Date();

		for (int i = 0; i < ontologyListArray.length(); i++) {

			String ontologyIdentificator = ontologyListArray.getJSONObject(i).getString("ontology");
			Ontology ontology = ontologyService.getOntologyByIdentification(ontologyIdentificator);

			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);

			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(ontology.getCreatedAt());

			if (calendar2.after(calendar)) {
				JSONObject newOntology = new JSONObject();
				newOntology.put("projetc", ontologyListArray.get(i));
				newOntologyArray.put(newOntology);
			}
		}

		return newOntologyArray;
	}

	@Override
	public List<DocumentationSelectionDTO> getConceptItems(User sessionUser) {

		List<DocumentationSelectionDTO> documentationSelectionList = new ArrayList<DocumentationSelectionDTO>();

		DocumentationSelectionDTO documentationSelection = new DocumentationSelectionDTO();
		List<Ontology> ontologyList = ontologyService.getAllOntologies(sessionUser.getUserId());
		List<KeyValuesDTO> keyValues = new ArrayList<KeyValuesDTO>();
		for (Ontology ontology : ontologyList) {
			KeyValuesDTO key = new KeyValuesDTO();
			key.setId(ontology.getId());
			key.setIdentification(ontology.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("entities");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<Api> apiList = apiManagerService.getAllApis(sessionUser);
		for (Api api : apiList) {
			KeyValuesDTO key = new KeyValuesDTO();
			key.setId(api.getId());
			key.setIdentification(api.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("apis");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<String> gadgetsIdentification = gadgetService.getAllIdentificationsByUser(sessionUser.getUserId());
		for (String identification : gadgetsIdentification) {
			KeyValuesDTO key = new KeyValuesDTO();
			Gadget gadget = gadgetService.getGadgetByIdentification(sessionUser.getUserId(), identification);
			key.setId(gadget.getId());
			key.setIdentification(identification);
			keyValues.add(key);

		}
		documentationSelection.setIdentification("gadgets");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<ClientPlatform> digitalClients = clientPlatformService.getclientPlatformsByUser(sessionUser);
		for (ClientPlatform client : digitalClients) {
			KeyValuesDTO key = new KeyValuesDTO();
			key.setId(client.getId());
			key.setIdentification(client.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("digitalClients");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<String> dataFlows = dataflowService.getIdentificationByUser(sessionUser.getUserId());
		for (String identification : dataFlows) {
			KeyValuesDTO key = new KeyValuesDTO();
			Pipeline dataflow = dataflowService.getPipelineByIdentification(identification);
			key.setIdentification(identification);
			key.setId(dataflow.getId());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("dataflows");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<DigitalTwinDevice> digitalTwins = deviceService.getAllByUserId(sessionUser.getUserId());
		for (DigitalTwinDevice digitalTwinDevice : digitalTwins) {
			KeyValuesDTO key = new KeyValuesDTO();
			key.setId(digitalTwinDevice.getId());
			key.setIdentification(digitalTwinDevice.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("digitalTwins");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<Dashboard> dashboards = dashboardService.getByUserId(sessionUser.getUserId());
		for (Dashboard dashboard : dashboards) {
			KeyValuesDTO key = new KeyValuesDTO();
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
		List<FlowDomain> flows = flowDomainService.getFlowDomainByUser(sessionUser);
		for (FlowDomain flow : flows) {
			KeyValuesDTO key = new KeyValuesDTO();
			key.setId(flow.getId());
			key.setIdentification(flow.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("flows");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<Notebook> notebooks = notebookService.getNotebooks(sessionUser.getUserId());
		for (Notebook notebook : notebooks) {
			KeyValuesDTO key = new KeyValuesDTO();
			key.setId(notebook.getId());
			key.setIdentification(notebook.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("notebook");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<Report> reports = reportService.findAllActiveReportsByUserId(sessionUser.getUserId());
		for (Report report : reports) {
			KeyValuesDTO key = new KeyValuesDTO();
			key.setId(report.getId());
			key.setIdentification(report.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("reports");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<DroolsRule> rules = droolsRuleService.getAllRules();
		List<String> rulesId = new ArrayList<String>();
		for (DroolsRule rule : rules) {
			if (sessionUser.getUserId().equals(rule.getUser().getUserId())) {
				rulesId.add(rule.getIdentification());
				KeyValuesDTO key = new KeyValuesDTO();
				key.setId(rule.getId());
				key.setIdentification(rule.getIdentification());
				keyValues.add(key);
			}
		}

		documentationSelection.setIdentification("rules");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<GadgetTemplate> gadgetsTemplates = gadgetTemplateService.getUserGadgetTemplate(sessionUser.getUserId());
		for (GadgetTemplate gadgetTemplate : gadgetsTemplates) {
			KeyValuesDTO key = new KeyValuesDTO();
			key.setId(gadgetTemplate.getId());
			key.setIdentification(gadgetTemplate.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("gadgetTemplates");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<BPMTenant> bpms = bPMTenantService.getTenantsForUser(sessionUser.getUserId());
		for (BPMTenant bpm : bpms) {
			KeyValuesDTO key = new KeyValuesDTO();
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
		if (keyValues != null ) {
			documentationSelection.setIdentification("serverless");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		}else {
			Log.warn("Bean not inyected");
		}
		
		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<String> webProjects = webProjectService.getWebProjectsIdentifications(sessionUser.getUserId());
		for (String wp : webProjects) {
			KeyValuesDTO key = new KeyValuesDTO();
			WebProjectDTO webProject = webProjectService.getWebProjectByName(wp, sessionUser.getUserId());
			key.setId(webProject.getId());
			key.setIdentification(wp);
			keyValues.add(key);
		}
		documentationSelection.setIdentification("webProject");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		documentationSelection = new DocumentationSelectionDTO();
		keyValues = new ArrayList<KeyValuesDTO>();
		List<Viewer> viewers = viewerService.findAllViewers(sessionUser.getUserId());
		for (Viewer viewer : viewers) {
			KeyValuesDTO key = new KeyValuesDTO();
			key.setId(viewer.getId());
			key.setIdentification(viewer.getIdentification());
			keyValues.add(key);
		}
		documentationSelection.setIdentification("visoresGIS");
		documentationSelection.setKeyValues(keyValues);
		documentationSelectionList.add(documentationSelection);

		return documentationSelectionList;
	}
}