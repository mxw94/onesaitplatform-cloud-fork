package com.minsait.onesait.notification.converter;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import com.minsait.onesait.notification.dto.BackendNotificationDTO;
import com.minsait.onesait.notification.dto.ChatNotificationDTO;
import com.minsait.onesait.notification.dto.DeviceNotificationDTO;
import com.minsait.onesait.notification.dto.MailNotificationDTO;
import com.minsait.onesait.notification.dto.NotificationDTO;
import com.minsait.onesait.notification.exception.RestException;
import com.minsait.onesait.notification.model.mongodb.BackendNotification;
import com.minsait.onesait.notification.model.mongodb.ChatNotification;
import com.minsait.onesait.notification.model.mongodb.DeviceNotification;
import com.minsait.onesait.notification.model.mongodb.MailNotification;
import com.minsait.onesait.notification.model.mongodb.Notification;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface NotificationConverter {

	NotificationConverter INSTANCE = Mappers.getMapper(NotificationConverter.class);

	default Notification toEntity(NotificationDTO notificationDTO) {
		if (notificationDTO instanceof final DeviceNotificationDTO deviceNotificationDTO) {
			return this.toEntity(deviceNotificationDTO);
		} else if (notificationDTO instanceof final BackendNotificationDTO backendNotificationDTO) {
			return this.toEntity(backendNotificationDTO);
		} else if (notificationDTO instanceof final ChatNotificationDTO chatNotificationDTO) {
			return this.toEntity(chatNotificationDTO);
		} else if (notificationDTO instanceof final MailNotificationDTO mailNotificationDTO) {
			return this.toEntity(mailNotificationDTO);
		} else {
			throw new RestException("No converter found for notification", 400);
		}
	}

	default NotificationDTO toDTO(Notification notification) {
		if (notification instanceof final DeviceNotification deviceNotification) {
			return this.toDTO(deviceNotification);
		} else if (notification instanceof final BackendNotification backendNotification) {
			return this.toDTO(backendNotification);
		} else if (notification instanceof final ChatNotification chatNotification) {
			return this.toDTO(chatNotification);
		} else if (notification instanceof final MailNotification mailNotification) {
			return this.toDTO(mailNotification);
		} else {
			throw new RestException("No converter found for notification", 400);
		}
	}

	@Mapping(target = "additionalProperties", source = "deviceNotificationDTO.targetSubscriptionFields", qualifiedByName = "mapTargetSubscriptionFields")
	DeviceNotification toEntity(DeviceNotificationDTO deviceNotificationDTO);

	@Mapping(target = "targetSubscriptionFields", source = "deviceNotification.additionalProperties", qualifiedByName = "mapAdditionalProperties")
	DeviceNotificationDTO toDTO(DeviceNotification deviceNotification);

	ChatNotification toEntity(ChatNotificationDTO chatNotificationDTO);

	ChatNotificationDTO toDTO(ChatNotification chatNotification);

	MailNotification toEntity(MailNotificationDTO mailNotificationDTO);

	MailNotificationDTO toDTO(MailNotification mailNotification);

	@Mapping(target = "additionalProperties", source = "backendNotificationDTO.targetSubscriptionFields", qualifiedByName = "mapTargetSubscriptionFields")
	BackendNotification toEntity(BackendNotificationDTO backendNotificationDTO);

	@Mapping(target = "targetSubscriptionFields", source = "backendNotification.additionalProperties", qualifiedByName = "mapAdditionalProperties")
	BackendNotificationDTO toDTO(BackendNotification backendNotification);

	List<NotificationDTO> toList(List<Notification> list);

	@Named("mapTargetSubscriptionFields")
	default Map<String, String> mapMetaModel(Map<String, String> metaModelDefinition) {
		final Map<String, String> properties = new TreeMap<>();
		metaModelDefinition.forEach((key, value) -> {
			properties.put(key, value);
		});
		return properties;
	}

	@Named("mapAdditionalProperties")
	default Map<String, String> mapAdditionalProperties(Map<String, String> additionalProperties) {
		final Map<String, String> metaModel = new TreeMap<>();
		additionalProperties.entrySet().forEach(p -> metaModel.put(p.getKey(), p.getValue()));
		return metaModel;
	}

}
