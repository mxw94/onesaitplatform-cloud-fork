package com.minsait.onesait.platform.camunda.connector;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.camunda.spin.json.SpinJsonNode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import static org.camunda.spin.Spin.JSON;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CentralizedConfigurationDelegate implements JavaDelegate {

	private static final String PLATFORM_URL = "http://controlpanelservice:18000";
	private static final String X_OP_APIKey = "X-OP-APIKey";
	private static final String ERROR_MESSAGE = "errorMessage";
	private static final String ERROR_CODE = "errorCode";
	private static final String TIMEOUT_DEFAULT = "30000";
	private static final String CONFIG_PREFIX = "opconfig";

	private RestTemplate restTemplate = null;
	RestTemplateBuilder rtb = new RestTemplateBuilder();

	@Override
	public void execute(DelegateExecution execution) throws Exception {

		Long longTimeout;
		String platformUrl = (String) execution.getVariable("platformUrl");
		if (platformUrl == null) {
			platformUrl = PLATFORM_URL;
		}

		String timeout = (String) execution.getVariable("timeout");
		try {
			longTimeout = Long.parseLong(timeout);
		} catch (Exception e) {
			timeout = TIMEOUT_DEFAULT;
			longTimeout = Long.parseLong(timeout);
		}

		String apikey = (String) execution.getVariable("apikey");
		String configuration = (String) execution.getVariable("configuration");

		if (apikey == null || configuration == null) {
			log.error("All the parameters are required: apikey : {} - configuration: {}", apikey, configuration);
			execution.setVariable(ERROR_MESSAGE, "All the parameters are required");
			execution.setVariable(ERROR_CODE, "400");
			throw new BpmnError("400", "All the parameters are required");
		}

		HttpHeaders headers = new HttpHeaders();
		headers.add(X_OP_APIKey, apikey);
		platformUrl = platformUrl + "/controlpanel/api/configurations/identification/" + configuration;

		HttpEntity<String> request = new HttpEntity<String>(headers);
		Duration duration = Duration.ofMillis(longTimeout);
		restTemplate = rtb.setConnectTimeout(duration).setReadTimeout(duration).build();
		ResponseEntity<String> response = restTemplate.exchange(platformUrl, HttpMethod.GET, request, String.class);

		String body = response.getBody();
		JSONObject bodyJson = new JSONObject(body);
		String yml = (String) bodyJson.get("yml");

		SpinJsonNode json = JSON(yml);
		
		execution.setVariable(CONFIG_PREFIX, json);
		
	}
	
}
