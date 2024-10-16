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
package com.minsait.onesait.platform.persistence;

import java.util.List;
import java.util.Map;

import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.auth.CredentialsProvider;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.opensearch.client.json.jackson.JacksonJsonpMapper;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.transport.OpenSearchTransport;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@ComponentScan
@Conditional(OpensearchEnabledCondition.class)
public class OSPersistenceStarterAutoConfig {

	// TODO Create a separated component with preDestroy method closing
	// OpenSearchClient._transport.close()
	@Bean // (destroyMethod = "close")
	@Primary
	public OpenSearchClient javaClient(IntegrationResourcesService resourcesService) {
		final Map<String, Object> database = resourcesService.getGlobalConfiguration().getEnv().getDatabase();

		@SuppressWarnings("unchecked")
		final Map<String, Object> opensearch = (Map<String, Object>) database.get("opensearch");

		@SuppressWarnings("unchecked")
		final List<Map<String, Object>> servers = (List<Map<String, Object>>) opensearch.get("servers");

		final HttpHost[] nodes = new HttpHost[servers.size()];

		final String username = opensearch.get("username") != null ? (String) opensearch.get("username") : "";
		final String password = opensearch.get("password") != null ? (String) opensearch.get("password") : "";

		for (int i = 0; i < servers.size(); i++) {
			final Map<String, Object> server = servers.get(i);
			final String host = (String) server.get("host");
			final int port = (int) server.get("port");
			final String protocol = (String) server.get("protocol");
			final HttpHost httpHost = new HttpHost(protocol, host, port);
			nodes[i] = httpHost;
		}

		if (!"".equals(username) && !"".equals(password)) {
			log.info("Setting OpenDistro basic authentication paramateres");
			final BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
			credentialsProvider.setCredentials(
					new AuthScope(null, -1), //replace deprecated AuthScope.ANY
					new UsernamePasswordCredentials(username, password.toCharArray())
				);
			final OpenSearchTransport transport = ApacheHttpClient5TransportBuilder.builder(nodes)
					.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider((CredentialsProvider) credentialsProvider))
					.setMapper(new JacksonJsonpMapper()).build();
			return new OpenSearchClient(transport);

		}
		final OpenSearchTransport transport = ApacheHttpClient5TransportBuilder.builder(nodes)
				.setMapper(new JacksonJsonpMapper()).build();
		return new OpenSearchClient(transport);
	}
}
