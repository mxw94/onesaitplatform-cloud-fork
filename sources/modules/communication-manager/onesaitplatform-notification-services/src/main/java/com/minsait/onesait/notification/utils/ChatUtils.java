package com.minsait.onesait.notification.utils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.minsait.onesait.notification.dto.ChatsWrapper;
import com.minsait.onesait.notification.dto.ChatsWrapper.ChatDetails;
import com.minsait.onesait.notification.model.mongodb.ChatNotification;
import com.minsait.onesait.notification.model.mongodb.dto.OriginDestinationChatGroup;
import com.minsait.onesait.notification.repositories.mongodb.NotificationRepository;

public class ChatUtils {

	public static List<ChatsWrapper> transformGroups(String identifier, List<OriginDestinationChatGroup> groups,
			NotificationRepository notificationRepository) {
		final Map<String, OriginDestinationChatGroup> mergedMap = groups.stream()
				.collect(Collectors.toMap(group -> createKey(group.getId().getOrigin(), group.getId().getDestination()),
						group -> group, (group1, group2) -> {
							group1.getChatDetails().addAll(group2.getChatDetails());
							return group1;
						}));
		mergedMap.values().forEach(group -> {
			final List<OriginDestinationChatGroup.ChatDetail> uniqueDetails = group.getChatDetails().stream().distinct()
					.collect(Collectors.toList());
			group.setChatDetails(uniqueDetails);
		});
		return wrappChatGroups(identifier, mergedMap.values(), notificationRepository);
	}

	private static String createKey(String origin, String destination) {
		return Stream.of(origin, destination).sorted().collect(Collectors.joining(":"));
	}

	private static List<ChatsWrapper> wrappChatGroups(String identifier,
			Collection<OriginDestinationChatGroup> chatGroups, NotificationRepository notificationRepository) {
		return chatGroups.stream().map(group -> {
			final ChatsWrapper cw = new ChatsWrapper();
			cw.setCommunicator(group.getId().getOrigin().equals(identifier) ? group.getId().getDestination()
					: group.getId().getOrigin());
			cw.setChatsDetails(group.getChatDetails().stream().map(cd -> {
				final ChatDetails chatDetails = new ChatDetails();
				chatDetails.setChatId(cd.getChatId());
				chatDetails.setTitle(cd.getTitle());
				
				final Optional<ChatNotification> cn = notificationRepository
						.findLastByChatIdAndDestination(cd.getChatId(), identifier);
				if (cn.isPresent()) {
					chatDetails.setRead(cn.get().isAcknowledged());
					chatDetails.setState(cn.get().getChatState().name());
					chatDetails.setLastMessageDate(cn.get().getTimestamp());
				} else {
					chatDetails.setRead(true);
					final Optional<ChatNotification> cnn = notificationRepository.findLastByChatId(cd.getChatId());
					chatDetails.setState(
							cnn.isEmpty() ? ChatNotification.ChatState.OPEN.name() : cnn.get().getChatState().name());
					chatDetails.setLastMessageDate(cnn.isEmpty() ? null : cnn.get().getTimestamp());
				}
				return chatDetails;
			}).collect(Collectors.toList()));

			return cw;
		}).collect(Collectors.toList());
	}
}
