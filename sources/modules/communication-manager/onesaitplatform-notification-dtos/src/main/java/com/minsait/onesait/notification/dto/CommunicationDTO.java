package com.minsait.onesait.notification.dto;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
@JsonInclude(content = Include.NON_NULL)
public class CommunicationDTO {

	private String id;

	private NotificationDTO.Type notificationsType;

	private String type;

	private Set<String> definedFields;

}
