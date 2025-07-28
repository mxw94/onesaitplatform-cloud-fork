package com.minsait.onesait.notification.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(content = Include.NON_NULL)
public class PaginatedNativeDeviceNotificationResponse {

	private int totalCount;

	private List<NativeDeviceNotificationDTO> notifications;
}
