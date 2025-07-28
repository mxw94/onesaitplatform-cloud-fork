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

import com.minsait.onesait.platform.config.model.BinaryFile;
import com.minsait.onesait.platform.config.model.User;

public interface MinIORepositoryPageable extends PagingAndSortingRepository<BinaryFile, String> {

	
	@Query("select bf from BinaryFile as bf WHERE  (LOWER(bf.id) LIKE LOWER(:filter) OR"
			+ " LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR"
			+ " LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ " LOWER(bf.repository) LIKE LOWER(:repositoryFilter)"
			+ " AND (bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user))")
	List<BinaryFile> findByUserAllowedPaginated(@Param("user") User user, @Param("filter") String filter, @Param("repositoryFilter") String repositoryFilter, Pageable pageable);


	
	@Query("select COUNT(bf) from BinaryFile as bf WHERE (LOWER(bf.id) LIKE LOWER(:filter) OR"
			+ " LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR"
			+ " LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ " LOWER(bf.repository) LIKE LOWER(:repositoryFilter)"
			+ " AND (bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user))")
	Integer countUserAllowedPaginated(@Param("user") User user, @Param("filter") String filter,@Param("repositoryFilter") String repositoryFilter );
	
}
