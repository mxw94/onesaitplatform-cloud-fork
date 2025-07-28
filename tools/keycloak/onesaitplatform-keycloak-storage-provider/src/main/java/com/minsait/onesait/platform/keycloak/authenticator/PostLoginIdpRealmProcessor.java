package com.minsait.onesait.platform.keycloak.authenticator;

import java.util.Map;

import org.jboss.logging.Logger;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import com.minsait.onesait.platform.keycloak.bean.ServiceUtil;

public class PostLoginIdpRealmProcessor implements Authenticator {

	private static final Logger logger = Logger.getLogger(PostLoginIdpRealmProcessor.class);

	private Boolean importUser;

	public static final String CLIENT_ID = "client-id";
	public static final String ROLE = "role";

	public PostLoginIdpRealmProcessor() {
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
	public void authenticate(AuthenticationFlowContext context) {
		logger.info("PostLoginIdpRealmProcessor - Authenticate method: " + context);

		final Map<String, String> configMap = context.getAuthenticatorConfig().getConfig();

		final String clientId = configMap.get(CLIENT_ID);
		final String role = configMap.get(ROLE);
		if (context.getUser() == null) {
			context.success();
			return;
		}

		try {
			new ServiceUtil(context.getSession()).addUserToRealm(context.getUser().getUsername(), clientId, role);
			context.success();
		} catch (final Exception e) {
			logger.errorf("Error adding user {0} to realm {1}", context.getUser().getUsername(), clientId);
			context.failure(AuthenticationFlowError.INTERNAL_ERROR);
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
	}

}
