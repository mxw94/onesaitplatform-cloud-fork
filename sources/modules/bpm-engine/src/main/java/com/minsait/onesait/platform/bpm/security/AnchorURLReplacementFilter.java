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

import java.io.IOException;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AnchorURLReplacementFilter extends OncePerRequestFilter {

	private static final String ROUTE_ANCHOR = "$route";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		final Object auth = SecurityContextHolder.getContext().getAuthentication();
		final String url = request.getRequestURI();
		if (url.contains(ROUTE_ANCHOR)) {
			if (auth == null || auth instanceof AnonymousAuthenticationToken) {
				request.getSession().setAttribute(BLOCK_PRIOR_LOGIN, url.replace(ROUTE_ANCHOR, "#"));
				filterChain.doFilter(request, response);
			} else {
				response.sendRedirect(url.replace(ROUTE_ANCHOR, "#"));
			}
		} else {
			filterChain.doFilter(request, response);
		}

	}

}
