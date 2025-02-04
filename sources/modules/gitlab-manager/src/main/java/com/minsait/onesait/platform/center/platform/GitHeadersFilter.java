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
package com.minsait.onesait.platform.center.platform;

import java.io.IOException;

import com.minsait.onesait.platform.center.git.cache.ThreadlocalStorage;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

public class GitHeadersFilter implements Filter {

	public static final String GIT_URL_HEADER = "X-Git-Url";
	public static final String GIT_TOKEN_HEADER = "X-Git-Token";

	public GitHeadersFilter() {

	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		if (((HttpServletRequest) request).getHeader(GIT_URL_HEADER) != null
				&& ((HttpServletRequest) request).getHeader(GIT_TOKEN_HEADER) != null) {
			ThreadlocalStorage.GIT_URL_HEADER.set(((HttpServletRequest) request).getHeader(GIT_URL_HEADER));
			ThreadlocalStorage.GIT_TOKEN_HEADER.set(((HttpServletRequest) request).getHeader(GIT_TOKEN_HEADER));
		}
		chain.doFilter(request, response);

		ThreadlocalStorage.GIT_URL_HEADER.remove();
		ThreadlocalStorage.GIT_TOKEN_HEADER.remove();
	}

}
