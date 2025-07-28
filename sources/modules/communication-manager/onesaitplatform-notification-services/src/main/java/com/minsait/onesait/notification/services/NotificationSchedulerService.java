package com.minsait.onesait.notification.services;

import java.util.List;

import com.minsait.onesait.notification.model.mongodb.NativeDeviceNotification;
import com.minsait.onesait.notification.model.mongodb.Notification;
import com.minsait.onesait.notification.quartz.dto.Attachment;

public interface NotificationSchedulerService {

	public void scheduleNotification(Notification notificationDTO, List<Attachment> attachments);

	public void scheduleNotification(NativeDeviceNotification notificationDTO);

	public void unscheduleNotification(String notificationId);

	public void unscheduleDeviceNotification(String notificationId);

}
