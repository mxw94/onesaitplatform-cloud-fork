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
package com.minsait.onesait.platform.keycloak.service.impl;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.ClientResource;
import org.keycloak.admin.client.resource.ClientsResource;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleResource;
import org.keycloak.admin.client.resource.RolesResource;
import org.keycloak.common.util.MultivaluedHashMap;
import org.keycloak.representations.idm.AuthenticationExecutionInfoRepresentation;
import org.keycloak.representations.idm.AuthenticationFlowRepresentation;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.ClientScopeRepresentation;
import org.keycloak.representations.idm.ComponentRepresentation;
import org.keycloak.representations.idm.RealmEventsConfigRepresentation;
import org.keycloak.representations.idm.RealmRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.keycloak.service.KeycloakService;
import com.minsait.onesait.platform.keycloak.service.model.Realm;
import com.minsait.onesait.platform.keycloak.service.model.RealmRole;
import com.minsait.onesait.platform.keycloak.service.model.RealmUser.Role;
import com.minsait.onesait.platform.keycloak.utils.JSONPayloads;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class KeycloakServiceImpl implements KeycloakService {

	private static final String MASTER = "master";
	private static final String ACCESS_TOKEN_LIFESPAN = "access.token.lifespan";
	private static final String PROVIDER = "provider";
	private static final String MULTITENANT_BROWSER_FLOW = "Multitenant-browser-flow";
	private static final String MULTITENANT_IMPLICIT_GRANT_FLOW = "Multitenant-implicit-grant-flow";
	private static final String MULTITENANT_BROWSER_FORM = "Multitenant-browser-form";
	private static final String ACCEPT_ALL_REDIRECT_URIS = "*";
	private static final String ONESAITPLATFORM = "onesaitplatform";
	private static final String OPENID = "openid";
	private static final String DEFAULT_CLIENT_ID = ONESAITPLATFORM;
	private static final String STORAGE_PROVIDER_TYPE = "org.keycloak.storage.UserStorageProvider";
	private static final String STORAGE_PROVIDER_NAME = "onesaitplatform-provider";
	private static final String OPENID_CONNECT_PROTO = "openid-connect";
	private static final String[] ALL_REQUIREMENTS = { "REQUIRED", "ALTERNATIVE", "DISABLED" };
	private static final MultivaluedHashMap<String, String> CONFIG_DEFAULT = new MultivaluedHashMap<String, String>() {
		/**
		 *
		 */
		private static final long serialVersionUID = 1L;

		{
			add("priority", "0");
			add("enabled", "true");
			add("cachePolicy", "NO_CACHE");
		}
	};

	@Autowired
	@Qualifier("keycloakAdminClient")
	private Keycloak adminClient;

	@Override
	public List<RealmRepresentation> getKeycloakRealms() {
		log.debug("Fetching all Keycloak realms");
		return adminClient.realms().findAll();
	}

	@Override
	public void createRealm(String realm) {
		final RealmRepresentation realmRepresentation = new RealmRepresentation();
		realmRepresentation.setRealm(realm);
		realmRepresentation.setId(realm);
		realmRepresentation.setEnabled(true);
		realmRepresentation.setDisplayName(realm);
		realmRepresentation.setSsoSessionIdleTimeout(36000);
		log.debug("Creating realm {}", realm);
		adminClient.realms().create(realmRepresentation);
		final RealmResource realmResource = adminClient.realm(realm);
		final RolesResource rolesResource = realmResource.roles();
		for (final Role role : Role.values()) {
			log.debug("Adding platform role {} to default realm roles, for realm {}", role.name(), realm);
			final RoleRepresentation roleRepresentation = new RoleRepresentation();
			roleRepresentation.setName(role.name());
			roleRepresentation.setDescription(role.name());
			rolesResource.create(roleRepresentation);
		}
		checkRealmAdminRolesComposite(realmResource, rolesResource);

		setAuditListener(realmResource);
		createDefaultScopeOpenID(realmResource);
		createDefaultClient(realmResource);
		addStorageProvider(realm, realm);
		removeDefaultSecurityHeaders(realmResource);
		if (ONESAITPLATFORM.equals(realm)) {
			createCustomAuthenticationFlows(realmResource);
		}
	}

	private void setAuditListener(RealmResource realmResource) {
		final RealmEventsConfigRepresentation config = realmResource.getRealmEventsConfig();
		config.setEventsListeners(Arrays.asList("onesaitplatform_audit_listener"));
		realmResource.updateRealmEventsConfig(config);
	}

	private void createCustomAuthenticationFlows(RealmResource realmResource) {
		// BROWSER FLOW

		AuthenticationFlowRepresentation flow = new AuthenticationFlowRepresentation();
		flow.setAlias(MULTITENANT_BROWSER_FLOW);
		flow.setDescription(MULTITENANT_BROWSER_FLOW);
		flow.setTopLevel(true);
		flow.setBuiltIn(false);
		flow.setProviderId("basic-flow");
		realmResource.flows().createFlow(flow);
		AuthenticationExecutionInfoRepresentation execution = new AuthenticationExecutionInfoRepresentation();
		Map<String, String> map = new HashMap<>();
		map.put(PROVIDER, "auth-cookie");
		realmResource.flows().addExecution(MULTITENANT_BROWSER_FLOW, map);
		map.replace(PROVIDER, "identity-provider-redirector");
		realmResource.flows().addExecution(MULTITENANT_BROWSER_FLOW, map);
		map.replace(PROVIDER, "registration-page-form");
		map.put("type", "basic-flow");
		map.put("alias", MULTITENANT_BROWSER_FORM);
		map.put("description", MULTITENANT_BROWSER_FORM);
		realmResource.flows().addExecutionFlow(MULTITENANT_BROWSER_FLOW, map);

		List<AuthenticationExecutionInfoRepresentation> executions = realmResource.flows()
				.getExecutions(MULTITENANT_BROWSER_FLOW);
		execution.setId(executions.stream().filter(e -> e.getProviderId().equals("auth-cookie"))
				.map(AuthenticationExecutionInfoRepresentation::getId).findAny().orElse(null));
		execution.setRequirement("ALTERNATIVE");
		execution.setDisplayName("Cookie");
		execution.setProviderId("auth-cookie");
		execution.setLevel(0);
		execution.setIndex(0);
		realmResource.flows().updateExecutions(MULTITENANT_BROWSER_FLOW, execution);
		execution.setId(executions.stream().filter(e -> e.getProviderId().equals("identity-provider-redirector"))
				.map(AuthenticationExecutionInfoRepresentation::getId).findAny().orElse(null));
		execution.setDisplayName("Identity Provider Redirector");
		execution.setProviderId("identity-provider-redirector");
		execution.setIndex(1);
		realmResource.flows().updateExecutions(MULTITENANT_BROWSER_FLOW, execution);
		execution.setId(executions.stream().filter(e -> e.getDisplayName().equals(MULTITENANT_BROWSER_FORM))
				.map(AuthenticationExecutionInfoRepresentation::getId).findAny().orElse(null));
		realmResource.flows().updateExecutions(MULTITENANT_BROWSER_FLOW, execution);
		map = new HashMap<>();
		map.put(PROVIDER, "auth-username-password-form");
		realmResource.flows().addExecution(MULTITENANT_BROWSER_FORM, map);
		map.replace(PROVIDER, "user-active-validator");
		realmResource.flows().addExecution(MULTITENANT_BROWSER_FORM, map);
		map.replace(PROVIDER, "vertical-choice-authenticator");
		realmResource.flows().addExecution(MULTITENANT_BROWSER_FORM, map);

		// REST GRANT FLOW
		flow = new AuthenticationFlowRepresentation();
		flow.setAlias(MULTITENANT_IMPLICIT_GRANT_FLOW);
		flow.setDescription(MULTITENANT_IMPLICIT_GRANT_FLOW);
		flow.setTopLevel(true);
		flow.setBuiltIn(false);
		flow.setProviderId("basic-flow");
		realmResource.flows().createFlow(flow);
		map.replace(PROVIDER, "direct-grant-validate-username");
		realmResource.flows().addExecution(MULTITENANT_IMPLICIT_GRANT_FLOW, map);
		map.replace(PROVIDER, "direct-grant-validate-password");
		realmResource.flows().addExecution(MULTITENANT_IMPLICIT_GRANT_FLOW, map);
		map.replace(PROVIDER, "user-active-validator");
		realmResource.flows().addExecution(MULTITENANT_IMPLICIT_GRANT_FLOW, map);
		map.replace(PROVIDER, "vertical-choice-rest-authenticator");
		realmResource.flows().addExecution(MULTITENANT_IMPLICIT_GRANT_FLOW, map);
		executions = realmResource.flows().getExecutions(MULTITENANT_IMPLICIT_GRANT_FLOW);
		execution = new AuthenticationExecutionInfoRepresentation();
		execution.setId(executions.stream().filter(e -> e.getProviderId().equals("direct-grant-validate-password"))
				.map(AuthenticationExecutionInfoRepresentation::getId).findAny().orElse(null));
		execution.setRequirement("REQUIRED");
		realmResource.flows().updateExecutions(MULTITENANT_IMPLICIT_GRANT_FLOW, execution);
		final RealmRepresentation realm = realmResource.toRepresentation();
		realm.setDirectGrantFlow(MULTITENANT_IMPLICIT_GRANT_FLOW);
		realm.setBrowserFlow(MULTITENANT_BROWSER_FLOW);
		realmResource.update(realm);
	}

	private void createDefaultClient(RealmResource realmResource) {
		final ClientRepresentation representation = new ClientRepresentation();
		representation.setClientId(ONESAITPLATFORM);
		representation.setProtocol(OPENID_CONNECT_PROTO);
		representation.setEnabled(true);
		representation.setPublicClient(false);
		representation.setAuthorizationServicesEnabled(true);
		representation.setServiceAccountsEnabled(true);
		representation.setSecret(ONESAITPLATFORM);
		representation.setRedirectUris(Collections.singletonList(ACCEPT_ALL_REDIRECT_URIS));
		representation.setDefaultClientScopes(Collections.singletonList(OPENID));
		representation.setWebOrigins(Collections.singletonList(ACCEPT_ALL_REDIRECT_URIS));
		final Map<String, String> attributes = new HashMap<>();
		attributes.put(ACCESS_TOKEN_LIFESPAN, "60000");
		representation.setAttributes(attributes);
		realmResource.clients().create(representation);
	}

	private void createDefaultScopeOpenID(RealmResource realmResource) {
		final ObjectMapper mapper = new ObjectMapper();
		ClientScopeRepresentation scope;
		try {
			log.debug("Creating default client scope {}", OPENID);
			scope = mapper.readValue(JSONPayloads.OPEN_ID_SCOPE, ClientScopeRepresentation.class);
			realmResource.clientScopes().create(scope);
		} catch (final IOException e) {
			log.error("Could not deserialize Client Scope OpenId");
		}

	}

	@Override
	public void createRolesOnRealm(String realm) {
		final RealmResource realmResource = adminClient.realm(realm);
		final RolesResource rolesResource = realmResource.roles();
		final List<String> existingRoles = rolesResource.list().stream().map(RoleRepresentation::getName)
				.collect(Collectors.toList());
		for (final Role role : Role.values()) {
			if (!existingRoles.contains(role.name())) {
				log.debug("Adding Role {} to Realm {}", role.name(), realm);
				final RoleRepresentation roleRepresentation = new RoleRepresentation();
				roleRepresentation.setName(role.name());
				roleRepresentation.setDescription(role.name());
				rolesResource.create(roleRepresentation);
			}
		}

	}

	@Override
	public void createClientsOnRealm(List<Realm> onesaitRealms, String keycloakRealm) {
		final RealmResource realmResource = adminClient.realm(keycloakRealm);
		final ClientsResource clientsResource = realmResource.clients();
		final List<ClientRepresentation> clientsRepresentation = clientsResource.findAll();
		final List<Realm> realmsToBeAdded = onesaitRealms.stream().filter(r -> !clientsRepresentation.stream()
				.map(ClientRepresentation::getClientId).collect(Collectors.toList()).contains(r.getIdentification()))
				.collect(Collectors.toList());
		final List<Realm> existingRealms = onesaitRealms.stream().filter(r -> clientsRepresentation.stream()
				.map(ClientRepresentation::getClientId).collect(Collectors.toList()).contains(r.getIdentification()))
				.collect(Collectors.toList());
		realmsToBeAdded.forEach(r -> {
			log.debug("Adding onesait realm {} not found on Keycloak Clients", r.getIdentification());
			createClient(r, clientsResource);
		});
		existingRealms.forEach(r -> {
			log.debug("Checking roles of client {}", r.getIdentification());
			updateRolesOnClient(r, clientsResource);
		});

	}

	private void createClient(Realm onesaitRealm, ClientsResource clientsResource) {
		final ClientRepresentation representation = new ClientRepresentation();
		representation.setClientId(onesaitRealm.getIdentification());
		representation.setProtocol(OPENID_CONNECT_PROTO);
		representation.setEnabled(true);
		representation.setPublicClient(onesaitRealm.isPublicClient());
		representation.setAuthorizationServicesEnabled(!onesaitRealm.isPublicClient());
		representation.setServiceAccountsEnabled(true);
		representation.setDefaultClientScopes(Collections.singletonList(OPENID));
		representation.setRedirectUris(Collections.singletonList(ACCEPT_ALL_REDIRECT_URIS));
		representation.setWebOrigins(Collections.singletonList(ACCEPT_ALL_REDIRECT_URIS));
		representation.setSecret(
				StringUtils.isEmpty(onesaitRealm.getSecret()) ? DEFAULT_CLIENT_ID : onesaitRealm.getSecret());
		final Map<String, String> attributes = new HashMap<>();
		attributes.put(ACCESS_TOKEN_LIFESPAN,
				onesaitRealm.getTokenValiditySeconds() != null ? String.valueOf(onesaitRealm.getTokenValiditySeconds())
						: "60000");
		representation.setAttributes(attributes);
		clientsResource.create(representation);
		updateRolesOnClient(onesaitRealm, clientsResource);
	}

	private void updateRolesOnClient(Realm onesaitRealm, ClientsResource clientsResource) {
		final ClientResource clientResource = clientsResource
				.get(clientsResource.findByClientId(onesaitRealm.getIdentification()).get(0).getId());
		final RolesResource rolesResource = clientResource.roles();
		rolesResource.list().forEach(r -> {
			final boolean exists = onesaitRealm.getRoles().stream().map(RealmRole::getName)
					.anyMatch(s -> r.getName().equals(s));
			if (!exists) {
				log.debug("Removing role {} on keycloak client {} as it no longer exists", r.getName(),
						onesaitRealm.getIdentification());
				rolesResource.get(r.getName()).remove();
			}
		});
		onesaitRealm.getRoles().forEach(r -> {
			final boolean exists = rolesResource.list().stream().map(RoleRepresentation::getName)
					.anyMatch(s -> r.getName().equals(s));
			if (!exists) {
				log.debug("Creating Client Role {} for Keycloak Client {}", r.getName(),
						onesaitRealm.getIdentification());
				final RoleRepresentation roleRepresentation = new RoleRepresentation();
				roleRepresentation.setClientRole(true);
				roleRepresentation.setName(r.getName());
				rolesResource.create(roleRepresentation);
			}
		});
	}

	private void addStorageProvider(String realm, String realmId) {
		final ComponentRepresentation component = new ComponentRepresentation();
		component.setProviderId(STORAGE_PROVIDER_NAME);
		component.setProviderType(STORAGE_PROVIDER_TYPE);
		component.setName(STORAGE_PROVIDER_NAME);
		component.setParentId(realmId);
		component.setConfig(CONFIG_DEFAULT);
		log.debug("Adding Storage Provider {} for Realm {}", STORAGE_PROVIDER_NAME, realm);
		adminClient.realm(realm).components().add(component);
	}

	@Override
	public void addStorageProviderToMaster() {
		final RealmResource realmResource = adminClient.realm(MASTER);
		final String id = realmResource.toRepresentation().getId();
		final boolean isRegistered = realmResource.components().query().stream()
				.anyMatch(c -> c.getProviderId().equals(STORAGE_PROVIDER_NAME) && c.getParentId().equals(id));
		log.info("Already registered {} provider on realm {}", STORAGE_PROVIDER_NAME, MASTER);
		if (!isRegistered) {
			addStorageProvider(MASTER, id);
		}

	}

	@Override
	public void deleteClientOnRealm(String realm, String client) {
		log.debug("Removing client {} on keycloak realm {}", client, realm);
		final ClientsResource clientsResource = adminClient.realm(realm).clients();
		final Optional<String> id = clientsResource.findAll().stream().filter(c -> c.getClientId().equals(client))
				.map(ClientRepresentation::getId).findFirst();
		id.ifPresent(i -> clientsResource.get(i).remove());

	}

	@Override
	public void updateClientOnRealm(String realm, Realm onesaitRealm) {
		log.debug("Updating client {} on keycloak realm {}", onesaitRealm.getIdentification(), realm);
		final ClientsResource clientsResource = adminClient.realm(realm).clients();
		final Optional<String> id = clientsResource.findAll().stream()
				.filter(c -> c.getClientId().equals(onesaitRealm.getIdentification())).map(ClientRepresentation::getId)
				.findFirst();
		id.ifPresent(i -> {
			final ClientResource clientResource = clientsResource.get(i);
			final ClientRepresentation clientRepresentation = clientResource.toRepresentation();
			clientRepresentation.setPublicClient(onesaitRealm.isPublicClient());
			clientRepresentation.setSecret(
					StringUtils.isEmpty(onesaitRealm.getSecret()) ? DEFAULT_CLIENT_ID : onesaitRealm.getSecret());
			final Map<String, String> attributes = new HashMap<>();
			attributes.put(ACCESS_TOKEN_LIFESPAN,
					onesaitRealm.getTokenValiditySeconds() != null
							? String.valueOf(onesaitRealm.getTokenValiditySeconds())
							: clientRepresentation.getAttributes().get(ACCESS_TOKEN_LIFESPAN));
			clientRepresentation.setAttributes(attributes);
			clientResource.update(clientRepresentation);
			updateRolesOnClient(onesaitRealm, clientsResource);
		});

	}

	@Override
	public void removeDefaultSecurityHeaders() {
		adminClient.realms().findAll().forEach(rr -> {
			final Map<String, String> headers = rr.getBrowserSecurityHeaders();
			if (headers.get("xFrameOptions") == null || !"".equals(headers.get("xFrameOptions"))) {
				headers.replace("xFrameOptions", "");
				headers.replace("contentSecurityPolicy", "");
				rr.setBrowserSecurityHeaders(headers);
				adminClient.realm(rr.getRealm()).update(rr);
			}
		});

	}

	private void removeDefaultSecurityHeaders(RealmResource realmResource) {
		final RealmRepresentation realmRepresentation = realmResource.toRepresentation();
		final Map<String, String> headers = realmRepresentation.getBrowserSecurityHeaders();
		headers.replace("xFrameOptions", "");
		headers.replace("contentSecurityPolicy", "");
		realmRepresentation.setBrowserSecurityHeaders(headers);
		realmResource.update(realmRepresentation);

	}

	@Override
	public void checkRealmAdminRolesComposite(String realm) {
		final RealmResource realmResource = adminClient.realm(realm);
		checkRealmAdminRolesComposite(realmResource, realmResource.roles());
	}

	private void checkRealmAdminRolesComposite(RealmResource realmResource, RolesResource rolesResource) {
		final List<RoleRepresentation> currentRoles = rolesResource.list();

		for (final RoleRepresentation role : currentRoles) {
			if (Role.ROLE_ADMINISTRATOR.name().equals(role.getName())
					|| Role.ROLE_PLATFORM_ADMIN.name().equals(role.getName())) {
				if (!role.isComposite()) {
					final RoleResource roleResource = rolesResource.get(role.getName());
					final ClientsResource cr = realmResource.clients();
					final ClientRepresentation crr = cr.findByClientId("realm-management").stream().findAny()
							.orElse(new ClientRepresentation());
					if (crr.getId() != null) {
						final RolesResource rr = cr.get(crr.getId()).roles();
						final RoleRepresentation realmAdminRole = rr.get("realm-admin").toRepresentation();
						roleResource.addComposites(Arrays.asList(realmAdminRole));
					}
				}
			}
		}
	}
}
