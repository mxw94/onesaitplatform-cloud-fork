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

import java.util.Calendar;

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.EntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class,
		EntityListener.class })
@Table(name = "TOKEN")
@Configurable
public class Token extends AuditableEntityWithUUID {

	private static final long serialVersionUID = 1L;

	@ManyToOne
	@JoinColumn(name = "CLIENT_PLATFORM_ID", referencedColumnName = "ID")
	@CascadeOnDelete
	@Getter
	@Setter
	@JsonIgnore
	private ClientPlatform clientPlatform;

	@Column(name = "TOKEN", length = 50, unique = true, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String tokenName;

	@Column(name = "LAST_CONNECTION")
	@Temporal(TemporalType.TIMESTAMP)
	@DateTimeFormat(style = "MM")
	@Getter
	@Setter
	private Calendar lastConnection;

	@Column(name = "ACTIVE", nullable = false, columnDefinition = "boolean not null")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
	@NotNull
	@Getter
	@Setter
	private boolean active;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Token)) {
			return false;
		}
		final Token that = (Token) o;
		return getClientPlatform() != null
				&& getClientPlatform().getIdentification().equals(that.getClientPlatform().getIdentification())
				&& getTokenName() != null && getTokenName().equals(that.getTokenName());
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (getClientPlatform() == null || getClientPlatform().getIdentification() == null ? 0
				: getClientPlatform().getIdentification().hashCode());
		result = prime * result + (getTokenName() == null ? 0 : getTokenName().hashCode());
		return result;
	}

}
