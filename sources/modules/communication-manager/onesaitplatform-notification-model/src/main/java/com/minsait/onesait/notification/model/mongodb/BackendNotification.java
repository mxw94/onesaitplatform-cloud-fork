package com.minsait.onesait.notification.model.mongodb;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(value = Include.NON_NULL)
@EqualsAndHashCode(callSuper = false)
public class BackendNotification extends Notification {

	private String subscriberId;

	private Map<String, String> additionalProperties = new HashMap<>();

	public void addProperty(String key, String value) {
		this.additionalProperties.put(key, value);
	}

}
