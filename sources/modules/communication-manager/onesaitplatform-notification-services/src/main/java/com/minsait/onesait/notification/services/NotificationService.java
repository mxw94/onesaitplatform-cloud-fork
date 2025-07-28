package com.minsait.onesait.notification.services;

import java.util.List;
import java.util.Map;

import com.minsait.onesait.notification.dto.ChatNotificationDTO.ChatState;
import com.minsait.onesait.notification.dto.ChatsWrapper;
import com.minsait.onesait.notification.dto.NotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO.State;
import com.minsait.onesait.notification.dto.PaginatedNotificationResponse;
import com.minsait.onesait.notification.quartz.dto.Attachment;

public interface NotificationService {

	public NotificationDTO sendNotification(NotificationDTO notificationDTO, List<Attachment> attachments);

	public NotificationDTO sendScheduledNotification(NotificationDTO notificationDTO, List<Attachment> attachments);

	public NotificationDTO acknowledge(String notificationId, String subscriberId);

	public PaginatedNotificationResponse getNotifications(String subscriberId,
			com.minsait.onesait.notification.dto.NotificationDTO.State state, Boolean acknowledged,
			String communicationType, int page, int limit, long startTimestamp, long endTimestamp);

	public List<ChatsWrapper> getChatsByFilters(String identifier, ChatState state, String communicator, String searchTitle);

	public PaginatedNotificationResponse getChatsByChatId(String chatId, int page, int limit, boolean reverseOrder);

	public void changeChatState(String chatId, ChatState chatState);

	public PaginatedNotificationResponse getNotifications(Map<String, String> matchingFields, String subscriberId,
			State state, Boolean acknowledged, int page, int limit, long startTimestamp, long endTimestamp);

	public void deleteNotification(String notificationId);

	public List<NotificationDTO> getNotification(String notificationId);

	public PaginatedNotificationResponse getNotifications(String category, int page, int limit, long startTimestamp,
			long endTimestamp);
	
	public Integer acknowledgeListIds(List<String> notificationIds, String subscriberId);
	public Integer acknowledgeOriginAndDestination(String origin, List<String> targetSubscriptionFields, List<String> targetSubscriptionValues);

	public Integer acknowledgeChatId(String chatIds);
	
	public List<ChatsWrapper> chatsByAcknowledged(String origin, Boolean acknowledged);


}
