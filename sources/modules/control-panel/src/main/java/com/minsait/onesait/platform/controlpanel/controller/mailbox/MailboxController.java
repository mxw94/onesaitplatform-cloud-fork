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
package com.minsait.onesait.platform.controlpanel.controller.mailbox;

import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.minsait.onesait.platform.config.model.Mailbox;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.services.exceptions.VirtualDatasourceServiceException;
import com.minsait.onesait.platform.config.services.mailbox.MailboxService;
import com.minsait.onesait.platform.config.services.mailbox.dto.MailboxPaginationDTO;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.encryptor.config.JasyptConfig;

import edu.emory.mathcs.backport.java.util.Collections;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
@RequestMapping("/mailbox")
public class MailboxController {

	private static final String VALID_MISSING_ERROR = "mailbox.validation.missing.error";
	private static final String CREATE_REDIRECT = "redirect:/mailbox/create";
	private static final String LIST_REDIRECT = "redirect:/mailbox/list";
	private static final String MAILBOX = "mailbox";
	private static final String APP_USER_ACCESS = "app_user_access";
	private static final String CREATE = "mailbox/create";
	private static final String LIST = "mailbox/list";
	private static final String UPDATE_REDIRECT = "redirect:/mailbox/update/";
	private static final String SHOW_REDIRECT = "redirect:/mailbox/show/";
	private static final String SHOW = "mailbox/show";
	private static final String APP_ID = "appId";
	private static final String REDIRECT_PROJECT_SHOW = "redirect:/projects/update/";
	private static final String APP_WIZARD_ID = "appWizardId";
	private static final String REDIRECT_PROJECT_WIZARD = "redirect:/projects/createwizard/";

	@Autowired
	private AppWebUtils utils;
	@Autowired
	private UserService userService;
	@Autowired
	private MailboxService mailboxService;
	@Autowired
	private HttpSession httpSession;
	@Autowired
	private OPResourceService resourceService;

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER')")
	@GetMapping(value = "/list", produces = "text/html")
	public String listAll(Model model) {
		return LIST;
	}

	@PostMapping(value = "/listmailboxpageable")
	public @ResponseBody MailboxPaginationDTO listPageable(HttpServletRequest request, Model model) {

		// CLEANING APP_ID FROM SESSION
		httpSession.removeAttribute(APP_ID);
		httpSession.removeAttribute(APP_WIZARD_ID);

		User user = userService.getUser(utils.getUserId());

		Integer page = Integer.valueOf(request.getParameter("start"));
		Integer limit = Integer.valueOf(request.getParameter("length"));
		Integer draw = Integer.valueOf(request.getParameter("draw"));
		String filter = request.getParameter("search[value]");

		String columnIndex = request.getParameter("order[0][column]");
		String columName = request.getParameter("columns[" + columnIndex + "][name]") == null ? "identification"
				: request.getParameter("columns[" + columnIndex + "][name]");
		String order = request.getParameter("order[0][dir]") == null ? "ASC" : request.getParameter("order[0][dir]");
		String identification = request.getParameter("identificationFilter");
		String description = request.getParameter("descriptionFilter");
		
		final List<Mailbox> mailboxes = mailboxService.getMailboxesPageable(user, identification, description, filter,
				columName, order, page, limit);

		Integer mailboxesNum = mailboxService.countMailboxesPageable(user, identification, description, filter);
		MailboxPaginationDTO mailboxesDto = new MailboxPaginationDTO();

		mailboxesDto.setITotalRecords(mailboxesNum);
		mailboxesDto.setITotalDisplayRecords(mailboxesNum);
		mailboxesDto.setDraw(draw);
		mailboxesDto.setAaData(mailboxes);
		return mailboxesDto;

	}

	@GetMapping(value = "/create", produces = "text/html")
	public String create(Model model) {
		model.addAttribute(MAILBOX, new Mailbox());
		final Object projectId = httpSession.getAttribute(APP_ID);
		if (projectId != null) {
			model.addAttribute(APP_ID, projectId.toString());
		}
		final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
		if (projectWizardId != null) {
			model.addAttribute(APP_WIZARD_ID, projectWizardId.toString());
		}
		return CREATE;
	}

	@GetMapping(value = "/show/{id}", produces = "text/html")
	public String show(Model model, @PathVariable("id") String id) {
		User user = userService.getUser(utils.getUserId());
		Mailbox mailbox = mailboxService.getMailboxById(id, user, ResourceAccessType.VIEW);
		if (mailbox == null) {
			log.error("Mailbox not found or dont have permission: {}", id);
			return LIST_REDIRECT;
		}
		final ResourceAccessType resourceAccess = resourceService.getResourceAccess(utils.getUserId(), mailbox.getId());
		model.addAttribute(APP_USER_ACCESS, resourceAccess);
		model.addAttribute(MAILBOX, mailbox);
		return SHOW;
	}

	@PostMapping(value = "/create", produces = "text/html")
	public String createMailbox(Model model, @Valid Mailbox mailbox, BindingResult bindingResult,
			RedirectAttributes redirect, HttpServletRequest request) {

		if (bindingResult.hasErrors()) {
			log.debug("Some mailboxes properties missing");
			utils.addRedirectMessage(VALID_MISSING_ERROR, redirect);
			return CREATE_REDIRECT;
		}

		try {
			User user = userService.getUser(utils.getUserId());
			mailboxService.createMailbox(mailbox, user);

			final Object projectId = httpSession.getAttribute(APP_ID);
			if (projectId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.MAILBOX.toString());
				httpSession.setAttribute("resourceIdentificationAdded", mailbox.getIdentification());
				httpSession.removeAttribute(APP_ID);
				return REDIRECT_PROJECT_SHOW + projectId.toString();
			}
			final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
			if (projectWizardId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.MAILBOX.toString());
				httpSession.setAttribute("resourceIdentificationAdded", mailbox.getIdentification());
				httpSession.setAttribute("resourceAppWizardId", projectWizardId.toString());
				httpSession.removeAttribute(APP_WIZARD_ID);
				return REDIRECT_PROJECT_WIZARD;
			}

			return LIST_REDIRECT;
		} catch (final Exception e) {
			log.error("Generic internal error creating mailbox: " + e.getMessage());
			return CREATE_REDIRECT;

		}
	}

	@GetMapping(value = "/update/{id}", produces = "text/html")
	public String update(Model model, @PathVariable("id") String id) {
		try {
			User user = userService.getUser(utils.getUserId());
			Mailbox mailbox = mailboxService.getMailboxById(id, user, ResourceAccessType.MANAGE);
			if (mailbox == null) {
				log.error("Mailbox not found or dont have permission: {}", id);
				return LIST_REDIRECT;
			}
			model.addAttribute(MAILBOX, mailbox);
			model.addAttribute("oldCredentials", mailbox.getCredentials());
			return CREATE;
		} catch (Exception e) {
			log.error("Error updating mailbox with id: {}", id, e);
			return LIST_REDIRECT;
		}
	}

	@PutMapping(value = "/update/{id}", produces = "text/html")
	public String updateMailbox(Model model, @PathVariable("id") String id, @Valid Mailbox mailbox,
			BindingResult bindingResult, RedirectAttributes redirect, HttpServletRequest httpServletRequest) {

		if (bindingResult.hasErrors()) {
			log.debug("Some mailboxes properties missing");
			utils.addRedirectMessage(VALID_MISSING_ERROR, redirect);
			return UPDATE_REDIRECT + id;
		}
		try {
			Boolean maintainCredentials = Boolean.valueOf(httpServletRequest.getParameter("credentialsMaintain"));
			User user = userService.getUser(utils.getUserId());
			Mailbox mailboxDB = mailboxService.getMailboxById(id, user, ResourceAccessType.MANAGE);
			mailbox.setUser(mailboxDB.getUser());
			setPasswordDB(mailbox, maintainCredentials, mailboxDB.getCredentials());
			mailboxService.updateMailbox(mailbox);
		} catch (VirtualDatasourceServiceException e) {
			log.error("Cannot update mailbox", e);
			utils.addRedirectMessage("mailbox.update.error", redirect);
			return CREATE_REDIRECT;
		}
		return SHOW_REDIRECT + id;

	}

	@DeleteMapping("/{id}")
	public String delete(Model model, @PathVariable("id") String id, RedirectAttributes redirect) {

		User user = userService.getUser(utils.getUserId());
		Mailbox mailbox = mailboxService.getMailboxById(id, user, ResourceAccessType.MANAGE);
		if (mailbox != null) {
			try {
				mailboxService.deleteMailbox(id);
			} catch (final Exception e) {
				utils.addRedirectMessageWithParam("mailbox.delete.error", e.getMessage(), redirect);
				log.error("Error deleting mailbox. ", e);
				return SHOW_REDIRECT + id;
			}
			return LIST_REDIRECT;
		} else {
			return LIST_REDIRECT;
		}
	}

	private void setPasswordDB(Mailbox mailbox, Boolean maintainCredentials, String oldCredentials) {
		if (!maintainCredentials) {
			if ("".equals(mailbox.getCredentials())) {
				mailbox.setCredentials(null);
			} else {
				mailbox.setCredentials(JasyptConfig.getEncryptor().encrypt(mailbox.getCredentials()));
			}
		} else {
			mailbox.setCredentials(oldCredentials);
		}
	}

}
