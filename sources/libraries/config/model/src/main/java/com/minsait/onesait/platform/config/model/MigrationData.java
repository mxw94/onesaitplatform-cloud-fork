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

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "MIGRATION_DATA")
public class MigrationData extends OPResource {

	private static final long serialVersionUID = 1L;

	public enum DataType {
		EXPORT, IMPORT, QUERY;
	}

	public enum Status {
		FINISHED, IN_PROGRESS, NO_STATUS, ERROR;
	}

	@Getter
	@Setter
	@Column(name = "DESCRIPTION")
	private String description;

	@Getter
	@Setter
	@Column(name = "DATA_TYPE")
	private DataType type;

	@Getter
	@Setter
	@Column(name = "STATUS")
	private Status status;

	@Getter
	@Setter
	@Column(name = "FILE_NAME")
	private String fileName;

	@Column(name = "MIGRATION_FILE", length = 100000000)
	@Lob
//	@JdbcTypeCode(SqlTypes.BINARY)
	@Getter
	@Setter
	private byte[] file;

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof MigrationData)) {
			return false;
		}
		final MigrationData that = (MigrationData) o;
		return getIdentification() != null && getIdentification().equals(that.getIdentification());
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(getIdentification());
	}

	@Override
	public String toString() {
		return getIdentification();
	}
}
