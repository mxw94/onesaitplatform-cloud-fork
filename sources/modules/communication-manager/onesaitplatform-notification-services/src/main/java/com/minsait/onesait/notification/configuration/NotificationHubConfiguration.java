package com.minsait.onesait.notification.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.windowsazure.messaging.NotificationHub;

@Configuration
public class NotificationHubConfiguration {

	@Value("${azure.notification.hub-name}")
	private String hubName;

	@Value("${azure.notification.connection-string}")
	private String connectionString;

	@Bean
	public NotificationHub notificationHubClient() {
		return new NotificationHub(connectionString, hubName);
	}
}
