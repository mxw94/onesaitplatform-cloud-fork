package com.minsait.onesait.platform.keycloak.authenticator;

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

public class VerticalChoiceRestAuthenticatorFactory implements AuthenticatorFactory {

	public static final String PROVIDER_ID = "vertical-choice-rest-authenticator";
	private static VerticalChoiceRestAuthenticator SINGLETON;
	private static final Logger logger = Logger.getLogger(VerticalChoiceRestAuthenticatorFactory.class);

	@Override
	public Authenticator create(KeycloakSession session) {
		if (SINGLETON == null) {
			SINGLETON = new VerticalChoiceRestAuthenticator();

		}
		return SINGLETON;
	}

	@Override
	public void init(Scope config) {
		// TODO Auto-generated method stub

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
		return "REST Vertical parameter";
	}

	@Override
	public String getReferenceCategory() {
		return "REST Vertical parameter";
	}

	@Override
	public boolean isConfigurable() {
		return false;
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
		return "Onesaitplatform vertical parameter validator";
	}

	@Override
	public List<ProviderConfigProperty> getConfigProperties() {
		// TODO Auto-generated method stub
		return null;
	}

}
