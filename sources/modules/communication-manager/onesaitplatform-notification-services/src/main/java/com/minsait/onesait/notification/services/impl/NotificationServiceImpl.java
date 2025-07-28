package com.minsait.onesait.notification.services.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.minsait.onesait.notification.converter.NotificationConverter;
import com.minsait.onesait.notification.dto.ChatNotificationDTO;
import com.minsait.onesait.notification.dto.ChatNotificationDTO.ChatState;
import com.minsait.onesait.notification.dto.ChatsWrapper;
import com.minsait.onesait.notification.dto.CommunicationDTO;
import com.minsait.onesait.notification.dto.MailNotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO.State;
import com.minsait.onesait.notification.dto.PaginatedNotificationResponse;
import com.minsait.onesait.notification.exception.RestException;
import com.minsait.onesait.notification.model.mongodb.BackendNotification;
import com.minsait.onesait.notification.model.mongodb.ChatNotification;
import com.minsait.onesait.notification.model.mongodb.DeviceNotification;
import com.minsait.onesait.notification.model.mongodb.Notification;
import com.minsait.onesait.notification.model.mongodb.dto.CountResult;
import com.minsait.onesait.notification.model.mongodb.dto.OriginDestinationChatGroup;
import com.minsait.onesait.notification.quartz.dto.Attachment;
import com.minsait.onesait.notification.repositories.mongodb.DynamicNotificationRepository;
import com.minsait.onesait.notification.repositories.mongodb.NotificationRepository;
import com.minsait.onesait.notification.services.CommunicationService;
import com.minsait.onesait.notification.services.MailNotificationService;
import com.minsait.onesait.notification.services.NotificationSchedulerService;
import com.minsait.onesait.notification.services.NotificationService;
import com.minsait.onesait.notification.services.SubscriptionService;
import com.minsait.onesait.notification.utils.ChatUtils;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {

	@Autowired
	private SubscriptionService subscriptionService;
	@Autowired
	private NotificationRepository notificationRepository;
	@Autowired
	private MailNotificationService mailNotificationService;
	@Autowired
	private DynamicNotificationRepository dynamicNotificationRepository;
	@Autowired
	private CommunicationService communicationService;
	@Autowired
	private NotificationSchedulerService notificationSchedulerService;

	@Override
	public NotificationDTO sendNotification(NotificationDTO notificationDTO, List<Attachment> attachments) {
		checkCommunication(notificationDTO);
		notificationDTO.setNotificationId(UUID.randomUUID().toString());

		// Scheduled notifications -> process later
		if (StringUtils.hasText(notificationDTO.getCronExpression())) {
			notificationDTO.setNotificationState(State.PENDING);
			final Notification n = notificationRepository
					.save(NotificationConverter.INSTANCE.toEntity(notificationDTO));
			notificationSchedulerService.scheduleNotification(n, attachments);
			return notificationDTO;
		}

		return sendScheduledNotification(notificationDTO, attachments);
	}

	@Override
	public NotificationDTO sendScheduledNotification(NotificationDTO notificationDTO, List<Attachment> attachments) {

		if (notificationDTO.getType().equals(NotificationDTO.Type.DEVICE)) {
			final DeviceNotification deviceNotification = (DeviceNotification) NotificationConverter.INSTANCE
					.toEntity(notificationDTO);
			subscriptionService.notifySubscriptors(notificationDTO, deviceNotification.getAdditionalProperties(), true);
			return notificationDTO;
		} else if (notificationDTO.getType().equals(NotificationDTO.Type.BACKEND)) {
			final BackendNotification backendNotification = (BackendNotification) NotificationConverter.INSTANCE
					.toEntity(notificationDTO);
			subscriptionService.notifySubscriptors(notificationDTO, backendNotification.getAdditionalProperties(),
					true);
			return notificationDTO;
		} else if (notificationDTO.getType().equals(NotificationDTO.Type.CHAT)) {
			final ChatNotificationDTO chatNotification = (ChatNotificationDTO) notificationDTO;
			if (!StringUtils.hasText(chatNotification.getChatId())) {
				chatNotification.setChatId(UUID.randomUUID().toString());
			} else {
				final ChatNotification cn = notificationRepository.findFirstByChatId(chatNotification.getChatId());
				if (cn != null) {
					chatNotification.setTitle(cn.getTitle());
				}
			}
			chatNotification.setNotificationState(State.DELIVERED);
			notificationRepository.save(NotificationConverter.INSTANCE.toEntity(chatNotification));
			subscriptionService.notifySubscriptors(chatNotification,
					getTargetSubscriptionFields(NotificationConverter.INSTANCE.toEntity(chatNotification)), false);
			return chatNotification;
		} else if (notificationDTO.getType().equals(NotificationDTO.Type.MAIL)) {
			notificationDTO.setNotificationState(State.DELIVERED);
			mailNotificationService.sendNotification((MailNotificationDTO) notificationDTO, attachments);
			notificationRepository.save(NotificationConverter.INSTANCE.toEntity(notificationDTO));
			return notificationDTO;
		}
		throw new RestException("Invalid notification type", 400);
	}

	@Override
	public PaginatedNotificationResponse getNotifications(String subscriberId,
			com.minsait.onesait.notification.dto.NotificationDTO.State state, Boolean acknowledged,
			String communicationType, int page, int limit, long startTimestamp, long endTimestamp) {

		final int skip = limit * (page - 1);
		final int totalCount;
		List<Notification> notifications;

		if (acknowledged == null && state != null) {
			if (communicationType != null) {
				totalCount = notificationRepository
						.countBySubscriberIdAndNotificationStateAndCommunicationType(subscriberId, state.name(),
								startTimestamp, endTimestamp, communicationType)
						.stream().findFirst().map(CountResult::getTotalCount).orElse(0);

				notifications = notificationRepository.findBySubscriberIdAndNotificationStateAndCommunicationType(
						subscriberId, state.name(), skip, limit, startTimestamp, endTimestamp, communicationType);
			} else {
				totalCount = notificationRepository.countBySubscriberIdAndNotificationState(subscriberId, state.name(),
						startTimestamp, endTimestamp).stream().findFirst().map(CountResult::getTotalCount).orElse(0);

				notifications = notificationRepository.findBySubscriberIdAndNotificationState(subscriberId,
						state.name(), skip, limit, startTimestamp, endTimestamp);
			}
		} else if (acknowledged != null && state == null) {
			if (communicationType != null) {
				totalCount = notificationRepository
						.countBySubscriberIdAndAcknowledgedAndCommunicationType(subscriberId, acknowledged,
								startTimestamp, endTimestamp, communicationType)
						.stream().findFirst().map(CountResult::getTotalCount).orElse(0);

				notifications = notificationRepository.findBySubscriberIdAndAcknowledgedAndCommunicationType(
						subscriberId, acknowledged, skip, limit, startTimestamp, endTimestamp, communicationType);
			} else {
				totalCount = notificationRepository
						.countBySubscriberIdAndAcknowledged(subscriberId, acknowledged, startTimestamp, endTimestamp)
						.stream().findFirst().map(CountResult::getTotalCount).orElse(0);

				notifications = notificationRepository.findBySubscriberIdAndAcknowledged(subscriberId, acknowledged,
						skip, limit, startTimestamp, endTimestamp);
			}
		} else if (acknowledged != null && state != null) {
			if (communicationType != null) {
				totalCount = notificationRepository
						.countBySubscriberIdAndAcknowledgedAndNotificationStateAndCommunicationType(subscriberId,
								acknowledged, state.name(), startTimestamp, endTimestamp, communicationType)
						.stream().findFirst().map(CountResult::getTotalCount).orElse(0);

				notifications = notificationRepository
						.findBySubscriberIdAndAcknowledgedAndNotificationStateAndCommunicationType(subscriberId,
								acknowledged, state.name(), skip, limit, startTimestamp, endTimestamp,
								communicationType);
			} else {
				totalCount = notificationRepository
						.countBySubscriberIdAndAcknowledgedAndNotificationState(subscriberId, acknowledged,
								state.name(), startTimestamp, endTimestamp)
						.stream().findFirst().map(CountResult::getTotalCount).orElse(0);

				notifications = notificationRepository.findBySubscriberIdAndAcknowledgedAndNotificationState(
						subscriberId, acknowledged, state.name(), skip, limit, startTimestamp, endTimestamp);
			}
		} else {
			if (communicationType != null) {
				totalCount = notificationRepository.countBySubscriberIdAndCommunicationType(subscriberId,
						startTimestamp, endTimestamp, communicationType).stream().findFirst()
						.map(CountResult::getTotalCount).orElse(0);

				notifications = notificationRepository.findBySubscriberIdAndCommunicationType(subscriberId, skip, limit,
						startTimestamp, endTimestamp, communicationType);
			} else {
				totalCount = notificationRepository.countBySubscriberId(subscriberId, startTimestamp, endTimestamp)
						.stream().findFirst().map(CountResult::getTotalCount).orElse(0);

				notifications = notificationRepository.findBySubscriberId(subscriberId, skip, limit, startTimestamp,
						endTimestamp);
			}
		}

		return PaginatedNotificationResponse.builder().totalCount(totalCount)
				.notifications(notifications.stream().map(NotificationConverter.INSTANCE::toDTO).toList()).build();
	}

	@Override
	public NotificationDTO acknowledge(String notificationId, String subscriberId) {
		Notification notification;
		if (!StringUtils.hasText(subscriberId)) {
			notification = notificationRepository.findByNotificationIdAndNoSubscriber(notificationId);
			if (notification == null) {
				throw new RestException("Notification not found", 404);
			}
			notificationRepository.updateAckByNotificationId(notificationId);
		} else {
			notification = notificationRepository.findByNotificationIdAndSubscriberId(notificationId, subscriberId);
			if (notification == null) {
				throw new RestException("Notification not found", 404);
			}
			notificationRepository.updateAckByNotificationIdAndSubscriberId(notificationId, subscriberId);
		}
		notification.setAcknowledged(true);
		notification.setNotificationState(Notification.State.DELIVERED);
		return NotificationConverter.INSTANCE.toDTO(notification);
	}

	@Override
	public List<ChatsWrapper> getChatsByFilters(String identifier, ChatState state, String communicator, String searchTitle) {
	    List<OriginDestinationChatGroup> groups;

	    boolean hasTitle = searchTitle != null && !searchTitle.isBlank();
	    boolean hasState = state != null;
	    boolean hasCommunicator = communicator != null && !communicator.isBlank();

	    if (hasTitle && hasState && hasCommunicator) {
	        
	        groups = notificationRepository.findByAllFilters(identifier, state.toString(), communicator, searchTitle);
	    } else if (hasState && hasCommunicator) {
	       
	        groups = notificationRepository.findByIdentifierStateCommunicator(identifier, state.toString(), communicator);
	    } else if (hasState && hasTitle) {
	      
	        groups = notificationRepository.findByIdentifierStateAndTitle(identifier, state.toString(), searchTitle);
	    } else if (hasCommunicator && hasTitle) {
	       
	        groups = notificationRepository.findByIdentifierCommunicatorAndTitle(identifier, communicator, searchTitle);
	    } else if (hasState) {
	       
	        groups = notificationRepository.findByIdentifierAndState(identifier, state.toString());
	    } else if (hasCommunicator) {
	       
	        groups = notificationRepository.findByIdentifierAndCommunicator(identifier, communicator);
	    } else if (hasTitle) {
	       
	        groups = notificationRepository.findByIdentifierAndTitle(identifier, searchTitle);
	    } else {
	       
	        groups = notificationRepository.findByIdentifierOnly(identifier);
	    }
	    
	    return ChatUtils.transformGroups(identifier, groups, notificationRepository);
	}


	@Override
	public PaginatedNotificationResponse getChatsByChatId(String chatId, int page, int limit, boolean reverseOrder) {
		final int skip = limit * (page - 1);
		final int timestampOrder = reverseOrder ? -1 : 1;
		final List<ChatNotification> chatNotifications = notificationRepository.findByChatId(chatId, skip, limit,
				timestampOrder);
		final int totalCount = notificationRepository.countByChatId(chatId).stream().findFirst()
				.map(CountResult::getTotalCount).orElse(0);
		return PaginatedNotificationResponse.builder().totalCount(totalCount).notifications(chatNotifications.stream()
				.map(cn -> NotificationConverter.INSTANCE.toDTO(cn)).collect(Collectors.toList())).build();
	}

	@Override
	public void changeChatState(String chatId, ChatState chatState) {
		notificationRepository.updateChatStateByChatId(chatId, chatState.name());
	}

	@Override
	public PaginatedNotificationResponse getNotifications(Map<String, String> matchingFields, String subscriberId,
			State state, Boolean acknowledged, int page, int limit, long startTimestamp, long endTimestamp) {
		final int skip = limit * (page - 1);
		final int totalCount = dynamicNotificationRepository.countNotificationsMatching(matchingFields, subscriberId,
				acknowledged, state != null ? state.name() : null, skip, limit, startTimestamp, endTimestamp)
				.getTotalCount();
		return PaginatedNotificationResponse.builder().totalCount(totalCount)
				.notifications(dynamicNotificationRepository
						.findNotificationsMatching(matchingFields, subscriberId, acknowledged,
								state != null ? state.name() : null, skip, limit, startTimestamp, endTimestamp)
						.stream().map(n -> NotificationConverter.INSTANCE.toDTO(n)).toList())
				.build();
	}

	// fail notification if no communication exist?
	private void checkCommunication(NotificationDTO notificationDTO) {
		if (StringUtils.hasText(notificationDTO.getCommunicationType())) {
			final CommunicationDTO comm = communicationService.get(notificationDTO.getCommunicationType());
			if (comm != null && comm.getNotificationsType().equals(notificationDTO.getType())) {
				return;
			}
		}
		throw new RestException(
				"Invalid communicationType, notifications must have a defined communication type and notification type must match its definition",
				400);
	}

	@Override
	public void deleteNotification(String notificationId) {
		// Only unschedule notification
		notificationSchedulerService.unscheduleNotification(notificationId);
//		notificationRepository.deleteByNotificationId(notificationId);
	}

	@Override
	public List<NotificationDTO> getNotification(String notificationId) {
		return NotificationConverter.INSTANCE.toList(notificationRepository.findByNotificationId(notificationId));
	}

	private Map<String, String> getTargetSubscriptionFields(ChatNotification chatNotification) {
		final Map<String, String> subscriptionFields = new HashMap<>();
		subscriptionFields.put("origin", chatNotification.getOrigin());
		subscriptionFields.put("destination", chatNotification.getDestination());
		subscriptionFields.put("chatId", chatNotification.getChatId());
		return subscriptionFields;
	}

	@Override
	public PaginatedNotificationResponse getNotifications(String category, int page, int limit, long startTimestamp,
			long endTimestamp) {
		final int skip = limit * (page - 1);
		final int totalCount = notificationRepository.countByCategory(category, startTimestamp, endTimestamp).stream()
				.findFirst().map(CountResult::getTotalCount).orElse(0);
		return PaginatedNotificationResponse.builder().totalCount(totalCount)
				.notifications(
						notificationRepository.findByCategory(category, skip, limit, startTimestamp, endTimestamp)
								.stream().map(n -> NotificationConverter.INSTANCE.toDTO(n)).toList())
				.build();
	}
	
	@Override
	public Integer acknowledgeListIds(List<String> notificationIds, String subscriberId) {
		List<Notification> notification;
		if (!StringUtils.hasText(subscriberId)) {
			notification = notificationRepository.findByListNotificationIdsAndNoSubscriber(notificationIds);
			if (notification == null) {
				throw new RestException("Notification not found", 404);
			}
			notificationRepository.updateAckByListNotificationIds(notificationIds);
		} else {
			notification = notificationRepository.findByListNotificationIdsAndSubscriberId(notificationIds, subscriberId);
			if (notification == null) {
				throw new RestException("Notification not found", 404);
			}
			notificationRepository.updateAckByListNotificationIdsAndSubscriberId(notificationIds, subscriberId);
		}
		  return notification.size();
	}
	
	@Override
	public Integer acknowledgeOriginAndDestination(String origin, List<String> targetSubscriptionFields, List<String> targetSubscriptionValues) {
		Map<String, Object> matchingFields = new HashMap<>();
		if(targetSubscriptionFields.size() != targetSubscriptionValues.size() ) {
			throw new RestException("Error in target fields and values", 502);
		}
		matchingFields.put("origin", origin);
		for(int i = 0; i< targetSubscriptionFields.size(); i++) {
			matchingFields.put(targetSubscriptionFields.get(i), targetSubscriptionValues.get(i));
		}
		List<Notification> notification = dynamicNotificationRepository.findNotificationsMatching(matchingFields);
			if (notification == null) {
				throw new RestException("Notification not found", 404);
			}
			 List<String> notificationIds = notification.stream()
				        .map(notificationItem -> String.valueOf(notificationItem.getNotificationId()))
				        .collect(Collectors.toList());
		notificationRepository.updateAckByListNotificationIds(notificationIds);
		
		return notification.size();
	}
	
	
	@Override
	public Integer acknowledgeChatId(String chatId) {
		Map<String, Object> matchingFields = new HashMap<>();
		matchingFields.put("chatId", chatId);
		matchingFields.put("acknowledged", false);
		List<Notification> notification = dynamicNotificationRepository.findNotificationsMatching(matchingFields);
		if (notification == null) {
			return 0;
		}
		notificationRepository.updateAckByChatId(chatId);
		return notification.size();
	}
	

	@Override
	public List<ChatsWrapper>  chatsByAcknowledged(String origin, Boolean acknowledged) {
		 List<OriginDestinationChatGroup> groups;

		        groups = notificationRepository.findByAcknowledged(acknowledged);
		    
		    return ChatUtils.transformGroups(origin, groups, notificationRepository);
		}

}
