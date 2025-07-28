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

public class PostLoginIdpRealmProcessorFactory implements AuthenticatorFactory {

	public static final String PROVIDER_ID = "post-login-idp-realm-processor";
	private static PostLoginIdpRealmProcessor SINGLETON;
	private static final Logger logger = Logger.getLogger(PostLoginIdpRealmProcessorFactory.class);

	public static final String CLIENT_ID = "client-id";
	public static final String ROLE = "role";

	@Override
	public Authenticator create(KeycloakSession session) {
		if (SINGLETON == null) {
			SINGLETON = new PostLoginIdpRealmProcessor();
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
		return "Process IDP login add to realm callback";
	}

	@Override
	public String getReferenceCategory() {
		return "Process IDP login add to realm callback";
	}

	@Override
	public boolean isConfigurable() {
		return true;
	}

	@Override
	public Requirement[] getRequirementChoices() {
		final Requirement[] choices = { AuthenticationExecutionModel.Requirement.REQUIRED };
		return choices;
	}

	@Override
	public boolean isUserSetupAllowed() {
		return true;
	}

	@Override
	public String getHelpText() {
		return "Process IDP login callback for adding user to realm";
	}

	private static final List<ProviderConfigProperty> configProperties = new ArrayList<ProviderConfigProperty>();
	static {
		ProviderConfigProperty property;
		property = new ProviderConfigProperty();
		property.setName(CLIENT_ID);
		property.setLabel(CLIENT_ID);
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText("This configuration will be used to add user to a platform realm.");
		configProperties.add(property);
		property = new ProviderConfigProperty();
		property.setName(ROLE);
		property.setLabel(ROLE);
		property.setType(ProviderConfigProperty.STRING_TYPE);
		property.setHelpText("This configuration will be used to set a user role on the platform realm.");
		configProperties.add(property);
	}

	@Override
	public List<ProviderConfigProperty> getConfigProperties() {
		return configProperties;
	}

}
