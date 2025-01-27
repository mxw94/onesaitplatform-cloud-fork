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
package com.minsait.onesait.platform.config.services.form;

import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.config.model.Form;
import com.minsait.onesait.platform.config.model.I18nResources;
import com.minsait.onesait.platform.config.model.Internationalization;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.Role;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.repository.FormRepository;
import com.minsait.onesait.platform.config.repository.I18nResourcesRepository;
import com.minsait.onesait.platform.config.repository.OntologyVirtualRepository;
import com.minsait.onesait.platform.config.services.exceptions.FormServiceException;
import com.minsait.onesait.platform.config.services.internationalization.InternationalizationService;
import com.minsait.onesait.platform.config.services.ontology.OntologyService;
import com.minsait.onesait.platform.config.services.ontology.dto.OntologyFieldDTO;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.user.UserService;

@Service
public class FormServiceImpl implements FormService {

	@Autowired
	private FormRepository formRepository;

	@Autowired
	private OntologyService ontologyService;

	@Autowired
	private OPResourceService resourceService;

	@Autowired
	private UserService userService;
	@Autowired
	private OntologyVirtualRepository ontologyVirtualRepository;
	@Autowired
	I18nResourcesRepository i18nRR;
	@Autowired
	private InternationalizationService internationalizationService;

	private String TEMPLATE_ONTOLOGY_LIST = "ontologyList";
	private String TEMPLATE_ONTOLOGY_SERVER_LIST = "ontologyServerList";
	private String TEMPLATE_CREATE_RECORD = "createRecord";
	private String TEMPLATE_SHOW_RECORD = "showRecord";

	@Override
	public boolean hasUserAccess(String userId, String formId, ResourceAccessType accessType) {
		final Form form = this.getDBForm(formId);
		final User u = userService.getUser(userId);
		boolean theUserHasPermissionToInsertIntoOntology = false;
		boolean theOntologyIsPublic = false;
		if (form == null) {
			return false;
		}
		if (form.getOntology() != null) {
			theUserHasPermissionToInsertIntoOntology = ontologyService.hasUserPermissionForInsert(userId,
					form.getOntology());
			theOntologyIsPublic = form.getOntology().isPublic();
		}
		if (form != null && u != null) {
			return form.getUser().getUserId().equals(userId)
					|| u.getRole().getId().equals(Role.Type.ROLE_ADMINISTRATOR.name())
					|| resourceService.hasAccess(userId, form.getId(), accessType)
					|| theUserHasPermissionToInsertIntoOntology || theOntologyIsPublic;
		}
		return false;
	}

	@Override
	public void create(FormCreateDTO form, String userId) {

		if (formRepository.findByCode(this.createCode(form.getName(), userId)).isPresent()) {
			throw new FormServiceException("A form with that name already exists");
		}
		final User u = new User();
		u.setUserId(userId);
		final Form f = new Form();
		f.setUser(u);
		f.setIdentification(form.getName());
		f.setCode(this.createCode(form.getName(), userId));
		f.setDescription(form.getDescription());
		f.setJsonSchema(form.getJsonSchema());
		f.setConfig(form.getConfig());

		if (StringUtils.hasText(form.getEntity())) {
			Ontology o = ontologyService.getOntologyByIdentification(form.getEntity(), userId);
			if (o == null) {
				o = ontologyService.getOntologyById(form.getEntity(), userId);
			}
			f.setOntology(o);
		}
		formRepository.save(f);
		createModifyI18nResource(f.getId(), form.getI18n(), userId);
	}

	@Override
	public FormDTO getForm(String code) {
		Optional<Form> f = formRepository.findByCode(code);
		if (f.isPresent()) {
			final List<I18nResources> i18n = i18nRR.findByOPResourceId(f.get().getId());
			return FormDTO.builder().id(f.get().getId()).userId(f.get().getUserJson()).name(f.get().getIdentification())
					.jsonSchema(f.get().getJsonSchema())
					.entity(f.get().getOntology() != null ? f.get().getOntology().getIdentification() : null)
					.dateCreated(f.get().getCreatedAt()).dateUpdated(f.get().getUpdatedAt()).code(f.get().getCode())
					.description(f.get().getDescription())
					.i18n(i18n != null && i18n.size() > 0 ? i18n.get(0).getI18n().getId() : null)
					.i18nJson(i18n != null && i18n.size() > 0
							? formatInternationalization(i18n.get(0).getI18n().getJsoni18n())
							: null)
					.config(f.get().getConfig()).build();
		}
		return null;
	}

	@Override
	public FormDTO getFormById(String id) {
		Optional<Form> f = formRepository.findById(id);
		if (f.isPresent()) {
			final List<I18nResources> i18n = i18nRR.findByOPResourceId(f.get().getId());
			return FormDTO.builder().id(f.get().getId()).userId(f.get().getUserJson()).name(f.get().getIdentification())
					.jsonSchema(f.get().getJsonSchema())
					.entity(f.get().getOntology() != null ? f.get().getOntology().getIdentification() : null)
					.dateCreated(f.get().getCreatedAt()).dateUpdated(f.get().getUpdatedAt()).code(f.get().getCode())
					.description(f.get().getDescription())
					.i18n(i18n != null && i18n.size() > 0 ? i18n.get(0).getI18n().getId() : null)
					.i18nJson(i18n != null && i18n.size() > 0
							? formatInternationalization(i18n.get(0).getI18n().getJsoni18n())
							: null)
					.config(f.get().getConfig()).build();
		}
		return null;
	}

	private String formatInternationalization(String i18m) {
		if (i18m == null) {
			return null;
		}
		final JSONObject jInternatilization = new JSONObject(i18m);
		final JSONObject result = new JSONObject();
		if (jInternatilization.has("default") && !jInternatilization.isNull("default")) {
			result.put("language", jInternatilization.get("default"));
		} else {
			Iterator<String> keys = jInternatilization.getJSONObject("languages").keys();
			if (keys.hasNext()) {
				String key = keys.next();
				result.put("language", key);
			}
		}
		if (jInternatilization.has("languages")) {
			result.put("i18n", flatteningNestedJson(jInternatilization.getJSONObject("languages")));
		}
		return result.toString();
	}

	@Override
	public String generateFormFromEntity(String codeTemplate, String entity, String userId) throws IOException {

		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode form = mapper.createObjectNode();
		final ArrayNode components = mapper.createArrayNode();
		((ObjectNode) form).put("display", "form");

		// Not need entity
		if (codeTemplate.equals("empty")) {
			FormUtilsTemplate.createSubmitButton(mapper, components);
			((ObjectNode) form).putArray("components").addAll(components);
			return form.toString();
		}
		// Need entity
		if (entity == null) {
			return null;
		}
		// entity validation
		Ontology o = ontologyService.getOntologyByIdentification(entity, userId);
		if (o == null) {
			o = ontologyService.getOntologyById(entity, userId);
		}
		if (o == null) {
			return null;
		}
		// entity get fields
		final Map<String, OntologyFieldDTO> pMap = ontologyService.getOntologyFieldsAndDescForms(entity, userId);

		if (codeTemplate.equals("unorderedFields")) {
			for (final OntologyFieldDTO ofDTO : pMap.values()) {
				FormUtilsTemplate.createComponent(mapper, ofDTO, components, false);

			}
			// add submit button to form
			FormUtilsTemplate.createSubmitButton(mapper, components);
			((ObjectNode) form).putArray("components").addAll(components);
		} else if (codeTemplate.equals(TEMPLATE_ONTOLOGY_LIST)) {

			// header button
			FormUtilsTemplate.createHeaderPlusButton(mapper, components, false, null);

			// table component
			FormUtilsTemplate.createTableFromEntity(mapper, pMap.values(), o.getIdentification(), getUniqueColumn(o),
					components);

			((ObjectNode) form).putArray("components").addAll(components);
		} else if (codeTemplate.equals(TEMPLATE_ONTOLOGY_SERVER_LIST)) {

			// header button
			FormUtilsTemplate.createHeaderPlusButton(mapper, components, false, null);

			// table component
			FormUtilsTemplate.createTablePaginateOnServerFromEntity(mapper, pMap.values(), o.getIdentification(),
					getUniqueColumn(o), components, false, null, null);

			((ObjectNode) form).putArray("components").addAll(components);
		} else if (codeTemplate.equals(TEMPLATE_CREATE_RECORD)) {

			// header button
			FormUtilsTemplate.createHeaderCreateCancelResetButtons(mapper, components, false, null);

			// table component
			FormUtilsTemplate.createPanelColumnsEntityParameters(mapper, pMap.values(), o.getIdentification(),
					getUniqueColumn(o), components, false);

			((ObjectNode) form).putArray("components").addAll(components);
		} else if (codeTemplate.equals(TEMPLATE_SHOW_RECORD)) {

			// header button
			FormUtilsTemplate.createHeaderCancelButtons(mapper, components, false, null);

			// table component
			FormUtilsTemplate.createPanelColumnsEntityParameters(mapper, pMap.values(), o.getIdentification(),
					getUniqueColumn(o), components, true);

			((ObjectNode) form).putArray("components").addAll(components);
		}

		return form.toString();
	}

	private String generateFormFromSchema(String codeTemplate, String schema, String entity, String userId,
			boolean isCrud) throws IOException {

		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode form = mapper.createObjectNode();
		final ArrayNode components = mapper.createArrayNode();
		((ObjectNode) form).put("display", "form");

		// Not need entity
		if (codeTemplate.equals("empty")) {
			FormUtilsTemplate.createSubmitButton(mapper, components);
			((ObjectNode) form).putArray("components").addAll(components);
			return form.toString();
		}
		// Need schema
		if (schema == null) {
			return null;
		}

		// entity get fields
		final Map<String, OntologyFieldDTO> pMap = ontologyService.getOntologyFieldsAndDescFormsFromSchema(schema,
				userId);

		if (codeTemplate.equals("unorderedFields")) {
			for (final OntologyFieldDTO ofDTO : pMap.values()) {
				FormUtilsTemplate.createComponent(mapper, ofDTO, components, false);

			}
			// add submit button to form
			FormUtilsTemplate.createSubmitButton(mapper, components);
			((ObjectNode) form).putArray("components").addAll(components);
		} else if (codeTemplate.equals(TEMPLATE_ONTOLOGY_LIST)) {

			// header button
			FormUtilsTemplate.createHeaderPlusButton(mapper, components, isCrud, userId);

			// table component
			FormUtilsTemplate.createTableFromEntity(mapper, pMap.values(), entity, "_id.$oid", components);

			((ObjectNode) form).putArray("components").addAll(components);
		} else if (codeTemplate.equals(TEMPLATE_ONTOLOGY_SERVER_LIST)) {
			String formCodeEdit = entity + "-edit-" + userId;
			String formCodeShow = entity + "-show-" + userId;
			// header button
			FormUtilsTemplate.createHeaderPlusButton(mapper, components, isCrud, formCodeEdit);

			// table component
			FormUtilsTemplate.createTablePaginateOnServerFromEntity(mapper, pMap.values(), entity, "_id.$oid",
					components, isCrud, formCodeEdit, formCodeShow);

			((ObjectNode) form).putArray("components").addAll(components);
		} else if (codeTemplate.equals(TEMPLATE_CREATE_RECORD)) {
			String formCodeList = entity + "-list-" + userId;
			// header button
			FormUtilsTemplate.createHeaderCreateCancelResetButtons(mapper, components, isCrud, formCodeList);

			// table component
			FormUtilsTemplate.createPanelColumnsEntityParameters(mapper, pMap.values(), entity, "_id.$oid", components,
					false);

			((ObjectNode) form).putArray("components").addAll(components);
		} else if (codeTemplate.equals(TEMPLATE_SHOW_RECORD)) {

			String formCodeList = entity + "-list-" + userId;
			// header button
			FormUtilsTemplate.createHeaderCancelButtons(mapper, components, isCrud, formCodeList);
			// table component
			FormUtilsTemplate.createPanelColumnsEntityParameters(mapper, pMap.values(), entity, "_id.$oid", components,
					true);

			((ObjectNode) form).putArray("components").addAll(components);
		}
		return form.toString();
	}

	@Override
	public Form getDBForm(String code) {
		Form form = formRepository.findByCode(code).orElse(null);
		if (form == null) {
			form = formRepository.findById(code).orElse(null);
		}
		return form;
	}

	@Override
	public List<FormDTO> getForms(String userId) {
		final User u = userService.getUser(userId);
		if (u != null) {
			if (u.getRole().getId().equals(Role.Type.ROLE_ADMINISTRATOR.name())) {
				return formRepository.findAll().stream()
						.map(f -> FormDTO.builder().id(f.getId()).userId(f.getUserJson()).name(f.getIdentification())
								.jsonSchema(f.getJsonSchema())
								.entity(f.getOntology() != null ? f.getOntology().getIdentification() : null)
								.dateCreated(f.getCreatedAt()).dateUpdated(f.getUpdatedAt()).code(f.getCode())
								.config(f.getConfig()).description(f.getDescription()).build())
						.toList();

			} else {
				return formRepository.findByUser(u).stream()
						.map(f -> FormDTO.builder().id(f.getId()).userId(f.getUserJson()).name(f.getIdentification())
								.jsonSchema(f.getJsonSchema())
								.entity(f.getOntology() != null ? f.getOntology().getIdentification() : null)
								.dateCreated(f.getCreatedAt()).dateUpdated(f.getUpdatedAt()).code(f.getCode())
								.config(f.getConfig()).description(f.getDescription()).build())
						.toList();
			}
		}
		return null;
	}

	@Override
	public void deleteForm(String code, String userId) {
		final User u = userService.getUser(userId);
		final Form f = formRepository.findByCode(code).orElse(null);
		if (u != null && f != null && u.getRole().getId().equals(Role.Type.ROLE_ADMINISTRATOR.name())
				|| f.getUser().getUserId().equals(userId)) {
			i18nRR.deleteAll(i18nRR.findByOPResourceId(f.getId()));
			formRepository.deleteById(f.getId());
		}
	}

	@Override
	public FormDTO updateForm(FormCreateDTO form, String code, String userId) {
		final User u = userService.getUser(userId);
		Form f = formRepository.findByCode(code).orElse(null);
		if (u != null && f != null
				&& (u.getRole().getId().equals(Role.Type.ROLE_ADMINISTRATOR.name())
						|| resourceService.hasAccess(userId, f.getId(), ResourceAccessType.MANAGE)
						|| f.getUser().getUserId().equals(userId))) {
			f.setJsonSchema(form.getJsonSchema());
			f.setConfig(form.getConfig());

			f.setDescription(form.getDescription());
			if (u.getRole().getId().equals(Role.Type.ROLE_ADMINISTRATOR.name())
					|| f.getUser().getUserId().equals(userId)) {
				if (StringUtils.hasText(form.getEntity())) {
					Ontology o = ontologyService.getOntologyByIdentification(form.getEntity(), f.getUser().getUserId());
					if (o == null) {
						o = ontologyService.getOntologyById(form.getEntity(), userId);
					}
					f.setOntology(o);
				} else {
					f.setOntology(null);
				}
			}

			f = formRepository.save(f);

			createModifyI18nResource(f.getId(), form.getI18n(), userId);
			return FormDTO.builder().jsonSchema(f.getJsonSchema()).id(f.getId()).dateCreated(f.getCreatedAt())
					.dateUpdated(f.getUpdatedAt()).name(f.getIdentification()).userId(f.getUserJson())
					.entity(f.getOntology() != null ? f.getOntology().getIdentification() : null).code(f.getCode())
					.build();
		} else {
			throw new FormServiceException(FormServiceException.ErrorType.NOT_FOUND,
					"Cannot update form that does not exist");
		}

	}

	@Override
	public void createModifyI18nResource(String idForm, String i18n, String userId) {

		i18nRR.deleteAll(i18nRR.findByOPResourceId(idForm));
		if (i18n != null && i18n.length() > 0) {
			final Internationalization inter = internationalizationService.getInternationalizationById(i18n, userId);
			final OPResource opr = formRepository.findById(idForm).orElse(null);
			if (inter != null && opr != null) {
				final I18nResources i18nR = new I18nResources();
				i18nR.setI18n(inter);
				i18nR.setOpResource(opr);
				i18nRR.save(i18nR);
			}
		}

	}

	// Create code from name without spaces and userId like code-userid
	@Override
	public String createCode(String name, String userId) {
		return name.replaceAll("\\s+", "") + "-" + userId;
	}

	@Override
	public void clone(String code, String newName, String userId) {
		final Form f = formRepository.findByCode(code).orElse(null);
		final FormCreateDTO formCreateDTO = new FormCreateDTO();
		formCreateDTO.setDescription(f.getDescription());
		if (f.getOntology() != null) {
			formCreateDTO.setEntity(f.getOntology().getIdentification());
		}
		final List<I18nResources> listi18 = i18nRR.findByOPResourceId(f.getId());
		if (listi18 != null && listi18.size() > 0) {
			formCreateDTO.setI18n(listi18.get(0).getI18n().getId());
		}
		formCreateDTO.setJsonSchema(f.getJsonSchema());
		formCreateDTO.setConfig(f.getConfig());
		formCreateDTO.setName(newName);
		this.create(formCreateDTO, userId);

	}

	@Override
	public void cloneById(String id, String newName, String userId) {
		final Form f = formRepository.findById(id).orElse(null);
		final FormCreateDTO formCreateDTO = new FormCreateDTO();
		formCreateDTO.setDescription(f.getDescription());
		if (f.getOntology() != null) {
			formCreateDTO.setEntity(f.getOntology().getIdentification());
		}
		final List<I18nResources> listi18 = i18nRR.findByOPResourceId(f.getId());
		if (listi18 != null && listi18.size() > 0) {
			formCreateDTO.setI18n(listi18.get(0).getI18n().getId());
		}
		formCreateDTO.setJsonSchema(f.getJsonSchema());
		formCreateDTO.setConfig(f.getConfig());
		formCreateDTO.setName(newName);
		this.create(formCreateDTO, userId);
	}

	private String getUniqueColumn(final Ontology ontology) {
		final Ontology.RtdbDatasource datasource = ontology.getRtdbDatasource();

		if (datasource.equals(Ontology.RtdbDatasource.VIRTUAL)) {
			return ontologyVirtualRepository
					.findOntologyVirtualObjectIdByOntologyIdentification(ontology.getIdentification());
		} else if (datasource.equals(Ontology.RtdbDatasource.ELASTIC_SEARCH)
				|| datasource.equals(Ontology.RtdbDatasource.OPEN_SEARCH)) {
			return "_id";
		} else if (datasource.equals(Ontology.RtdbDatasource.COSMOS_DB)) {
			return "id";
		} else if (datasource.equals(Ontology.RtdbDatasource.PRESTO)) {
			return "";
		} else if (datasource.equals(Ontology.RtdbDatasource.TIMESCALE)) {
			return null;
		} else {
			return "_id.$oid";
		}
	}

	private JSONObject flatteningNestedJson(org.json.JSONObject json) {

		JSONObject internationalization = new JSONObject();
		// keys = EN,ES,...
		Iterator<String> keys = json.keys();

		while (keys.hasNext()) {
			String key = keys.next();

			if (json.get(key) instanceof JSONObject) {
				JSONObject value = new JSONObject();
				flatten(json.getJSONObject(key), value, "");
				internationalization.put(key, value);

			}
		}
		return internationalization;
	}

	private void flatten(Object json, JSONObject result, String prefix) {

		if (json instanceof JSONObject) {
			Iterator<String> keys = ((JSONObject) json).keys();
			while (keys.hasNext()) {
				String key = keys.next();
				if (((JSONObject) json).get(key) instanceof JSONObject) {
					flatten(((JSONObject) json).getJSONObject(key), result, prefix + key + ".");

				} else {
					result.put(prefix + key, ((JSONObject) json).get(key));
				}
			}
		} else {
			result.put(prefix, json);
		}
	}

	@Override
	public FormCreateCRUDDTO createCRUDForms(String ontology, String schema, String userId) {
		FormCreateCRUDDTO dto = new FormCreateCRUDDTO();

		// create list
		if (!formRepository.findByCode(ontology + "-list" + userId).isPresent()) {
			createListForm(ontology, schema, userId);
		}
		if (!formRepository.findByCode(ontology + "-edit" + userId).isPresent()) {
			createEditForm(ontology, schema, userId);
		}
		if (!formRepository.findByCode(ontology + "-show" + userId).isPresent()) {
			createShowForm(ontology, schema, userId);
		}
		return dto;
	}

	private String createListForm(String ontology, String schema, String userId) {
		// createCode
		String code = this.createCode(ontology + "-list", userId);
		String formSchema = "";
		// generate template
		try {
			formSchema = this.generateFormFromSchema(TEMPLATE_ONTOLOGY_SERVER_LIST, schema, ontology, userId, true);
		} catch (IOException e) {
			e.printStackTrace();
		}
		// create form
		FormCreateDTO form = new FormCreateDTO();
		form.setCode(code);
		form.setConfig("{\"datasources\":[]}");
		form.setDescription("automatically created form for " + ontology);
		form.setEntity(ontology);
		form.setJsonSchema(formSchema);
		form.setName(ontology + "-list");
		this.create(form, userId);
		// return formcode
		return code;
	}

	private String createEditForm(String ontology, String schema, String userId) {
		// createCode
		String code = this.createCode(ontology + "-list", userId);
		String formSchema = "";
		// generate template
		try {
			formSchema = this.generateFormFromSchema(TEMPLATE_CREATE_RECORD, schema, ontology, userId, true);
		} catch (IOException e) {
			e.printStackTrace();
		}
		// create form
		FormCreateDTO form = new FormCreateDTO();
		form.setCode(code);
		form.setConfig("{\"datasources\":[]}");
		form.setDescription("automatically created form for " + ontology);
		form.setEntity(ontology);
		form.setJsonSchema(formSchema);
		form.setName(ontology + "-edit");
		this.create(form, userId);
		// return formcode
		return code;
	}

	private String createShowForm(String ontology, String schema, String userId) {
		// createCode
		String code = this.createCode(ontology + "-list", userId);
		String formSchema = "";
		// generate template
		try {
			formSchema = this.generateFormFromSchema(TEMPLATE_SHOW_RECORD, schema, ontology, userId, true);
		} catch (IOException e) {
			e.printStackTrace();
		}
		// create form
		FormCreateDTO form = new FormCreateDTO();
		form.setCode(code);
		form.setConfig("{\"datasources\":[]}");
		form.setDescription("automatically created form for " + ontology);
		form.setEntity(ontology);
		form.setJsonSchema(formSchema);
		form.setName(ontology + "-show");
		this.create(form, userId);
		// return formcode
		return code;
	}
}
