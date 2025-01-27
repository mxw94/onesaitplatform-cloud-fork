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
package com.minsait.onesait.platform.config.services.mailbox;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;

import com.minsait.onesait.platform.config.model.Mailbox;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.MailboxRepository;
import com.minsait.onesait.platform.config.repository.MailboxRepositoryPageable;
import com.minsait.onesait.platform.config.services.exceptions.OPResourceServiceException;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.encryptor.config.JasyptConfig;

import jakarta.validation.Valid;

@Service
public class MailboxServiceImpl implements MailboxService {

	@Autowired
	private MailboxRepositoryPageable mailboxRepoPageable;
	@Autowired
	private MailboxRepository mailboxRepo;
	@Autowired
	@Lazy
	private OPResourceService resourceService;

	@Override
	public List<Mailbox> getMailboxesPageable(User user, String identification, String description, String filter,
			String columName, String order, Integer page, Integer limit) {

		filter = filter == null ? "" : filter;
		description = description == null ? "" : description;
		identification = identification == null ? "" : identification;
		int offset = page != 0 ? (page / limit) : page;

		if (user.isAdmin()) {
			return mailboxRepoPageable.findMailboxesByIdentificationLikeAndDescriptionLikePageable(identification.toLowerCase(),
					description.toLowerCase(), filter.toLowerCase(),
					PageRequest.of(offset, limit, Sort.by(Direction.fromString(order.toUpperCase()), columName)));
		} else {
			return mailboxRepoPageable.findMailboxesByUserAndIdentificationLikeAndDescriptionLikePageable(user,
					identification.toLowerCase(), description.toLowerCase(), filter.toLowerCase(),
					PageRequest.of(offset, limit, Sort.by(Direction.fromString(order.toUpperCase()), columName)));
		}

	}

	@Override
	public List<Mailbox> getMailboxesByUser(User user) {

		if (user.isAdmin()) {
			return mailboxRepo.findAll();
		} else {
			return mailboxRepo.findMailboxByUserAllPermissions(user);
		}

	}

	@Override
	public Integer countMailboxesPageable(User user, String identification, String description, String filter) {
		filter = filter == null ? "" : filter;
		description = description == null ? "" : description;
		identification = identification == null ? "" : identification;

		if (user.isAdmin()) {
			return mailboxRepoPageable.countMailboxesByIdentificationLikeAndDescriptionLikePageable(identification,
					description, filter);
		} else {
			return mailboxRepoPageable.countMailboxesByUserAndIdentificationLikeAndDescriptionLikePageable(
					identification, description, filter, user);
		}
	}

	@Override
	public void createMailbox(@Valid Mailbox mailbox, User user) {
		mailbox.setCredentials("ENC(" + JasyptConfig.getEncryptor().encrypt(mailbox.getCredentials()) + ")");
		mailbox.setUser(user);
		mailboxRepo.save(mailbox);
	}

	@Override
	public Mailbox getMailboxById(String id, User user, ResourceAccessType access) {
		Mailbox mailbox = mailboxRepo.findById(id);

		if (user.isAdmin() || mailbox.getUser().equals(user) || mailbox.isPublic()
				|| resourceService.hasAccess(user.getUserId(), mailbox.getId(), access)) {
			return mailbox;
		}
		return null;
	}

	@Override
	public void updateMailbox(@Valid Mailbox mailbox) {
		mailboxRepo.save(mailbox);
	}

	@Override
	public void deleteMailbox(String id) {
		Mailbox mailbox = mailboxRepo.findById(id);
		if (resourceService.isResourceSharedInAnyProject(mailbox)) {
			throw new OPResourceServiceException(
					"This Mailbox is shared within a Project, revoke access from project prior to deleting");
		}
		mailboxRepo.delete(mailbox);
	}

	@Override
	public Mailbox getMailboxByIdentification(String identification, User user, ResourceAccessType access) {
		Mailbox mailbox = mailboxRepo.findByIdentification(identification);

		if (user.isAdmin() || mailbox.getUser().equals(user) || mailbox.isPublic()
				|| resourceService.hasAccess(user.getUserId(), mailbox.getId(), access)) {
			return mailbox;
		}
		return null;
	}

}
