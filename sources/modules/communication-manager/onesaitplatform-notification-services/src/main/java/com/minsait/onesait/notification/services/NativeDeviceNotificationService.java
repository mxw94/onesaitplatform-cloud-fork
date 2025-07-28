package com.minsait.onesait.notification.services;

import com.minsait.onesait.notification.dto.NativeDeviceNotificationDTO;
import com.minsait.onesait.notification.dto.PaginatedNativeDeviceNotificationResponse;
import com.minsait.onesait.notification.dto.RegistrationDTO;

public interface NativeDeviceNotificationService {

	public NativeDeviceNotificationDTO sendNotification(NativeDeviceNotificationDTO notificationDTO);

	public NativeDeviceNotificationDTO sendScheduledNotification(NativeDeviceNotificationDTO notificationDTO);

	RegistrationDTO updateRegistration(RegistrationDTO registrationDTO);

	public PaginatedNativeDeviceNotificationResponse getNotifications(String category, int page, int limit,
			long startTimestamp, long endTimestamp);

	public NativeDeviceNotificationDTO getNotification(String notificationId);

	public void deleteNotification(String notificationId);

}
