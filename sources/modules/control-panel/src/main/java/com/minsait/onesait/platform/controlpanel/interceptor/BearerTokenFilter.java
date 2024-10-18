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
package com.minsait.onesait.platform.controlpanel.interceptor;

import java.io.IOException;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;

import com.minsait.onesait.platform.business.services.interceptor.InterceptorCommon;
import com.minsait.onesait.platform.multitenant.util.BeanUtil;
import com.minsait.onesait.platform.security.PlugableOauthAuthenticator;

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
public class BearerTokenFilter implements Filter {

	private PlugableOauthAuthenticator plugableOauthAuthenticator;

	public BearerTokenFilter() {
		try {
			plugableOauthAuthenticator = BeanUtil.getBean(PlugableOauthAuthenticator.class);
		} catch (final Exception e) {
			// NO-OP
		}
	}

	private void publish(ApplicationEvent event) {
		try {
			final ApplicationContext eventPublisher = BeanUtil.getContext();
			eventPublisher.publishEvent(event);
		} catch (final Exception e) {
			log.debug("No application event publisher found on Spring Context");
		}
	}

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		log.debug("Init BearerTokenFilter for REST authentication");

	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		final HttpServletRequest req = (HttpServletRequest) request;
		final HttpServletResponse resp = (HttpServletResponse) response;
		final String header = req.getHeader(HttpHeaders.AUTHORIZATION);
		// continue chain
		if (!StringUtils.hasText(header)
				|| (!header.toLowerCase().startsWith("bearer ") || header.toLowerCase().contains("null"))) {
			chain.doFilter(request, response);
			return;
		}
		final String token = header.split(" ")[1].trim();
		boolean hasSession = false;
		Authentication auth = null;

		try {
			hasSession = req.getSession(false) != null;
			if (hasSession) {
				InterceptorCommon.setPreviousAuthenticationOnSession(req.getSession(false));
			}
			log.debug("Detected Bearer token in request, loading autenthication");
			auth = loadAuthentication(token);
			if (auth == null) {
				log.error("Could not load oauth authentication, sending redirect with 401 code");
				resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				resp.setContentType("application/json;charset=UTF-8");
				resp.getWriter().write("{\"error\": \"Incorrect or Expired Authorization Header\"}");
				resp.getWriter().flush();
				resp.getWriter().close();
			} else {
				InterceptorCommon.setContexts(auth);
				if (log.isDebugEnabled()) {
					log.debug("Loaded authentication for user {}", auth.getName());
				}
				publish(new AuthenticationSuccessEvent(auth));
				chain.doFilter(request, response);
			}

		} catch (final Exception e) {
			log.error("Error", e);
			final BadCredentialsException bad = new BadCredentialsException("Could not obtain access token", e);
			publish(new AuthenticationFailureBadCredentialsEvent(auth, bad));
			resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			resp.setContentType("application/json;charset=UTF-8");
			resp.getWriter().write("{\"error\": \"Incorrect or Expired Authorization Header\"}");
			resp.getWriter().flush();
			resp.getWriter().close();
		} finally {
			log.debug("Clearing authentication contexts");
			if (hasSession) {
				InterceptorCommon.clearContexts(req.getSession(false));
			} else {
				if (req.getSession(false) != null) {
					req.getSession(false).invalidate();
				}
			}
		}
	}

	private Authentication loadAuthentication(String token) {
		if (plugableOauthAuthenticator != null) {
			return plugableOauthAuthenticator.loadFullAuthentication(token);
		} else {
//			return tokenServices.loadAuthentication((String) auth.getPrincipal());
			return null;
		}

	}

	@Override
	public void destroy() {
		log.debug("Destroying filter BearerTokenFilter");

	}
}
