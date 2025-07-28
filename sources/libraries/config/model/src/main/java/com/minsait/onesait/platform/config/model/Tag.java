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

import java.util.ArrayList;
import java.util.List;

import org.eclipse.persistence.config.CacheIsolationType;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.minsait.onesait.platform.config.dto.OPResourceVO;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "TAG")
@Getter
@Setter
@JsonIgnoreProperties(value = { "createdAt", "updatedAt" })
@org.eclipse.persistence.annotations.Cache(isolation = CacheIsolationType.ISOLATED)
public class Tag extends AuditableEntityWithUUID {

	private static final long serialVersionUID = 1L;

	@Column(name = "NAME", length = 75, nullable = false)
	private String name;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "resource_tag", joinColumns = @JoinColumn(name = "tag_id"))
//	@JoinColumn(name = "tag_id")
//	@OnDelete(action = OnDeleteAction.CASCADE)
	// TO-DO review if resources are deleted
	private List<OPResourceVO> resources = new ArrayList<>();

}
