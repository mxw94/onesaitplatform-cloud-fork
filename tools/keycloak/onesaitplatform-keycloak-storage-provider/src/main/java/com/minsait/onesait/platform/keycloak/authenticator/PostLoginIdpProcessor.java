package com.minsait.onesait.platform.keycloak.authenticator;

import static com.minsait.onesait.platform.keycloak.authenticator.IdpLoginProcessorFactory.EXTRA_FIELDS;
import static com.minsait.onesait.platform.keycloak.authenticator.IdpLoginProcessorFactory.FULL_NAME;

import java.util.ArrayList;
import java.util.Map;

import javax.ws.rs.core.Response.Status;

import org.jboss.logging.Logger;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.authenticators.broker.util.SerializedBrokeredIdentityContext;
import org.keycloak.broker.provider.BrokeredIdentityContext;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.sessions.AuthenticationSessionModel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.keycloak.bean.ServiceUtil;
import com.minsait.onesait.platform.keycloak.model.master.MasterUser;
import com.minsait.onesait.platform.keycloak.model.onesait.User;

public class PostLoginIdpProcessor implements Authenticator {

	private static final String ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES = "Attribute {0} does not exist in SAML user attributes";
	private static final String USER_ATTRIBUTES_PREFFIX = "user.attributes.";
	public static final String CONFIG_ALIAS = "saml.attributes.mapper";
	public static final String USERNAME = "username";
	public static final String EMAIL = "email";
	public static final String EMAIL_BACKUP = "email_backup";
	public static final String NAME = "name";
	public static final String DEFAULT_PASS_WORD = "PassW0rd!!?";
	ObjectMapper mapper = new ObjectMapper();

	private static final String BROKERED_CONTEXT_NOTE = "PBL_BROKERED_IDENTITY_CONTEXT";

	private Boolean importUser;

	private static final Logger logger = Logger.getLogger(PostLoginIdpProcessor.class);

	public PostLoginIdpProcessor() {
		try {
			final String envVar = System.getenv("IMPORT_USER");
			importUser = envVar != null ? Boolean.valueOf(envVar) : true;
		} catch (final Exception e) {
			logger.error("Could not process variable IMPORT_USER, setting import user to true");
			importUser = true;
		}
	}

	@Override
	public void close() {
	}

	@Override
	@SuppressWarnings("unchecked")
	public void authenticate(AuthenticationFlowContext context) {
		final ServiceUtil serviceUtil = new ServiceUtil(context.getSession());
		final AuthenticationSessionModel authSession = context.getAuthenticationSession();
		final SerializedBrokeredIdentityContext serializedCtx = SerializedBrokeredIdentityContext
				.readFromAuthenticationSession(authSession, BROKERED_CONTEXT_NOTE);
		if (serializedCtx == null) {
			context.success();
			return;
		}
		final BrokeredIdentityContext brokerContext = serializedCtx.deserialize(context.getSession(), authSession);
		final Map<String, String> configMap = context.getAuthenticatorConfig().getConfig();
		if (!importUser && serviceUtil.getMasterUserByUserIdNoException(context.getUser().getUsername()) == null) {
			logger.infov("User {0} tried to access but it's not allowed to log in", context.getUser().getUsername());
			context.failureChallenge(AuthenticationFlowError.ACCESS_DENIED,
					context.form().setError(
							"Su usuario " + context.getUser().getUsername() + " no tiene acceso a la aplicación")
							.createErrorPage(Status.FORBIDDEN));
			// context.failure(AuthenticationFlowError.ACCESS_DENIED);
			return;
		}
		final MasterUser user = serviceUtil.getMasterUserByUserIdNoException(context.getUser().getUsername());
		final User localUser = serviceUtil.getUserByUserIdNoException(context.getUser().getUsername());
		if (user == null || localUser == null) {
			logger.infov("User {0} does not exist, skipping flow", context.getUser().getUsername());
			context.success();
			return;
		}
		// TO-DO change/update role
		try {
			final String uid = ((ArrayList<String>) brokerContext.getContextData()
					.get(USER_ATTRIBUTES_PREFFIX + configMap.get(USERNAME))).get(0);
			if (uid != null && !"".equals(uid)) {
				user.setUserId(uid);
				localUser.setUserId(uid);
			}
		} catch (final Exception e) {
			logger.errorv(ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES, configMap.get(USERNAME));
		}
		String email = null;
		try {
			email = ((ArrayList<String>) brokerContext.getContextData()
					.get(USER_ATTRIBUTES_PREFFIX + configMap.get(EMAIL))).get(0).toLowerCase();
			if (email != null && !"".equals(email)) {
				user.setEmail(email);
				localUser.setEmail(email);
			}
		} catch (final Exception e) {
			logger.errorv(ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES, configMap.get(EMAIL));
			logger.info("Trying to get backup email");
			try {
				email = ((ArrayList<String>) brokerContext.getContextData()
						.get(USER_ATTRIBUTES_PREFFIX + configMap.get(EMAIL_BACKUP))).get(0).toLowerCase();
				if (email != null && !"".equals(email)) {
					user.setEmail(email);
					localUser.setEmail(email);
				}
			} catch (final Exception e1) {
				logger.errorv(ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES, configMap.get(EMAIL_BACKUP));
			}

		}
		try {
			final String name = ((ArrayList<String>) brokerContext.getContextData()
					.get(USER_ATTRIBUTES_PREFFIX + configMap.get(FULL_NAME))).get(0);
			if (name != null && !"".equals(name)) {
				user.setFullName(name);
				localUser.setFullName(name);
			}
		} catch (final Exception e) {
			logger.errorv(ATTRIBUTE_0_DOES_NOT_EXIST_IN_SAML_USER_ATTRIBUTES, configMap.get(FULL_NAME));
		}
		if (configMap.get(EXTRA_FIELDS) != null && !configMap.get(EXTRA_FIELDS).equals("")) {
			logger.infov("Extra fields configured attributes {0}", configMap.get(EXTRA_FIELDS));
			final String extraFields = toJsonExtraFields(brokerContext.getContextData(),
					configMap.get(EXTRA_FIELDS).split(","));

			localUser.setExtraFields(extraFields);
			user.setExtraFields(extraFields);
		}
		try {
			serviceUtil.updateUser(user, localUser);
		} catch (final Exception e) {
			logger.errorv("Error while creating user {0}", e.getMessage(), e);
			context.failure(AuthenticationFlowError.INTERNAL_ERROR);
		}
		context.success();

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

	@Override
	public void action(AuthenticationFlowContext context) {

	}

	@Override
	public boolean requiresUser() {
		return true;
	}

	@Override
	public boolean configuredFor(KeycloakSession session, RealmModel realm, UserModel user) {
		return true;
	}

	@Override
	public void setRequiredActions(KeycloakSession session, RealmModel realm, UserModel user) {
		// NO required actions
	}

}
