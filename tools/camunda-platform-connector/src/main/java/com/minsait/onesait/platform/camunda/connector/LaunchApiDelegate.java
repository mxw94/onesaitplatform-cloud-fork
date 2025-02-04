package com.minsait.onesait.platform.camunda.connector;

import static org.camunda.spin.Spin.JSON;

import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LaunchApiDelegate implements JavaDelegate {

	private static final String PLATFORM_URL = "http://apimanagerservice:19100";
	private static final String X_OP_APIKey = "X-OP-APIKey";
	private static final String AUTHORIZATION = "Authorization";
	private static final String ERROR_MESSAGE = "errorMessage";
	private static final String ERROR_CODE = "errorCode";
	private static final String API_RESPONSE = "apiResponse";

	private RestTemplate restTemplate = new RestTemplate();

	@Override
	public void execute(DelegateExecution execution) throws Exception {

		String platformUrl = (String) execution.getVariable("platformUrl");
		if (platformUrl == null) {
			platformUrl = PLATFORM_URL;
		}
		String headerType = (String) execution.getVariable("headerType");
		String header = (String) execution.getVariable("header");
		String path = (String) execution.getVariable("path");
		String operationType = (String) execution.getVariable("operationType");
		String body = (String) execution.getVariable("body");

		if (headerType == null || header == null || path == null || operationType == null) {
			log.error("All the parameters are required: operationType : {} - header: {} - path: {} - operationType: {}",
					operationType, header, path, operationType);
			execution.setVariable(ERROR_MESSAGE, "All the parameters are required");
			execution.setVariable(ERROR_CODE, "400");
			throw new BpmnError("400", "All the parameters are required");
		}

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
		if (headerType.equals("apikey")) {
			headers.add(X_OP_APIKey, header);
		} else if (headerType.equals("bearer")) {
			headers.add(AUTHORIZATION, header);
		}
		if (path.startsWith("/")) {
			platformUrl = platformUrl + "/api-manager/server/api" + path;
		} else {
			platformUrl = platformUrl + "/api-manager/server/api/" + path;
		}
		HttpEntity<String> request;
		if (body != null) {
			headers.add(HttpHeaders.CONTENT_TYPE, "application/json");
			request = new HttpEntity<String>(body, headers);
		} else {
			request = new HttpEntity<String>(headers);
		}

		ResponseEntity<String> response = restTemplate.exchange(platformUrl,
				HttpMethod.valueOf(operationType.toUpperCase()), request, String.class);
		execution.setVariable(API_RESPONSE, JSON(response.getBody()));

	}

}
