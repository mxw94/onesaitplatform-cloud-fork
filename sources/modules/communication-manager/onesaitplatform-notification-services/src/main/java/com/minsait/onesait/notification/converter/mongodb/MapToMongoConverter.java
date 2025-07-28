package com.minsait.onesait.notification.converter.mongodb;

import java.util.Map;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.mapping.FieldName;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.notification.model.mongodb.Notification;

public class MapToMongoConverter implements Converter<Notification, Document> {

	private static final String ADDITIONAL_PROPERTIES = "additionalProperties";

	private final ObjectMapper mapper = new ObjectMapper();

	@SuppressWarnings("unchecked")
	@Override
	public Document convert(Notification object) {
		final Map<String, Object> map = mapper.convertValue(object, new TypeReference<Map<String, Object>>() {
		});

		if (map.containsKey(ADDITIONAL_PROPERTIES) && map.get(ADDITIONAL_PROPERTIES) != null
				&& map.get(ADDITIONAL_PROPERTIES) instanceof Map) {
			final Map<String, Object> additionalProperties = (Map<String, Object>) map.get(ADDITIONAL_PROPERTIES);
			additionalProperties.forEach((key, value) -> {
				map.put(key, value);
			});
			map.remove(ADDITIONAL_PROPERTIES);
		}
		if (object.getId() != null) {
			map.put(FieldName.ID.name(), new ObjectId(object.getId()));
		}
		// ADD CLASS TYPE FOR POLYMORPHISM
		map.put(DefaultMongoTypeMapper.DEFAULT_TYPE_KEY, object.getClass().getTypeName());
		map.remove("id");
		return new Document(map);
	}
}