package com.minsait.onesait.notification.services;

import com.minsait.onesait.notification.dto.NotificationDTO;
import com.minsait.onesait.notification.model.Subscription;

public interface SubscriptionCallerService {

	public void notifySubscriber(NotificationDTO notificationDTO, Subscription subscription);

}
