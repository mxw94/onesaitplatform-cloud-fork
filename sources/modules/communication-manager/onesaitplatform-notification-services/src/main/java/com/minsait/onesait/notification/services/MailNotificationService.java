package com.minsait.onesait.notification.services;

import java.util.List;

import com.minsait.onesait.notification.dto.MailNotificationDTO;
import com.minsait.onesait.notification.quartz.dto.Attachment;

public interface MailNotificationService {

	public void sendNotification(MailNotificationDTO mailNotificationDTO, List<Attachment> multipartFiles);

}
