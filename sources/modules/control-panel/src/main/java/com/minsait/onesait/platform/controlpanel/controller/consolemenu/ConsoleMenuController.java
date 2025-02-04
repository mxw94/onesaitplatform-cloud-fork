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
package com.minsait.onesait.platform.controlpanel.controller.consolemenu;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Set;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.minsait.onesait.platform.config.model.ConsoleMenu;
import com.minsait.onesait.platform.config.repository.ConsoleMenuRepository;
import com.minsait.onesait.platform.config.services.menu.MenuServiceImpl;
import com.minsait.onesait.platform.controlpanel.controller.rollback.RollbackController;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/consolemenu")
@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
@Slf4j
public class ConsoleMenuController {

	private final static String CHILDREN = "children";
	private final static String STATE = "state";
	private final static String CHECKED = "checked";
	private final static String SELECTED = "selected";
	private final static String ID = "id";
	private final static String APPLICATIONS = "applications";
	private final static String NAVIGATION = "navigation";
	private final static String TITLE = "title";
	private final static String ICON = "icon";
	private final static String EN = "EN";
	private final static String SUBMENU = "submenu";
	private final static String FAVORITES = "favorites";
	private final static String ACTIVE = "active";
	private final static String TEXT = "text";

	@Autowired
	private ConsoleMenuRepository consoleMenuRepository;
	@Autowired
	private MenuServiceImpl menuService;
	@Autowired
	private RollbackController rollbackController;
	@Autowired
	private AppWebUtils utils;
	@Autowired
	private HttpSession httpSession;

	private static final String CONSTANT_RN = "\r\n";
	private static final String CONSTANT_TYPE_STRING = "\"type\": \"string\",";
	private static final String CONSTANT_DEFAULT = "\"default\": \"\",";
	private static final String CONSTANT_PATTERN = "\"pattern\": \"^(.*)$\"";
	private static final String CONSTANT = "},";
	private static final String APP_ID = "appId";
	private static final String APP_WIZARD_ID = "appWizardId";

	@GetMapping(value = "/list", produces = "text/html")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	public String list(Model model) {
		// CLEANING APP_ID FROM SESSION
		httpSession.removeAttribute(APP_ID);
		httpSession.removeAttribute(APP_WIZARD_ID);

		model.addAttribute("menus", consoleMenuRepository.findAll());

		return "consolemenu/list";
	}

	@GetMapping(value = "/show/{id}", produces = "text/html")
	public String show(Model model, @PathVariable("id") String id) {

		ConsoleMenu menu = consoleMenuRepository.findById(id).orElse(new ConsoleMenu());
		model.addAttribute("option", "show");
		model.addAttribute("menu", menu.getJson());
		model.addAttribute("role", menu.getRoleType().getName());
		model.addAttribute("treeOptions", buildMenuOptions(menu.getJson()));
		model.addAttribute("isUpdated", false);

		return "consolemenu/show";
	}

	@GetMapping(value = "/edit/{id}", produces = "text/html")
	public String edit(Model model, @PathVariable("id") String id) {

		ConsoleMenu menu = consoleMenuRepository.findById(id).orElse(new ConsoleMenu());
		model.addAttribute("option", "edit");
		model.addAttribute("menu", menu.getJson());
		model.addAttribute("idCm", id);
		model.addAttribute("role", menu.getRoleType().getName());
		model.addAttribute("treeOptions", buildMenuOptions(menu.getJson()));
		model.addAttribute("isUpdated", true);

		return "consolemenu/show";
	}

	private List<MenuOptionDTO> buildMenuOptions(String json) {
		List<MenuOptionDTO> options = new ArrayList<>();
		ObjectMapper mapper = new ObjectMapper();

		JsonNode menu;
		try {
			menu = mapper.readTree(json);
			if (menu.has(NAVIGATION)) {
				JsonNode nav = menu.get(NAVIGATION);
				if (nav.isArray()) {
					nav.forEach(n -> {
						if (!n.get(ID).asText().equals(FAVORITES)) {
							MenuOptionDTO parent = new MenuOptionDTO();
							List<MenuOptionDTO> children = new ArrayList<>();
							parent.setName(n.get(TITLE).get(EN).asText());
							parent.setIcon(n.get(ICON).asText());
							if (n.has(ACTIVE)) {
								parent.setActive(n.get(ACTIVE).asBoolean());
							}
							JsonNode subOptions = n.get(SUBMENU);
							if (subOptions.isArray()) {
								subOptions.forEach(s -> {
									MenuOptionDTO child = new MenuOptionDTO();
									child.setName(s.get(TITLE).get(EN).asText());
									child.setActive(s.get(ACTIVE).asBoolean());
									children.add(child);
								});
								parent.setChildren(children);
							}
							options.add(parent);
						}
					});
				}
			}
		} catch (JsonProcessingException e) {
			log.error("Error processing Menu JSON.", e);
		}
		return options;
	}

	private JsonNode reBuildMenuOptions(JsonNode jsonArray, JsonNode menuJson) {
		JsonNode menuOptsDB = menuJson.get(NAVIGATION);
		jsonArray.iterator().forEachRemaining(parent -> {
			menuOptsDB.iterator().forEachRemaining(parentDB -> {
				if (parentDB.get(TITLE).get(EN).asText().equals(parent.get(TEXT).asText())) {
					ObjectNode p = (ObjectNode) parentDB;
					p.put(ACTIVE, parent.get(STATE).get(SELECTED).asBoolean());
					if (parent.has(CHILDREN) && !parent.get(CHILDREN).isEmpty()) {
						p.put(ACTIVE, parent.get(STATE).get(SELECTED).asBoolean());
						JsonNode submenus = parentDB.get(SUBMENU);
						parent.get(CHILDREN).iterator().forEachRemaining(child -> {
							submenus.iterator().forEachRemaining(subMenuDB -> {
								if (subMenuDB.get(TITLE).get(EN).asText().equals(child.get(TEXT).asText())) {
									ObjectNode sub = (ObjectNode) subMenuDB;
									sub.put(ACTIVE, child.get(STATE).get(SELECTED).asBoolean());
								}
							});
						});
						if (!areAnyChildrenActive(submenus)) {
							p = (ObjectNode) parentDB;
							p.put(ACTIVE, false);
						}
						else {
							p = (ObjectNode) parentDB;
							p.put(ACTIVE, true);
						}
					}
					 
				}
			});
		});
		return menuJson;
	}

	private Boolean areAnyChildrenActive(JsonNode childs) {
		Boolean areAnyActive = false;
		if (childs.isArray()) {
			for (JsonNode child : childs) {
				if (child.get(ACTIVE).asBoolean()) {
					areAnyActive = true;
				}
			}
		}
		return areAnyActive;
	}

	@Transactional
	@PostMapping(value = "/upload", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	public ResponseEntity<ConsoleMenu> updateConsoleMenu(@RequestParam String menuId, @RequestParam String menuJson,
			HttpServletRequest request) throws IOException, ProcessingException {
		
		ObjectMapper mapper = new ObjectMapper();
		JsonSchemaFactory schemaFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V201909);
		try {
			final String jsonSchema ="{" + CONSTANT_RN + "  \"definitions\": {}," + CONSTANT_RN
					+ "  \"type\": \"object\"," + CONSTANT_RN + "  \"title\": \"The Root Schema\"," + CONSTANT_RN
					+ "  \"required\": [" + CONSTANT_RN + "    \"menu\"," + CONSTANT_RN + "    \"rol\"," + CONSTANT_RN
					+ "    \"noSession\"," + CONSTANT_RN + "    \"navigation\"" + CONSTANT_RN + "  ]," + CONSTANT_RN
					+ "  \"properties\": {" + CONSTANT_RN + "    \"menu\": {" + CONSTANT_RN + CONSTANT_TYPE_STRING
					+ CONSTANT_RN + "      \"title\": \"The Menu Schema\"," + CONSTANT_RN + CONSTANT_DEFAULT
					+ CONSTANT_RN + CONSTANT_PATTERN + CONSTANT_RN + CONSTANT + CONSTANT_RN + "    \"rol\": {"
					+ CONSTANT_RN + CONSTANT_TYPE_STRING + CONSTANT_RN + "      \"title\": \"The Rol Schema\","
					+ CONSTANT_RN + CONSTANT_DEFAULT + CONSTANT_RN + CONSTANT_PATTERN + CONSTANT_RN + "    },"
					+ CONSTANT_RN + "    \"noSession\": {" + CONSTANT_RN + CONSTANT_TYPE_STRING + CONSTANT_RN
					+ "      \"title\": \"The Nosession Schema\"," + CONSTANT_RN + CONSTANT_DEFAULT + CONSTANT_RN
					+ CONSTANT_PATTERN + CONSTANT_RN + "    }," + CONSTANT_RN + "    \"navigation\": {" + CONSTANT_RN
					+ "      \"type\": \"array\"," + CONSTANT_RN + "      \"title\": \"The Navigation Schema\","
					+ CONSTANT_RN + "      \"items\": {" + CONSTANT_RN + "        \"type\": \"object\"," + CONSTANT_RN
					+ "        \"title\": \"The Items Schema\"," + CONSTANT_RN + "        \"required\": [" + CONSTANT_RN
					+ "          \"title\"," + CONSTANT_RN + "          \"icon\"," + CONSTANT_RN + "          \"url\","
					+ CONSTANT_RN + "          \"submenu\"" + CONSTANT_RN + "        ]," + CONSTANT_RN
					+ "        \"properties\": {" + CONSTANT_RN + "          \"title\": {" + CONSTANT_RN
					+ "            \"type\": \"object\"," + CONSTANT_RN + "            \"title\": \"The Title Schema\","
					+ CONSTANT_RN + "            \"required\": [" + CONSTANT_RN + "              \"EN\"," + CONSTANT_RN
					+ "              \"ES\"" + CONSTANT_RN + "            ]," + CONSTANT_RN
					+ "            \"properties\": {" + CONSTANT_RN + "              \"EN\": {" + CONSTANT_RN
					+ CONSTANT_TYPE_STRING + CONSTANT_RN + "                \"title\": \"The En Schema\"," + CONSTANT_RN
					+ CONSTANT_DEFAULT + CONSTANT_RN + CONSTANT_PATTERN + CONSTANT_RN + "              }," + CONSTANT_RN
					+ "              \"ES\": {" + CONSTANT_RN + CONSTANT_TYPE_STRING + CONSTANT_RN
					+ "                \"title\": \"The Es Schema\"," + CONSTANT_RN + CONSTANT_DEFAULT + CONSTANT_RN
					+ CONSTANT_PATTERN + CONSTANT_RN + "              }" + CONSTANT_RN + "            }" + CONSTANT_RN
					+ CONSTANT + CONSTANT_RN + "          \"icon\": {" + CONSTANT_RN + CONSTANT_TYPE_STRING
					+ CONSTANT_RN + "            \"title\": \"The Icon Schema\"," + CONSTANT_RN + CONSTANT_DEFAULT
					+ CONSTANT_RN + CONSTANT_PATTERN + CONSTANT_RN + "          }," + CONSTANT_RN
					+ "          \"url\": {" + CONSTANT_RN + CONSTANT_TYPE_STRING + CONSTANT_RN
					+ "            \"title\": \"The Url Schema\"," + CONSTANT_RN + CONSTANT_PATTERN + CONSTANT_RN
					+ "          }," + CONSTANT_RN + "          \"submenu\": {" + CONSTANT_RN
					+ "            \"type\": \"array\"," + CONSTANT_RN
					+ "            \"title\": \"The Submenu Schema\"," + CONSTANT_RN + "            \"items\": {"
					+ CONSTANT_RN + "              \"type\": \"object\"," + CONSTANT_RN
					+ "              \"title\": \"The Items Schema\"," + CONSTANT_RN + "              \"required\": ["
					+ CONSTANT_RN + "                \"title\"," + CONSTANT_RN + "                \"icon\","
					+ CONSTANT_RN + "                \"url\"" + CONSTANT_RN + "              ]," + CONSTANT_RN
					+ "              \"properties\": {" + CONSTANT_RN + "                \"title\": {" + CONSTANT_RN
					+ "                  \"type\": \"object\"," + CONSTANT_RN
					+ "                  \"title\": \"The Title Schema\"," + CONSTANT_RN
					+ "                  \"required\": [" + CONSTANT_RN + "                    \"EN\"," + CONSTANT_RN
					+ "                    \"ES\"" + CONSTANT_RN + "                  ]," + CONSTANT_RN
					+ "                  \"properties\": {" + CONSTANT_RN + "                    \"EN\": {"
					+ CONSTANT_RN + CONSTANT_TYPE_STRING + CONSTANT_RN
					+ "                      \"title\": \"The En Schema\"," + CONSTANT_RN + CONSTANT_DEFAULT
					+ CONSTANT_RN + CONSTANT_PATTERN + CONSTANT_RN + "                    }," + CONSTANT_RN
					+ "                    \"ES\": {" + CONSTANT_RN + CONSTANT_TYPE_STRING + CONSTANT_RN
					+ "                      \"title\": \"The Es Schema\"," + CONSTANT_RN + CONSTANT_DEFAULT
					+ CONSTANT_RN + CONSTANT_PATTERN + CONSTANT_RN + "                    }" + CONSTANT_RN
					+ "                  }" + CONSTANT_RN + "                }," + CONSTANT_RN
					+ "                \"icon\": {" + CONSTANT_RN + CONSTANT_TYPE_STRING + CONSTANT_RN
					+ "                  \"title\": \"The Icon Schema\"," + CONSTANT_RN + CONSTANT_DEFAULT + CONSTANT_RN
					+ CONSTANT_PATTERN + CONSTANT_RN + "                }," + CONSTANT_RN + "                \"url\": {"
					+ CONSTANT_RN + CONSTANT_TYPE_STRING + CONSTANT_RN
					+ "                  \"title\": \"The Url Schema\"," + CONSTANT_RN + CONSTANT_DEFAULT + CONSTANT_RN
					+ CONSTANT_PATTERN + CONSTANT_RN + "                }" + CONSTANT_RN + "              }"
					+ CONSTANT_RN + "            }" + CONSTANT_RN + "          }" + CONSTANT_RN + "        }"
					+ CONSTANT_RN + "      }" + CONSTANT_RN + "    }" + CONSTANT_RN + "  }" + CONSTANT_RN + "}";
			
				JsonNode menuJsonNode = mapper.readTree(menuJson);
				JsonNode schemaNode = mapper.readTree(jsonSchema);
	            JsonSchema schema = schemaFactory.getSchema(schemaNode);
	            Set<ValidationMessage> validationResult = schema.validate(menuJsonNode);

	            if (!validationResult.isEmpty()) {
	            	log.error("Error validating Json structure: "+ validationResult.toString());
	            	return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	            } 
		} catch (final RuntimeException e) {
			log.error("Error validating Json structure: ", e.getMessage());
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}

		try {
			menuService.updateMenu(menuId, menuJson);
			final Optional<ConsoleMenu> opt = consoleMenuRepository.findById(menuId);
			if (!opt.isPresent())
				return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
			final ConsoleMenu menu = opt.get();

			if (menu.getRoleType().getId().equals(utils.getRole())) {
				utils.setSessionAttribute(request, "menu", menu.getJson());
			}

			return new ResponseEntity<>(menu, HttpStatus.CREATED);

		} catch (final RuntimeException e) {
			log.error("Error updating console menu: ", e);
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}

	}

	@Transactional
	@PostMapping(value = "/upload/tree", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
	public ResponseEntity<ConsoleMenu> updateConsoleMenuTree(@RequestParam String menuId, @RequestParam String menuJson,
			HttpServletRequest request) throws IOException, ProcessingException {

		ConsoleMenu menu = consoleMenuRepository.findById(menuId).orElse(new ConsoleMenu());
		ObjectMapper mapper = new ObjectMapper();
		try {
			JsonNode jsonMenu = reBuildMenuOptions(mapper.readTree(menuJson), mapper.readTree(menu.getJson()));

			menuService.updateMenu(menuId, jsonMenu.toString());
			final Optional<ConsoleMenu> opt = consoleMenuRepository.findById(menuId);
			if (!opt.isPresent())
				return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
			final ConsoleMenu menuT = opt.get();

			if (menu.getRoleType().getId().equals(utils.getRole())) {
				utils.setSessionAttribute(request, "menu", menuT.getJson());
			}

			return new ResponseEntity<>(menuT, HttpStatus.CREATED);

		} catch (final RuntimeException e) {
			log.error("Error updating console menu: ", e);
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}

	}

	@Transactional
	@PostMapping(value = "/rollback/")
	public String rollbackMenu(@RequestParam String menuId, HttpServletRequest request) {

		final Optional<ConsoleMenu> opt = consoleMenuRepository.findById(menuId);
		if (!opt.isPresent())
			return "error/404";
		final ConsoleMenu menu = opt.get();

		final ConsoleMenu originalMenu = (ConsoleMenu) rollbackController.getRollback(menuId);
		final String originalMenuJson = originalMenu.getJson();

		menu.setJson(originalMenuJson);
		consoleMenuRepository.save(menu);

		if (menu.getRoleType().getId().equals(utils.getRole())) {
			utils.setSessionAttribute(request, "menu", menu.getJson());
		}

		return "consolemenu/list";
	}

}
