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

import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;
import com.minsait.onesait.platform.config.repository.ProjectResourceAccessRepository;
import com.minsait.onesait.platform.multitenant.util.BeanUtil;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "PROJECT")
@Configurable
@Slf4j
public class Project extends ProjectParent implements Versionable<Project> {

	private static final long serialVersionUID = 1L;

	public static final String VERSIONING_DIR_PREFIX = "/tmp/projects/";

	public enum ProjectType {
		ENGINE, THINGS, INTELLIGENCE
	}

//	@Fetch(FetchMode.JOIN)
	@ManyToMany(mappedBy = "projects", fetch = FetchType.EAGER)
	@Getter
	@Setter
	private Set<User> users = new HashSet<>();

	@ManyToMany(mappedBy = "projectsUserAppDeveloper", fetch = FetchType.EAGER)
	@Getter
	@Setter
	private Set<User> usersAppDeveloper = new HashSet<>();

	@Column(name = "TYPE", columnDefinition = "varchar(255)")
	@Enumerated(EnumType.STRING)
	@Getter
	@Setter
	private ProjectType type;

	@Basic(fetch = FetchType.EAGER)
	@Column(name = "IMAGE", length = 255)
	@Lob
//	@JdbcTypeCode(SqlTypes.BINARY)
	@Getter
	@Setter
	private byte[] image;

	@OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@Setter
	private Set<ProjectResourceAccess> projectResourceAccesses = new HashSet<>();

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "APP_ID")
	@Getter
	@Setter
	private App app;

	public Set<ProjectResourceAccess> getProjectResourceAccesses() {
		this.projectResourceAccesses.forEach(pra -> {
			if (pra.getResource() == null) {
				log.warn("Corrupted projectResourceAccess with id {} deleting from DB", pra.getId());
				try {
					BeanUtil.getBean(ProjectResourceAccessRepository.class).deleteById(pra.getId());
					BeanUtil.getBean(EntityManager.class).getEntityManagerFactory().getCache().evictAll();
				} catch (final Exception e) {
				}
			}
		});
		this.projectResourceAccesses.removeIf(pra -> pra.getResource() == null);
		return this.projectResourceAccesses;
	}

	@JsonSetter("app")
	public void setAppJson(String appid) {
		if (StringUtils.hasText(appid)) {
			final App a = new App();
			a.setId(appid);
			this.setApp(a);
		}
	}

	@JsonSetter("projectResourceAccesses")
	public void setProjectResourceAccessesJson(Set<ProjectResourceAccess> projectResourceAccesses) {
		projectResourceAccesses.forEach(pra -> {
			pra.setProject(this);
			this.projectResourceAccesses.add(pra);
		});
	}

	@JsonSetter("users")
	public void setUsersJson(Set<String> users) {
		users.forEach(s -> {
			final User u = new User();
			u.setUserId(s);
			this.users.add(u);
		});
	}

	@Override
	public String serialize() throws IOException {
		final YAMLMapper mapper = new YAMLMapper();
		final ObjectNode node = new YAMLMapper().valueToTree(this);
		node.put("app", app == null ? null : app.getId());
		final ArrayNode nu = mapper.createArrayNode();
		users.forEach(pra -> nu.add(pra.getUserId()));
		node.set("users", nu);
		try {
			return mapper.writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			return null;
		}
	}

	@Override
	public String fileName() {
		return getIdentification() + ".yaml";
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == null) {
			return false;
		}

		if (this.getClass() != obj.getClass()) {
			return false;
		}

		final Project that = (Project) obj;
		if (that.getId() != null && getId() != null) {
			return that.getId().equals(getId());
		}
		if (that.getIdentification() != null && getIdentification() != null) {
			return that.getIdentification().equals(getIdentification());
		}

		return false;
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(getIdentification(), getId());
	}

	@Override
	public Versionable<Project> runExclusions(Map<String, Set<String>> excludedIds, Set<String> excludedUsers) {
		Versionable<Project> p = Versionable.super.runExclusions(excludedIds, excludedUsers);
		if (p != null) {
			if (app != null && !CollectionUtils.isEmpty(excludedIds)
					&& !CollectionUtils.isEmpty(excludedIds.get(App.class.getSimpleName()))
					&& excludedIds.get(App.class.getSimpleName()).contains(app.getId())) {
				setApp(null);
				projectResourceAccesses.removeIf(pra -> pra.getAppRole() != null);
				p = this;
			}
			if (!users.isEmpty() && !CollectionUtils.isEmpty(excludedUsers)) {
				users.removeIf(u -> excludedUsers.contains(u.getUserId()));
				projectResourceAccesses
						.removeIf(pra -> pra.getUser() != null && excludedUsers.contains(pra.getUser().getUserId()));
				p = this;
			}
			if (!projectResourceAccesses.isEmpty() && !CollectionUtils.isEmpty(excludedIds)) {
				projectResourceAccesses.removeIf(
						pra -> !CollectionUtils.isEmpty(excludedIds.get(pra.getResource().getClass().getSimpleName()))
								&& excludedIds.get(pra.getResource().getClass().getSimpleName())
										.contains(pra.getResource().getId()));
				p = this;
			}
		}
		return p;
	}

	@Override
	public void setOwnerUserId(String userId) {
		final User u = new User();
		u.setUserId(userId);
		setUser(u);
	}
}
