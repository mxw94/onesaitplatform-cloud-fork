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

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "DATA_MODEL")
@Configurable
public class DataModel extends OPResource implements Versionable<DataModel> {

	private static final long serialVersionUID = 1L;

	public enum MainType {
		GENERAL, SMART_DATA_MODEL, ASSET_TYPE, GSMA, JSON_LD
	}

	@Column(name = "JSON_SCHEMA", nullable = false)
	@NotNull
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Getter
	@Setter
	private String jsonSchema;

	@Column(name = "TYPE", length = 45, nullable = false)
	@NotNull
	@Setter
	@Getter
	private String type;

	public void setTypeEnum(DataModel.MainType type) {
		this.type = type.toString();
	}

	@Column(name = "DESCRIPTION", length = 255)
	@Setter
	@Getter
	private String description;

	@Column(name = "LABELS", length = 255)
	@Setter
	@Getter
	private String labels;

	@Column(name = "VERSION", nullable = false, columnDefinition = "integer default 1")
	@Setter
	@Getter
	private Integer version;

	@Column(name = "PUBLIC", nullable = false, columnDefinition = "boolean not null default false")
	@Setter
	@Getter
	private boolean isPublic;

	@PrePersist
	public void prePersist() {
		if (version == null) {
			version = 1;
		}
	}

	@JsonGetter("jsonSchema")
	public Object getjsonSchemaJson() {
		try {
			return new ObjectMapper().readTree(jsonSchema);
		} catch (final Exception e) {
			return jsonSchema;
		}
	}

	@JsonSetter("jsonSchema")
	public void setjsonSchemaJson(Object node) {
		try {
			jsonSchema = new ObjectMapper().writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			// NO-OP
		}
	}

	@Override
	public String fileName() {
		return getIdentification() + "_v" + version + "_" + type + ".yaml";
	}

	@Override
	public void setOwnerUserId(String userId) {
		final User u = new User();
		u.setUserId(userId);
		setUser(u);
	}

}
