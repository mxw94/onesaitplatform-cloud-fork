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
package com.minsait.onesait.platform.persistence.services.config;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;

import jakarta.annotation.PostConstruct;
import javax.net.ssl.SSLContext;

import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.minsait.onesait.platform.commons.exception.GenericOPException;
import com.minsait.onesait.platform.commons.ssl.SSLUtil;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class ClientHttpConfig {
	@Autowired
	private IntegrationResourcesService integrationResourcesService;

	@Value("${onesaitplatform.database.mongodb.quasar.maxHttpConnections:10}")
	private int MAX_TOTAL_CONNECTIONS;


	
	@Bean("dataHubRest")
	public RestTemplate restTemplate() throws GenericOPException {
		RestTemplate rt;
		try {
			rt = new RestTemplate(SSLUtil.getHttpRequestFactory(true, MAX_TOTAL_CONNECTIONS, MAX_TOTAL_CONNECTIONS));
		} catch (KeyManagementException | KeyStoreException | NoSuchAlgorithmException e) {
			log.error("Error", e);
			throw new GenericOPException(e);
		}
		rt.setErrorHandler(new ClientHttpErrorHandler());
		return rt;
	}

	private int getTimeout() {
		return ((Integer) integrationResourcesService.getGlobalConfiguration().getEnv().getDatabase()
				.get("mongodb-quasar-timeout")).intValue();
	}

	@PostConstruct
	public void debug() {
		log.info("Resttemplate config done");
	}
}
