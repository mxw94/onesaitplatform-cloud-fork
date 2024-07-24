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
package com.minsait.onesait.platform.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.session.InvalidSessionStrategy;

@ConditionalOnMissingBean(SecurityFilterChain.class)
public class SecurityConfiguration {

	@Autowired
	private AccessDeniedHandler accessDeniedHandler;

	@Autowired
	private AuthenticationProvider authenticationProvider;

	@Autowired
	private LogoutSuccessHandler logoutSuccessHandler;
	@Autowired
	private SessionRegistry sessionRegistry;

	@Autowired
	@Lazy
	private AuthenticationEntryPoint authenticationEntryPoint;

	@Autowired
	private InvalidSessionStrategy invalidSessionStrategy;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
		httpSecurity
				// by default uses a Bean by the name of corsConfigurationSource
				.cors().and()
				// we don't need CSRF because our token is invulnerable
				.csrf().disable()

				.authorizeRequests()

				// allow anonymous resource requests

				.anyRequest().permitAll();

		// Custom JWT based security filter

		// disable page caching
		httpSecurity.headers().cacheControl();

		httpSecurity.headers().frameOptions().disable();

		return httpSecurity.build();

	}

}
