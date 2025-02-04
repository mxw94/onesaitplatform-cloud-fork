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
package com.minsait.onesait.platform.llm.flow.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.commons.flowise.FlowiseInstanceDTO;
import com.minsait.onesait.platform.commons.flowise.FlowiseManagerResponse;
import com.minsait.onesait.platform.llm.flow.exception.LlmFlowServiceException;
import com.minsait.onesait.platform.llm.flow.exception.NotSynchronizedToCdbException;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class LlmFlowManagerAdminServiceImpl implements LlmFlowManagerAdminService {

	@Value("${onesaitplatform.flowise.admin.url}")
	private String flowiseUrl;

	@Value("${onesaitplatform.flowise.services.path.stop}")
	private String stopInstancePath;
	@Value("${onesaitplatform.flowise.services.path.start}")
	private String startInstancePath;
	@Value("${onesaitplatform.flowise.services.path.create}")
	private String createInstancePath;
	@Value("${onesaitplatform.flowise.services.path.delete}")
	private String deleteInstancePath;
	@Value("${onesaitplatform.flowise.services.path.getall}")
	private String getAllInstancesPath;
	@Value("${onesaitplatform.flowise.services.sync}")
	private String syncInstancesPath;
	@Value("${onesaitplatform.flowise.services.stop.admin}")
	private String flowiseManagerStop;

	@Value("${onesaitplatform.flowise.services.request.timeout.ms:5000}")
	private int restRequestTimeout;

	@Value("${onesaitplatform.controlpanel.avoidsslverification:false}")
	private boolean avoidSSLVerification;

	@Value("${onesaitplatform.flowise.admin.url:http://localhost:11000}")
	private String flowiseManagerUrl;

	private HttpComponentsClientHttpRequestFactory httpRequestFactory;
	private boolean isSynchronizedWithBDC;
	private ObjectMapper mapper;

	@PostConstruct
	public void init() {
		httpRequestFactory = new HttpComponentsClientHttpRequestFactory();
		httpRequestFactory.setConnectTimeout(restRequestTimeout);
		this.mapper = new ObjectMapper();
		resetSynchronizedWithBDC();
	}

	@Override
	public void resetSynchronizedWithBDC() {
		this.isSynchronizedWithBDC = false;
	}

	@Override
	public String startFlowiseInstance(FlowiseInstanceDTO instance) {
		checkIsSynchronized();
		RestTemplate restTemplate = new RestTemplate(httpRequestFactory);
		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			final HttpEntity<FlowiseInstanceDTO> instanceToStart = new HttpEntity<>(instance, headers);
			String responseRest = restTemplate.postForObject(flowiseManagerUrl + startInstancePath, instanceToStart,
					String.class);
			FlowiseManagerResponse response = mapper.readValue(responseRest,
					new TypeReference<FlowiseManagerResponse>() {
					});
			return response.getMessage();
		} catch (final Exception e) {
			log.error("Unable to start Flowise instance {}. Cause: {}, Message: {}.", instance.getName(), e.getCause(),
					e.getMessage());
			throw new LlmFlowServiceException("Unable to stop Flowise instance " + instance.getName(), e);
		}
	}

	@Override
	public String stopFlowiseInstance(FlowiseInstanceDTO instance) {
		checkIsSynchronized();
		RestTemplate restTemplate = new RestTemplate(httpRequestFactory);
		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			final HttpEntity<FlowiseInstanceDTO> instanceToStop = new HttpEntity<>(instance, headers);
			ResponseEntity<String> responseRest = restTemplate.exchange(flowiseManagerUrl + stopInstancePath,
					HttpMethod.PUT, instanceToStop, String.class);
			FlowiseManagerResponse response = mapper.readValue(responseRest.getBody(),
					new TypeReference<FlowiseManagerResponse>() {
					});
			return response.getMessage();
		} catch (final Exception e) {
			log.error("Unable to stop Flowise instance {}. Cause: {}, Message: {}.", instance.getName(), e.getCause(),
					e.getMessage());
			throw new LlmFlowServiceException("Unable to stop Flowise instance " + instance.getName(), e);
		}
	}

	@Override
	public String deleteFlowiseInstance(FlowiseInstanceDTO instance) {
		checkIsSynchronized();
		RestTemplate restTemplate = new RestTemplate(httpRequestFactory);
		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			final HttpEntity<FlowiseInstanceDTO> instanceToDelete = new HttpEntity<>(instance, headers);
			ResponseEntity<String> responseRest = restTemplate.exchange(flowiseManagerUrl + deleteInstancePath,
					HttpMethod.DELETE, instanceToDelete, String.class);
			FlowiseManagerResponse response = mapper.readValue(responseRest.getBody(),
					new TypeReference<FlowiseManagerResponse>() {
					});
			return response.getMessage();
		} catch (final Exception e) {
			log.error("Unable to delete Flowise instance {}. Cause: {}, Message: {}.", instance.getName(), e.getCause(),
					e.getMessage());
			throw new LlmFlowServiceException("Unable to delete Flowise instance " + instance.getName(), e);
		}
	}

	@Override
	public String createFlowiseInstance(FlowiseInstanceDTO instance) {
		checkIsSynchronized();
		RestTemplate restTemplate = new RestTemplate(httpRequestFactory);
		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			final HttpEntity<FlowiseInstanceDTO> instanceToCreate = new HttpEntity<>(instance, headers);
			String responseRest = restTemplate.postForObject(flowiseManagerUrl + createInstancePath, instanceToCreate,
					String.class);
			FlowiseManagerResponse response = mapper.readValue(responseRest,
					new TypeReference<FlowiseManagerResponse>() {
					});
			return response.getMessage();
		} catch (final Exception e) {
			log.error("Unable to create Flowise instance {}. Cause: {}, Message: {}.", instance.getName(), e.getCause(),
					e.getMessage());
			throw new LlmFlowServiceException("Unable to create Flowise instance " + instance.getName(), e);
		}
	}

	@Override
	public List<FlowiseInstanceDTO> getAllFlowiseInstances() {
		checkIsSynchronized();
		RestTemplate restTemplate = new RestTemplate(httpRequestFactory);
		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			final HttpEntity<FlowiseInstanceDTO> newInstance = new HttpEntity<>(headers);

			ResponseEntity<String> responseRest = restTemplate.exchange(flowiseManagerUrl + getAllInstancesPath,
					HttpMethod.GET, newInstance, String.class);
			List<FlowiseInstanceDTO> response = mapper.readValue(responseRest.getBody(), new TypeReference<>() {
			});
			return response;
		} catch (final Exception e) {
			log.error("Unable to get all Flowise instances. Cause: {}, message: {}.", e.getCause(), e.getMessage());
			throw new LlmFlowServiceException("Unable to get all Flowise instances.", e);
		}
	}

	private void checkIsSynchronized() {
		if (!this.isSynchronizedWithBDC) {
			log.warn("Flowise Manager AdminClient is not synchronized with CDB data.");
			throw new NotSynchronizedToCdbException("Flowise Manager AdminClient is not synchronized with CDB data.");
		}
	}

	@Override
	public String synchronizeMF(List<FlowiseInstanceDTO> flowiseInsntanceList) {
		String response = null;
		ObjectMapper mapper = new ObjectMapper();

		RestTemplate restTemplate = new RestTemplate(httpRequestFactory);
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<String> instancesToSync = new HttpEntity<>(mapper.writeValueAsString(flowiseInsntanceList),
					headers);
			response = restTemplate.postForObject(flowiseManagerUrl + syncInstancesPath, instancesToSync, String.class);
			this.isSynchronizedWithBDC = true;
		} catch (Exception e) {
			log.warn("Unable to synchronize domains with CDB. Cause={}, message={}", e.getCause(), e.getMessage());
			throw new LlmFlowServiceException("Unable to synchronize Flowise instances with CDB.");
		}
		return response;
	}

	@Override
	public String stopFlowiseManager() {
		String response = null;
		RestTemplate restTemplate = new RestTemplate(httpRequestFactory);

		try {
			response = restTemplate.postForObject(flowiseManagerUrl + flowiseManagerStop, null, String.class);
		} catch (Exception e) {
			log.warn("Unable to stop the LLM flow manager. Cause={}, message={}", e.getCause(), e.getMessage());
			throw new LlmFlowServiceException("Unable to stop the flow engine.");
		}
		return response;
	}
}
