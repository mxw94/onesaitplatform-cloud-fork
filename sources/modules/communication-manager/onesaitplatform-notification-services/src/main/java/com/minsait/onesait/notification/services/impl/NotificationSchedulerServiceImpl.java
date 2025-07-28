package com.minsait.onesait.notification.services.impl;

import java.util.List;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.notification.exception.RestException;
import com.minsait.onesait.notification.model.mongodb.NativeDeviceNotification;
import com.minsait.onesait.notification.model.mongodb.Notification;
import com.minsait.onesait.notification.quartz.DeviceNotificationJobExecutor;
import com.minsait.onesait.notification.quartz.NotificationJobExecutor;
import com.minsait.onesait.notification.quartz.dto.Attachment;
import com.minsait.onesait.notification.services.NotificationSchedulerService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NotificationSchedulerServiceImpl implements NotificationSchedulerService {

	@Autowired
	private Scheduler scheduler;

	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Override
	public void scheduleNotification(Notification notification, List<Attachment> attachments) {
		try {
			final JobBuilder jobDetail = JobBuilder.newJob(NotificationJobExecutor.class)
					.withIdentity(String.format(NotificationJobExecutor.JOB_NAME_TEMPLATE,
							notification.getNotificationId()), NotificationJobExecutor.GROUP_NAME)
					.usingJobData(NotificationJobExecutor.UNIQUE_KEY_IDENTIFIER,
							MAPPER.writeValueAsString(notification));
			if (attachments != null) {
				final JobDataMap jdm = new JobDataMap();
				jdm.put(NotificationJobExecutor.ATTACHMENTS_KEY, attachments);
				jdm.put(NotificationJobExecutor.UNIQUE_KEY_IDENTIFIER, MAPPER.writeValueAsString(notification));
				jobDetail.setJobData(jdm);
			}

			final Trigger trigger = TriggerBuilder.newTrigger()
					.withIdentity(String.format(NotificationJobExecutor.TRIGGER_NAME_TEMPLATE,
							notification.getNotificationId()), NotificationJobExecutor.GROUP_NAME)
					.withSchedule(CronScheduleBuilder.cronSchedule(notification.getCronExpression())).build();
			scheduler.scheduleJob(jobDetail.build(), trigger);
		} catch (final Exception e) {
			log.error("Error while scheduling notification {}", notification, e);
			throw new RestException("Could not schedule notification", 500);
		}
	}

	@Override
	public void unscheduleNotification(String notificationId) {
		try {
			scheduler.unscheduleJob(
					new TriggerKey(String.format(NotificationJobExecutor.TRIGGER_NAME_TEMPLATE, notificationId),
							NotificationJobExecutor.GROUP_NAME));
			scheduler.deleteJob(new JobKey(String.format(NotificationJobExecutor.JOB_NAME_TEMPLATE, notificationId),
					NotificationJobExecutor.GROUP_NAME));
		} catch (final Exception e) {
			log.error("Error while unscheduling notification {}", notificationId, e);
			throw new RestException("Could not unschedule notification", 500);
		}

	}

	@Override
	public void scheduleNotification(NativeDeviceNotification notification) {
		try {
			final JobBuilder jobDetail = JobBuilder.newJob(DeviceNotificationJobExecutor.class)
					.withIdentity(String.format(DeviceNotificationJobExecutor.JOB_NAME_TEMPLATE,
							notification.getNotificationId()), DeviceNotificationJobExecutor.GROUP_NAME)
					.usingJobData(DeviceNotificationJobExecutor.UNIQUE_KEY_IDENTIFIER,
							MAPPER.writeValueAsString(notification));

			final Trigger trigger = TriggerBuilder.newTrigger()
					.withIdentity(String.format(DeviceNotificationJobExecutor.TRIGGER_NAME_TEMPLATE,
							notification.getNotificationId()), DeviceNotificationJobExecutor.GROUP_NAME)
					.withSchedule(CronScheduleBuilder.cronSchedule(notification.getCronExpression())).build();
			scheduler.scheduleJob(jobDetail.build(), trigger);
		} catch (final Exception e) {
			log.error("Error while scheduling notification {}", notification, e);
			throw new RestException("Could not schedule notification", 500);
		}

	}

	@Override
	public void unscheduleDeviceNotification(String notificationId) {
		try {
			scheduler.unscheduleJob(
					new TriggerKey(String.format(DeviceNotificationJobExecutor.TRIGGER_NAME_TEMPLATE, notificationId),
							DeviceNotificationJobExecutor.GROUP_NAME));
			scheduler.deleteJob(
					new JobKey(String.format(DeviceNotificationJobExecutor.JOB_NAME_TEMPLATE, notificationId),
							DeviceNotificationJobExecutor.GROUP_NAME));
		} catch (final Exception e) {
			log.error("Error while unscheduling notification {}", notificationId, e);
			throw new RestException("Could not unschedule notification", 500);
		}
	}

}
