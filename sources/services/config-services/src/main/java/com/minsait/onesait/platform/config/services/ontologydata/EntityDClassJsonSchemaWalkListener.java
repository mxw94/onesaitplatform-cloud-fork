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
package com.minsait.onesait.platform.config.services.ontologydata;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;

import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

import org.json.JSONObject;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.commons.audit.producer.EventProducer;
import com.minsait.onesait.platform.config.model.Configuration;
import com.minsait.onesait.platform.config.model.Configuration.Type;
import com.minsait.onesait.platform.config.repository.ConfigurationRepository;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.router.service.app.model.OperationModel;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.walk.WalkEvent;
import com.networknt.schema.walk.WalkFlow;

import groovy.lang.Binding;
import groovy.lang.GroovyShell;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EntityDClassJsonSchemaWalkListener implements DClassJsonSchemaWalkListener {

	private final OperationModel operationModel;
	private final ConfigurationRepository configurationRepository;
	private final ConfigurationService configurationService;
	private final ScriptEngine scriptEngine = new ScriptEngineManager().getEngineByName("nashorn");
	private EventProducer eventProducer;
	private final ObjectMapper mapper = new ObjectMapper();

	public EntityDClassJsonSchemaWalkListener(OperationModel operationModel, ConfigurationRepository configurationRepository, 
			ConfigurationService configurationService, EventProducer eventProducer) {
		this.operationModel = operationModel; //original operationModel for auditory.
		this.configurationRepository = configurationRepository;
		this.configurationService = configurationService;
		this.eventProducer = eventProducer;
	}

	@Override
	public WalkFlow onWalkStart(WalkEvent walkEvent) {
		processEntityDClass(walkEvent);
		return WalkFlow.CONTINUE;
	}

	@Override
	public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> validationMessages) {
	}
	
	private void processEntityDClass(WalkEvent walkEvent) {
		JsonNode schemaNode = walkEvent.getSchema().getSchemaNode();
		JsonNode entitydclassname = schemaNode.get(OnesaitPlatformJsonSchemaKeywords.ENTITY_D_CLASS_PROPERTY);
		for (final JsonNode edclassName : entitydclassname) {
			final String[] dclassParts = edclassName.textValue().split("\\.");
			final Configuration config = configurationRepository
					.findByTypeAndIdentificationIgnoreCase(Type.DATACLASS, dclassParts[0]);
			final Map<String, Object> dclassyml = (Map<String, Object>) configurationService
					.fromYaml(config.getYmlConfig()).get("dataclass");

			final ArrayList<Map<String, Object>> rules = (ArrayList<Map<String, Object>>) dclassyml
					.get("dataclassrules");
			for (final Map<String, Object> rule : rules) {
				if (rule.get("rulename").toString().equalsIgnoreCase(dclassParts[1])
						&& rule.get("ruletype").toString().equalsIgnoreCase("entity")) {
					final ArrayList<Map<String, Object>> changes = (ArrayList<Map<String, Object>>) rule
							.get("changes");
					if (changes != null) {
						changes.sort(Comparator.comparing(m -> (Integer) m.get("order")));		
						entityDClassCondition(changes, walkEvent.getRootNode());
					}

					final ArrayList<Map<String, Object>> validations = (ArrayList<Map<String, Object>>) rule
							.get("validations");
					if (validations != null) {
						validations.sort(Comparator.comparing(m -> (Integer) m.get("order")));
						entityDClassCondition(validations, walkEvent.getRootNode());
					}
				}
			}
		}
	}
	
	private void entityDClassCondition(ArrayList<Map<String, Object>> changes, JsonNode inst) {
		for (final Map<String, Object> change : changes) {
			Object result = null;
			String rawJson = inst.toString();
			final JSONObject jsonObject = new JSONObject(rawJson);
			final Object scriptT = change.get("script");
			if (scriptT != null) {
				final String[] scriptArray = scriptT.toString().split("\n", 2);
				final String scriptType = scriptArray[0];
				final String script = scriptArray[1];
				final String scriptRegular = isRegularFunction(script, rawJson);
				if (scriptRegular.equals("0")) {
					if ("groovy".equals(scriptType)) {
						final Binding binding = new Binding();
						binding.setVariable("rawdata", jsonObject);
						final GroovyShell shell = new GroovyShell(binding);
						result = shell.evaluate(script);
					} else if ("javascript".equals(scriptType)) {
						try {
							final String scriptPostprocessFunction = "function preprocess(rawdata){ " + script + " }";
							final ByteArrayInputStream scriptInputStream = new ByteArrayInputStream(
									scriptPostprocessFunction.getBytes(StandardCharsets.UTF_8));
							scriptEngine.eval(new InputStreamReader(scriptInputStream));
							final Invocable inv = (Invocable) scriptEngine;
							result = inv.invokeFunction("preprocess", jsonObject);
						} catch (final NoSuchMethodException e) {
							log.error("Cannot eval preprocessing", e);
							auditWarning(e.getMessage(), operationModel, eventProducer);
						} catch (final ScriptException ex) {
							log.error("Cannot eval preprocessing", ex);
							auditWarning(ex.getMessage(), operationModel, eventProducer);
						}
					}
				} else {
					result = scriptRegular;
				}

			} else {
				// condition- effect- else
				final String condition = change.get("condition").toString().replace("rawdata", "json");
				final String effect = change.get("effect").toString().replace("rawdata", "json");
				String scriptPostprocessFunction = "function preprocess(rawdata){ var json = JSON.parse(rawdata); if("
						+ condition + "){" + effect + ";}";
				if (change.get("else") != null) {
					final String elseC = change.get("else").toString().replace("rawdata", "json");
					scriptPostprocessFunction = scriptPostprocessFunction + "else {" + elseC + ";}";
				}
				scriptPostprocessFunction = scriptPostprocessFunction + " return json;}";
				try {
					final ByteArrayInputStream scriptInputStream = new ByteArrayInputStream(
							scriptPostprocessFunction.getBytes(StandardCharsets.UTF_8));
					scriptEngine.eval(new InputStreamReader(scriptInputStream));
					final Invocable inv = (Invocable) scriptEngine;
					result = inv.invokeFunction("preprocess", jsonObject);
				} catch (final NoSuchMethodException e) {
					log.error("Cannot eval preprocessing", e);
					auditWarning(e.getMessage(), operationModel, eventProducer);
				} catch (final ScriptException ex) {
					log.error("Cannot eval preprocessing", ex);
					auditWarning(ex.getMessage(), operationModel, eventProducer);
				}
			}

			if (result instanceof Boolean) {
				if (!(Boolean) result) {
					dataClassError(change, jsonObject.toString(), operationModel, eventProducer, log);
				}

			} else {
				try {
					ObjectNode newInst = null;
					if (result instanceof Object) {
						newInst = (ObjectNode) mapper.readTree(mapper.writeValueAsString(result));
					} else {
						newInst = (ObjectNode) mapper.readTree(result.toString());
					}
					((ObjectNode) inst).removeAll().setAll(newInst);
				} catch (final JsonMappingException ex) {
					log.error("Cannot process result", ex);
					auditWarning(ex.getMessage(), operationModel, eventProducer);
				} catch (final JsonProcessingException ex) {
					log.error("Cannot process result", ex);
					auditWarning(ex.getMessage(), operationModel, eventProducer);
				}
			}
		}
	}
	
	
	
}
