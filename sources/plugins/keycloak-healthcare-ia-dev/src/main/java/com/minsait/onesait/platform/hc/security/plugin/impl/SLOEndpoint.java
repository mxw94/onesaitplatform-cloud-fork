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
package com.minsait.onesait.platform.hc.security.plugin.impl;

import java.util.Objects;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.minsait.onesait.platform.hc.security.plugin.model.KeycloakOauth2User;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/slo")
@Slf4j
public class SLOEndpoint {

	private static final String SID = "sid";
	@Autowired(required = false)
	private SessionRegistry sessionRegistry;

	@RequestMapping(method = { RequestMethod.GET, RequestMethod.POST })
	public ResponseEntity<Void> slo(@RequestParam("logout_token") String logoutToken) {
		try {
			log.info("Processing backchannel logout");
			final SignedJWT signedJWT = SignedJWT.parse(logoutToken);
			final JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
			final String sid = claims.getStringClaim(SID);
			removeMatchingSIDSessions(sid);
		} catch (final Exception e) {
			log.error("Error on backchanell logout", e);
		}
		return ResponseEntity.ok().build();
	}

	private void removeMatchingSIDSessions(String sid) {
		final Stream<Object> principals = sessionRegistry.getAllPrincipals().stream()
				.filter(p -> p instanceof KeycloakOauth2User).map(p -> {
					final JWTClaimsSet claims = getClaims(((KeycloakOauth2User) p).getAccessToken());
					try {
						if (claims != null && sid.equals(claims.getStringClaim(SID))) {
							return p;
						}
					} catch (final Exception e) {
						// NO-OP
					}
					return null;
				}).filter(Objects::nonNull);
		principals.forEach(p -> {
			sessionRegistry.getAllSessions(p, false)
					.forEach(s -> sessionRegistry.getSessionInformation(s.getSessionId()).expireNow());
		});

	}

	private JWTClaimsSet getClaims(String token) {
		try {
			final SignedJWT signedJWT = SignedJWT.parse(token);
			return signedJWT.getJWTClaimsSet();
		} catch (final Exception e) {
			log.error("Error on get claims", e);
			return null;
		}
	}

}
