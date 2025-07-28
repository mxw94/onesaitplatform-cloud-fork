package com.minsait.onesait.notification.dto;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonInclude(value = Include.NON_NULL)
@JsonTypeInfo(include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type", use = JsonTypeInfo.Id.NAME, visible = true)
@JsonSubTypes({ @JsonSubTypes.Type(value = DeviceNotificationDTO.class, name = "DEVICE"),
		@JsonSubTypes.Type(value = BackendNotificationDTO.class, name = "BACKEND"),
		@JsonSubTypes.Type(value = ChatNotificationDTO.class, name = "CHAT"),
		@JsonSubTypes.Type(value = MailNotificationDTO.class, name = "MAIL") })
public class NotificationDTO {

	public enum Type {
		DEVICE, BACKEND, MAIL, CHAT
	}

	public enum State {
		DELIVERED, PENDING, FAILED, NO_SUBSCRIBERS
	}

	@JsonIgnore
	private String id;

	private String notificationId;

	private String parentNotificationId;

	private String title;

	private String message;

	private Type type;

	private boolean acknowledged = false;

	private String origin;

	private State notificationState;

	private long timestamp;

	private String communicationType;

	private String cronExpression;

	private Set<String> categories = new HashSet<>();

}
