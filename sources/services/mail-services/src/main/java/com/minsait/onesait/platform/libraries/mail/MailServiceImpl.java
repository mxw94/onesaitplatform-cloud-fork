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
package com.minsait.onesait.platform.libraries.mail;

import java.io.IOException;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.minsait.onesait.platform.config.model.Mailbox;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.mailbox.MailboxService;
import com.minsait.onesait.platform.libraries.mail.util.HtmlFileAttachment;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class MailServiceImpl implements MailService {

	@Autowired
	@Qualifier("emailSenderDefault")
	public JavaMailSender emailSenderDefault;

	@Autowired
	public MailboxService mailboxService;

	@Autowired
	private ApplicationContext context;

	@Autowired
	@Qualifier("mailFrom")
	public String mailFrom;

	@Override
	public void sendMail(String[] to, String subject, String text) {

		try {
			// emailSender.
			final SimpleMailMessage message = new SimpleMailMessage();
			message.setTo(to);
			message.setSubject(subject);
			message.setText(text);
			message.setFrom(mailFrom);
			emailSenderDefault.send(message);
		} catch (final MailException e) {
			log.error("Error sending mail", e);
			log.error("If you are using GMail check https://support.google.com/accounts/answer/6010255", e);
			throw e;
		}
	}

	@Override
	public void sendMail(String[] to, String subject, String text, String mailbox, User user) {

		try {
			Mailbox mailboxDb = mailboxService.getMailboxByIdentification(mailbox, user, ResourceAccessType.VIEW);
			// emailSender.
			final SimpleMailMessage message = new SimpleMailMessage();
			message.setTo(to);
			message.setSubject(subject);
			message.setText(text);
			message.setFrom(mailboxDb.getMail());
			getJavaMailSenderByMailbox(mailbox, user.getUserId()).send(message);
		} catch (final MailException e) {
			log.error("Error sending mail", e);
			log.error("If you are using GMail check https://support.google.com/accounts/answer/6010255", e);
			throw e;
		}
	}

	@Override
	public void sendMail(String to, String subject, String text) {
		sendMail(toArray(to), subject, text);
	}

	@Override
	public void sendMailWithTemplate(String[] to, String subject, SimpleMailMessage template, String... templateArgs) {
		final String text = String.format(template.getText(), templateArgs);
		sendMail(to, subject, text);
	}

	@Override
	public void sendMailWithTemplate(String to, String subject, SimpleMailMessage template, String... templateArgs) {
		sendMailWithTemplate(toArray(to), subject, template, templateArgs);
	}

	@Override
	public void sendHtmlMailWithFile(String[] to, String subject, String htmlText, String attachName, String attachment,
			boolean htmlenable) throws MessagingException {
		MimeMessageHelper helper = null;
		try {
			final MimeMessage message = emailSenderDefault.createMimeMessage();
			// pass 'true' to the constructor to create a multipart message
			if (attachment != null && attachName != null && attachName != "") {
				helper = new MimeMessageHelper(message, true);

				final byte[] decode = Base64.getDecoder().decode(attachment);
				helper.addAttachment(attachName, new ByteArrayResource(decode));
			} else {
				helper = new MimeMessageHelper(message);
			}

			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(htmlText, htmlenable);
			helper.setFrom(mailFrom);

			emailSenderDefault.send(message);
		} catch (final MessagingException e) {
			log.error("Error sending mail", e);
			log.error("If you are using GMail check https://support.google.com/accounts/answer/6010255");
			throw e;
		}
	}

	public void sendConfirmationMailMessage(String to, String subject, String htmlText, HtmlFileAttachment... files)
			throws MessagingException, IOException {

		MimeMessage message = emailSenderDefault.createMimeMessage();

		// use the true flag to indicate you need a multipart message
		MimeMessageHelper helper = new MimeMessageHelper(message, true);

		helper.setTo(to);
		helper.setSubject(subject);
		helper.setText(htmlText, true);

		for (HtmlFileAttachment file : files) {
			helper.addInline(file.getFileKey(), file.getFile());
		}

		helper.setFrom(mailFrom);

		emailSenderDefault.send(message);
	}

	@Override
	public void sendHtmlMailWithFile(String to, String subject, String text, String attachmentName, String attachment,
			boolean htmlenable) throws MessagingException {
		sendHtmlMailWithFile(toArray(to), subject, text, attachmentName, attachment, htmlenable);
	}

	@Override
	public void sendHtmlMail(String[] to, String subject, String htmlText) throws MessagingException {
		MimeMessage message = emailSenderDefault.createMimeMessage();

		MimeMessageHelper helper = new MimeMessageHelper(message, true);

		helper.setTo(to);
		helper.setSubject(subject);
		helper.setText(htmlText, true);
		helper.setFrom(mailFrom);

		emailSenderDefault.send(message);

	}

	private String[] toArray(String address) {
		final String[] toArray = new String[1];
		toArray[0] = address;
		return toArray;
	}

	private JavaMailSender getJavaMailSenderByMailbox(String mailbox, String user) {

		return (JavaMailSender) context.getBean("emailSenderMailbox", mailbox, user);
	}

	@Override
	public void sendHtmlMailWithFile(String[] to, String subject, String htmlMessage, String attachName,
			byte[] attachment, boolean htmlenable, String mailbox, User user) throws MessagingException {
		MimeMessageHelper helper = null;
		try {
			JavaMailSender emailSender = getJavaMailSenderByMailbox(mailbox, user.getUserId());
			Mailbox mailboxDb = mailboxService.getMailboxByIdentification(mailbox, user, ResourceAccessType.VIEW);
			final MimeMessage message = emailSender.createMimeMessage();
			// pass 'true' to the constructor to create a multipart message
			if (attachment != null && attachName != null && attachName != "") {
				helper = new MimeMessageHelper(message, true);
				helper.addAttachment(attachName, new ByteArrayResource(attachment));
			} else {
				helper = new MimeMessageHelper(message);
			}

			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(htmlMessage, htmlenable);
			helper.setFrom(mailboxDb.getMail());

			emailSender.send(message);
		} catch (final MessagingException e) {
			log.error("Error sending mail", e);
			log.error("If you are using GMail check https://support.google.com/accounts/answer/6010255");
			throw e;
		}
	}

	@Override
	public void sendHtmlMailWithFile(String[] to, String subject, String htmlMessage, String attachName,
			String attachment, boolean htmlenable, String mailbox, User user) throws MessagingException {
		MimeMessageHelper helper = null;
		try {
			JavaMailSender emailSender = getJavaMailSenderByMailbox(mailbox, user.getUserId());
			Mailbox mailboxDb = mailboxService.getMailboxByIdentification(mailbox, user, ResourceAccessType.VIEW);
			final MimeMessage message = emailSender.createMimeMessage();
			// pass 'true' to the constructor to create a multipart message
			if (attachment != null && attachName != null && attachName != "") {
				helper = new MimeMessageHelper(message, true);
				final byte[] decode = Base64.getDecoder().decode(attachment);
				helper.addAttachment(attachName, new ByteArrayResource(decode));
			} else {
				helper = new MimeMessageHelper(message);
			}

			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(htmlMessage, htmlenable);
			helper.setFrom(mailboxDb.getMail());

			emailSender.send(message);
		} catch (final MessagingException e) {
			log.error("Error sending mail", e);
			log.error("If you are using GMail check https://support.google.com/accounts/answer/6010255");
			throw e;
		}
	}

	@Override
	public void sendHtmlMailWithFile(String[] to, String subject, String htmlMessage, String attachName,
			byte[] attachment, boolean htmlenable) throws MessagingException {
		MimeMessageHelper helper = null;
		try {
			final MimeMessage message = emailSenderDefault.createMimeMessage();
			// pass 'true' to the constructor to create a multipart message
			if (attachment != null && attachName != null && attachName != "") {
				helper = new MimeMessageHelper(message, true);
				helper.addAttachment(attachName, new ByteArrayResource(attachment));
			} else {
				helper = new MimeMessageHelper(message);
			}

			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(htmlMessage, htmlenable);
			helper.setFrom(mailFrom);

			emailSenderDefault.send(message);
		} catch (final MessagingException e) {
			log.error("Error sending mail", e);
			log.error("If you are using GMail check https://support.google.com/accounts/answer/6010255");
			throw e;
		}
	}

	@Override
	public void sendMailWithTemplate(String[] to, String subject, SimpleMailMessage template, String mailbox, User user,
			String... templateArgs) {
		final String text = String.format(template.getText(), templateArgs);
		sendMail(to, subject, text, mailbox, user);
	}
}
