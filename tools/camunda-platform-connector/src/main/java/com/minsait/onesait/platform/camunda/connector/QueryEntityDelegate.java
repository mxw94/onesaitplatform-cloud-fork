package com.minsait.onesait.platform.camunda.connector;

import static org.camunda.spin.Spin.JSON;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import com.fasterxml.jackson.databind.JsonNode;
import com.minsait.onesait.platform.client.RestClient;
import com.minsait.onesait.platform.client.TimeOutConfig;
import com.minsait.onesait.platform.comms.protocol.enums.SSAPQueryType;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class QueryEntityDelegate implements JavaDelegate {

	private static final String PLATFORM_URL = "http://iotbrokerservice:19000";
	private static final String PLATFORM_INSTANCES = "platformInstances";
	private static final String ERROR_MESSAGE = "errorMessage";
	private static final String ERROR_CODE = "errorCode";
	private RestClient restClient;

	@Override
	public void execute(DelegateExecution execution) throws Exception {

		String platformUrl = (String) execution.getVariable("platformUrl");
		if (platformUrl == null) {
			platformUrl = PLATFORM_URL;
		}
		final String digitalClient = (String) execution.getVariable("digitalClient");
		final String token = (String) execution.getVariable("token");
		final String entity = (String) execution.getVariable("entity");
		final String query = (String) execution.getVariable("query");

		final String querySyntax = (String) execution.getVariable("querySyntax");

		String queryType = (String) execution.getVariable("queryType");

		if (!query.equals(null) && (queryType.equals("false") || queryType.equals(null))) {
			queryType = "query";
		}


		if (digitalClient == null || token == null || entity == null || query == null || queryType == null) {
			log.error("All the parameters are required: digitalClient : {} - token: {} - entity: {} - query: {}",
					digitalClient, token, entity, query);
			execution.setVariable(ERROR_MESSAGE, "All the parameters are required");
			execution.setVariable(ERROR_CODE, "400");
			throw new BpmnError("400", "All the parameters are required");
		}

		restClient = new RestClient(platformUrl + "/iot-broker", TimeOutConfig.builder().connectTimeout(5)
				.readTimeouts(5).writeTimeout(5).timeunit(TimeUnit.SECONDS).build());
		if (!restClient.isConnected()) {
			final String sessionKey = restClient.connect(token, digitalClient, digitalClient, true);
			if (sessionKey == null) {
				log.error("sessionKey : {}", sessionKey);
				execution.setVariable(ERROR_MESSAGE, "Digital Client have not permissions on Entity");
				execution.setVariable(ERROR_CODE, "403");
				throw new BpmnError("403", "Digital Client have not permissions on Entity");
			}
		}
		try {

			if (querySyntax.equals("sql")) {
				if (queryType.equals("update")) {
					if (!query.toLowerCase().trim().startsWith("update")) {
						throw new BpmnError("400", "Incorrect query syntax");
					}

					JsonNode response = restClient.updateSQL(entity, query);
					if (response != null) {
						execution.setVariable(PLATFORM_INSTANCES, JSON(response));
					} else {
						execution.setVariable(PLATFORM_INSTANCES, JSON("[]"));
					}
				} else if (queryType.equals("delete")) {
					if (!query.toLowerCase().trim().startsWith("delete")) {
						throw new BpmnError("400", "Incorrect query syntax");
					}

					JsonNode response = restClient.deleteSQL(entity, query);
					if (response != null) {
						execution.setVariable(PLATFORM_INSTANCES, JSON(response));
					} else {
						execution.setVariable(PLATFORM_INSTANCES, JSON("[]"));
					}
				} else if (queryType.equals("query")) {
					if (!query.toLowerCase().trim().startsWith("select")) {
						throw new BpmnError("400", "Incorrect query syntax");
					}

					List<JsonNode> response = restClient.query(entity, query, SSAPQueryType.SQL);
					if (response != null) {
						execution.setVariable(PLATFORM_INSTANCES, JSON(response));
					} else {
						execution.setVariable(PLATFORM_INSTANCES, JSON("[]"));
					}
				}

			} else if (querySyntax.equals("native")) {
				if (queryType.equals("update")) {
					JsonNode response = restClient.updateQueryWithIds(entity, query);

					if (response != null) {
						execution.setVariable(PLATFORM_INSTANCES, JSON(response));
					} else {
						execution.setVariable(PLATFORM_INSTANCES, JSON("[]"));
					}
				} else if (queryType.equals("delete")) {

					JsonNode response = restClient.deleteQueryWithIds(entity, query);
					if (response != null) {
						execution.setVariable(PLATFORM_INSTANCES, JSON(response));
					} else {
						execution.setVariable(PLATFORM_INSTANCES, JSON("[]"));
					}
				} else if (queryType.equals("query")) {

					List<JsonNode> response = restClient.query(entity, query, SSAPQueryType.NATIVE);

					if (response != null) {
						execution.setVariable(PLATFORM_INSTANCES, JSON(response));
					} else {
						execution.setVariable(PLATFORM_INSTANCES, JSON("[]"));
					}
				}
			}
		} catch (final Exception e) {
			log.error("Error: " + e);
			throw new BpmnError("400", e.getMessage(), e.getCause());

		}

	}
}
