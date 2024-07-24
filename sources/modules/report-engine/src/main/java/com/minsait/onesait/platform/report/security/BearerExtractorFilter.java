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

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;

import com.minsait.onesait.platform.config.model.security.UserPrincipal;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.util.BeanUtil;
import com.minsait.onesait.platform.security.PlugableOauthAuthenticator;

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

	private PlugableOauthAuthenticator authenticationSuccessProcessor;

	public BearerExtractorFilter() {
		try {
			authenticationSuccessProcessor = BeanUtil.getBean(PlugableOauthAuthenticator.class);
		} catch (final Exception e) {
			// NO-OP
		}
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
		if (auth != null) {
			MultitenancyContextHolder.setVerticalSchema(((UserPrincipal) auth.getPrincipal()).getVerticalSchema());
			MultitenancyContextHolder.setTenantName(((UserPrincipal) auth.getPrincipal()).getTenant());
		}
		chain.doFilter(request, response);
		clearContexts();

	}

	private Authentication loadAuthentication(String token) {
		if (authenticationSuccessProcessor != null) {
			return authenticationSuccessProcessor.loadFullAuthentication(token);
		} else {
			// TO-DO oauth base
			return null;
		}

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
		setMultitenantContext(auth);
	}

	private void clearContexts() {
		clearMultitenantContext();
//		SecurityContextHolder.getContext().setAuthentication(null);
		SecurityContextHolder.clearContext();
	}

	private void setMultitenantContext(Authentication auth) {
		MultitenancyContextHolder.setVerticalSchema(((UserPrincipal) auth.getPrincipal()).getVerticalSchema());
		MultitenancyContextHolder.setTenantName(((UserPrincipal) auth.getPrincipal()).getTenant());
	}

	private void clearMultitenantContext() {
		MultitenancyContextHolder.clear();
	}
}
