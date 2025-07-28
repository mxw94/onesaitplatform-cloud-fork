package com.minsait.onesait.notification.services.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.minsait.onesait.notification.dto.MailNotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO.State;
import com.minsait.onesait.notification.quartz.dto.Attachment;
import com.minsait.onesait.notification.repositories.mongodb.NotificationRepository;
import com.minsait.onesait.notification.services.MailNotificationService;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MailNotificationServiceImpl implements MailNotificationService {

	@Autowired
	private JavaMailSender emailSender;
	@Autowired
	private NotificationRepository notificationRepository;

	@Value("${spring.mail.from}")
	private String from;

	@Async
	@Override
	public void sendNotification(MailNotificationDTO mailNotificationDTO, List<Attachment> multipartFiles) {
		try {
			if (multipartFiles != null) {
				sendMultipartHTMLMessage(mailNotificationDTO, multipartFiles);
			} else {
				if (mailNotificationDTO.isHtml()) {
					sendHTMLMessage(mailNotificationDTO);
				} else {
					sendSimpleMessage(mailNotificationDTO);
				}
			}
		} catch (final Exception e) {
			log.error("Error sending Email, notification: {}, to: {}", mailNotificationDTO.getNotificationId(),
					mailNotificationDTO.getTo(), e);
			notificationRepository.updateNotificationStateByNotificationId(mailNotificationDTO.getNotificationId(),
					State.FAILED.name());
		}

	}

	private void sendSimpleMessage(MailNotificationDTO mailNotificationDTO) throws Exception {
		final SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(mailNotificationDTO.getTo().split(";"));
		message.setSubject(mailNotificationDTO.getTitle());
		message.setText(mailNotificationDTO.getMessage());
		if (mailNotificationDTO.getCc() != null) {
			message.setCc(mailNotificationDTO.getCc().split(";"));
		}
		emailSender.send(message);
	}

	private void sendHTMLMessage(MailNotificationDTO mailNotificationDTO) throws Exception {
		final MimeMessage message = emailSender.createMimeMessage();
		final MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");
		helper.setText(mailNotificationDTO.getMessage(), true);
		helper.setFrom(from);
		helper.setTo(mailNotificationDTO.getTo().split(";"));
		helper.setSubject(mailNotificationDTO.getTitle());
		if (mailNotificationDTO.getCc() != null) {
			helper.setCc(mailNotificationDTO.getCc().split(";"));
		}
		emailSender.send(message);
	}

	private void sendMultipartHTMLMessage(MailNotificationDTO mailNotificationDTO, List<Attachment> multipartFiles)
			throws Exception {
		final MimeMessage message = emailSender.createMimeMessage();
		final MimeMessageHelper helper = new MimeMessageHelper(message, true);

		helper.setFrom(from);
		helper.setTo(mailNotificationDTO.getTo().split(";"));
		helper.setSubject(mailNotificationDTO.getTitle());
		if (mailNotificationDTO.isHtml()) {
			helper.setText(mailNotificationDTO.getMessage(), true);
		} else {
			helper.setText(mailNotificationDTO.getMessage());
		}
		for (final Attachment att : multipartFiles) {
			helper.addAttachment(att.getFileName(), new ByteArrayResource(att.getContent()));
		}

		if (mailNotificationDTO.getCc() != null) {
			helper.setCc(mailNotificationDTO.getCc().split(";"));
		}
		emailSender.send(message);

	}

}
