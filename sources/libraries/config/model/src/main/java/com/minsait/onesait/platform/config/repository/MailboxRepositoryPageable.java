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

import com.minsait.onesait.platform.config.model.Mailbox;
import com.minsait.onesait.platform.config.model.User;

public interface MailboxRepositoryPageable extends PagingAndSortingRepository<Mailbox, String> {

	@Query("SELECT m FROM Mailbox AS m WHERE (m.id LIKE %:filter% OR  LOWER(m.identification) LIKE %:filter% OR LOWER(m.description) LIKE %:filter% OR LOWER(m.user.userId) LIKE %:filter%) AND "
			+ "(m.user=:user OR m.isPublic = true) AND LOWER(m.identification) like %:identification% AND LOWER(m.description) like %:description% ")
	List<Mailbox> findMailboxesByUserAndIdentificationLikeAndDescriptionLikePageable(@Param("user") User user,
			@Param("identification") String identification, @Param("description") String description,
			@Param("filter") String filter, Pageable pageable);

	@Query("SELECT m FROM Mailbox AS m WHERE (m.id LIKE %:filter% OR  LOWER(m.identification) LIKE %:filter% OR LOWER(m.description) LIKE %:filter% OR LOWER(m.user.userId) LIKE %:filter%) AND "
			+ "LOWER(m.identification) like %:identification% AND LOWER(m.description) like %:description%")
	List<Mailbox> findMailboxesByIdentificationLikeAndDescriptionLikePageable(
			@Param("identification") String identification, @Param("description") String description,
			@Param("filter") String filter, Pageable pageable);

	@Query("SELECT COUNT(m) FROM Mailbox AS m WHERE (m.id LIKE %:filter% OR  m.identification LIKE %:filter% OR m.description LIKE %:filter% OR m.user.userId LIKE %:filter%) AND "
			+ "m.identification like %:identification% AND m.description like %:description%")
	Integer countMailboxesByIdentificationLikeAndDescriptionLikePageable(@Param("identification") String identification,
			@Param("description") String description, @Param("filter") String filter);

	@Query("SELECT COUNT(m) FROM Mailbox AS m WHERE (m.id LIKE %:filter% OR  m.identification LIKE %:filter% OR m.description LIKE %:filter% OR m.user.userId LIKE %:filter%) AND "
			+ "m.user=:user AND m.identification like %:identification% AND m.description like %:description% ")
	Integer countMailboxesByUserAndIdentificationLikeAndDescriptionLikePageable(
			@Param("identification") String identification, @Param("description") String description,
			@Param("filter") String filter, @Param("user") User user);

}
