/*
 * Copyright 2016 Red Hat, Inc. and/or its affiliates
 * and other contributors as indicated by the @author tags.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.minsait.onesait.platform.keycloak.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.jboss.logging.Logger;
import org.keycloak.component.ComponentModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.RoleModel;
import org.keycloak.models.utils.KeycloakModelUtils;
import org.keycloak.storage.StorageId;
import org.keycloak.storage.adapter.AbstractUserAdapterFederatedStorage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.keycloak.database.MultitenancyContextHolder;
import com.minsait.onesait.platform.keycloak.interfaces.Claims;
import com.minsait.onesait.platform.keycloak.model.master.MasterUser;
import com.minsait.onesait.platform.keycloak.model.master.Vertical;
import com.minsait.onesait.platform.keycloak.model.onesait.AppRole;
import com.minsait.onesait.platform.keycloak.model.onesait.Role;
import com.minsait.onesait.platform.keycloak.model.onesait.User;

/**
 * @author <a href="mailto:bill@burkecentral.com">Bill Burke</a>
 * @version $Revision: 1 $
 */

public class KeycloakUserAdapter extends AbstractUserAdapterFederatedStorage {
	private static final String EMPTY_ARRAY = "[]";
	private static final String OPENID_CONNECT_TOKEN_URL = "/openid-connect/token";
	private static final String AUTHORIZATION_HEADER = "Authorization";
	private static final String MASTER = "master";
	private static final Logger logger = Logger.getLogger(KeycloakUserAdapter.class);
	private static final String DEFAULT_CLIENT_ID = "onesaitplatform";
	private static final boolean USE_DEFAULT_AUTHORITIES = System.getenv("USE_DEFAULT_AUTHORITIES") == null ? false
			: Boolean.valueOf(System.getenv("USE_DEFAULT_AUTHORITIES"));
	private MasterUser entity;
	private User localEntity;
	protected String keycloakId;
	protected List<RoleModel> roles;
	private final ObjectMapper mapper = new ObjectMapper();
	private final ServiceUtil serviceUtil;
	private String clientId;
	private String vertical;
	private List<AppRole> dbRoles = new ArrayList<>();

	public KeycloakUserAdapter(KeycloakSession session, RealmModel realm, ComponentModel model, MasterUser entity,
			ServiceUtil serviceUtil) {
		super(session, realm, model);
		this.entity = entity;
		keycloakId = StorageId.keycloakId(model, entity.getUserId());
		this.serviceUtil = serviceUtil;
		setInternalVerticalAndClientId();
	}

	public String getPassword() {
		return entity.getPassword();
	}

	public void setPassword(String password) {
		entity.setPassword(password);
	}

	@Override
	public String getUsername() {
		return entity.getUserId();
	}

	@Override
	public void setUsername(String username) {
		entity.setUserId(username);

	}

	@Override
	public void setEmail(String email) {
		entity.setEmail(email);
	}

	@Override
	public String getEmail() {
		return entity.getEmail();
	}

	@Override
	public String getId() {
		return keycloakId;
	}

	@Override
	public List<String> getAttribute(String name) {
		if (roles == null) {
			loadRoleMappings();
		}
		switch (name) {
		case Claims.APPS:
			try {
				return Arrays.asList(mapper.writeValueAsString(serviceUtil.getChildRoles(dbRoles)));
			} catch (final JsonProcessingException e) {
				return Arrays.asList("{}");
			}
		case Claims.AUTHORITIES:
			try {
				return Arrays.asList(
						mapper.writeValueAsString(roles.stream().map(RoleModel::getName).collect(Collectors.toList())));
			} catch (final JsonProcessingException e) {
				return Arrays.asList(EMPTY_ARRAY);
			}
		case Claims.ROLE:
			return Arrays.asList(localEntity.getRole().getId());
		case Claims.NAME:
			return Arrays.asList(entity.getUserId());
		case Claims.PREFERRED_USERNAME:
			return Arrays.asList(entity.getFullName());
		case Claims.TENANT:
			return Arrays.asList(entity.getTenant().getName());
		case Claims.VERTICAL:
			return Arrays.asList(getVertical());
		case Claims.VERTICALS:
			final List<String> verticals = entity.getTenant().getVerticals().stream().map(Vertical::getName)
					.collect(Collectors.toList());
			try {
				return Arrays.asList(mapper.writeValueAsString(verticals));
			} catch (final JsonProcessingException e) {
				return Arrays.asList(EMPTY_ARRAY);
			}
		default:
			if (localEntity != null && localEntity.getExtraFields() != null
					&& !"".equals(localEntity.getExtraFields())) {
				try {
					final JsonNode attributes = mapper.readValue(localEntity.getExtraFields(), JsonNode.class);
					return Arrays.asList(mapper.writeValueAsString(attributes.get(name)));
				} catch (final Exception e) {
					logger.warnv("Tried to read property {0} from user's extra fields but it was not found.", name);
				}
			}
			return super.getAttribute(name);

		}

	}

	@Override
	public Set<RoleModel> getRoleMappings() {
		if (roles == null) {
			loadRoleMappings();
		}
		return new HashSet<>(roles);
	}

	public MasterUser getEntity() {
		return entity;
	}

	public void setEntity(MasterUser entity) {
		this.entity = entity;
	}

	private void loadVerticalFromUserSessionAuthNote() {
		if (session.getContext().getAuthenticationSession() != null && session.getContext().getAuthenticationSession()
				.getUserSessionNotes().get(ConfigUserStorageProviderFactory.VERTICAL_MAP) != null) {
			vertical = session.getContext().getAuthenticationSession().getUserSessionNotes()
					.get(ConfigUserStorageProviderFactory.VERTICAL_MAP);
		} else if (!hasBearerHeader()) {
			final List<String> code = this.session.getContext().getHttpRequest().getDecodedFormParameters().get("code");
			final List<String> token = this.session.getContext().getHttpRequest().getDecodedFormParameters()
					.get("code");
			if (code != null) {
				try {
					final String userSessionId = Pattern.compile("\\.").split(code.iterator().next(), 3)[1];
					vertical = session.sessions().getUserSession(session.getContext().getRealm(), userSessionId)
							.getNote(ConfigUserStorageProviderFactory.VERTICAL_MAP);
				} catch (final Exception e) {
					logger.errorv("Error while reading vertical from code parameter", e);
				}
			} else if (token != null) {
				try {
					vertical = serviceUtil.extractVerticalFromJWT(token.iterator().next());
				} catch (final Exception e) {
					logger.errorv("Error while reading vertical from token parameter", e);
				}
			}

		}

	}

	private void loadRoleMappings() {
		// WE NEED TO ACCESS VERTICAL CONFIGDB
		final long time = System.currentTimeMillis();
		if (realm.getName().equals(DEFAULT_CLIENT_ID)
				&& session.getContext().getUri().getDelegate().getPath().endsWith(OPENID_CONNECT_TOKEN_URL)) {
			loadVerticalFromUserSessionAuthNote();
		}

		MultitenancyContextHolder.setVertical(vertical);
		logger.infov("Assigning vertical {0} to user {1}", vertical, entity.getUserId());
		localEntity = serviceUtil.getUserByUserId(entity.getUserId());
		if (realm.getName().equals(MASTER)) {

			if (Role.Type.ROLE_PLATFORM_ADMIN.name().equals(localEntity.getRole().getId())
					|| Role.Type.ROLE_ADMINISTRATOR.name().equals(localEntity.getRole().getId())) {
				roles = Arrays.asList(KeycloakModelUtils.getRoleFromString(realm, "admin"));
			} else {
				roles = Arrays.asList(KeycloakModelUtils.getRoleFromString(realm, localEntity.getRole().getId()));
			}
		} else {

			if (DEFAULT_CLIENT_ID.equals(clientId)) {
				final User user = serviceUtil.getUserByUserId(entity.getUserId());
				roles = Arrays.asList(KeycloakModelUtils.getRoleFromString(realm, user.getRole().getId()));
			} else {
				dbRoles = serviceUtil.getAppRoles(entity.getUserId(), clientId);
				if ((dbRoles == null || dbRoles.isEmpty()) && USE_DEFAULT_AUTHORITIES) {
					final User user = serviceUtil.getUserByUserId(entity.getUserId());
					roles = Arrays.asList(KeycloakModelUtils.getRoleFromString(realm, user.getRole().getId()));
				} else {
					roles = dbRoles.stream()
							.map(ar -> KeycloakModelUtils.getRoleFromString(realm, clientId + "." + ar.getName()))
							.collect(Collectors.toList());
				}
			}
		}
		logger.debugv("Took {0} ms loadRoleMappings", System.currentTimeMillis() - time);
	}

	private void setInternalVerticalAndClientId() {
		if (session != null && session.getContext() != null && session.getContext().getClient() != null) {
			clientId = session.getContext().getClient().getClientId();
		} else {
			clientId = DEFAULT_CLIENT_ID;
		}
		if (session != null && session.getContext() != null && hasBearerHeader()) {
			try {
				vertical = serviceUtil.extractVerticalFromHeader(session.getContext().getRequestHeaders()
						.getRequestHeader(AUTHORIZATION_HEADER).iterator().next());
			} catch (final Exception e) {
				vertical = realm.getName().equals(MASTER) ? DEFAULT_CLIENT_ID : realm.getName();
			}
		} else {
			vertical = realm.getName().equals(MASTER) ? DEFAULT_CLIENT_ID : realm.getName();
		}
	}

	private boolean hasBearerHeader() {
		try {
			return session.getContext().getRequestHeaders().getRequestHeader(AUTHORIZATION_HEADER) != null
					&& !session.getContext().getRequestHeaders().getRequestHeader(AUTHORIZATION_HEADER).isEmpty()
					&& session.getContext().getRequestHeaders().getRequestHeader(AUTHORIZATION_HEADER).get(0)
							.toLowerCase().startsWith("bearer");
		} catch (final Exception e) {
			logger.error("Could not introspect Authorization header");
		}
		return false;
	}

	public ServiceUtil getServiceUtil() {
		return serviceUtil;
	}

	public String getVertical() {
		return vertical;
	}

	public void setVertical(String vertical) {
		this.vertical = vertical;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + (entity == null ? 0 : entity.hashCode());
		result = prime * result + (vertical == null ? 0 : vertical.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!super.equals(obj)) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final KeycloakUserAdapter other = (KeycloakUserAdapter) obj;
		if (entity == null) {
			if (other.entity != null) {
				return false;
			}
		} else if (!entity.equals(other.entity)) {
			return false;
		}
		if (vertical == null) {
			if (other.vertical != null) {
				return false;
			}
		} else if (!vertical.equals(other.vertical)) {
			return false;
		}
		return true;
	}

}
