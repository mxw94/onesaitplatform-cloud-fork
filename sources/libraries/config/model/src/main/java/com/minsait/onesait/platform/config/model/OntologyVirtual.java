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

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "ONTOLOGY_VIRTUAL")
public class OntologyVirtual extends AuditableEntityWithUUID implements Versionable<OntologyVirtual> {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@OneToOne(fetch = FetchType.EAGER)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@JoinColumn(name = "ONTOLOGY_ID", referencedColumnName = "ID")
	@Getter
	@Setter
	private Ontology ontologyId;

	@ManyToOne
//	@OnDelete(action = OnDeleteAction.NO_ACTION)
	@JoinColumn(name = "DATASOURCE_ID", referencedColumnName = "ID")
	@Getter
	@Setter
	private OntologyVirtualDatasource datasourceId;

	@Column(name = "DATASOURCE_TABLE_NAME", length = 128, nullable = true)
	@Getter
	@Setter
	private String datasourceTableName;

	@Column(name = "DATASOURCE_DATABASE", length = 128, nullable = true)
	@Getter
	@Setter
	private String datasourceDatabase;

	@Column(name = "DATASOURCE_SCHEMA", nullable = true)
	@NotNull
	@Getter
	@Setter
	private String datasourceSchema;

	@Column(name = "OBJECT_ID", length = 50, nullable = true)
	@Getter
	@Setter
	private String objectId;

	@Column(name = "OBJECT_GEOMETRY", length = 512, nullable = true)
	@Getter
	@Setter
	private String objectGeometry;

	@JsonSetter("ontologyId")
	public void setOntologyIdJson(String id) {
		if (StringUtils.hasText(id)) {
			final Ontology o = new Ontology();
			o.setId(id);
			ontologyId = o;
		}
	}

	@JsonSetter("datasourceId")
	public void setDatasourceIdJson(String id) {
		if (StringUtils.hasText(id)) {
			final OntologyVirtualDatasource o = new OntologyVirtualDatasource();
			o.setId(id);
			datasourceId = o;
		}
	}

	@Override
	public String serialize() {
		final YAMLMapper mapper = new YAMLMapper();
		final ObjectNode node = new YAMLMapper().valueToTree(this);
		node.put("ontologyId", ontologyId == null ? null : ontologyId.getId());
		node.put("datasourceId", datasourceId == null ? null : datasourceId.getId());
		try {
			return mapper.writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			return null;
		}
	}

	@Override
	public String fileName() {
		return ontologyId.getIdentification() + ".yaml";
	}

	@Override
	@JsonIgnore
	public String getUserJson() {
		if (ontologyId.getUserJson() != null) {
			return ontologyId.getUserJson();
		} else {
			return null;
		}
	}

	@Override
	public void setOwnerUserId(String userId) {
	}

}
