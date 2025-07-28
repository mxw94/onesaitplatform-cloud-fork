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

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.sql.DataSource;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.Tenant2SchemaMapper;
import com.minsait.onesait.platform.multitenant.config.model.Vertical;
import com.minsait.onesait.platform.multitenant.config.repository.VerticalRepository;
import com.minsait.onesait.platform.multitenant.util.DataSourceUtil;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TenantRoutingDataSource extends AbstractRoutingDataSource {

	@Setter
	private VerticalRepository verticalRepository;
	@Setter
	private DataSourceUtil dataSourceUtil;
	@Setter
	@Getter
	private Map<Object, DataSource> resolvedDataSources;
	@Nullable
	private DataSource resolvedDefaultDataSource;

	public TenantRoutingDataSource() {
		super();
		this.resolvedDataSources = new TreeMap<>();
	}

	@Override
	protected DataSource determineTargetDataSource() {
		Assert.notNull(resolvedDataSources, "DataSource router not initialized");
		final Object lookupKey = determineCurrentLookupKey();
		if (!resolvedDataSources.containsKey(lookupKey)) {
			final List<Vertical> verticals = verticalRepository.findAll();
			verticals.forEach(
					v -> resolvedDataSources.put(v.getSchema(), dataSourceUtil.createAndConfigureDataSource(v)));
		}
		DataSource dataSource = resolvedDataSources.get(lookupKey);
		if (dataSource == null) {
			dataSource = this.resolvedDefaultDataSource;
		}
		if (dataSource == null) {
			throw new IllegalStateException("Cannot determine target DataSource for lookup key [" + lookupKey + "]");
		}
		return dataSource;
	}

	@Override
	protected Object determineCurrentLookupKey() {
		final String tenant = MultitenancyContextHolder.getVerticalSchema();
		return StringUtils.hasText(tenant) ? tenant : Tenant2SchemaMapper.DEFAULT_SCHEMA;
	}

	@Override
	public void initialize() {
		if (this.resolvedDataSources == null) {
			throw new IllegalArgumentException("Property 'resolvedDataSources' is required");
		}
		if (this.resolvedDefaultDataSource == null) {
			this.resolvedDefaultDataSource = dataSourceUtil.createDefaultDatasource();
			this.resolvedDataSources.put(Tenant2SchemaMapper.DEFAULT_SCHEMA, this.resolvedDefaultDataSource);

		}
	}

}
