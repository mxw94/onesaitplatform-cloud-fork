package com.minsait.onesait.platform.keycloak.model.master;

import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Entity
@Table(name = "TENANT", uniqueConstraints = @UniqueConstraint(columnNames = { "NAME" }))
@NamedQueries({
	@NamedQuery(name = "getByTenantName", query = "select t from Tenant t where t.name = :name")})
public class Tenant {

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public Set<MasterUser> getUsers() {
		return users;
	}

	public Set<Vertical> getVerticals() {
		return verticals;
	}

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(generator = "uuid")
	@Column(name = "ID", length = 50)
	private String id;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Column(name = "NAME", length = 50, nullable = false)
	private String name;

	// TO-DO nivel intermedio Vertical-Tenant

	@OneToMany(mappedBy = "tenant", fetch = FetchType.LAZY, cascade = { CascadeType.REMOVE,
			CascadeType.PERSIST }, orphanRemoval = true)
	private final Set<MasterUser> users = new HashSet<>();

	@ManyToMany(fetch = FetchType.EAGER, mappedBy = "tenants")
	private final Set<Vertical> verticals = new HashSet<>();

}