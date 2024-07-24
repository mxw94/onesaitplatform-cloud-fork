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

import java.util.Base64;
import java.util.Date;

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.config.converters.JPAHAS256ConverterCustom;
import com.minsait.onesait.platform.config.model.base.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Configurable
@MappedSuperclass
@ToString(exclude = { "password" }, callSuper = true)
public class UserParent extends AuditableEntity {

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "USER_ID", length = 255, unique = true, nullable = false)
	@NotNull
	@Getter
	@Setter
	@Size(min = 3, message = "user.userid.error")
	protected String userId;

	@Column(name = "EMAIL", length = 255, nullable = false)
	@NotNull
	@jakarta.validation.constraints.Pattern(regexp = "^[-A-Za-z0-9~!$%^&*\\._=+}{\\'?]+(\\.[-a-z0-9~!$%^&*_=+}{\\'?]+)*@([a-z0-9_][-a-z0-9_]*(\\.[-a-z0-9_]+)*\\.([a-z]+)|([0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}))(:[0-9]{1,5})?$", message = "user.create.empty.email")
	@Getter
	@Setter
	private String email;

	@ManyToOne
//	@OnDelete(action = OnDeleteAction.NO_ACTION)
	@CascadeOnDelete
	@JoinColumn(name = "ROLE_ID", referencedColumnName = "ID", nullable = false)
	@Getter
	@Setter
	private Role role;

	@Column(name = "PASSWORD", length = 255, nullable = false)
	@NotNull
	@Setter
	@Convert(converter = JPAHAS256ConverterCustom.class)
	private String password;

	public String getPassword() {
		if (password != null && password.startsWith(JPAHAS256ConverterCustom.STORED_FLAG)) {
			return password.substring(JPAHAS256ConverterCustom.STORED_FLAG.length());
		} else {
			return password;
		}

	}

	@JsonGetter("password")
	public String getRawPassword() {
		return password;

	}

	@Column(name = "ACTIVE", nullable = false, columnDefinition = "boolean not null")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
	@NotNull
	@Getter
	@Setter
	private boolean active = true;

	@Column(name = "FULL_NAME", length = 255)
	@NotNull
	@Size(min = 3, message = "user.fullname.error")
	@Getter
	@Setter
	private String fullName;

	@Column(name = "DATE_DELETED")
	@Temporal(TemporalType.DATE)
	@Getter
	@Setter
	private Date dateDeleted;

	@Column(name = "AVATAR", nullable = true)
	@Lob
	@Getter
	@Setter
//	@JdbcTypeCode(SqlTypes.LONGVARBINARY)
	private byte[] avatar;

	@Column(name = "EXTRA_FIELDS", nullable = true)
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Getter
	@Setter
	private String extraFields;

	@JsonGetter("extraFields")
	public Object getextraFieldsJson() {
		try {
			return new ObjectMapper().readTree(extraFields);
		} catch (final Exception e) {
			return extraFields;
		}
	}

	@JsonSetter("extraFields")
	public void setextraFieldsJson(Object node) {
		try {
			extraFields = new ObjectMapper().writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			extraFields = null;
		}
	}

	@JsonSetter("avatar")
	public void setImageJson(String imageBase64) {
		if (StringUtils.hasText(imageBase64)) {
			try {
				avatar = Base64.getDecoder().decode(imageBase64);
			} catch (final Exception e) {

			}
		}
	}

	@JsonGetter("avatar")
	public String getImageJson() {
		if (avatar != null && avatar.length > 0) {
			try {
				return Base64.getEncoder().encodeToString(avatar);
			} catch (final Exception e) {

			}
		}
		return null;

	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof UserParent)) {
			return false;
		}
		return getUserId() != null && getUserId().equals(((UserParent) o).getUserId());
	}

	@JsonIgnore
	public boolean isAdmin() {
		return getRole().getId().equals(Role.Type.ROLE_ADMINISTRATOR.toString()) || getRole().getRoleParent() != null
				&& getRole().getRoleParent().getId().equals(Role.Type.ROLE_ADMINISTRATOR.toString());
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(getUserId());
	}

}
