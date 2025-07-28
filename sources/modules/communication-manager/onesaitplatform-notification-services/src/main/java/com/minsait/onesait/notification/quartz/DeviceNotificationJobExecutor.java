package com.minsait.onesait.notification.quartz;

import java.util.UUID;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.notification.converter.NativeDeviceNotificationConverter;
import com.minsait.onesait.notification.model.mongodb.NativeDeviceNotification;
import com.minsait.onesait.notification.services.NativeDeviceNotificationService;

import lombok.extern.slf4j.Slf4j;

@Component
@DisallowConcurrentExecution
@Slf4j
public class DeviceNotificationJobExecutor implements Job {

	public static final String JOB_NAME_TEMPLATE = "job-%s";
	public static final String TRIGGER_NAME_TEMPLATE = "trigger-%s";
	public static final String GROUP_NAME = "device-notifications";
	public static final String UNIQUE_KEY_IDENTIFIER = "deviceNotification";

	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Autowired
	private NativeDeviceNotificationService nativeDeviceNotificationService;

	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {
		try {
			final NativeDeviceNotification notification = MAPPER.readValue(
					(String) context.getJobDetail().getJobDataMap().get(UNIQUE_KEY_IDENTIFIER),
					NativeDeviceNotification.class);
			log.debug("New device job fired {}", notification.getNotificationId());
			// Generate new notificationId for each execution
			if (context.getNextFireTime() != null) {
				notification.setId(null);
				notification.setParentNotificationId(notification.getNotificationId());
				notification.setNotificationId(UUID.randomUUID().toString());
			}

			nativeDeviceNotificationService
					.sendScheduledNotification(NativeDeviceNotificationConverter.INSTANCE.toDTO(notification));

		} catch (final JsonProcessingException e) {
			log.error("Error on scheduled notification Job", e);
		}

	}

}
