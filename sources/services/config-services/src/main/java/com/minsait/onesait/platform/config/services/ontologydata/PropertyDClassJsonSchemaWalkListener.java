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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.commons.audit.producer.EventProducer;
import com.minsait.onesait.platform.config.model.Configuration;
import com.minsait.onesait.platform.config.model.Configuration.Type;
import com.minsait.onesait.platform.config.repository.ConfigurationRepository;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.router.service.app.model.OperationModel;
import com.networknt.schema.JsonNodePath;
import com.networknt.schema.ValidationMessage;
import com.networknt.schema.utils.JsonNodes;
import com.networknt.schema.walk.WalkEvent;
import com.networknt.schema.walk.WalkFlow;

import groovy.lang.Binding;
import groovy.lang.GroovyShell;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PropertyDClassJsonSchemaWalkListener implements DClassJsonSchemaWalkListener {

	private final OperationModel operationModel;
	private final ConfigurationRepository configurationRepository;
	private final ConfigurationService configurationService;
	private final ScriptEngine scriptEngine = new ScriptEngineManager().getEngineByName("nashorn");
	private final EventProducer eventProducer;

	public PropertyDClassJsonSchemaWalkListener(OperationModel operationModel, ConfigurationRepository configurationRepository, 
			ConfigurationService configurationService, EventProducer eventProducer) {
		this.operationModel = operationModel;
		this.configurationRepository = configurationRepository;
		this.configurationService = configurationService;
		this.eventProducer = eventProducer;
	}
	
	@Override
	public WalkFlow onWalkStart(WalkEvent walkEvent) {
		processPropertyDClass(walkEvent, operationModel);
		return WalkFlow.CONTINUE;
	}
	
	@Override
	public void onWalkEnd(WalkEvent walkEvent, Set<ValidationMessage> validationMessages) {
	}
		
	private void processPropertyDClass(WalkEvent walkEvent, OperationModel operationModel) {
		JsonNode schemaNode = walkEvent.getSchema().getSchemaNode();
		JsonNode dclassNames = schemaNode.get(OnesaitPlatformJsonSchemaKeywords.PROPERTY_D_CLASS_PROPERTY);
		JsonNodePath instanceLocation = walkEvent.getInstanceLocation();
		String name = instanceLocation.getName(instanceLocation.getNameCount()-1); 
		for (final JsonNode dclassName : dclassNames) {
			final String[] dclassParts = dclassName.textValue().split("\\.");
			final Configuration config = configurationRepository
					.findByTypeAndIdentificationIgnoreCase(Type.DATACLASS, dclassParts[0]);

			final String propToChange = name;
			if (config != null) {
				final Map<String, Object> dclassyml = (Map<String, Object>) configurationService
						.fromYaml(config.getYmlConfig()).get("dataclass");

				final ArrayList<Map<String, Object>> rules = (ArrayList<Map<String, Object>>) dclassyml
						.get("dataclassrules");
				for (final Map<String, Object> rule : rules) {
					if (rule.get("rulename").toString().equalsIgnoreCase(dclassParts[1])
							&& rule.get("ruletype").toString().equalsIgnoreCase("property")) {
						final ArrayList<Map<String, Object>> changes = (ArrayList<Map<String, Object>>) rule
								.get("changes");
						JsonNode parentNode = JsonNodes.get(walkEvent.getRootNode(), instanceLocation.getParent());
						if (changes != null) {
							changes.sort(Comparator.comparing(m -> (Integer) m.get("order")));
							executeScripts(changes, propToChange, parentNode, operationModel);
						}

						final ArrayList<Map<String, Object>> validations = (ArrayList<Map<String, Object>>) rule
								.get("validations");
						if (validations != null) {
							validations.sort(Comparator.comparing(m -> (Integer) m.get("order")));
							executeScripts(validations, propToChange, parentNode, operationModel);
						}
					}
					// ELSE NO SE ENCUENTRA LA REGLA ESPECÍFICA DEL DATACLASS
				}
			}
		}
	}
	
	private void executeScripts(ArrayList<Map<String, Object>> changes, String propToChange, JsonNode parent,
			OperationModel operationModel) {
		for (final Map<String, Object> change : changes) {

			JsonNode toReplace = parent.get(propToChange);

			if (!toReplace.toString().equals("null")) {
				String toReplaceStr;
				if (toReplace.toString().startsWith("\"")) {
					toReplaceStr = toReplace.toString().substring(1, toReplace.toString().length() - 1);
				} else {
					toReplaceStr = toReplace + "";
				}

				Object result = null;
				final Object scriptT = change.get("script");
				if (scriptT != null) {
					final String[] scriptArray = scriptT.toString().split("\n", 2);
					final String scriptType = scriptArray[0];
					final String script = scriptArray[1];
					final String scriptRegular = isRegularFunction(script, toReplaceStr);
					if (scriptRegular.equals("0")) {
						if ("groovy".equals(scriptType)) {
							final Binding binding = new Binding();
							binding.setVariable("value", toReplaceStr);
							final GroovyShell shell = new GroovyShell(binding);
							result = shell.evaluate(script);
						} else if ("javascript".equals(scriptType)) {
							try {
								final String scriptPostprocessFunction = "function preprocess(value){ " + script + " }";
								final ByteArrayInputStream scriptInputStream = new ByteArrayInputStream(
										scriptPostprocessFunction.getBytes(StandardCharsets.UTF_8));
								scriptEngine.eval(new InputStreamReader(scriptInputStream));
								final Invocable inv = (Invocable) scriptEngine;
								result = inv.invokeFunction("preprocess", toReplaceStr);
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

					if (result instanceof Boolean) {
						if (!(Boolean) result) {
							dataClassError(change, toReplaceStr, operationModel, eventProducer, log);
						}
					} else if (result != null) {						
						((ObjectNode) parent).put(propToChange, result.toString());
					}
				}
			}
		}
	}

}
