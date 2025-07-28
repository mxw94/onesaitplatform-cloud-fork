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

import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import javax.ejb.EJB;
import javax.ejb.Local;
import javax.ejb.Remove;
import javax.ejb.Stateful;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.transaction.UserTransaction;

import org.jboss.logging.Logger;
import org.keycloak.component.ComponentModel;
import org.keycloak.connections.jpa.JpaConnectionProvider;
import org.keycloak.credential.CredentialInput;
import org.keycloak.credential.CredentialInputUpdater;
import org.keycloak.credential.CredentialInputValidator;
import org.keycloak.credential.CredentialModel;
import org.keycloak.models.GroupModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.RoleModel;
import org.keycloak.models.UserCredentialModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.cache.CachedUserModel;
import org.keycloak.models.cache.OnUserCache;
import org.keycloak.models.credential.PasswordCredentialModel;
import org.keycloak.storage.StorageId;
import org.keycloak.storage.UserStorageProvider;
import org.keycloak.storage.user.UserLookupProvider;
import org.keycloak.storage.user.UserQueryProvider;

import com.minsait.onesait.platform.keycloak.database.MultitenancyContextHolder;
import com.minsait.onesait.platform.keycloak.model.master.MasterUser;
import com.minsait.onesait.platform.keycloak.model.master.MasterUserHistoric;
import com.minsait.onesait.platform.keycloak.model.master.Tenant;
import com.minsait.onesait.platform.keycloak.model.master.Vertical;
import com.minsait.onesait.platform.keycloak.util.MDCAuditSetter;
import com.minsait.onesait.platform.keycloak.util.PasswordEncoder;

/**
 * @author <a href="mailto:bill@burkecentral.com">Bill Burke</a>
 * @version $Revision: 1 $
 */
@Stateful
@Local(ConfigUserStorageProvider.class)
@TransactionManagement(TransactionManagementType.BEAN)
public class ConfigUserStorageProvider implements UserStorageProvider, UserLookupProvider, UserQueryProvider,
		CredentialInputValidator, OnUserCache, CredentialInputUpdater {
	private static final String MASTER = "master";
	private static final Logger logger = Logger.getLogger(ConfigUserStorageProvider.class);
	public static final String PASSWORD_CACHE_KEY = KeycloakUserAdapter.class.getName() + ".password";
	private static final int MAX_FAILED_ATTEMPS = System.getenv().get("MAX_FAILED_ATTEMPS") == null ? 5
			: Integer.valueOf(System.getenv().get("MAX_FAILED_ATTEMPS"));

	@PersistenceContext(unitName = MASTER)
	protected EntityManager masterEM;

	@Resource
	UserTransaction userTransaction;

	@EJB
	private final ServiceUtil serviceUtil;

	private final Map<String, KeycloakUserAdapter> usersCacheById = new HashMap<>();

	protected ComponentModel model;
	protected KeycloakSession session;

	public ConfigUserStorageProvider(KeycloakSession session, ComponentModel model) {
		MultitenancyContextHolder.clear();
		this.session = session;
		this.model = model;
		masterEM = session.getProvider(JpaConnectionProvider.class, MASTER).getEntityManager();
		serviceUtil = new ServiceUtil(session);
	}

	@PreDestroy
	public void destroy() {
		MultitenancyContextHolder.clear();
	}

	public void setModel(ComponentModel model) {
		this.model = model;
	}

	public void setSession(KeycloakSession session) {
		this.session = session;
	}

	@Override
	public void preRemove(RealmModel realm) {

	}

	@Override
	public void preRemove(RealmModel realm, GroupModel group) {

	}

	@Override
	public void preRemove(RealmModel realm, RoleModel role) {

	}

	@Remove
	@Override
	public void close() {
	}

	@Override
	public UserModel getUserById(RealmModel realm, String id) {
		final String uniqueKey = realm.getId() + id;
		if (usersCacheById.containsKey(uniqueKey)) {
			return usersCacheById.get(uniqueKey);
		}
		final long time = System.currentTimeMillis();
		logger.info("getUserById: " + id);
		final String persistenceId = StorageId.externalId(id);
		final MasterUser entity = masterEM.find(MasterUser.class, persistenceId);
		if (entity == null) {
			logger.info("could not find user by id: " + id);
			return null;
		}
		final KeycloakUserAdapter k = new KeycloakUserAdapter(session, realm, model, entity, serviceUtil);
		usersCacheById.put(uniqueKey, k);
		logger.debugv("Took {0} ms getUserById", System.currentTimeMillis() - time);
		return k;
	}

	@Override
	public UserModel getUserByUsername(RealmModel realm, String username) {
		MDCAuditSetter.setUsername(username);
		final long time = System.currentTimeMillis();
		logger.info("getUserByUsername: " + username);
		final TypedQuery<MasterUser> query = masterEM.createNamedQuery("getUserByUsername", MasterUser.class);
		query.setParameter("username", username);
		final List<MasterUser> result = query.getResultList();
		if (result.isEmpty()) {
			Logger.getLogger(MDCAuditSetter.AUDIT_LOGGER_NAME).info(MDCAuditSetter.LOGIN_ERR_USER);
			logger.info("could not find username: " + username);
			return null;
		}

		final KeycloakUserAdapter k = new KeycloakUserAdapter(session, realm, model, result.get(0), serviceUtil);
		logger.debugv("Took {0} ms getUserByUsername", System.currentTimeMillis() - time);
		return k;
	}

	@Override
	public UserModel getUserByEmail(RealmModel realm, String email) {
		final TypedQuery<MasterUser> query = masterEM.createNamedQuery("getUserByEmail", MasterUser.class);
		query.setParameter("email", email);
		final List<MasterUser> result = query.getResultList();
		if (result.isEmpty()) {
			return null;
		}
		return new KeycloakUserAdapter(session, realm, model, result.get(0), serviceUtil);
	}

	@Override
	public void onCache(RealmModel realm, CachedUserModel user, UserModel delegate) {
		final String password = ((KeycloakUserAdapter) delegate).getPassword();
		if (password != null) {
			user.getCachedWith().put(PASSWORD_CACHE_KEY, password);
		}
	}

	@Override
	public boolean supportsCredentialType(String credentialType) {
		return CredentialModel.PASSWORD.equals(credentialType);
	}

	public KeycloakUserAdapter getUserAdapter(UserModel user) {
		KeycloakUserAdapter adapter = null;
		if (user instanceof CachedUserModel) {
			adapter = (KeycloakUserAdapter) ((CachedUserModel) user).getDelegateForUpdate();
		} else {
			adapter = (KeycloakUserAdapter) user;
		}
		return adapter;
	}

	@Override
	public boolean isConfiguredFor(RealmModel realm, UserModel user, String credentialType) {
		return supportsCredentialType(credentialType) && getPassword(user) != null;
	}

	@Override
	public boolean isValid(RealmModel realm, UserModel user, CredentialInput input) {
		MDCAuditSetter.setUsername(user.getUsername());
		if (!supportsCredentialType(input.getType()) || !(input instanceof UserCredentialModel)) {
			return false;
		}
		final UserCredentialModel cred = (UserCredentialModel) input;
		final String password = getPassword(user);
		final boolean isValid = password != null && password.equals(PasswordEncoder.encodeSHA256(cred.getValue()));
		if (!isValid) {
			Logger.getLogger(MDCAuditSetter.AUDIT_LOGGER_NAME).info(MDCAuditSetter.LOGIN_ERR_PASS);
			setFailedAttemps(user);
		} else {
			Logger.getLogger(MDCAuditSetter.AUDIT_LOGGER_NAME).info(MDCAuditSetter.LOGIN_OK);
			resetAttemps(user);
			updateLastLogin(user);
		}
		return isValid;

	}

	public void updateLastLogin(UserModel user) {
		serviceUtil.setLastUpdateDate(user.getUsername());
	}

	public String getPassword(UserModel user) {
		String password = null;
		if (user instanceof CachedUserModel) {
			password = (String) ((CachedUserModel) user).getCachedWith().get(PASSWORD_CACHE_KEY);
		} else if (user instanceof KeycloakUserAdapter) {
			password = ((KeycloakUserAdapter) user).getPassword();
		}
		return password;
	}

	public void resetAttemps(UserModel user) {
		MasterUser mUser = null;
		if (user instanceof KeycloakUserAdapter) {
			mUser = ((KeycloakUserAdapter) user).getEntity();
		} else {
			final TypedQuery<MasterUser> query = masterEM.createNamedQuery("getUserByUsername", MasterUser.class);
			query.setParameter("username", user.getUsername());
			final List<MasterUser> result = query.getResultList();
			if (!result.isEmpty()) {
				mUser = result.get(0);
			}
		}
		if (mUser != null) {
			mUser.setFailedAtemps(0);
			masterEM.merge(mUser);
		}
	}

	public void setFailedAttemps(UserModel user) {
		int failedAttemps = 0;
		MasterUser mUser = null;
		if (user instanceof KeycloakUserAdapter) {
			mUser = ((KeycloakUserAdapter) user).getEntity();
			failedAttemps = mUser.getFailedAtemps() == null ? 0 : mUser.getFailedAtemps();
		} else {
			final TypedQuery<MasterUser> query = masterEM.createNamedQuery("getUserByUsername", MasterUser.class);
			query.setParameter("username", user.getUsername());
			final List<MasterUser> result = query.getResultList();
			if (!result.isEmpty()) {
				mUser = result.get(0);
				failedAttemps = mUser.getFailedAtemps() == null ? 0 : mUser.getFailedAtemps();
			}
		}
		if (mUser != null) {
			failedAttemps = failedAttemps + 1;
			mUser.setFailedAtemps(failedAttemps);
			if (failedAttemps >= MAX_FAILED_ATTEMPS) {
				Logger.getLogger(MDCAuditSetter.AUDIT_LOGGER_NAME).info(MDCAuditSetter.LOGIN_USER_LOCK);
				mUser.setActive(false);
			}
			masterEM.merge(mUser);
		}
	}

	@Override
	public int getUsersCount(RealmModel realm) {
		final Object count = masterEM.createNamedQuery("getUserCount").getSingleResult();
		return ((Number) count).intValue();
	}

	@Override
	public int getUsersCount(RealmModel realm, String search) {
		Query count;
		if (!realm.getName().equalsIgnoreCase(MASTER)) {
			final List<String> tenantIds = getTenantIdsForRealm(realm.getName());
			count = masterEM.createNamedQuery("userCountBySearchAndTenants");
			count.setParameter("tenants", tenantIds);
		} else {
			count = masterEM.createNamedQuery("userCountBySearch");
		}
		count.setParameter("search", "%" + search.toLowerCase() + "%");
		final Object result = count.getSingleResult();
		return ((Number) result).intValue();
	}

	@Override
	public Stream<UserModel> getUsersStream(RealmModel realm, Integer firstResult, Integer maxResults) {

		final TypedQuery<MasterUser> query = masterEM.createNamedQuery("getAllUsers", MasterUser.class);
		if (firstResult != -1) {
			query.setFirstResult(firstResult);
		}
		if (maxResults != -1) {
			query.setMaxResults(maxResults);
		}
		final List<MasterUser> results = query.getResultList();
		final List<UserModel> users = new LinkedList<>();
		for (final MasterUser entity : results) {
			users.add(new KeycloakUserAdapter(session, realm, model, entity, serviceUtil));
		}
		return users.stream();
	}

	@Override
	public Stream<UserModel> searchForUserStream(RealmModel realm, String search, Integer firstResult,
			Integer maxResults) {
		TypedQuery<MasterUser> query;
		if (!realm.getName().equalsIgnoreCase(MASTER)) {
			final List<String> tenantIds = getTenantIdsForRealm(realm.getName());
			query = masterEM.createNamedQuery("searchForUserInTenats", MasterUser.class);
			query.setParameter("tenants", tenantIds);
		} else {
			query = masterEM.createNamedQuery("searchForUser", MasterUser.class);
		}
		query.setParameter("search", "%" + search.toLowerCase() + "%");

		if (firstResult != -1) {
			query.setFirstResult(firstResult);
		}
		if (maxResults != -1) {
			query.setMaxResults(maxResults);
		}
		final List<MasterUser> results = query.getResultList();
		final List<UserModel> users = new LinkedList<>();
		for (final MasterUser entity : results) {
			users.add(new KeycloakUserAdapter(session, realm, model, entity, serviceUtil));
		}
		return users.stream();
	}

	private List<String> getTenantIdsForRealm(String realmName) {
		final List<String> tenantIds = masterEM.createNamedQuery("findAllVerticalsByName", Vertical.class)
				.setParameter("name", realmName).getResultList().stream().map(v -> v.getTenants()).flatMap(Set::stream)
				.map(Tenant::getId).toList();
		return tenantIds;
	}

	@Override
	public boolean updateCredential(RealmModel realm, UserModel user, CredentialInput input) {
		final KeycloakUserAdapter u = this.getUserAdapter(user);
		final UserCredentialModel cred = (UserCredentialModel) input;
		final MasterUser masterUser = u.getEntity();
		final MasterUserHistoric muh = new MasterUserHistoric();
		try {
			masterUser.setPassword(PasswordEncoder.encodeSHA256(cred.getValue()));
			muh.setMasterUser(masterUser);
			muh.setCreatedAt(new Date());
			muh.setUpdatedAt(new Date());
			muh.setPassword(PasswordEncoder.encodeSHA256(cred.getValue()));
			muh.setId(UUID.randomUUID().toString());
			userTransaction.begin();
			masterEM.merge(masterUser);
			masterEM.persist(muh);
			userTransaction.commit();
		} catch (final Exception e) {
			logger.error("Could not update password", e);
			return false;
		}
		return true;
	}

	@Override
	public void disableCredentialType(RealmModel realm, UserModel user, String credentialType) {
		if (!supportsCredentialType(credentialType)) {
			return;
		}

		getUserAdapter(user).setPassword(null);
	}

	@Override
	public Stream<String> getDisableableCredentialTypesStream(RealmModel realm, UserModel user) {
		if (getUserAdapter(user).getPassword() != null) {
			final Set<String> set = new HashSet<>();
			set.add(PasswordCredentialModel.TYPE);
			return set.stream();
		} else {
			return Stream.empty();
		}
	}

	@Override
	public Stream<UserModel> searchForUserStream(RealmModel realm, Map<String, String> params, Integer firstResult,
			Integer maxResults) {
		return Stream.empty();
	}

	@Override
	public Stream<UserModel> getGroupMembersStream(RealmModel realm, GroupModel group, Integer firstResult,
			Integer maxResults) {
		return Stream.empty();
	}

	@Override
	public Stream<UserModel> searchForUserByUserAttributeStream(RealmModel realm, String attrName, String attrValue) {
		return Stream.empty();
	}

}
