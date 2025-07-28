package com.minsait.onesait.notification.rest;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.minsait.onesait.notification.converter.AttachmentConverter;
import com.minsait.onesait.notification.dto.ChatNotificationDTO;
import com.minsait.onesait.notification.dto.ChatNotificationDTO.ChatState;
import com.minsait.onesait.notification.dto.ChatsWrapper;
import com.minsait.onesait.notification.dto.NotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO.State;
import com.minsait.onesait.notification.dto.PaginatedNotificationResponse;
import com.minsait.onesait.notification.exception.RestException;
import com.minsait.onesait.notification.services.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationRestController {

	private static final long MAX_TOTAL_SIZE = 18 * 1024 * 1024; // 18MB en bytes

	@Autowired
	private NotificationService notificationService;

	@PostMapping(consumes = { MediaType.APPLICATION_JSON_VALUE })
	public ResponseEntity<NotificationDTO> notification(@RequestBody NotificationDTO notification) {
		final NotificationDTO n = notificationService.sendNotification(notification, null);
		return ResponseEntity.ok(n);
	}

	@PostMapping(consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
	public ResponseEntity<NotificationDTO> notification(@RequestPart NotificationDTO notification,
			@RequestPart List<MultipartFile> attachments) {
		final long totalSize = attachments.stream().mapToLong(MultipartFile::getSize).sum();
		if (totalSize > MAX_TOTAL_SIZE) {
			throw new RestException("Max attachments size is " + MAX_TOTAL_SIZE + " bytes", 413);
		}
		final NotificationDTO n = notificationService.sendNotification(notification,
				attachments != null ? AttachmentConverter.INSTANCE.toAttachmentList(attachments) : null);
		return ResponseEntity.ok(n);
	}

	@GetMapping("subscribers/{subscriberId}")
	public ResponseEntity<PaginatedNotificationResponse> notifications(
			@PathVariable("subscriberId") String subscriberId,
			@RequestParam(required = false, name = "acknowledged") Boolean acknowledged,
			@RequestParam(required = false, name = "notificationState") State notificationState,
			@RequestParam(required = false, name = "page", defaultValue = "1") Integer page,
			@RequestParam(required = false, name = "elements", defaultValue = "100") Integer elements,
			@RequestParam(required = false, name = "startTimestamp", defaultValue = "0") Long startTimestamp,
			@RequestParam(required = false, name = "endTimestamp") Long endTimestamp,
			@RequestParam(required = false, name = "communicationType") String communicationType) {
		if (page == 0) {
			page = 1;
		}
		if (endTimestamp == null) {
			endTimestamp = Instant.now().toEpochMilli();
		}
		return ResponseEntity.ok(notificationService.getNotifications(subscriberId, notificationState, acknowledged,
				communicationType, page, elements, startTimestamp, endTimestamp));
	}

	@PostMapping("match")
	public ResponseEntity<PaginatedNotificationResponse> notificationsByFieldsMatching(
			@RequestParam(required = false, name = "subscriberId") String subscriberId,
			@RequestParam(required = false, name = "acknowledged") Boolean acknowledged,
			@RequestParam(required = false, name = "notificationState") State notificationState,
			@RequestParam(required = false, name = "page", defaultValue = "1") Integer page,
			@RequestParam(required = false, name = "elements", defaultValue = "100") Integer elements,
			@RequestParam(required = false, name = "startTimestamp", defaultValue = "0") Long startTimestamp,
			@RequestParam(required = false, name = "endTimestamp") Long endTimestamp,
			@RequestBody Map<String, String> matchingFields) {
		if (page == 0) {
			page = 1;
		}
		if (endTimestamp == null) {
			endTimestamp = Instant.now().toEpochMilli();
		}
		return ResponseEntity.ok(notificationService.getNotifications(matchingFields, subscriberId, notificationState,
				acknowledged, page, elements, startTimestamp, endTimestamp));
	}

	@GetMapping("categories/{category}")
	public ResponseEntity<PaginatedNotificationResponse> byCategory(@PathVariable("category") String category,
			@RequestParam(required = false, name = "page", defaultValue = "1") Integer page,
			@RequestParam(required = false, name = "elements", defaultValue = "100") Integer elements,
			@RequestParam(required = false, name = "startTimestamp", defaultValue = "0") Long startTimestamp,
			@RequestParam(required = false, name = "endTimestamp") Long endTimestamp) {
		if (page == 0) {
			page = 1;
		}
		if (endTimestamp == null) {
			endTimestamp = Instant.now().toEpochMilli();
		}
		return ResponseEntity
				.ok(notificationService.getNotifications(category, page, elements, startTimestamp, endTimestamp));
	}

	@PostMapping("{notificationId}/ack")
	public ResponseEntity<NotificationDTO> ack(@PathVariable("notificationId") String notificationId,
			@RequestParam(required = false, name = "subscriberId") String subscriberId) {
		final NotificationDTO n = notificationService.acknowledge(notificationId, subscriberId);
		return ResponseEntity.ok(n);
	}

	@GetMapping("chats/grouped/{identifier}")
	public ResponseEntity<List<ChatsWrapper>> chatsByIdentifier(@PathVariable("identifier") String identifier, 
			@RequestParam(required = false, name ="state") ChatState state, 
			@RequestParam(required = false, name ="communicator") String communicator, 
			@RequestParam(required = false, name ="searchTitle") String searchTitle) {
		return ResponseEntity.ok(notificationService.getChatsByFilters(identifier, state, communicator, searchTitle));
	}


	@GetMapping("chats/{chatId}")
	public ResponseEntity<PaginatedNotificationResponse> chatsByChatId(@PathVariable("chatId") String chatId,
			@RequestParam(required = false, name = "page", defaultValue = "1") Integer page,
			@RequestParam(required = false, name = "elements", defaultValue = "100") Integer elements,
			@RequestParam(required = false, name = "reverseOrder", defaultValue = "false") Boolean reverseOrder) {
		if (page == 0) {
			page = 1;
		}
		return ResponseEntity.ok(notificationService.getChatsByChatId(chatId, page, elements, reverseOrder));
	}

	@PostMapping("chats/{chatId}/close")
	public ResponseEntity<List<ChatNotificationDTO>> closeChat(@PathVariable("chatId") String chatId) {
		notificationService.changeChatState(chatId, ChatState.CLOSED);
		return ResponseEntity.ok().build();
	}

	@PostMapping("chats/{chatId}/open")
	public ResponseEntity<List<ChatNotificationDTO>> openChat(@PathVariable("chatId") String chatId) {
		// TO-DO think, ack all?
		notificationService.changeChatState(chatId, ChatState.OPEN);
		return ResponseEntity.ok().build();
	}

	@DeleteMapping("unschedule/{notificationId}")
	public ResponseEntity<Void> deleteNotification(@PathVariable("notificationId") String notificationId) {
		notificationService.deleteNotification(notificationId);
		return ResponseEntity.ok().build();
	}

	@GetMapping("{notificationId}")
	public ResponseEntity<List<NotificationDTO>> notification(@PathVariable("notificationId") String notificationId) {
		return ResponseEntity.ok(notificationService.getNotification(notificationId));
	}
	
	@PostMapping("listNotificationId/ack")
	public ResponseEntity<Map<String, Object>> ackList(@RequestParam("notificationIds") List<String> notificationIds,
			@RequestParam(required = false, name = "subscriberId") String subscriberId) {
		final Integer n = notificationService.acknowledgeListIds(notificationIds, subscriberId);
		  Map<String, Object> response = new HashMap<>();
		    response.put("count", n);
		    return ResponseEntity.ok(response);
	}
	
	@PostMapping("chatId/ack")
	public ResponseEntity<Map<String, Object>> ackChat(@RequestParam("chatIds") String chatIds) {
		final Integer n = notificationService.acknowledgeChatId(chatIds);
		  Map<String, Object> response = new HashMap<>();
		    response.put("count", n);
		    return ResponseEntity.ok(response);
	}
	
	
	@PostMapping("originAndDestination/ack")
	public ResponseEntity<Map<String, Object>> originAndDestinationAck(@RequestParam("origin") String origin,
			@RequestParam( name = "targetSubscriptionFields") List<String> targetSubscriptionFields, @RequestParam( name = "targetSubscriptionValues") List<String> targetSubscriptionValues ) {
		final Integer n = notificationService.acknowledgeOriginAndDestination(origin, targetSubscriptionFields, targetSubscriptionValues);
		  Map<String, Object> response = new HashMap<>();
		    response.put("count", n);
		    return ResponseEntity.ok(response);
	}

	@GetMapping("chats/unacknowledged/{origin}")
	public ResponseEntity<List<ChatsWrapper>> chatsByAcknowledged(@PathVariable("origin") String origin,
			@RequestParam(required = false, name ="acknowledged") Boolean acknowledged) {
		return ResponseEntity.ok(notificationService.chatsByAcknowledged(origin, acknowledged));
	}

}
