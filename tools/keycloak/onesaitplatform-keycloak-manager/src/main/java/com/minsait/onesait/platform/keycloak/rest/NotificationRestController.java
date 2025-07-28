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
package com.minsait.onesait.platform.keycloak.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minsait.onesait.platform.keycloak.components.KeycloakManager;
import com.minsait.onesait.platform.keycloak.service.model.AdviceNotification;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("api")
@Slf4j
public class NotificationRestController {

	@Autowired
	private KeycloakManager keycloakManager;

	@PostMapping("notification")
	public ResponseEntity<String> notification(@RequestBody AdviceNotification notification) {
		try {
			if (notification.isNewVertical()) {
				keycloakManager.createKeycloakRealm(notification.getVertical());
			} else {
				switch (notification.getType()) {
				case CREATE:
					keycloakManager.createClientOnRealm(notification.getVertical(), notification.getOnesaitRealm());
					break;
				case DELETE:
					keycloakManager.deleteClientOnRealm(notification.getVertical(), notification.getOnesaitRealm());
					break;
				case UPDATE:
					keycloakManager.updateClientOnRealm(notification.getVertical(), notification.getOnesaitRealm());
					break;
				default:
					log.debug("No type specified");
					break;
				}
			}

		} catch (final Exception e) {
			log.error(
					"Could not perform notification operation type {} on vertical {} is realm: {}, is vertical: {}, {}",
					notification.getType().name(), notification.getVertical(), notification.isRealm(),
					notification.isNewVertical(), e);
		}
		return ResponseEntity.ok().build();
	}

}
