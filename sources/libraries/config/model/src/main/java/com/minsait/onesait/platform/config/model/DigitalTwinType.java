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

import java.util.HashSet;
import java.util.Set;

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "DIGITAL_TWIN_TYPE")
public class DigitalTwinType extends OPResource {

	private static final long serialVersionUID = 1L;

	public enum MainType {
		THING
	}

	@OneToMany(mappedBy = "typeId", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<PropertyDigitalTwinType> propertyDigitalTwinTypes = new HashSet<>();

	@OneToMany(mappedBy = "typeId", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<ActionsDigitalTwinType> actionDigitalTwinTypes = new HashSet<>();

	@OneToMany(mappedBy = "typeId", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<EventsDigitalTwinType> eventDigitalTwinTypes = new HashSet<>();

	@OneToMany(mappedBy = "typeId", cascade = CascadeType.REMOVE, fetch = FetchType.EAGER, orphanRemoval = true)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<DigitalTwinDevice> digitalTwinDevices = new HashSet<>();

	@Column(name = "TYPE", length = 50, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String type;

	@Column(name = "DESCRIPTION", length = 512)
	@Getter
	@Setter
	private String description;

	@Column(name = "JSON", nullable = false)
	@NotNull
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Getter
	@Setter
	private String json;

	@Column(name = "LOGIC", nullable = false)
	@NotNull
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Getter
	@Setter
	private String logic;

	public void setTypeEnum(DigitalTwinType.MainType type) {
		this.type = type.toString();
	}

	@PostLoad
	protected void trim() {
		if (this.getIdentification() != null) {
			this.setIdentification(this.getIdentification().replaceAll(" ", ""));
		}
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof DigitalTwinType)) {
			return false;
		}
		return getIdentification() != null && getIdentification().equals(((DigitalTwinType) o).getId());
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(getIdentification());
	}

	@Override
	public String toString() {
		return getIdentification();
	}

}
