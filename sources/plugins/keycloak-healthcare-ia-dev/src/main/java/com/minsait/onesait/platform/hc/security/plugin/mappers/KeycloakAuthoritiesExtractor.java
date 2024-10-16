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
package com.minsait.onesait.platform.hc.security.plugin.mappers;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.hc.security.plugin.model.UserClaims;
import com.nimbusds.jwt.JWTClaimsSet;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class KeycloakAuthoritiesExtractor implements GrantedAuthoritiesMapper {

	private static final String DEFAULT_ROLE = "ROLE_USER";

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private static final Map<String, Integer> ROLE_PRIORITY;

	private final String mappingsDir = System.getenv("ROLE_MAP_DIR") == null ? "/tmp/roles/mappings.json"
			: System.getenv("ROLE_MAP_DIR");

	static {
		final Map<String, Integer> aMap = new HashMap<>();
		aMap.put("ROLE_ADMINISTRATOR", 1);
		aMap.put("ROLE_DATASCIENTIST", 2);
		aMap.put("ROLE_DEVELOPER", 3);
		aMap.put("ROLE_USER", 4);
		ROLE_PRIORITY = Collections.unmodifiableMap(aMap);
	}

	public List<GrantedAuthority> extractAuthorities(Map<String, Object> map) {
		return AuthorityUtils.createAuthorityList(extractRole(map));
	}

	@Override
	public Collection<? extends GrantedAuthority> mapAuthorities(Collection<? extends GrantedAuthority> authorities) {
		return authorities;
	}

	public String extractRole(Map<String, Object> map) {
		try {
			final UserClaims claims = MAPPER.convertValue(map, UserClaims.class);
			if (claims.getRealmAccess() != null && claims.getRealmAccess().getRoles() != null) {
				return getMostElevatedRole(claims.getRealmAccess().getRoles());
			} else {
				return null;
			}
		} catch (final Exception e) {
			// TO-DO no authentication
			return null;
		}
	}

	public String extractRole(JWTClaimsSet claimsSet) {
		return extractRole(claimsSet.getClaims());

	}

	private String getMostElevatedRole(List<String> roles) {
		return roles.stream().map(r -> {
			final String role = getRoleMappingsFromDisk().get(r);
			return role;
		}).filter(Objects::nonNull).sorted((o1, o2) -> Integer.compare(ROLE_PRIORITY.get(o1), ROLE_PRIORITY.get(o2)))
				.findFirst().orElse(null);
	}

	private Map<String, String> getRoleMappingsFromDisk() {

		try {
			return MAPPER.readValue(new File(mappingsDir), new TypeReference<HashMap<String, String>>() {
			});
		} catch (final Exception e) {
			log.error("Error parsing ROLE Map", e);
			throw new RuntimeException("Error parsing ROLE Map", e);
		}
	}

}
