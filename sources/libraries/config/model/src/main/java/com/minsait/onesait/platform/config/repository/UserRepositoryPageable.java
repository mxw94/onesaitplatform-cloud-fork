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
package com.minsait.onesait.platform.config.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import com.minsait.onesait.platform.config.model.User;

public interface UserRepositoryPageable extends PagingAndSortingRepository<User, String> {

	@Query("SELECT o FROM User AS o WHERE (LOWER(o.userId) LIKE LOWER(:filter) OR LOWER(o.fullName) LIKE LOWER(:filter) OR LOWER(o.email) LIKE LOWER(:filter) OR LOWER(o.role.id) LIKE LOWER(:filter))")
	List<User> listUsersPageable(@Param("filter") String filter, Pageable pageable);

	@Query("SELECT COUNT(o) FROM User AS o WHERE (LOWER(o.userId) LIKE LOWER(:filter) OR LOWER(o.fullName) LIKE LOWER(:filter) OR LOWER(o.email) LIKE LOWER(:filter) OR LOWER(o.role.id) LIKE LOWER(:filter))")
	Integer listCountUsersPageable(@Param("filter") String filter);

	@Query("SELECT o FROM User AS o WHERE "
	        + "(LOWER(o.userId) LIKE LOWER(:filter) OR LOWER(o.fullName) LIKE LOWER(:filter) OR LOWER(o.email) LIKE LOWER(:filter) OR LOWER(o.role.id) LIKE LOWER(:filter) OR LOWER(o.role.name) LIKE LOWER(:filter)) AND "
	        + "(:userId IS NULL OR LOWER(o.userId) LIKE LOWER(:userId)) AND "
	        + "(:fullName IS NULL OR LOWER(o.fullName) LIKE LOWER(:fullName)) AND "
	        + "(:email IS NULL OR LOWER(o.email) LIKE LOWER(:email)) AND "
	        + "(:role IS NULL OR (LOWER(o.role.name) LIKE LOWER(:role) OR LOWER(o.role.id) LIKE LOWER(:role))) AND "
	        + "(:active IS NULL OR o.active = :active)")
	List<User> findByUserIdAndFullNameAndEmailAndRoleTypeAndActive(@Param("filter") String filter,
			@Param("userId") String userId, @Param("fullName") String fullName, @Param("email") String email,
			@Param("role") String role, @Param("active") boolean active, Pageable pageable);

	@Query("SELECT COUNT(o) FROM User AS o WHERE "
			+ "(LOWER(o.userId) LIKE LOWER(:filter) OR LOWER(o.fullName) LIKE LOWER(:filter) OR LOWER(o.email) LIKE LOWER(:filter) OR  LOWER(o.role.id) LIKE LOWER(:filter) OR LOWER(o.role.name) LIKE LOWER(:filter)) AND "
	        + "(:userId IS NULL OR LOWER(o.userId) LIKE LOWER(:userId)) AND "
	        + "(:fullName IS NULL OR LOWER(o.fullName) LIKE LOWER(:fullName)) AND "
	        + "(:email IS NULL OR LOWER(o.email) LIKE LOWER(:email)) AND "
	        + "(:role IS NULL OR (LOWER(o.role.name) LIKE LOWER(:role) OR LOWER(o.role.id) LIKE LOWER(:role))) AND "
	        + "(:active IS NULL OR o.active = :active)")
	Integer countByUserIdAndFullNameAndEmailAndRoleTypeAndActive(@Param("filter") String filter,
			@Param("userId") String userId, @Param("fullName") String fullName, @Param("email") String email,
			@Param("role") String role, @Param("active") boolean active);

	@Query("SELECT o FROM User AS o WHERE "
	        + "(LOWER(o.userId) LIKE LOWER(:filter) OR LOWER(o.fullName) LIKE LOWER(:filter) OR LOWER(o.email) LIKE LOWER(:filter) OR LOWER(o.role.id) LIKE LOWER(:filter) OR LOWER(o.role.name) LIKE LOWER(:filter)) AND "
	        + "(:userId IS NULL OR LOWER(o.userId) LIKE LOWER(:userId)) AND "
	        + "(:fullName IS NULL OR LOWER(o.fullName) LIKE LOWER(:fullName)) AND " 
	        + "(:email IS NULL OR LOWER(o.email) LIKE LOWER(:email)) AND "
	        + "(:role IS NULL OR (LOWER(o.role.name) LIKE LOWER(:role) OR LOWER(o.role.id) LIKE LOWER(:role)))")
	List<User> findByUserIdAndFullNameAndEmailAndRoleType(@Param("filter") String filter,
			@Param("userId") String userId, @Param("fullName") String fullName, @Param("email") String email,
			@Param("role") String role, Pageable pageable);

	@Query("SELECT COUNT(o) FROM User AS o WHERE "
			 + "(LOWER(o.userId) LIKE LOWER(:filter) OR LOWER(o.fullName) LIKE LOWER(:filter) OR LOWER(o.email) LIKE LOWER(:filter) OR LOWER(o.role.id) LIKE LOWER(:filter) OR LOWER(o.role.name) LIKE LOWER(:filter)) AND "
		     + "(:userId IS NULL OR LOWER(o.userId) LIKE LOWER(:userId)) AND "
		     + "(:fullName IS NULL OR LOWER(o.fullName) LIKE LOWER(:fullName)) AND " 
		     + "(:email IS NULL OR LOWER(o.email) LIKE LOWER(:email)) AND "
		     + "(:role IS NULL OR (LOWER(o.role.name) LIKE LOWER(:role) OR LOWER(o.role.id) LIKE LOWER(:role)))")
	Integer countByUserIdAndFullNameAndEmailAndRoleType(@Param("filter") String filter, @Param("userId") String userId,
			@Param("fullName") String fullName, @Param("email") String email, @Param("role") String role);

	List<User> findByUserIdContainingOrFullNameContaining(String userId, String fullName, Pageable pageable);

	@Override
	Page<User> findAll(Pageable pageable);

}
