/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2023 SPAIN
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
package com.minsait.onesait.platform.config.services.user.dto;



import java.util.Date;
import java.util.List;

import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.multitenant.config.model.MasterUser;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@NoArgsConstructor
public class UsersAdditionalInfoDTO extends AuditableEntityWithUUID {
	private static final long serialVersionUID = 1L;

	@Getter
	@Setter
	public String userId;
	
	public UsersAdditionalInfoDTO(MasterUser currentUserTenant, List<User> users) {
		this.setUserId(currentUserTenant.getUserId());
		this.setEmail(currentUserTenant.getEmail());
		this.setFullName(currentUserTenant.getFullName());
		this.setCreatedAt(currentUserTenant.getCreatedAt());
		this.setUpdatedAt(currentUserTenant.getUpdatedAt());
		this.setActive(currentUserTenant.isActive());
		this.setExtraFields(currentUserTenant.getExtraFields());
		this.setTenant(currentUserTenant.getTenant().getName());
		this.setFailedAtemps(currentUserTenant.getFailedAtemps());
		if (currentUserTenant.getLastLogin() != null) {
			this.setLastLogin(currentUserTenant.getLastLogin());
		}
		if (currentUserTenant.getLastPswdUpdate() != null) {
			this.setLastPswdUpdate(currentUserTenant.getLastPswdUpdate());
		}
		if (currentUserTenant.getResetPass() != null) {
			this.setResetPass(currentUserTenant.getResetPass());
		}
	    for (User currentUser : users) {
	        if (currentUser.getUserId().equals(currentUserTenant.getUserId())) {
	            this.setRoleId(currentUser.getRole().getId());
	            if (currentUser.getDateDeleted() != null) {
	                this.setDateDelete(currentUser.getDateDeleted());
	            } 
	            this.setAvatar(currentUser.getAvatar());
	            break;
	        }
	    }
	}
		
	@Getter
	@Setter
	public String email;
	@Getter
	@Setter
	public String fullName;
	@Getter
	@Setter
	public String roleId;
	@Getter
	@Setter
	public Date createdAt;
	@Getter
	@Setter
	public Date updatedAt;
	
	@Getter
	@Setter
	public Date dateDelete;
	
	@Getter
	@Setter
	public Boolean active;
	
	@Getter
	@Setter
	public String extraFields;
	
	@Getter
	@Setter
	byte[] avatar;
	
	@Getter
	@Setter
	public String tenant;
	
	@Getter
	@Setter
	public Integer failedAtemps;
	@Getter
	@Setter
	public Date lastLogin;
	@Getter
	@Setter
	public Date lastPswdUpdate;
	@Getter
	@Setter
	public Date resetPass;
	

}