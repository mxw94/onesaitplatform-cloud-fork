package com.minsait.onesait.platform.keycloak.db;

import java.io.Serializable;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

public class LowerCaseNamingStrategy implements PhysicalNamingStrategy, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public Identifier toPhysicalCatalogName(Identifier name, JdbcEnvironment jdbcEnvironment) {
		if (name != null && name.getText() != null) {
			return new Identifier(name.getText().toLowerCase(), name.isQuoted());
		} else {
			return name;
		}
	}

	@Override
	public Identifier toPhysicalSchemaName(Identifier name, JdbcEnvironment jdbcEnvironment) {
		if (name != null && name.getText() != null) {
			return new Identifier(name.getText().toLowerCase(), name.isQuoted());
		} else {
			return name;
		}
	}

	@Override
	public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment jdbcEnvironment) {
		if (name != null && name.getText() != null && jdbcEnvironment.getDialect().toString().contains("PostgreSQL")
				&& name.getText().equalsIgnoreCase("USER")) {
			return new Identifier("app_user", name.isQuoted());
		} else if (name != null && name.getText() != null) {
			return new Identifier(name.getText().toLowerCase(), name.isQuoted());
		} else {
			return name;
		}
	}

	@Override
	public Identifier toPhysicalSequenceName(Identifier name, JdbcEnvironment jdbcEnvironment) {
		if (name != null && name.getText() != null) {
			return new Identifier(name.getText().toLowerCase(), name.isQuoted());
		} else {
			return name;
		}
	}

	@Override
	public Identifier toPhysicalColumnName(Identifier name, JdbcEnvironment jdbcEnvironment) {
		if (name != null && name.getText() != null && jdbcEnvironment.getDialect().toString().contains("PostgreSQL")
				&& name.getText().equalsIgnoreCase("USER")) {
			return new Identifier("app_user", name.isQuoted());
		} else if (name != null && name.getText() != null) {
			return new Identifier(name.getText().toLowerCase(), name.isQuoted());
		} else {
			return name;
		}
	}

}
