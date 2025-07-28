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
import java.util.Set;

import org.eclipse.persistence.config.CacheIsolationType;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.minsait.onesait.platform.config.model.Project.ProjectType;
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
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "PROJECT")
@org.eclipse.persistence.annotations.Cache(isolation = CacheIsolationType.ISOLATED)
@Configurable
public class ProjectList extends ProjectParent {

	private static final long serialVersionUID = 1L;

//	@Fetch(FetchMode.JOIN)
	@ManyToMany(cascade = { CascadeType.PERSIST }, mappedBy = "projects", fetch = FetchType.EAGER)
	@Getter
	@Setter
	@JsonIgnore
	private Set<User> users = new HashSet<>();

//	@Fetch(FetchMode.JOIN)
	@ManyToMany(cascade = { CascadeType.PERSIST }, mappedBy = "projectsUserAppDeveloper", fetch = FetchType.EAGER)
	@Getter
	@Setter
	@JsonIgnore
	private Set<User> usersAppDeveloper = new HashSet<>();

	@Column(name = "TYPE", columnDefinition = "varchar(255)")
	@Enumerated(EnumType.STRING)
	@Getter
	@Setter
	private ProjectType type;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "APP_ID")
	@Getter
	@Setter
	private AppList app;

}
