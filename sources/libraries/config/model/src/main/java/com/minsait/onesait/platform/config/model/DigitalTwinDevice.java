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

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.EntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class,
		EntityListener.class })
@Table(name = "DIGITAL_TWIN_DEVICE", uniqueConstraints = @UniqueConstraint(columnNames = { "IDENTIFICATION" }))
public class DigitalTwinDevice extends OPResource implements Versionable<DigitalTwinDevice> {

	private static final long serialVersionUID = 1L;

	@ManyToOne
	@JoinColumn(name = "TYPE_ID", referencedColumnName = "ID", nullable = false)
	// @OnDelete(action = OnDeleteAction.NO_ACTION)
	@Getter
	@Setter
	private DigitalTwinType typeId;

	@Column(name = "URL", length = 512, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String url;

	@Column(name = "URL_SCHEMA", length = 100, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String urlSchema;

	@Column(name = "DIGITAL_KEY", length = 512, nullable = false)
	@Getter
	@Setter
	@NotNull
	private String DigitalKey;

	@Column(name = "INTERFACE", length = 512, nullable = false)
	@Getter
	@Setter
	@NotNull
	private String intrface;

	@Column(name = "IP", length = 512)
	@Getter
	@Setter
	private String ip;

	@Column(name = "IPV6", nullable = false, columnDefinition = "boolean not null")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
	@Getter
	@Setter
	@NotNull
	private Boolean ipv6;

	@Column(name = "PORT", nullable = false)
	@Getter
	@Setter
	@NotNull
	private Integer port;

	@Column(name = "CONTEXT_PATH", length = 512, nullable = false)
	@Getter
	@Setter
	@NotNull
	private String contextPath;

	@Column(name = "LATITUDE", length = 512)
	@Getter
	@Setter
	private String latitude;

	@Column(name = "LONGITUDE", length = 512)
	@Getter
	@Setter
	private String longitude;

	@JsonGetter("typeId")
	public Object getTypeIdJson() {
		return typeId.getId();
	}

	@JsonSetter("typeId")
	public void setTypeIdJson(Object id) {
		final DigitalTwinType dtt = new DigitalTwinType();
		dtt.setId((String) id);
		this.typeId = dtt;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof DigitalTwinDevice)) {
			return false;
		}
		final DigitalTwinDevice that = (DigitalTwinDevice) o;
		return getIdentification() != null && getIdentification().equals(that.getIdentification());
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(getIdentification());
	}

	@Override
	public String fileName() {
		return getIdentification() + ".yaml";
	}

	@Override
	public void setOwnerUserId(String userId) {
		setUserJson(userId);
	}

}
