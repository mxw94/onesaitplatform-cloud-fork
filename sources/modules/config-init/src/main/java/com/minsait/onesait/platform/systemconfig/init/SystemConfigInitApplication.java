/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2023 SPAIN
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
package com.minsait.onesait.platform.systemconfig.init;

import java.util.Optional;

import org.junit.FixMethodOrder;
import org.junit.runners.MethodSorters;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

import com.minsait.onesait.platform.config.ConfigDBMasterConfig;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.Tenant2SchemaMapper;

@SpringBootApplication
@ComponentScan(basePackages = "com.minsait.onesait.platform")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class SystemConfigInitApplication {

	public static void main(String[] args) {
		try {
			Optional.ofNullable(System.getenv().get(ConfigDBMasterConfig.CONFIGDB_TENANT_ENVVAR)).ifPresent(s -> {
				MultitenancyContextHolder.setVerticalSchema(s);
				MultitenancyContextHolder.setTenantName(
						Tenant2SchemaMapper.defaultTenantName(Tenant2SchemaMapper.extractVerticalNameFromSchema(s)));
			});
			SpringApplication.run(SystemConfigInitApplication.class, args);
		} catch (final Exception e) {
			System.out.println(e);
			e.printStackTrace();
		} finally {
			System.exit(0);
		}
	}
}
