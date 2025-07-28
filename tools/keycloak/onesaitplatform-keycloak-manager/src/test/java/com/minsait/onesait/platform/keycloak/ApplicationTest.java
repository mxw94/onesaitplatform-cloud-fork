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
package com.minsait.onesait.platform.keycloak;

import java.util.List;

import org.keycloak.representations.idm.RealmRepresentation;
import org.springframework.beans.factory.annotation.Autowired;

import com.minsait.onesait.platform.keycloak.service.KeycloakService;
import com.minsait.onesait.platform.keycloak.service.OnesaitPlatformService;

import lombok.extern.slf4j.Slf4j;

//@RunWith(SpringRunner.class)
//@SpringBootTest
@Slf4j
public class ApplicationTest {
	@Autowired
	private KeycloakService keycloakService;
	@Autowired
	private OnesaitPlatformService opService;

	// @Test
	public void fetchRealmsFromKeycloakAndVerticalsOP() {
		final List<RealmRepresentation> keycloakRealms = keycloakService.getKeycloakRealms();
		final List<String> verticals = opService.getPlatformVerticals();
		keycloakRealms.forEach(r -> log.info("Keycloak realm {}", r.getId()));
		verticals.forEach(v -> log.info("vertical {}", v));
	}

}
