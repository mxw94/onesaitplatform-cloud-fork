package com.minsait.onesait.notification.converter;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.minsait.onesait.notification.dto.NativeDeviceNotificationDTO;
import com.minsait.onesait.notification.model.mongodb.NativeDeviceNotification;

@Mapper
public interface NativeDeviceNotificationConverter {

	NativeDeviceNotificationConverter INSTANCE = Mappers.getMapper(NativeDeviceNotificationConverter.class);

	NativeDeviceNotification toEntity(NativeDeviceNotificationDTO notificationDTO);

	NativeDeviceNotificationDTO toDTO(NativeDeviceNotification notification);

}
