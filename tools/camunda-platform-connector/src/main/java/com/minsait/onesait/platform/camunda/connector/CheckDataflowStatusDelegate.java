package com.minsait.onesait.platform.camunda.connector;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CheckDataflowStatusDelegate implements JavaDelegate {

	private static final String PLATFORM_URL = "http://controlpanelservice:18000";
	private static final String X_OP_APIKey = "X-OP-APIKey";
	private static final String ERROR_MESSAGE = "errorMessage";
	private static final String ERROR_CODE = "errorCode";
	private static final String DATAFLOW_RESPONSE = "dataflowStatus";
	private static final String TIMEOUT = "500000";
	private static final String CHECK_INTERVAL = "5000";

	private RestTemplate restTemplate = new RestTemplate();

	@Override
	public void execute(DelegateExecution execution) throws Exception {

		long timestamp = System.currentTimeMillis();
		long timeoutLong;
		int interval;

		String platformUrl = (String) execution.getVariable("platformUrl");
		if (platformUrl == null) {
			platformUrl = PLATFORM_URL;
		}
		String apikey = (String) execution.getVariable("apikey");
		String dataflow = (String) execution.getVariable("dataflow");
		String timeout = (String) execution.getVariable("timeout");
		String checkInterval = (String) execution.getVariable("interval");

		if (timeout == null) {
			timeoutLong = Long.parseLong(TIMEOUT) * 1000;
		} else {
			timeoutLong = Long.parseLong(timeout) * 1000;
		}
		if (checkInterval == null) {
			interval = Integer.parseInt(CHECK_INTERVAL) * 1000;
		} else {
			interval = Integer.parseInt(checkInterval) * 1000;
		}
		if (apikey == null || dataflow == null) {
			log.error("All the parameters are required: apikey : {} - dataflow: {}", apikey, dataflow);
			execution.setVariable(ERROR_MESSAGE, "All the parameters are required");
			execution.setVariable(ERROR_CODE, "400");
			throw new BpmnError("400", "All the parameters are required");
		}

		HttpHeaders headers = new HttpHeaders();
		headers.add(X_OP_APIKey, apikey);

		platformUrl = platformUrl + "/controlpanel/api/dataflows/pipelines/" + dataflow + "/status";
		HttpEntity<String> request = new HttpEntity<String>(headers);

		String status = "";
		while (true) {
			Thread.sleep(interval);
			if (System.currentTimeMillis() - timestamp > timeoutLong) {
				status = "TIMEOUT";
				break;
			}

			ResponseEntity<String> response = restTemplate.exchange(platformUrl, HttpMethod.GET, request, String.class);

			String body = response.getBody();
			JSONObject bodyJson = new JSONObject(body);
			status = bodyJson.getString("status");
			if (!status.equals("RUNNING") && !status.equals("STARTING")) {
				break;
			}
		}
		execution.setVariable(DATAFLOW_RESPONSE, status);
	}
}
