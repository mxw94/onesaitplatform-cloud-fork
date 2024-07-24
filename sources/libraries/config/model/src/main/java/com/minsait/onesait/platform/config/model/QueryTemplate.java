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

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
@Table(name = "QUERY_TEMPLATE")
public class QueryTemplate extends AuditableEntityWithUUID {

	private static final long serialVersionUID = 1L;

	public enum QueryType {
		SQL, NATIVE;
	}

	@Getter
	@Setter
	@NotNull
	@Column(name = "NAME")
	private String name;

	@Getter
	@Setter
	@Column(name = "DESCRIPTION")
	private String description;

	@Getter
	@Setter
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Column(name = "QUERY_SELECTOR")
	@NotNull
	private String querySelector;

	@Getter
	@Setter
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Column(name = "QUERY_GENERATOR")
	@NotNull
	private String queryGenerator;

	@ManyToOne
	@JoinColumn(name = "ONTOLOGY_ID", referencedColumnName = "ID")
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private Ontology ontology;

	@Getter
	@Setter
	@Column(name = "QUERY_TYPE")
	@NotNull
	private QueryType type;

}
