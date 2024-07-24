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

import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "BPM_DIAGRAM", uniqueConstraints = @UniqueConstraint(columnNames = { "IDENTIFICATION" }))
public class BpmDiagram extends OPResource implements Versionable<BpmDiagram> {

	private static final long serialVersionUID = 1L;

	@Column(name = "XML_SCHEMA", nullable = false)
	@Lob
	@NotNull
	@Getter
	@Setter
	private String xmlSchema;

	@Column(name = "DESCRIPTION", length = 512)
	@Getter
	@Setter
	private String description;
	

	@Column(name = "PROCESSID", length = 512,nullable = true)
	@Getter
	@Setter
	private String processId;

	@Column(name = "TYPE", length = 512,nullable = true)
	@Getter
	@Setter
	private String type;

	@Override
	public String fileName() {
		return getIdentification() + ".yaml";
	}


	@Override
	public void setOwnerUserId(String userId) {
		final User u = new User();
		u.setUserId(userId);
		setUser(u);
		
	}
}
