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
package com.minsait.onesait.platform.security.jwt.ri;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.actuate.audit.AuditEvent;
import org.springframework.boot.actuate.security.AbstractAuthorizationAuditListener;
import org.springframework.security.authorization.event.AuthorizationEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.security.web.FilterInvocation;
import org.springframework.stereotype.Component;

@Component
public class ExposeAttemptedPathAuthorizationAuditListener extends AbstractAuthorizationAuditListener {

	public static final String AUTHORIZATION_FAILURE = "AUTHORIZATION_FAILURE";

	@Override
	public void onApplicationEvent(AuthorizationEvent event) {
		if (event instanceof AuthorizationDeniedEvent) {
			onAuthorizationDeniedEvent((AuthorizationDeniedEvent) event);
		}
	}

	private void onAuthorizationDeniedEvent(AuthorizationDeniedEvent event) {
		final Map<String, Object> data = new HashMap<>();
		
		data.put("type", event.getClass().getName());
		data.put("message", event.getClass().getName());
		
		
		if (event.getSource() instanceof FilterInvocation) {
			final String requestUrl = ((FilterInvocation) event.getSource()).getRequestUrl();
			data.put("requestUrl", requestUrl);
		}
		if (event.getAuthentication().get().getDetails() != null) {
			data.put("details", event.getAuthentication().get().getDetails());
		}
		publish(new AuditEvent(event.getAuthentication().get().getName(), AUTHORIZATION_FAILURE, data));
	}
}