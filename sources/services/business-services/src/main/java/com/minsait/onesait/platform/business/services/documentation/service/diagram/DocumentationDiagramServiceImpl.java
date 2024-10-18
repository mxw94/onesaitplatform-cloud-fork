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
package com.minsait.onesait.platform.business.services.documentation.service.diagram;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.minsait.onesait.platform.business.services.documentation.diagram.DiagramComposer;
import com.minsait.onesait.platform.business.services.documentation.service.apimanager.dto.ApiDTO;
import com.minsait.onesait.platform.business.services.documentation.service.apimanager.dto.ApiDataDTO;
import com.minsait.onesait.platform.business.services.documentation.service.bpm.dto.BPMItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.bpm.dto.BPMsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.client.dto.DigitalClientItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.client.dto.DigitalClientsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dashboard.dto.DashboardItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dashboard.dto.DashboardsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dataflow.dto.DataFlowItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dataflow.dto.DataFlowsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.digitaltwin.dto.DigitalTwinDeviceitemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.digitaltwin.dto.DigitalTwinDevicesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.flow.dto.FlowDomainItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.flow.dto.FlowDomainsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.gadget.dto.GadgetItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.gadget.dto.GadgetsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.gadgettemplate.dto.GadgetTemplateItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.gadgettemplate.dto.GadgetTemplatesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.notebook.dto.NotebookItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.notebook.dto.NotebooksInfo;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.dto.EntitiesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.dto.EntityItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.report.dto.ReportItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.report.dto.ReportsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.rules.dto.RulesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.rules.dto.RulesItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.dto.ServerlessInfo;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.dto.ServerlessItemInfo;


@Service
public class DocumentationDiagramServiceImpl implements DocumentationDiagramService {

	@Autowired
	DiagramComposer diagramComposer;

	@Override
	public JSONArray createDiagrama(Model model) {
		JSONArray result = new JSONArray();
		JSONObject processing = diagramComposer.createSeparator(450, -50, 560, 100, 2);
		result.put(processing);
		populateProcessing(result, model, processing);
		JSONObject persistence = diagramComposer.createSeparator(getX(processing), getYSize(processing), 560, 100, 4);
		result.put(persistence);
		populatePersistence(result, model, persistence);
		JSONObject publication = diagramComposer.createSeparator(getXSize(processing), -50, 560, 100, 3);
		result.put(publication);
		populatePublishing(result, model, publication);
		if (getYSize(publication) > getYSize(processing)) {
			increaseSizeY(getYSize(publication), processing);
		} else {
			increaseSizeY(getYSize(processing), publication);
		}
		if (getY(persistence) < getYSize(publication)) {
			int diff = getYSize(publication) - getY(persistence);
			persistence.put("y", getYSize(publication));
			for (int i = 0; i < persistence.getJSONArray("groupChildren").length(); i++) {
				JSONObject item = findItem(persistence.getJSONArray("groupChildren").getString(i), result);
				item.put("y", item.getInt("y") + diff);
			}
		}
		JSONObject knowledge = diagramComposer.createSeparator(getXSize(persistence), getY(persistence), 560, 100, 5);
		result.put(knowledge);
		populateKnowledge(result, model, knowledge);
		if (getYSize(knowledge) > getYSize(persistence)) {
			increaseSizeY(getYSize(knowledge), persistence);
		} else {
			increaseSizeY(getYSize(persistence), knowledge);
		}
		JSONObject intake = diagramComposer.createSeparator(0, -50, 560, 100, 1);
		populateIntake(result, model, intake);
		moveMachineX(result, intake, getX(processing) - intake.getInt("width"));
		if (getYSize(intake) > getYSize(persistence)) {
			increaseSizeY(getYSize(intake), persistence);
		} else {
			increaseSizeY(getYSize(persistence), intake);
		}
		result.put(intake);
		return result;

	}

	private void populateIntake(JSONArray result, Model model, JSONObject separator) {
		DigitalClientsInfo digitalclients = (DigitalClientsInfo) model.getAttribute("digitalClients");
		DigitalTwinDevicesInfo digitaltwins = (DigitalTwinDevicesInfo) model.getAttribute("digitalTwins");
		DataFlowsInfo dataflow = (DataFlowsInfo) model.getAttribute("dataFlows");
		int counter = 0;
		if (digitalclients.getDigitalClientItemInfo() != null) {

			for (DigitalClientItemInfo dc : digitalclients.getDigitalClientItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createDigitalClient(getX(separator) + 20, getY(separator) + 50,
							dc.getIdentification(), dc.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createDigitalClient(getX(separator) + 20,
							getYSize(getLastElement(result)) + 20, dc.getIdentification(), dc.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createDigitalClient(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), dc.getIdentification(), dc.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}
		if (digitaltwins.getDigitalTwinDeviceInfo() != null) {

			for (DigitalTwinDeviceitemInfo dt : digitaltwins.getDigitalTwinDeviceInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createDigitalTwin(getX(separator) + 20, getY(separator) + 50,
							dt.getIdentification(), dt.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createDigitalTwin(getX(separator) + 20,
							getYSize(getLastElement(result)) + 20, dt.getIdentification(), dt.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createDigitalTwin(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), dt.getIdentification(), dt.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}
		if (dataflow.getDataFlowItemInfo() != null) {

			for (DataFlowItemInfo df : dataflow.getDataFlowItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createDataflow(getX(separator) + 20, getY(separator) + 50,
							df.getIdentification(), df.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createDataflow(getX(separator) + 20,
							getYSize(getLastElement(result)) + 20, df.getIdentification(), df.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createDataflow(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), df.getIdentification(), df.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}

	}

	private void populateProcessing(JSONArray result, Model model, JSONObject separator) {
		int counter = 0;
		FlowDomainsInfo flows = (FlowDomainsInfo) model.getAttribute("flows");
		BPMsInfo bpms = (BPMsInfo) model.getAttribute("bpms");
		RulesInfo rules = (RulesInfo) model.getAttribute("rules");
		ServerlessInfo serverless = (ServerlessInfo) model.getAttribute("serverless");
		if (flows.getFlowDomainItemInfo() != null) {
			for (FlowDomainItemInfo flow : flows.getFlowDomainItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createFlow(getX(separator) + 20, getY(separator) + 50,
							flow.getIdentification(), flow.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createFlow(getX(separator) + 20, getYSize(getLastElement(result)) + 20,
							flow.getIdentification(), flow.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createFlow(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), flow.getIdentification(), flow.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}
		if (bpms.getBPMItemInfo() != null) {

			for (BPMItemInfo bpm : bpms.getBPMItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createBPMEngine(getX(separator) + 20, getY(separator) + 50,
							bpm.getIdentification(), bpm.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);

					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createBPMEngine(getX(separator) + 20,
							getYSize(getLastElement(result)) + 20, bpm.getIdentification(), bpm.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createBPMEngine(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), bpm.getIdentification(), bpm.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}
		if (serverless != null) {
			if (serverless.getServerlessItemInfo() != null) {

				for (ServerlessItemInfo server : serverless.getServerlessItemInfo()) {
					if (counter == 0) {
						result.put(diagramComposer.createServerless(getX(separator) + 20, getY(separator) + 50,
								server.getIdentification(), server.getId()));
						increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
						increaseSizeY(getYSize(getLastElement(result)) + 20, separator);

						addGroupChildren(separator, getLastElement(result));
						counter++;
					} else if (counter == 3) {
						increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
						result.put(diagramComposer.createServerless(getX(separator) + 20,
								getYSize(getLastElement(result)) + 20, server.getIdentification(), server.getId()));
						addGroupChildren(separator, getLastElement(result));
						increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
						counter = 1;
					} else {
						result.put(diagramComposer.createServerless(getXSize(getLastElement(result)) + 20,
								getY(getLastElement(result)), server.getIdentification(), server.getId()));
						increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
						addGroupChildren(separator, getLastElement(result));
						counter++;
					}
				}
			}
		}
		if (rules.getRulesItemInfo() != null) {

			for (RulesItemInfo rule : rules.getRulesItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createRule(getX(separator) + 20, getY(separator) + 50,
							rule.getIdentification(), rule.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createRule(getX(separator) + 20, getYSize(getLastElement(result)) + 20,
							rule.getIdentification(), rule.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createRule(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), rule.getIdentification(), rule.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}
	}

	private void populatePublishing(JSONArray result, Model model, JSONObject separator) {
		ApiDTO apis = (ApiDTO) model.getAttribute("APIs");
		ReportsInfo reports = (ReportsInfo) model.getAttribute("reports");
		DashboardsInfo dashboards = (DashboardsInfo) model.getAttribute("dashboards");
		GadgetsInfo gadgets = (GadgetsInfo) model.getAttribute("gadgets");
		GadgetTemplatesInfo gadgetstemplates = (GadgetTemplatesInfo) model.getAttribute("gadgetTemplates");
		List<String> webprojects = new ArrayList<String>();
		int counter = 0;
		if (apis.getApiDataDTO() != null) {

			for (ApiDataDTO api : apis.getApiDataDTO()) {
				if (counter == 0) {
					result.put(diagramComposer.createApi(getX(separator) + 20, getY(separator) + 50,
							api.getIdentification(), api.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createApi(getX(separator) + 20, getYSize(getLastElement(result)) + 20,
							api.getIdentification(), api.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createApi(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), api.getIdentification(), api.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}

		for (String web : webprojects) {
			if (counter == 0) {
				result.put(diagramComposer.createWebProject(getX(separator) + 20, getY(separator) + 50, web, web));
				increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
				increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
				addGroupChildren(separator, getLastElement(result));
				counter++;
			} else if (counter == 3) {
				increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
				result.put(diagramComposer.createWebProject(getX(separator) + 20, getYSize(getLastElement(result)) + 20,
						web, web));
				addGroupChildren(separator, getLastElement(result));
				increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
				counter = 1;
			} else {
				result.put(diagramComposer.createWebProject(getXSize(getLastElement(result)) + 20,
						getY(getLastElement(result)), web, web));
				increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
				addGroupChildren(separator, getLastElement(result));
				counter++;
			}
		}
		if (reports.getReportItemInfo() != null) {

			for (ReportItemInfo report : reports.getReportItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createReport(getX(separator) + 20, getY(separator) + 50,
							report.getIdentification(), report.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createReport(getX(separator) + 20, getYSize(getLastElement(result)) + 20,
							report.getIdentification(), report.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createReport(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), report.getIdentification(), report.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}
		if (dashboards.getDashboardItemInfo() != null) {

			for (DashboardItemInfo dash : dashboards.getDashboardItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createDashboard(getX(separator) + 20, getY(separator) + 50,
							dash.getIdentification(), dash.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createDashboard(getX(separator) + 20,
							getYSize(getLastElement(result)) + 20, dash.getIdentification(), dash.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createDashboard(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), dash.getIdentification(), dash.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}
		if (gadgets.getGadgetItemInfo() != null) {

			for (GadgetItemInfo gadget : gadgets.getGadgetItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createGadget(getX(separator) + 20, getY(separator) + 50,
							gadget.getIdentification(), gadget.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createGadget(getX(separator) + 20, getYSize(getLastElement(result)) + 20,
							gadget.getIdentification(), gadget.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createGadget(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), gadget.getIdentification(), gadget.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}
		if (gadgetstemplates.getGadgetTemplateItemInfo() != null) {

			for (GadgetTemplateItemInfo gadget : gadgetstemplates.getGadgetTemplateItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createGadgetTemplate(getX(separator) + 20, getY(separator) + 50,
							gadget.getIdentification(), gadget.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createGadgetTemplate(getX(separator) + 20,
							getYSize(getLastElement(result)) + 20, gadget.getIdentification(), gadget.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createGadgetTemplate(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), gadget.getIdentification(), gadget.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}

	}

	private void populatePersistence(JSONArray result, Model model, JSONObject separator) {
		EntitiesInfo entities = (EntitiesInfo) model.getAttribute("entities");
		int counter = 0;
		if (entities.getEntities() != null) {

			for (EntityItemInfo entity : entities.getEntities()) {

				if (counter == 0) {
					result.put(diagramComposer.createEntity(getX(separator) + 20, getY(separator) + 50,
							entity.getIdentification(), entity.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createEntity(getX(separator) + 20, getYSize(getLastElement(result)) + 20,
							entity.getIdentification(), entity.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createEntity(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), entity.getIdentification(), entity.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}

	}

	private void populateKnowledge(JSONArray result, Model model, JSONObject separator) {
		NotebooksInfo notebooks = (NotebooksInfo) model.getAttribute("notebooks");
		List<String> models = new ArrayList<String>();
		int counter = 0;
		if (notebooks.getNotebookItemInfo() != null) {

			for (NotebookItemInfo notebook : notebooks.getNotebookItemInfo()) {
				if (counter == 0) {
					result.put(diagramComposer.createNotebook(getX(separator) + 20, getY(separator) + 50,
							notebook.getIdentification(), notebook.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				} else if (counter == 3) {
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					result.put(diagramComposer.createNotebook(getX(separator) + 20,
							getYSize(getLastElement(result)) + 20, notebook.getIdentification(), notebook.getId()));
					addGroupChildren(separator, getLastElement(result));
					increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
					counter = 1;
				} else {
					result.put(diagramComposer.createNotebook(getXSize(getLastElement(result)) + 20,
							getY(getLastElement(result)), notebook.getIdentification(), notebook.getId()));
					increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
					addGroupChildren(separator, getLastElement(result));
					counter++;
				}
			}
		}

		for (String mo : models) {
			if (counter == 0) {
				result.put(diagramComposer.createModel(getX(separator) + 20, getY(separator) + 50, mo, mo));
				increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
				increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
				addGroupChildren(separator, getLastElement(result));
				counter++;
			} else if (counter == 3) {
				increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
				result.put(diagramComposer.createModel(getX(separator) + 20, getYSize(getLastElement(result)) + 20, mo,
						mo));
				addGroupChildren(separator, getLastElement(result));
				increaseSizeY(getYSize(getLastElement(result)) + 20, separator);
				counter = 1;
			} else {
				result.put(diagramComposer.createModel(getXSize(getLastElement(result)) + 20,
						getY(getLastElement(result)), mo, mo));
				increaseSizeX(getXSize(getLastElement(result)) + 20, separator);
				addGroupChildren(separator, getLastElement(result));
				counter++;
			}
		}

	}

	private void moveMachineX(JSONArray result, JSONObject obj, int move) {
		int x = obj.getInt("x");
		int diff = move - x;
		obj.put("x", move);
		for (int i = 0; i < obj.getJSONArray("groupChildren").length(); i++) {
			JSONObject child = findItem(obj.getJSONArray("groupChildren").getString(i), result);
			int xx = child.getInt("x");
			child.put("x", xx + diff);
		}

	}

	private JSONObject findItem(String id, JSONArray array) {
		for (Object json : array) {
			try {
				JSONObject item = (JSONObject) json;
				if (item.getString("id").equals(id)) {
					return item;
				}
			} catch (Exception e) {
				continue;
			}
		}
		return null;

	}

	private int getYSize(JSONObject o) {

		return o.getInt("y") + o.getInt("height");

	}

	private int getXSize(JSONObject o) {

		return o.getInt("x") + o.getInt("width");

	}

	private void increaseSizeY(int size, JSONObject machine) {

		if (size >= machine.getInt("y") + machine.getInt("height")) {
			int ogheight = machine.getInt("height");
			int add = getYSize(machine) - size;

			machine.put("height", ogheight - add);

		}

	}

	private void increaseSizeX(int size, JSONObject machine) {

		if (size >= machine.getInt("x") + machine.getInt("width")) {
			int ogheight = machine.getInt("width");
			int add = getXSize(machine) - size;
			machine.put("width", ogheight - add);
		}
	}

	private void addGroupChildren(JSONObject o, JSONObject j) {
		o.getJSONArray("groupChildren").put(j.getString("id"));
	}

	private int getX(JSONObject obj) {
		return obj.getInt("x");
	}

	private int getY(JSONObject obj) {
		return obj.getInt("y");
	}

	private JSONObject getLastElement(JSONArray array) {
		return array.getJSONObject(array.length() - 1);
	}
}
