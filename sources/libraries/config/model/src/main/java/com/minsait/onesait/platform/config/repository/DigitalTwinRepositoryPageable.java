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

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.Mailbox;
import com.minsait.onesait.platform.config.model.User;

public interface DigitalTwinRepositoryPageable extends PagingAndSortingRepository<DigitalTwin, String> {
	
	@Query("SELECT o FROM DigitalTwin AS o WHERE o.user=:user OR o.isPublic=TRUE")
	public List<DigitalTwin> findByUserAndIsPublic(@Param("user") User user, Pageable pageable);
	
	@Query("SELECT COUNT(o) FROM DigitalTwin AS o")
	public Integer countAll();
	
	@Query("SELECT COUNT(o) FROM DigitalTwin AS o WHERE o.user=:user OR o.isPublic=TRUE")
	public Integer countByUserAndIsPublic(@Param("user") User user);
	
	@Query("SELECT o FROM DigitalTwin AS o WHERE (LOWER(o.id) LIKE %:filter% OR  LOWER(o.identification) LIKE %:filter% OR LOWER(o.user.userId) LIKE %:filter%) AND "
			+ "(o.user=:user OR o.isPublic = true) AND LOWER(o.identification) like %:identification%")
	List<DigitalTwin> findDigitalTwinByUserByIdentificationLikeLikePageable
			(@Param("user") User user,
			@Param("identification") String identification,
			@Param("filter") String filter, Pageable pageable);

	@Query("SELECT o FROM DigitalTwin AS o WHERE (o.id LIKE %:filter% OR LOWER(o.identification) LIKE %:filter% OR LOWER(o.user.userId) LIKE %:filter%) AND "
			+ "LOWER(o.identification) like %:identification%")
	List<DigitalTwin> findDigitalTwinByIdentificationLikeLikePageable(
			@Param("identification") String identification, 
			@Param("filter") String filter, Pageable pageable);
	

}
