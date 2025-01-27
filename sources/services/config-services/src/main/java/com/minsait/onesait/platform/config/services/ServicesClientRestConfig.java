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
package com.minsait.onesait.platform.config.services;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.util.TimeValue;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.client.RestTemplate;

import com.minsait.onesait.platform.commons.exception.GenericOPException;

import lombok.extern.slf4j.Slf4j;

import org.apache.hc.client5.http.ConnectionKeepAliveStrategy;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;

@Configuration
@Slf4j
public class ServicesClientRestConfig {

	// Determines the timeout in milliseconds until a connection is established.
	@Value("${onesaitplatform.services.client.rest.connect-timeout:30000}")
	private int connectTimeout;

	// The timeout when requesting a connection from the connection manager.
	@Value("${onesaitplatform.services.client.rest.request-timeout:30000}")
	private int requestTimeout;

	// The timeout for waiting for data
	@Value("${onesaitplatform.services.client.rest.socket-timeout:60000}")
	private int socketTimeout;

	@Value("${onesaitplatform.services.client.rest.max-total-connections:100}")
	private int maxTotalConnections;

	@Value("${onesaitplatform.services.client.rest.default-keep-alive-time-millis:20000}")
	private int defaultKeepAliveTimeMillis;

	@Value("${onesaitplatform.services.client.rest.close-idle-connection-wait-time-secs:30}")
	private int closeIdleConnectionWaitTimeSecs;

	@Bean("servicesClientConnectionManager")
	PoolingHttpClientConnectionManager connectionManager() throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException {
		PoolingHttpClientConnectionManagerBuilder poolingHttpClientConnectionManagerBuilder=
				PoolingHttpClientConnectionManagerBuilder.create().setMaxConnPerRoute(maxTotalConnections).setMaxConnTotal(maxTotalConnections);
		
		return poolingHttpClientConnectionManagerBuilder.setSSLSocketFactory(SSLConnectionSocketFactoryBuilder.create()
                .setSslContext(
                        SSLContexts.custom()
                            .loadTrustMaterial(null, TrustAllStrategy.INSTANCE)
                            .build())
                    .setHostnameVerifier((s, sslSession) -> true)
                    .build()).build();
	}

	@Bean("servicesClientConnectionKeepAlive")
	public ConnectionKeepAliveStrategy connectionKeepAliveStrategy() {
		return (response, context) -> TimeValue.ofMilliseconds(defaultKeepAliveTimeMillis);
	}

	HttpClient httpClient() throws GenericOPException {
		
		HttpClientBuilder httpClientBuilder=HttpClients.custom().disableCookieManagement().setKeepAliveStrategy(connectionKeepAliveStrategy());
		try {
			httpClientBuilder.setConnectionManager(connectionManager());	
		}catch(Exception e) {
			log.error("Error creating HTTPClient", e);
			throw new GenericOPException("Error creating HTTPClient", e);
		}
		
		return httpClientBuilder.build();

	}

	public HttpComponentsClientHttpRequestFactory requestFactory() throws GenericOPException {
		final HttpComponentsClientHttpRequestFactory httpRequestFactory = new HttpComponentsClientHttpRequestFactory();
		httpRequestFactory.setHttpClient(httpClient());
		return httpRequestFactory;
	}

	@Bean("serviceClientRest")
	public RestTemplate restTemplate() throws GenericOPException {
		RestTemplate restTemplate = new RestTemplate(requestFactory());

		return restTemplate;
	}

	@Bean("serviceClientIdleConnectionMonitor")
	public Runnable idleConnectionMonitor(
			@Qualifier("servicesClientConnectionManager") final PoolingHttpClientConnectionManager connectionManager) {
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
