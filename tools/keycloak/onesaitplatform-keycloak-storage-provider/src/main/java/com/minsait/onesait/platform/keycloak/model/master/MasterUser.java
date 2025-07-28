/*
 * Copyright 2016 Red Hat, Inc. and/or its affiliates
 * and other contributors as indicated by the @author tags.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.minsait.onesait.platform.keycloak.model.master;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Type;

/**
 * @author <a href="mailto:bill@burkecentral.com">Bill Burke</a>
 * @version $Revision: 1 $
 */
@NamedQueries({
		@NamedQuery(name = "getUserByUsername", query = "select u from MasterUser u where u.userId = :username"),
		@NamedQuery(name = "getUserByEmail", query = "select u from MasterUser u where u.email = :email"),
		@NamedQuery(name = "getUserCount", query = "select count(u) from MasterUser u"),
		@NamedQuery(name = "getAllUsers", query = "select u from MasterUser u"),
		@NamedQuery(name = "searchForUser", query = "select u from MasterUser u where "
				+ "( lower(u.userId) like :search ) order by u.userId"),
		@NamedQuery(name = "searchForUserInTenats", query = "select u from MasterUser u JOIN u.tenant t where "
				+ "( lower(u.userId) like :search AND t.id IN :tenants) order by u.userId"),
		@NamedQuery(name = "userCountBySearchAndTenants", query = "select count(u) from MasterUser u JOIN u.tenant t where "
				+ "( lower(u.userId) like :search AND t.id IN :tenants) order by u.userId"),
		@NamedQuery(name = "userCountBySearch", query = "select count(u) from MasterUser u where "
				+ "( lower(u.userId) like :search )") })

@Entity
@Table(name = "MASTER_USER")
public class MasterUser {

	public String getUserId() {
		return userId;
	}

	public Tenant getTenant() {
		return tenant;
	}

	public void setTenant(Tenant tenant) {
		this.tenant = tenant;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getExtraFields() {
		return extraFields;
	}

	public void setExtraFields(String extraFields) {
		this.extraFields = extraFields;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public Integer getFailedAtemps() {
		return failedAtemps;
	}

	public void setFailedAtemps(Integer failedAtemps) {
		this.failedAtemps = failedAtemps;
	}

	public Date getLastLogin() {
		return lastLogin;
	}

	public void setLastLogin(Date lastLogin) {
		this.lastLogin = lastLogin;
	}

	public Date getLastPswdUpdate() {
		return lastPswdUpdate;
	}

	public void setLastPswdUpdate(Date lastPswdUpdate) {
		this.lastPswdUpdate = lastPswdUpdate;
	}

	public Date getResetPass() {
		return resetPass;
	}

	public void setResetPass(Date resetPass) {
		this.resetPass = resetPass;
	}

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "TENANT_ID", referencedColumnName = "ID", nullable = false)
	private Tenant tenant;

	@Id
	@Column(name = "USER_ID", length = 50, unique = true, nullable = false)
	private String userId;

	@Column(name = "PASSWORD", length = 128, nullable = false)
	private String password;

	@Column(name = "EMAIL", length = 255, nullable = false)
	private String email;

	@Column(name = "FULL_NAME", length = 255)
	private String fullName;

	@Column(name = "EXTRA_FIELDS", nullable = true)
	@Lob
	@Type(type = "org.hibernate.type.TextType")
	private String extraFields;

	@Column(name = "ACTIVE", nullable = false, columnDefinition = "BIT")
	private boolean active;

	@Column(name = "FAILED_ATTEMPS")
	private Integer failedAtemps;

	@Column(name = "LAST_LOGIN", nullable = true, updatable = true)
	@Temporal(TemporalType.TIMESTAMP)
	private Date lastLogin;

	@Column(name = "LAST_PSWD_UPDATE", nullable = true, updatable = true)
	@Temporal(TemporalType.TIMESTAMP)
	private Date lastPswdUpdate;

	@Column(name = "RESET_PASS", nullable = true, updatable = true)
	@Temporal(TemporalType.TIMESTAMP)
	private Date resetPass;
	@Column(name = "CREATED_AT", nullable = false, updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date createdAt;

	@Column(name = "UPDATED_AT", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date updatedAt;

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	public Date getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Date updatedAt) {
		this.updatedAt = updatedAt;
	}
}
