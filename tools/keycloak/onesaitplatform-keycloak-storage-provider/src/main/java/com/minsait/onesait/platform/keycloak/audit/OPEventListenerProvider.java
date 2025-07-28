package com.minsait.onesait.platform.keycloak.audit;

import java.io.IOException;

import org.jboss.logging.Logger;
import org.keycloak.events.Event;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventType;
import org.keycloak.events.admin.AdminEvent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.keycloak.audit.model.OPKeycloakAuditEvent;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class OPEventListenerProvider implements EventListenerProvider {

	private static final Logger logger = Logger.getLogger(OPEventListenerProvider.class);

	private final String routerUrl;
	private final boolean enableAudit;
	private static final int POOL_SIZE = 20;
	private static final ObjectMapper MAPPER = new ObjectMapper();
	private final OkHttpClient client = new OkHttpClient();

	public OPEventListenerProvider(String routerUrl, String enableAudit) {
		this.routerUrl = routerUrl;
		this.enableAudit = enableAudit == null ? false : Boolean.valueOf(enableAudit);

	}

	@Override
	public void close() {
	}

	@Override
	public void onEvent(Event event) {
		if (enableAudit) {
			try {
				final OPKeycloakAuditEvent auditEvent = new OPKeycloakAuditEvent(event);
				call(auditEvent);
				if (auditEvent.getLoggedUser() != null && (event.getType().equals(EventType.LOGIN)
						|| event.getType().equals(EventType.LOGIN_ERROR) || event.getType().equals(EventType.LOGOUT))) {
					replicateEventToLoggedUser(auditEvent);
				}
			} catch (final Exception e) {
				logger.infov("Could not audit event: {0}", e.getMessage());
			}
		}
	}

	@Override
	public void onEvent(AdminEvent event, boolean includeRepresentation) {
		if (enableAudit) {
			try {
				final OPKeycloakAuditEvent auditEvent = new OPKeycloakAuditEvent(event);
				call(auditEvent);
			} catch (final Exception e) {
				logger.infov("Could not audit event: {0}", e.getMessage());
			}
		}
	}

	private Response call(Object auditEvent) throws IOException {
		final RequestBody body = RequestBody.create(MAPPER.writeValueAsString(auditEvent),
				MediaType.parse("application/json"));
		final Request request = new Request.Builder().url(routerUrl).post(body).build();
		final Response response = client.newCall(request).execute();
		response.body().string();
		logger.info(response);
		return response;
	}

	private void replicateEventToLoggedUser(OPKeycloakAuditEvent event) {
		event.setUser(event.getLoggedUser());
		try {
			call(event);
		} catch (final IOException e) {
			logger.infov("Could not audit event: {0}", e.getMessage());
		}
	}

}
