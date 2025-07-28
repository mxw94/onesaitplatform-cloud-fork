package com.minsait.onesait.platform.keycloak.authenticator;

import java.util.List;

import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;

import org.jboss.logging.Logger;
import org.keycloak.Config.Scope;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.events.Errors;
import org.keycloak.events.EventBuilder;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.AuthenticationExecutionModel.Requirement;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.models.utils.FormMessage;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.services.messages.Messages;
import org.keycloak.services.validation.Validation;

import com.minsait.onesait.platform.keycloak.bean.ServiceUtil;
import com.minsait.onesait.platform.keycloak.model.master.MasterUser;
import com.minsait.onesait.platform.keycloak.util.MDCAuditSetter;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

public class ResetPasswordAuthenticatorFactory implements AuthenticatorFactory, Authenticator {

	private static final String PROVIDER_ID = "reset-credentials-onesaitplatform";
	private final String resetPasswordUrl = System.getenv("RESET_PWD_URL") == null
			? "http://controlpanelservice:18000/controlpanel/api/users/v2/%s/reset-password"
			: System.getenv("RESET_PWD_URL");
	private static final Logger logger = Logger.getLogger(ResetPasswordAuthenticatorFactory.class);
	private final OkHttpClient client = new OkHttpClient();
	private static final String API_KEY = System.getenv("API_KEY");

	@Override
	public Authenticator create(KeycloakSession session) {
		return this;
	}

	@Override
	public void init(Scope config) {

	}

	@Override
	public void postInit(KeycloakSessionFactory factory) {

	}

	@Override
	public void close() {

	}

	@Override
	public String getId() {
		return PROVIDER_ID;
	}

	@Override
	public String getDisplayType() {
		return "Reset password by email onesait";
	}

	@Override
	public String getReferenceCategory() {
		return null;
	}

	@Override
	public boolean isConfigurable() {
		return false;
	}

	public static final AuthenticationExecutionModel.Requirement[] REQUIREMENT_CHOICES = {
			AuthenticationExecutionModel.Requirement.REQUIRED };

	@Override
	public Requirement[] getRequirementChoices() {
		return REQUIREMENT_CHOICES;
	}

	@Override
	public boolean isUserSetupAllowed() {
		return false;
	}

	@Override
	public String getHelpText() {
		return "Send email to user and wait for response to reset password.";
	}

	@Override
	public List<ProviderConfigProperty> getConfigProperties() {
		return null;
	}

	@Override
	public void authenticate(AuthenticationFlowContext context) {
		final Response challenge = context.form().createPasswordReset();
		context.challenge(challenge);
	}

	@Override
	public void action(AuthenticationFlowContext context) {
		final ServiceUtil serviceUtil = new ServiceUtil(context.getSession());
		final EventBuilder event = context.getEvent();
		final MultivaluedMap<String, String> formData = context.getHttpRequest().getDecodedFormParameters();
		final String username = formData.getFirst("username");
		if (username == null || username.isEmpty()) {
			event.error(Errors.USERNAME_MISSING);
			final Response challenge = context.form()
					.addError(new FormMessage(Validation.FIELD_USERNAME, Messages.MISSING_USERNAME))
					.createPasswordReset();
			context.failureChallenge(AuthenticationFlowError.INVALID_USER, challenge);
			return;
		}
		MDCAuditSetter.setUsername(username);
		final MasterUser user = serviceUtil.getMasterUserByUserIdNoException(username);
		if (user != null) {
			try {
				final Request request = new Request.Builder().url(String.format(resetPasswordUrl, user.getEmail()))
						.post(RequestBody.create(new byte[0])).header("X-OP-APIKey", API_KEY).build();
				final okhttp3.Response response = client.newCall(request).execute();
				if (!response.isSuccessful()) {
					final String responseText = response.body().string();
					logger.errorv("Error in response to reset password for {0} got status {1}", user.getUserId(),
							response.code());
					final Response challenge = context.form().addError(new FormMessage(null, "mailServiceUnavailable"))
							.createPasswordReset();
					context.failureChallenge(AuthenticationFlowError.INVALID_USER, challenge);
					return;
				}
				logger.infov("Sent reset password email to {0}", user.getEmail());
				Logger.getLogger(MDCAuditSetter.AUDIT_LOGGER_NAME).info(MDCAuditSetter.LOGIN_PASS_UPDATED);
				context.forkWithSuccessMessage(new FormMessage(Messages.EMAIL_SENT));
				return;
			} catch (final Exception e) {
				logger.errorv("Error in response to reset password for {0}", user.getUserId(), e);
				final Response challenge = context.form().addError(new FormMessage(null, Messages.DELEGATION_FAILED))
						.createPasswordReset();
				context.failureChallenge(AuthenticationFlowError.INVALID_USER, challenge);
				return;
			}
		} else {
			final Response challenge = context.form().addError(new FormMessage(null, Messages.INVALID_USER))
					.createPasswordReset();
			context.failureChallenge(AuthenticationFlowError.INVALID_USER, challenge);
			return;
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

	@Override
	public void setRequiredActions(KeycloakSession session, RealmModel realm, UserModel user) {

	}

}
