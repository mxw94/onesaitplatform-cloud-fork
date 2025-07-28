package com.minsait.onesait.platform.keycloak.model.master;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

@Entity
@Table(name = "VERTICAL", uniqueConstraints = { @UniqueConstraint(columnNames = { "SCHEMA_DB" }),
		@UniqueConstraint(columnNames = { "NAME" }) })
@NamedQueries({ @NamedQuery(name = "findAllVerticals", query = "SELECT v FROM Vertical v"),
		@NamedQuery(name = "findAllVerticalsByName", query = "SELECT v FROM Vertical v WHERE v.name= :name") })
public class Vertical {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSchema() {
		return schema;
	}

	public void setSchema(String schema) {
		this.schema = schema;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public Set<Tenant> getTenants() {
		return tenants;
	}

	@Id
	@GeneratedValue(generator = "uuid")
	// @GenericGenerator(name = "uuid", strategy = "uuid2")
	@Column(name = "ID", length = 50)
	private String id;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Column(name = "NAME", length = 50, unique = true, nullable = false)
	private String name;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "VERTICAL_TENANT", joinColumns = { @JoinColumn(name = "VERTICAL_ID") }, inverseJoinColumns = {
			@JoinColumn(name = "TENANT_ID") }, uniqueConstraints = @UniqueConstraint(columnNames = { "VERTICAL_ID",
					"TENANT_ID" }))
	private final Set<Tenant> tenants = new HashSet<>();

	@Column(name = "SCHEMA_DB", length = 50, unique = true, nullable = false)
	private String schema;

	public List<String> getTenantNames() {
		return getTenants().stream().map(Tenant::getName).collect(Collectors.toList());
	}

}