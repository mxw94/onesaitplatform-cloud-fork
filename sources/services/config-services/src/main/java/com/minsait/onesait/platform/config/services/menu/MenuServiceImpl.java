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
package com.minsait.onesait.platform.config.services.menu;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.javaparser.utils.Log;
import com.minsait.onesait.platform.config.model.ConsoleMenu;
import com.minsait.onesait.platform.config.model.Role;
import com.minsait.onesait.platform.config.model.Rollback;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.ConsoleMenuRepository;
import com.minsait.onesait.platform.config.services.rollback.RollbackService;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import groovy.util.logging.Slf4j;

@Service
@Slf4j
public class MenuServiceImpl implements MenuService {

	@Autowired
	private ConsoleMenuRepository consoleMenuRepository;
	@Autowired
	private RollbackService rollbackService;

	private static final String CONSTANT_RN = "\r\n";
	private static final String CONSTANT_TYPE_STRING = "\"type\": \"string\",";
	private static final String CONSTANT_DEFAULT = "\"default\": \"\",";
	private static final String CONSTANT_PATTERN = "\"pattern\": \"^(.*)$\"";
	private static final String CONSTANT = "},";

	@Override
	public String loadMenuByRole(User user) {
		if (user != null)
			return consoleMenuRepository.findByRoleType(user.getRole()).getJson();
		else
			return null;
	}

	@Override
	public ConsoleMenu findByRoleType(Role roleType) {

		return consoleMenuRepository.findByRoleType(roleType);
	}

	@Override
	public Optional<ConsoleMenu> findById(String idMenu) {

		return consoleMenuRepository.findById(idMenu);
	}

	@Override
	public List<ConsoleMenu> findAll() {

		return consoleMenuRepository.findAll();
	}

	@Override
	public void saveMenu(ConsoleMenu menu) {

		consoleMenuRepository.save(menu);
	}

	@Override
	public void updateMenu(String menuId, String menuJson) {
		try {
			consoleMenuRepository.findById(menuId).ifPresent(menu -> {
				menu.setJson(menuJson);
				menu.setUpdatedAt(new Date());

				consoleMenuRepository.save(menu);
			});
		} catch (final RuntimeException e) {
			Log.error(e.getMessage());
		}

	}

	@Override
	public boolean updateMenuJson(ConsoleMenu menu, String menuJson) {

		ObjectMapper mapper = new ObjectMapper();
		JsonSchemaFactory schemaFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V201909);

		try {

			final String jsonSchema = "{" + CONSTANT_RN + "  \"definitions\": {}," + CONSTANT_RN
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
				return false;
			}

		} catch (final Exception e) {
			return false;
		}

		menu.setJson(menuJson);
		menu.setUpdatedAt(new Date());
		consoleMenuRepository.save(menu);

		return true;
	}

	@Override
	public ConsoleMenu rollbackMenu(ConsoleMenu consoleMenu) {
		Rollback rollback = rollbackService.findByEntityId(consoleMenu.getId());
		try {
			ConsoleMenu originalMenu = (ConsoleMenu) fromString(rollback.getSerialization());
			final String originalMenuJson = originalMenu.getJson();

			consoleMenu.setJson(originalMenuJson);
			consoleMenuRepository.save(consoleMenu);
			return originalMenu;

		} catch (ClassNotFoundException | IOException e) {
			e.printStackTrace();
			return null;
		}

	}

	private static Object fromString(String s) throws IOException, ClassNotFoundException {
		byte[] data = Base64.getDecoder().decode(s);
		InputStream targetStream = new ByteArrayInputStream(data);
		ObjectInputStream ois = new ObjectInputStream(targetStream);
		Object o = ois.readObject();
		ois.close();
		return o;
	}

}
