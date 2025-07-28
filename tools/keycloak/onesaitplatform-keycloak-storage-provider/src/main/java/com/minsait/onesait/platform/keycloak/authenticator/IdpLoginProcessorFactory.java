package com.minsait.onesait.platform.keycloak.authenticator;

import java.util.ArrayList;
import java.util.List;

import org.jboss.logging.Logger;
import org.keycloak.Config.Scope;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.AuthenticationExecutionModel.Requirement;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.provider.ProviderConfigProperty;

public class IdpLoginProcessorFactory implements AuthenticatorFactory {
	public static final String USERNAME = "username";
	public static final String EMAIL = "email";
	public static final String FULL_NAME = "fullName";
	public static final String EXTRA_FIELDS = "extraFields";
	public static final String ADMIN_WHITELIST = "admin.whitelist";
	public static final String PROVIDER_ID = "idp-login-processor";
	public static final String DEFAULT_ROLE = "default-role";
	public static final String EMAIL_BACKUP = "email_backup";
	private static IdpLoginProcessor SINGLETON;
	private static final Logger logger = Logger.getLogger(IdpLoginProcessorFactory.class);

	@Override
	public Authenticator create(KeycloakSession session) {
		if (SINGLETON == null) {
			SINGLETON = new IdpLoginProcessor();

		}
		return SINGLETON;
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
		return "Process IDP login callback";
	}

	@Override
	public String getReferenceCategory() {
		return "ProcessIDPLoginCallback";
	}

	private static final List<ProviderConfigProperty> configProperties = new ArrayList<ProviderConfigProperty>();
	static {
		ProviderConfigProperty property;
		property = new ProviderConfigProperty();
		property.setName(USERNAME);
		property.setLabel(USERNAME);
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText(
				"This configuration will be used to import user's username attribute from SAML identity brokering. For example: username -> uid");
		configProperties.add(property);
		property = new ProviderConfigProperty();
		property.setName(EMAIL);
		property.setLabel(EMAIL);
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText(
				"This configuration will be used to import user's email attribute from SAML identity brokering. For example:  email -> email");
		configProperties.add(property);
		property = new ProviderConfigProperty();
		property.setName(EMAIL_BACKUP);
		property.setLabel(EMAIL_BACKUP);
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setDefaultValue("email");
		property.setHelpText(
				"This configuration will be used to import user's email attribute if main email attribute is not found on assertion");
		configProperties.add(property);
		property = new ProviderConfigProperty();
		property.setName(FULL_NAME);
		property.setLabel("name/fullName");
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText(
				"This configuration will be used to import user's name attribute from SAML identity brokering. For example: name -> sAMAccountName");
		configProperties.add(property);
		property = new ProviderConfigProperty();
		property.setName(EXTRA_FIELDS);
		property.setLabel("user_extra_fields_attributes");
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText("Name of saml attributes to be saved in user extra fields, separated by commas.");
		configProperties.add(property);
		property = new ProviderConfigProperty();
		property.setName(ADMIN_WHITELIST);
		property.setLabel("admins whitelist");
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText("List of users separated by commas that will be granted ROLE_ADMINISTRATOR");
		configProperties.add(property);
		property = new ProviderConfigProperty();
		property.setName(DEFAULT_ROLE);
		property.setLabel("default import role");
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText(
				"Sets the default role for imported users (non whitelisted admins). Available roles are: ROLE_USER, ROLE_DEVELOPER, ROLE_DATAVIEWER, ROLE_DATASCIENTIST");
		configProperties.add(property);
	}

	@Override
	public boolean isConfigurable() {
		return true;
	}

	@Override
	public Requirement[] getRequirementChoices() {
		return new Requirement[] { AuthenticationExecutionModel.Requirement.REQUIRED };
	}

	@Override
	public boolean isUserSetupAllowed() {
		return false;
	}

	@Override
	public String getHelpText() {
		return "Process IDP login callback for user replication in Configdb";
	}

	@Override
	public List<ProviderConfigProperty> getConfigProperties() {
		return configProperties;
	}

}
