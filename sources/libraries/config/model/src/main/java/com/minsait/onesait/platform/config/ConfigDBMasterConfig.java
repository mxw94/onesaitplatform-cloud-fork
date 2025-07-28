/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2024 SPAIN
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *      http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.minsait.onesait.platform.config;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.eclipse.persistence.config.PersistenceUnitProperties;
import org.eclipse.persistence.config.TargetDatabase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Scope;
import org.springframework.core.Ordered;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.EclipseLinkJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.minsait.onesait.platform.commons.security.PasswordEncoder;
import com.minsait.onesait.platform.multitenant.Tenant2SchemaMapper;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.persistence.EntityManagerFactory;
import lombok.extern.slf4j.Slf4j;

@Configuration
@EnableJpaRepositories(basePackages = { "com.minsait.onesait.platform.multitenant.config.repository",
		"com.minsait.onesait.platform.multitenant.config.model" }, entityManagerFactoryRef = "masterEntityManagerFactory", transactionManagerRef = "masterTransactionManager")
@EnableTransactionManagement
@EnableJpaAuditing
@ComponentScan(value = "com.minsait.onesait.platform.multitenant.config")
@Slf4j
@AutoConfigureOrder(Ordered.HIGHEST_PRECEDENCE)
public class ConfigDBMasterConfig {

	private static final String DEFAULT_DS_BEAN_NAME = "defaultDS";

	@Autowired
	private Tenant2SchemaMapper schemaMapper;
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Value("${spring.datasource.hikari.driver-class-name:com.mysql.jdbc.Driver}")
	private String datasourceDriveClassName;
	@Value("${spring.jpa.properties.eclipselink.show_sql:false}")
	private boolean showSQL;
	@Value("${spring.jpa.properties.eclipselink.format_sql:false}")
	private boolean formatSQL;
	@Value("${spring.jpa.properties.eclipselink.ddl-auto:none}")
	private String ddlAutoMode;
	@Value("${master.datasource.hikari.driver-class-name:com.mysql.jdbc.Driver}")
	private String masterDatasourceDriveClassName;

	public static final String PERSISTENCE_UNIT_NAME_TENANT = "onesaitplatform";
	public static final String CONFIGDB_TENANT_ENVVAR = "CONFIGDB_SCHEMA";

	@Bean(name = "masterDataSource")
	@Primary
	@ConfigurationProperties(prefix = "master.datasource.hikari")
	public DataSource masterDataSource() {
		return new HikariDataSource();
	}

	@Bean(name = "masterEntityManagerFactory")
	public LocalContainerEntityManagerFactoryBean masterEntityManagerFactory() {
		final LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
		em.setDataSource(masterDataSource());
		em.setPackagesToScan("com.minsait.onesait.platform.multitenant.config.model",
				"com.minsait.onesait.platform.config.converters");
		em.setPersistenceUnitName("onesaitPlatform-masterdb");
		final EclipseLinkJpaVendorAdapter vendorAdapter = new EclipseLinkJpaVendorAdapter();
		vendorAdapter.setGenerateDdl(true);
		em.setJpaVendorAdapter(vendorAdapter);

		final Map<String, Object> properties = new LinkedHashMap<>();
		properties.putAll(jpaProperties().getProperties());
		properties.put("eclipselink.cache.shared.default", "false");

		if (masterDatasourceDriveClassName.contains("postgresql")) {
			properties.put("eclipselink.session.customizer",
					"com.minsait.onesait.platform.config.converters.PostgresNamingStrategy");
		} else if (masterDatasourceDriveClassName.contains("mysql")) {
			properties.put("eclipselink.session.customizer",
					"com.minsait.onesait.platform.config.converters.LowerCaseNamingStrategy");
		}

		em.setJpaPropertyMap(properties);
		return em;
	}

	@Bean(name = "masterTransactionManager")
	public PlatformTransactionManager masterTransactionManager(
			@Qualifier("masterEntityManagerFactory") EntityManagerFactory emf) {
		log.info("Loaded master transaction manager");
		final JpaTransactionManager transactionManager = new JpaTransactionManager();
		transactionManager.setEntityManagerFactory(emf);
		return transactionManager;
	}

	@Bean
	public PersistenceExceptionTranslationPostProcessor exceptionTranslation() {
		log.info("Loaded master PersistenceExceptionTranslationPostProcessor");
		return new PersistenceExceptionTranslationPostProcessor();
	}

	@Bean
	@Primary
	@ConfigurationProperties("spring.jpa")
	public JpaProperties jpaProperties() {
		return new JpaProperties();
	}

	@Bean(name = "jpaVendorAdapter")
	public JpaVendorAdapter jpaVendorAdapter() {
		log.info("Loaded tenant jpaVendorAdapter");
		return new EclipseLinkJpaVendorAdapter();
	}

	@Bean(name = "transactionManager")
	@Primary
	public PlatformTransactionManager transactionManager(
			@Qualifier("entityManagerFactory") EntityManagerFactory tenantEntityManager) {
		log.info("Loaded tenant transactionManager");
		final JpaTransactionManager transactionManager = new JpaTransactionManager();
		transactionManager.setEntityManagerFactory(tenantEntityManager);
		return transactionManager;
	}

	/**
	 * Creates the entity manager factory bean which is required to access the JPA
	 * functionalities provided by the JPA persistence provider, i.e. Hibernate in
	 * this case.
	 *
	 * @param connectionProvider
	 * @param tenantResolver
	 * @return
	 */
	@Bean(name = "entityManagerFactory")
	@Primary
	public LocalContainerEntityManagerFactoryBean entityManagerFactory(@Qualifier("tenantsDS") DataSource dataSource) {

		log.info("tenantEntityManagerFactory setting up!");
		final LocalContainerEntityManagerFactoryBean emfBean = new LocalContainerEntityManagerFactoryBean();
		// All tenant related entities, repositories and service classes must be scanned
		emfBean.setPackagesToScan("com.minsait.onesait.platform.config");

		emfBean.setJpaVendorAdapter(jpaVendorAdapter());

		emfBean.setPersistenceUnitName(PERSISTENCE_UNIT_NAME_TENANT);
		final Map<String, Object> properties = new HashMap<>();
		if (datasourceDriveClassName.contains("postgresql")) {
			properties.put(PersistenceUnitProperties.TARGET_DATABASE, TargetDatabase.PostgreSQL);
			properties.put("eclipselink.session.customizer",
					"com.minsait.onesait.platform.config.converters.PostgresNamingStrategy");
		} else {
			properties.put(PersistenceUnitProperties.TARGET_DATABASE, TargetDatabase.MariaDB);
			properties.put("eclipselink.session.customizer",
					"com.minsait.onesait.platform.config.converters.LowerCaseNamingStrategy");
		}
		properties.put("eclipselink.logging.level.sql", showSQL ? "FINE" : "INFO");
		properties.put("eclipselink.logging.parameters", formatSQL ? "true" : "false");
		properties.put("eclipselink.cache.shared.default", "false");
		properties.put(PersistenceUnitProperties.DDL_GENERATION, ddlAutoMode);
		properties.putAll(jpaProperties().getProperties());
		emfBean.setDataSource(dataSource);
		emfBean.setJpaPropertyMap(properties);
		log.info("tenantEntityManagerFactory set up successfully!");
		return emfBean;
	}

	@ConfigurationProperties("spring.datasource.hikari")
	@Bean(DEFAULT_DS_BEAN_NAME)
	@Scope("prototype")
	public DataSource defaultDS() {
		return new HikariDataSource();
	}

}
