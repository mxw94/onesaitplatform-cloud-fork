package com.minsait.onesait.notification.services.impl;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.minsait.onesait.notification.converter.NotificationConverter;
import com.minsait.onesait.notification.converter.SubscriptionConverter;
import com.minsait.onesait.notification.dto.BackendNotificationDTO;
import com.minsait.onesait.notification.dto.DeviceNotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO.State;
import com.minsait.onesait.notification.dto.SubscriptionDTO;
import com.minsait.onesait.notification.exception.RestException;
import com.minsait.onesait.notification.model.Subscription;
import com.minsait.onesait.notification.repositories.DynamicSubscriptionRepository;
import com.minsait.onesait.notification.repositories.SubscriptionRepository;
import com.minsait.onesait.notification.repositories.mongodb.NotificationRepository;
import com.minsait.onesait.notification.services.SubscriptionCallerService;
import com.minsait.onesait.notification.services.SubscriptionService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SubscriptionServiceImpl implements SubscriptionService {

	@Autowired
	private SubscriptionRepository subscriptionRepository;
	@Autowired
	private NotificationRepository notificationRepository;
	@Autowired
	private DynamicSubscriptionRepository dynamicSubscriptionRepository;
	@Autowired
	private SubscriptionCallerService subscriptionCallerService;

	@Override
	public SubscriptionDTO get(String subscriberId) {
		final Subscription subscription = subscriptionRepository.findBySubscriberId(subscriberId);
		if (subscription != null) {
			return SubscriptionConverter.INSTANCE.toDTO(subscription);
		} else {
			throw new RestException("No subscription found for subscriber " + subscriberId, 404);
		}
	}

	@Override
	public void delete(String subscriberId) {
		subscriptionRepository.deleteBySubscriberId(subscriberId);
	}

	@Override
	public SubscriptionDTO subscribe(SubscriptionDTO subscriptionDTO) {
		checkRequiredFields(subscriptionDTO);
		Subscription subscription = SubscriptionConverter.INSTANCE.toEntity(subscriptionDTO);
		subscription = subscriptionRepository.save(mergeIfPossible(subscription));
		return SubscriptionConverter.INSTANCE.toDTO(subscription);
	}

	@Override
	public List<Subscription> getSubscriptions(Map<String, String> subscriptionFields, boolean extrictSubscription) {
		return dynamicSubscriptionRepository.findByDynamicConditions(subscriptionFields, extrictSubscription);
	}

	@Override
	public List<SubscriptionDTO> getSubscriptionsByFieldsMatching(Map<String, String> matchingFields,
			boolean extrictSubscription) {
		return getSubscriptions(matchingFields, extrictSubscription).stream()
				.map(s -> SubscriptionConverter.INSTANCE.toDTO(s)).toList();
	}

	@Override
	public List<SubscriptionDTO> getAll() {
		return subscriptionRepository.findAll().stream().map(s -> SubscriptionConverter.INSTANCE.toDTO(s)).toList();
	}

	@Async
	@Override
	public CompletableFuture<Void> notifySubscriptors(NotificationDTO notificationDTO,
			Map<String, String> subscriptionFields, boolean extrictSubscription) {
		final List<Subscription> subscriptions = getSubscriptions(subscriptionFields, extrictSubscription);

		if (subscriptions.isEmpty() && (notificationDTO instanceof DeviceNotificationDTO
				|| notificationDTO instanceof BackendNotificationDTO)) {
			notificationDTO.setNotificationState(State.NO_SUBSCRIBERS);
			notificationRepository.save(NotificationConverter.INSTANCE.toEntity(notificationDTO));
			return CompletableFuture.completedFuture(null);
		}

		subscriptions.parallelStream()
				.forEach(subscription -> subscriptionCallerService.notifySubscriber(notificationDTO, subscription));

		return CompletableFuture.completedFuture(null);

	}

	private void checkRequiredFields(SubscriptionDTO subscriptionDTO) {
		if (!StringUtils.hasText(subscriptionDTO.getNotificationEndpoint())
				|| !subscriptionDTO.getNotificationEndpoint().toLowerCase().startsWith("http")) {
			throw new RestException("Required notification endpoint not present or invalid", 400);
		}
		if (!StringUtils.hasText(subscriptionDTO.getSubscriberId())) {
			throw new RestException("Required subscription ID not present", 400);
		}
		if (CollectionUtils.isEmpty(subscriptionDTO.getSubscriptionFields())) {
			throw new RestException("Required subscription tags not present", 400);
		}
	}

	private Subscription mergeIfPossible(Subscription subscription) {
		final Subscription subscriptionDB = subscriptionRepository.findBySubscriberId(subscription.getSubscriberId());
		if (subscriptionDB != null) {
			subscriptionDB.setNotificationEndpoint(subscription.getNotificationEndpoint());
			subscriptionDB.getTags().clear();
			subscriptionDB.setTags(subscription.getTags());
			return subscriptionDB;
		}
		return subscription;
	}

}
