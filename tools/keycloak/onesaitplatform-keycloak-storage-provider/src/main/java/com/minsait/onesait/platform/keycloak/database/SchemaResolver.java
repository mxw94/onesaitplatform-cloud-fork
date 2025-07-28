package com.minsait.onesait.platform.keycloak.database;

import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import io.quarkus.hibernate.orm.runtime.tenant.TenantResolver;
import jakarta.enterprise.context.RequestScoped;

@PersistenceUnitExtension("onesaitplatform")
@RequestScoped
public class SchemaResolver implements TenantResolver {

	@Override
	public String getDefaultTenantId() {
		return MultitenancyContextHolder.getVertical();
	}

	@Override
	public String resolveTenantId() {
		return MultitenancyContextHolder.getVertical();
//		return MultitenancyContextHolder.SCHEMA_PREFIX + MultitenancyContextHolder.getVertical();
//		return MultitenancyContextHolder.DEFAULT_SCHEMA;
	}

}
