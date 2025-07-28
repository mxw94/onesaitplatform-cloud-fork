package com.minsait.onesait.notification.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

	@Value("${onesaitplatform.rest-client.connect-timeout}")
	private Integer connectTimeout;
	@Value("${onesaitplatform.rest-client.read-timeout}")
	private Integer readTimeout;

	@Bean("subscriptionsRestClient")
	public RestClient restClient() {
		return RestClient.builder().requestFactory(getClientHttpRequestFactory()).build();
	}

	private ClientHttpRequestFactory getClientHttpRequestFactory() {
		final SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setReadTimeout(readTimeout);
		factory.setConnectTimeout(connectTimeout);
		return factory;
	}
}
