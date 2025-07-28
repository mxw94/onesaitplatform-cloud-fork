package com.minsait.onesait.platform.keycloak.authenticator;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.keycloak.bean.ServiceUtil;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

public class RegisterUserAuthenticationFactory implements AuthenticatorFactory, Authenticator {

	private static final String PASSWORD_REQUIRED = "passwordRequired";
	private static final String PROVIDER_ID = "register-user-onesaitplatform";
	private final String userRegisterAPI = System.getenv("REGISTER_USER_URL") == null
			? "http://controlpanelservice:18000/controlpanel/api/users"
			: System.getenv("REGISTER_USER_URL");
	
	private static final Logger logger = Logger.getLogger(RegisterUserAuthenticationFactory.class);
	private final OkHttpClient client = new OkHttpClient();
	private static final String API_KEY = System.getenv("API_KEY");
	private static final ObjectMapper MAPPER = new ObjectMapper();

	private final String PASSWORD_PATTERN = System.getenv("PASSWORD_PATTERN") == null
			? "(?=^.{10,255}$)((?=.*\\d)|(?=.*\\W+))(?![.\\n])(?=.*[A-Z])(?=.*[a-z])(?=.*[-@#!;_?¿$%^&+=.]).*$"
			: System.getenv("PASSWORD_PATTERN");
	
	private final String USERNAME_PATTERN = System.getenv("USERNAME_PATTERN") == null
	        ? "[\\p{IsLatin}a-zA-Z0-9_@.-]{4,}"
	        : System.getenv("USERNAME_PATTERN");
	
	private final String EMAIL_PATTERN = System.getenv("EMAIL_PATTERN") == null
	        ? "^[a-zA-Z0-9!#$%&'*+/=?^_`{|}~.-]+@[a-zA-Z0-9-]+\\.[a-zA-Z]{2,}$"
	        : System.getenv("EMAIL_PATTERN");


	 public static final String INVALID_USERNAME_LENGTH = "invalidUserLength";
	 public static final String INVALID_USERNAME_SPECIAL_CHARS = "invalidUserSpecialCharacters";
	 public static final String INVALID_USER_REGISTER = "invalidUserRegister";
	 public static final String FIELD_FIRST_NAME = "firstName";
	 public static final String FIELD_LAST_NAME = "lastName";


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
		return "Register user in onesait platform";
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
		return "Registers a user in the platform.";
	}

	@Override
	public List<ProviderConfigProperty> getConfigProperties() {
		return null;
	}

	@Override
	public void authenticate(AuthenticationFlowContext context) {
		final Response challenge = context.form().setAttribute(PASSWORD_REQUIRED, true).createRegistration();
		context.challenge(challenge);
	}

	@Override
	public void action(AuthenticationFlowContext context) {
		final ServiceUtil serviceUtil = new ServiceUtil(context.getSession());
		final EventBuilder event = context.getEvent();
		final MultivaluedMap<String, String> formData = context.getHttpRequest().getDecodedFormParameters();
		final User user = getUserFromFormData(context, formData);

		if (user != null) {
			try {
				final Request request = new Request.Builder().url(userRegisterAPI)
						.post(RequestBody.Companion.create(MAPPER.writeValueAsString(user),
								MediaType.get("application/json; charset=utf-8")))
						.header("X-OP-APIKey", API_KEY).build();
				final okhttp3.Response response = client.newCall(request).execute();
				if (!response.isSuccessful()) {
					final String responseText = response.body().string();
					logger.errorv("Error creating user {0} got status {1} with text {2}", user.getUsername(),
							response.code(), responseText);
					final Response challenge = context.form().addError(new FormMessage(null, INVALID_USER_REGISTER))
							.setAttribute(PASSWORD_REQUIRED, true).createRegistration();
					context.failureChallenge(AuthenticationFlowError.INVALID_USER, challenge);
					return;
				}
				logger.infov("User {0} created", user.getUsername());
				context.forkWithSuccessMessage(new FormMessage(Messages.ACCOUNT_UPDATED));
				return;
			} catch (final Exception e) {
				logger.errorf(e, "Error in creating user %s", user.getUsername());
				final Response challenge = context.form()
						.addError(new FormMessage(null, Messages.INTERNAL_SERVER_ERROR))
						.setAttribute(PASSWORD_REQUIRED, true).createRegistration();
				context.failureChallenge(AuthenticationFlowError.INVALID_USER, challenge);
				return;
			}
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

	private User getUserFromFormData(AuthenticationFlowContext context, MultivaluedMap<String, String> formData) {
	    final String username = formData.getFirst("username");
	    final String password = formData.getFirst("password");
	    final String passwordConfirm = formData.getFirst("password-confirm");
	    final String email = formData.getFirst("email");
	    final String firstName = formData.getFirst("firstName");
	    final String lastName = formData.getFirst("lastName");

	    List<FormMessage> errors = new ArrayList<>();
	    
	    if (firstName == null || firstName.isEmpty()) {
	        context.getEvent().error(Errors.USERNAME_MISSING);
	        errors.add(new FormMessage(FIELD_FIRST_NAME, Messages.MISSING_FIRST_NAME));
	    }
	    
	    if (lastName == null || lastName.isEmpty()) {
	    	context.getEvent().error(Errors.USERNAME_MISSING);
	        errors.add(new FormMessage(FIELD_LAST_NAME, Messages.MISSING_LAST_NAME));
	    }

	    if (username == null || username.isEmpty()) {
	        context.getEvent().error(Errors.USERNAME_MISSING);
	        errors.add(new FormMessage(Validation.FIELD_USERNAME, Messages.MISSING_USERNAME));
	    } else if (!isValidUsername(username, USERNAME_PATTERN)) {
	        if (username.length() < 4) {
	            context.getEvent().error(Errors.USERNAME_MISSING);
	            errors.add(new FormMessage(Validation.FIELD_USERNAME, INVALID_USERNAME_LENGTH));
	        } else if (containsUnsupportedCharacters(username)) {
	            context.getEvent().error(Errors.USERNAME_MISSING);
	            errors.add(new FormMessage(Validation.FIELD_USERNAME, INVALID_USERNAME_SPECIAL_CHARS));
	        } else {
	            context.getEvent().error(Errors.USERNAME_MISSING);
	            errors.add(new FormMessage(Validation.FIELD_USERNAME, Messages.INVALID_USERNAME));
	        }
	    } else if (isUsernameAlreadyExists(context, username)) {
	        context.getEvent().error(Errors.USERNAME_IN_USE);
	        errors.add(new FormMessage(Validation.FIELD_USERNAME, Messages.USERNAME_EXISTS));
	    }


	    if (password == null || password.isEmpty()) {
	        context.getEvent().error(Errors.PASSWORD_MISSING);
	        errors.add(new FormMessage(Validation.FIELD_PASSWORD, Messages.MISSING_PASSWORD));
	    } else if (passwordConfirm == null || passwordConfirm.isEmpty() || !password.equals(passwordConfirm)) {
	        context.getEvent().error(Errors.PASSWORD_CONFIRM_ERROR);
	        errors.add(new FormMessage(Validation.FIELD_PASSWORD_CONFIRM, Messages.NOTMATCH_PASSWORD));
	    } else if (!isValidPassword(passwordConfirm, PASSWORD_PATTERN)) {
	        context.getEvent().error(Errors.PASSWORD_REJECTED);
	        errors.add(new FormMessage(Validation.FIELD_PASSWORD_CONFIRM, Messages.INVALID_PASSWORD));
	    }

	    if (email == null || email.isEmpty()) {
	        context.getEvent().error(Errors.INVALID_EMAIL);
	        errors.add(new FormMessage(Validation.FIELD_EMAIL, Messages.MISSING_EMAIL));
	    } else if (!isValidEmail(email, EMAIL_PATTERN)) {
	        context.getEvent().error(Errors.INVALID_EMAIL);
	        errors.add(new FormMessage(Validation.FIELD_EMAIL, Messages.INVALID_EMAIL));
	    } else if (isEmailAlreadyExists(context, email)) {
	        context.getEvent().error(Errors.EMAIL_IN_USE);
	        errors.add(new FormMessage(Validation.FIELD_EMAIL, Messages.EMAIL_EXISTS));
	    }

	    if (!errors.isEmpty()) {
	        final Response challenge = context.form()
	                .setErrors(errors)
	                .setAttribute(PASSWORD_REQUIRED, true)
	                .createRegistration();
	        context.failureChallenge(AuthenticationFlowError.INVALID_USER, challenge);
	        return null;
	    }

	    final String fullName = (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
	    return new User(username, password, email, fullName, "ROLE_DATASCIENTIST", true);
	}


	public static class User {

		public User() {

		}

		public User(String username, String password, String mail, String fullName, String role, boolean active) {
			super();
			this.username = username;
			this.password = password;
			this.mail = mail;
			this.fullName = fullName;
			this.role = role;
			this.active = active;
		}

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getPassword() {
			return password;
		}

		public void setPassword(String password) {
			this.password = password;
		}

		public String getMail() {
			return mail;
		}

		public void setMail(String mail) {
			this.mail = mail;
		}

		public String getFullName() {
			return fullName;
		}

		public void setFullName(String fullName) {
			this.fullName = fullName;
		}

		public String getRole() {
			return role;
		}

		public void setRole(String role) {
			this.role = role;
		}

		public boolean isActive() {
			return active;
		}

		public void setActive(boolean active) {
			this.active = active;
		}

		private String username;
		private String password;
		private String mail;
		private String fullName;
		private String role;
		private boolean active;

	}

	public boolean isValidPassword(String data, String passwordPattern) {
		final Pattern pattern = Pattern.compile(passwordPattern);
		final Matcher matcher = pattern.matcher(data);
		return matcher.find();
	}
	
	public boolean isValidUsername(String username, String usernamePattern) {
	    final Pattern pattern = Pattern.compile(usernamePattern);
	    final Matcher matcher = pattern.matcher(username);
	    return matcher.matches(); 
	}
	
	private boolean containsUnsupportedCharacters(String username) {
	    final Pattern unsupportedCharactersPattern = Pattern.compile("[^a-zA-Z0-9@._-]");
	    return unsupportedCharactersPattern.matcher(username).find();
	}
	
	public boolean isValidEmail(String email, String emailPattern) {
	    final Pattern pattern = Pattern.compile(emailPattern);
	    final Matcher matcher = pattern.matcher(email);
	    return matcher.matches(); 
	}
	
	private boolean isUsernameAlreadyExists(AuthenticationFlowContext context, String username) {
	    return context.getSession().users().getUserByUsername(context.getRealm(), username) != null;
	}
	
	private boolean isEmailAlreadyExists(AuthenticationFlowContext context, String email) {
	    return context.getSession().users().getUserByEmail(context.getRealm(), email) != null;
	}



	
}
