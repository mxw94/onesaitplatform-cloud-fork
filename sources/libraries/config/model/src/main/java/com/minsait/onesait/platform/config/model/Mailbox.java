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

import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;
import com.minsait.onesait.platform.encryptor.aop.Encryptable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "MAILBOX", uniqueConstraints = @UniqueConstraint(columnNames = { "IDENTIFICATION" }))
@Configurable
@ToString
public class Mailbox extends OPResource implements Versionable<DigitalTwinTemplate> {

	private static final long serialVersionUID = 1L;

	@Column(name = "DESCRIPTION", length = 100, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String description;

	@Column(name = "PORT")
	@Getter
	@Setter
	private Integer port;

	@Column(name = "HOST")
	@Getter
	@Setter
	private String host;

	@Column(name = "CREDENTIALS")
	@Setter
	@Getter
	@Encryptable
	private String credentials;

	@Column(name = "USERNAME")
	@Getter
	@Setter
	private String username;

	@Column(name = "PUBLIC", nullable = false, columnDefinition = "boolean not null default false")
	@Getter
	@Setter
	private boolean isPublic;

	@Column(name = "AUTH", nullable = false, columnDefinition = "boolean not null default false")
	@Getter
	@Setter
	private boolean auth;

	@Column(name = "TIMEOUT")
	@Getter
	@Setter
	private long timeout;

	@Column(name = "CONNECTION_TIMEOUT")
	@Getter
	@Setter
	private long connectionTimeout;

	@Column(name = "WRITE_TIMEOUT")
	@Getter
	@Setter
	private long writeTimeout;

	@Column(name = "START_TLS_ENABLE", nullable = false, columnDefinition = "boolean not null default false")
	@Getter
	@Setter
	private boolean starTtlsEnable;

	@Column(name = "MAIL")
	@Getter
	@Setter
	private String mail;

	@Override
	public String fileName() {
		return getIdentification() + "_" + getId() + ".yaml";
	}

	@Override
	public void setOwnerUserId(String userId) {
		final User u = new User();
		u.setUserId(userId);
		setUser(u);
	}

}
