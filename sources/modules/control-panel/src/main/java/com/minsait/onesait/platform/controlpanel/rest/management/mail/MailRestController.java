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
package com.minsait.onesait.platform.controlpanel.rest.management.mail;

import java.io.IOException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.minsait.onesait.platform.config.model.SupportRequest;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.SupportRepository;
import com.minsait.onesait.platform.config.services.email.EmailService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.libraries.mail.MailService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Tag(name = "Mail Management")
@RestController
@ApiResponses({ @ApiResponse(responseCode = "400", description = "Bad request"),
		@ApiResponse(responseCode = "500", description = "Internal server error"),
		@ApiResponse(responseCode = "403", description = "Forbidden") })
@Slf4j
@RequestMapping("api/mail")
public class MailRestController {

	@Value("${onesaitplatform.mailService.mailSupport}")
	private String suportRequest;

	private static final String STATUS_OK = "{\"status\" : \"ok\"}";
	private static final String STATUS_FAIL = "{\"status\" : \"fail\"}";
	private static final String SUPPORT_REQUEST = "Support Request";
	private static final String ERROR_REQUEST = "Error sending the support request: ";

	@Autowired
	EmailService emailService;

	@Autowired
	private AppWebUtils utils;
	@Autowired
	private UserService userService;
	@Autowired
	private MailService mailService;
	@Autowired
	private SupportRepository supportRepository;

	@Operation(summary = "Send mail to support")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = MailService.class)), responseCode = "200", description = "OK"))
	@PostMapping("/sendSupport")
	public ResponseEntity<String> sendSupport(
			@Parameter(description = "Email body message") @RequestBody(required = true) String message,
			@Parameter(description = "Use default mailbox", name = "default") @RequestParam(value = "default", required = true, defaultValue = "true") boolean defaultMailbox,
			@Parameter(description = "Mailbox Identification", name = "mailbox") @RequestParam(value = "mailbox", required = false) String mailbox) {
		final User user = userService.getUserByIdentification(utils.getUserId());
		final String supportRequest;
		supportRequest = "User: " + user.getUserId() + "\nEmail: " + user.getEmail() + "\nText:\n    " + message;

		try {
			if (defaultMailbox) {
				mailService.sendMail(suportRequest, SUPPORT_REQUEST, supportRequest);
			} else {
				mailService.sendMail(toArray(suportRequest), SUPPORT_REQUEST, supportRequest, mailbox, user);
			}
		} catch (final RuntimeException e) {
			log.error(ERROR_REQUEST + e.getMessage());
			return new ResponseEntity<>(STATUS_FAIL, HttpStatus.BAD_REQUEST);
		}
		return new ResponseEntity<>(STATUS_OK, HttpStatus.OK);
	}

	@Operation(summary = "Send html mail to support")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = MailService.class)), responseCode = "200", description = "OK"))
	@PostMapping(value = "/sendHtmlSupport", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<String> sendSupportHtml(
			@Parameter(description = "Email body message (HTML format)") @RequestBody(required = true) String htmlMessage,
			@RequestParam("attachment") MultipartFile attachment,
			@Parameter(description = "Use default mailbox", name = "default") @RequestParam(value = "default", required = true, defaultValue = "true") boolean defaultMailbox,
			@Parameter(description = "Mailbox Identification", name = "mailbox") @RequestParam(value = "mailbox", required = false) String mailbox) {
		try {
			final User user = userService.getUserByIdentification(utils.getUserId());
			if (defaultMailbox) {
				mailService.sendHtmlMailWithFile(toArray(suportRequest), SUPPORT_REQUEST, htmlMessage,
						attachment.getName(), attachment.getBytes(), true);
			} else {
				mailService.sendHtmlMailWithFile(toArray(suportRequest), SUPPORT_REQUEST, htmlMessage,
						attachment.getName(), attachment.getBytes(), true, mailbox, user);
			}
		} catch (final RuntimeException | MessagingException | IOException e) {
			log.error(ERROR_REQUEST + e.getMessage());
			return new ResponseEntity<>(STATUS_FAIL, HttpStatus.BAD_REQUEST);
		}
		return new ResponseEntity<>(STATUS_OK, HttpStatus.OK);
	}

	@Operation(summary = "Send mail to support with templates")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = MailService.class)), responseCode = "200", description = "OK"))
	@PostMapping("/sendTemplatesSupport")
	public ResponseEntity<String> sendSupportTemplates(
			@Parameter(description = "Email template") @RequestBody(required = true) @Valid SimpleMailMessage template,
			@RequestParam("templateArgs") String templateArgs,
			@Parameter(description = "Use default mailbox", name = "default") @RequestParam(value = "default", required = true, defaultValue = "true") boolean defaultMailbox,
			@Parameter(description = "Mailbox Identification", name = "mailbox") @RequestParam(value = "mailbox", required = false) String mailbox) {
		try {
			final User user = userService.getUserByIdentification(utils.getUserId());
			if (defaultMailbox) {
				mailService.sendMailWithTemplate(toArray(suportRequest), SUPPORT_REQUEST, template, templateArgs);
			} else {
				mailService.sendMailWithTemplate(toArray(suportRequest), SUPPORT_REQUEST, template, mailbox, user,
						templateArgs);
			}
		} catch (final RuntimeException e) {
			log.error(ERROR_REQUEST + e.getMessage());
			return new ResponseEntity<>(STATUS_FAIL, HttpStatus.BAD_REQUEST);
		}
		return new ResponseEntity<>(STATUS_OK, HttpStatus.OK);
	}

	@PreAuthorize("!@securityService.hasAnyRole('ROLE_USER')")
	@Operation(summary = "Send mail")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@PostMapping(value = "/send", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<String> sendMail(
			@Parameter(description = "Email message") @RequestPart(required = true) @Valid MailDTO mailDto,
			@RequestPart(value = "attachment", required = false) MultipartFile attachment,
			@Parameter(description = "Use default mailbox", name = "default") @RequestParam(value = "default", required = true, defaultValue = "true") boolean defaultMailbox,
			@Parameter(description = "Mailbox Identification", name = "mailbox") @RequestParam(value = "mailbox", required = false) String mailbox) {
		final User user = userService.getUserByIdentification(utils.getUserId());

		try {
			String message = mailDto.getMessage() + "\n\n Message sent by " + user.getUserId() + "\n Onesait Platform";
			if (defaultMailbox) {
				if (attachment == null) {
					mailService.sendMail(mailDto.getTo(), mailDto.getSubject(), message);
				} else {
					mailService.sendHtmlMailWithFile(mailDto.getTo(), mailDto.getSubject(), mailDto.getMessage(),
							attachment.getOriginalFilename(), attachment.getBytes(), true);
				}
			} else {
				if (attachment == null) {
					mailService.sendMail(mailDto.getTo(), mailDto.getSubject(), message, mailbox, user);
				} else {
					mailService.sendHtmlMailWithFile(mailDto.getTo(), mailDto.getSubject(), mailDto.getMessage(),
							attachment.getOriginalFilename(), attachment.getBytes(), true, mailbox, user);
				}
			}

		} catch (final RuntimeException | MessagingException | IOException e) {
			log.error("Error sending the mail: ", e);
			return new ResponseEntity<>(STATUS_FAIL, HttpStatus.BAD_REQUEST);
		}
		return new ResponseEntity<>(STATUS_OK, HttpStatus.OK);
	}

	@PreAuthorize("!@securityService.hasAnyRole('ROLE_USER')")
	@Operation(summary = "Send html mail")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = MailService.class)), responseCode = "200", description = "OK"))
	@PostMapping(value = "/sendHtml", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<String> sendHtml(
			@Parameter(description = "Email message in HTML format") @RequestBody(required = true) @Valid MailDTO mailDto,
			@RequestPart("attachment") MultipartFile attachment,
			@Parameter(description = "Use default mailbox", name = "default") @RequestParam(value = "default", required = true, defaultValue = "true") boolean defaultMailbox,
			@Parameter(description = "Mailbox Identification", name = "mailbox") @RequestParam(value = "mailbox", required = false) String mailbox) {
		try {
			final User user = userService.getUserByIdentification(utils.getUserId());
			if (defaultMailbox) {
				mailService.sendHtmlMailWithFile(mailDto.getTo(), mailDto.getSubject(), mailDto.getMessage(),
						attachment.getName(), attachment.getBytes(), true);
			} else {
				mailService.sendHtmlMailWithFile(mailDto.getTo(), mailDto.getSubject(), mailDto.getMessage(),
						attachment.getName(), attachment.getBytes(), true, mailbox, user);
			}
		} catch (final RuntimeException | MessagingException | IOException e) {
			log.error(ERROR_REQUEST + e.getMessage());
			return new ResponseEntity<>(STATUS_FAIL, HttpStatus.BAD_REQUEST);
		}
		return new ResponseEntity<>(STATUS_OK, HttpStatus.OK);
	}

	@PreAuthorize("!@securityService.hasAnyRole('ROLE_USER')")
	@Operation(summary = "Send mail with templates")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = MailService.class)), responseCode = "200", description = "OK"))
	@PostMapping("/sendTemplates")
	public ResponseEntity<String> sendTemplates(
			@Parameter(description = "Email message template") @RequestBody SimpleMailMessage template,
			@RequestParam(value = "templateArgs", required = false) String templateArgs,
			@Parameter(description = "Use default mailbox", name = "default") @RequestParam(value = "default", required = true, defaultValue = "true") boolean defaultMailbox,
			@Parameter(description = "Mailbox Identification", name = "mailbox") @RequestParam(value = "mailbox", required = false) String mailbox) {
		try {
			final User user = userService.getUserByIdentification(utils.getUserId());
			if (defaultMailbox) {
				mailService.sendMailWithTemplate(template.getTo(), template.getSubject(), template, templateArgs);
			} else {
				mailService.sendMailWithTemplate(template.getTo(), template.getSubject(), template, mailbox, user,
						templateArgs);
			}
		} catch (final RuntimeException e) {
			log.error(ERROR_REQUEST + e.getMessage());
			return new ResponseEntity<>(STATUS_FAIL, HttpStatus.BAD_REQUEST);
		}
		return new ResponseEntity<>(STATUS_OK, HttpStatus.OK);
	}

	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@Operation(summary = "Send support Request mail")
	@PostMapping("/sendSupportRequest")
	public ResponseEntity<String> sendEmail(@RequestParam("supportRequestId") String supportRequestId,
			@Parameter(description = "Email message") @RequestBody String message,
			@Parameter(description = "Use default mailbox", name = "default") @RequestParam(value = "default", required = true, defaultValue = "true") boolean defaultMailbox,
			@Parameter(description = "Mailbox Identification", name = "mailbox") @RequestParam(value = "mailbox", required = false) String mailbox) {

		final Optional<SupportRequest> opt = supportRepository.findById(supportRequestId);
		if (!opt.isPresent())
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		final User user = opt.get().getUser();

		try {
			if (defaultMailbox) {
				mailService.sendMail(user.getEmail(), SUPPORT_REQUEST, message);
			} else {
				mailService.sendMail(toArray(user.getEmail()), SUPPORT_REQUEST, message, mailbox, user);
			}
			log.info("Send email to: " + user.getEmail() + "with the message" + message);
		} catch (final RuntimeException e) {
			log.error("Error sending the e-mail: " + e.getMessage());
			return new ResponseEntity<>(STATUS_FAIL, HttpStatus.BAD_REQUEST);
		}

		return new ResponseEntity<>(STATUS_OK, HttpStatus.OK);
	}

	private String[] toArray(String address) {
		final String[] array = new String[1];
		array[0] = address;
		return array;
	}
}
