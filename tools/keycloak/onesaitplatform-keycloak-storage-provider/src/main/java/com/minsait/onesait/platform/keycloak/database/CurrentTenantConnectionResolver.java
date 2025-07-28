package com.minsait.onesait.platform.keycloak.database;

import java.sql.SQLException;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.hibernate.engine.jdbc.connections.spi.ConnectionProvider;

import io.agroal.api.AgroalDataSource;
import io.agroal.api.configuration.supplier.AgroalConnectionFactoryConfigurationSupplier;
import io.agroal.api.configuration.supplier.AgroalConnectionPoolConfigurationSupplier;
import io.agroal.api.configuration.supplier.AgroalDataSourceConfigurationSupplier;
import io.agroal.api.security.NamePrincipal;
import io.agroal.api.security.SimplePassword;
import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import io.quarkus.hibernate.orm.runtime.customized.QuarkusConnectionProvider;
import io.quarkus.hibernate.orm.runtime.tenant.TenantConnectionResolver;
import jakarta.enterprise.context.ApplicationScoped;

@PersistenceUnitExtension("onesaitplatform")
@ApplicationScoped
public class CurrentTenantConnectionResolver implements TenantConnectionResolver {

	@ConfigProperty(name = "quarkus.datasource.onesaitplatform.username")
	private String username;

	@ConfigProperty(name = "quarkus.datasource.onesaitplatform.password")
	private String password;

	@ConfigProperty(name = "quarkus.datasource.onesaitplatform.jdbc.url")
	private String jdbcURL;

	@ConfigProperty(name = "quarkus.datasource.onesaitplatform.jdbc.max-size")
	private Integer maxSize;

	public CurrentTenantConnectionResolver() {
	}

	@Override
	public ConnectionProvider resolve(String tenantId) {

		return new QuarkusConnectionProvider(createDatasource(tenantId));
	}

	private AgroalDataSource createDatasource(String tenantId) {

		try {

			final AgroalDataSourceConfigurationSupplier dataSourceConfiguration = new AgroalDataSourceConfigurationSupplier();

			final AgroalConnectionPoolConfigurationSupplier poolConfiguration = dataSourceConfiguration
					.connectionPoolConfiguration();

			poolConfiguration.initialSize(2).maxSize(maxSize).minSize(2).maxLifetime(Duration.of(2, ChronoUnit.MINUTES))
					.acquisitionTimeout(Duration.of(30, ChronoUnit.SECONDS));

			final AgroalConnectionFactoryConfigurationSupplier connectionFactoryConfiguration = poolConfiguration
					.connectionFactoryConfiguration();

			connectionFactoryConfiguration
					.jdbcUrl(jdbcURL.replace(MultitenancyContextHolder.DEFAULT_SCHEMA,
							MultitenancyContextHolder.getSchemaFromVertical(tenantId)))
					.credential(new NamePrincipal(username)).credential(new SimplePassword(password));

			final AgroalDataSource datasource = AgroalDataSource.from(dataSourceConfiguration.get());
			return datasource;
		} catch (final SQLException ex) {
			throw new IllegalStateException(
					"Failed to create a new data source based on the existing datasource configuration", ex);
		}
	}

}
