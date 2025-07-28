package com.minsait.onesait.notification.converter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import com.minsait.onesait.notification.dto.SubscriptionDTO;
import com.minsait.onesait.notification.model.Subscription;
import com.minsait.onesait.notification.model.SubscriptionTag;

@Mapper
public interface SubscriptionConverter {

	SubscriptionConverter INSTANCE = Mappers.getMapper(SubscriptionConverter.class);

	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "tags", source = "subscriptionDTO.subscriptionFields", qualifiedByName = "mapSubscriptionFields")
	Subscription toEntity(SubscriptionDTO subscriptionDTO);

	@Mapping(target = "subscriptionFields", source = "subscription.tags", qualifiedByName = "mapTags")
	SubscriptionDTO toDTO(Subscription subscription);

	@Named("mapSubscriptionFields")
	default List<SubscriptionTag> mapSubscriptionFields(Map<String, String> subscriptionFields) {
		final List<SubscriptionTag> subscriptionTags = new ArrayList<>();
		subscriptionFields.forEach((key, value) -> {
			final SubscriptionTag st = new SubscriptionTag();
			st.setName(key);
			st.setValue(value);
			st.setWildcard(SubscriptionDTO.WILDCARD.equals(value));
			subscriptionTags.add(st);

		});
		return subscriptionTags;

	}

	@Named("mapTags")
	default Map<String, String> mapTags(List<SubscriptionTag> tags) {
		final Map<String, String> subscriptionFields = new TreeMap<>();
		tags.forEach(st -> subscriptionFields.put(st.getName(), st.getValue()));
		return subscriptionFields;
	}

}
