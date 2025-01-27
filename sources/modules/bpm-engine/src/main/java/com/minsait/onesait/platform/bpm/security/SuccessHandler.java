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

import static com.minsait.onesait.platform.bpm.security.CustomAuthenticationEntryPoint.BLOCK_PRIOR_LOGIN;
import static com.minsait.onesait.platform.bpm.security.CustomAuthenticationEntryPoint.BLOCK_PRIOR_LOGIN_PARAMS;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.net.URLEncodedUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.minsait.onesait.platform.bpm.services.BPMUserManagementService;
import com.minsait.onesait.platform.config.model.security.UserPrincipal;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.security.PlugableOauthAuthenticator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SuccessHandler implements AuthenticationSuccessHandler {

	@Value("${server.servlet.contextPath:/}")
	private String contextPath;
	@Autowired
	private BPMUserManagementService userService;
	@Autowired(required = false)
	private PlugableOauthAuthenticator plugableOauthAuthenticator;

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
		final String loggedUserId = authentication.getName();
		// Set vertical + tenant as it comes from Oauth processing filter

		if (plugableOauthAuthenticator != null) {
			plugableOauthAuthenticator.postProcessAuthentication(authentication);
			final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			MultitenancyContextHolder.setVerticalSchema(((UserPrincipal) auth.getPrincipal()).getVerticalSchema());
			MultitenancyContextHolder.setTenantName(((UserPrincipal) auth.getPrincipal()).getTenant());

		}

		if (!userService.userExistsInDB(loggedUserId)) {
			userService.createUser(authentication);
		} else {
			final List<String> auths = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
					.map(g -> g.getAuthority()).toList();
			if (log.isDebugEnabled()) {
				log.debug("SuccessHandler -> auths are: {} for user {}", String.join(";", auths), loggedUserId);
				userService.updateGroups(loggedUserId, auths);
			}
		}
		userService.createTenants(authentication);
		MultitenancyContextHolder.clear();
		final String redirectUrl = (String) request.getSession().getAttribute(BLOCK_PRIOR_LOGIN);

		if (redirectUrl != null) {
			// we do not forget to clean this attribute from session
			request.getSession().removeAttribute(BLOCK_PRIOR_LOGIN);
			// then we redirect
			response.sendRedirect(request.getContextPath() + redirectUrl.replace(contextPath, "")
					.concat(getEncodedParametersFromPreviousRequest(request.getSession())));

		} else {
			response.sendRedirect(contextPath);
		}

	}

	@SuppressWarnings("unchecked")
	private String getEncodedParametersFromPreviousRequest(HttpSession session) {
		try {
			log.debug("Retrieving parameters from request to session");
			final Map<String, String[]> params = (Map<String, String[]>) session.getAttribute(BLOCK_PRIOR_LOGIN_PARAMS);
			if (params.isEmpty()) {
				log.debug("No params retrieved from request to session");
				return "";
			}

			final String serializedParams = "?" + URLEncodedUtils.format(params.entrySet().stream()
					.map(e -> new BasicNameValuePair(e.getKey(), e.getValue()[0])).collect(Collectors.toList()),
					StandardCharsets.UTF_8);
			if (log.isDebugEnabled()) {
				log.debug("Retrieved parameters from request to session: {}", serializedParams);
			}
			return serializedParams;
		} catch (final Exception e) {
			log.debug("Could not retrieve params from session");
			return "";
		}
	}

}
