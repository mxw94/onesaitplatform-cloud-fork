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

import java.io.IOException;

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

import jakarta.persistence.CascadeType;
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
@Table(name = "ONTOLOGY_PRESTO")
public class OntologyPresto extends AuditableEntityWithUUID implements Versionable<OntologyPresto> {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@OneToOne(cascade = CascadeType.MERGE, orphanRemoval = true, fetch = FetchType.EAGER)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@JoinColumn(name = "ONTOLOGY_ID", referencedColumnName = "ID")
	@Getter
	@Setter
	private Ontology ontologyId;

	@Column(name = "DATASOURCE_TABLE_NAME", length = 128, nullable = false)
	@Getter
	@Setter
	private String datasourceTableName;

	@Column(name = "DATASOURCE_CATALOG", length = 128, nullable = false)
	@Getter
	@Setter
	private String datasourceCatalog;

	@Column(name = "DATASOURCE_SCHEMA", length = 128, nullable = false)
	@Getter
	@Setter
	private String datasourceSchema;

	@Column(name = "PUBLIC", nullable = false, columnDefinition = "boolean not null default false")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
//	@ColumnDefault("false")
	@NotNull
	@Getter
	@Setter
	private boolean isPublic;

	@ManyToOne(optional = true)
	@JoinColumn(name = "BUCKET_ID", referencedColumnName = "ID")
	// @OnDelete(action = OnDeleteAction.NO_ACTION)
	@Getter
	@Setter
	private VirtualBucket bucket;

	@Override
	public String fileName() {
		return getOntologyId().getIdentification() + ".yaml";
	}

	@Override
	public String serialize() throws IOException {
		final YAMLMapper mapper = new YAMLMapper();
		final ObjectNode node = mapper.valueToTree(this);
		node.put("ontologyId", ontologyId == null ? null : ontologyId.getId());
		node.put("bucket", bucket == null ? null : bucket.getId());

		try {
			return mapper.writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			return null;
		}
	}

	@JsonSetter("ontologyId")
	public void setOntologyIdJson(String id) {
		if (StringUtils.hasText(id)) {
			final Ontology o = new Ontology();
			o.setId(id);
			this.ontologyId = o;
		}
	}

	@JsonSetter("bucket")
	public void setBucketJson(String id) {
		if (StringUtils.hasText(id)) {
			final VirtualBucket b = new VirtualBucket();
			b.setId(id);
			this.bucket = b;
		}
	}

	@Override
	@JsonIgnore
	public String getUserJson() {
		if (ontologyId != null) {
			return ontologyId.getUserJson();
		}
		if (bucket != null) {
			return bucket.getUserJson();
		}
		return null;
	}

	@Override
	public void setOwnerUserId(String userId) {
	}

}
