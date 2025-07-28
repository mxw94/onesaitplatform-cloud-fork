package com.minsait.onesait.platform.keycloak.model.onesait;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "APP_ROLE_USER")
public class AppUserChild {

	@Id
	@GeneratedValue(generator = "uuid")
	@Column(name = "ID", length = 50)
	private String id;

	@ManyToOne
	@JoinColumn(name = "ROLE", referencedColumnName = "ID", nullable = false)
	private AppRole role;

	@ManyToOne
	@JoinColumn(name = "USER_ID", referencedColumnName = "USER_ID", nullable = false)
	private User user;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public AppRole getRole() {
		return role;
	}

	public void setRole(AppRole role) {
		this.role = role;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

}
