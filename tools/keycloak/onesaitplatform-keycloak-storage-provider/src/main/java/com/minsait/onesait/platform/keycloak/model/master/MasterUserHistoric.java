package com.minsait.onesait.platform.keycloak.model.master;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@NamedQueries({
		@NamedQuery(name = "countByName", query = "select count(u) from MasterUserHistoric u where u.masterUser.userId = :username") })
@Entity
@Table(name = "MASTER_USER_HISTORIC")
public class MasterUserHistoric {

	@Id
	@Column(name = "ID", length = 50)
	private String id;

	@ManyToOne
	@JoinColumn(name = "MASTER_USER_ID", referencedColumnName = "USER_ID", nullable = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private MasterUser masterUser;

	@Column(name = "PASSWORD", length = 128, nullable = false)
	private String password;

	@Column(name = "CREATED_AT", nullable = false, updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date createdAt;

	@Column(name = "UPDATED_AT", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date updatedAt;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public MasterUser getMasterUser() {
		return masterUser;
	}

	public void setMasterUser(MasterUser masterUser) {
		this.masterUser = masterUser;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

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
