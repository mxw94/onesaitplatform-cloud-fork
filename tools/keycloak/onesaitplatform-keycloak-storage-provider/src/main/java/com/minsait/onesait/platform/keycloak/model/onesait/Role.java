package com.minsait.onesait.platform.keycloak.model.onesait;

import java.io.Serializable;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "ROLE_TYPE")
public class Role implements Serializable {

	private static final long serialVersionUID = 1L;

	public enum Type {
		ROLE_USER, ROLE_EDGE_USER, ROLE_DEVELOPER, ROLE_EDGE_DEVELOPER, ROLE_ADMINISTRATOR, ROLE_EDGE_ADMINISTRATOR,
		ROLE_PLATFORM_ADMIN, ROLE_DATASCIENTIST, ROLE_PARTNER, ROLE_OPERATIONS, ROLE_SYS_ADMIN, ROLE_DEVOPS,
		ROLE_DATAVIEWER, ROLE_PREVERIFIED_ADMINISTRATOR, ROLE_PREVERIFIED_TENANT_USER, ROLE_USER_APL;
	}

	@Id
	@Column(name = "ID")
	private String id;

	public void setIdEnum(Role.Type role) {
		id = role.toString();
	}

	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "ROLE_PARENT", unique = false, nullable = true, insertable = true, updatable = true)
	private Role roleParent;

	@Column(name = "NAME", length = 24, unique = true, nullable = false)
	@NotNull
	private String name;

	@Column(name = "DESCRIPTION", length = 255)
	private String description;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Role getRoleParent() {
		return roleParent;
	}

	public void setRoleParent(Role roleParent) {
		this.roleParent = roleParent;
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

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

}
