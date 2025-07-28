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
package com.minsait.onesait.platform.serverless.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;

import com.minsait.onesait.platform.security.PlugableOauthAuthenticator;
import com.minsait.onesait.platform.serverless.exception.UserNotFoundException;
import com.minsait.onesait.platform.serverless.model.User;
import com.minsait.onesait.platform.serverless.service.UserService;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BearerExtractorFilter implements Filter {

	private final PlugableOauthAuthenticator plugableOauthAuthenticator;

	private final UserService userService;

	public BearerExtractorFilter(PlugableOauthAuthenticator plugableOauthAuthenticator, UserService userService) {

		this.plugableOauthAuthenticator = plugableOauthAuthenticator;
		this.userService = userService;

	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		final String header = ((HttpServletRequest) request).getHeader(HttpHeaders.AUTHORIZATION);
		// continue chain
		if (!StringUtils.hasText(header) || !header.toLowerCase().startsWith("bearer ")) {
			chain.doFilter(request, response);
			return;
		}
		final String token = header.split(" ")[1].trim();
		final Authentication auth = loadAuthentication(token);
		setContexts(auth);
		chain.doFilter(request, response);
		clearContexts();
	}

	private Authentication loadAuthentication(String token) {
		final Authentication auth = plugableOauthAuthenticator.loadFullAuthentication(token);
		if (auth != null) {
			createUser(auth.getName());
		}
		return auth;
	}

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		log.debug("Initializing Bearer extractor filter");
	}

	@Override
	public void destroy() {
		log.debug("Destroying Bearer extractor filter");
	}

	private void setContexts(Authentication auth) {
		SecurityContextHolder.getContext().setAuthentication(auth);
	}

	private void clearContexts() {
//		SecurityContextHolder.getContext().setAuthentication(null);
		SecurityContextHolder.clearContext();
	}

	private void createUser(String userId) {
		try {
			userService.getUser(userId);
		} catch (final UserNotFoundException e) {
			log.debug("User {} not found, creating local reference...");
			final User user = new User();
			user.setUserId(userId);
			userService.create(user);
		}
	}

}
