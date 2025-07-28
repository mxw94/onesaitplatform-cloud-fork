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
package com.minsait.onesait.platform.controlpanel.rest.management.bpmdiagram;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.config.model.BPMTenant;
import com.minsait.onesait.platform.config.model.BpmDiagram;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.services.bpmdiagram.BpmDiagramCreateDTO;
import com.minsait.onesait.platform.config.services.bpmdiagram.BpmDiagramDTO;
import com.minsait.onesait.platform.config.services.bpmdiagram.BpmDiagramService;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.Module;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.ServiceUrl;
import com.minsait.onesait.platform.service.BpmService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

@RestController
@Tag(name = "BPM Diagram Management")
@RequestMapping("api/bpm-diagram")
@ApiResponses({ @ApiResponse(responseCode = "400", description = "Bad request"),
		@ApiResponse(responseCode = "500", description = "Internal server error"),
		@ApiResponse(responseCode = "403", description = "Forbidden"),
		@ApiResponse(responseCode = "404", description = "Not found") })
@Slf4j
public class BpmDiagramRestController {

	@Autowired
	private BpmDiagramService bpmDiagramService;
	@Autowired
	private AppWebUtils utils;
	@Autowired
	private BpmService bpmService;
	@Autowired
	private UserService userService;
	@Autowired
	private IntegrationResourcesService resourcesService;
	@Autowired
	private OPResourceService opResourceService;

	
	private String camundaUrl;
	
	private RestTemplate restTemplate=new RestTemplate();
	
	private static final String PROCESS_DEF = "process-definition";	
	private static final String PROCESS_INS = "process-instance";
	
	private static final ObjectMapper MAPPER = new ObjectMapper();
	private static final String MSG_ERROR_JSON_RESPONSE = "{\"ERROR\":%s}";
	private static final String MSG_OK_JSON_RESPONSE = "{\"OK\":%s}";
	private static final String MSG_ERROR_5_CHARACTERS = "\"The identifier must have at least 5 characters\"";
	private static final String APP_ID = "appId";
	private static final String APP_WIZARD_ID = "appWizardId";
	private static final String REDIRECT_PROJECT_WIZARD = "redirect:/projects/createwizard/";
	private static final String REDIRECT_PROJECT_SHOW = "redirect:/projects/update/";
	@Autowired
	private HttpSession httpSession;
	

	@PostConstruct
	public void init() {
		this.camundaUrl = resourcesService.getUrl(Module.BPM_ENGINE, ServiceUrl.BASE) + "/camunda/api/engine/engine/default/";
	}

	

	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@Operation(summary = "Create bpm diagram")
	@PostMapping("/create")
//	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER,ROLE_DATASCIENTIST')")
	public ResponseEntity<BpmDiagram> createForm(@RequestBody BpmDiagramCreateDTO bpmneditor) {
		try {
			final String xmlOriginal = new String(b64_to_utf8(bpmneditor.getXmlSchema()));
			bpmneditor.setXmlSchema(xmlOriginal);
			final BpmDiagram f = bpmDiagramService.create(bpmneditor, utils.getUserId());
			httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.BPMDIAGRAM.toString());
			httpSession.setAttribute("resourceIdentificationAdded", bpmneditor.getIdentification());
			httpSession.removeAttribute(APP_ID);
			return ResponseEntity.ok(f);
		} catch (final Exception e) {
			log.error("Error creating BPM Editor", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	public static String b64_to_utf8(String str) {
		final byte[] bytes = Base64.getDecoder().decode(str);
		try {
			return new String(bytes, "UTF-8");
		} catch (final UnsupportedEncodingException e) {
			e.printStackTrace();
			return null;
		}
	}

	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@Operation(summary = "List bpms")
	@GetMapping("/getDiagrams/{mode}")
	// @PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER,ROLE_DATASCIENTIST')")
	public ResponseEntity<?> getBpms(@PathVariable("mode") String mode) {
		try {
			final List<Map<String, Object>> processElements = (List<Map<String, Object>>) bpmService.getAllProcessDef(
					userService.getUserToken(userService.getUser(utils.getUserId())).get(0).getToken());
			final List<BpmDiagramDTO> l = bpmDiagramService.getBpms(utils.getUserId());
			final List<BpmDiagramDTO> filteredBpms = new ArrayList<>();
			for (final BpmDiagramDTO bpmDiagram : l) {
				if ("bpm".equals(mode) && ("bpm".equals(bpmDiagram.getType()) || bpmDiagram.getType() == null)) {
					filteredBpms.add(bpmDiagram);
				} else if ("dmn".equals(mode) && "dmn".equals(bpmDiagram.getType())) {
					filteredBpms.add(bpmDiagram);
				}
			}
			for (final BpmDiagramDTO bpmDiagram : filteredBpms) {
				if (bpmDiagram.getProcessId() != null) {
					boolean foundMatch = false;
					for (final Map<String, Object> processElement : processElements) {
						final String deploymentId = (String) processElement.get("deploymentId");
						if (bpmDiagram.getProcessId().equals(deploymentId)) {
							bpmDiagram.setProcessElement(processElement);
							foundMatch = true;
							break;
						}
					}
					bpmDiagram.setActive(foundMatch);
				}
			}
			return ResponseEntity.ok(filteredBpms);
		} catch (final Exception e) {
			log.error("Error getting BPM diagrams", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}

	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@Operation(summary = "List tenants bpms")
	@GetMapping("/getBpmsTenants")
//	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER,ROLE_DATASCIENTIST')")
	public ResponseEntity<List<BPMTenant>> getBpmTenantsForUser() {
		try {
			final List<BPMTenant> l = bpmDiagramService.getTenantsForUser(utils.getUserId());
			return ResponseEntity.ok(l);
		} catch (final Exception e) {
			log.error("Error getting BPM tenants", e);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}

	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@Operation(summary = "Edit bpm")
	@RequestMapping(value = "updateBpm/{id}", method = { RequestMethod.POST, RequestMethod.PUT })
	// @PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER,ROLE_DATASCIENTIST')")
	public ResponseEntity<BpmDiagram> editBpm(@PathVariable("id") String id, @RequestBody BpmDiagramCreateDTO bpm) {
		try {
			final String xmlOriginal = new String(b64_to_utf8(bpm.getXmlSchema()));
			bpm.setXmlSchema(xmlOriginal);
			final BpmDiagram f = bpmDiagramService.updateBpm(bpm, id, utils.getUserId());
			final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
			if (projectWizardId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.DIGITALTWINTEMPLATE.toString());
				httpSession.setAttribute("resourceIdentificationAdded", bpm.getIdentification());
				httpSession.setAttribute("resourceAppWizardId", projectWizardId.toString());
				httpSession.removeAttribute(APP_WIZARD_ID);
				 HttpHeaders headers = new HttpHeaders();
			        headers.add("Location", REDIRECT_PROJECT_WIZARD);
			        return new ResponseEntity<>(headers, HttpStatus.FOUND);
			}
			
			final Object projectId = httpSession.getAttribute(APP_ID);
			if (projectId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.DIGITALTWINTEMPLATE.toString());
				httpSession.setAttribute("resourceIdentificationAdded", bpm.getIdentification());
				httpSession.removeAttribute(APP_ID);
				 HttpHeaders headers = new HttpHeaders();
			        headers.add("Location", REDIRECT_PROJECT_SHOW + projectId.toString());
			        return new ResponseEntity<>(headers, HttpStatus.FOUND);
			}
			return ResponseEntity.ok(f);
		} catch (final Exception e) {
			log.error("Error editing BPM", e);
			return ResponseEntity.internalServerError().build();
		}
	}

	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@Operation(summary = "Get bpm")
	@GetMapping("getBpmById/{id}")
//	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER,ROLE_DATASCIENTIST')")
	public ResponseEntity<BpmDiagramDTO> getFormByID(@PathVariable("id") String id) {

		/*
		 * if (!bpmEditorService.hasUserAccess(utils.getUserId(), id,
		 * ResourceAccessType.VIEW)) {
		 * log.warn("User {} does not have access to form {}", utils.getUserId(), id);
		 * return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); }
		 */
	
		final BpmDiagramDTO f = bpmDiagramService.getBpmById(id);
		if (f == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		;
		if(userService.getUser(utils.getUserId()).getRole().getId().equals("ROLE_ADMINISTRATOR") ||
				f.getUserId().equals(utils.getUserId()) || 
				opResourceService.hasAccess(utils.getUserId(), id, ResourceAccessType.MANAGE)) {
			return ResponseEntity.ok(f);
		} else {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		
	}

	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@Operation(summary = "Delete bpm")
	@DeleteMapping("delete/{id}")
//	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER,ROLE_DATASCIENTIST')")
	public ResponseEntity<String> deleteForm(@PathVariable("id") String id) {
		try {
			/*
			 * if (!formService.hasUserAccess(utils.getUserId(), id,
			 * ResourceAccessType.MANAGE)) {
			 * log.warn("User {} does not have access to form {}", utils.getUserId(), id);
			 * return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); }
			 */
			bpmDiagramService.deleteBpm(id, utils.getUserId());
		} catch (final Exception e) {
			 String errorMessage = (e.getMessage() != null && !e.getMessage().isEmpty()) 
                     ? e.getMessage() 
                     : "An error occurred";
			 return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
		}
		return ResponseEntity.ok().build();
	}
	@GetMapping(value = "xml/{processName}")
	@Operation(summary = "Devuelve el xml del proceso", operationId = "xml", description = "Devuelve el xml del proceso", tags = {"bpm"})
	public ResponseEntity<?> processXml(@PathVariable("processName") String processName){
		HttpHeaders headers = new HttpHeaders();
		
		headers.add("Authorization", "Bearer "+utils.getCurrentUserOauthToken());

		HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(headers);
		String camundaParsed = camundaUrl.concat(PROCESS_DEF).concat("?key=").concat(processName).concat("&latestVersion=true");
		String processJson = restTemplate.exchange(camundaParsed , HttpMethod.GET,
				requestEntity, String.class).getBody();
		JSONArray resArray = new JSONArray(processJson); 
		JSONObject jsnobject = resArray.getJSONObject(0);
		String processDef = jsnobject.getString("id");
		
		String res = restTemplate.exchange(camundaUrl.concat(PROCESS_DEF).concat("/").concat(processDef).concat("/xml"), HttpMethod.GET,
				requestEntity, String.class).getBody();
		return new ResponseEntity<>(res, HttpStatus.OK);         
	}
	
	@GetMapping(value = "statistics/{processName}/{incidents}")
	@Operation(summary = "Devuelve las estadísticas del proceso", operationId = "statistics", description = "Devuelve las estadísticas del proceso", tags = {"bpm"})
	public ResponseEntity<?> statistics(@PathVariable("processName") String processName, @PathVariable(name = "incidents") Boolean incidents){
		HttpHeaders headers = new HttpHeaders();
		
		headers.add("Authorization", "Bearer "+utils.getCurrentUserOauthToken());
		
		HttpEntity<MultiValueMap<String, Object>> requestEntityOne = new HttpEntity<>(headers);
		String camundaParsed = camundaUrl.concat(PROCESS_DEF).concat("?key=").concat(processName).concat("&latestVersion=true");
		String processJson = restTemplate.exchange(camundaParsed, HttpMethod.GET,
				requestEntityOne, String.class).getBody();
		JSONArray resArray = new JSONArray(processJson); 
		JSONObject jsnobject = resArray.getJSONObject(0);
		String processDef = jsnobject.getString("id");
		
		MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
		body.add("incidents", incidents);
		HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
		String res = restTemplate.exchange(camundaUrl.concat(PROCESS_DEF).concat("/").concat(processDef).concat("/statistics"), HttpMethod.GET,
				requestEntity, String.class).getBody();
		return new ResponseEntity<>(res, HttpStatus.OK);
	}
	
	@GetMapping(value = "activity-instances/{idprocess}")
	@Operation(summary = "Devuelve las instancias del proceso", operationId = "activity-instances", description = "Devuelve las instancias del proceso", tags = {"bpm"})
	public ResponseEntity<?> activityInstances(@PathVariable(name = "idprocess") String idprocess){
		HttpHeaders headers = new HttpHeaders();
		
		HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(headers);
		String res = restTemplate.exchange(camundaUrl.concat(PROCESS_INS).concat("/").concat(idprocess).concat("/activity-instances"), HttpMethod.GET,
				requestEntity, String.class).getBody();
		return new ResponseEntity<>(res, HttpStatus.OK);
	}

}
