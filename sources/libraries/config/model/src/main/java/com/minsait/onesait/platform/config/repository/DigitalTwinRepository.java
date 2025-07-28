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

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.User;

public interface DigitalTwinRepository extends JpaRepository<DigitalTwin, String> {

	List<DigitalTwin> findByIdentificationIgnoreCase(String DigitalTwinDevice);

	List<DigitalTwin> findByUrl(String description);

	DigitalTwin findByIdentification(String identification);

	DigitalTwin findByLongitudeAndLatitude(String longitude, String latitude);

	List<DigitalTwin> findAllByOrderByIdentificationAsc();

	List<DigitalTwin> findByIdentificationContaining(String identification);

	@Override
	@Transactional
	void deleteById(String id);

	List<DigitalTwin> findByUser(User user);

	List<DigitalTwin> findByUserAndIsPublicTrueAndIdentificationLike(User user, String identification);

	Optional<DigitalTwin> findByUserAndIsPublicTrueAndId(User user, String id);

	List<DigitalTwin> findByTemplateId(DigitalTwinTemplate typeId);

	List<DigitalTwin> findByTemplateId(String typeId);

	@Query("SELECT o.identification FROM DigitalTwin AS o where o.templateId = :templateId")
	List<String> findNamesByTemplateId(@Param("templateId") DigitalTwinTemplate templateId);

	@Query("SELECT o.id FROM DigitalTwin AS o where o.templateId = :templateId")
	List<String> findIdsByTemplateId(@Param("templateId") DigitalTwinTemplate templateId);

	@Query("SELECT o FROM DigitalTwin AS o where o.templateId = :templateId")
	List<DigitalTwin> findAllByTemplateId(@Param("templateId") DigitalTwinTemplate templateId);

	@Query("SELECT o.id FROM DigitalTwin AS o where o.user = :user")
	List<String> findIdsByUser(@Param("user") User user);

	@Query("SELECT o.id FROM DigitalTwin AS o")
	List<String> findAllIds();

	@Query("SELECT o.id FROM DigitalTwin AS o where o.user = :user AND o.templateId = :templateId")
	List<String> findIdsByUserAndTypeId(@Param("user") User user, @Param("templateId") DigitalTwinTemplate templateId);

	@Query("SELECT o FROM DigitalTwin AS o where o.user = :user AND o.templateId = :templateId")
	List<DigitalTwin> findAllByUserAndTypeId(@Param("user") User user,
			@Param("templateId") DigitalTwinTemplate templateId);

	@Modifying
	@Transactional
	void deleteByIdNotIn(Collection<String> ids);

	@Query("SELECT o FROM DigitalTwin AS o WHERE o.user=:user OR o.isPublic=TRUE")
	List<DigitalTwin> findByUserAndIsPublic(@Param("user") User user);

}
