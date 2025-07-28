package com.minsait.onesait.notification.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class MailNotificationDTO extends NotificationDTO {

	private String to;

	private String cc;

	private boolean html;

}
