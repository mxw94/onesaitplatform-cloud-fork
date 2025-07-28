package com.minsait.onesait.notification.services.impl;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.minsait.onesait.notification.converter.NotificationConverter;
import com.minsait.onesait.notification.dto.BackendNotificationDTO;
import com.minsait.onesait.notification.dto.DeviceNotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO.State;
import com.minsait.onesait.notification.model.Subscription;
import com.minsait.onesait.notification.repositories.mongodb.NotificationRepository;
import com.minsait.onesait.notification.services.SubscriptionCallerService;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.decorators.Decorators;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SubscriptionCallerServiceImpl implements SubscriptionCallerService {

	@Autowired
	@Qualifier("subscriptionsRestClient")
	private RestClient restClient;

	@Autowired
	private CircuitBreakerRegistry circuitBreakerRegistry;
	@Autowired
	private RetryRegistry retryRegistry;
	@Autowired
	private NotificationRepository notificationRepository;

	@Override
	public void notifySubscriber(NotificationDTO notificationDTO, Subscription subscription) {
		try {
			final CircuitBreaker circuitBreaker = circuitBreakerRegistry
					.circuitBreaker(getCircuitBreakerName(subscription.getNotificationEndpoint()));
			final Retry retry = retryRegistry.retry(getRetryName(subscription.getNotificationEndpoint()));

			final Callable<CompletableFuture<Object>> decoratedCall = Decorators.ofCallable(() -> {
				restClient.post().uri(subscription.getNotificationEndpoint()).contentType(MediaType.APPLICATION_JSON)
						.body(notificationDTO).retrieve().toBodilessEntity();
				notificationDTO.setNotificationState(State.DELIVERED);
				log.info("Updating notification {} {} , state: {}", notificationDTO.getNotificationId(),
						subscription.getSubscriberId(), notificationDTO.getNotificationState().name());
				updateNotification(notificationDTO, subscription);
				return CompletableFuture.completedFuture(null);
			}).withRetry(retry).withCircuitBreaker(circuitBreaker)
					.withFallback(ex -> notifyFallback(notificationDTO, subscription, ex)).decorate();
			decoratedCall.call();
		} catch (final Exception e) {
			log.error("Unexpected error sending notification: {} to subscriber: {}",
					notificationDTO.getNotificationId(), subscription.getSubscriberId(), e);
		}

	}

	private void updateNotification(NotificationDTO notificationDTO, Subscription subscription) {
		if (notificationDTO instanceof DeviceNotificationDTO) {
			((DeviceNotificationDTO) notificationDTO).setSubscriberId(subscription.getSubscriberId());
		} else if (notificationDTO instanceof BackendNotificationDTO) {
			((BackendNotificationDTO) notificationDTO).setSubscriberId(subscription.getSubscriberId());
		}
		try {
			notificationRepository.save(NotificationConverter.INSTANCE.toEntity(notificationDTO));
		} catch (final DuplicateKeyException e) {
			updateState(notificationDTO);
		}
	}

	public CompletableFuture<Object> notifyFallback(NotificationDTO notificationDTO, Subscription subscription,
			Throwable ex) {
		log.error("Fallback triggered: Could not notify subscriber {} in endpoint {}. Error: {}",
				subscription.getSubscriberId(), subscription.getNotificationEndpoint(), ex.getMessage());
		notificationDTO.setNotificationState(State.FAILED);
		if (notificationDTO instanceof DeviceNotificationDTO) {
			((DeviceNotificationDTO) notificationDTO).setSubscriberId(subscription.getSubscriberId());
		} else if (notificationDTO instanceof BackendNotificationDTO) {
			((BackendNotificationDTO) notificationDTO).setSubscriberId(subscription.getSubscriberId());
		}
		log.info("Saving notification {} , state: {}", subscription.getSubscriberId(),
				notificationDTO.getNotificationState().name());
		try {
			notificationRepository.save(NotificationConverter.INSTANCE.toEntity(notificationDTO));
		} catch (final DuplicateKeyException e) {
			updateState(notificationDTO);
		}
		return CompletableFuture.completedFuture(null);
	}

	private String getRetryName(String notificationEndpoint) {
		return "notifySubscriptorsRetry_" + notificationEndpoint.hashCode();
	}

	private String getCircuitBreakerName(String notificationEndpoint) {
		return "notifySubscriptors_" + notificationEndpoint.hashCode();
	}

	private void updateState(NotificationDTO notificationDTO) {
		if (notificationDTO instanceof DeviceNotificationDTO) {
			notificationRepository.updateNotificationStateByNotificationIdAndSubscriberId(
					notificationDTO.getNotificationId(), ((DeviceNotificationDTO) notificationDTO).getSubscriberId(),
					State.FAILED.name());
		} else if (notificationDTO instanceof BackendNotificationDTO) {
			notificationRepository.updateNotificationStateByNotificationIdAndSubscriberId(
					notificationDTO.getNotificationId(), ((BackendNotificationDTO) notificationDTO).getSubscriberId(),
					State.FAILED.name());
		}
		notificationRepository.updateNotificationStateByNotificationId(notificationDTO.getNotificationId(),
				State.FAILED.name());
	}

}
