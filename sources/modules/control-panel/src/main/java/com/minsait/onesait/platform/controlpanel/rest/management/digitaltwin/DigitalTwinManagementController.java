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
package com.minsait.onesait.platform.controlpanel.rest.management.digitaltwin;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSaveDTO;
import com.minsait.onesait.platform.config.model.ActionsDigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.EventsDigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.PropertyDigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.services.digitaltwin.device.DigitalTwinService;
import com.minsait.onesait.platform.config.services.digitaltwin.type.DigitalTwinTemplateService;
import com.minsait.onesait.platform.config.services.exceptions.DigitalTwinServiceException;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.persistence.interfaces.ManageDBRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("api/digitaltwin")
@Slf4j
public class DigitalTwinManagementController {
	
	@Autowired
	private AppWebUtils utils;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private DigitalTwinTemplateService digitalTwinTemplateService;
	
	@Autowired
	private DigitalTwinService digitalTwinService;
	
	@Autowired
	@Qualifier("MongoManageDBRepository")
	private ManageDBRepository mongoManageRepo;
	
	
	@Operation(summary = "Get All Digital Twin Templates", tags = {"Digital Twin Template"})
	@GetMapping("/template")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Get Digital Twin Templates", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	public ResponseEntity<List<DigitalTwinTemplate>> getDigitalTwinTemplates(
			@Parameter(description = "include logic atribute") @RequestParam(required = false, defaultValue = "false") boolean includeLogic,
			@Parameter(description = "include thing model atribute") @RequestParam(required = false, defaultValue = "false") boolean includeThingModel)	throws UnsupportedEncodingException {
		
		List<DigitalTwinTemplate> lDigitalTwins = digitalTwinTemplateService.getDigitalTwinTypesByUserId(utils.getUserId());
		
		List<DigitalTwinTemplate> response = new ArrayList<DigitalTwinTemplate>();
		
		lDigitalTwins.forEach(dt->{
			if(!includeLogic) {
				dt.setLogic("");
			}
			if(!includeThingModel) {
				dt.setThingModel("");
			}
			response.add(dt);
		});
		
		return new ResponseEntity<List<DigitalTwinTemplate>>(response, HttpStatus.OK);
	}
	
	@Operation(summary = "Get Digital Twin Template by Id or Identification", tags = {"Digital Twin Template"})
	@GetMapping("/template/{id}")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Get Digital Twin Template by Id", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	public ResponseEntity<List<DigitalTwinTemplate>> getDigitalTwinTemplate(
			@Parameter(description= "Digital Twin Template identification", required = true) @PathVariable("id") String id,
			@Parameter(description = "include logic atribute") @RequestParam(required = false, defaultValue = "false") boolean includeLogic,
			@Parameter(description = "include template atribute") @RequestParam(required = false, defaultValue = "false") boolean includetemplate)	throws UnsupportedEncodingException {
		
		List<DigitalTwinTemplate> responseByIdentification = digitalTwinTemplateService.getDigitalTwinTypesByUserIdAndIdentification(utils.getUserId(), id);
		List<DigitalTwinTemplate> responseById = digitalTwinTemplateService.getDigitalTwinTypesByUserIdAndId(utils.getUserId(), id);
		
		Map<String, DigitalTwinTemplate> hResponse=new HashMap<String, DigitalTwinTemplate>();
		responseByIdentification.forEach(dtt->{
			hResponse.put(dtt.getId(), dtt);
		});
		
		
		
		responseById.forEach(dtt->{
			if(!hResponse.containsKey(dtt.getId())) {
				hResponse.put(dtt.getId(), dtt);	
			}
		});
		
		
		List<DigitalTwinTemplate> mergedResponse=new ArrayList<DigitalTwinTemplate>(hResponse.values());
		
		List<DigitalTwinTemplate> response = new ArrayList<DigitalTwinTemplate>();
		
		mergedResponse.forEach(dt->{
			if(!includeLogic) {
				dt.setLogic("");
			}
			if(!includetemplate) {
				dt.setThingModel("");
			}
			response.add(dt);
		});
		
		
		return new ResponseEntity<List<DigitalTwinTemplate>>(response, HttpStatus.OK);
	}
	
	
	@Operation(summary = "Create Digital Twin Template", tags = {"Digital Twin Template"})
	@PostMapping("/template")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Create Digital Twin Template", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"), @ApiResponse(responseCode = "409", description = "Conflict"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	@Transactional
	public ResponseEntity<?> createDigitalTwinTemplate(
			@Parameter(description = "digitalTwinType", required = true) @Valid @RequestBody DigitalTwinTemplateDTO digitalTwinTemplate) throws UnsupportedEncodingException {
			
		if (!digitalTwinTemplateService.isIdValid(digitalTwinTemplate.getIdentification())) {
			log.debug("The digital twin type name is not valid");
			return new ResponseEntity<String>("The digital twin type name is not valid", HttpStatus.CONFLICT);
		}
		try {
			
			DigitalTwinTemplate newDigitalTwinType = this.digitalTwinTemplateFromDto(digitalTwinTemplate); 
			
			
			log.info("DigitalTwin is going to be created.");
			digitalTwinTemplateService.createDigitalTwinType(newDigitalTwinType);

			// Create ontology for shadow
			digitalTwinTemplateService.createOntologyForShadow(newDigitalTwinType);

			// Create collections on mongo for actions

			List<String> tables = mongoManageRepo.getListOfTables();
			tables.replaceAll(String::toUpperCase);

			if (!tables.contains(("TwinActions" + newDigitalTwinType.getIdentification().substring(0, 1).toUpperCase()
					+ newDigitalTwinType.getIdentification().substring(1)).toUpperCase())) {
				mongoManageRepo.createTable4Ontology(
						"TwinActions" + newDigitalTwinType.getIdentification().substring(0, 1).toUpperCase()
								+ newDigitalTwinType.getIdentification().substring(1),
						"{}", null);
			}
			
			return new ResponseEntity<DigitalTwinTemplate>(newDigitalTwinType, HttpStatus.CREATED);
			
		} catch (DigitalTwinServiceException e) {
			log.error("Cannot create digital twin template", e);
			return new ResponseEntity<Void>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}
	

	@Operation(summary = "Update Digital Twin Template", tags = {"Digital Twin Template"})
	@PutMapping("/template/{id}")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Update Digital Twin Template", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	public ResponseEntity<?> updateDigitalTwinTemplate(
			@Parameter(description= "Digital Twin Template id", required = true) @PathVariable("id") String id,
			@Parameter(description = "digitalTwinType", required = true) @Valid @RequestBody DigitalTwinTemplateDTO digitalTwinTemplate) throws UnsupportedEncodingException {
		
		
		DigitalTwinTemplate type = digitalTwinTemplateService.getDigitalTwinTypeById(id);
		if(type==null) {
			List<DigitalTwinTemplate> lDigitalTwinTemplate=digitalTwinTemplateService.getDigitalTwinTypesByUserIdAndIdentification(utils.getUserId(), id);
			if(lDigitalTwinTemplate.size()==0) {
				return new ResponseEntity<String>("Template not found", HttpStatus.NOT_FOUND);
			}else if(lDigitalTwinTemplate.size()>1) {
				return new ResponseEntity<String>("Multiple tempaltes found", HttpStatus.CONFLICT);
			}
			type = lDigitalTwinTemplate.get(0);
		}
		
		if (!utils.isAdministrator() && !type.getUser().getUserId().equals(utils.getUserId())) {
			return new ResponseEntity<String>(HttpStatus.FORBIDDEN);
		}
		
		try {
			DigitalTwinTemplate toUpdate = this.digitalTwinTemplateFromDto(digitalTwinTemplate);
			toUpdate.setId(type.getId());
			
			this.digitalTwinTemplateService.updateDigitalTwinType(toUpdate);
			
			return new ResponseEntity<DigitalTwinTemplate>(toUpdate, HttpStatus.OK);
			
		} catch (DigitalTwinServiceException e) {
			log.error("Cannot update Digital Twin Type", e);
			
			return new ResponseEntity<Void>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
		
	}
	
	@Operation(summary = "Delete Digital Twin Template", tags = {"Digital Twin Template"})
	@DeleteMapping("/template/{id}")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Create Digital Twin Template", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	public ResponseEntity<?> deleteDigitalTwinTemplate(
			@Parameter(description= "Digital Twin Template id", required = true) @PathVariable("id") String id)	throws UnsupportedEncodingException {
		
		DigitalTwinTemplate type = digitalTwinTemplateService.getDigitalTwinTypeById(id);
		if(type==null) {
			List<DigitalTwinTemplate> lDigitalTwinTemplate=digitalTwinTemplateService.getDigitalTwinTypesByUserIdAndIdentification(utils.getUserId(), id);
			if(lDigitalTwinTemplate.size()==0) {
				return new ResponseEntity<String>("Template not found", HttpStatus.NOT_FOUND);
			}else if(lDigitalTwinTemplate.size()>1) {
				return new ResponseEntity<String>("Multiple tempaltes found", HttpStatus.CONFLICT);
			}
			type = lDigitalTwinTemplate.get(0);
		}
		
		
		if (!utils.isAdministrator() && !type.getUser().getUserId().equals(utils.getUserId())) {
			return new ResponseEntity<String>(HttpStatus.FORBIDDEN);
		}

		try {
			this.digitalTwinTemplateService.deleteDigitalTwinType(type);
		} catch (final Exception e) {
			log.error("Cannot update Digital Twin Type", e);
			return new ResponseEntity<Void>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
		return new ResponseEntity<Void>(HttpStatus.OK);
	}
	
	
	
	@Operation(summary = "Get All Digital Twin Devices", tags = {"Digital Twin Device"})
	@GetMapping("/")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Get Digital Twin Devices", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	public ResponseEntity<List<DigitalTwin>> getDigitalTwin(
			@Parameter(description = "filter by template id or template identification") @RequestParam(required = false) String templateFilter)	throws UnsupportedEncodingException {
		
		
		String userId = utils.getUserId();
		
		List<DigitalTwin> lDigitalTwins;
		if(templateFilter==null || templateFilter.trim().length()==0) {
			lDigitalTwins = digitalTwinService.getAllByUserId(userId);
		}else {
			
			List<DigitalTwin> lDigitalTwinsByTemplateId = digitalTwinService.getAllDigitalTwinByUserAndTemplateId(userId, templateFilter);
			List<DigitalTwin> lDigitalTwinsByTemplateIdentification = digitalTwinService.getAllDigitalTwinByUserAndTemplateIdentificatoin(userId, templateFilter);
			
			
			Map<String, DigitalTwin> hResponse=new HashMap<String, DigitalTwin>();
			lDigitalTwinsByTemplateId.forEach(dt->{
				hResponse.put(dt.getId(), dt);
			});
			
			
			
			lDigitalTwinsByTemplateIdentification.forEach(dt->{
				if(!hResponse.containsKey(dt.getId())) {
					hResponse.put(dt.getId(), dt);	
				}
			});
			
			
			lDigitalTwins=new ArrayList<DigitalTwin>(hResponse.values());
		}
		
		
		return new ResponseEntity<List<DigitalTwin>>(lDigitalTwins, HttpStatus.OK);
	}
	
	
	
	@Operation(summary = "Get Digital Twin Device by Id or Identification", tags = {"Digital Twin Device"})
	@GetMapping("/{id}")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Get Digital Twin Device by Id", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	public ResponseEntity<List<DigitalTwin>> getDigitalTwinById(
			@Parameter(description= "Digital Twin Device id or identification", required = true) @PathVariable("id") String id)	throws UnsupportedEncodingException {
		
		String userId = utils.getUserId();
		
		List<DigitalTwin> lDigitalTwinsByTemplateIdentification = digitalTwinService.getAllByUserIdAndIdentification(userId, id);
		Optional<DigitalTwin> optDt = digitalTwinService.getByUserIdAndId(userId, id); 
		
		Map<String, DigitalTwin> hResponse=new HashMap<String, DigitalTwin>();
		lDigitalTwinsByTemplateIdentification.forEach(dt->{
			hResponse.put(dt.getId(), dt);
		});
		
		if(optDt.isPresent()) {
			if(!hResponse.containsKey(optDt.get().getId())) {
				hResponse.put(optDt.get().getId(), optDt.get());	
			}	
		}
	
		return new ResponseEntity<List<DigitalTwin>>(new ArrayList<DigitalTwin>(hResponse.values()), HttpStatus.OK);
	}
	
	
	@Operation(summary = "Create Digital Twin Device", tags = {"Digital Twin Device"})
	@PostMapping("/")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Create Digital Twin", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"), @ApiResponse(responseCode = "409", description = "Conflict"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	@Transactional
	public ResponseEntity<?> createDigitalTwin(
			@Parameter(description = "digitalTwinDevice", required = true) @Valid @RequestBody DigitalTwinDTO digitalTwinDeviceDto) throws UnsupportedEncodingException {
		
		try {
			DigitalTwin digitalTwinDevice = this.digitalTwinDeviceFromDto(digitalTwinDeviceDto);
			
			
			digitalTwinService.createDigitalTwin(digitalTwinDevice);
			return new ResponseEntity<DigitalTwin>(digitalTwinDevice, HttpStatus.CREATED);

		} catch (final DigitalTwinServiceException e) {
			log.error("Error crating Digital Twin Device", e);
			return new ResponseEntity<Void>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	

	@Operation(summary = "Update Digital Twin", tags = {"Digital Twin Device"})
	@PutMapping("/{id}")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Update Digital Twin Device", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	public ResponseEntity<?> updateDigitalTwin(
			@Parameter(description= "Digital Twin  Device id", required = true) @PathVariable("id") String id,
			@Parameter(description = "digitalTwin", required = true) @Valid @RequestBody DigitalTwinDTO digitalTwin) throws UnsupportedEncodingException {
		
		
	
		try {
			DigitalTwin currentDt = digitalTwinService.getDigitalTwinById(id);
			if(currentDt==null) {
				List<DigitalTwin> lDigitalTwine=digitalTwinService.getAllByUserIdAndIdentification(utils.getUserId(), id);
				if(lDigitalTwine.size()==0) {
					return new ResponseEntity<String>("Digital Twin not found", HttpStatus.NOT_FOUND);
				}else if(lDigitalTwine.size()>1) {
					return new ResponseEntity<String>("Multiple Digital Twin found", HttpStatus.CONFLICT);
				}
				currentDt = lDigitalTwine.get(0);
			}
			
			if (!digitalTwinService.hasUserEditAccess(currentDt.getId(), utils.getUserId())) {
				return new ResponseEntity<Void>(HttpStatus.FORBIDDEN);
			}
			
			
			if (!utils.isAdministrator() && !currentDt.getUser().getUserId().equals(utils.getUserId())) {
				return new ResponseEntity<String>(HttpStatus.FORBIDDEN);
			}
			
			DigitalTwin digitalTwinDevice = this.digitalTwinDeviceFromDto(digitalTwin);
			digitalTwinDevice.setId(currentDt.getId());

			digitalTwinService.updateDigitalTwin(digitalTwinDevice);
			
			return new ResponseEntity<DigitalTwin>(digitalTwinDevice, HttpStatus.OK);	
			
		} catch (final DigitalTwinServiceException e) {
			log.error("Cannot update Digital Twin Device", e);
			return new ResponseEntity<Void>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@Operation(summary = "Delete Digital Twin", tags = {"Digital Twin Device"})
	@DeleteMapping("/{id}")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Create Digital Twin", content=@Content(schema=@Schema(implementation=String.class))),
			@ApiResponse(responseCode = "400", description = "Bad request"), @ApiResponse(responseCode = "401", description = "Unathorized"),
			@ApiResponse(responseCode = "403", description = "Forbidden"), @ApiResponse(responseCode = "404", description = "Not Found"),
			@ApiResponse(responseCode = "500", description = "Internal Server Error") })
	public ResponseEntity<?> deleteDigitalTwin(
			@Parameter(description= "Digital Twin Device id", required = true) @PathVariable("id") String id)	throws UnsupportedEncodingException {
		
		String userId = utils.getUserId();
	
		DigitalTwin currentDt;
		Optional<DigitalTwin> optCurrentDt = digitalTwinService.getByUserIdAndId(userId, id);
		if(optCurrentDt==null || optCurrentDt.isEmpty()) {
			List<DigitalTwin> lDigitalTwin=digitalTwinService.getAllByUserIdAndIdentification(utils.getUserId(), id);
			if(lDigitalTwin.size()==0) {
				return new ResponseEntity<Void>(HttpStatus.OK);
			}else if(lDigitalTwin.size()>1) {
				return new ResponseEntity<String>("Multiple Digital Twin found", HttpStatus.CONFLICT);
			}
			currentDt=lDigitalTwin.get(0);
		}else {
			currentDt=optCurrentDt.get();
		}
		
		if (!digitalTwinService.hasUserEditAccess(currentDt.getId(), utils.getUserId())) {
			return new ResponseEntity<Void>(HttpStatus.FORBIDDEN);
		}
		
		digitalTwinService.deleteDigitalTwin(currentDt);
		
		return new ResponseEntity<Void>(HttpStatus.OK);
	}
	
	
	private DigitalTwinTemplate digitalTwinTemplateFromDto(DigitalTwinTemplateDTO dto) {
		
		DigitalTwinTemplate digitalTwinTemplate=new DigitalTwinTemplate();
	
		digitalTwinTemplate.setIdentification(dto.getIdentification());
		digitalTwinTemplate.setPublic(dto.isPublic());
		digitalTwinTemplate.setDescription(dto.getDescription());
		digitalTwinTemplate.setThingModel(dto.getThingModel());
		digitalTwinTemplate.setLogic(dto.getLogic());
		User user = userService.getUser(utils.getUserId());
		digitalTwinTemplate.setUser(user);
		
		Set<PropertyDigitalTwinTemplate> propertiesDigitalTwinTemplate=new HashSet<PropertyDigitalTwinTemplate>();
		dto.getPropertyDigitalTwinTemplates().forEach(prop->{
			PropertyDigitalTwinTemplate dtProperty=new PropertyDigitalTwinTemplate();
			dtProperty.setName(prop.getName());
			dtProperty.setType(prop.getType());
			dtProperty.setUnit(prop.getUnit());
			dtProperty.setDescription(prop.getDescription());
			
			propertiesDigitalTwinTemplate.add(dtProperty);
			
		});
		digitalTwinTemplate.setPropertyDigitalTwinTemplates(propertiesDigitalTwinTemplate);
		
		Set<ActionsDigitalTwinTemplate> actionDigitalTwinTemplates = new HashSet<>();
		dto.getActionDigitalTwinTemplates().forEach(action->{
			ActionsDigitalTwinTemplate dtAction=new ActionsDigitalTwinTemplate();
			dtAction.setName(action.getName());
			dtAction.setDescription(action.getDescription());
			
			actionDigitalTwinTemplates.add(dtAction);
		});
		digitalTwinTemplate.setActionDigitalTwinTemplates(actionDigitalTwinTemplates);
		 
		
		Set<EventsDigitalTwinTemplate> eventDigitalTwinTemplates = new HashSet<>();
		dto.getEventDigitalTwinTemplates().forEach(event->{
			EventsDigitalTwinTemplate dtEvent=new EventsDigitalTwinTemplate();
			dtEvent.setName(event.getName());
			dtEvent.setDataType(event.getDataType());
			dtEvent.setDescription(event.getDescription());
			
			eventDigitalTwinTemplates.add(dtEvent);
		});
		digitalTwinTemplate.setEventDigitalTwinTemplates(eventDigitalTwinTemplates);
		
		
		return digitalTwinTemplate;
		
	}
	
	private DigitalTwin digitalTwinDeviceFromDto(DigitalTwinDTO dto) {
		
		DigitalTwinTemplate template=digitalTwinTemplateService.getDigitalTwinTypeById(dto.getTemplateId());
		
		if(template==null) {
			template=digitalTwinTemplateService.getDigitalTwinTypeByIdentification(dto.getTemplateId());
		}
		
		DigitalTwin digitalTwin = new DigitalTwin();
		
		digitalTwin.setIdentification(dto.getIdentification());
		digitalTwin.setTemplateId(template);
		User user = userService.getUser(utils.getUserId());
		digitalTwin.setUser(user);
		digitalTwin.setPublic(dto.isPublic());
		digitalTwin.setUrl(dto.getUrl());
		digitalTwin.setUrlSchema(dto.getUrlSchema());
		digitalTwin.setDigitalKey(dto.getDigitalKey());
		digitalTwin.setIntrface(dto.getIntrface());
		digitalTwin.setIp(dto.getIp());
		digitalTwin.setIpv6(dto.isIpv6());
		digitalTwin.setPort(dto.getPort());
		digitalTwin.setContextPath(dto.getContextPath());
		digitalTwin.setLatitude(dto.getLatitude());
		digitalTwin.setLongitude(dto.getLongitude());
		
		return digitalTwin;
		
	}

}
