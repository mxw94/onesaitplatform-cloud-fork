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

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;
import com.minsait.onesait.platform.config.versioning.VersioningIOService;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "I18N_RESOURCES")
@Configurable
public class I18nResources extends AuditableEntityWithUUID implements Versionable<I18nResources> {

	private static final long serialVersionUID = 1L;

	@ManyToOne(fetch = FetchType.EAGER)
//    @OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@JoinColumn(name = "I18N_ID", referencedColumnName = "ID", nullable = false)
	@Getter
	@Setter
	private Internationalization i18n;

	@ManyToOne
//    @OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@JoinColumn(name = "RESOURCE_ID", referencedColumnName = "ID", nullable = false)
	@Getter
	@Setter
	private OPResource opResource;

	@Override
	public String fileName() {
		return getOpResource().getIdentification() + "_" + getI18n().getId() + ".yaml";
	}

	@Override
	public String getUserJson() {
		return null;
	}

	@JsonGetter("i18n")
	public String getI18nJson() {
		return i18n != null ? i18n.getId() : null;
	}

	@JsonGetter("opResource")
	public String getOpResourceJson() {
		return opResource == null ? null : opResource.getId() + "@" + opResource.getClass().getSimpleName();
	}

	@JsonSetter("i18n")
	public void setI18nJson(String id) {
		if (StringUtils.hasText(id)) {
			final Internationalization internationalization = new Internationalization();
			internationalization.setId(id);
			this.i18n = internationalization;
		}
	}

	@JsonSetter("opResource")
	public void setOpResourceJson(String id) throws Exception {
		if (StringUtils.hasText(id)) {
			final String[] parts = id.split("@");
			final OPResource p = (OPResource) Class.forName(VersioningIOService.CONFIG_MODEL_CLASS_PREFIX + parts[1])
					.newInstance();
			p.setId(parts[0]);
			opResource = p;
		}
	}

	@Override
	public void setOwnerUserId(String userId) {
		// NO-OP
	}

}
