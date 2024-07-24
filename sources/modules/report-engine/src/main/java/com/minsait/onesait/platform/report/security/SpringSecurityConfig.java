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
package com.minsait.onesait.platform.report.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class SpringSecurityConfig {

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		
		http.csrf(csrf -> {
			csrf.disable();
		});
	
		http.authorizeHttpRequests(r -> {
			r.requestMatchers(new AntPathRequestMatcher("/actuator/**"), new AntPathRequestMatcher("/actuator"),
					new AntPathRequestMatcher("/v3/api-docs/"), new AntPathRequestMatcher("/v3/api-docs/**"),
					new AntPathRequestMatcher("/swagger-ui/"), new AntPathRequestMatcher("/swagger-ui/**"))
					.permitAll().anyRequest().authenticated();
		});
			
		http.addFilterBefore(new XOpAPIKeyFilter(), AnonymousAuthenticationFilter.class)
				.addFilterBefore(new BearerExtractorFilter(), AnonymousAuthenticationFilter.class);

		return http.build();
		

	}
	

	@Bean
	public WebSecurityCustomizer webSecurityCustomizer() {
		return (web) -> web.ignoring().requestMatchers(new AntPathRequestMatcher("/resources/**"),
				new AntPathRequestMatcher("/static/**"), new AntPathRequestMatcher("/css/**"),
				new AntPathRequestMatcher("/js/**"), new AntPathRequestMatcher("/images/**"),
				new AntPathRequestMatcher("/webjars/**"));
	}
}