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
package com.minsait.onesait.platform.bpm.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class BPMDatasourceConfig {
	
	@Value("${camunda.datasource.maximum-pool-size:-1}")
	private int MAX_DB_POOL_SIZE;
	
	@Value("${camunda.bpm.job-execution.max-pool-size:10}")
	private int MAX_JOB_POOL_SIZE;

	@Bean(name = "camundaBpmDataSource")
	@ConfigurationProperties(prefix = "camunda.datasource")
	public DataSource secondaryDataSource() {
		
		if(MAX_JOB_POOL_SIZE>=MAX_DB_POOL_SIZE) {
			throw new RuntimeException("Property \"camunda.bpm.job-execution.max-pool-size\" must be lower than \"camunda.datasource.hikari.maximum-pool-size\"");
		}
		
		return new HikariDataSource();
	}
}
