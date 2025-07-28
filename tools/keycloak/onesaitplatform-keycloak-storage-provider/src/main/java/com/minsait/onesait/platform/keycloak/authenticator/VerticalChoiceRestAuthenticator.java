package com.minsait.onesait.platform.keycloak.authenticator;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.jboss.logging.Logger;
import org.jboss.resteasy.core.Headers;
import org.jboss.resteasy.specimpl.BuiltResponse;
import org.jboss.resteasy.spi.HttpResponseCodes;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.sessions.AuthenticationSessionModel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.keycloak.bean.ConfigUserStorageProviderFactory;
import com.minsait.onesait.platform.keycloak.bean.KeycloakUserAdapter;
import com.minsait.onesait.platform.keycloak.bean.ServiceUtil;
import com.minsait.onesait.platform.keycloak.database.MultitenancyContextHolder;
import com.minsait.onesait.platform.keycloak.model.master.MasterUser;
import com.minsait.onesait.platform.keycloak.model.onesait.AppRole;
import com.minsait.onesait.platform.keycloak.model.onesait.User;

public class VerticalChoiceRestAuthenticator implements Authenticator {

	private static final String VERTICAL2 = "vertical";
	private static final String CONFIGURED_FOR_REALM = "onesaitplatform";
	private static final ObjectMapper MAPPER = new ObjectMapper();
	private static final Logger logger = Logger.getLogger(VerticalChoiceRestAuthenticator.class);

	public VerticalChoiceRestAuthenticator() {
	}

	@Override
	public void close() {
	}

	@Override
	public void authenticate(AuthenticationFlowContext context) {
		// TO-DO If only one vertical continue flow
		final ServiceUtil serviceUtil = new ServiceUtil(context.getSession());
		final MasterUser user = serviceUtil.getMasterUserByUserIdNoException(context.getUser().getUsername());
		final String vertical = context.getHttpRequest().getDecodedFormParameters().getFirst(VERTICAL2);
		if (vertical == null || "".equals(vertical)) {
			if (user.getTenant().getVerticals().size() > 1) {
				context.failure(AuthenticationFlowError.INVALID_CREDENTIALS,
						new BuiltResponse(HttpResponseCodes.SC_BAD_REQUEST, "Provide a valid vertical", new Headers<>(),
								"{\"error\":\"Provide a valid vertical\"}", null));
			} else {
				if (userExistsInVertical(context.getUser(), context.getRealm().getId(), serviceUtil)) {
					if (context.getUser() instanceof KeycloakUserAdapter) {
						setVerticalMap(context, vertical);
					} else {
						context.getUser().setAttribute("vertical",
								Arrays.asList(user.getTenant().getVerticals().iterator().next().getName()));
						if (context.getAuthenticationSession().getAuthNote("completeClaims") != null) {
							loadAttributes(user, null, context, serviceUtil);
						}
					}
					context.success();
				} else {
					context.failure(AuthenticationFlowError.INVALID_CREDENTIALS, new BuiltResponse(
							HttpResponseCodes.SC_BAD_REQUEST, "Provide a valid vertical", new Headers<>(),
							"{\"error\":\"User not found on vertical " + context.getRealm().getId() + "\"}", null));
				}

			}

		} else {
			serviceUtil.replicate(context.getUser().getUsername(), vertical, user.getTenant());
			if (context.getUser() instanceof KeycloakUserAdapter) {
				setVerticalMap(context, vertical);
			} else {
				context.getUser().setAttribute("vertical", Arrays.asList(vertical));
				if (context.getAuthenticationSession().getAuthNote("completeClaims") != null) {
					loadAttributes(user, null, context, serviceUtil);
				}
			}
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
		return realm.getId().equals(CONFIGURED_FOR_REALM);
	}

	@Override
	public void setRequiredActions(KeycloakSession session, RealmModel realm, UserModel user) {
	}

	private void setVerticalMap(AuthenticationFlowContext context, String vertical) {
		final AuthenticationSessionModel authSession = context.getSession().getContext().getAuthenticationSession();
		authSession.setUserSessionNote(ConfigUserStorageProviderFactory.VERTICAL_MAP, vertical);
	}

	private boolean userExistsInVertical(UserModel user, String vertical, ServiceUtil serviceUtil) {
		MultitenancyContextHolder.setVertical(vertical);
		try {
			serviceUtil.getUserByUserId(user.getUsername());
			if (user instanceof KeycloakUserAdapter) {
				((KeycloakUserAdapter) user).setVertical(vertical);
			}
			return true;
		} catch (final Exception e) {
			return false;
		}
	}

	private void loadAttributes(MasterUser masterUser, User user, AuthenticationFlowContext context,
			ServiceUtil serviceUtil) {

		MultitenancyContextHolder.setVertical(context.getUser().getAttributeStream("vertical").findAny().get());
		if (user == null) {
			user = serviceUtil.getUserByUserId(masterUser.getUserId());
		}

		String clientId = CONFIGURED_FOR_REALM;
		if (context.getSession() != null && context.getSession().getContext() != null
				&& context.getSession().getContext().getClient() != null) {
			clientId = context.getSession().getContext().getClient().getClientId();
		}
		context.getUser().setAttribute("role", Arrays.asList(user.getRole().getId()));
		try {
			if (clientId.equals(CONFIGURED_FOR_REALM)) {
				context.getUser().setAttribute("apps", Arrays.asList());
				context.getUser().setAttribute("authorities",
						Arrays.asList(MAPPER.writeValueAsString(Arrays.asList(user.getRole().getId()))));
			} else {
				final List<AppRole> dbRoles = serviceUtil.getAppRoles(user.getUserId(), clientId);
				context.getUser().setAttribute("apps",
						Arrays.asList(MAPPER.writeValueAsString(serviceUtil.getChildRoles(dbRoles))));
				context.getUser().setAttribute("authorities", Arrays.asList(MAPPER
						.writeValueAsString(dbRoles.stream().map(r -> r.getName()).collect(Collectors.toList()))));
			}
		} catch (final JsonProcessingException e) {
			logger.error("Error while setting attributes", e);
		}

	}

}
