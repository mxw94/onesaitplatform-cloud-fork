package com.minsait.onesait.notification.quartz;

import java.util.List;
import java.util.UUID;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.notification.converter.NotificationConverter;
import com.minsait.onesait.notification.model.mongodb.Notification;
import com.minsait.onesait.notification.quartz.dto.Attachment;
import com.minsait.onesait.notification.services.NotificationService;

import lombok.extern.slf4j.Slf4j;

@Component
@DisallowConcurrentExecution
@Slf4j
public class NotificationJobExecutor implements Job {

	public static final String JOB_NAME_TEMPLATE = "job-%s";
	public static final String TRIGGER_NAME_TEMPLATE = "trigger-%s";
	public static final String GROUP_NAME = "notifications";
	public static final String UNIQUE_KEY_IDENTIFIER = "notification";

	public static final String ATTACHMENTS_KEY = "attachments";

	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Autowired
	private NotificationService notificationService;

	@SuppressWarnings("unchecked")
	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {
		try {
			final Notification notification = MAPPER.readValue(
					(String) context.getJobDetail().getJobDataMap().get(UNIQUE_KEY_IDENTIFIER), Notification.class);
			log.debug("New job fired {}", notification.getNotificationId());
			// Generate new notificationId for each execution
			if (context.getNextFireTime() != null) {
				notification.setId(null);
				notification.setParentNotificationId(notification.getNotificationId());
				notification.setNotificationId(UUID.randomUUID().toString());
			}
			if (context.getJobDetail().getJobDataMap().containsKey(ATTACHMENTS_KEY)) {
				notificationService.sendScheduledNotification(NotificationConverter.INSTANCE.toDTO(notification),
						(List<Attachment>) context.getJobDetail().getJobDataMap().get(ATTACHMENTS_KEY));
			} else {
				notificationService.sendScheduledNotification(NotificationConverter.INSTANCE.toDTO(notification),
						null);
			}

		} catch (final JsonProcessingException e) {
			log.error("Error on scheduled notification Job", e);
		}

	}

}
