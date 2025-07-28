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
package com.minsait.onesait.platform.monitoring.configs;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import com.minsait.onesait.platform.monitoring.filter.OperationsLoginFilter;
import com.minsait.onesait.platform.security.PlugableOauthAuthenticator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
//@EnableSpringHttpSession
@EnableWebSecurity
public class WebSecurityConfig {

	@Autowired
	private AuthenticationProvider customProvider;
	@Autowired(required = false)
	private PlugableOauthAuthenticator plugableOauthAuthenticator;
	@Autowired(required = false)
	private OAuth2UserService<OAuth2UserRequest, OAuth2User> oauth2UserService;
	@Autowired(required = false)
	private GrantedAuthoritiesMapper grantedAuthoritiesMapper;

	@Bean
	protected SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.formLogin(l -> {
			l.loginPage("/login.html").loginProcessingUrl("/login").successHandler(new SecurityHandler()).permitAll();
		});
		http.csrf(c -> c.disable());
		http.logout();
		http.authorizeHttpRequests(r -> {
			r.requestMatchers(new AntPathRequestMatcher("/login**"), new AntPathRequestMatcher("/**/*.js"),
					new AntPathRequestMatcher("/**/*.css"), new AntPathRequestMatcher("/img/**"),
					new AntPathRequestMatcher("/third-party/**"), new AntPathRequestMatcher("/assets/**"),new AntPathRequestMatcher("/actuator/**")).permitAll();
		});

		http.authorizeHttpRequests(r -> {
			r.requestMatchers(new AntPathRequestMatcher("/**")).authenticated();
		});
		http.headers(h -> {
			h.frameOptions(f -> f.disable());
		});
		http.httpBasic();

		http.oauth2Login(o -> {
			o.userInfoEndpoint(ui -> {
				ui.userService(oauth2UserService);
				ui.userAuthoritiesMapper(grantedAuthoritiesMapper);
			});
		});
		http.authenticationProvider(customProvider);
//		http.addFilterBefore(ssoFilter(), BasicAuthenticationFilter.class)
		http.addFilterBefore(new OperationsLoginFilter(plugableOauthAuthenticator),
				AnonymousAuthenticationFilter.class);
		return http.build();

	}

	class SecurityHandler implements AuthenticationSuccessHandler {

		@Override
		public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
				Authentication authentication) throws IOException, ServletException {
			response.sendRedirect(request.getContextPath());

		}
	}

	@Bean
	public ServletContextInitializer servletContextInitializer(
			@Value("${onesaitplatform.secure.cookie}") boolean secure) {
		return servletContext -> {
			servletContext.getSessionCookieConfig().setSecure(secure);
			servletContext.getSessionCookieConfig().setHttpOnly(true);
		};
	}

	// @Bean
	// public MapSessionRepository sessionRepository() {
	// return new MapSessionRepository(new ConcurrentHashMap<>());
	// }
	//
	// @Bean
	// public CookieSerializer
	// cookieSerializer(@Value("${onesaitplatform.secure.cookie}") boolean secure) {
	// final DefaultCookieSerializer serializer = new DefaultCookieSerializer();
	// if (secure) {
	// serializer.setSameSite("None");
	// }
	// serializer.setUseHttpOnlyCookie(true);
	// serializer.setUseSecureCookie(secure);
	// return serializer;
	// }

}
