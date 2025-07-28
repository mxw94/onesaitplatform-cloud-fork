package com.minsait.onesait.notification.dto;

import java.util.Map;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class BackendNotificationDTO extends NotificationDTO {

	private String subscriberId;

	private Map<String, String> targetSubscriptionFields;

}
