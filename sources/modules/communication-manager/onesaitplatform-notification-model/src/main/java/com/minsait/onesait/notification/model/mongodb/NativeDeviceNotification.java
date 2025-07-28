package com.minsait.onesait.notification.model.mongodb;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.minsait.onesait.notification.model.mongodb.Notification.State;
import com.minsait.onesait.platform.client.springboot.aspect.notifier.OPEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(value = Include.NON_NULL)
@OPEntity
@Document("NativeDeviceNotification")
public class NativeDeviceNotification {

	@Id
	private String id;

	private String notificationId;

	private String parentNotificationId;

	private String cronExpression;

	private String title;

	private String message;

	private String tagExpression;

	private State state;

	private Map<String, String> extraTemplateProps;

	@Builder.Default
	private Set<String> tags = new HashSet<>();

	@Builder.Default
	private Set<String> categories = new HashSet<>();

}
