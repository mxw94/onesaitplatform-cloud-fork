package com.minsait.onesait.notification.converter.mongodb;

import java.util.HashMap;
import java.util.Map;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import com.minsait.onesait.notification.model.mongodb.BackendNotification;
import com.minsait.onesait.notification.model.mongodb.DeviceNotification;

public class CustomMappingMongoConverter extends MappingMongoConverter {

	public CustomMappingMongoConverter(MongoDatabaseFactory mongoDbFactory, MongoMappingContext context) {
		super(mongoDbFactory, context);
	}

	@Override
	public <S> S read(Class<S> clazz, Bson source) {
		final S entity = super.read(clazz, source);

		if (entity instanceof final DeviceNotification myEntity) {
			final Map<String, String> additionalProperties = new HashMap<>();
			if (source instanceof final Document document) {
				for (final Map.Entry<String, Object> entry : document.entrySet()) {
					final String key = entry.getKey();
					if (!"_id".equals(key) && !"_class".equals(key) && !isMappedProperty(clazz, key)) {
						additionalProperties.put(key, entry.getValue().toString());
					}
				}
			}

			myEntity.setAdditionalProperties(additionalProperties);
		}
		if (entity instanceof final BackendNotification myEntity) {
			final Map<String, String> additionalProperties = new HashMap<>();
			if (source instanceof final Document document) {
				for (final Map.Entry<String, Object> entry : document.entrySet()) {
					final String key = entry.getKey();
					if (!"_id".equals(key) && !"_class".equals(key) && !isMappedProperty(clazz, key)) {
						additionalProperties.put(key, entry.getValue().toString());
					}
				}
			}

			myEntity.setAdditionalProperties(additionalProperties);
		}

		return entity;
	}

	private boolean isMappedProperty(Class<?> clazz, String key) {
		return getMappingContext().getPersistentEntity(clazz).getPersistentProperty(key) != null;
	}
}
