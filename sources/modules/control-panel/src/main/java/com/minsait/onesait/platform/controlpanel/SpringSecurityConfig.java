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
package com.minsait.onesait.platform.controlpanel;

import java.io.IOException;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import com.minsait.onesait.platform.controlpanel.security.CustomAuthenticationEntryPoint;
import com.minsait.onesait.platform.controlpanel.security.xss.XSSFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class SpringSecurityConfig {

	public static final String LOGIN_STR = "/login";
	public static final String BLOCK_PRIOR_LOGIN = "block_prior_login";
	public static final String INVALIDATE_SESSION_FORCED = "INVALIDATE_SESSION_FORCED";
	public static final String ANONYMOUS = "ANONYMOUS";
	public static final String BLOCK_PRIOR_LOGIN_PARAMS = "block_prior_login_params";

	@Value("${onesaitplatform.authentication.provider}")
	private String authProvider;
	@Value("${onesaitplatform.authentication.X509.enabled:false}")
	private boolean x509Enabled;
	@Value("${server.port}")
	private int samlServerPort;
	@Value("${oauth2.client.processingUri:}")
	private String processingUriOauth;

	@Value("${onesaitplatform.authentication.oauth.enabled:false}")
	private boolean oauthLogin;

	@Value("${csrf.enable}")
	private boolean csrfOn;

	@Bean
	public FilterRegistrationBean<CorsFilter> corsFilterOauth(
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

	// cannot be processed by SessionResgistryImpl without this bean
	@Bean
	public ServletListenerRegistrationBean<HttpSessionEventPublisher> httpSessionEventPublisher() {
		return new ServletListenerRegistrationBean<HttpSessionEventPublisher>(new HttpSessionEventPublisher());
	}

	@Bean
	public FilterRegistrationBean<OncePerRequestFilter> sameOriginConfigurationFilter(
			@Value("${onesaitplatform.secure.x-frame-options:true}") boolean xFrameOptions) {
		final FilterRegistrationBean<OncePerRequestFilter> registration = new FilterRegistrationBean<>();
		registration.setFilter(new OncePerRequestFilter() {

			@Override
			protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
					FilterChain filterChain) throws ServletException, IOException {
				if (xFrameOptions) {
					response.setHeader("X-Frame-Options", "SAMEORIGIN");
				}
				filterChain.doFilter(request, response);
			}

			@Override
			protected boolean shouldNotFilter(HttpServletRequest request) {
				final String path = request.getServletPath();

				return path.startsWith("/dashboards/env/") || path.startsWith("/dashboards/model/")
						|| path.startsWith("/dashboards/editfulliframe/") || path.startsWith("/dashboards/viewiframe/")
						|| path.startsWith("/dashboards/view/") || path.startsWith("/static/")
						|| path.startsWith("/gadgets/getGadgetMeasuresByGadgetId")
						|| path.startsWith("/gadgets/updateiframe/") || path.startsWith("/gadgets/createiframe/")
						|| path.startsWith("/gadgets/getGadgetConfigById/")
						|| path.startsWith("/datasources/getDatasourceById/") || path.startsWith("/viewers/view/")
						|| path.startsWith("/viewers/viewiframe/") || path.startsWith("/datamodelsjsonld/")
						|| path.startsWith("/datalabeling/") || path.startsWith("/datalabeling/ui")
						|| path.startsWith("/dlabeling/") || path.startsWith("/dlabeling/projects");
			}
		});
		registration.addUrlPatterns("/*");
		registration.setName("xFrameOptionsFilter");
		registration.setOrder(Ordered.LOWEST_PRECEDENCE);
		return registration;
	}

//	@Bean
//	public NoOpPasswordEncoder noopPasswordEncoder() {
//		return (NoOpPasswordEncoder) NoOpPasswordEncoder.getInstance();
//	}

	@Bean
	public FilterRegistrationBean<XSSFilter> xssPreventFilter() {
		final FilterRegistrationBean<XSSFilter> registrationBean = new FilterRegistrationBean<>();

		registrationBean.setFilter(new XSSFilter());
		registrationBean.addUrlPatterns("/*");

		return registrationBean;
	}

	@Bean
	public ServletContextInitializer servletContextInitializer(
			@Value("${onesaitplatform.secure.cookie}") boolean secure) {
		return servletContext -> {
			servletContext.getSessionCookieConfig().setSecure(secure);
			servletContext.getSessionCookieConfig().setHttpOnly(true);
		};
	}

	@Bean
	@ConditionalOnMissingBean(value = AuthenticationEntryPoint.class)
	public AuthenticationEntryPoint customAuthenticationEntryPoint() {
		return new CustomAuthenticationEntryPoint(oauthLogin ? processingUriOauth : LOGIN_STR);
	}

}
