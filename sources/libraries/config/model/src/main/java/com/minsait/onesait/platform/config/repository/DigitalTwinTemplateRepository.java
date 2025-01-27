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

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.User;

public interface DigitalTwinTemplateRepository extends JpaRepository<DigitalTwinTemplate, String> {

	List<DigitalTwinTemplate> findByIdentificationIgnoreCase(String identification);

	List<DigitalTwinTemplate> findByDescription(String description);

	DigitalTwinTemplate findByIdentification(String identification);

	List<DigitalTwinTemplate> findAllByOrderByIdentificationAsc();

	List<DigitalTwinTemplate> findByDescriptionContaining(String description);

	List<DigitalTwinTemplate> findByIdentificationContaining(String identification);

	List<DigitalTwinTemplate> findByIdContaining(String id);

	@Query("SELECT o FROM DigitalTwinTemplate AS o WHERE LOWER(o.identification) LIKE LOWER(CONCAT('%', :identification, '%')) AND LOWER(o.description) LIKE LOWER(CONCAT('%', :description, '%')) ORDER BY o.identification ASC")
	List<DigitalTwinTemplate> findByIdentificationLikeAndDescriptionLike(@Param("identification") String identification,
			@Param("description") String description);

	@Query("SELECT o FROM DigitalTwinTemplate AS o WHERE LOWER(o.identification) LIKE LOWER(CONCAT('%', :identification, '%')) AND LOWER(o.description) LIKE LOWER(CONCAT('%', :description, '%')) AND (o.user=:user OR o.isPublic=TRUE) ORDER BY o.identification ASC")
	List<DigitalTwinTemplate> findByUserAndIdentificationAndDescriptionLike(@Param("user") User user,
			@Param("identification") String identification, @Param("description") String description);

	List<DigitalTwinTemplate> findByIdentificationContainingAndDescriptionContaining(String identification,
			String description);

	@Override
	void deleteById(String id);

	List<DigitalTwinTemplate> findByUser(User user);

	List<DigitalTwinTemplate> findByUserAndIdentificationLike(User user, String identification);

	List<DigitalTwinTemplate> findByUserAndDescriptionLike(User sessionUser, String description);

	List<DigitalTwinTemplate> findByUserAndDescriptionLikeAndIdentificationLike(User sessionUser, String description,
			String identification);

	List<DigitalTwinTemplate> findByUserAndIdLike(User user, String id);

	@Query("SELECT o.identification FROM DigitalTwinTemplate AS o")
	List<String> findAllIdentifications();

	@Query("SELECT o FROM DigitalTwinTemplate AS o WHERE o.user=:user OR o.isPublic=TRUE")
	List<DigitalTwinTemplate> findByUserAndIsPublic(@Param("user") User user);

	@Modifying
	@Transactional
	default void deleteByIdNotIn(Collection<String> ids) {
		deletePropertyDigitalTwinTemplateIdNotIn(ids);
		deleteActionsDigitalTwinTemplateIdNotIn(ids);
		deleteEventsDigitalTwinTemplateIdNotIn(ids);
		deleteDigitalTwinIdNotIn(ids);
		deleteDigitalTwinTemplateIdNotIn(ids);
	}

	@Modifying
	@Transactional
	@Query("DELETE FROM PropertyDigitalTwinTemplate AS p WHERE p.templateId.id NOT IN :ids")
	void deletePropertyDigitalTwinTemplateIdNotIn(@Param("ids") Collection<String> ids);

	@Modifying
	@Transactional
	@Query("DELETE FROM ActionsDigitalTwinTemplate AS p WHERE p.templateId.id NOT IN :ids")
	void deleteActionsDigitalTwinTemplateIdNotIn(@Param("ids") Collection<String> ids);

	@Modifying
	@Transactional
	@Query("DELETE FROM EventsDigitalTwinTemplate AS p WHERE p.templateId.id NOT IN :ids")
	void deleteEventsDigitalTwinTemplateIdNotIn(@Param("ids") Collection<String> ids);

	@Modifying
	@Transactional
	@Query("DELETE FROM DigitalTwin AS p WHERE p.templateId.id NOT IN :ids")
	void deleteDigitalTwinIdNotIn(@Param("ids") Collection<String> ids);

	@Modifying
	@Transactional
	@Query("DELETE FROM DigitalTwinTemplate AS p WHERE p.id NOT IN :ids")
	void deleteDigitalTwinTemplateIdNotIn(@Param("ids") Collection<String> ids);

}
