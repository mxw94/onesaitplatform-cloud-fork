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

import org.springframework.data.jpa.repository.JpaRepository;

import com.minsait.onesait.platform.config.model.ActionsDigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;

public interface ActionsDigitalTwinTemplateRepository extends JpaRepository<ActionsDigitalTwinTemplate, String> {

	List<ActionsDigitalTwinTemplate> findByNameIgnoreCase(String name);

	List<ActionsDigitalTwinTemplate> findByDescription(String description);

	ActionsDigitalTwinTemplate findByName(String name);

	List<ActionsDigitalTwinTemplate> findAllByOrderByNameAsc();

	List<ActionsDigitalTwinTemplate> findByDescriptionContaining(String description);

	List<ActionsDigitalTwinTemplate> findByNameContaining(String name);

	List<ActionsDigitalTwinTemplate> findByNameLikeAndDescriptionLike(String name, String description);

	List<ActionsDigitalTwinTemplate> findByNameContainingAndDescriptionContaining(String name, String description);

	List<ActionsDigitalTwinTemplate> findByTemplateId(DigitalTwinTemplate digitalTwinType);
}
