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
package com.minsait.onesait.platform.persistence;

import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.nio.PoolingAsyncClientConnectionManager;
import org.apache.hc.client5.http.impl.nio.PoolingAsyncClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.ClientTlsStrategyBuilder;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.nio.ssl.TlsStrategy;
import org.apache.hc.core5.reactor.IOReactorConfig;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.ssl.SSLContexts;
import org.apache.hc.core5.ssl.TrustStrategy;
import org.apache.hc.core5.util.Timeout;
import org.opensearch.client.json.jackson.JacksonJsonpMapper;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.transport.OpenSearchTransport;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.util.StringUtils;

import javax.net.ssl.SSLContext;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Configuration
@ComponentScan
@Conditional(OpensearchEnabledCondition.class)
public class OSPersistenceStarterAutoConfig {

	private static final String OPENSEARCH_CONFIG_KEY = "opensearch";
	private static final String SERVERS_CONFIG_KEY = "servers";
	private static final String USERNAME_CONFIG_KEY = "username";
	private static final String PASSWORD_CONFIG_KEY = "password";
	private static final String HOST_CONFIG_KEY = "host";
	private static final String PORT_CONFIG_KEY = "port";
	private static final String PROTOCOL_CONFIG_KEY = "protocol";
	private static final String DISABLE_SSL_VALIDATION_KEY = "disableSslValidation";

	@Bean
	@Primary
	public OpenSearchClient javaClient(IntegrationResourcesService resourcesService)
			throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException {

		final Map<String, Object> database = resourcesService.getGlobalConfiguration().getEnv().getDatabase();
		@SuppressWarnings("unchecked")
		final Map<String, Object> opensearch = (Map<String, Object>) database.get(OPENSEARCH_CONFIG_KEY);
		@SuppressWarnings("unchecked")
		final List<Map<String, Object>> servers = (List<Map<String, Object>>) opensearch.get(SERVERS_CONFIG_KEY);

		final String protocol = Objects.requireNonNullElse((String) servers.get(0).get(PROTOCOL_CONFIG_KEY), "http").toLowerCase();
		final boolean useHttps = "https".equals(protocol);

		final HttpHost[] nodes = new HttpHost[servers.size()];
		for (int i = 0; i < servers.size(); i++) {
			final Map<String, Object> server = servers.get(i);
			final String host = (String) server.get(HOST_CONFIG_KEY);
			final int port = ((Number) server.get(PORT_CONFIG_KEY)).intValue();
			nodes[i] = new HttpHost(protocol, host, port);
		}

		final String username = opensearch.get(USERNAME_CONFIG_KEY) != null ? (String) opensearch.get(USERNAME_CONFIG_KEY) : "";
		final String password = opensearch.get(PASSWORD_CONFIG_KEY) != null ? (String) opensearch.get(PASSWORD_CONFIG_KEY) : "";
		final BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
		final boolean useAuth = StringUtils.hasText(username) && StringUtils.hasText(password);
		if (useAuth) {
			credentialsProvider.setCredentials(
					new AuthScope(null, -1),
					new UsernamePasswordCredentials(username, password.toCharArray())
			);
		}

		final PoolingAsyncClientConnectionManagerBuilder connectionManagerBuilder = PoolingAsyncClientConnectionManagerBuilder.create();

		if (useHttps) {
			boolean disableSslValidation = false;
			Object sslValidationFlag = opensearch.get(DISABLE_SSL_VALIDATION_KEY);
			if (sslValidationFlag != null) {
				if (sslValidationFlag instanceof Boolean) {
					disableSslValidation = (Boolean) sslValidationFlag;
				}
				else if (sslValidationFlag instanceof String) {
					disableSslValidation = Boolean.parseBoolean((String) sslValidationFlag);
				}
				else {
					log.warn("Property '{}' has unexpected type: {}. Defaulting SSL validation to enabled.", DISABLE_SSL_VALIDATION_KEY, sslValidationFlag.getClass().getName());
				}
			}

			final TlsStrategy tlsStrategy;
			if (disableSslValidation) {
				TrustStrategy trustAllStrategy = (X509Certificate[] chain, String authType) -> true;
				SSLContext sslContextAllowAll = SSLContextBuilder.create().loadTrustMaterial(null, trustAllStrategy).build();
				tlsStrategy = ClientTlsStrategyBuilder.create()
						.setSslContext(sslContextAllowAll)
						.setHostnameVerifier(NoopHostnameVerifier.INSTANCE)
						.build();
			} else {
				SSLContext defaultSslContext = SSLContexts.createDefault();
				tlsStrategy = ClientTlsStrategyBuilder.create()
						.setSslContext(defaultSslContext)
						.build();
			}
			connectionManagerBuilder.setTlsStrategy(tlsStrategy);

		}
		final PoolingAsyncClientConnectionManager connectionManager = connectionManagerBuilder.build();

		final ApacheHttpClient5TransportBuilder transportBuilder = ApacheHttpClient5TransportBuilder.builder(nodes);

		transportBuilder.setHttpClientConfigCallback(httpClientBuilder -> {
			httpClientBuilder.setConnectionManager(connectionManager)
					.setIOReactorConfig(IOReactorConfig.custom()
							.setSoTimeout(Timeout.ofSeconds(30))
							.build());
			if (useAuth) {
				httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
			}
			return httpClientBuilder;
		});

		transportBuilder.setMapper(new JacksonJsonpMapper());
		final OpenSearchTransport transport = transportBuilder.build();

		return new OpenSearchClient(transport);
	}
}
