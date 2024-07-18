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
package com.minsait.onesait.platform.bpm.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import com.minsait.onesait.platform.bpm.services.BPMUserManagementService;
import com.minsait.onesait.platform.config.model.security.UserPrincipal;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.util.BeanUtil;
import com.minsait.onesait.platform.security.PlugableOauthAuthenticator;
import com.minsait.onesait.platform.security.ri.ConfigDBDetailsService;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BearerAuthenticationFilter implements Filter {

	private static final String X_OP_APIKEY = "X-OP-APIKey";

	private final ConfigDBDetailsService detailsService;
	private PlugableOauthAuthenticator plugableOauthAuthenticator;
	private BPMUserManagementService userService;

	public BearerAuthenticationFilter() {
		detailsService = BeanUtil.getBean(ConfigDBDetailsService.class);
		try {
			userService = BeanUtil.getBean(BPMUserManagementService.class);
			plugableOauthAuthenticator = BeanUtil.getBean(PlugableOauthAuthenticator.class);
		} catch (final Exception e) {
			// NO-OP
		}
	}

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		// nothing

	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		final HttpServletResponse resp = (HttpServletResponse) response;
		if (((HttpServletRequest) request).getHeader(HttpHeaders.AUTHORIZATION) != null) {
			final String header = ((HttpServletRequest) request).getHeader(HttpHeaders.AUTHORIZATION);
			// continue chain
			if (!header.toLowerCase().startsWith("bearer ")) {
				chain.doFilter(request, response);
				return;
			}
			final String token = header.split(" ")[1].trim();
			final Authentication auth = loadAuthentication(token);

			if (auth == null) {
				resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				resp.setContentType("application/json;charset=UTF-8");
				resp.getWriter().write("{\"error\": \"Incorrect or Expired Authorization Header\"}");
				resp.getWriter().flush();
				resp.getWriter().close();
			} else {
				setContexts(auth);
				chain.doFilter(request, response);
				clearContexts();
			}

		} else if (((HttpServletRequest) request).getHeader(X_OP_APIKEY) != null) {
			final String token = ((HttpServletRequest) request).getHeader(X_OP_APIKEY);
			final UserDetails details = detailsService.loadUserByUserToken(token);
			final Authentication auth = new UsernamePasswordAuthenticationToken(details, details.getPassword(),
					details.getAuthorities());
			setContexts(auth);
			chain.doFilter(request, response);
			clearContexts();
		} else if (((HttpServletRequest) request).getServletPath().contains("engine-rest")) {
			resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			resp.setContentType("application/json;charset=UTF-8");
			resp.getWriter().write("{\"error\": \"Unauthorized\"}");
			resp.getWriter().flush();
			resp.getWriter().close();
		} else {
			chain.doFilter(request, response);
		}
	}

	@Override
	public void destroy() {
		// nothing

	}

	private Authentication loadAuthentication(String token) {
		if (plugableOauthAuthenticator != null) {
			return plugableOauthAuthenticator.loadFullAuthentication(token);
		} else {
			// TO-DO oauth server
			return null;
		}

	}

	private void setContexts(Authentication auth) {
		SecurityContextHolder.getContext().setAuthentication(auth);
		setMultitenantContext(auth);
	}

	private void clearContexts() {
		clearMultitenantContext();
		SecurityContextHolder.clearContext();
	}

	private void setMultitenantContext(Authentication auth) {
		if (!userService.userExistsInDB(auth.getName())) {
			userService.createUser(auth);
		} else {
			final List<String> auths = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
					.map(g -> g.getAuthority()).toList();
			if (log.isDebugEnabled()) {
				log.debug("BearerAuthenticationFilter -> auths are: {} for user {}", String.join(";", auths),
						auth.getName());
			}
			userService.updateGroups(auth.getName(), auths);
		}
		MultitenancyContextHolder.setVerticalSchema(((UserPrincipal) auth.getPrincipal()).getVerticalSchema());
		MultitenancyContextHolder.setTenantName(((UserPrincipal) auth.getPrincipal()).getTenant());
		userService.createTenants(auth);
	}

	private void clearMultitenantContext() {
		MultitenancyContextHolder.clear();
	}
}
