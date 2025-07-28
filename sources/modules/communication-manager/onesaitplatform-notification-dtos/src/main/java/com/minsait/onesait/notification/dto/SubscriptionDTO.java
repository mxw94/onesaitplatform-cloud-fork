package com.minsait.onesait.notification.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(value = Include.NON_NULL)
public class SubscriptionDTO {

	public static final String WILDCARD = "*";

	private String id;

	private String notificationEndpoint;

	private String subscriberId;

	private Map<String, String> subscriptionFields;

}
