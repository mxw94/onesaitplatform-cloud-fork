package com.minsait.onesait.platform.camunda.connector;

import static org.camunda.spin.Spin.JSON;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LaunchDataflowDelegate implements JavaDelegate {

	private static final String PLATFORM_URL = "http://controlpanelservice:18000";
	private static final String X_OP_APIKey = "X-OP-APIKey";
	private static final String ERROR_MESSAGE = "errorMessage";
	private static final String ERROR_CODE = "errorCode";
	private static final String DATAFLOW_RESPONSE = "dataflowResponse";

	private RestTemplate restTemplate = new RestTemplate();

	@Override
	public void execute(DelegateExecution execution) throws Exception {

		String platformUrl = (String) execution.getVariable("platformUrl");
		if (platformUrl == null) {
			platformUrl = PLATFORM_URL;
		}
		String apikey = (String) execution.getVariable("apikey");
		String dataflow = (String) execution.getVariable("dataflow");
		String parameters = (String) execution.getVariable("parameters");
		if (parameters == null) {
			parameters = "{}";
		}
		if (apikey == null || dataflow == null) {
			log.error("All the parameters are required: apikey : {} - dataflow: {}", apikey, dataflow);
			execution.setVariable(ERROR_MESSAGE, "All the parameters are required");
			execution.setVariable(ERROR_CODE, "400");
			throw new BpmnError("400", "All the parameters are required");
		}

		HttpHeaders headers = new HttpHeaders();
		headers.add(X_OP_APIKey, apikey);

		platformUrl = platformUrl + "/controlpanel/api/dataflows/pipelines/" + dataflow + "/start";
		HttpEntity<String> request = new HttpEntity<String>(parameters, headers);

		String response = restTemplate.postForObject(platformUrl, request, String.class);
		execution.setVariable(DATAFLOW_RESPONSE, JSON(response));

	}

}
