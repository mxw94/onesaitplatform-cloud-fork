package com.minsait.onesait.platform.keycloak.authenticator;

import static com.minsait.onesait.platform.keycloak.authenticator.IdpLoginProcessorFactory.ADMIN_WHITELIST;
import static com.minsait.onesait.platform.keycloak.authenticator.IdpLoginProcessorFactory.DEFAULT_ROLE;
import static com.minsait.onesait.platform.keycloak.authenticator.IdpLoginProcessorFactory.EXTRA_FIELDS;
import static com.minsait.onesait.platform.keycloak.authenticator.IdpLoginProcessorFactory.FULL_NAME;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.ws.rs.core.Response.Status;

import org.jboss.logging.Logger;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.authenticators.broker.AbstractIdpAuthenticator;
import org.keycloak.authentication.authenticators.broker.util.SerializedBrokeredIdentityContext;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.keycloak.bean.KeycloakUserAdapter;
import com.minsait.onesait.platform.keycloak.bean.ServiceUtil;
import com.minsait.onesait.platform.keycloak.model.master.MasterUser;
import com.minsait.onesait.platform.keycloak.model.onesait.Role;
import com.minsait.onesait.platform.keycloak.model.onesait.User;

public class IdpLoginProcessor extends AbstractIdpAuthenticator {

	private static final String ROLE_USER = "ROLE_USER";
	private static final String ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES = "Attribute {0} does not exist in SAML user attributes";
	private static final String USER_ATTRIBUTES_PREFFIX = "user.attributes.";
	public static final String CONFIG_ALIAS = "saml.attributes.mapper";
	public static final String USERNAME = "username";
	public static final String EMAIL = "email";
	public static final String EMAIL_BACKUP = "email_backup";
	public static final String NAME = "name";
	public static final String DEFAULT_PASS_WORD = "PassW0rd!!?";
	public static List<String> AVAILABLE_ROLES = Arrays.asList(ROLE_USER, "ROLE_DEVELOPER", "ROLE_DATAVIEWER",
			"ROLE_DATASCIENTIST");

	private static final Logger logger = Logger.getLogger(IdpLoginProcessor.class);

	ObjectMapper mapper = new ObjectMapper();
	private Boolean importUser;

	public IdpLoginProcessor() {
		try {
			final String envVar = System.getenv("IMPORT_USER");
			importUser = envVar != null ? Boolean.valueOf(envVar) : true;
		} catch (final Exception e) {
			logger.error("Could not process variable IMPORT_USER, setting import user to true");
			importUser = true;
		}
	}

	@Override
	public boolean requiresUser() {
		return false;
	}

	@Override
	public boolean configuredFor(KeycloakSession session, RealmModel realm, UserModel user) {
		return true;
	}

	@SuppressWarnings("unchecked")
	@Override
	protected void authenticateImpl(AuthenticationFlowContext context, SerializedBrokeredIdentityContext serializedCtx,
			BrokeredIdentityContext brokerContext) {
		logger.infov("Import user ? : {0}", importUser);
		final ServiceUtil serviceUtil = new ServiceUtil(context.getSession());
		final Map<String, String> configMap = context.getAuthenticatorConfig().getConfig();
		String uid = "";
		try {
			uid = ((ArrayList<String>) brokerContext.getContextData()
					.get(USER_ATTRIBUTES_PREFFIX + configMap.get(USERNAME))).get(0);
		} catch (final Exception e) {
			logger.infov("User brokerId is {0} username is {1} and email {2}", brokerContext.getBrokerUserId(),
					brokerContext.getUsername(), brokerContext.getEmail());
			if (brokerContext.getEmail() != null) {
				uid = brokerContext.getEmail();
			} else if (brokerContext.getUsername() != null) {
				uid = brokerContext.getUsername();
			} else if (brokerContext.getBrokerUserId() != null) {
				uid = brokerContext.getBrokerUserId();
			}

		}

		final MasterUser mUser = serviceUtil.getMasterUserByUserIdNoException(uid);

		if (mUser == null) {
			logger.infov("User {0} does not exist", uid);
		}

		if (!importUser && mUser == null) {
			logger.infov("User {0} tried to access but it's not allowed to log in", uid);
			context.failureChallenge(AuthenticationFlowError.ACCESS_DENIED,
					context.form().setError("Su usuario " + uid + " no tiene acceso a la aplicación")
							.createErrorPage(Status.FORBIDDEN));
			// context.failure(AuthenticationFlowError.ACCESS_DENIED);
			return;
		} else if (!importUser && mUser != null) {
			context.setUser(new KeycloakUserAdapter(context.getSession(), context.getRealm(),
					context.getRealm().getComponentsStream()
							.filter(cm -> "org.keycloak.storage.UserStorageProvider".equals(cm.getProviderType()))
							.findFirst().orElse(null),
					serviceUtil.getMasterUserByUserIdNoException(uid), serviceUtil));
			context.success();

		} else {

			final MasterUser user = new MasterUser();
			user.setPassword("K" + UUID.randomUUID().toString().substring(0, 10) + "$");
			logger.debug("New SAML auhtentication processing");

			try {
				user.setUserId(((ArrayList<String>) brokerContext.getContextData()
						.get(USER_ATTRIBUTES_PREFFIX + configMap.get(USERNAME))).get(0));
			} catch (final Exception e) {
				logger.errorv(ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES, configMap.get(USERNAME));
				throw e;
			}
			try {
				user.setEmail(((ArrayList<String>) brokerContext.getContextData()
						.get(USER_ATTRIBUTES_PREFFIX + configMap.get(EMAIL))).get(0).toLowerCase());
			} catch (final Exception e) {
				logger.errorv(ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES, configMap.get(EMAIL));
				logger.info("Trying to get backup email");
				try {
					user.setEmail(((ArrayList<String>) brokerContext.getContextData()
							.get(USER_ATTRIBUTES_PREFFIX + configMap.get(EMAIL_BACKUP))).get(0).toLowerCase());
				} catch (final Exception e1) {
					logger.errorv(ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES, configMap.get(EMAIL_BACKUP));
					throw e;
				}

			}
			try {
				user.setFullName(((ArrayList<String>) brokerContext.getContextData()
						.get(USER_ATTRIBUTES_PREFFIX + configMap.get(FULL_NAME))).get(0));
			} catch (final Exception e) {
				logger.errorv(ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES, configMap.get(FULL_NAME));
				throw e;
			}
			try {
				final User localUser = getLocalUserFromMaster(user,
						null == configMap.get(ADMIN_WHITELIST) || configMap.get(ADMIN_WHITELIST).equals("")
								? new ArrayList<>()
								: Arrays.asList(configMap.get(ADMIN_WHITELIST).split(",")),
						null == configMap.get(DEFAULT_ROLE) ? ROLE_USER : configMap.get(DEFAULT_ROLE));

				if (configMap.get(EXTRA_FIELDS) != null && !configMap.get(EXTRA_FIELDS).equals("")) {
					logger.infov("Extra fields configured attributes {0}", configMap.get(EXTRA_FIELDS));
					final String extraFields = toJsonExtraFields(brokerContext.getContextData(),
							configMap.get(EXTRA_FIELDS).split(","));

					localUser.setExtraFields(extraFields);
					user.setExtraFields(extraFields);
				}

				serviceUtil.createUser(user, localUser);
			} catch (final Exception e) {
				logger.errorv("Error while creating user {0}", e.getMessage(), e);
				context.failure(AuthenticationFlowError.INTERNAL_ERROR);
			}
			context.setUser(new KeycloakUserAdapter(context.getSession(), context.getRealm(), context.getRealm()
					.getComponentsStream("onesaitplatform", "org.keycloak.storage.UserStorageProvider").findAny().get(),
					user, serviceUtil));
			context.success();
		}
	}

	@Override
	protected void actionImpl(AuthenticationFlowContext context, SerializedBrokeredIdentityContext serializedCtx,
			BrokeredIdentityContext brokerContext) {

	}

	private User getLocalUserFromMaster(MasterUser user, List<String> adminWhitelist, String defaultRole) {
		logger.infov("Adminwhitelist is {0}", String.join(",", adminWhitelist));
		logger.infov("User id is {0}", user.getUserId());
		final User localUser = new User();
		localUser.setUserId(user.getUserId());
		localUser.setPassword(user.getPassword());
		localUser.setEmail(user.getEmail());
		localUser.setFullName(user.getFullName());
		final Role role = new Role();
		if (adminWhitelist.contains(user.getUserId())) {
			role.setId(Role.Type.ROLE_ADMINISTRATOR.name());
		} else {
			if (defaultRole != null && !"".equals(defaultRole)) {
				if (AVAILABLE_ROLES.contains(defaultRole)) {
					role.setId(defaultRole);
				} else {
					role.setId(Role.Type.ROLE_USER.name());
				}
			} else {
				role.setId(Role.Type.ROLE_USER.name());
			}
		}
		localUser.setRole(role);
		return localUser;
	}

	@SuppressWarnings("unchecked")
	private String toJsonExtraFields(Map<String, Object> brokerData, String[] samlAttributes) {
		final JsonNode node = mapper.createObjectNode();
		logger.infov("Saml attributes are {0}", String.join(",", samlAttributes));
		for (final String att : samlAttributes) {
			logger.infov("Adding attribute {0}", att);
			try {
				((ObjectNode) node).put(att,
						((ArrayList<String>) brokerData.get(USER_ATTRIBUTES_PREFFIX + att)).get(0));
			} catch (final Exception e) {
				logger.errorv(ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES, att);
			}
		}
		try {
			return mapper.writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			logger.error(e.getMessage());
			return "";
		}
	}

}
