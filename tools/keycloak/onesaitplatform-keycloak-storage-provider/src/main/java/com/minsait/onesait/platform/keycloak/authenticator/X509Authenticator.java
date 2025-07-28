package com.minsait.onesait.platform.keycloak.authenticator;

import static org.keycloak.authentication.authenticators.util.AuthenticatorUtils.getDisabledByBruteForceEventError;

import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.authenticators.browser.AbstractUsernameFormAuthenticator;
import org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator;
import org.keycloak.authentication.authenticators.x509.CertificateValidator;
import org.keycloak.authentication.authenticators.x509.X509AuthenticatorConfigModel;
import org.keycloak.events.Details;
import org.keycloak.events.Errors;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.ModelDuplicateException;
import org.keycloak.models.UserModel;
import org.keycloak.models.utils.FormMessage;
import org.keycloak.services.ServicesLogger;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.keycloak.bean.ServiceUtil;
import com.minsait.onesait.platform.keycloak.model.master.MasterUser;
import com.minsait.onesait.platform.keycloak.model.onesait.Role;
import com.minsait.onesait.platform.keycloak.model.onesait.User;

public class X509Authenticator extends AbstractX509ClientCertificateAuthenticator {
	protected static ServicesLogger logger = ServicesLogger.LOGGER;

	public X509Authenticator() {
	}

	@Override
	public void authenticate(AuthenticationFlowContext context) {
		try {

			dumpContainerAttributes(context);

			final X509Certificate[] certs = getCertificateChain(context);
			if (certs == null || certs.length == 0) {
				// No x509 client cert, fall through and
				// continue processing the rest of the authentication flow
				logger.debug(
						"[X509ClientCertificateAuthenticator:authenticate] x509 client certificate is not available for mutual SSL.");
				context.attempted();
				return;
			}

			saveX509CertificateAuditDataToAuthSession(context, certs[0]);
			recordX509CertificateAuditDataViaContextEvent(context);

			X509AuthenticatorConfigModel config = null;
			if (context.getAuthenticatorConfig() != null && context.getAuthenticatorConfig().getConfig() != null) {
				config = new X509AuthenticatorConfigModel(context.getAuthenticatorConfig());
			}
			if (config == null) {
				logger.warn(
						"[X509ClientCertificateAuthenticator:authenticate] x509 Client Certificate Authentication configuration is not available.");
				context.challenge(
						createInfoResponse(context, "X509 client authentication has not been configured yet"));
				context.attempted();
				return;
			}

			// Validate X509 client certificate
			try {
				final CertificateValidator.CertificateValidatorBuilder builder = certificateValidationParameters(
						context.getSession(), config);
				final CertificateValidator validator = builder.build(certs);
				validator.checkRevocationStatus().validateKeyUsage().validateExtendedKeyUsage().validateTimestamps();
			} catch (final Exception e) {
				logger.error(e.getMessage(), e);
				// TODO use specific locale to load error messages
				final String errorMessage = "Certificate validation's failed.";
				// TODO is calling form().setErrors enough to show errors on login screen?
				context.challenge(
						createErrorResponse(context, certs[0].getSubjectDN().getName(), errorMessage, e.getMessage()));
				context.attempted();
				return;
			}

			// TO-DO config extended + map attributes in DN

			final Object userIdentity = getUserIdentityExtractor(config).extractUserIdentity(certs);
			if (userIdentity == null) {
				context.getEvent().error(Errors.INVALID_USER_CREDENTIALS);
				logger.warnf(
						"[X509ClientCertificateAuthenticator:authenticate] Unable to extract user identity from certificate.");
				// TODO use specific locale to load error messages
				final String errorMessage = "Unable to extract user identity from specified certificate";
				// TODO is calling form().setErrors enough to show errors on login screen?
				context.challenge(createErrorResponse(context, certs[0].getSubjectDN().getName(), errorMessage));
				context.attempted();
				return;
			}

			if (Boolean.valueOf(config.getConfig().get(X509AuthenticatorFactory.IMPORT_USER))) {
				final String subjectDN = certs[0].getSubjectDN().toString();
				checkCreateuser(userIdentity.toString(), subjectDN, config.getConfig(),
						new ServiceUtil(context.getSession()));
			}

			UserModel user;
			try {
				context.getEvent().detail(Details.USERNAME, userIdentity.toString());
				context.getAuthenticationSession().setAuthNote(AbstractUsernameFormAuthenticator.ATTEMPTED_USERNAME,
						userIdentity.toString());
				user = getUserIdentityToModelMapper(config).find(context, userIdentity);
			} catch (final ModelDuplicateException e) {
				logger.modelDuplicateException(e);
				final String errorMessage = "X509 certificate authentication's failed.";
				// TODO is calling form().setErrors enough to show errors on login screen?
				context.challenge(
						createErrorResponse(context, certs[0].getSubjectDN().getName(), errorMessage, e.getMessage()));
				context.attempted();
				return;
			}

			if (invalidUser(context, user)) {
				// TODO use specific locale to load error messages
				final String errorMessage = "X509 certificate authentication's failed.";
				// TODO is calling form().setErrors enough to show errors on login screen?
				context.challenge(
						createErrorResponse(context, certs[0].getSubjectDN().getName(), errorMessage, "Invalid user"));
				context.attempted();
				return;
			}

			final String bruteForceError = getDisabledByBruteForceEventError(context.getProtector(),
					context.getSession(), context.getRealm(), user);
			if (bruteForceError != null) {
				context.getEvent().user(user);
				context.getEvent().error(bruteForceError);
				// TODO use specific locale to load error messages
				final String errorMessage = "X509 certificate authentication's failed.";
				// TODO is calling form().setErrors enough to show errors on login screen?
				context.challenge(
						createErrorResponse(context, certs[0].getSubjectDN().getName(), errorMessage, "Invalid user"));
				context.attempted();
				return;
			}

			if (!userEnabled(context, user)) {
				// TODO use specific locale to load error messages
				final String errorMessage = "X509 certificate authentication's failed.";
				// TODO is calling form().setErrors enough to show errors on login screen?
				context.challenge(createErrorResponse(context, certs[0].getSubjectDN().getName(), errorMessage,
						"User is disabled"));
				context.attempted();
				return;
			}
			context.setUser(user);

			// Check whether to display the identity confirmation
			if (!config.getConfirmationPageDisallowed()) {
				// FIXME calling forceChallenge was the only way to display
				// a form to let users either choose the user identity from certificate
				// or to ignore it and proceed to a normal login screen. Attempting
				// to call the method "challenge" results in a wrong/unexpected behavior.
				// The question is whether calling "forceChallenge" here is ok from
				// the design viewpoint?
				context.forceChallenge(createSuccessResponse(context, certs[0].getSubjectDN().getName()));
				// Do not set the flow status yet, we want to display a form to let users
				// choose whether to accept the identity from certificate or to specify
				// username/password explicitly
			} else {
				// Bypass the confirmation page and log the user in
				context.success();
			}
		} catch (final Exception e) {
			logger.errorf("[X509ClientCertificateAuthenticator:authenticate] Exception: %s", e.getMessage());
			context.attempted();
		}

	}

	@Override
	public void action(AuthenticationFlowContext context) {
		final MultivaluedMap<String, String> formData = context.getHttpRequest().getDecodedFormParameters();
		if (formData.containsKey("cancel")) {
			context.clearUser();
			context.attempted();
			return;
		}
		if (context.getUser() != null) {
			recordX509CertificateAuditDataViaContextEvent(context);
			context.success();
			return;
		}
		context.attempted();

	}

	private Response createErrorResponse(AuthenticationFlowContext context, String subjectDN, String errorMessage,
			String... errorParameters) {

		return createResponse(context, subjectDN, false, errorMessage, errorParameters);
	}

	private Response createSuccessResponse(AuthenticationFlowContext context, String subjectDN) {
		return createResponse(context, subjectDN, true, null, null);
	}

	private Response createResponse(AuthenticationFlowContext context, String subjectDN, boolean isUserEnabled,
			String errorMessage, Object[] errorParameters) {

		final LoginFormsProvider form = context.form();
		if (errorMessage != null && errorMessage.trim().length() > 0) {
			final List<FormMessage> errors = new LinkedList<>();

			errors.add(new FormMessage(errorMessage));
			if (errorParameters != null) {

				for (final Object errorParameter : errorParameters) {
					if (errorParameter == null) {
						continue;
					}
					for (final String part : errorParameter.toString().split("\n")) {
						errors.add(new FormMessage(part));
					}
				}
			}
			form.setErrors(errors);
		}

		final MultivaluedMap<String, String> formData = new MultivaluedHashMap<>();
		formData.add("username", context.getUser() != null ? context.getUser().getUsername() : "unknown user");
		formData.add("subjectDN", subjectDN);
		formData.add("isUserEnabled", String.valueOf(isUserEnabled));

		form.setFormData(formData);

		return form.createX509ConfirmPage();
	}

	private void dumpContainerAttributes(AuthenticationFlowContext context) {

		final Map<String, Object> attributeNames = context.getSession().getAttributes();
		for (final String name : attributeNames.keySet()) {
			logger.tracef("[X509ClientCertificateAuthenticator:dumpContainerAttributes] \"%s\"", name);
		}
	}

	private boolean userEnabled(AuthenticationFlowContext context, UserModel user) {
		if (!user.isEnabled()) {
			context.getEvent().user(user);
			context.getEvent().error(Errors.USER_DISABLED);
			return false;
		}
		return true;
	}

	private boolean invalidUser(AuthenticationFlowContext context, UserModel user) {
		if (user == null) {
			context.getEvent().error(Errors.USER_NOT_FOUND);
			return true;
		}
		return false;
	}

	private void checkCreateuser(String id, String subjectDN, Map<String, String> config, ServiceUtil serviceUtil)
			throws Exception {
		final User user = new User();
		user.setUserId(id);
		user.setFullName(getFromRegEx(subjectDN, id, config.get(X509AuthenticatorFactory.FULL_NAME)));
		user.setEmail(getFromRegEx(subjectDN, id + "@" + config.get(X509AuthenticatorFactory.EMAIL_SUFFIX),
				config.get(X509AuthenticatorFactory.EMAIL)));
		user.setPassword(X509AuthenticatorFactory.DEFAULT_PASS_WORD + UUID.randomUUID().toString().substring(1, 5));
		final Role role = new Role();
		final String defaultRole = config.get(X509AuthenticatorFactory.DEFAULT_ROLE);
		List<String> admins = new ArrayList<>();
		try {
			admins = Arrays.asList(config.get(X509AuthenticatorFactory.ADMIN_WHITELIST).split(","));
		} catch (final Exception e) {
			logger.warn("Error while reading administrator white list");
		}
		if (admins.contains(user.getUserId())) {
			role.setId(Role.Type.ROLE_ADMINISTRATOR.name());
		} else {
			if (defaultRole != null && !"".equals(defaultRole)) {
				if (IdpLoginProcessor.AVAILABLE_ROLES.contains(defaultRole)) {
					role.setId(X509AuthenticatorFactory.DEFAULT_ROLE_VALUE);
				} else {
					role.setId(X509AuthenticatorFactory.DEFAULT_ROLE_VALUE);
				}
			} else {
				role.setId(X509AuthenticatorFactory.DEFAULT_ROLE_VALUE);
			}
		}
		if (config.get(X509AuthenticatorFactory.IMPORT_DN_AS_EXTRAFIELDS) != null
				&& Boolean.valueOf(config.get(X509AuthenticatorFactory.IMPORT_DN_AS_EXTRAFIELDS))) {
			try {
				final ObjectMapper mapper = new ObjectMapper();
				final ObjectNode node = mapper.createObjectNode();
				node.put("DN", subjectDN);
				user.setExtraFields(mapper.writeValueAsString(node));
			} catch (final Exception e) {
				logger.error("Could not add DN as extra fields", e);
			}
		}
		user.setRole(role);
		serviceUtil.createUser(masterFromUser(user), user);
	}

	private MasterUser masterFromUser(User user) {
		final MasterUser mUser = new MasterUser();
		mUser.setUserId(user.getUserId());
		mUser.setFullName(user.getFullName());
		mUser.setEmail(user.getEmail());
		mUser.setActive(true);
		mUser.setExtraFields(user.getExtraFields());
		mUser.setPassword(user.getPassword());
		return mUser;
	}

	private String getFromRegEx(String subjectDN, String defaultValue, String patternValue) {
		if (patternValue == null || "".equals(patternValue)) {
			return defaultValue;
		}
		String match = null;
		final String[] patternValues = patternValue.split(X509AuthenticatorFactory.REGEX_SEPARATOR);
		for (final String p : patternValues) {
			final Pattern pattern = Pattern.compile(p, Pattern.CASE_INSENSITIVE);
			final Matcher matcher = pattern.matcher(subjectDN);
			if (matcher.find()) {
				match = match == null ? matcher.group(1) : match + " " + matcher.group(1);
			}
		}
		return match == null ? defaultValue : match;
	}

}
