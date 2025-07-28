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
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonRawValue;

@Entity
@Table(name = "APP")
@NamedQuery(name = "findAppByIdentification", query = "SELECT a FROM App a WHERE a.identification= :identification")
public class App {

	@Id
	@GeneratedValue(generator = "uuid")
	@Column(name = "ID", length = 50)
	private String id;

	@Column(name = "IDENTIFICATION", length = 50, unique = true, nullable = false)
	@NotNull
	private String identification;

	@Column(name = "DESCRIPTION", length = 255)
	private String description;

	@Column(name = "TOKEN_VALIDITY_SECONDS")
	private Integer tokenValiditySeconds;

	@Column(name = "SECRET", length = 128)
	private String secret;

	@Column(name = "user_extra_fields", nullable = true)
	@Lob
	@JsonRawValue
	private String userExtraFields;

	@ManyToOne
	@JoinColumn(name = "USER_ID", referencedColumnName = "USER_ID", nullable = false)
	private User user;

	@OneToMany(fetch = FetchType.EAGER, mappedBy = "app", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonIgnore
	private Set<AppRole> appRoles = new HashSet<>();

	@JoinTable(name = "app_associated", joinColumns = {
			@JoinColumn(name = "parent_app", referencedColumnName = "id", nullable = false) }, inverseJoinColumns = {
					@JoinColumn(name = "child_app", referencedColumnName = "id", nullable = false) })
	@ManyToMany(fetch = FetchType.EAGER)
	@JsonIgnore
	private Set<AppChild> childApps;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getIdentification() {
		return identification;
	}

	public void setIdentification(String identification) {
		this.identification = identification;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Integer getTokenValiditySeconds() {
		return tokenValiditySeconds;
	}

	public void setTokenValiditySeconds(Integer tokenValiditySeconds) {
		this.tokenValiditySeconds = tokenValiditySeconds;
	}

	public String getSecret() {
		return secret;
	}

	public void setSecret(String secret) {
		this.secret = secret;
	}

	public String getUserExtraFields() {
		return userExtraFields;
	}

	public void setUserExtraFields(String userExtraFields) {
		this.userExtraFields = userExtraFields;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Set<AppRole> getAppRoles() {
		return appRoles;
	}

	public void setAppRoles(Set<AppRole> appRoles) {
		this.appRoles = appRoles;
	}

	public Set<AppChild> getChildApps() {
		return childApps;
	}

	public void setChildApps(Set<AppChild> childApps) {
		this.childApps = childApps;
	}

}
