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
package com.minsait.onesait.platform.config.services.digitaltwin.type;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;

import com.minsait.onesait.platform.config.model.ActionsDigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.EventsDigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.model.Ontology.RtdbDatasource;
import com.minsait.onesait.platform.config.model.PropertyDigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.PropertyDigitalTwinTemplate.Type;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.ActionsDigitalTwinTemplateRepository;
import com.minsait.onesait.platform.config.repository.DataModelRepository;
import com.minsait.onesait.platform.config.repository.DigitalTwinTemplateRepository;
import com.minsait.onesait.platform.config.repository.EventsDigitalTwinTemplateRepository;
import com.minsait.onesait.platform.config.repository.OntologyRepository;
import com.minsait.onesait.platform.config.repository.PropertyDigitalTwinTemplateRepository;
import com.minsait.onesait.platform.config.services.digitaltwin.device.DigitalTwinService;
import com.minsait.onesait.platform.config.services.exceptions.DigitalTwinServiceException;
import com.minsait.onesait.platform.config.services.exceptions.OPResourceServiceException;
import com.minsait.onesait.platform.config.services.ontology.OntologyConfiguration;
import com.minsait.onesait.platform.config.services.ontology.OntologyService;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.user.UserService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DigitalTwinTemplateServiceImpl implements DigitalTwinTemplateService {

	@Autowired
	DigitalTwinTemplateRepository digitalTwinTemplateRepo;

	@Autowired
	PropertyDigitalTwinTemplateRepository propDigitalTwinTemplateRepo;

	@Autowired
	ActionsDigitalTwinTemplateRepository actDigitalTwinTemplateRepo;

	@Autowired
	EventsDigitalTwinTemplateRepository evtDigitalTwinTemplateRepo;

	@Autowired
	private UserService userService;

	@Autowired
	private DataModelRepository dataModelRepo;

	@Autowired
	private OntologyService ontologyService;

	@Autowired
	private OntologyRepository ontologyRepo;
	
	@Autowired
	private DigitalTwinService digitalTwinService;

	@Autowired
	@Lazy
	private OPResourceService resourceService;

	private static final String PROP_STR = "propiedades";
	private static final String DESC_STR = "description";
	private static final String TWIN_PROP_STR = "TwinProperties";

	@Override
	public DigitalTwinTemplate getDigitalTwinTypeById(String id) {
		return digitalTwinTemplateRepo.findById(id).orElse(null);
	}

	@Override
	public DigitalTwinTemplate getDigitalTwinTypeByIdentification(String id) {
		return digitalTwinTemplateRepo.findByIdentification(id);
	}
	
	@Override
	public List<PropertyDigitalTwinTemplateDTO> getPropertiesByDigitalId(String typeId) {

		final List<PropertyDigitalTwinTemplateDTO> lPropertiesDTO = new ArrayList<>();
		final List<PropertyDigitalTwinTemplate> lProperties = propDigitalTwinTemplateRepo
				.findByTemplateId(digitalTwinTemplateRepo.findById(typeId).orElse(new DigitalTwinTemplate()));

		for (final PropertyDigitalTwinTemplate prop : lProperties) {
			lPropertiesDTO.add(new PropertyDigitalTwinTemplateDTO(prop.getId(), prop.getType().name(), prop.getName(),
					prop.getUnit(), prop.isReadOnly(), prop.isWriteOnly(), prop.getDescription()));
		}

		return lPropertiesDTO;
	}

	@Override
	public List<ActionsDigitalTwinTemplateDTO> getActionsByDigitalId(String typeId) {

		final List<ActionsDigitalTwinTemplateDTO> lActionsDTO = new ArrayList<>();
		final List<ActionsDigitalTwinTemplate> lActions = actDigitalTwinTemplateRepo
				.findByTemplateId(digitalTwinTemplateRepo.findById(typeId).orElse(new DigitalTwinTemplate()));

		for (final ActionsDigitalTwinTemplate act : lActions) {
			lActionsDTO.add(new ActionsDigitalTwinTemplateDTO(act.getId(), act.getName(), act.getDescription()));
		}

		return lActionsDTO;
	}

	@Override
	public List<EventsDigitalTwinTemplateDTO> getEventsByDigitalId(String typeId) {

		final List<EventsDigitalTwinTemplateDTO> lEventsDTO = new ArrayList<>();
		final List<EventsDigitalTwinTemplate> lEvents = evtDigitalTwinTemplateRepo
				.findByTemplateId(digitalTwinTemplateRepo.findById(typeId).orElse(new DigitalTwinTemplate()));

		for (final EventsDigitalTwinTemplate event : lEvents) {
			lEventsDTO.add(new EventsDigitalTwinTemplateDTO(event.getId(), event.getName(),
					event.getDescription() == null ? null : event.getDescription(),
					event.getDataType() == null ? null : event.getDataType().name()));
		}

		return lEventsDTO;
	}

	@Override
	public String getLogicByDigitalId(String typeId) {
		final String logic = digitalTwinTemplateRepo.findById(typeId).orElse(new DigitalTwinTemplate()).getLogic();
		if (logic != null) {
			return logic.replace("\\r", "");
		}
		return "";
	}

	@Override
	public List<String> getAllIdentifications() {
		final List<DigitalTwinTemplate> digitalTypes = digitalTwinTemplateRepo.findAllByOrderByIdentificationAsc();
		final List<String> identifications = new ArrayList<>();
		for (final DigitalTwinTemplate type : digitalTypes) {
			identifications.add(type.getIdentification());
		}
		return identifications;
	}

	@Override
	public List<DigitalTwinTemplate> getAll() {
		return digitalTwinTemplateRepo.findAll();
	}

	@Override
	public void createDigitalTwinType(DigitalTwinTemplate digitalTwinType, HttpServletRequest httpServletRequest, String idOld) {
		if (digitalTwinTemplateRepo.findByIdentification(digitalTwinType.getIdentification()) == null) {
			try {
				
				final String[] properties = httpServletRequest.getParameterValues(PROP_STR);
				final String[] actions = httpServletRequest.getParameterValues("acciones");
				final String[] events = httpServletRequest.getParameterValues("eventos");
				final String logic = httpServletRequest.getParameter("logic");

				final Set<PropertyDigitalTwinTemplate> propertyDigitalTwinTemplates = new HashSet<>();
				final Set<ActionsDigitalTwinTemplate> actionDigitalTwinTemplates = new HashSet<>();
				final Set<EventsDigitalTwinTemplate> eventDigitalTwinTemplates = new HashSet<>();

				final User user = userService.getUser(digitalTwinType.getUser().getUserId());
				if (user != null) {
					digitalTwinType.setUser(user);

					addProperties(properties, propertyDigitalTwinTemplates, digitalTwinType);
					addActions(actions, actionDigitalTwinTemplates, digitalTwinType);
					addEvents(events, eventDigitalTwinTemplates, digitalTwinType);

					digitalTwinType.setPropertyDigitalTwinTemplates(propertyDigitalTwinTemplates);
					digitalTwinType.setActionDigitalTwinTemplates(actionDigitalTwinTemplates);
					digitalTwinType.setEventDigitalTwinTemplates(eventDigitalTwinTemplates);
					digitalTwinType.setLogic(logic.replace("\\n", System.getProperty("line.separator"))
							.replace("\\r", "").replace("\\t", "   "));
					if(idOld != null) {
						digitalTwinType.setId(idOld);
					}
					digitalTwinTemplateRepo.save(digitalTwinType);
				} else {
					log.error("Invalid user");
				}

			} catch (final Exception e) {
				throw new DigitalTwinServiceException("Problems creating the digital twin type", e);
			}

		} else {
			throw new DigitalTwinServiceException(
					"Digital Twin Type with identification: " + digitalTwinType.getIdentification() + " exists");
		}
	}
	
	
	@Override
	public void createDigitalTwinType(DigitalTwinTemplate digitalTwinType) {
		if (digitalTwinTemplateRepo.findByIdentification(digitalTwinType.getIdentification()) == null) {
			try {

				final User user = userService.getUser(digitalTwinType.getUser().getUserId());
				if (user != null) {
					digitalTwinType.setUser(user);

					digitalTwinType.setLogic(digitalTwinType.getLogic().replace("\\n", System.getProperty("line.separator"))
							.replace("\\r", "").replace("\\t", "   "));
					digitalTwinTemplateRepo.save(digitalTwinType);
				} else {
					log.error("Invalid user");
				}

			} catch (final Exception e) {
				throw new DigitalTwinServiceException("Problems creating the digital twin type", e);
			}

		} else {
			throw new DigitalTwinServiceException(
					"Digital Twin Type with identification: " + digitalTwinType.getIdentification() + " exists");
		}
	}
	

	private void addProperties(String[] properties, Set<PropertyDigitalTwinTemplate> propertyDigitalTwinTypes,
			DigitalTwinTemplate digitalTwinTemplate) {
		if (properties != null && !properties[0].equals("")) {
			for (final String prop : properties) {
				final JSONObject json = new JSONObject(prop);
				final PropertyDigitalTwinTemplate p = new PropertyDigitalTwinTemplate();
				p.setDescription(json.getString(DESC_STR));
				p.setName(json.getString("name"));
				p.setType(Type.valueOf(json.getString("type").toUpperCase()));
				p.setUnit(json.getString("units").equals("undefined") ? null : json.getString("units"));
				p.setWriteOnly(json.getBoolean("writeOnly"));
				p.setReadOnly(json.getBoolean("readOnly"));
				p.setTemplateId(digitalTwinTemplate);
				propertyDigitalTwinTypes.add(p);
			}
		}
	}

	private void addActions(String[] actions, Set<ActionsDigitalTwinTemplate> actionDigitalTwinTypes,
			DigitalTwinTemplate digitalTwinTemplate) {
		if (actions != null && !actions[0].equals("")) {
			for (final String action : actions) {
				final ActionsDigitalTwinTemplate act = new ActionsDigitalTwinTemplate();
				final JSONObject json = new JSONObject(action);
				act.setName(json.getString("name"));
				act.setDescription(json.getString(DESC_STR).equals("undefined") ? null : json.getString(DESC_STR));
				act.setTemplateId(digitalTwinTemplate);
				actionDigitalTwinTypes.add(act);
			}
		}
	}

	private void addEvents(String[] events, Set<EventsDigitalTwinTemplate> eventDigitalTwinTypes,
			DigitalTwinTemplate digitalTwinTemplate) {
		if (events != null && !events[0].equals("")) {
			for (final String event : events) {
				final EventsDigitalTwinTemplate evt = new EventsDigitalTwinTemplate();
				final JSONObject json = new JSONObject(event);
				evt.setName(json.getString("name"));
				evt.setDescription(json.getString(DESC_STR).equals("undefined") ? null : json.getString(DESC_STR));
				if (!json.getString("dataType").equals("null")) {
					evt.setDataType(EventsDigitalTwinTemplate.Type.valueOf(json.getString("dataType").toUpperCase()));
				}
				evt.setTemplateId(digitalTwinTemplate);
				eventDigitalTwinTypes.add(evt);
			}
		}
	}

	@Override
	public void getDigitalTwinToUpdate(Model model, String id, String sessionUserId) {
		model.addAttribute("ontologies", ontologyService.getAllOntologies(sessionUserId));
		final DigitalTwinTemplate digitalTwinType = digitalTwinTemplateRepo.findById(id).orElse(null);
		if (digitalTwinType != null) {
			model.addAttribute("digitaltwintype", digitalTwinType);
			model.addAttribute(PROP_STR, getPropertiesByDigitalId(id));
			model.addAttribute("acciones", getActionsByDigitalId(id));
			model.addAttribute("eventos", getEventsByDigitalId(id));
			model.addAttribute("logica", getLogicByDigitalId(id));
		} else {
			log.error("DigitalTwinType with id:" + id + ", not found.");
		}
	}

	@Override
	public void updateDigitalTwinType(DigitalTwinTemplate digitalTwinType, HttpServletRequest httpServletRequest) {

		// Update DigitalTwinType
		final DigitalTwinTemplate digitalTwinTypeDb = digitalTwinTemplateRepo.findById(digitalTwinType.getId())
				.orElse(null);
		if (digitalTwinTypeDb != null) {
			editDeleteDigitalTwinType(digitalTwinTypeDb);
			createDigitalTwinType(digitalTwinType, httpServletRequest, digitalTwinTypeDb.getId());
			createOntologyForShadow(digitalTwinType, httpServletRequest);
		} else {
			log.error("DigitalTwinType with identification:" + digitalTwinType.getIdentification()
					+ "don't exist in data base to update.");
		}

	}
	
	@Override
	public void updateDigitalTwinType(DigitalTwinTemplate digitalTwinType) {

		// Update DigitalTwinType
		final DigitalTwinTemplate digitalTwinTypeDb = digitalTwinTemplateRepo.findById(digitalTwinType.getId())
				.orElse(null);
		if (digitalTwinTypeDb != null) {
			deleteDigitalTwinType(digitalTwinTypeDb);
			createDigitalTwinType(digitalTwinType);
			createOntologyForShadow(digitalTwinType);
		} else {
			log.error("DigitalTwinType with identification:" + digitalTwinType.getIdentification()
					+ "don't exist in data base to update.");
		}

	}

	@Override
	public void deleteDigitalTwinType(DigitalTwinTemplate digitalTwinType) {
		
		Set<DigitalTwin> digitalTwins = digitalTwinType.getDigitalTwins();
		List<DigitalTwin> digitalTwinsList = new ArrayList<>(digitalTwins);
		
		for (DigitalTwin twin : digitalTwinsList) {
			digitalTwinService.deleteDigitalTwin(twin);
		}
		
		if (resourceService.isResourceSharedInAnyProject(digitalTwinType))
			throw new OPResourceServiceException(
					"This DigitalTwin Template is shared within a Project, revoke access from project prior to deleting");
		final List<PropertyDigitalTwinTemplate> lProperties = propDigitalTwinTemplateRepo
				.findByTemplateId(digitalTwinType);
		if (!CollectionUtils.isEmpty(lProperties)) {
			propDigitalTwinTemplateRepo.deleteAll(lProperties);
		}
		final List<ActionsDigitalTwinTemplate> lActions = actDigitalTwinTemplateRepo.findByTemplateId(digitalTwinType);
		if (!CollectionUtils.isEmpty(lActions)) {
			actDigitalTwinTemplateRepo.deleteAll(lActions);
		}
		final List<EventsDigitalTwinTemplate> lEvents = evtDigitalTwinTemplateRepo.findByTemplateId(digitalTwinType);
		if (!CollectionUtils.isEmpty(lEvents)) {
			evtDigitalTwinTemplateRepo.deleteAll(lEvents);
		}
		digitalTwinTemplateRepo.delete(digitalTwinType);
	}
	
	@Override
	public void editDeleteDigitalTwinType(DigitalTwinTemplate digitalTwinType) {
		
		final List<PropertyDigitalTwinTemplate> lProperties = propDigitalTwinTemplateRepo
				.findByTemplateId(digitalTwinType);
		if (!CollectionUtils.isEmpty(lProperties)) {
			propDigitalTwinTemplateRepo.deleteAll(lProperties);
		}
		final List<ActionsDigitalTwinTemplate> lActions = actDigitalTwinTemplateRepo.findByTemplateId(digitalTwinType);
		if (!CollectionUtils.isEmpty(lActions)) {
			actDigitalTwinTemplateRepo.deleteAll(lActions);
		}
		final List<EventsDigitalTwinTemplate> lEvents = evtDigitalTwinTemplateRepo.findByTemplateId(digitalTwinType);
		if (!CollectionUtils.isEmpty(lEvents)) {
			evtDigitalTwinTemplateRepo.deleteAll(lEvents);
		}
		digitalTwinTemplateRepo.delete(digitalTwinType);
	}
	
	@Override
	public List<DigitalTwinTemplate> getDigitalTwinTypesByUserId(String sessionUserId) {
		final User sessionUser = userService.getUser(sessionUserId);
		if (userService.isUserAdministrator(sessionUser)) {
			return digitalTwinTemplateRepo.findAll();
		} else {
			return digitalTwinTemplateRepo.findByUserAndIsPublic(sessionUser);
		}
	}

	@Override
	public List<DigitalTwinTemplate> getDigitalTwinTypesByUserIdAndIdentification(String sessionUserId,
			String identification) {
		final User sessionUser = userService.getUser(sessionUserId);
		if (userService.isUserAdministrator(sessionUser)) {
			return digitalTwinTemplateRepo.findByIdentificationContaining(identification);
		} else {
			return digitalTwinTemplateRepo.findByUserAndIdentificationLike(sessionUser, identification);
		}
	}

	@Override
	public void createOntologyForShadow(DigitalTwinTemplate type, HttpServletRequest httpServletRequest) {
		final String[] properties = httpServletRequest.getParameterValues(PROP_STR);
		final JSONObject json = new JSONObject();

		try {
			json.put("$schema", "http://json-schema.org/draft-04/schema#");
			json.put("tittle", TWIN_PROP_STR + type.getIdentification().substring(0, 1).toUpperCase()
					+ type.getIdentification().substring(1));
			json.put("type", "object");

			final JSONObject propertiesBis = new JSONObject();
			final JSONObject status = new JSONObject();
			final JSONArray requiredBis = new JSONArray();

			if (properties != null && !properties[0].equals("")) {
				for (final String prop : properties) {
					final JSONObject j = new JSONObject(prop);

					status.put(j.getString("name"), new JSONObject("{\"type\":\"" + j.getString("type") + "\"}"));
				}
			}
			status.put("type", "object");
			propertiesBis.put("status", status);
			propertiesBis.put("type", new JSONObject("{\"type\":\"string\"}"));
			propertiesBis.put("deviceId", new JSONObject("{\"type\":\"string\"}"));
			propertiesBis.put("timestamp", new JSONObject("{\"type\":\"string\",\"format\":\"date-time\"}"));

			requiredBis.put("type");
			requiredBis.put("deviceId");
			requiredBis.put("timestamp");

			json.put("properties", propertiesBis);
			json.put("required", requiredBis);
			json.put("additionalProperties", true);

			Ontology ontology = ontologyRepo.findByIdentification(TWIN_PROP_STR
					+ type.getIdentification().substring(0, 1).toUpperCase() + type.getIdentification().substring(1));
			final OntologyConfiguration config = new OntologyConfiguration(httpServletRequest);

			if (ontology == null) {
				ontology = new Ontology();
				ontology.setActive(true);
				ontology.setDataModel(dataModelRepo.findDatamodelsByIdentification("EmptyBase"));
				ontology.setDescription("Shadow of the Digital Twin type");
				ontology.setIdentification(TWIN_PROP_STR + type.getIdentification().substring(0, 1).toUpperCase()
						+ type.getIdentification().substring(1));
				ontology.setJsonSchema(json.toString());
				ontology.setPublic(false);
				ontology.setUser(type.getUser());
				ontology.setRtdbDatasource(RtdbDatasource.DIGITAL_TWIN);

				ontologyService.createOntology(ontology, config);
			} else {
				ontology.setJsonSchema(json.toString());

				ontologyService.updateOntologyDigitalTwinTemplate(ontology, type.getUser().getUserId(), config);
			}

		} catch (final JSONException e) {
			log.error("Error creating the ontology for the shadow od the Digital Twin Type " + type.getIdentification(),
					e);
		}

	}
	
	@Override
	public void createOntologyForShadow(DigitalTwinTemplate type) {
		
		final JSONObject json = new JSONObject();

		try {
			json.put("$schema", "http://json-schema.org/draft-04/schema#");
			json.put("tittle", TWIN_PROP_STR + type.getIdentification().substring(0, 1).toUpperCase()
					+ type.getIdentification().substring(1));
			json.put("type", "object");

			final JSONObject propertiesBis = new JSONObject();
			final JSONObject status = new JSONObject();
			final JSONArray requiredBis = new JSONArray();

			Set<PropertyDigitalTwinTemplate> properties = type.getPropertyDigitalTwinTemplates();
			
			if (properties != null && properties.size()>0) {
				
				properties.forEach(prop->{
					status.put(prop.getName(), new JSONObject("{\"type\":\"" + prop.getType() + "\"}"));
				});
			
			}
			status.put("type", "object");
			propertiesBis.put("status", status);
			propertiesBis.put("type", new JSONObject("{\"type\":\"string\"}"));
			propertiesBis.put("deviceId", new JSONObject("{\"type\":\"string\"}"));
			propertiesBis.put("timestamp", new JSONObject("{\"type\":\"string\",\"format\":\"date-time\"}"));

			requiredBis.put("type");
			requiredBis.put("deviceId");
			requiredBis.put("timestamp");

			json.put("properties", propertiesBis);
			json.put("required", requiredBis);
			json.put("additionalProperties", true);

			Ontology ontology = ontologyRepo.findByIdentification(TWIN_PROP_STR
					+ type.getIdentification().substring(0, 1).toUpperCase() + type.getIdentification().substring(1));
			
			final OntologyConfiguration config = new OntologyConfiguration();

			if (ontology == null) {
				ontology = new Ontology();
				ontology.setActive(true);
				ontology.setDataModel(dataModelRepo.findDatamodelsByIdentification("EmptyBase"));
				ontology.setDescription("Shadow of the Digital Twin type");
				ontology.setIdentification(TWIN_PROP_STR + type.getIdentification().substring(0, 1).toUpperCase()
						+ type.getIdentification().substring(1));
				ontology.setJsonSchema(json.toString());
				ontology.setPublic(false);
				ontology.setUser(type.getUser());
				ontology.setRtdbDatasource(RtdbDatasource.DIGITAL_TWIN);

				ontologyService.createOntology(ontology, config);
			} else {
				ontology.setJsonSchema(json.toString());

				ontologyService.updateOntology(ontology, type.getUser().getUserId(), config);
			}

		} catch (final JSONException e) {
			log.error("Error creating the ontology for the shadow od the Digital Twin Type " + type.getIdentification(),
					e);
		}

	}
	

	@Override
	public boolean isIdValid(String identification) {

		final String regExp = "^[^\\d].*";
		return (identification.matches(regExp));
	}

	@Override
	public void populateCreateNewType(Model model, String sessionUserId) {

		model.addAttribute("digitaltwintype", new DigitalTwinTemplate());
		model.addAttribute("ontologies", ontologyService.getAllOntologies(sessionUserId));
	}
	
	@Override
	public List<DigitalTwinTemplate> getDigitalTwinTypesByUserIdAndId(String sessionUserId, String identification) {
		final User sessionUser = userService.getUser(sessionUserId);
		if (userService.isUserAdministrator(sessionUser)) {
			return digitalTwinTemplateRepo.findByIdContaining(identification);
		} else {
			return digitalTwinTemplateRepo.findByUserAndIdLike(sessionUser, identification);
		}
	}

	@Override
	public List<DigitalTwinTemplate> getDigitalTwinTypesByUserIdAndIdentificationAndDescr(User sessionUserId,
			String identification, String description) {
		String ident = "";
		String descr = "";
		if (identification != null) {
			ident = identification;
		}
		if (description != null) {
			descr = description;
		}
		if (userService.isUserAdministrator(sessionUserId)) {
			return digitalTwinTemplateRepo.findByIdentificationLikeAndDescriptionLike(ident, descr);
		} else {
			return digitalTwinTemplateRepo.findByUserAndIdentificationAndDescriptionLike(sessionUserId, ident, descr);
		}
	}
	

}
