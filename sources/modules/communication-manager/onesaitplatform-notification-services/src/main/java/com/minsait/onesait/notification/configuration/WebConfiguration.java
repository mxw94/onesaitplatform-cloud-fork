package com.minsait.onesait.notification.configuration;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class WebConfiguration implements WebMvcConfigurer {

	@Override
	public void addViewControllers(ViewControllerRegistry registry) {
		registry.addRedirectViewController("/", "/swagger-ui.html");
	}

	@Override
	public void configureMessageConverters(List<HttpMessageConverter<?>> messageConverters) {
		messageConverters.forEach(mc -> {
			if (mc instanceof MappingJackson2HttpMessageConverter) {
				final List<MediaType> supportedMediaTypes = new ArrayList<>(mc.getSupportedMediaTypes());
				supportedMediaTypes.add(new MediaType("application", "octet-stream"));
				((MappingJackson2HttpMessageConverter) mc).setSupportedMediaTypes(supportedMediaTypes);
			}
		});
	}
}
