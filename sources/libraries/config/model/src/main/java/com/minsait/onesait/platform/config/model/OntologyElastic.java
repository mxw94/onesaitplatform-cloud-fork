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

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "ONTOLOGY_ELASTIC")
public class OntologyElastic extends AuditableEntityWithUUID {

	private static final long serialVersionUID = 1L;

	public enum PatternFunctionType {
		NONE, SUBSTR, YEAR, YEAR_MONTH, YEAR_MONTH_DAY, MONTH, DAY;
	}

	@OneToOne(cascade = CascadeType.MERGE, orphanRemoval = true, fetch = FetchType.EAGER)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@JoinColumn(name = "ONTOLOGY_ID", referencedColumnName = "ID")
	@Getter
	@Setter
	private Ontology ontologyId;

	@Column(name = "SHARDS", columnDefinition = "integer default 5")
	@Getter
	@Setter
	private Integer shards;

	@Column(name = "REPLICAS", columnDefinition = "integer default 0")
	@Getter
	@Setter
	private Integer replicas;

	@Column(name = "CUSTOM_CONFIG", columnDefinition = "boolean")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
	@Getter
	@Setter
	private Boolean customConfig;

	@Column(name = "TEMPLATE_CONFIG", columnDefinition = "boolean")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
	@Getter
	@Setter
	private Boolean templateConfig;

	@Column(name = "PATTERN_FIELD", length = 256)
	@Getter
	@Setter
	private String patternField;

	@Column(name = "PATERN_FUNCTION", length = 255)
	@Getter
	@Setter
	@NotNull
	@Enumerated(EnumType.STRING)
	private PatternFunctionType patternFunction = PatternFunctionType.NONE;

	@Column(name = "SUBSTRING_START", columnDefinition = "integer default 0")
	@Getter
	@Setter
	private Integer substringStart;

	@Column(name = "SUBSTRING_END", columnDefinition = "integer default -1")
	@Getter
	@Setter
	private Integer substringEnd;

	@Column(name = "CUSTOM_ID", columnDefinition = "boolean default false")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
//	@ColumnDefault("false")
	@Getter
	@Setter
	private Boolean customIdConfig;

	@Column(name = "CUSTOM_ID_FIELD", length = 256)
	@Getter
	@Setter
	private String idField;

	@Column(name = "ALLOW_UPSERT_BY_ID", columnDefinition = "boolean default false")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
//	@ColumnDefault("false")
	@Getter
	@Setter
	private Boolean allowsUpsertById;
}
