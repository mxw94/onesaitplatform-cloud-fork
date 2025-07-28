package com.minsait.onesait.notification.services.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.minsait.onesait.notification.converter.NativeDeviceNotificationConverter;
import com.minsait.onesait.notification.dto.NativeDeviceNotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO.State;
import com.minsait.onesait.notification.dto.PaginatedNativeDeviceNotificationResponse;
import com.minsait.onesait.notification.dto.RegistrationDTO;
import com.minsait.onesait.notification.dto.RegistrationDTO.Platform;
import com.minsait.onesait.notification.exception.RestException;
import com.minsait.onesait.notification.model.mongodb.NativeDeviceNotification;
import com.minsait.onesait.notification.model.mongodb.dto.CountResult;
import com.minsait.onesait.notification.repositories.mongodb.NativeDeviceNotificationRepository;
import com.minsait.onesait.notification.services.NativeDeviceNotificationService;
import com.minsait.onesait.notification.services.NotificationSchedulerService;
import com.windowsazure.messaging.AppleRegistration;
import com.windowsazure.messaging.AppleTemplateRegistration;
import com.windowsazure.messaging.FcmV1Registration;
import com.windowsazure.messaging.FcmV1TemplateRegistration;
import com.windowsazure.messaging.Notification;
import com.windowsazure.messaging.NotificationHub;
import com.windowsazure.messaging.NotificationHubsException;
import com.windowsazure.messaging.Registration;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NativeDeviceNotificationServiceImpl implements NativeDeviceNotificationService {

	@Autowired
	private NotificationHub notificationHub;
	@Autowired
	private NativeDeviceNotificationRepository nativeDeviceNotificationRepository;
	@Autowired
	private NotificationSchedulerService notificationSchedulerService;

	private static final String DEFAULT_TEMPLATE_IOS = "{\n" + "  \"aps\": {\n" + "    \"alert\": {\n"
			+ "      \"title\": \"$(title)\",\n" + "      \"body\": \"$(message)\",\n"
			+ "      \"sound\": \"chime.aiff\"\n" + "    }\n" + "  }\n" + "}\n" + "";

	private static final String DEFAULT_TEMPLATE_ANDROID = "{\n" + "  \"message\": {\n" + "    \"notification\": {\n"
			+ "      \"title\": \"$(title)\",\n" + "      \"body\": \"$(message)\"\n" + "    }\n" + "  }\n" + "}";

	@Override
	public NativeDeviceNotificationDTO sendNotification(NativeDeviceNotificationDTO notificationDTO) {
		notificationDTO.setNotificationId(UUID.randomUUID().toString());
		if (StringUtils.hasText(notificationDTO.getCronExpression())) {
			notificationDTO.setState(State.PENDING);
			final NativeDeviceNotification n = nativeDeviceNotificationRepository
					.save(NativeDeviceNotificationConverter.INSTANCE.toEntity(notificationDTO));
			notificationSchedulerService.scheduleNotification(n);
			return notificationDTO;
		}
		return sendScheduledNotification(notificationDTO);

	}

	@Override
	public NativeDeviceNotificationDTO sendScheduledNotification(NativeDeviceNotificationDTO notificationDTO) {
		final Map<String, String> templateVars = new HashMap<>();
		templateVars.put("title", notificationDTO.getTitle());
		templateVars.put("message", notificationDTO.getMessage());
		if (notificationDTO.getExtraTemplateProps() != null && !notificationDTO.getExtraTemplateProps().isEmpty()) {
			templateVars.putAll(notificationDTO.getExtraTemplateProps());
		}
		notificationDTO.setState(State.DELIVERED);
		try {
			if (StringUtils.hasText(notificationDTO.getTagExpression())) {
				notificationHub.sendNotification(Notification.createTemplateNotification(templateVars),
						notificationDTO.getTagExpression());
			} else {
				if (notificationDTO.getTags().isEmpty()) {
					notificationHub.sendNotification(Notification.createTemplateNotification(templateVars));
				} else {
					notificationHub.sendNotification(Notification.createTemplateNotification(templateVars),
							notificationDTO.getTags());
				}
			}
			nativeDeviceNotificationRepository
					.save(NativeDeviceNotificationConverter.INSTANCE.toEntity(notificationDTO));
			return notificationDTO;
		} catch (final Exception e) {
			log.error("Error sending notification {}", notificationDTO, e);
			notificationDTO.setState(State.FAILED);
			nativeDeviceNotificationRepository
					.save(NativeDeviceNotificationConverter.INSTANCE.toEntity(notificationDTO));
			throw new RestException("Error sending notification", 500);
		}
	}

	@Override
	public RegistrationDTO updateRegistration(RegistrationDTO registrationDTO) {

		try {
			if (StringUtils.hasText(registrationDTO.getRegistrationId())) {
				final Registration registration = notificationHub.getRegistration(registrationDTO.getRegistrationId());
				if (registration == null) {
					createRegistration(registrationDTO);
				} else {

					if (registration instanceof AppleRegistration) {
						final AppleTemplateRegistration atr = new AppleTemplateRegistration();
						atr.setDeviceToken(((AppleRegistration) registration).getDeviceToken());
						atr.setRegistrationId(registrationDTO.getRegistrationId());
						if (!registrationDTO.getTags().isEmpty()) {
							atr.setTags(registration.getTags());
						}
						if (StringUtils.hasText(registrationDTO.getTemplate())) {
							atr.setBodyTemplate(registrationDTO.getTemplate());
						} else {
							registrationDTO.setTemplate(DEFAULT_TEMPLATE_IOS);
							atr.setBodyTemplate(DEFAULT_TEMPLATE_IOS);
						}
						notificationHub.updateRegistration(atr);
					} else if (registration instanceof FcmV1Registration) {
						final FcmV1TemplateRegistration ftr = new FcmV1TemplateRegistration();
						ftr.setFcmRegistrationId(registrationDTO.getDeviceTokenId());
						ftr.setRegistrationId(registrationDTO.getRegistrationId());
						if (!registrationDTO.getTags().isEmpty()) {
							ftr.setTags(registrationDTO.getTags());
						}
						if (StringUtils.hasText(registrationDTO.getTemplate())) {
							ftr.setBodyTemplate(registrationDTO.getTemplate());
						} else {
							registrationDTO.setTemplate(DEFAULT_TEMPLATE_ANDROID);
							ftr.setBodyTemplate(DEFAULT_TEMPLATE_ANDROID);
						}
						notificationHub.updateRegistration(ftr);
					}
				}
			} else {
				createRegistration(registrationDTO);
			}
			return registrationDTO;
		} catch (final NotificationHubsException e) {
			log.error("Error creating/updating registration {}", registrationDTO, e);
			throw new RestException(e.getMessage(), 400);
		}
	}

	@Override
	public PaginatedNativeDeviceNotificationResponse getNotifications(String category, int page, int limit,
			long startTimestamp, long endTimestamp) {
		final int skip = limit * (page - 1);
		final int totalCount = nativeDeviceNotificationRepository
				.countByCategory(category, startTimestamp, endTimestamp).stream().findFirst()
				.map(CountResult::getTotalCount).orElse(0);
		return PaginatedNativeDeviceNotificationResponse.builder().totalCount(totalCount)
				.notifications(nativeDeviceNotificationRepository
						.findByCategory(category, skip, limit, startTimestamp, endTimestamp).stream()
						.map(n -> NativeDeviceNotificationConverter.INSTANCE.toDTO(n)).toList())
				.build();
	}

	private RegistrationDTO createRegistration(RegistrationDTO registrationDTO) throws NotificationHubsException {
		if (registrationDTO.getPlatform().equals(Platform.IOS)) {
			final AppleTemplateRegistration atr = new AppleTemplateRegistration();
			if (StringUtils.hasText(registrationDTO.getTemplate())) {
				atr.setBodyTemplate(registrationDTO.getTemplate());
			} else {
				atr.setBodyTemplate(DEFAULT_TEMPLATE_IOS);
			}
			atr.setDeviceToken(registrationDTO.getDeviceTokenId());
			if (!registrationDTO.getTags().isEmpty()) {
				atr.setTags(registrationDTO.getTags());
			}
			atr.setRegistrationId(createRegistrationId());
			registrationDTO.setRegistrationId(atr.getRegistrationId());
		} else {
			final FcmV1TemplateRegistration ftr = new FcmV1TemplateRegistration();
			if (StringUtils.hasText(registrationDTO.getTemplate())) {
				ftr.setBodyTemplate(registrationDTO.getTemplate());
			} else {
				ftr.setBodyTemplate(DEFAULT_TEMPLATE_ANDROID);
			}
			ftr.setFcmRegistrationId(registrationDTO.getDeviceTokenId());
			if (!registrationDTO.getTags().isEmpty()) {
				ftr.setTags(registrationDTO.getTags());
			}
			ftr.setRegistrationId(createRegistrationId());
			registrationDTO.setRegistrationId(ftr.getRegistrationId());
		}
		return registrationDTO;
	}

	private String createRegistrationId() throws NotificationHubsException {
		return notificationHub.createRegistrationId();
	}

	@Override
	public NativeDeviceNotificationDTO getNotification(String notificationId) {
		return NativeDeviceNotificationConverter.INSTANCE
				.toDTO(nativeDeviceNotificationRepository.findByNotificationId(notificationId));
	}

	@Override
	public void deleteNotification(String notificationId) {
		// Only unschedule notification
		notificationSchedulerService.unscheduleDeviceNotification(notificationId);
		// nativeDeviceNotificationRepository.deleteByNotificationId(notificationId);
	}

}
