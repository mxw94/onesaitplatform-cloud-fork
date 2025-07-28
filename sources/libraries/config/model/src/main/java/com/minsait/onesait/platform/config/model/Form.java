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
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "FORM", uniqueConstraints = @UniqueConstraint(columnNames = { "CODE" }))
//@Entity @EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })Listeners({ AuditingEntityListener.class })
public class Form extends OPResource implements Versionable<Form> {

	private static final long serialVersionUID = 1L;

	@Column(name = "JSON_SCHEMA", nullable = false)
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@NotNull
	@Getter
	@Setter
	private String jsonSchema;

	@Column(name = "CODE", length = 255, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String code;

	@Column(name = "DESCRIPTION", length = 512)
	@Getter
	@Setter
	private String description;

	@Column(name = "CONFIG")
	@Lob
	@Getter
	@Setter
	private String config;

	@ManyToOne
//	@OnDelete(action = OnDeleteAction.NO_ACTION)
	@JoinColumn(name = "ONTOLOGY_ID", referencedColumnName = "ID", nullable = true)
	@Getter
	@Setter
	private Ontology ontology;

	@JsonSetter("ontology")
	public void setOntologyJson(String id) {
		if (StringUtils.hasText(id)) {
			final Ontology o = new Ontology();
			o.setId(id);
			ontology = o;
		}
	}

	@Override
	public String serialize() throws IOException {
		final YAMLMapper mapper = new YAMLMapper();
		final ObjectNode node = new YAMLMapper().valueToTree(this);
		node.put("ontology", ontology == null ? null : ontology.getId());
		try {
			return mapper.writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			return null;
		}
	}

	@Override
	public String fileName() {
		return getIdentification() + "_" + code + ".yaml";
	}

	@Override
	public void setOwnerUserId(String userId) {
		final User u = new User();
		u.setUserId(userId);
		this.setUser(u);
	}

	@Override
	public Versionable<Form> runExclusions(Map<String, Set<String>> excludedIds, Set<String> excludedUsers) {
		Versionable<Form> v = Versionable.super.runExclusions(excludedIds, excludedUsers);
		if (v != null) {
			if (ontology != null && !CollectionUtils.isEmpty(excludedIds)
					&& !CollectionUtils.isEmpty(excludedIds.get(Ontology.class.getSimpleName()))
					&& excludedIds.get(Ontology.class.getSimpleName()).contains(ontology.getId())) {
				addIdToExclusions(this.getClass().getSimpleName(), getId(), excludedIds);
				v = null;
			}
		}
		return v;
	}

}
