package com.minsait.onesait.platform.keycloak.authenticator;

import org.jboss.resteasy.core.Headers;
import org.jboss.resteasy.specimpl.BuiltResponse;
import org.jboss.resteasy.spi.HttpResponseCodes;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.UserModel.RequiredAction;

import com.minsait.onesait.platform.keycloak.bean.KeycloakUserAdapter;
import com.minsait.onesait.platform.keycloak.bean.ServiceUtil;

public class UserActiveValidator implements Authenticator {

	private final boolean forceChangePassword;

	public UserActiveValidator(boolean forceChangePassword) {
		this.forceChangePassword = forceChangePassword;
	}

	@Override
	public void close() {

	}

	@Override
	public void authenticate(AuthenticationFlowContext context) {
		if (context.getUser() instanceof KeycloakUserAdapter) {
			final KeycloakUserAdapter user = (KeycloakUserAdapter) context.getUser();
			if (forceChangePassword && new ServiceUtil(context.getSession()).count(user.getUsername()) <= 1) {
				context.getUser().addRequiredAction(RequiredAction.UPDATE_PASSWORD);
				context.resetFlow();
			}
			if (!user.getEntity().isActive()) {
				if (context.getHttpRequest().getUri().getPath().contains("/token")) {
					context.failure(AuthenticationFlowError.USER_DISABLED,
							new BuiltResponse(HttpResponseCodes.SC_FORBIDDEN, "User is disabled", new Headers<>(),
									"{\"error\":\"User is disabled\"}", null));
				} else {
					context.failure(AuthenticationFlowError.USER_DISABLED);
				}

			} else {
				context.success();
			}

		} else {
			// LDAP FOR EXAMPLE
			context.success();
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
