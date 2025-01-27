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
package com.minsait.onesait.platform.center.platform;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;

import com.minsait.onesait.platform.security.PlugableOauthAuthenticator;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Autowired
	private PlugableOauthAuthenticator oauthAuthenticator;

	@Bean
	protected SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(c -> {
			c.disable();
		});
		http.cors(c -> {
			c.configurationSource(r -> {
				final CorsConfiguration config = new CorsConfiguration();
				config.setAllowCredentials(true);
				config.setAllowedOriginPatterns(Arrays.asList("*"));
				config.addAllowedHeader("*");
				config.addAllowedMethod("*");
				return config;
			});
		});
		http.authorizeHttpRequests(r -> {
			r.requestMatchers(new AntPathRequestMatcher("/api/**")).authenticated().anyRequest().permitAll();
		});
		http.addFilterBefore(new BearerExtractorFilter(oauthAuthenticator), BasicAuthenticationFilter.class);
		http.addFilterAfter(new GitHeadersFilter(), BasicAuthenticationFilter.class);
		return http.build();
	}

}
