package com.minsait.onesait.platform.keycloak.authenticator;

import java.util.ArrayList;
import java.util.List;

import org.keycloak.Config.Scope;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.AuthenticationExecutionModel.Requirement;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.services.ServicesLogger;

public class UserActiveValidatorFactory implements AuthenticatorFactory {
	protected static ServicesLogger logger = ServicesLogger.LOGGER;
	public static final String PROVIDER_ID = "user-active-validator";
	private static UserActiveValidator SINGLETON;

	@Override
	public Authenticator create(KeycloakSession session) {
		if (SINGLETON == null) {
			final String forcePasswordChange = System.getenv("FORCE_PSSW_CHANGE");
			SINGLETON = new UserActiveValidator(
					forcePasswordChange == null ? false : Boolean.valueOf(forcePasswordChange));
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
		return "User is active validation";
	}

	@Override
	public String getReferenceCategory() {
		return "User is active validation";
	}

	@Override
	public boolean isConfigurable() {
		return false;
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
		return "Validates that user is not blocked";
	}

	@Override
	public List<ProviderConfigProperty> getConfigProperties() {
		return new ArrayList<>();
	}

}
