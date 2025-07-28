package com.minsait.onesait.platform.keycloak.audit;

import org.keycloak.Config.Scope;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventListenerProviderFactory;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;

public class OPEventListenerProviderFactory implements EventListenerProviderFactory {

	private static final String AUDIT_LISTENER_ID = "onesaitplatform_audit_listener";
	private static OPEventListenerProvider SINGLETON;
	private static final String ROUTER_DEFAULT_URL = "http://localhost:20000/router/audit";
	private static final String ROUTER_DOCKER_URL = "http://routerservice:20000/router/audit";

	@Override
	public EventListenerProvider create(KeycloakSession session) {
		if (SINGLETON == null) {
			final String router = System.getenv("ROUTER_URL");
			final String enableAudit = System.getenv("ENABLE_AUDIT");
			SINGLETON = new OPEventListenerProvider(router == null ? ROUTER_DEFAULT_URL : router + "/router/audit",
					enableAudit);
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
		return AUDIT_LISTENER_ID;
	}

}
