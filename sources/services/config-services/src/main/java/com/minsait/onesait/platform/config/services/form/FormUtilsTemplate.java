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
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.config.services.ontology.dto.OntologyFieldDTO;

public class FormUtilsTemplate {

	public static void createComponent(ObjectMapper mapper, OntologyFieldDTO ofDTO, ArrayNode components,
			boolean disabled) {

		if (ofDTO.getType().equals("string")) {
			if (ofDTO.getFormat() != null && ofDTO.getFormat().equals("email")) {
				final JsonNode component = mapper.createObjectNode();
				((ObjectNode) component).put("disabled", disabled);
				((ObjectNode) component).put("label", ofDTO.getPath());
				((ObjectNode) component).put("tableView", true);
				((ObjectNode) component).put("key", ofDTO.getPath());
				((ObjectNode) component).put("type", "email");
				((ObjectNode) component).put("input", true);
				if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
					((ObjectNode) component).put("tooltip", ofDTO.getDescription());
				}
				components.add(component);
			} else if (ofDTO.getFormat() != null && ofDTO.getFormat().equals("date")) {
				final JsonNode component = mapper.createObjectNode();
				((ObjectNode) component).put("disabled", disabled);
				((ObjectNode) component).put("label", ofDTO.getPath());
				((ObjectNode) component).put("format", "yyyy-MM-dd");
				((ObjectNode) component).putObject("datePicker");
				((ObjectNode) component.get("datePicker")).put("disableWeekends", false);
				((ObjectNode) component.get("datePicker")).put("disableWeekdays", false);
				((ObjectNode) component).put("tableView", true);
				((ObjectNode) component).put("enableTime", false);
				((ObjectNode) component).put("calculateValue",
						"if(value!=null && value.trim().length>''){\n  value = moment(value).format(\"YYYY-MM-DD\")\n}");
				((ObjectNode) component).put("enableMinDateInput", false);
				((ObjectNode) component).put("enableMaxDateInput", false);
				((ObjectNode) component).put("key", ofDTO.getPath());
				((ObjectNode) component).put("type", "datetime");
				((ObjectNode) component).put("input", true);
				((ObjectNode) component).putObject("widget");
				((ObjectNode) component.get("widget")).put("type", "calendar");
				((ObjectNode) component.get("widget")).put("displayInTimezone", "viewer");
				((ObjectNode) component.get("widget")).put("locale", "en");
				((ObjectNode) component.get("widget")).put("useLocaleSettings", false);
				((ObjectNode) component.get("widget")).put("allowInput", true);
				((ObjectNode) component.get("widget")).put("mode", "single");
				((ObjectNode) component.get("widget")).put("enableTime", false);
				((ObjectNode) component.get("widget")).put("noCalendar", false);
				((ObjectNode) component.get("widget")).put("format", "yyyy-MM-dd");
				((ObjectNode) component.get("widget")).put("hourIncrement", 1);
				((ObjectNode) component.get("widget")).put("minuteIncrement", 1);
				((ObjectNode) component.get("widget")).put("time_24hr", false);
				((ObjectNode) component.get("widget")).putNull("minDate");
				((ObjectNode) component.get("widget")).put("disableWeekends", false);
				((ObjectNode) component.get("widget")).put("disableWeekdays", false);
				((ObjectNode) component.get("widget")).putNull("maxDate");

				if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
					((ObjectNode) component).put("tooltip", ofDTO.getDescription());
				}
				components.add(component);
			} else if (ofDTO.getFormat() != null && ofDTO.getFormat().equals("datetime")) {
				final JsonNode component = mapper.createObjectNode();
				((ObjectNode) component).put("disabled", disabled);
				((ObjectNode) component).put("label", ofDTO.getPath());
				((ObjectNode) component).put("format", "yyyy-MM-dd hh:mm:ss");
				((ObjectNode) component).putObject("datePicker");
				((ObjectNode) component.get("datePicker")).put("disableWeekends", false);
				((ObjectNode) component.get("datePicker")).put("disableWeekdays", false);
				((ObjectNode) component).putObject("timePicker");
				((ObjectNode) component.get("timePicker")).put("showMeridian", false);
				((ObjectNode) component).put("tableView", true);
				((ObjectNode) component).put("enableTime", true);
				((ObjectNode) component).put("calculateValue",
						"if(value!=null && value.trim().length>''){\n  value = moment(value).format(\"YYYY-MM-DD HH:mm:ss\")\n}");
				((ObjectNode) component).put("enableMinDateInput", false);
				((ObjectNode) component).put("enableMaxDateInput", false);
				((ObjectNode) component).put("key", ofDTO.getPath());
				((ObjectNode) component).put("type", "datetime");
				((ObjectNode) component).put("input", true);
				((ObjectNode) component).putObject("widget");
				((ObjectNode) component.get("widget")).put("type", "calendar");
				((ObjectNode) component.get("widget")).put("displayInTimezone", "viewer");
				((ObjectNode) component.get("widget")).put("locale", "en");
				((ObjectNode) component.get("widget")).put("useLocaleSettings", false);
				((ObjectNode) component.get("widget")).put("allowInput", true);
				((ObjectNode) component.get("widget")).put("mode", "single");
				((ObjectNode) component.get("widget")).put("enableTime", true);
				((ObjectNode) component.get("widget")).put("noCalendar", false);
				((ObjectNode) component.get("widget")).put("format", "yyyy-MM-dd hh:mm:ss");
				((ObjectNode) component.get("widget")).put("hourIncrement", 1);
				((ObjectNode) component.get("widget")).put("minuteIncrement", 1);
				((ObjectNode) component.get("widget")).put("time_24hr", true);
				((ObjectNode) component.get("widget")).putNull("minDate");
				((ObjectNode) component.get("widget")).put("disableWeekends", false);
				((ObjectNode) component.get("widget")).put("disableWeekdays", false);
				((ObjectNode) component.get("widget")).putNull("maxDate");

				if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
					((ObjectNode) component).put("tooltip", ofDTO.getDescription());
				}
				components.add(component);

			} else {
				final JsonNode component = mapper.createObjectNode();
				((ObjectNode) component).put("disabled", disabled);
				((ObjectNode) component).put("label", ofDTO.getPath());
				((ObjectNode) component).put("tableView", true);
				((ObjectNode) component).put("key", ofDTO.getPath());
				((ObjectNode) component).put("type", "textfield");
				((ObjectNode) component).put("input", true);
				if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
					((ObjectNode) component).put("tooltip", ofDTO.getDescription());
				}
				components.add(component);
			}
		} else if (ofDTO.getType().equals("number")) {
			final JsonNode component = mapper.createObjectNode();
			((ObjectNode) component).put("disabled", disabled);
			((ObjectNode) component).put("label", ofDTO.getPath());
			((ObjectNode) component).put("mask", false);
			((ObjectNode) component).put("tableView", true);
			((ObjectNode) component).put("delimiter", false);
			((ObjectNode) component).put("requireDecimal", false);
			((ObjectNode) component).put("inputFormat", "plain");
			((ObjectNode) component).put("truncateMultipleSpaces", false);
			((ObjectNode) component).put("key", ofDTO.getPath());
			((ObjectNode) component).put("type", "number");
			((ObjectNode) component).put("input", true);
			if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
				((ObjectNode) component).put("tooltip", ofDTO.getDescription());
			}
			components.add(component);
		} else if (ofDTO.getType().equals("integer")) {
			final JsonNode component = mapper.createObjectNode();
			((ObjectNode) component).put("disabled", disabled);
			((ObjectNode) component).put("label", ofDTO.getPath());
			((ObjectNode) component).put("mask", false);
			((ObjectNode) component).put("tableView", true);
			((ObjectNode) component).put("delimiter", false);
			((ObjectNode) component).put("requireDecimal", false);
			((ObjectNode) component).put("inputFormat", "plain");
			((ObjectNode) component).put("truncateMultipleSpaces", false);
			((ObjectNode) component).put("key", ofDTO.getPath());
			((ObjectNode) component).put("decimalLimit", 0);
			((ObjectNode) component).put("type", "number");
			((ObjectNode) component).put("input", true);
			if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
				((ObjectNode) component).put("tooltip", ofDTO.getDescription());
			}
			components.add(component);
		} else if (ofDTO.getType().equals("boolean")) {
			final JsonNode component = mapper.createObjectNode();
			((ObjectNode) component).put("disabled", disabled);
			((ObjectNode) component).put("label", ofDTO.getPath());
			((ObjectNode) component).put("tableView", true);
			((ObjectNode) component).put("key", ofDTO.getPath());
			((ObjectNode) component).put("type", "checkbox");
			((ObjectNode) component).put("input", true);
			((ObjectNode) component).put("defaultValue", false);
			if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
				((ObjectNode) component).put("tooltip", ofDTO.getDescription());
			}
			components.add(component);
		} else if (ofDTO.getType().equals("date")) {
			final JsonNode component = mapper.createObjectNode();
			((ObjectNode) component).put("disabled", disabled);
			((ObjectNode) component).put("label", ofDTO.getPath());
			((ObjectNode) component).put("format", "Y-m-d");
			((ObjectNode) component).putObject("datePicker");
			((ObjectNode) component.get("datePicker")).put("disableWeekends", false);
			((ObjectNode) component.get("datePicker")).put("disableWeekdays", false);
			((ObjectNode) component).put("tableView", true);
			((ObjectNode) component).put("enableTime", false);
			((ObjectNode) component).put("calculateValue",
					"if(value!=null && value.trim().length>0){value = moment(value).format('YYYY-MM-DD')}");
			((ObjectNode) component).put("enableMinDateInput", false);
			((ObjectNode) component).put("enableMaxDateInput", false);
			((ObjectNode) component).put("key", ofDTO.getPath());
			((ObjectNode) component).put("type", "datetime");
			((ObjectNode) component).put("input", true);
			((ObjectNode) component).putObject("widget");
			((ObjectNode) component.get("widget")).put("type", "calendar");
			((ObjectNode) component.get("widget")).put("displayInTimezone", "viewer");
			((ObjectNode) component.get("widget")).put("locale", "en");
			((ObjectNode) component.get("widget")).put("useLocaleSettings", false);
			((ObjectNode) component.get("widget")).put("allowInput", true);
			((ObjectNode) component.get("widget")).put("mode", "single");
			((ObjectNode) component.get("widget")).put("enableTime", false);
			((ObjectNode) component.get("widget")).put("noCalendar", false);
			((ObjectNode) component.get("widget")).put("format", "yyyy-MM-dd");
			((ObjectNode) component.get("widget")).put("hourIncrement", 1);
			((ObjectNode) component.get("widget")).put("minuteIncrement", 1);
			((ObjectNode) component.get("widget")).put("time_24hr", false);
			((ObjectNode) component.get("widget")).putNull("minDate");
			((ObjectNode) component.get("widget")).put("disableWeekends", false);
			((ObjectNode) component.get("widget")).put("disableWeekdays", false);
			((ObjectNode) component.get("widget")).putNull("maxDate");

			if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
				((ObjectNode) component).put("tooltip", ofDTO.getDescription());
			}
			components.add(component);
		} else if (ofDTO.getType().equals("date-time")) {
			final JsonNode component = mapper.createObjectNode();
			((ObjectNode) component).put("disabled", disabled);
			((ObjectNode) component).put("label", ofDTO.getPath());
			((ObjectNode) component).put("format", "yyyy-MM-ddThh:mm:ss");
			((ObjectNode) component).putObject("datePicker");
			((ObjectNode) component.get("datePicker")).put("disableWeekends", false);
			((ObjectNode) component.get("datePicker")).put("disableWeekdays", false);
			((ObjectNode) component).putObject("timePicker");
			((ObjectNode) component.get("timePicker")).put("showMeridian", false);
			((ObjectNode) component).put("tableView", true);
			((ObjectNode) component).put("enableTime", true);
			((ObjectNode) component).put("calculateValue",
					"if(value!=null && value.trim().length>0){ value = moment(value).format('YYYY-MM-DDTHH:mm:ss\\Z')}");
			((ObjectNode) component).put("enableMinDateInput", false);
			((ObjectNode) component).put("enableMaxDateInput", false);
			((ObjectNode) component).put("key", ofDTO.getPath());
			((ObjectNode) component).put("type", "datetime");
			((ObjectNode) component).put("input", true);
			((ObjectNode) component).putObject("widget");
			((ObjectNode) component.get("widget")).put("type", "calendar");
			((ObjectNode) component.get("widget")).put("displayInTimezone", "viewer");
			((ObjectNode) component.get("widget")).put("locale", "en");
			((ObjectNode) component.get("widget")).put("useLocaleSettings", false);
			((ObjectNode) component.get("widget")).put("allowInput", true);
			((ObjectNode) component.get("widget")).put("mode", "single");
			((ObjectNode) component.get("widget")).put("enableTime", true);
			((ObjectNode) component.get("widget")).put("noCalendar", false);
			((ObjectNode) component.get("widget")).put("format", "yyyy-MM-dd hh:mm:ss\\Z");
			((ObjectNode) component.get("widget")).put("hourIncrement", 1);
			((ObjectNode) component.get("widget")).put("minuteIncrement", 1);
			((ObjectNode) component.get("widget")).put("time_24hr", true);
			((ObjectNode) component.get("widget")).putNull("minDate");
			((ObjectNode) component.get("widget")).put("disableWeekends", false);
			((ObjectNode) component.get("widget")).put("disableWeekdays", false);
			((ObjectNode) component.get("widget")).putNull("maxDate");

			if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
				((ObjectNode) component).put("tooltip", ofDTO.getDescription());
			}
			components.add(component);

		} else if (ofDTO.getType().equals("email")) {
			final JsonNode component = mapper.createObjectNode();
			((ObjectNode) component).put("disabled", disabled);
			((ObjectNode) component).put("label", ofDTO.getPath());
			((ObjectNode) component).put("tableView", true);
			((ObjectNode) component).put("key", ofDTO.getPath());
			((ObjectNode) component).put("type", "email");
			((ObjectNode) component).put("input", true);
			if (ofDTO.getDescription() != null && ofDTO.getDescription().length() > 0) {
				((ObjectNode) component).put("tooltip", ofDTO.getDescription());
			}
			components.add(component);

		}

	}

	public static void createSubmitButton(ObjectMapper mapper, ArrayNode components) {
		final JsonNode component = mapper.createObjectNode();
		((ObjectNode) component).put("label", "Submit");
		((ObjectNode) component).put("showValidations", false);
		((ObjectNode) component).put("tableView", true);
		((ObjectNode) component).put("key", "submit");
		((ObjectNode) component).put("type", "button");
		((ObjectNode) component).put("input", false);
		((ObjectNode) component).put("persistent", "client-only");
		((ObjectNode) component).put("saveOnEnter", false);
		((ObjectNode) component).put("filtersubmission", false);
		components.add(component);
	}

	public static void createHeaderPlusButton(ObjectMapper mapper, ArrayNode components, boolean isCrud,
			String formCodeEdit) throws JsonParseException, IOException {
		String formCode = "";
		if (isCrud) {
			formCode = "\"formCode\": \"" + formCodeEdit + "\",";
		}

		String jsonString = "{\n" + "  \"label\": \"Table\",\n" + "  \"cellAlignment\": \"right\",\n"
				+ "  \"float\": \"float-end\",\n" + "  \"condensed\": true,\n" + "  \"fitcontent\": true,\n"
				+ "  \"key\": \"table\",\n" + "  \"type\": \"table\",\n" + "  \"numRows\": 1,\n" + "  \"numCols\": 1,\n"
				+ "  \"input\": false,\n" + "  \"tableView\": false,\n" + "  \"rows\": [\n" + "    [\n" + "      {\n"
				+ "        \"components\": [\n" + "          {\n" + "            \"label\": \"\",\n"
				+ "            \"action\": \"redirect\",\n" + "            \"showValidations\": false,\n"
				+ "            \"leftIcon\": \"op-icon-plus\",\n" + "            \"tableView\": false,\n"
				+ "            \"key\": \"button\",\n" + "            \"type\": \"button\",\n"

				+ formCode + "            \"saveOnEnter\": false,\n" + "            \"filtersubmission\": false,\n"
				+ "            \"input\": \"false\"\n" + " , \"persistent\":\"client-only\"  }\n" + "        ]\n"
				+ "      }\n" + "    ]\n" + "  ]\n" + "}";

		JsonFactory factory = mapper.getFactory();
		JsonParser parser = factory.createParser(jsonString);
		JsonNode component = mapper.readTree(parser);
		components.add(component);
	}

	public static void createTableFromEntity(ObjectMapper mapper, Collection<OntologyFieldDTO> fields,
			String entityIdentification, String uniqueColumn, ArrayNode components)
			throws JsonParseException, IOException {

		String attrs = "";
		for (final OntologyFieldDTO ofDTO : fields) {
			attrs += "{\"attr\":\"" + ofDTO.getPath() + "\",\"value\":\"" + ofDTO.getPath() + "\"},";
		}
		attrs = StringUtils.chop(attrs);
		String jsonString = "{\n" + "  \"label\": \"TablePag\",\n" + "  \"typedatasource\": \"entity\",\n"
				+ "  \"loadFields\": true,\n" + "  \"attrs\": [" + attrs + "],\n" + "  \"options\": [\n" + "    {\n"
				+ "      \"icon\": \"pencil\",\n" + "      \"iconcolor\": \"\",\n" + "      \"path\": \"\",\n"
				+ "      \"formCodeButton\": \"\",\n" + "      \"idPathButton\": \"" + uniqueColumn + "\",\n"
				+ "      \"isdelete\": false,\n" + "      \"isclone\": false,\n" + "      \"onclick\": \"\",\n"
				+ "      \"disablebutton\": {\n" + "        \"option\": \"\",\n" + "        \"show\": \"\",\n"
				+ "        \"when\": \"\",\n" + "        \"eq\": \"\"\n" + "      }\n" + "    },\n" + "    {\n"
				+ "      \"icon\": \"delete\",\n" + "      \"iconcolor\": \"red\",\n" + "      \"path\": \"\",\n"
				+ "      \"formCodeButton\": \"\",\n" + "      \"idPathButton\": \"" + uniqueColumn + "\",\n"
				+ "      \"isdelete\": true,\n" + "      \"onclick\": \"\",\n" + "      \"disablebutton\": {\n"
				+ "        \"option\": \"\",\n" + "        \"show\": \"\",\n" + "        \"when\": \"\",\n"
				+ "        \"eq\": \"\"\n" + "      },\n" + "      \"deleteMessage\": \"\"\n" + "    }\n" + "  ],\n"
				+ "  \"refreshOnChange\": false,\n" + "  \"hideSearch\": false,\n" + "  \"key\": \"tablePag\",\n"
				+ "  \"type\": \"tablepag\",\n" + "  \"input\": false,\n" + "  \"tableView\": false,\n"
				+ "  \"content\": \"\\n    <div  class=\\\"input-group mb-3\\\" style=\\\"margin-left: 4px;\\\">\\n    <!-- <div  style=\\\"background-color: white; padding-left: 8px; margin-top: 8px; margin-left: 0px; position: absolute; z-index: 10;\\\">\\n       <i class=\\\"op-icon-search  bg-white\\\"></i>\\n    </div> -->\\n      <input oninput=\\\"window.listThat.renderData( window.listThat,window.showformbase,true)\\\" id=\\\"inputsearcheh1g2fh\\\" type=\\\"search\\\" class=\\\"form-control input-sm input-inline\\\" aria-controls=\\\"formsTable\\\" placeholder=\\\"Search\\\" style=\\\"height: 24px;max-width:260px;\\\">\\n    </div>\\n    <div id=\\\"listpageh1g2fh\\\"></div>\",\n"
				+ "  \"dsEntity\": \"" + entityIdentification + "\"\n" + "}";

		JsonNode component = mapper.readTree(jsonString);
		components.add(component);
	}

	public static void createTablePaginateOnServerFromEntity(ObjectMapper mapper, Collection<OntologyFieldDTO> fields,
			String entityIdentification, String uniqueColumn, ArrayNode components, boolean isCrud, String formCodeEdit,
			String formCodeShow) throws JsonParseException, IOException {

		String formCode = "";
		if (isCrud) {
			formCode = "\"formCodeButton\": \"" + formCodeEdit + "\",";
		}

		String attrs = "";
		for (final OntologyFieldDTO ofDTO : fields) {
			attrs += "{\"attr\":\"" + ofDTO.getPath() + "\",\"value\":\"" + ofDTO.getPath() + "\"},";
		}
		attrs = StringUtils.chop(attrs);

		String jsonString = "{\n" + "  \"label\": \"Table Paginated From Server\",\n"
				+ "  \"typedatasource\": \"entity\",\n" + "  \"loadFields\": true,\n" + "  \"attrs\": [" + attrs
				+ "],\n" + "  \"options\": [\n" + " {\n" + "      \"icon\": \"eye\",\n" + "      \"iconcolor\": \"\",\n"
				+ "      \"path\": \"\",\n" + "      \"formCodeButton\": \"" + formCodeShow + "\",\n"
				+ "      \"idPathButton\": \"_id.$oid\",\n" + "      \"isdelete\": false,\n"
				+ "      \"isclone\": false,\n" + "      \"onclick\": \"\",\n" + "      \"disablebutton\": {\n"
				+ "        \"option\": \"\",\n" + "        \"show\": \"\",\n" + "        \"when\": \"\",\n"
				+ "        \"eq\": \"\"\n" + "      }\n" + "    },"

				+ "    {\n" + "      \"icon\": \"pencil\",\n" + "      \"iconcolor\": \"\",\n"
				+ "      \"path\": \"\",\n" + "      \"formCodeButton\": \"" + "\",\n" + formCode
				+ "      \"idPathButton\": \"" + uniqueColumn + "\",\n" + "      \"isdelete\": false,\n"
				+ "      \"isclone\": false,\n" + "      \"onclick\": \"\",\n" + "      \"disablebutton\": {\n"
				+ "        \"option\": \"\",\n" + "        \"show\": \"\",\n" + "        \"when\": \"\",\n"
				+ "        \"eq\": \"\"\n" + "      }\n" + "    },\n" + "    {\n" + "      \"icon\": \"delete\",\n"
				+ "      \"iconcolor\": \"red\",\n" + "      \"path\": \"\",\n" + "      \"formCodeButton\": \"\",\n"
				+ "      \"idPathButton\": \"" + uniqueColumn + "\",\n" + "      \"isdelete\": true,\n"
				+ "      \"onclick\": \"\",\n" + "      \"disablebutton\": {\n" + "        \"option\": \"\",\n"
				+ "        \"show\": \"\",\n" + "        \"when\": \"\",\n" + "        \"eq\": \"\"\n" + "      },\n"
				+ "      \"deleteMessage\": \"\"\n" + "    }\n" + "  ],\n" + "  \"elementsPerPage\": 10,\n"
				+ "  \"refreshOnChange\": false,\n" + "  \"hideSearch\": false,\n" + "  \"key\": \"tablePagServer\",\n"
				+ "  \"type\": \"tablepagserver\",\n" + "  \"dsEntity\": \"" + entityIdentification + "\",\n"
				+ "  \"input\": false,\n" + "  \"tableView\": false,\n"
				+ "  \"content\": \"\\n    <div  class=\\\"input-group mb-3\\\" style=\\\"margin-left: 4px;\\\">\\n    <!-- <div  style=\\\"background-color: white; padding-left: 8px; margin-top: 8px; margin-left: 0px; position: absolute; z-index: 10;\\\">\\n       <i class=\\\"op-icon-search  bg-white\\\"></i>\\n    </div> -->\\n      <input oninput=\\\"window.listThat.renderData( window.listThat,window.showformbase,true)\\\" id=\\\"inputsearchef9xnd\\\" type=\\\"search\\\" class=\\\"form-control input-sm input-inline\\\" aria-controls=\\\"formsTable\\\" placeholder=\\\"Search\\\" style=\\\"height: 24px;max-width:260px;\\\">\\n    </div>\\n    <div id=\\\"listpagef9xnd\\\"></div>\"\n"
				+ "}";

		JsonNode component = mapper.readTree(jsonString);
		components.add(component);
	}

	public static void createHeaderCreateCancelResetButtons(ObjectMapper mapper, ArrayNode components, boolean isCrud,
			String formCodeList) throws JsonParseException, IOException {

		String formCode = "";
		if (isCrud) {
			formCode = "\"formCode\": \"" + formCodeList + "\",";
		}

		String jsonString = "{\n" + "  \"label\": \"Table\",\n" + "  \"cellAlignment\": \"left\",\n"
				+ "  \"float\": \"float-end\",\n" + "  \"condensed\": true,\n" + "  \"fitcontent\": true,\n"
				+ "  \"key\": \"table\",\n" + "  \"type\": \"table\",\n" + "  \"numRows\": 1,\n"
				+ "  \"input\": false,\n" + "  \"tableView\": false,\n" + "  \"rows\": [\n" + "    [\n" + "      {\n"
				+ "        \"components\": [\n" + "          {\n" + "            \"label\": \"Cancel\",\n"
				+ "            \"action\": \"redirect\",\n" + formCode + "            \"showValidations\": false,\n"
				+ "            \"theme\": \"secondary\",\n" + "            \"tableView\": false,\n"
				+ "            \"key\": \"cancel\",\n" + "            \"type\": \"button\",\n"
				+ "            \"input\": false\n" + " ,\"persistent\":\"client-only\"         }\n" + "        ]\n"
				+ "      },\n" + "      {\n" + "        \"components\": [\n" + "          {\n"
				+ "            \"label\": \"Reset\",\n" + "            \"action\": \"reset\",\n"
				+ "            \"showValidations\": false,\n" + "            \"theme\": \"secondary\",\n"
				+ "            \"tableView\": false,\n" + "            \"key\": \"reset\",\n"
				+ "            \"type\": \"button\",\n" + "            \"input\": false\n"
				+ ",\"persistent\":\"client-only\"          }\n" + "        ]\n" + "      },\n" + "      {\n"
				+ "        \"components\": [\n" + "          {\n" + "            \"label\": \"Create\",\n"
				+ "            \"showValidations\": false,\n" + "            \"tableView\": false,\n"
				+ "            \"key\": \"create\",\n" + "            \"type\": \"button\",\n" + formCode
				+ "            \"input\": false,\n"
				+ " \"persistent\":\"client-only\",           \"saveOnEnter\": false,\n"
				+ "            \"filtersubmission\": false\n" + "          }\n" + "        ]\n" + "      }\n"
				+ "    ]\n" + "  ]\n" + "}";

		JsonNode component = mapper.readTree(jsonString);
		components.add(component);
	}

	public static void createHeaderCancelButtons(ObjectMapper mapper, ArrayNode components, boolean isCrud,
			String formCodeList) throws JsonParseException, IOException {
		String formCode = "";
		if (isCrud) {
			formCode = "\"formCode\": \"" + formCodeList + "\",";
		}

		String jsonString = "{\n" + "  \"label\": \"Table\",\n" + "  \"cellAlignment\": \"left\",\n"
				+ "  \"float\": \"float-end\",\n" + "  \"condensed\": true,\n" + "  \"fitcontent\": true,\n"
				+ "  \"key\": \"table\",\n" + "  \"type\": \"table\",\n" + "  \"numRows\": 1, \"numCols\": 1,\n"
				+ "  \"input\": false,\n" + "  \"tableView\": false,\n" + "  \"rows\": [\n" + "    [\n" + "      {\n"
				+ "        \"components\": [\n" + "          {\n" + "            \"label\": \"Cancel\",\n" + formCode
				+ "            \"action\": \"redirect\",\n" + "            \"showValidations\": false,\n"
				+ "            \"theme\": \"secondary\",\n" + "            \"tableView\": false,\n"
				+ "            \"key\": \"cancel\",\n" + "            \"type\": \"button\",\n"
				+ "            \"input\": false\n" + "   ,\"persistent\":\"client-only\"       }\n" + "        ]\n"
				+ "      }" + "    ]\n" + "  ]\n" + "}";

		JsonNode component = mapper.readTree(jsonString);
		components.add(component);
	}

	public static void createPanelColumnsEntityParameters(ObjectMapper mapper, Collection<OntologyFieldDTO> fields,
			String entityIdentification, String uniqueColumn, ArrayNode components, boolean disabled)
			throws JsonParseException, IOException {

		Collection<OntologyFieldDTO> fields1 = new ArrayList<OntologyFieldDTO>();
		Collection<OntologyFieldDTO> fields2 = new ArrayList<OntologyFieldDTO>();

		final ArrayNode components1 = mapper.createArrayNode();
		final ArrayNode components2 = mapper.createArrayNode();

		splitCollectionIntoTwo(fields, fields1, fields2, 6);

		for (final OntologyFieldDTO ofDTO : fields1) {
			createComponent(mapper, ofDTO, components1, disabled);
		}
		for (final OntologyFieldDTO ofDTO : fields2) {
			createComponent(mapper, ofDTO, components2, disabled);
		}

		String attrs = "";
		for (final OntologyFieldDTO ofDTO : fields) {
			attrs += "{\"attr\":\"" + ofDTO.getPath() + "\",\"value\":\"" + ofDTO.getPath() + "\"},";
		}
		attrs = StringUtils.chop(attrs);

		String jsonString = "{\n" + "  \"collapsible\": false,\n" + "  \"windowheightcheck\": false,\n"
				+ "  \"hideLabel\": true,\n" + "  \"key\": \"panel\",\n" + "  \"type\": \"panel\",\n"
				+ "  \"label\": \"Panel\",\n" + "  \"input\": false,\n" + "  \"tableView\": false,\n"
				+ "  \"components\": [\n" + "    {\n" + "      \"label\": \"Columns\",\n" + "      \"columns\": [\n"
				+ "        {\n" + "          \"components\": " + components1.toString()

				+ "          ,\n" + "          \"width\": 6,\n" + "          \"offset\": 0,\n"
				+ "          \"push\": 0,\n" + "          \"pull\": 0,\n" + "          \"size\": \"md\",\n"
				+ "          \"currentWidth\": 6\n" + "        },\n" + "        {\n" + "          \"components\": "
				+ components2.toString() + "          ,\n" + "          \"width\": 6,\n" + "          \"offset\": 0,\n"
				+ "          \"push\": 0,\n" + "          \"pull\": 0,\n" + "          \"size\": \"md\",\n"
				+ "          \"currentWidth\": 6\n" + "        }\n" + "      ],\n" + "      \"key\": \"columns\",\n"
				+ "      \"type\": \"columns\",\n" + "      \"input\": false,\n" + "      \"tableView\": false\n"
				+ "    }\n" + "  ]\n" + "}";

		JsonNode component = mapper.readTree(jsonString);
		components.add(component);
	}

	private static void splitCollectionIntoTwo(Collection<OntologyFieldDTO> fields, Collection<OntologyFieldDTO> col1,
			Collection<OntologyFieldDTO> col2, int minElements) {

		if (fields != null && fields.size() < minElements) {
			col1.addAll(fields);
		} else {
			AtomicInteger count = new AtomicInteger();
			int midpoint = Math.round(fields.size() / 2) + Math.round(fields.size() % 2);

			fields.forEach(next -> {
				int index = count.getAndIncrement();
				if (index < midpoint) {
					col1.add(next);
				} else {
					col2.add(next);
				}
			});
		}
	}

}
