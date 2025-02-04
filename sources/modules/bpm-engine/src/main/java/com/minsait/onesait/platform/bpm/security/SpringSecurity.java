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
package com.minsait.onesait.platform.bpm.security;

import java.io.IOException;
import java.util.Collections;

import org.camunda.bpm.engine.ProcessEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.ExceptionTranslationFilter;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.context.request.RequestContextListener;

import com.minsait.onesait.platform.bpm.security.camunda.ContainerBasedAuthenticationFilter;
import com.minsait.onesait.platform.multitenant.config.repository.MasterUserRepository;
import com.minsait.onesait.platform.multitenant.util.VerticalResolver;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

@Configuration
@Order(SecurityProperties.BASIC_AUTH_ORDER - 15)
public class SpringSecurity {
	private static final String AUTHENTICATION_PROVIDER_CLASS = "com.minsait.onesait.platform.bpm.security.SpringSecurityAuthenticationProvider";
	private static final String CSRF_PREVENTION_FILTER = "CsrfPreventionFilter";

	@Autowired
	private SuccessHandler successHandler;
	@Autowired
	private LogoutSuccessHandler logoutSuccessHandler;
	@Autowired
	private UserDetailsService userDetailsService;
	@Autowired
	private ProcessEngine processEngine;
	@Autowired(required = false)
	private OAuth2UserService<OAuth2UserRequest, OAuth2User> oauth2UserService;
	@Autowired(required = false)
	private GrantedAuthoritiesMapper grantedAuthoritiesMapper;
	@Autowired
	private VerticalResolver tenantDBResolver;
	@Autowired
	private MasterUserRepository masterUserRepository;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(c -> c.disable());
		http.authorizeHttpRequests(a -> {
			a.requestMatchers(new AntPathRequestMatcher("/actuator/**"), new AntPathRequestMatcher("/login/**"),
					new AntPathRequestMatcher("/oauth2/**"), new AntPathRequestMatcher("/logout")).permitAll()
					.anyRequest().authenticated();
		});
		http.exceptionHandling(e -> e.authenticationEntryPoint(
				new LoginUrlAuthenticationEntryPoint("/oauth2/authorization/onesaitplatform")));
		http.oauth2Login(o -> {
			o.userInfoEndpoint(ui -> {
				ui.userService(oauth2UserService);
				ui.userAuthoritiesMapper(grantedAuthoritiesMapper);
			});
			o.successHandler(successHandler);
		});

		http.addFilterBefore(new AnchorURLReplacementFilter(), ExceptionTranslationFilter.class);
		http.addFilterBefore(new BearerAuthenticationFilter(), BasicAuthenticationFilter.class);
		http.logout(l -> l.logoutSuccessHandler(logoutSuccessHandler).permitAll());

		return http.build();
	}

	@Bean
	public FilterRegistrationBean<ContainerBasedAuthenticationFilter> containerBasedAuthenticationFilter() {

		final FilterRegistrationBean<ContainerBasedAuthenticationFilter> filterRegistration = new FilterRegistrationBean<>();
		filterRegistration.setFilter(new ContainerBasedAuthenticationFilter(userDetailsService, tenantDBResolver,
				masterUserRepository, processEngine));
		filterRegistration
				.setInitParameters(Collections.singletonMap("authentication-provider", AUTHENTICATION_PROVIDER_CLASS));
		filterRegistration.setOrder(101); // make sure the filter is registered after the Spring Security Filter Chain
		filterRegistration.addUrlPatterns("/camunda/*");
		return filterRegistration;
	}

	@Bean
	public RequestContextListener requestContextListener() {
		return new RequestContextListener();
	}

	@Bean
	public ServletContextInitializer csrfOverwrite() {

		return servletContext -> servletContext.addFilter(CSRF_PREVENTION_FILTER, new Filter() {

			@Override
			public void init(FilterConfig filterConfig) throws ServletException {

			}

			@Override
			public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
					throws IOException, ServletException {
				chain.doFilter(request, response);

			}

			@Override
			public void destroy() {

			}
		});
	}

	@Bean
	public FilterRegistrationBean<StatelessUserAuthenticationFilter> statelessUserAuthenticationFilter(
			ProcessEngine processEngine) {
		final FilterRegistrationBean<StatelessUserAuthenticationFilter> filterRegistration = new FilterRegistrationBean<>();
		filterRegistration.setFilter(new StatelessUserAuthenticationFilter(processEngine.getIdentityService()));
		filterRegistration.setOrder(102);
		filterRegistration.addUrlPatterns("/engine-rest/*");
		return filterRegistration;
	}

}