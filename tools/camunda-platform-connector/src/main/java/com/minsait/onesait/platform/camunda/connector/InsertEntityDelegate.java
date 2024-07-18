package com.minsait.onesait.platform.camunda.connector;

import static org.camunda.spin.Spin.JSON;

import java.util.concurrent.TimeUnit;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

import com.fasterxml.jackson.databind.JsonNode;
import com.minsait.onesait.platform.client.RestClient;
import com.minsait.onesait.platform.client.TimeOutConfig;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InsertEntityDelegate implements JavaDelegate {

	private static final String PLATFORM_URL = "http://iotbrokerservice:19000";
	private static final String PLATFORM_IDS = "platformIds";
	private static final String ERROR_MESSAGE = "errorMessage";
	private static final String ERROR_CODE = "errorCode";
	private RestClient restClient;

	@Override
	public void execute(DelegateExecution execution) throws Exception {

		String platformUrl = (String) execution.getVariable("platformUrl");
		if (platformUrl == null) {
			platformUrl = PLATFORM_URL;
		}

		String digitalClient = (String) execution.getVariable("digitalClient");
		String token = (String) execution.getVariable("token");
		String entity = (String) execution.getVariable("entity");
		String instanceToInsert = (String) execution.getVariable("instanceToInsert");

		if (digitalClient == null || token == null || entity == null || instanceToInsert == null) {
			log.error(
					"All the parameters are required: digitalClient : {} - token: {} - entity: {} - instanceToInsert: {}",
					digitalClient, token, entity, instanceToInsert);
			execution.setVariable(ERROR_MESSAGE, "All the parameters are required");
			execution.setVariable(ERROR_CODE, "400");
			throw new BpmnError("400", "All the parameters are required");
		}

		restClient = new RestClient(platformUrl + "/iot-broker", TimeOutConfig.builder().connectTimeout(5)
				.readTimeouts(5).writeTimeout(5).timeunit(TimeUnit.SECONDS).build());
		if (!restClient.isConnected()) {
			String sessionKey = restClient.connect(token, digitalClient, digitalClient, true);
			if (sessionKey == null) {
				log.error("sessionKey : {}", sessionKey);
				execution.setVariable(ERROR_MESSAGE, "Digital Client have not permissions on Entity");
				execution.setVariable(ERROR_CODE, "403");
				throw new BpmnError("403", "Digital Client have not permissions on Entity");
			}
		}
		JsonNode response = restClient.insertBulk(entity, instanceToInsert);
		execution.setVariable(PLATFORM_IDS, JSON(response));

	}

}
