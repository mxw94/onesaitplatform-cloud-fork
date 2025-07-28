package com.minsait.onesait.platform.keycloak.database;

public class MultitenancyContextHolder {

	private static final ThreadLocal<String> VERTICAL_CONTEXT = new ThreadLocal<>();
	public static final String DEFAULT_VERTICAL = "onesaitplatform";
	public static final String MASTER_VERTICAL = "master";
	public static final String DEFAULT_SCHEMA = "onesaitplatform_config";
	public static final String SCHEMA_PREFIX = "onesaitplatform_config_";

	public static void setVertical(String vertical) {
		VERTICAL_CONTEXT.set(vertical);
	}

	public static String getVertical() {
		final String vertical = VERTICAL_CONTEXT.get();
		if (vertical != null && !"".equals(vertical)) {
			return vertical;
		} else {
			return DEFAULT_VERTICAL;
		}
	}

	public static void clear() {
		VERTICAL_CONTEXT.remove();
	}

	public static String getSchemaFromVertical(String vertical) {
		if (MultitenancyContextHolder.DEFAULT_VERTICAL.equals(vertical)
				|| MultitenancyContextHolder.MASTER_VERTICAL.equals(vertical)) {
			return MultitenancyContextHolder.DEFAULT_SCHEMA;
		} else {
			return MultitenancyContextHolder.SCHEMA_PREFIX + vertical;
		}
	}
}
