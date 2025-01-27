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

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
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
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "ONTOLOGY_REST")
public class OntologyRest extends AuditableEntityWithUUID implements Versionable<OntologyRest> {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public enum SecurityType {
		NONE, API_KEY, OAUTH, BASIC
	}

	@OneToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "ONTOLOGY_ID", referencedColumnName = "ID", nullable = false)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private Ontology ontologyId;

	@Column(name = "BASE_URL", length = 1024, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String baseUrl;

	@Column(name = "SWAGGER_URL", length = 1024, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String swaggerUrl;

	@Column(name = "SECURITY_TYPE", length = 512, nullable = false)
	@NotNull
	@Enumerated(EnumType.STRING)
	@Getter
	@Setter
	private SecurityType securityType;

	@Column(name = "JSON_SCHEMA")
	@NotNull
	@Lob
//	@JdbcTypeCode(SqlTypes.LONGVARCHAR)
	@Getter
	@Setter
	private String jsonSchema;

	@OneToOne(cascade = CascadeType.MERGE, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "SECURITY_ID", referencedColumnName = "ID", nullable = true)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private OntologyRestSecurity securityId;

	@OneToOne(cascade = CascadeType.MERGE, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "HEADER_ID", referencedColumnName = "ID", nullable = true)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private OntologyRestHeaders headerId;

	@OneToMany(mappedBy = "ontologyRestId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<OntologyRestOperation> operations = new HashSet<>();

	@JsonSetter("ontologyId")
	public void setOntologyJson(String id) {
		if (StringUtils.hasText(id)) {
			final Ontology o = new Ontology();
			o.setId(id);
			ontologyId = o;
		}
	}

	@JsonSetter("operations")
	public void setOperationsJson(Set<OntologyRestOperation> operations) {
		operations.forEach(t -> {
			t.setOntologyRestId(this);
			this.operations.add(t);
		});
	}

	@JsonGetter("ontologyId")
	public String getOntologyJSON() {
		return ontologyId == null ? null : ontologyId.getId();
	}

	@Override
	public String fileName() {
		return ontologyId.getIdentification() + ".yaml";
	}

	@Override
	public String getUserJson() {
		if (ontologyId != null) {
			return ontologyId.getUserJson();
		} else {
			return null;
		}
	}

	@Override
	public void setOwnerUserId(String userId) {

	}

	@Override
	public Versionable<OntologyRest> runExclusions(Map<String, Set<String>> excludedIds, Set<String> excludedUsers) {
		// TODO Auto-generated method stub
		Versionable<OntologyRest> o = Versionable.super.runExclusions(excludedIds, excludedUsers);
		if (o != null && ontologyId != null && !CollectionUtils.isEmpty(excludedIds)
				&& !CollectionUtils.isEmpty(excludedIds.get(Ontology.class.getSimpleName()))
				&& excludedIds.get(Ontology.class.getSimpleName()).contains(ontologyId.getId())) {
			addIdToExclusions(this.getClass().getSimpleName(), getId(), excludedIds);
			o = null;
		}
		return o;
	}

}
