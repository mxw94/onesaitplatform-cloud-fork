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
import com.minsait.onesait.platform.config.model.BinaryFile.RepositoryType;
import com.minsait.onesait.platform.config.model.User;

public interface GridFSRepositoryPageable extends PagingAndSortingRepository<BinaryFile, String> {

	@Query("SELECT bf FROM BinaryFile AS bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter))")
	List<BinaryFile> findAllPageable(@Param("filter") String filter, Pageable pageable,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select COUNT(bf) from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter))")
	Integer countFindAllPageable(@Param("filter") String filter,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("SELECT bf FROM BinaryFile AS bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "LOWER(bf.fileName) NOT LIKE LOWER('Audit_%') AND (LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter))")
	List<BinaryFile> findAllNoAuditPageable(@Param("filter") String filter, Pageable pageable,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select COUNT(bf) from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "LOWER(bf.fileName) NOT LIKE LOWER('Audit_%') AND (LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter))")
	Integer countFindAllNoAuditPageable(@Param("filter") String filter,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("SELECT bf FROM BinaryFile AS bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "LOWER(bf.fileName) NOT LIKE LOWER('Audit_%') AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ "LOWER(bf.repository) LIKE LOWER(:repositoryFilter)")
	List<BinaryFile> findAllNoAuditPageableRepositoryType(@Param("filter") String filter,
			@Param("repositoryFilter") String repositoryFilter, Pageable pageable,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select bf from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ "(bf.user=:user OR bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user))")
	List<BinaryFile> findByUserPageable(@Param("user") User user, @Param("filter") String filter, Pageable pageable,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select COUNT(bf) from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ "(bf.user=:user OR bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user))")
	Integer countFindByUserPageable(@Param("user") User user, @Param("filter") String filter,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select bf from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ "(bf.user=:user OR bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user)) AND (bf.fileName NOT LIKE 'Audit_%')")
	List<BinaryFile> findByUserNoAuditPageble(@Param("user") User user, @Param("filter") String filter,
			Pageable pageable, @Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select COUNT(bf) from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ "(bf.user=:user OR bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user)) AND (bf.fileName NOT LIKE 'Audit_%')")
	Integer countFindByUserNoAuditPageble(@Param("user") User user, @Param("filter") String filter,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select bf from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ " (bf.fileName LIKE :fileName AND bf.identification LIKE :fileId AND bf.fileExtension LIKE :fileExt AND (LOWER(bf.metadata) LIKE LOWER(:metaData) OR bf.metadata IS NULL) AND bf.user.userId LIKE :owner)")
	List<BinaryFile> findAllByCriteriaPageable(@Param("fileName") String fileName, @Param("fileId") String fileId,
			@Param("fileExt") String fileExt, @Param("metaData") String metaData, @Param("owner") String owner,
			@Param("filter") String filter, Pageable pageable,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select COUNT(bf) from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ " (bf.fileName LIKE :fileName AND bf.identification LIKE :fileId AND bf.fileExtension LIKE :fileExt AND (LOWER(bf.metadata) LIKE LOWER(:metaData) OR bf.metadata IS NULL) AND bf.user.userId LIKE :owner)")
	Integer countFindAllByCriteriaPageable(@Param("fileName") String fileName, @Param("fileId") String fileId,
			@Param("fileExt") String fileExt, @Param("metaData") String metaData, @Param("owner") String owner,
			@Param("filter") String filter, @Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select bf from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR (LOWER(bf.metadata) LIKE LOWER(:metaData) OR bf.metadata IS NULL) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ " (bf.fileName LIKE :fileName AND bf.identification LIKE :fileId AND bf.fileExtension LIKE :fileExt AND bf.metadata LIKE :metaData AND bf.user.userId LIKE :owner) AND (bf.fileName NOT LIKE 'Audit_%')")
	List<BinaryFile> findAllByCriteriaNoAuditPageable(@Param("fileName") String fileName,
			@Param("fileId") String fileId, @Param("fileExt") String fileExt, @Param("metaData") String metaData,
			@Param("owner") String owner, @Param("filter") String filter, Pageable pageable,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select COUNT(bf) from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ " (bf.fileName LIKE :fileName AND bf.identification LIKE :fileId AND bf.fileExtension LIKE :fileExt AND (LOWER(bf.metadata) LIKE LOWER(:metaData) OR bf.metadata IS NULL) AND bf.user.userId LIKE :owner) AND (bf.fileName NOT LIKE 'Audit_%')")
	Integer countFindAllByCriteriaNoAuditPageable(@Param("fileName") String fileName, @Param("fileId") String fileId,
			@Param("fileExt") String fileExt, @Param("metaData") String metaData, @Param("owner") String owner,
			@Param("filter") String filter, @Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("SELECT bf FROM BinaryFile AS bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ "((bf.user=:user OR bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user)) AND (LOWER(bf.fileName) LIKE LOWER(:fileName) AND LOWER(bf.identification) LIKE LOWER(:fileId) AND LOWER(bf.fileExtension) LIKE LOWER(:fileExt) AND (LOWER(bf.metadata) LIKE LOWER(:metaData) OR bf.metadata IS NULL)))")
	List<BinaryFile> findByUserByCriteriaPageable(@Param("user") User user, @Param("fileName") String fileName,
			@Param("fileId") String fileId, @Param("fileExt") String fileExt, @Param("metaData") String metaData,
			@Param("filter") String filter, Pageable pageable,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select COUNT(bf) from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ "((bf.user=:user OR bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user)) AND (LOWER(bf.fileName) LIKE LOWER(:fileName) AND LOWER(bf.identification) LIKE LOWER(:fileId) AND LOWER(bf.fileExtension) LIKE LOWER(:fileExt) AND (LOWER(bf.metadata) LIKE LOWER(:metaData) OR bf.metadata IS NULL)))")
	Integer countFindByUserByCriteriaPageable(@Param("user") User user, @Param("fileName") String fileName,
			@Param("fileId") String fileId, @Param("fileExt") String fileExt, @Param("metaData") String metaData,
			@Param("filter") String filter, @Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("SELECT bf FROM BinaryFile AS bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ "((bf.user=:user OR bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user)) AND (LOWER(bf.fileName) LIKE LOWER(:fileName) AND LOWER(bf.identification) LIKE LOWER(:fileId) AND LOWER(bf.fileExtension) LIKE LOWER(:fileExt) AND (LOWER(bf.metadata) LIKE LOWER(:metaData) OR bf.metadata IS NULL)) AND (LOWER(bf.fileName) NOT LIKE LOWER('Audit_%')))")
	List<BinaryFile> findByUserByCriteriaNoAuditPageable(@Param("user") User user, @Param("fileName") String fileName,
			@Param("fileId") String fileId, @Param("fileExt") String fileExt, @Param("metaData") String metaData,
			@Param("filter") String filter, Pageable pageable,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("select COUNT(bf) from BinaryFile as bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter)) AND "
			+ "((bf.user=:user OR bf.isPublic=TRUE OR bf.id IN (SELECT bfa.binaryFile.id FROM BinaryFileAccess AS bfa WHERE bfa.user=:user)) AND (LOWER(bf.fileName) LIKE LOWER(:fileName) AND LOWER(bf.identification) LIKE LOWER(:fileId) AND LOWER(bf.fileExtension) LIKE LOWER(:fileExt) AND (LOWER(bf.metadata) LIKE LOWER(:metaData) OR bf.metadata IS NULL)) AND (LOWER(bf.fileName) NOT LIKE LOWER('Audit_%')))")
	Integer countFindByUserByCriteriaNoAuditPageable(@Param("user") User user, @Param("fileName") String fileName,
			@Param("fileId") String fileId, @Param("fileExt") String fileExt, @Param("metaData") String metaData,
			@Param("filter") String filter, @Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("SELECT bf FROM BinaryFile AS bf WHERE "
			+ "(bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE) AND "
			+ "LOWER(bf.fileName) NOT LIKE LOWER('Audit_%') AND "
			+ "(LOWER(bf.id) LIKE LOWER(:filter) OR LOWER(bf.fileName) LIKE LOWER(:filter) OR LOWER(bf.identification) LIKE LOWER(:filter) OR LOWER(bf.fileExtension) LIKE LOWER(:filter) OR LOWER(bf.metadata) LIKE LOWER(:filter) OR LOWER(bf.user.userId) LIKE LOWER(:filter))")
	List<BinaryFile> findAllNoAudit(@Param("filter") String filter,
			@Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

	@Query("SELECT bf FROM BinaryFile AS bf WHERE bf.repository=:repositoryTypeGRIDFS OR bf.repository=:repositoryTypeFILE")
	Page<BinaryFile> findAll(Pageable pageable, @Param("repositoryTypeGRIDFS") RepositoryType repositoryTypeGRIDFS,
			@Param("repositoryTypeFILE") RepositoryType repositoryTypeFILE);

}
