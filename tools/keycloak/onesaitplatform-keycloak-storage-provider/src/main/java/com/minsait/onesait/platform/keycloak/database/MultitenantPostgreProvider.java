package com.minsait.onesait.platform.keycloak.database;

import java.sql.Connection;
import java.sql.SQLException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.hibernate.service.spi.ServiceRegistryAwareService;
import org.hibernate.service.spi.ServiceRegistryImplementor;
import org.postgresql.ds.PGSimpleDataSource;

public class MultitenantPostgreProvider implements MultiTenantConnectionProvider, ServiceRegistryAwareService {

	private static final long serialVersionUID = 1L;
	private DataSource dataSource;
	private static final String JNDI_PREFIX = "java:/jboss/datasources/OSP";

	@Override
	@SuppressWarnings("rawtypes")
	public boolean isUnwrappableAs(Class arg0) {
		return false;
	}

	@Override
	public <T> T unwrap(Class<T> arg0) {
		return null;
	}

	@Override
	public void injectServices(ServiceRegistryImplementor sr) {
		try {
			final Context init = new InitialContext();
			dataSource = (DataSource) init.lookup("java:/jboss/datasources/OSPDS");
		} catch (final NamingException e) {
			throw new RuntimeException(e);
		}

	}

	@Override
	public Connection getAnyConnection() throws SQLException {
		return dataSource.getConnection();
	}

	@Override
	public Connection getConnection(String tenantIdentifier) throws SQLException {
		if (getSchemaFromVertical(tenantIdentifier).equals(MultitenancyContextHolder.DEFAULT_SCHEMA)) {
			return getAnyConnection();
		} else {
			Context init = null;
			try {
				init = new InitialContext();
				return ((DataSource) init.lookup(JNDI_PREFIX + tenantIdentifier)).getConnection();
			} catch (final Exception e) {
				final DataSource ds = getPGDatasource(tenantIdentifier);
				try {
					if(init == null) {
						init = new InitialContext();
					}
					init.bind(JNDI_PREFIX + tenantIdentifier, ds);
				} catch (final NamingException e1) {
					throw new RuntimeException(e);
				}
				return ds.getConnection();
			}
		}
	}

	@Override
	public void releaseAnyConnection(Connection connection) throws SQLException {
		connection.close();

	}

	@Override
	public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
		releaseAnyConnection(connection);
	}

	@Override
	public boolean supportsAggressiveRelease() {
		return false;
	}

	private DataSource getPGDatasource(String tenant) {
		final PGSimpleDataSource ds = new PGSimpleDataSource();
		ds.setUser(System.getenv("DB_USER"));
		ds.setPassword(System.getenv("DB_PASSWORD"));
		ds.setURL(System.getenv("JDBC_CONFIG_URL").replace(MultitenancyContextHolder.DEFAULT_SCHEMA,
				getSchemaFromVertical(tenant)));
		return ds;
	}

	private String getSchemaFromVertical(String vertical) {
		if (MultitenancyContextHolder.DEFAULT_VERTICAL.equals(vertical)
				|| MultitenancyContextHolder.MASTER_VERTICAL.equals(vertical)) {
			return MultitenancyContextHolder.DEFAULT_SCHEMA;
		} else {
			return MultitenancyContextHolder.SCHEMA_PREFIX + vertical;
		}
	}

}
