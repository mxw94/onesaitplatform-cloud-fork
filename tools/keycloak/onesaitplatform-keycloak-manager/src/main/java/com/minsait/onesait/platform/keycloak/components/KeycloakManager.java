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
package com.minsait.onesait.platform.keycloak.components;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

import org.keycloak.representations.idm.RealmRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.minsait.onesait.platform.keycloak.service.KeycloakService;
import com.minsait.onesait.platform.keycloak.service.OnesaitPlatformService;
import com.minsait.onesait.platform.keycloak.service.model.Realm;

import lombok.extern.slf4j.Slf4j;

@Component
@EnableScheduling
@Slf4j
public class KeycloakManager {
	private static final String MASTER = "master";
	@Autowired
	private KeycloakService keycloakService;
	@Autowired
	private OnesaitPlatformService onesaitPlatformService;

	private Map<String, String> tokens = new HashMap<>();

	@PostConstruct
	public void checkInit() {

	}

	private void fetchVerticalTokens() {
		tokens = onesaitPlatformService.getVerticalTokens();
	}

	private void createDefaultsMaster() {
		keycloakService.createRolesOnRealm(MASTER);
		keycloakService.addStorageProviderToMaster();
	}

	private void synchronizeKeycloakRealms() {
		final List<String> verticals = onesaitPlatformService.getPlatformVerticals();
		final List<RealmRepresentation> realms = keycloakService.getKeycloakRealms();
		final List<String> missingRealms = verticals.stream()
				.filter(v -> !realms.stream().map(RealmRepresentation::getId).collect(Collectors.toList()).contains(v))
				.collect(Collectors.toList());
		if (!CollectionUtils.isEmpty(missingRealms)) {
			missingRealms.forEach(r -> keycloakService.createRealm(r));
		}
		keycloakService.getKeycloakRealms().stream().filter(rr -> !rr.getId().equals(MASTER))
				.forEach(r -> keycloakService.checkRealmAdminRolesComposite(r.getRealm()));
		synchronizeKeycloakClients(verticals);
		keycloakService.removeDefaultSecurityHeaders();
	}

	private void synchronizeKeycloakClients(List<String> verticals) {
		verticals.forEach(v -> {
			final List<Realm> onesaitRealms = onesaitPlatformService.getPlatformRealms(getTokenForVertical(v));
			keycloakService.createClientsOnRealm(onesaitRealms, v);
		});
	}

	public void createKeycloakRealm(String name) {
		keycloakService.createRealm(name);
	}

	public void createClientOnRealm(String realm, String client) {
		final Realm r = onesaitPlatformService.getPlatformRealm(client, getTokenForVertical(realm));
		if (r != null) {
			keycloakService.createClientsOnRealm(Collections.singletonList(r), realm);
		} else {
			log.warn("Tried to create client {} on Keycloak realm {}, but no onesait platform realm found for {}",
					client, realm, client);
		}
	}

	public void deleteClientOnRealm(String realm, String client) {
		keycloakService.deleteClientOnRealm(realm, client);
	}

	public void updateClientOnRealm(String realm, String client) {
		final Realm r = onesaitPlatformService.getPlatformRealm(client, getTokenForVertical(realm));
		if (r != null) {
			keycloakService.updateClientOnRealm(realm, r);
		} else {
			log.warn("Tried to update client {} on Keycloak realm {}, but no onesait platform realm found for {}",
					client, realm, client);
		}
	}

	private String getTokenForVertical(String vertical) {
		if (tokens.get(vertical) == null) {
			fetchVerticalTokens();
		}
		return tokens.get(vertical);
	}

	@Scheduled(fixedRate = 6000000)
	private void synchronize() {
		fetchVerticalTokens();
		createDefaultsMaster();
		synchronizeKeycloakRealms();
	}
}
