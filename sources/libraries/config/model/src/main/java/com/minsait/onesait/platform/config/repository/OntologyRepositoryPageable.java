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

import com.minsait.onesait.platform.config.dto.OntologyForList;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.model.User;

public interface OntologyRepositoryPageable extends PagingAndSortingRepository<Ontology, String>{
	


	

	@Query("SELECT new com.minsait.onesait.platform.config.dto.OntologyForList(o.id, o.identification, o.description, o.user, o.isPublic, o.active, 'null', o.createdAt, o.updatedAt, o.dataModel, o.rtdbDatasource) "
	        + "FROM Ontology AS o "
	        + "WHERE (LOWER(o.id) LIKE LOWER(:filter) OR LOWER(o.identification) LIKE LOWER(:filter) OR LOWER(o.description) LIKE LOWER(:filter) OR LOWER(o.user.userId) LIKE LOWER(:filter) OR LOWER(o.dataModel.identification) LIKE LOWER(:filter) OR LOWER(o.dataModel.type) LIKE LOWER(:filter) OR LOWER(o.rtdbDatasource) LIKE LOWER(:filter)) AND "
	        + "o.user=:user AND LOWER(o.identification) LIKE LOWER(CONCAT('%', :identification, '%')) AND LOWER(o.description) LIKE LOWER(CONCAT('%', :description, '%')) AND "
			+ "(''=':filterAudit' OR o.identification NOT like :filterAudit) AND "
			+ "(''=:filterLog OR o.identification NOT like :filterLog)")
	List<OntologyForList> findOntologiesForListByUserAndIdentificationLikeAndDescriptionLikePageable(@Param("user") User user,
			@Param("identification") String identification, @Param("description") String description, 
			@Param("filterAudit") String filterAudit, @Param("filterLog") String filterLog, @Param("filter") String filter, Pageable pageable);
	
	@Query("SELECT COUNT(o) "
	        + "FROM Ontology AS o "
	        + "WHERE (LOWER(o.id) LIKE LOWER(:filter) OR LOWER(o.identification) LIKE LOWER(:filter) OR LOWER(o.description) LIKE LOWER(:filter) OR LOWER(o.user.userId) LIKE LOWER(:filter) OR LOWER(o.dataModel.identification) LIKE LOWER(:filter) OR LOWER(o.dataModel.type) LIKE LOWER(:filter) OR LOWER(o.rtdbDatasource) LIKE LOWER(:filter)) AND "
	        + "o.user=:user AND LOWER(o.identification) LIKE LOWER(CONCAT('%', :identification, '%')) AND LOWER(o.description) LIKE LOWER(CONCAT('%', :description, '%')) AND "
			+ "(''=':filterAudit' OR o.identification NOT like :filterAudit) AND "
			+ "(''=:filterLog OR o.identification NOT like :filterLog)")
	Integer countOntologiesForListByUserAndIdentificationLikeAndDescriptionLikePageable(@Param("user") User user,
			@Param("identification") String identification, @Param("description") String description, 
			@Param("filterAudit") String filterAudit, @Param("filterLog") String filterLog, @Param("filter") String filter);

	
	@Query("SELECT new com.minsait.onesait.platform.config.dto.OntologyForList(o.id, o.identification, o.description, o.user, o.isPublic, o.active, 'null', o.createdAt, o.updatedAt, o.dataModel, o.rtdbDatasource) "
	        + "FROM Ontology AS o "
	        + "WHERE (LOWER(o.id) LIKE LOWER(:filter) OR LOWER(o.identification) LIKE LOWER(:filter) OR LOWER(o.description) LIKE LOWER(:filter) OR LOWER(o.user.userId) LIKE LOWER(:filter) OR LOWER(o.dataModel.identification) LIKE LOWER(:filter) OR LOWER(o.dataModel.type) LIKE LOWER(:filter) OR LOWER(o.rtdbDatasource) LIKE LOWER(:filter)) AND "	
	        + "(LOWER(o.identification) LIKE LOWER(CONCAT('%', :identification, '%')) AND LOWER(o.description) LIKE LOWER(CONCAT('%', :description, '%')) AND "
			+ "(''=:filterAudit OR o.identification NOT like :filterAudit) AND "
			+ "(''=:filterLog OR o.identification NOT like :filterLog))")
	List<OntologyForList> findOntologiesForListByIdentificationLikeAndDescriptionLikePageable(
			@Param("identification") String identification, @Param("description") String description, @Param("filterAudit") String filterAudit, 
			@Param("filterLog") String filterLog,@Param("filter") String filter, Pageable pageable);
	
	@Query("SELECT COUNT(o) "
	        + "FROM Ontology AS o "
	        + "WHERE (LOWER(o.id) LIKE LOWER(:filter) OR LOWER(o.identification) LIKE LOWER(:filter) OR LOWER(o.description) LIKE LOWER(:filter) OR LOWER(o.user.userId) LIKE LOWER(:filter) OR LOWER(o.dataModel.identification) LIKE LOWER(:filter) OR LOWER(o.dataModel.type) LIKE LOWER(:filter) OR LOWER(o.rtdbDatasource) LIKE LOWER(:filter)) AND "	
	        + "(LOWER(o.identification) LIKE LOWER(CONCAT('%', :identification, '%')) AND LOWER(o.description) LIKE LOWER(CONCAT('%', :description, '%')) AND "
			+ "(''=:filterAudit OR o.identification NOT like :filterAudit) AND "
			+ "(''=:filterLog OR o.identification NOT like :filterLog))")
	Integer countOntologiesForListByIdentificationLikeAndDescriptionLikePageable(
			@Param("identification") String identification, @Param("description") String description, @Param("filterAudit") String filterAudit, 
			@Param("filterLog") String filterLog,@Param("filter") String filter);
	
	
	@Query("SELECT new com.minsait.onesait.platform.config.dto.OntologyForList(o.id, o.identification, o.description, o.user, o.isPublic, o.active, 'null', o.createdAt, o.updatedAt, o.dataModel, o.rtdbDatasource) "
	        + "FROM Ontology AS o " 
	        + "WHERE (LOWER(o.id) LIKE LOWER(:filter) OR LOWER(o.identification) LIKE LOWER(:filter) OR LOWER(o.description) LIKE LOWER(:filter) OR LOWER(o.user.userId) LIKE LOWER(:filter) OR LOWER(o.dataModel.identification) LIKE LOWER(:filter) OR LOWER(o.dataModel.type) LIKE LOWER(:filter) OR LOWER(o.rtdbDatasource) LIKE LOWER(:filter)) AND "
	        + "(o.isPublic=TRUE OR " + "o.user=:user OR "
	        + "o.id IN (SELECT uo.ontology.id FROM OntologyUserAccess AS uo WHERE uo.user=:user)) AND "
	        + "(LOWER(o.identification) LIKE LOWER(CONCAT('%', :identification, '%')) AND LOWER(o.description) LIKE LOWER(CONCAT('%', :description, '%')) AND "
			+ "(''=:filterAudit OR o.identification NOT like :filterAudit) AND "
			+ "(''=:filterLog OR o.identification NOT like :filterLog))")
	List<OntologyForList> findOntologiesForListByUserAndPermissionsANDIdentificationAndDescriptionPageable(
			@Param("user") User user, @Param("identification") String identification, @Param("description") String description,
			@Param("filterAudit") String filterAudit, @Param("filterLog") String filterLog, @Param("filter") String filter, Pageable pageable);

	@Query("SELECT COUNT(o) "
			+ "FROM Ontology AS o "
	        + "WHERE (LOWER(o.id) LIKE LOWER(:filter) OR LOWER(o.identification) LIKE LOWER(:filter) OR LOWER(o.description) LIKE LOWER(:filter) OR LOWER(o.user.userId) LIKE LOWER(:filter) OR LOWER(o.dataModel.identification) LIKE LOWER(:filter) OR LOWER(o.dataModel.type) LIKE LOWER(:filter) OR LOWER(o.rtdbDatasource) LIKE LOWER(:filter)) AND "
	        + "(o.isPublic=TRUE OR " + "o.user=:user OR "
	        + "o.id IN (SELECT uo.ontology.id FROM OntologyUserAccess AS uo WHERE uo.user=:user)) AND "
	        + "(LOWER(o.identification) LIKE LOWER(CONCAT('%', :identification, '%')) AND LOWER(o.description) LIKE LOWER(CONCAT('%', :description, '%')) AND "
			+ "(''=:filterAudit OR o.identification NOT like :filterAudit) AND "
			+ "(''=:filterLog OR o.identification NOT like :filterLog))")
	Integer countOntologiesForListByUserAndPermissionsANDIdentificationAndDescriptionPageable(
			@Param("user") User user, @Param("identification") String identification, @Param("description") String description,
			@Param("filterAudit") String filterAudit, @Param("filterLog") String filterLog, @Param("filter") String filter);
	
	
	@Override
	Page<Ontology> findAll(Pageable pageable);
	
	
	


	
	
	

}
