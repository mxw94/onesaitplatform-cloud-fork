package com.minsait.onesait.platform.keycloak.model.onesait;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.Type;

@Entity
@Table(name = "USER")
@NamedQuery(name = "findByUserId", query = "SELECT u FROM User u WHERE u.userId= :userId")
public class User implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "USER_ID", length = 50, unique = true, nullable = false)
	@NotNull
	private String userId;

	@Column(name = "EMAIL", length = 255, nullable = false)
	@NotNull
	private String email;

	@ManyToOne
	@JoinColumn(name = "ROLE_ID", referencedColumnName = "ID", nullable = false)
	private Role role;

	@Column(name = "PASSWORD", length = 128, nullable = false)
	@NotNull
	private String password;

	@Column(name = "ACTIVE", nullable = false, columnDefinition = "BIT")
	@NotNull
	private final boolean active = true;

	@Column(name = "FULL_NAME", length = 255)
	@NotNull
	private String fullName;

	@Column(name = "DATE_DELETED")
	@Temporal(TemporalType.DATE)
	private Date dateDeleted;

	@Column(name = "AVATAR", nullable = true)
//	@Lob
	@Type(type = "org.hibernate.type.BinaryType")
	private byte[] avatar;

	@Column(name = "EXTRA_FIELDS", nullable = true)
	@Lob
	@Type(type = "org.hibernate.type.TextType")
	private String extraFields;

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

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public Date getDateDeleted() {
		return dateDeleted;
	}

	public void setDateDeleted(Date dateDeleted) {
		this.dateDeleted = dateDeleted;
	}

	public byte[] getAvatar() {
		return avatar;
	}

	public void setAvatar(byte[] avatar) {
		this.avatar = avatar;
	}

	public String getExtraFields() {
		return extraFields;
	}

	public void setExtraFields(String extraFields) {
		this.extraFields = extraFields;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public boolean isActive() {
		return active;
	}

}
