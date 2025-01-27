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

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "APP")
@Configurable
@ToString
public class AppChild extends AppParent {

	/**
	 *
	 */
	private static final long serialVersionUID = 2199595602818161052L;

	@OneToMany(mappedBy = "app", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@Getter
	@Setter
	private Set<Project> projects = new HashSet<>();

	@ManyToOne
	@JoinColumn(name = "USER_ID", referencedColumnName = "USER_ID", nullable = false)
	@Getter
	@Setter
	private User user;

	@OneToMany(fetch = FetchType.EAGER, mappedBy = "app", cascade = CascadeType.ALL, orphanRemoval = true)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@Getter
	@Setter
	private Set<AppRole> appRoles = new HashSet<>();

	@JoinTable(name = "app_associated", joinColumns = {
			@JoinColumn(name = "parent_app", referencedColumnName = "id", nullable = false) }, inverseJoinColumns = {
					@JoinColumn(name = "child_app", referencedColumnName = "id", nullable = false) })
	@ManyToMany(fetch = FetchType.EAGER)
	@Getter
	@Setter
	private Set<AppChild> childApps;

	public AppChild() {
	};

	public AppChild(String id, String identification, String description, User user, String secret,
			String user_extra_fields, int tokenValiditySeconds, AppRole appRole, Date createAt, Date updateAt) {
		setId(id);
		setIdentification(identification);
		setDescription(description);
		setUser(user);
		setCreatedAt(createAt);
		setUpdatedAt(updateAt);
		setSecret(secret);
		setUserExtraFields(user_extra_fields);
		setTokenValiditySeconds(tokenValiditySeconds);
		final Set<AppRole> appRoles = new HashSet<AppRole>();
		if (appRole != null) {
			appRoles.add(appRole);
		}
		setAppRoles(appRoles);

		/*
		 * Set<App> childapps = new HashSet<App>(); if(childApp != null) {
		 * childApps.add(new App(childApp)); } this.setChildApps(childapps);
		 */
	};

	@Override
	public boolean equals(Object obj) {
		if (obj == null) {
			return false;
		}

		if (this.getClass() != obj.getClass()) {
			return false;
		}

		final AppChild that = (AppChild) obj;
		if (getIdentification() != null) {
			return getIdentification().equals(that.getIdentification());
		}
		return false;
	}

	@Override
	public int hashCode() {

		return java.util.Objects.hash(getIdentification());
	}

	@JsonSetter("user")
	public void setUserJson(String userId) {
		if (StringUtils.hasText(userId)) {
			final User u = new User();
			u.setUserId(userId);
			user = u;
		}
	}

	@JsonGetter("user")
	public String getUserJson() {
		return user == null ? null : user.getUserId();
	}

	@JsonSetter("project")
	public void setProjectJson(String projectId) {
		if (StringUtils.hasText(projectId)) {
			final Project p = new Project();
			p.setId(projectId);
			final App app = new App();
			app.setId(getId());
			p.setApp(app);
			projects.add(p);
		}
	}

	@JsonGetter("projects")
	public Set<String> getProjectsJson() {
	    final Set<String> projectIds = new HashSet<>();
	    if (projects != null && !projects.isEmpty()) {
	        projects.forEach(p -> projectIds.add(p.getId()));
	    }
	    return projectIds;
	}


	@JsonSetter("appRoles")
	public void setAppRolesJson(Set<AppRole> appRoles) {
		appRoles.forEach(ar -> {
			final App app = new App();
			app.setId(getId());
			ar.setApp(app);
			this.appRoles.add(ar);
		});
	}

	@JsonGetter("childApps")
	public Object getChidlAppsJson() {
		final ObjectMapper mapper = new ObjectMapper();
		final ArrayNode n = mapper.createArrayNode();
		childApps.forEach(a -> {
			n.add(a.getId());
		});
		return n;
	}

	// TO-DO version childApp???
	@JsonSetter("childApps")
	public void setChildAppsJson(Set<String> ids) {
		ids.forEach(i -> {
			final AppChild ac = new AppChild();
			ac.setId(i);
			childApps.add(ac);
		});
	}

}
