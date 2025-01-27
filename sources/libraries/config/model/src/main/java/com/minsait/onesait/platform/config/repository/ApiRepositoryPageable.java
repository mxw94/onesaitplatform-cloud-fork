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
package com.minsait.onesait.platform.config.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import com.minsait.onesait.platform.config.dto.ApiForList;
import com.minsait.onesait.platform.config.model.Api;
import com.minsait.onesait.platform.config.model.Api.ApiStates;


public interface ApiRepositoryPageable extends PagingAndSortingRepository<Api, String>{
	
	
	@Query("SELECT new com.minsait.onesait.platform.config.dto.ApiForList(a.id, a.identification, a.description, a.numversion,  a.user, a.apiType, a.isPublic, a.image, a.state, a.imageType, a.apicachetimeout, a.graviteeId, a.createdAt, a.updatedAt) " +
			"FROM Api as a WHERE (LOWER(a.id) LIKE LOWER(:filter) OR  LOWER(a.identification) LIKE LOWER(:filter) OR LOWER(a.description) LIKE LOWER(:filter) OR LOWER(a.user.userId) LIKE LOWER(:filter) OR LOWER(a.state) LIKE LOWER(:filter)) AND "
			   + "(((:userloggedRole = 'ROLE_ADMINISTRATOR') OR (a.user.userId = :userloggedId) OR ((a.isPublic = TRUE) AND (a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.CREATED AND a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.DELETED)) OR ((a.id IN (SELECT ua.api.id FROM UserApi AS ua WHERE ua.api.id = a.id and ua.user.userId = :userloggedId)) AND (a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.CREATED AND a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.DELETED))) AND (a.identification LIKE :apiId AND a.user.userId LIKE :userId ))")
		List<ApiForList> findApisByIdentificationOrUserForAdminOrOwnerOrPublicOrPermissionForListPageable(
				@Param("userloggedId") String userloggedId, @Param("userloggedRole") String userloggedRole,
				@Param("apiId") String apiId, @Param("userId") String userId,
				@Param("filter") String filter, Pageable pageable);
	
	
	@Query("SELECT COUNT(a) " +
			"FROM Api as a WHERE (LOWER(a.id) LIKE LOWER(:filter) OR  LOWER(a.identification) LIKE LOWER(:filter) OR LOWER(a.description) LIKE LOWER(:filter) OR LOWER(a.user.userId) LIKE LOWER(:filter) OR LOWER(a.state) LIKE LOWER(:filter)) AND "
			   + "(((:userloggedRole = 'ROLE_ADMINISTRATOR') OR (a.user.userId = :userloggedId) OR ((a.isPublic = TRUE) AND (a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.CREATED AND a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.DELETED)) OR ((a.id IN (SELECT ua.api.id FROM UserApi AS ua WHERE ua.api.id = a.id and ua.user.userId = :userloggedId)) AND (a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.CREATED AND a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.DELETED))) AND (a.identification LIKE :apiId AND a.user.userId LIKE :userId ))")
		Integer countApisByIdentificationOrUserForAdminOrOwnerOrPublicOrPermissionForListPageable(
				@Param("userloggedId") String userloggedId, @Param("userloggedRole") String userloggedRole,
				@Param("apiId") String apiId, @Param("userId") String userId,
				@Param("filter") String filter);
	
	
	
	@Query("SELECT new com.minsait.onesait.platform.config.dto.ApiForList(a.id, a.identification, a.description, a.numversion,  a.user, a.apiType, a.isPublic,  a.image, a.state, a.imageType, a.apicachetimeout, a.graviteeId, a.createdAt, a.updatedAt) " +
			"FROM Api as a WHERE (LOWER(a.id) LIKE LOWER(:filter) OR  LOWER(a.identification) LIKE LOWER(:filter) OR LOWER(a.description) LIKE LOWER(:filter) OR LOWER(a.user.userId) LIKE LOWER(:filter) OR LOWER(a.state) LIKE LOWER(:filter)) AND "
			   + "(((:userloggedRole = 'ROLE_ADMINISTRATOR') OR (a.user.userId = :userloggedId) OR ((a.isPublic = TRUE) AND (a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.CREATED AND a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.DELETED)) OR ((a.id IN (SELECT ua.api.id FROM UserApi AS ua WHERE ua.api.id = a.id and ua.user.userId = :userloggedId)) AND (a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.CREATED AND a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.DELETED))) AND (a.identification LIKE :apiId AND a.state = :state  AND a.user.userId LIKE :userId))")
		List<ApiForList> findApisByIdentificationOrStateOrUserForAdminOrOwnerOrPublicOrPermissionForListPageable(
				@Param("userloggedId") String userloggedId, @Param("userloggedRole") String userloggedRole,
				@Param("apiId") String apiId, @Param("state") ApiStates state, @Param("userId") String userId,
				@Param("filter") String filter, Pageable pageable);
	
	
	@Query("SELECT COUNT(a) " +
			"FROM Api as a WHERE (LOWER(a.id) LIKE LOWER(:filter) OR  LOWER(a.identification) LIKE LOWER(:filter) OR LOWER(a.description) LIKE LOWER(:filter) OR LOWER(a.user.userId) LIKE LOWER(:filter) OR LOWER(a.state) LIKE LOWER(:filter)) AND "
			   + "(((:userloggedRole = 'ROLE_ADMINISTRATOR') OR (a.user.userId = :userloggedId) OR ((a.isPublic = TRUE) AND (a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.CREATED AND a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.DELETED)) OR ((a.id IN (SELECT ua.api.id FROM UserApi AS ua WHERE ua.api.id = a.id and ua.user.userId = :userloggedId)) AND (a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.CREATED AND a.state != com.minsait.onesait.platform.config.model.Api.ApiStates.DELETED))) AND (a.identification LIKE :apiId AND a.state = :state  AND a.user.userId LIKE :userId))")
	Integer countApisByIdentificationOrStateOrUserForAdminOrOwnerOrPublicOrPermissionForListPageable(
				@Param("userloggedId") String userloggedId, @Param("userloggedRole") String userloggedRole,
				@Param("apiId") String apiId, @Param("state") ApiStates state, @Param("userId") String userId,
				@Param("filter") String filter);
	
	@Override
	Page<Api> findAll(Pageable pageable);


	
	
	

}
