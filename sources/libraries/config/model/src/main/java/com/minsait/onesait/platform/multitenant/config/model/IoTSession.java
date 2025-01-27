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
package com.minsait.onesait.platform.multitenant.config.model;

import java.time.ZonedDateTime;
import java.util.Date;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "IOT_SESSION")
@Configurable
public class IoTSession extends AuditableEntityWithUUID {

	private static final long serialVersionUID = 1L;

	@Column(name = "SESSION_KEY", unique = true)
	@NotNull
	@Getter
	@Setter
	private String sessionKey;

	@Column(name = "CLIENT_PLATFORM")
	@NotNull
	@Getter
	@Setter
	private String clientPlatform;

	@Column(name = "CLIENT_PLATFORM_ID")
	@NotNull
	@Getter
	@Setter
	private String clientPlatformID;

	@Column(name = "DEVICE")
	@NotNull
	@Getter
	@Setter
	private String device;

	@JoinColumn(name = "TOKEN", referencedColumnName = "TOKEN")
	@OneToOne(fetch = FetchType.EAGER)
	@Getter
	@Setter
	private MasterDeviceToken token;

	@Column(name = "USER_ID")
	@NotNull
	@Getter
	@Setter
	private String userID;
	@Column(name = "USER_NAME")
	@NotNull
	@Getter
	@Setter
	private String userName;
	@Column(name = "EXPIRATION")
	@NotNull
	@Getter
	@Setter
	private long expiration;
	@Column(name = "LAST_ACCESS")
	@NotNull
	@Getter
	@Setter
	private Date lastAccess;

}
