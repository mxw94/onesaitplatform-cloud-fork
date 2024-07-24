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
package com.minsait.onesait.platform.api.config;

import java.security.Principal;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import com.minsait.onesait.platform.security.PlugableOauthAuthenticator;

@ConditionalOnMissingBean(PlugableOauthAuthenticator.class)
@Configuration
@RestController
public class OAuth2ResourceServerConfig {

	@Bean
	public FilterRegistrationBean<CorsFilter> corsFilterWeb(
			@Value("${onesaitplatform.secure.cors:*}") String allowedURLs) {
		final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		final CorsConfiguration config = new CorsConfiguration();
		config.setAllowCredentials(true);
		config.setAllowedOriginPatterns(Arrays.asList(allowedURLs.split(",")));
		config.addAllowedHeader("*");
		config.addAllowedMethod("*");
		source.registerCorsConfiguration("/**", config);
		final FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
		bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
		return bean;
	}

//	@Autowired
//	private TokenStore tokenStore;

	@RequestMapping("/user")
	public Principal user(Principal user) {
		return user;
	}

//	@Override
//	public void configure(HttpSecurity http) throws Exception {
//		http.authorizeRequests()
//		.requestMatchers(new AntPathRequestMatcher("/oauth-api/"), new AntPathRequestMatcher("/oauth-api/**"), new AntPathRequestMatcher("/user/"), new AntPathRequestMatcher("/user/**"))
//		.authenticated();
//		http.headers().frameOptions().disable();
//	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.headers(h -> {
			h.frameOptions(f -> {
				f.disable();
			});
		});
		http.cors(c -> {
			c.disable();
		});
		http.authorizeHttpRequests(a -> {
			a.requestMatchers(new AntPathRequestMatcher("/oauth-api/"), new AntPathRequestMatcher("/oauth-api/**"),
					new AntPathRequestMatcher("/user/"), new AntPathRequestMatcher("/user/**")).authenticated()
					.anyRequest().permitAll();
		});
		http.csrf(c -> {
			c.disable();
		});
		return http.build();

	}

}
