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
package com.minsait.onesait.platform.config.model;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.minsait.onesait.platform.config.converters.GitlabConfigurationConverter;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;
import com.minsait.onesait.platform.git.GitlabConfiguration;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "CODE_PROJECT", uniqueConstraints = @UniqueConstraint(columnNames = { "IDENTIFICATION" }))
@Getter
@Setter
public class CodeProject extends OPResource {

	private static final long serialVersionUID = 1L;

	@Getter
	@Setter
	@Column(name = "NAME", nullable = false)
	private String name;

	@Column(name = "GITLAB_CONFIGURATION")
	@Convert(converter = GitlabConfigurationConverter.class)
	private GitlabConfiguration gitlabConfiguration;

	@Column(name = "GITLAB_REPOSITORY")
	private String gitlabRepository;

	@Column(name = "ACTIVE", nullable = false, columnDefinition = "boolean not null")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
	@NotNull
	private boolean active;

}
