package com.minsait.onesait.platform.keycloak.model.onesait;

import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "APP_ROLE_TYPE")
@NamedQueries({
		@NamedQuery(name = "findChildAppRoleListById", query = "SELECT arl FROM AppRole arl WHERE id IN (SELECT roles.id FROM AppRole ar JOIN ar.childRoles roles WHERE ar.id= :id )"),
		@NamedQuery(name = "findAppRoleListByApp", query = "SELECT ar FROM AppRole ar WHERE ar.app= :app ") })
public class AppRole {

	@Id
	@GeneratedValue(generator = "uuid")
	@Column(name = "ID", length = 50)
	private String id;

	@ManyToOne
	@JoinColumn(name = "app", nullable = false)
	private App app;

	@Column(name = "NAME", length = 24, nullable = false)
	@NotNull
	private String name;

	@Column(name = "DESCRIPTION", length = 255)
	private String description;

	@JoinTable(name = "app_associated_roles", joinColumns = {
			@JoinColumn(name = "parent_role", referencedColumnName = "id", nullable = false) }, inverseJoinColumns = {
					@JoinColumn(name = "child_role", referencedColumnName = "id", nullable = false) })
	@ManyToMany(fetch = FetchType.EAGER)
	private Set<AppRoleChild> childRoles = new HashSet<>();

	@OneToMany(mappedBy = "role", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JsonIgnore
	private Set<AppUser> appUsers = new HashSet<>();

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public App getApp() {
		return app;
	}

	public void setApp(App app) {
		this.app = app;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Set<AppRoleChild> getChildRoles() {
		return childRoles;
	}

	public void setChildRoles(Set<AppRoleChild> childRoles) {
		this.childRoles = childRoles;
	}

	public Set<AppUser> getAppUsers() {
		return appUsers;
	}

	public void setAppUsers(Set<AppUser> appUsers) {
		this.appUsers = appUsers;
	}
}
