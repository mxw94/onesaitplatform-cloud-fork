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

public class LDAPImportFactory implements AuthenticatorFactory {

	public static final String PROVIDER_ID = "ldap-import-authenticator";
	private static LDAPImport SINGLETON;
	private static final Logger logger = Logger.getLogger(LDAPImportFactory.class);

	public static final String CLIENT_ID = "client-id";
	public static final String DEFAULT_ROLE = "default_role";
	public static final String ADMIN_WHITELIST = "admin_whitelist";
	public static final String GROUP_WHITELIST = "group_whitelist";

	@Override
	public Authenticator create(KeycloakSession session) {
		if (SINGLETON == null) {
			SINGLETON = new LDAPImport();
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
		return "LDAP import utility";
	}

	@Override
	public String getReferenceCategory() {
		return "LDAP import utility";
	}

	@Override
	public boolean isConfigurable() {
		return true;
	}

	@Override
	public Requirement[] getRequirementChoices() {
		final Requirement[] choices = { AuthenticationExecutionModel.Requirement.REQUIRED,
				AuthenticationExecutionModel.Requirement.DISABLED };
		return choices;
	}

	@Override
	public boolean isUserSetupAllowed() {
		return true;
	}

	@Override
	public String getHelpText() {
		return "LDAP import utility. Import user upon LDAP authentication";
	}

	private static final List<ProviderConfigProperty> configProperties = new ArrayList<ProviderConfigProperty>();
	static {
		ProviderConfigProperty property;
		property = new ProviderConfigProperty();
		property.setName(DEFAULT_ROLE);
		property.setLabel(DEFAULT_ROLE);
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText("Default role assigned to users");
		configProperties.add(property);
		property = new ProviderConfigProperty();
		property.setName(ADMIN_WHITELIST);
		property.setLabel(ADMIN_WHITELIST);
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText("List of users that will be imported as ROLE_ADMINISTRATOR, separated by commas");
		configProperties.add(property);
		property = new ProviderConfigProperty();
		property.setName(GROUP_WHITELIST);
		property.setLabel(GROUP_WHITELIST);
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText("List of groups whose users will be imported, separated by commas");
		configProperties.add(property);
	}

	@Override
	public List<ProviderConfigProperty> getConfigProperties() {
		return configProperties;
	}

}
