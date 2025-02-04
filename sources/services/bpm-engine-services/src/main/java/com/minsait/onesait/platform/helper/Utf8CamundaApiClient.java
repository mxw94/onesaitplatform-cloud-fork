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
package com.minsait.onesait.platform.helper;

import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;

import org.camunda.community.rest.client.invoker.ApiClient;
import org.camunda.community.rest.client.invoker.ApiException;
import org.camunda.community.rest.client.invoker.Configuration;
import org.camunda.community.rest.client.invoker.Pair;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;

@Primary
@Component
public class Utf8CamundaApiClient extends ApiClient {

	@Override
	public <T> T invokeAPI(String path,
			String method,
			List<Pair> queryParams,
			List<Pair> collectionQueryParams,
			String urlQueryDeepObject,
			Object body,
			Map<String, String> headerParams,
			Map<String, String> cookieParams,
			Map<String, Object> formParams,
			String accept,
			String contentType,
			String[] authNames,
			TypeReference<T> returnType) throws ApiException {
		if ("application/json".equals(contentType)) {
			contentType = "application/json;charset=utf-8";
		}

		return super.invokeAPI(path, method, queryParams, collectionQueryParams, urlQueryDeepObject, body, headerParams,
				cookieParams, formParams, accept, contentType, authNames, returnType);
	}

	@PostConstruct
	public void initMe() {
		Configuration.setDefaultApiClient(this);
	}

}
