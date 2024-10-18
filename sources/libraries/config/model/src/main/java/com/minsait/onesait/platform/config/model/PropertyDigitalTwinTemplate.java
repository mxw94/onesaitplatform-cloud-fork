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

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "PROPERTY_DIGITAL_TWIN_TEMPLATE")
public class PropertyDigitalTwinTemplate extends AuditableEntityWithUUID {

	private static final long serialVersionUID = 1L;

	public enum Type {
		STRING, BOOLEAN, OBJECT, ONTOLOGY, DOUBLE, DATE, INTEGER
	}

	@ManyToOne
	@JoinColumn(name = "TEMPLATE_ID", referencedColumnName = "ID", nullable = false)
	@Getter
	@Setter
	@JsonIgnore
	private DigitalTwinTemplate templateId;

	@Column(name = "NAME", length = 50, unique = false, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String name;

	@Column(name = "TYPE", length = 50, nullable = false)
	@Enumerated(EnumType.STRING)
	@NotNull
	@Getter
	@Setter
	private Type type;

	@Column(name = "READ_ONLY", nullable = false, columnDefinition = "boolean not null")
	@NotNull
	@Getter
	@Setter
	private boolean readOnly;

	@Column(name = "WRITE_ONLY", nullable = false, columnDefinition = "boolean not null")
	@NotNull
	@Getter
	@Setter
	private boolean writeOnly;

	@Column(name = "DESCRIPTION", length = 512)
	@Getter
	@Setter
	private String description;

	@Column(name = "UNIT", length = 50)
	@Getter
	@Setter
	private String unit;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof PropertyDigitalTwinTemplate)) {
			return false;
		}
		return getName() != null && getName().equals(((PropertyDigitalTwinTemplate) o).getName());
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(getName());
	}
}
