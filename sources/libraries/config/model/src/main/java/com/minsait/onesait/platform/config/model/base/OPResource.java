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
package com.minsait.onesait.platform.config.model.base;

import org.eclipse.persistence.annotations.CascadeOnDelete;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.minsait.onesait.platform.config.model.Api;
import com.minsait.onesait.platform.config.model.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Entity
public abstract class OPResource extends AuditableEntity {

	public enum Resources {
		API, BINARYFILE, CLIENTPLATFORM, CONFIGURATION, DATAFLOW, DATAMODEL, DASHBOARD, DIGITALTWIN, DIGITALTWINTEMPLATE, ONTOLOGY,
		ONTOLOGYVIRTUALDATASOURCE, FLOWDOMAIN, GADGET, GADGETDATASOURCE, GADGETTEMPLATE, NOTEBOOK, REPORT, FORM,
		MICROSERVICE, VIRTUALBUCKET, BPMDIAGRAM, MAILBOX, INTERNATIONALIZATION
	}

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(generator = "uuid", strategy = GenerationType.UUID)
//	@GenericGenerator(name = "uuid", strategy = "com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUIDGenerator")
	@Column(name = "ID", length = 50)
	@Getter
	@Setter
	private String id;

	@Column(name = "IDENTIFICATION", length = 255, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String identification;

	@ManyToOne
//	@OnDelete(action = OnDeleteAction.NO_ACTION)
	@CascadeOnDelete
	@JoinColumn(name = "USER_ID", referencedColumnName = "USER_ID", nullable = false)
	@Getter
	@Setter
	private User user;

	@JsonGetter("user")
	public String getUserJson() {
		return user.getUserId();
	}

	@JsonSetter("user")
	public void setUserJson(String userId) {
		final User u = new User();
		u.setUserId(userId);
		user = u;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == null) {
			return false;
		}

		if (this.getClass() != obj.getClass()) {
			return false;
		}

		final OPResource that = (OPResource) obj;
		if (that instanceof Api && getIdentification() != null && ((Api) this).getNumversion() != null) {
			return getIdentification().equals(that.getIdentification())
					&& ((Api) this).getNumversion().equals(((Api) that).getNumversion());
		}
		if (getIdentification() != null) {
			return getIdentification().equals(that.getIdentification());
		}
		return false;
	}

	@Override
	public int hashCode() {
		if (this instanceof Api) {
			return java.util.Objects.hash(getIdentification(), ((Api) this).getNumversion());
		}

		return java.util.Objects.hash(getIdentification());
	}
}
