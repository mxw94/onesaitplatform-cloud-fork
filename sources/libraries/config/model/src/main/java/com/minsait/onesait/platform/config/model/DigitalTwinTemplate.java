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

import java.util.HashSet;
import java.util.Set;

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "DIGITAL_TWIN_TEMPLATE")
public class DigitalTwinTemplate extends OPResource implements Versionable<DigitalTwinTemplate> {

	private static final long serialVersionUID = 1L;

	public enum MainType {
		THING
	}

	@OneToMany(mappedBy = "templateId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<PropertyDigitalTwinTemplate> propertyDigitalTwinTemplates = new HashSet<>();

	@OneToMany(mappedBy = "templateId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<ActionsDigitalTwinTemplate> actionDigitalTwinTemplates = new HashSet<>();

	@OneToMany(mappedBy = "templateId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<EventsDigitalTwinTemplate> eventDigitalTwinTemplates = new HashSet<>();

	@OneToMany(mappedBy = "templateId", cascade = CascadeType.REMOVE, fetch = FetchType.EAGER, orphanRemoval = true)
	@CascadeOnDelete
	@Getter
	@Setter
	@JsonIgnore
	private Set<DigitalTwin> digitalTwins = new HashSet<>();

	@Column(name = "PUBLIC", nullable = false, columnDefinition = "boolean not null default false")
	@NotNull
	@Getter
	@Setter
	private boolean isPublic;

	@Column(name = "DESCRIPTION", length = 512)
	@Getter
	@Setter
	private String description;

	@Column(name = "THING_MODEL", nullable = false)
	@NotNull
	@Lob
	@Getter
	@Setter
	private String thingModel;

	@Column(name = "LOGIC", nullable = false)
	@NotNull
	@Lob
	@Getter
	@Setter
	private String logic;

	@PostLoad
	protected void trim() {
		if (this.getIdentification() != null) {
			this.setIdentification(this.getIdentification().replaceAll(" ", ""));
		}
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof DigitalTwinTemplate)) {
			return false;
		}
		return getIdentification() != null && getIdentification().equals(((DigitalTwinTemplate) o).getId());
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(getIdentification());
	}

	@Override
	public String toString() {
		return getIdentification();
	}

	@Override
	public String fileName() {
		return getIdentification() + "_" + getId() + ".yaml";
	}

	@Override
	public void setOwnerUserId(String userId) {
		final User u = new User();
		u.setUserId(userId);
		setUser(u);
	}

	@JsonSetter("propertyDigitalTwinTemplates")
	public void setPropertyDigitalTwinTemplates(Set<PropertyDigitalTwinTemplate> propertyDigitalTwinTemplates) {
		propertyDigitalTwinTemplates.forEach(o -> {
			o.setTemplateId(this);
			this.propertyDigitalTwinTemplates.add(o);
		});
	}

	@JsonSetter("actionDigitalTwinTemplates")
	public void setActionDigitalTwinTemplates(Set<ActionsDigitalTwinTemplate> actionDigitalTwinTemplates) {
		actionDigitalTwinTemplates.forEach(o -> {
			o.setTemplateId(this);
			this.actionDigitalTwinTemplates.add(o);
		});
	}

	@JsonSetter("eventDigitalTwinTemplates")
	public void setEventDigitalTwinTemplates(Set<EventsDigitalTwinTemplate> eventDigitalTwinTemplates) {
		eventDigitalTwinTemplates.forEach(o -> {
			o.setTemplateId(this);
			this.eventDigitalTwinTemplates.add(o);
		});
	}

	@JsonSetter("digitalTwins")
	public void setDigitalTwins(Set<DigitalTwin> digitalTwins) {
		digitalTwins.forEach(o -> {
			o.setTemplateId(this);
			this.digitalTwins.add(o);
		});
	}

}
