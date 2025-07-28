package com.minsait.onesait.platform.keycloak.authenticator;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response;

import org.jboss.logging.Logger;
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
import com.minsait.onesait.platform.keycloak.model.master.Vertical;
import com.minsait.onesait.platform.keycloak.model.onesait.AppRole;
import com.minsait.onesait.platform.keycloak.model.onesait.User;

public class VerticalChoiceAuthenticator implements Authenticator {

	private static final String VERTICAL_PARAM = "vertical";
	private static final String CONFIGURED_FOR_REALM = "onesaitplatform";
	private static final ObjectMapper MAPPER = new ObjectMapper();

	private static final Logger logger = Logger.getLogger(VerticalChoiceAuthenticator.class);

	public VerticalChoiceAuthenticator() {

	}

	@Override
	public void close() {
	}

	@Override
	public void authenticate(AuthenticationFlowContext context) {
		final ServiceUtil serviceUtil = new ServiceUtil(context.getSession());
		final MasterUser user = serviceUtil.getMasterUserByUserIdNoException(context.getUser().getUsername());
		if (user.getTenant().getVerticals().size() > 1) {
			final List<String> verticals = user.getTenant().getVerticals().stream().map(Vertical::getName)
					.collect(Collectors.toList());
			final Response challenge = context.form().setAttribute("verticals", verticals)
					.createForm("vertical-choice.ftl");
			context.challenge(challenge);
		} else {
			final String vertical = user.getTenant().getVerticals().iterator().next().getName();
			context.getUser().setAttribute("vertical", Arrays.asList(vertical));
			if (context.getUser() instanceof KeycloakUserAdapter) {
				setVerticalMap(context, vertical);
			}
			if (context.getAuthenticationSession().getAuthNote("completeClaims") != null) {
				loadAttributes(user, null, context, serviceUtil);
			}
			context.success();
		}
	}

	@Override
	public void action(AuthenticationFlowContext context) {
		final ServiceUtil serviceUtil = new ServiceUtil(context.getSession());
		final MasterUser user = serviceUtil.getMasterUserByUserIdNoException(context.getUser().getUsername());
		final String vertical = context.getHttpRequest().getDecodedFormParameters().getFirst(VERTICAL_PARAM);
		if (vertical == null || "".equals(vertical)) {
			final Response challenge = context.form().setError("Choose a valid vertical")
					.createForm("vertical-choice.ftl");
			context.failure(AuthenticationFlowError.INVALID_CREDENTIALS, challenge);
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
	public boolean requiresUser() {
		return true;
	}

	@Override
	public boolean configuredFor(KeycloakSession session, RealmModel realm, UserModel user) {
		return realm.getId().equals(CONFIGURED_FOR_REALM);
	}

	@Override
	public void setRequiredActions(KeycloakSession session, RealmModel realm, UserModel user) {
		// NO required actions
	}

	private void setVerticalMap(AuthenticationFlowContext context, String vertical) {
		final AuthenticationSessionModel authSession = context.getSession().getContext().getAuthenticationSession();
		authSession.setUserSessionNote(ConfigUserStorageProviderFactory.VERTICAL_MAP, vertical);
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
