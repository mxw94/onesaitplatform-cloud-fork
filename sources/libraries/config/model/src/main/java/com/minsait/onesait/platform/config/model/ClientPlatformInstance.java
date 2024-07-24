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
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "CLIENT_PLATFORM_INSTANCE", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "CLIENT_PLATFORM_ID", "IDENTIFICATION" }) })
@Configurable
@ToString
public class ClientPlatformInstance extends AuditableEntityWithUUID {

	private static final long serialVersionUID = 1L;

	public static enum StatusType {
		OK, ERROR, WARNING, COMPLETED, EXECUTED, UP, DOWN, CRITICAL
	}

	@JsonIgnore
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "CLIENT_PLATFORM_ID", referencedColumnName = "ID", nullable = false)
	@Getter
	@Setter
	private ClientPlatform clientPlatform;

	@Column(name = "IDENTIFICATION", length = 255, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String identification;

	@Column(name = "CONNECTED", nullable = false, columnDefinition = "boolean not null default false")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
//	@ColumnDefault("false")
	@NotNull
	@Getter
	@Setter
	private boolean connected;

	@Column(name = "STATUS", length = 255, unique = false, nullable = true)
	@Getter
	@Setter
	private String status;

	public void setAccesEnum(ClientPlatformInstance.StatusType status) {
		this.status = status.toString();
	}

	@Column(name = "JSON_ACTIONS", nullable = true)
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Getter
	@Setter
	private String jsonActions;

	@Column(name = "PROTOCOL", nullable = true)
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Getter
	@Setter
	private String protocol;

	@Column(name = "disabled", nullable = false, columnDefinition = "boolean not null default false")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
//	@ColumnDefault("false")
	@NotNull
	@Getter
	@Setter
	private boolean disabled;

	@Column(name = "tags")
	@Getter
	@Setter
	private String tags;

	@Column(name = "location")
	@Getter
	@Setter
	private double[] location;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof ClientPlatformInstance)) {
			return false;
		}
		final ClientPlatformInstance that = (ClientPlatformInstance) o;
		return getIdentification() != null && getIdentification().equals(that.getIdentification())
				&& getClientPlatform() != null && getClientPlatform().equals(that.getClientPlatform());
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(getIdentification(), getClientPlatform());
	}

}
