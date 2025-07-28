package com.minsait.onesait.notification.model.mongodb;

import java.util.HashSet;
import java.util.Set;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.minsait.onesait.platform.client.springboot.aspect.notifier.OPEntity;

import lombok.Data;

@Data
@Document("Notification")
@OPEntity
@JsonTypeInfo(include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type", use = JsonTypeInfo.Id.NAME, visible = true)
@JsonSubTypes({ @JsonSubTypes.Type(value = DeviceNotification.class, name = "DEVICE"),
		@JsonSubTypes.Type(value = BackendNotification.class, name = "BACKEND"),
		@JsonSubTypes.Type(value = ChatNotification.class, name = "CHAT"),
		@JsonSubTypes.Type(value = MailNotification.class, name = "MAIL") })
public class Notification {

	public enum Type {
		DEVICE, BACKEND, MAIL, CHAT
	}

	public enum State {
		DELIVERED, PENDING, FAILED, NO_SUBSCRIBERS
	}

	@Id
	private String id;

	private String notificationId;

	private String parentNotificationId;

	private String title;

	private String message;

	@CreatedDate
	private Long timestamp;

	private Type type;

	private boolean acknowledged = false;

	private String origin;

	private State notificationState;

	private String communicationType;

	private String cronExpression;

	private Set<String> categories = new HashSet<>();

}
