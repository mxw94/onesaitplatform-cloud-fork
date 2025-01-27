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
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CustomAuthenticationEntryPoint extends LoginUrlAuthenticationEntryPoint {

	public static final String BLOCK_PRIOR_LOGIN = "block_prior_login";
	public static final String BLOCK_PRIOR_LOGIN_PARAMS = "block_prior_login_params";

	public CustomAuthenticationEntryPoint(String loginFormUrl) {
		super(loginFormUrl);
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException, ServletException {

		if (request.getSession().getAttribute(BLOCK_PRIOR_LOGIN) == null) {
			request.getSession().setAttribute(BLOCK_PRIOR_LOGIN, request.getServletPath());
		}

		if (request.getParameterMap() != null && !request.getParameterMap().isEmpty()) {
			if (log.isDebugEnabled()) {
				log.debug("Request contains parameters, adding to redirect through session");
			}
			final HashMap<String, String[]> parameterMap = request.getParameterMap().entrySet().stream().collect(
					Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (prev, next) -> next, HashMap::new));
			request.getSession().setAttribute(BLOCK_PRIOR_LOGIN_PARAMS, parameterMap);

		}

		super.commence(request, response, authException);
	}

}
