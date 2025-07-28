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
package com.minsait.onesait.platform.keycloak.service;

import java.util.List;

import org.keycloak.representations.idm.RealmRepresentation;

import com.minsait.onesait.platform.keycloak.service.model.Realm;

public interface KeycloakService {

	public List<RealmRepresentation> getKeycloakRealms();

	public void createRealm(String realm);

	public void createRolesOnRealm(String realm);

	public void createClientsOnRealm(List<Realm> onesaitRealms, String keycloakRealm);

	public void deleteClientOnRealm(String realm, String client);

	public void updateClientOnRealm(String realm, Realm onesaitRealm);

	void addStorageProviderToMaster();

	void removeDefaultSecurityHeaders();

	void checkRealmAdminRolesComposite(String realm);

}
