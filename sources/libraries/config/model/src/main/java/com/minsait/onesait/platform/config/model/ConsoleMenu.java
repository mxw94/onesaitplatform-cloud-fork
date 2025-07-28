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

import java.io.IOException;

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.config.model.base.AuditableEntity;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "CONSOLE_MENU")
public class ConsoleMenu extends AuditableEntity implements Versionable<ConsoleMenu> {

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "ID", length = 50)
	@Getter
	@Setter
	private String id;

	@Column(name = "JSON", nullable = false)
	@NotNull
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@JsonRawValue
	@Getter
	@Setter
	private String json;

	@ManyToOne
//	@OnDelete(action = OnDeleteAction.NO_ACTION)
	@CascadeOnDelete
	@JoinColumn(name = "ROLE_TYPE_ID", referencedColumnName = "ID", nullable = false)
	@Getter
	@Setter
	private Role roleType;

	@Override
	public String fileName() {
		return getId() + ".yaml";
	}

	@Override
	public String serialize() throws IOException {
		final ObjectNode node = mapper.valueToTree(this);
		node.put("roleType", roleType == null ? null : roleType.getId());
		node.set("json", new ObjectMapper().readTree(json));
		try {
			return mapper.writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			return null;
		}
	}

	@JsonSetter("json")
	public void setJsonJson(ObjectNode node) {
		try {
			json = new ObjectMapper().writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			json = null;
		}
	}

	@JsonSetter("roleType")
	public void setRoleTypeJson(String id) {
		if (StringUtils.hasText(id)) {
			final Role o = new Role();
			o.setId(id);
			this.roleType = o;
		}
	}

	@Override
	public String getUserJson() {
		return null;
	}

	@Override
	public void setOwnerUserId(String userId) {
	}

}