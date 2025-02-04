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
package com.minsait.onesait.platform.hc.security.plugin.configuration;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.ssl.SSLContexts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.client.RestTemplate;

import com.minsait.onesait.platform.hc.security.plugin.condition.PluginLoadCondition;
import com.minsait.onesait.platform.hc.security.plugin.impl.UserInfoServices;
import com.minsait.onesait.platform.hc.security.plugin.mappers.KeycloakAuthoritiesExtractor;
import com.minsait.onesait.platform.hc.security.plugin.mappers.KeycloakPrincipalExtractor;

@Configuration
@Conditional(PluginLoadCondition.class)
@ComponentScan("com.minsait.onesait")
public class PluginConfiguration {

	private static final String API_KEY_HEADER = "X-OP-APIKey";
	@Value("${api-key}")
	private String apiKey;

	@Value("${oauth2.client.clientId}")
	private String clientId;
	@Value("${oauth2.client.clientSecret}")
	private String clientSecret;
	@Value("${oauth2.client.accessTokenUri}")
	private String accessTokenUri;
	@Value("${oauth2.client.userAuthorizationUri}")
	private String userAuthorizationUri;
	@Value("${oauth2.resource.userInfoUri}")
	private String userInfoUri;
	@Value("${oauth2.client.redirectUri}")
	private String redirectUri;

	@Bean
	public ClientRegistrationRepository clientRegistrationRepository() {
		return new InMemoryClientRegistrationRepository(
				ClientRegistration.withRegistrationId(clientId).clientId(clientId).clientSecret(clientSecret)
						.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
						.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE).redirectUri(redirectUri)
						.authorizationUri(userAuthorizationUri).tokenUri(accessTokenUri).userInfoUri(userInfoUri)
						.userNameAttributeName(KeycloakPrincipalExtractor.USERNAME).clientName(clientId).build());
	}

	@Bean
	public GrantedAuthoritiesMapper authoritiesMapper() {
		return new KeycloakAuthoritiesExtractor();
	}

	@Bean
	@Primary
	public OAuth2UserService<OAuth2UserRequest, OAuth2User> userInfoTokenServices()
			throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {

		final UserInfoServices tokenServices = new UserInfoServices((KeycloakAuthoritiesExtractor) authoritiesMapper());

		return tokenServices;
	}

	@Bean("pluginAuthRestTemplate")
	public RestTemplate restTemplate() throws KeyManagementException, KeyStoreException, NoSuchAlgorithmException {

		final RestTemplate restTemplate = new RestTemplate(getIgnoreSSLRequestFactory());
		restTemplate.getInterceptors().add((r, b, e) -> {
			r.getHeaders().add(API_KEY_HEADER, apiKey);
			return e.execute(r, b);
		});
		return restTemplate;
	}

	private HttpComponentsClientHttpRequestFactory getIgnoreSSLRequestFactory()
			throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {

		final HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();

		requestFactory.setHttpClient(getHttpClient());

		return requestFactory;
	}

	private CloseableHttpClient getHttpClient()
			throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {
		return HttpClients.custom().setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
				.setSSLSocketFactory(SSLConnectionSocketFactoryBuilder.create()
						.setSslContext(SSLContexts.custom().loadTrustMaterial(null, TrustAllStrategy.INSTANCE).build())
						.setHostnameVerifier((s, sslSession) -> true).build())
				.build()).build();
	}
}
