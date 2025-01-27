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
package com.minsait.onesait.platform.config.services.documentation;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.io.IOUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.deepoove.poi.XWPFTemplate;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationApiHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationBpmsHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationDashboardHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationDataFlowHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationDigitalClientHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationDigitalTwinHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationEntityHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationFlowHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationGadgetHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationGadgetTemplateHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationNotebookHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationReportHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationRulesHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationServerlessHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationViewerHelper;
import com.minsait.onesait.platform.controlpanel.controller.documentation.helper.DocumentationWebProjectHelper;
import com.mitchellbosecke.pebble.loader.FileLoader;

import fr.opensagres.poi.xwpf.converter.pdf.PdfConverter;
import fr.opensagres.poi.xwpf.converter.pdf.PdfOptions;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TemplateDocumentation {

	private final String WORD_TEMPLATE = "templates/documentationTemplates/DocumentationWord.docx";

	@Value("${onesaitplatform.document.generate.files.path}")
	private String path;
	
	private final String DOCX_EXTENSION = ".docx";
	
	private final String PDF_EXTENSION = ".pdf";

	@Autowired
	private DocumentationEntityHelper documentationEntityHelper;

	@Autowired
	private DocumentationApiHelper documentationApiHelper;

	@Autowired
	private DocumentationDigitalClientHelper documentationDigitalClientHelper;

	@Autowired
	private DocumentationDataFlowHelper documentationDataFlowHelper;

	@Autowired
	private DocumentationDashboardHelper documentationDashboardHelper;

	@Autowired
	private DocumentationDigitalTwinHelper documentationDigitalTwinHelper;

	@Autowired
	private DocumentationFlowHelper documentationFlowHelper;

	@Autowired
	private DocumentationNotebookHelper documentationNotebookHelper;

	@Autowired
	private DocumentationReportHelper documentationReportHelper;

	@Autowired
	private DocumentationRulesHelper documentationRulesHelper;

	@Autowired
	private DocumentationBpmsHelper documentationBpmsHelper;

	@Autowired
	private DocumentationGadgetHelper documentationGadgetHelper;

	@Autowired
	private DocumentationGadgetTemplateHelper documentationGadgetTemplateHelper;

	@Autowired
	private DocumentationViewerHelper documentationViewerHelper;

	@Autowired
	private DocumentationWebProjectHelper documentationWebProjectHelper;

	@Autowired
	private DocumentationServerlessHelper documentationServerlessHelper;

	@Value("classpath:templates/documentationTemplates/DocumentationWord.docx")
	Resource mainTemplate;

	public String getDocumentationTemplate(JSONObject platformDocumentation) {
		
        String title =  platformDocumentation.getString("title");
        String subtitle =  platformDocumentation.getString("subtitle");
        String shortDescription = platformDocumentation.getString("shortDescription");
        String introduction = platformDocumentation.getString("introduction");
        String date = platformDocumentation.getString("date");
        
        Map<String, Object> datas = new HashMap<String, Object>();
        Map<String, String> generalInfo = new HashMap<>();
        generalInfo.put("title", title);
        generalInfo.put("subtitle", subtitle);
        generalInfo.put("shortDescription", shortDescription);
        generalInfo.put("date", date);
        datas.put("generalInfo", generalInfo);
        Map<String, String> generalIntroduction= new HashMap<>();
        if(!introduction.equals("") && introduction != null) {
        	generalIntroduction.put("introduction", introduction);
        	datas.put("generalIntroduction", generalIntroduction);
        }
		JSONObject documentation = platformDocumentation.getJSONObject("documentation");
		JSONArray resources = documentation.getJSONArray("resource");
		
		for (int i = 0; i < resources.length(); i++) {

			JSONObject item = resources.getJSONObject(i);
			String itemString = item.toString();
			 JSONObject jsonObject = new JSONObject(itemString);
			 
			if (itemString.startsWith("{\"entities\"")) {
				
	            JSONObject entitiesObject = jsonObject.getJSONObject("entities");
	            JSONArray entitiesArray = entitiesObject.getJSONArray("entities");
	            if (entitiesArray.length() > 0) {
	            	JSONObject entities = item.getJSONObject("entities");
	            	datas.put("generalEntityIndicator", documentationEntityHelper.generalEntityIdicator(entities));
	            	datas.put("listEntities", documentationEntityHelper.entityInformation(entities));
				}
			} else if (itemString.startsWith("{\"apis\"")) {
				
				JSONObject apisObject = jsonObject.getJSONObject("apis");
				JSONArray apisArray = apisObject.getJSONArray("apiDataDTO");
	        	if (apisArray.length() > 0) {
	        		JSONObject apis = item.getJSONObject("apis");
	        		datas.put("generalApiIndicator", documentationApiHelper.generalApiIdicator(apis));
	        		datas.put("listApis", documentationApiHelper.apiInformation(apis));
	        	}
				
			} else if (itemString.startsWith("{\"digitalClient\"")) {
				
				JSONObject digitalClientObject = jsonObject.getJSONObject("digitalClient");
	            JSONArray digitalClientArray = digitalClientObject.getJSONArray("digitalClientItemInfo");
	            if (digitalClientArray.length() > 0) {
	            	JSONObject digitalClient = item.getJSONObject("digitalClient");
	            	datas.put("listDigitalClient",documentationDigitalClientHelper.digitalClientInformation(digitalClient));
	            	datas.put("generalDigitalClientlIndicator",documentationDigitalClientHelper.generalDigitalClientIdicator(digitalClient));
	            }
			} else if (itemString.startsWith("{\"dataFlow\"")) {
				
				JSONObject dataFlowObject = jsonObject.getJSONObject("dataFlow");
		        JSONArray dataFlowArray = dataFlowObject.getJSONArray("dataFlowItemInfo");
		        if (dataFlowArray.length() > 0) {
		        	JSONObject dataFlow = item.getJSONObject("dataFlow");
		        	datas.put("listDataFlow", documentationDataFlowHelper.dataflowInformation(dataFlow));
		        	datas.put("generalDataflowIndicator", documentationDataFlowHelper.generalDataflowIdicator(dataFlow));
		        }
			} else if (itemString.startsWith("{\"dashboard\"")) {
				JSONObject dashboardObject = jsonObject.getJSONObject("dashboard");
	        	JSONArray dashboardArray = dashboardObject.getJSONArray("dashboardItemInfo");
	        	if (dashboardArray.length() > 0) {
	        		JSONObject dashboard = item.getJSONObject("dashboard");
	        		datas.put("listDashboard", documentationDashboardHelper.dashboardInformation(dashboard));
	        		datas.put("generalDashboardIndicator",documentationDashboardHelper.generalDashboardIdicator(dashboard));
	        	}
				
			} else if (itemString.startsWith("{\"digitalTwin\"")) {
				 JSONObject digitalTwinObject = jsonObject.getJSONObject("digitalTwin");
		         JSONArray digitalTwinArray = digitalTwinObject.getJSONArray("digitalTwinDeviceInfo");
		         if (digitalTwinArray.length() > 0) {
					JSONObject digitalTwin = item.getJSONObject("digitalTwin");
					datas.put("listDigitalTwin", documentationDigitalTwinHelper.digitalTwinInformation(digitalTwin));
					datas.put("generalDigitalTwinIndicator",documentationDigitalTwinHelper.generalDigitalTwinIdicator(digitalTwin));
		         }
		            
			} else if (itemString.startsWith("{\"flows\"")) {
				
				JSONObject flowsObject = jsonObject.getJSONObject("flows");
				JSONArray flowsArray = flowsObject.getJSONArray("flowDomainItemInfo");
				if (flowsArray.length() > 0) {
					JSONObject flow = item.getJSONObject("flows");
					datas.put("listFlow", documentationFlowHelper.flowInformation(flow));
					datas.put("generalFlowIndicator", documentationFlowHelper.generalFlowIdicator(flow));
		        }
				
			} else if (itemString.startsWith("{\"notebooks\"")) {
				
				JSONObject notebooksObject = jsonObject.getJSONObject("notebooks");
				JSONArray notebooksArray = notebooksObject.getJSONArray("notebookItemInfo");
	        	if (notebooksArray.length() > 0) {
					JSONObject notebook = item.getJSONObject("notebooks");
					datas.put("listNotebook", documentationNotebookHelper.notebookInformation(notebook));
					datas.put("generalNotebookIndicator", documentationNotebookHelper.generalNotebookIdicator(notebook));
	        	}
	        	
			} else if (itemString.startsWith("{\"reports\"")) {
				JSONObject reportsObject = jsonObject.getJSONObject("reports");
				JSONArray reportsArray = reportsObject.getJSONArray("reportItemInfo");
        		if (reportsArray.length() > 0) {
					JSONObject report = item.getJSONObject("reports");
					datas.put("listReport", documentationReportHelper.reportInformation(report));
					datas.put("generalReportIndicator", documentationReportHelper.generalReportIdicator(report));
        		}
			} else if (itemString.startsWith("{\"rules\"")) {
				
				 JSONObject rulesObject = jsonObject.getJSONObject("rules");
				 if (!rulesObject.isNull("rulesItemInfo")) {
					 JSONObject rulesItemInfo = rulesObject.optJSONObject("rulesItemInfo");
		                if (rulesItemInfo != null && rulesItemInfo.length() != 0) {
		                JSONObject rules = item.getJSONObject("rules");
		                datas.put("listRules", documentationRulesHelper.rulesInformation(rules));
		                datas.put("generalRulesIndicator", documentationRulesHelper.generalRuleIdicator(rules));
		                } 
				 }
				
			} else if (itemString.startsWith("{\"bpms\"")) {
				
				JSONObject bpmsObject = jsonObject.getJSONObject("bpms");
				if (!bpmsObject.isNull("bpmitemInfo")) {
					 JSONArray bpmsArray = bpmsObject.getJSONArray("bpmitemInfo");
					 if (bpmsArray != null && bpmsArray.length() != 0) {
						 JSONObject bpms = item.getJSONObject("bpms");
							datas.put("listBpms", documentationBpmsHelper.bpmsInformation(bpms));
							datas.put("generalBpmsIndicator", documentationBpmsHelper.generalBpmsIdicator(bpms));
					 }
				}
			} else if (itemString.startsWith("{\"gadget\"")) {
				
				JSONObject entitiesObject = jsonObject.getJSONObject("gadget");
		        JSONArray gadgetsArray = entitiesObject.getJSONArray("gadgetItemInfo");
		        if (gadgetsArray.length() > 0) {
				JSONObject gadget = item.getJSONObject("gadget");
				datas.put("listGadget", documentationGadgetHelper.gadgetInformation(gadget));
				datas.put("generalGadgetIndicator", documentationGadgetHelper.generalGadgetIdicator(gadget));
		        }
		        
			} else if (itemString.startsWith("{\"gadgetTemplate\"")) {
				
				JSONObject gadgetTemplateObject = jsonObject.getJSONObject("gadgetTemplate");
				JSONArray gadgetTemplateArray = gadgetTemplateObject.getJSONArray("gadgetTemplateItemInfo");
	        	if (gadgetTemplateArray.length() > 0) {
					JSONObject gadgetTemplate = item.getJSONObject("gadgetTemplate");
					datas.put("listGadgetTemplate",documentationGadgetTemplateHelper.gadgetTemplateInformation(gadgetTemplate));
					datas.put("generalGadgetTemplateIndicator",documentationGadgetTemplateHelper.generalGadgetTemplateIdicator(gadgetTemplate));
				}
	        	
			} else if (itemString.startsWith("{\"serverless\"")) {
				JSONObject serverlessObject = jsonObject.getJSONObject("serverless");
				JSONArray serverlessArray = serverlessObject.getJSONArray("serverlessItemInfo");
				if (serverlessArray.length() > 0) {
					JSONObject serverless = item.getJSONObject("serverless");
					datas.put("listServerless", documentationServerlessHelper.serverlessInformation(serverless));
					datas.put("generalServerlessIndicator",documentationServerlessHelper.generalServerlessIdicator(serverless));
				}
			} else if (itemString.startsWith("{\"viewer\"")) {//gisitemInfo
				JSONObject viewerObject = jsonObject.getJSONObject("viewer");
				JSONArray viewerArray = viewerObject.getJSONArray("gisitemInfo");
				if (viewerArray.length() > 0) {
					JSONObject viewer = item.getJSONObject("viewer");
					datas.put("listViewer", documentationViewerHelper.viewerInformation(viewer));
					datas.put("generalViewerIndicator", documentationViewerHelper.generalViewerIdicator(viewer));
				}
			} else if (itemString.startsWith("}{\"webProject\"")) {//webProjectsItemInfo
				JSONObject webProjectObject = jsonObject.getJSONObject("webProject");
				JSONArray webProjectArray = webProjectObject.getJSONArray("webProjectsItemInfo");
				if (webProjectArray.length() > 0) {
					JSONObject webProject = item.getJSONObject("webProject");
					datas.put("listWebProject", documentationWebProjectHelper.webProjectInformation(webProject));
					datas.put("generalWebProjectIndicator",	documentationWebProjectHelper.generalWebProjectIdicator(webProject));
				}
			}
		}

		
		ClassLoader classLoader = FileLoader.class.getClassLoader();
		// Cargamos el archivo como un recurso usando el ClassLoader
		InputStream inputStream = classLoader.getResourceAsStream(WORD_TEMPLATE);
     
		XWPFTemplate template = XWPFTemplate.compile(inputStream);
		try {
			UUID uuid = UUID.randomUUID();
			Path filePath = Paths.get(path, uuid.toString());
			filePath = filePath.resolveSibling(filePath.getFileName() + DOCX_EXTENSION);
			template.render(datas).writeToFile(filePath.toString());
			return filePath.toString();
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

	//This method need Binary files of Microsoft Office
	
//	public String convertToPdf(String wordPath) {
//
//		UUID uuid = UUID.randomUUID();
//		File inputWord = new File(wordPath);
//		String pdfFilePath = path + uuid + ".pdf";
//		File outputFile = new File(pdfFilePath);
//		try {
//			InputStream docxInputStream = new FileInputStream(inputWord);
//			OutputStream outputStream = new FileOutputStream(outputFile);
//			IConverter converter = LocalConverter.builder().build();
//			converter.convert(docxInputStream).as(DocumentType.DOCX).to(outputStream).as(DocumentType.PDF).execute();
//			outputStream.close();
//			return pdfFilePath;
//		} catch (Exception e) {
//			e.printStackTrace();
//			return null;
//		}
//	}	
	
	public ResponseEntity<InputStreamResource> dowloadFile(String filePath, String identification) {

		File file = new File(filePath);
		try {
			InputStream stream = new FileInputStream(file);
			InputStreamResource inputStreamResource = new InputStreamResource(stream);
			
			DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			LocalDateTime now = LocalDateTime.now();

			if (filePath.contains("pdf")) {
				return ResponseEntity.ok()
						.header(HttpHeaders.CONTENT_DISPOSITION,
								"attachment;filename=" + identification + "_doc_" + dtf.format(now) + ".pdf")
						.contentType(MediaType.APPLICATION_PDF).contentLength(file.length()).body(inputStreamResource);
			} else {
				return ResponseEntity.ok()
						.header(HttpHeaders.CONTENT_DISPOSITION,
								"attachment;filename=" + identification + "_doc_" + dtf.format(now) + ".docx")
						.header(HttpHeaders.CONTENT_TYPE,"application/vnd.openxmlformats-officedocument.wordprocessingml.document").contentLength(file.length()).body(inputStreamResource);
			}

		} catch (FileNotFoundException e) {
			e.printStackTrace();
			return null;
		}

	}
	
	public String loadFromResources(String name) {
	try {
		return new String(Files.readAllBytes(Paths.get(getClass().getClassLoader().getResource(name).toURI())),
				StandardCharsets.UTF_8);

	} catch (final Exception e) {
		try {
			return new String(IOUtils.toString(getClass().getClassLoader().getResourceAsStream(name)).getBytes(),
					StandardCharsets.UTF_8);
		} catch (final IOException e1) {
			log.error(e.getMessage());
			return null;
		}
	}
}

}