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
package com.minsait.onesait.platform.config.model;

import java.util.HashSet;
import java.util.Set;

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "API_OPERATION")
@Configurable
public class ApiOperation extends AuditableEntityWithUUID {

	private static final long serialVersionUID = 1L;

	public enum Type {
		PUT, POST, GET, DELETE;
	}

	@ManyToOne
	@JoinColumn(name = "API_ID", referencedColumnName = "ID", nullable = false)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	@JsonIgnore
	private Api api;

	@OneToMany(mappedBy = "apiOperation", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<ApiQueryParameter> apiqueryparameters = new HashSet<>();

	@Column(name = "IDENTIFICATION", length = 50, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String identification;

	@Column(name = "DESCRIPTION", length = 512, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String description;

	@Column(name = "OPERATION", length = 50, nullable = false)
	@NotNull
	@Getter
	@Setter
	@Enumerated(EnumType.STRING)
	private Type operation;

	@Column(name = "ENDPOINT", length = 512)
	@Getter
	@Setter
	private String endpoint;

	@Column(name = "BASE_PATH", length = 512)
	@Getter
	@Setter
	private String basePath;

	@Column(name = "PATH", length = 512)
	@Getter
	@Setter
	private String path;

	@Column(name = "POST_PROCESS")
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Getter
	@Setter
	private String postProcess;

	@JsonSetter("apiqueryparameters")
	public void setApiQueryParametersJson(Set<ApiQueryParameter> apiqueryparameters) {
		apiqueryparameters.forEach(s -> {
			s.setApiOperation(this);
			this.apiqueryparameters.add(s);
		});
	}
}
