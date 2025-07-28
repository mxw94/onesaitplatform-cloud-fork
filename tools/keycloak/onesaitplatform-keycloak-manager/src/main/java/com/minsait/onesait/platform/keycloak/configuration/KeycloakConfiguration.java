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
package com.minsait.onesait.platform.keycloak.configuration;

import org.keycloak.admin.client.Keycloak;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeycloakConfiguration {

	@Value("${keycloak.url}")
	private String baseUrl;
	@Value("${keycloak.username}")
	private String username;
	@Value("${keycloak.password}")
	private String password;
	private static final String MASTER_REALM = "master";
	private static final String CLIENT_ID_CLI = "admin-cli";

	@Bean
	public Keycloak keycloakAdminClient() {
		// Maybe SSL Context for selfsigned certs
		return Keycloak.getInstance(baseUrl, MASTER_REALM, username, password, CLIENT_ID_CLI);
	}

}
