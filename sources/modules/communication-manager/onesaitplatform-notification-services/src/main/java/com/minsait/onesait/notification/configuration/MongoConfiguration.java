package com.minsait.onesait.notification.configuration;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import com.minsait.onesait.notification.converter.mongodb.CustomMappingMongoConverter;
import com.minsait.onesait.notification.converter.mongodb.MapToMongoConverter;

@Configuration
public class MongoConfiguration {

	@Bean
	public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDbFactory, MappingMongoConverter converter) {
		return new MongoTemplate(mongoDbFactory, converter);
	}

	@Bean
	public MappingMongoConverter mappingMongoConverter(MongoDatabaseFactory factory, MongoMappingContext context) {
		final MappingMongoConverter converter = new CustomMappingMongoConverter(factory, context);
		converter.setCustomConversions(customConversions());
		return converter;
	}

	@Bean
	public MongoCustomConversions customConversions() {
		return new MongoCustomConversions(Arrays.asList(new MapToMongoConverter()));
	}

}
