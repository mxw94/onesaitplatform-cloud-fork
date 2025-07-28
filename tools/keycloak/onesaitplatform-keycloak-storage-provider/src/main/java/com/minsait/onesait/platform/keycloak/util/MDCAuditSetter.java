package com.minsait.onesait.platform.keycloak.util;

import org.jboss.logmanager.MDC;

public class MDCAuditSetter {

	public static final String AUDIT_LOGGER_NAME = "AUDITORIA";
	public static final String LOGIN_OK = "LOGINOK";
	public static final String LOGIN_ERR_USER = "LOGINERRUSER";
	public static final String LOGIN_ERR_PASS = "LOGINERRPASS";
	public static final String LOGIN_USER_LOCK = "LOGINUSERLOCK";
	public static final String LOGIN_PASS_UPDATED = "LOGINPASSUPDATED";

	public static void setUsername(String username) {
		MDC.put("username", username);
	}

	public static void setClientIP(String clientIp) {
		MDC.put("clientIp", clientIp);
	}
}
