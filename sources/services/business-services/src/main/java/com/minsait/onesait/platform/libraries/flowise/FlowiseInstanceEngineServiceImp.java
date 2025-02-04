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
package com.minsait.onesait.platform.libraries.flowise;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.minsait.onesait.platform.commons.flowise.FlowiseInstanceDTO;
import com.minsait.onesait.platform.commons.flowise.FlowiseManagerResponse;
import com.minsait.onesait.platform.commons.ssl.SSLUtil;
import com.minsait.onesait.platform.config.model.security.UserPrincipal;
import com.minsait.onesait.platform.config.services.flowise.FlowiseInstanceService;
import com.minsait.onesait.platform.libraries.flow.engine.exception.FlowEngineServiceException;
import com.minsait.onesait.platform.multitenant.Tenant2SchemaMapper;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.Module;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.ServiceUrl;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FlowiseInstanceEngineServiceImp implements FlowiseInstanceEngineService {

	private HttpComponentsClientHttpRequestFactory httpRequestFactory;
	private RestTemplate restTemplate;

	@Autowired
	private IntegrationResourcesService resourcesService;
	@Autowired
	private FlowiseInstanceService flowiseInstanceService;

	@Value("${onesaitplatform.flowise.services.request.timeout.ms:5000}")
	private int restRequestTimeout;

	@Value("${onesaitplatform.controlpanel.avoidsslverification:false}")
	private boolean avoidSSLVerification;

	private static final String STOP_INSTANCE_PATH = "/instance/stop/";
	private static final String START_INSTANCE_PATH = "/instance/start/";
	private static final String CREATE_INSTANCE_PATH = "/instance/create/";
	private static final String DELETE_INSTANCE_PATH = "/instance/delete/";
	private static final String GET_ALL_INSTANCE_PATH = "/instance/getAll/"; 

	@PostConstruct
	public void init() {

		if (avoidSSLVerification) {
			httpRequestFactory = SSLUtil.getHttpRequestFactoryRuntime(true);
		} else {
			httpRequestFactory = new HttpComponentsClientHttpRequestFactory();
		}
		httpRequestFactory.setConnectionRequestTimeout(restRequestTimeout);
		restTemplate = new RestTemplate(httpRequestFactory);

		restTemplate.getInterceptors().add((r, b, e) -> {
			Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication()).ifPresent(a -> {
				r.getHeaders().add(Tenant2SchemaMapper.VERTICAL_HTTP_HEADER,
						((UserPrincipal) a.getPrincipal()).getVertical());
				r.getHeaders().add(Tenant2SchemaMapper.TENANT_HTTP_HEADER,
						((UserPrincipal) a.getPrincipal()).getTenant());
			});
			return e.execute(r, b);
		});
	}

	@Override
	public void stopFlowiseInstance(String instanceName) {
		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			FlowiseInstanceDTO instance = new FlowiseInstanceDTO();
			instance.setName(instanceName);
			final HttpEntity<FlowiseInstanceDTO> instanceToStop = new HttpEntity<>(instance, headers);
			restTemplate.postForObject(getRestBaseUrl() + STOP_INSTANCE_PATH, instanceToStop,
					String.class);
		} catch (final Exception e) {
			log.error("Unable to stop Flowise instance {}. Cause: {}, Message: {}.", instanceName, e.getCause(), e.getMessage());
			throw new FlowEngineServiceException("Unable to stop Flowise instance " + instanceName, e);
		}	
	}

	@Override
	public void startFlowiseInstance(String instanceName) {

		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			FlowiseInstanceDTO instance = new FlowiseInstanceDTO();
			instance.setName(instanceName);
			final HttpEntity<FlowiseInstanceDTO> instanceToStart = new HttpEntity<>(instance, headers);
			restTemplate.postForObject(getRestBaseUrl() + START_INSTANCE_PATH, instanceToStart,
					String.class);
		} catch (final Exception e) {
			log.error("Unable to start Flowise instance {}. Cause: {}, Message: {}.", instanceName, e.getCause(), e.getMessage());
			throw new FlowEngineServiceException("Unable to start Flowise instance " + instanceName, e);
		}
	}

	@Override
	public void createFlowiseInstance(FlowiseInstanceDTO instance) {

		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			final HttpEntity<FlowiseInstanceDTO> newInstance = new HttpEntity<>(instance, headers);
			restTemplate.postForObject(getRestBaseUrl() + CREATE_INSTANCE_PATH, newInstance,
					String.class);
		} catch (final Exception e) {
			log.error("Unable to create Flowise instance {}. Cause: {}, Message: {}.", instance.getName(), e.getCause(), e.getMessage());
			throw new FlowEngineServiceException("Unable to create Flowise instance " + instance.getName(), e);
		}
	}

	@Override
	public void deleteFlowiseInstance(String instanceName) {

		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			FlowiseInstanceDTO instance = new FlowiseInstanceDTO();
			instance.setName(instanceName);
			final HttpEntity<FlowiseInstanceDTO> newInstance = new HttpEntity<>(instance, headers);
			restTemplate.exchange(getRestBaseUrl() + DELETE_INSTANCE_PATH, HttpMethod.DELETE, newInstance,
					FlowiseManagerResponse.class);
		} catch (final Exception e) {
			log.error("Unable to delete Flowise instance " + instanceName);
			throw new FlowEngineServiceException("Unable to delete Flowise instance " + instanceName, e);
		}
	}

	@Override
	public List<FlowiseInstanceDTO> getAllFlowiseInstances() {
		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			final HttpEntity<FlowiseInstanceDTO> newInstance = new HttpEntity<>(headers);
			ResponseEntity <List<FlowiseInstanceDTO>> response = restTemplate.exchange(getRestBaseUrl() + GET_ALL_INSTANCE_PATH, HttpMethod.GET, newInstance,
					new ParameterizedTypeReference<List<FlowiseInstanceDTO>>() {
            });
			return response.getBody();
		} catch (final Exception e) {
			log.error("Unable to get all Flowise instances. Cause: {}, message: {}.", e.getCause(), e.getMessage());
			throw new FlowEngineServiceException("Unable to get all Flowise instances.", e);
		}
		
	}

	private String getRestBaseUrl() {
		return resourcesService.getUrl(Module.FLOWISE, ServiceUrl.BASE);
	}

}
