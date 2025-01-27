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

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "APP_ROLE_USER")
@Configurable
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppUserList extends AppUserParent {

	/**
	 *
	 */
	private static final long serialVersionUID = -5195902973038606645L;

	@ManyToOne(fetch = FetchType.EAGER)
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@JoinColumn(name = "ROLE", referencedColumnName = "ID", nullable = false)
	@Getter
	@Setter
	private AppRoleList role;

	@ManyToOne
//	@OnDelete(action = OnDeleteAction.NO_ACTION)
	@CascadeOnDelete
	@JoinColumn(name = "USER_ID", referencedColumnName = "USER_ID", nullable = false)
	@Getter
	@Setter
	private User user;

}
