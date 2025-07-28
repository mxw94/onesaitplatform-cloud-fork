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
package com.minsait.onesait.platform.keycloak.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.minsait.onesait.platform.keycloak.service.OnesaitPlatformService;
import com.minsait.onesait.platform.keycloak.service.model.Realm;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OnesaitPlatformServiceImpl implements OnesaitPlatformService {

	@Autowired
	@Qualifier("onesaitplatformClient")
	private RestTemplate onesaitClient;

	@Value("${onesaitplatform.controlpanel-url}")
	private String controlpanelURL;

	@Value("${onesaitplatform.api-key}")
	private String apiKey;

	private static final String REALMS_API_PATH = "/api/realms";
	private static final String MULTITENANT_API_PATH = "/api/multitenant";
	private static final String API_KEY_HEADER = "X-OP-APIKey";

	@Override
	public List<Realm> getPlatformRealms(String apiKey) {
		final ResponseEntity<List<Realm>> response = this.execute(controlpanelURL + REALMS_API_PATH, HttpMethod.GET,
				null, new ParameterizedTypeReference<List<Realm>>() {
				}, apiKey);
		return response.getBody();
	}

	@Override
	public List<String> getPlatformVerticals() {
		final ResponseEntity<List<String>> response = this.execute(
				controlpanelURL + MULTITENANT_API_PATH + "/verticals", HttpMethod.GET, null,
				new ParameterizedTypeReference<List<String>>() {
				}, null);
		return response.getBody();
	}

	@Override
	public Map<String, String> getVerticalTokens() {
		final ResponseEntity<Map<String, String>> response = this.execute(
				controlpanelURL + MULTITENANT_API_PATH + "/vertical-tokens", HttpMethod.GET, null,
				new ParameterizedTypeReference<Map<String, String>>() {
				}, null);
		return response.getBody();
	}

	private <T> ResponseEntity<T> execute(String url, HttpMethod method, Object body,
			ParameterizedTypeReference<T> clazz, String apiKey) {
		try {
			final HttpHeaders headers = new HttpHeaders();
			headers.add(API_KEY_HEADER, apiKey == null ? this.apiKey : apiKey);
			return onesaitClient.exchange(url, method, new HttpEntity<>(body, headers), clazz);
		} catch (final HttpClientErrorException | HttpServerErrorException e) {
			log.error("Error on request {}, code: {}, cause: {}", url, e.getRawStatusCode(),
					e.getResponseBodyAsString());
			throw e;
		}
	}

	@Override
	public Realm getPlatformRealm(String realm, String apiKey) {
		final ResponseEntity<Realm> response = this.execute(controlpanelURL + REALMS_API_PATH + "/" + realm,
				HttpMethod.GET, null, new ParameterizedTypeReference<Realm>() {
				}, apiKey);
		return response.getBody();
	}

}
