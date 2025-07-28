package com.minsait.onesait.notification.services;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.minsait.onesait.notification.dto.NotificationDTO;
import com.minsait.onesait.notification.dto.SubscriptionDTO;
import com.minsait.onesait.notification.model.Subscription;

public interface SubscriptionService {

	public SubscriptionDTO get(String subscriberId);

	public void delete(String subscriberId);

	public SubscriptionDTO subscribe(SubscriptionDTO subscriptionDTO);

	public List<Subscription> getSubscriptions(Map<String, String> subscriptionFields, boolean extrictSubscription);

	public List<SubscriptionDTO> getSubscriptionsByFieldsMatching(Map<String, String> matchingFields,
			boolean extrictSubscription);

	public List<SubscriptionDTO> getAll();

	public CompletableFuture<Void> notifySubscriptors(NotificationDTO notificationDTO,
			Map<String, String> subscriptionFields, boolean extrictSubscription);

}
