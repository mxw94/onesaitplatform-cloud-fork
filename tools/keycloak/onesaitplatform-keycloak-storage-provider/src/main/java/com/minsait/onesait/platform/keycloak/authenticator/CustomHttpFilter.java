package com.minsait.onesait.platform.keycloak.authenticator;

import java.io.IOException;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.ext.Provider;

import com.minsait.onesait.platform.keycloak.util.MDCAuditSetter;

@Provider
public class CustomHttpFilter implements ContainerRequestFilter {

	@Override
	public void filter(ContainerRequestContext requestContext) throws IOException {

		final String forwardedFor = requestContext.getHeaderString("X-Forwarded-For");
		if (forwardedFor != null) {
			MDCAuditSetter.setClientIP(forwardedFor);
		}

	}

}
