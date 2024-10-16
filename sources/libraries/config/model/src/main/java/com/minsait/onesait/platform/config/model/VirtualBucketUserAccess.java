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
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "VIRTUAL_BUCKET_USER_ACCESS", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "VIRTUAL_BUCKET_ID", "USER_ID" }) })
@Configurable
public class VirtualBucketUserAccess extends AuditableEntityWithUUID {

	private static final long serialVersionUID = 1L;

	public enum Type {
		VIEW
	}

	@Column(name = "ACCESS_TYPE", nullable = false)
	@Getter
	@Setter
	@Enumerated
	private Type bucketUserAccessType;

	@JsonIgnore
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "VIRTUAL_BUCKET_ID", referencedColumnName = "ID", nullable = false)
	@Getter
	@Setter
	private VirtualBucket virtualBucket;

	@ManyToOne
	// @OnDelete(action = OnDeleteAction.NO_ACTION)
	@JoinColumn(name = "USER_ID", referencedColumnName = "USER_ID", nullable = false)
	@Getter
	@Setter
	private User user;

	@JsonSetter("user")
	public void setUserJson(String userId) {
		if (userId != null) {
			final User u = new User();
			u.setUserId(userId);
			user = u;
		}
	}

	@JsonGetter("user")
	public String getUserJson() {
		return user == null ? null : user.getUserId();
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(getBucketUserAccessType(), getVirtualBucket(), getUser());
	}

	@Override
	public String toString() {
		final String space = "-";
		final StringBuilder sb = new StringBuilder();
		sb.append(getVirtualBucket().getIdentification());
		sb.append(space);
		sb.append(getUser().getUserId());
		sb.append(space);
		sb.append(getBucketUserAccessType());
		return sb.toString();
	}

}
