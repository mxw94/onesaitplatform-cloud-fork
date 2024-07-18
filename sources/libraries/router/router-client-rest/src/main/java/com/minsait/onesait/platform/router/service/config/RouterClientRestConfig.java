/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2023 SPAIN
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
package com.minsait.onesait.platform.router.service.config;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.ConnectionKeepAliveStrategy;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.TimeValue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.client.RestTemplate;

import com.minsait.onesait.platform.commons.exception.GenericOPException;
import com.minsait.onesait.platform.commons.ssl.SSLUtil;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class RouterClientRestConfig {

	// Determines the timeout in milliseconds until a connection is established.
	@Value("${onesaitplatform.router.client.rest.connect-timeout:30000}")
	private int connectTimeout;

	// The timeout when requesting a connection from the connection manager.
	@Value("${onesaitplatform.router.client.rest.request-timeout:30000}")
	private int requestTimeout;

	// The timeout for waiting for data
	@Value("${onesaitplatform.router.client.rest.socket-timeout:60000}")
	private int socketTimeout;

	@Value("${onesaitplatform.router.client.rest.max-total-connections:100}")
	private int maxTotalConnections;

	@Value("${onesaitplatform.router.client.rest.default-keep-alive-time-millis:20000}")
	private int defaultKeepAliveTimeMillis;

	@Value("${onesaitplatform.router.client.rest.close-idle-connection-wait-time-secs:30}")
	private int closeIdleConnectionWaitTimeSecs;

	
	@Bean
	public ConnectionKeepAliveStrategy connectionKeepAliveStrategy() {
		return (response, context) -> TimeValue.ofMilliseconds(defaultKeepAliveTimeMillis);
	}

	
	@Bean("routerClientRest")
	public RestTemplate restTemplate() throws GenericOPException {
		RestTemplate restTemplate;
		try {
			restTemplate = new RestTemplate(SSLUtil.getHttpRequestFactory(true, maxTotalConnections, maxTotalConnections));
		} catch (KeyManagementException | KeyStoreException | NoSuchAlgorithmException e) {
			log.error("Error Generating RestTemplate", e);
			throw new GenericOPException("Error Generating RestTemplate", e);
		}		
		return restTemplate;
	}

	@Bean
	public Runnable idleConnectionMonitor(PoolingHttpClientConnectionManager connectionManager) {
		
		return new Runnable() {
			@Override
			@Scheduled(fixedDelay = 10000)
			public void run() {
				try {
					if (connectionManager != null) {
						log.trace("run IdleConnectionMonitor - Closing expired and idle connections...");
						connectionManager.closeExpired();
						connectionManager.closeIdle(TimeValue.ofSeconds(closeIdleConnectionWaitTimeSecs));
					} else {
						log.trace("run IdleConnectionMonitor - Http Client Connection manager is not initialised");
					}
				} catch (final Exception e) {
					log.error("run IdleConnectionMonitor - Exception occurred. msg={}, e={}", e.getMessage(), e);
				}
			}
		};
	}

}
